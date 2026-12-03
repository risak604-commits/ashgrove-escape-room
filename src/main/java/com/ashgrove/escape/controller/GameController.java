package com.ashgrove.escape.controller;

import com.ashgrove.escape.content.GameContent;
import com.ashgrove.escape.content.Hotspot;
import com.ashgrove.escape.content.HotspotAction;
import com.ashgrove.escape.content.ItemCatalog;
import com.ashgrove.escape.content.Reward;
import com.ashgrove.escape.content.RoomDefinition;
import com.ashgrove.escape.model.Clue;
import com.ashgrove.escape.model.Difficulty;
import com.ashgrove.escape.model.GameSnapshot;
import com.ashgrove.escape.model.GameState;
import com.ashgrove.escape.model.GameTimer;
import com.ashgrove.escape.model.Inventory;
import com.ashgrove.escape.model.ScoreBreakdown;
import com.ashgrove.escape.model.ScoreCalculator;
import com.ashgrove.escape.puzzle.AnswerPuzzle;
import com.ashgrove.escape.puzzle.AttemptResult;
import com.ashgrove.escape.puzzle.CombinationPuzzle;
import com.ashgrove.escape.puzzle.PatternSequencePuzzle;
import com.ashgrove.escape.puzzle.Puzzle;
import com.ashgrove.escape.puzzle.SlidingTilePuzzle;
import com.ashgrove.escape.puzzle.WiringPuzzle;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/**
 * The single owner of game rules. It is free of JavaFX so it can be driven by unit tests;
 * the view only calls these methods and reacts to {@link GameListener} callbacks.
 */
public final class GameController {
    private static final Pattern ID = Pattern.compile("[a-z0-9_.]{1,64}");

    private final GameContent content;
    private final GameState state;
    private final List<GameListener> listeners = new CopyOnWriteArrayList<>();
    private boolean exitReached;

    public GameController(GameContent content, GameState state) {
        this.content = content;
        this.state = state;
    }

    public static GameController newGame(Difficulty difficulty, long seed) {
        return new GameController(GameContent.create(difficulty, seed),
                new GameState(difficulty, difficulty.timeLimitMillis(), seed));
    }

    // ------------------------------------------------------------------ accessors

    public GameContent content() { return content; }
    public GameState state() { return state; }
    public Difficulty difficulty() { return state.difficulty(); }
    public RoomDefinition currentRoom() { return content.room(state.roomIndex()); }
    public boolean isLastRoom() { return state.roomIndex() == content.roomCount() - 1; }
    public boolean isExitReached() { return exitReached; }

    public void addListener(GameListener l) { listeners.add(l); }
    public void removeListener(GameListener l) { listeners.remove(l); }

    public Optional<Puzzle> puzzle(String id) { return content.puzzle(id); }

    public int solvedInRoom() {
        return (int) currentRoom().puzzles().stream().filter(p -> state.isSolved(p.id())).count();
    }

    public int puzzlesInRoom() { return currentRoom().puzzles().size(); }

    public boolean isVisible(Hotspot h) {
        if (h.redHerring() && !state.difficulty().redHerrings()) return false;
        if (h.visibleIf() != null && !state.hasFlag(h.visibleIf())) return false;
        if (h.hiddenIf() != null && state.hasFlag(h.hiddenIf())) return false;
        if (h.action() instanceof HotspotAction.PickUp p && state.hasFlag(takenFlag(p.itemId()))) return false;
        return true;
    }

    public List<Hotspot> visibleHotspots() {
        return currentRoom().hotspots().stream().filter(this::isVisible).toList();
    }

    /** Whether the player has interacted with a hotspot (used for "unvisited" sparkles). */
    public boolean isVisited(String hotspotId) {
        return state.hasFlag(visitedFlag(hotspotId));
    }

    // ------------------------------------------------------------------ timer

    public void startTimer() { if (!state.isOver()) state.timer().start(); }
    public void pauseTimer() { state.timer().pause(); }
    public void resumeTimer() { if (!state.isOver() && !exitReached) state.timer().resume(); }

    public void tick(long deltaMillis) {
        if (state.isOver()) return;
        GameTimer.Event e = state.timer().tick(deltaMillis);
        switch (e) {
            case ENTERED_WARNING -> fire(GameListener::finalMinuteStarted);
            case SECOND_ELAPSED_IN_WARNING -> {
                long rem = state.timer().remainingMillis();
                fire(l -> l.warningSecond(rem));
            }
            case EXPIRED -> {
                state.setLost();
                fire(GameListener::timeExpired);
            }
            case NONE -> { }
        }
    }

    // ------------------------------------------------------------------ hotspots

    public InteractionResult interact(String hotspotId, String usingItem) {
        if (state.isOver()) return InteractionResult.nothing();
        Optional<Hotspot> found = currentRoom().hotspot(hotspotId).filter(this::isVisible);
        if (found.isEmpty()) return InteractionResult.nothing();
        if (usingItem != null && !state.inventory().contains(usingItem)) usingItem = null;
        Hotspot h = found.get();
        state.setFlag(visitedFlag(h.id()));
        return switch (h.action()) {
            case HotspotAction.Examine ex -> examine(ex, usingItem);
            case HotspotAction.PickUp p -> pickUp(p, usingItem);
            case HotspotAction.OpenPuzzle op -> openPuzzle(op, usingItem);
            case HotspotAction.UseItem u -> useItem(u, usingItem);
            case HotspotAction.Exit x -> exit(x, usingItem);
        };
    }

    private InteractionResult examine(HotspotAction.Examine ex, String usingItem) {
        if (usingItem != null) return noEffect(usingItem);
        recordClue(ex.clueId());
        return InteractionResult.clue(ex.clueId(), "");
    }

    private InteractionResult pickUp(HotspotAction.PickUp p, String usingItem) {
        if (usingItem != null) return noEffect(usingItem);
        if (state.inventory().isFull()) {
            return InteractionResult.failed("Your satchel is full. Combine or use something first.");
        }
        state.inventory().add(p.itemId());
        state.setFlag(takenFlag(p.itemId()));
        fire(GameListener::inventoryChanged);
        fire(GameListener::flagsChanged);
        return InteractionResult.pickedUp(p.itemId(), p.message());
    }

    private InteractionResult openPuzzle(HotspotAction.OpenPuzzle op, String usingItem) {
        Puzzle puzzle = currentRoom().puzzle(op.puzzleId())
                .orElseThrow(() -> new IllegalStateException("missing puzzle " + op.puzzleId()));
        if (!state.hasFlag(op.requiresFlag())) {
            if (usingItem != null && usingItem.equals(op.unlockItem())) {
                state.inventory().remove(usingItem);
                state.setFlag(op.requiresFlag());
                fire(GameListener::inventoryChanged);
                fire(GameListener::flagsChanged);
                return InteractionResult.unlocked(op.unlockMessage());
            }
            if (usingItem != null) return noEffect(usingItem);
            return InteractionResult.locked(op.lockedMessage());
        }
        if (usingItem != null) return noEffect(usingItem);
        if (state.isSolved(puzzle.id())) {
            Reward r = currentRoom().reward(puzzle.id());
            if (!r.clues().isEmpty()) return InteractionResult.clue(r.clues().get(0), "Already solved.");
            return InteractionResult.message(puzzle.title() + ": already solved.");
        }
        return InteractionResult.openPuzzle(puzzle.id());
    }

    private InteractionResult useItem(HotspotAction.UseItem u, String usingItem) {
        if (state.hasFlag(u.flag())) {
            if (usingItem != null) return noEffect(usingItem);
            return InteractionResult.clue(u.revealedClueId(), "");
        }
        if (u.itemId().equals(usingItem)) {
            state.setFlag(u.flag());
            if (u.consume()) {
                state.inventory().remove(usingItem);
                fire(GameListener::inventoryChanged);
            }
            recordClue(u.revealedClueId());
            fire(GameListener::flagsChanged);
            return InteractionResult.itemUsed(u.revealedClueId(),
                    "You use the " + ItemCatalog.get(usingItem).name() + ". Something is revealed!");
        }
        if (usingItem != null) return noEffect(usingItem);
        return InteractionResult.message(u.beforeMessage());
    }

    private InteractionResult exit(HotspotAction.Exit x, String usingItem) {
        String unlockedFlag = "exit." + currentRoom().id();
        String prefix = "";
        if (x.requiredItem() != null && !state.hasFlag(unlockedFlag)) {
            if (x.requiredItem().equals(usingItem)) {
                state.inventory().remove(usingItem);
                state.setFlag(unlockedFlag);
                fire(GameListener::inventoryChanged);
                fire(GameListener::flagsChanged);
                prefix = x.unlockMessage() + " ";
            } else {
                return usingItem != null ? noEffect(usingItem) : InteractionResult.locked(x.lockedMessage());
            }
        } else if (usingItem != null) {
            return noEffect(usingItem);
        }
        int solved = solvedInRoom();
        int total = puzzlesInRoom();
        if (solved < total) {
            String msg = prefix + "Not yet. This room still holds secrets you'll need ("
                    + solved + " of " + total + " puzzles solved).";
            return prefix.isEmpty() ? InteractionResult.message(msg) : InteractionResult.unlocked(msg);
        }
        exitReached = true;
        state.timer().pause();
        if (isLastRoom()) {
            state.setWon();
            fire(GameListener::gameWon);
        }
        return InteractionResult.exit(prefix);
    }

    /** Moves to the next room after an exit was reached. Returns false if not allowed. */
    public boolean enterNextRoom() {
        if (!exitReached || isLastRoom() || state.isOver()) return false;
        exitReached = false;
        state.setRoomIndex(state.roomIndex() + 1);
        int idx = state.roomIndex();
        fire(l -> l.roomChanged(idx));
        return true;
    }

    // ------------------------------------------------------------------ inventory

    public InteractionResult combine(String a, String b) {
        if (state.isOver()) return InteractionResult.nothing();
        Inventory inv = state.inventory();
        if (a == null || b == null || a.equals(b) || !inv.contains(a) || !inv.contains(b)) {
            return InteractionResult.nothing();
        }
        for (RoomDefinition room : content.rooms()) {
            for (CombinationPuzzle cp : room.combinations()) {
                if (cp.matches(a, b) && !cp.isSolved()) {
                    int slot = Math.min(inv.slotOf(a), inv.slotOf(b));
                    inv.remove(a);
                    inv.remove(b);
                    inv.put(slot, cp.result());
                    cp.combine(a, b);
                    fire(GameListener::inventoryChanged);
                    Reward r = room.reward(cp.id());
                    onSolved(cp, r);
                    return InteractionResult.combined(cp.result(), r.message());
                }
            }
        }
        registerMistake();
        return InteractionResult.failed("The " + ItemCatalog.get(a).name() + " and the "
                + ItemCatalog.get(b).name() + " don't fit together.");
    }

    public void moveItem(int fromSlot, int toSlot) {
        state.inventory().swap(fromSlot, toSlot);
        fire(GameListener::inventoryChanged);
    }

    // ------------------------------------------------------------------ puzzles

    public AttemptResult submitAnswer(String puzzleId, String answer) {
        Puzzle p = activePuzzle(puzzleId);
        if (!(p instanceof AnswerPuzzle ap)) throw new IllegalArgumentException(puzzleId + " takes no answer");
        return afterAttempt(p, ap.attempt(answer));
    }

    public AttemptResult submitSequence(String puzzleId, List<String> tokens) {
        Puzzle p = activePuzzle(puzzleId);
        if (!(p instanceof PatternSequencePuzzle sp)) throw new IllegalArgumentException(puzzleId + " is not a sequence");
        return afterAttempt(p, sp.attempt(tokens));
    }

    public void connectWire(String puzzleId, String wire, String terminal) {
        wiring(puzzleId).connect(wire, terminal);
    }

    public void disconnectWire(String puzzleId, String wire) {
        wiring(puzzleId).disconnect(wire);
    }

    public AttemptResult verifyWiring(String puzzleId) {
        WiringPuzzle w = wiring(puzzleId);
        return afterAttempt(w, w.verify());
    }

    /** Slides a tile; returns true if the tile moved. Solving is detected automatically. */
    public boolean slideTile(String puzzleId, int index) {
        Puzzle p = activePuzzle(puzzleId);
        if (!(p instanceof SlidingTilePuzzle sp)) throw new IllegalArgumentException(puzzleId + " is not sliding");
        if (state.isOver()) return false;
        boolean moved = sp.slide(index);
        if (moved && sp.isSolved() && !state.isSolved(sp.id())) {
            onSolved(sp, currentRoom().reward(sp.id()));
        }
        return moved;
    }

    private WiringPuzzle wiring(String puzzleId) {
        Puzzle p = activePuzzle(puzzleId);
        if (!(p instanceof WiringPuzzle w)) throw new IllegalArgumentException(puzzleId + " is not wiring");
        return w;
    }

    private Puzzle activePuzzle(String puzzleId) {
        return currentRoom().puzzle(puzzleId)
                .orElseThrow(() -> new IllegalArgumentException("puzzle not in this room: " + puzzleId));
    }

    private AttemptResult afterAttempt(Puzzle p, AttemptResult r) {
        if (state.isOver()) return r;
        if (r == AttemptResult.CORRECT) onSolved(p, currentRoom().reward(p.id()));
        else if (r.isMistake()) registerMistake();
        return r;
    }

    private void onSolved(Puzzle p, Reward reward) {
        if (!state.isSolved(p.id())) state.markSolved(p.id());
        boolean invChanged = false;
        for (String item : reward.items()) {
            if (!state.inventory().contains(item)) {
                if (!state.inventory().add(item)) {
                    // Never lose a reward: make room by dropping a red-herring item if one is held.
                    String junk = state.inventory().items().stream()
                            .filter(i -> ItemCatalog.get(i).redHerring()).findFirst().orElse(null);
                    if (junk != null) {
                        state.inventory().remove(junk);
                        state.inventory().add(item);
                    }
                }
                invChanged = true;
            }
        }
        for (String f : reward.flags()) state.setFlag(f);
        for (String c : reward.clues()) recordClue(c);
        if (invChanged) fire(GameListener::inventoryChanged);
        fire(GameListener::flagsChanged);
        fire(l -> l.puzzleSolved(p, reward));
    }

    private void registerMistake() {
        state.addMistake();
        fire(GameListener::mistakeMade);
    }

    private void recordClue(String clueId) {
        if (clueId != null && state.journal().record(clueId)) {
            fire(l -> l.journalChanged(clueId));
        }
    }

    private InteractionResult noEffect(String usingItem) {
        return InteractionResult.failed("Using the " + ItemCatalog.get(usingItem).name() + " here does nothing.");
    }

    // ------------------------------------------------------------------ hints

    /** Gives the next hint for the given puzzle, or for the first unsolved puzzle in the room if null. */
    public HintResult requestHint(String puzzleId) {
        Puzzle target = null;
        if (puzzleId != null) {
            target = currentRoom().puzzle(puzzleId).filter(p -> !state.isSolved(p.id())).orElse(null);
        }
        if (target == null) {
            // Prefer the first unsolved puzzle that still has unseen hints, so repeated requests make progress.
            List<Puzzle> unsolved = currentRoom().puzzles().stream().filter(p -> !state.isSolved(p.id())).toList();
            target = unsolved.stream().filter(p -> state.hintLevel(p.id()) < p.hints().size()).findFirst()
                    .orElse(unsolved.isEmpty() ? null : unsolved.get(0));
        }
        if (target == null) {
            return new HintResult(HintResult.Status.NOTHING_TO_HINT, null, null,
                    "Every puzzle here is solved. Find the way out!", state.hintsRemaining());
        }
        int level = state.hintLevel(target.id());
        List<String> hints = target.hints();
        if (level >= hints.size()) {
            return new HintResult(HintResult.Status.REPEATED, target.id(), target.title(),
                    hints.get(hints.size() - 1), state.hintsRemaining());
        }
        if (state.hintsRemaining() <= 0) {
            String last = level > 0 ? hints.get(level - 1) : null;
            return new HintResult(HintResult.Status.NONE_LEFT, target.id(), target.title(), last, 0);
        }
        state.useHint();
        state.setHintLevel(target.id(), level + 1);
        return new HintResult(HintResult.Status.GIVEN, target.id(), target.title(), hints.get(level),
                state.hintsRemaining());
    }

    // ------------------------------------------------------------------ score & saves

    public ScoreBreakdown score() {
        return ScoreCalculator.calculate(state.difficulty(), state.solvedPuzzles().size(), content.totalPuzzles(),
                state.timer().remainingMillis(), state.hintsUsed(), state.mistakes(), state.isWon());
    }

    public GameSnapshot snapshot() {
        List<String> slots = new ArrayList<>();
        for (String s : state.inventory().slots()) slots.add(s == null ? "" : s);
        return new GameSnapshot(state.difficulty(), state.roomIndex(), state.timer().remainingMillis(),
                state.hintsUsed(), state.mistakes(), state.solvedPuzzles(), slots,
                state.journal().entries(), state.flags(), state.seed());
    }

    /** Rebuilds a game from a snapshot, validating every field. */
    public static GameController restore(GameSnapshot s) throws InvalidSaveException {
        if (s == null || s.difficulty() == null) throw new InvalidSaveException("missing difficulty");
        GameContent content = GameContent.create(s.difficulty(), s.seed());
        if (s.roomIndex() < 0 || s.roomIndex() >= content.roomCount()) {
            throw new InvalidSaveException("room index out of range: " + s.roomIndex());
        }
        if (s.remainingMillis() <= 0 || s.remainingMillis() > s.difficulty().timeLimitMillis()) {
            throw new InvalidSaveException("invalid remaining time");
        }
        if (s.hintsUsed() < 0 || s.hintsUsed() > s.difficulty().hints() || s.mistakes() < 0) {
            throw new InvalidSaveException("invalid counters");
        }
        if (s.inventorySlots().size() != Inventory.CAPACITY) throw new InvalidSaveException("bad inventory size");

        GameState st = new GameState(s.difficulty(), s.remainingMillis(), s.seed());
        st.setRoomIndex(s.roomIndex());
        st.setHintsUsed(s.hintsUsed());
        st.setMistakes(s.mistakes());
        for (String id : s.solvedPuzzles()) {
            Puzzle p = content.puzzle(id).orElseThrow(() -> new InvalidSaveException("unknown puzzle " + id));
            int roomOfPuzzle = content.rooms().indexOf(content.roomOfPuzzle(id).orElseThrow());
            if (roomOfPuzzle > s.roomIndex()) throw new InvalidSaveException("puzzle from a future room: " + id);
            p.markSolved();
            st.markSolved(id);
        }
        // Every puzzle in an earlier room must be solved, or the save is inconsistent.
        for (int i = 0; i < s.roomIndex(); i++) {
            for (Puzzle p : content.room(i).puzzles()) {
                if (!st.isSolved(p.id())) throw new InvalidSaveException("earlier room incomplete");
            }
        }
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < s.inventorySlots().size(); i++) {
            String item = s.inventorySlots().get(i);
            if (item == null || item.isEmpty()) continue;
            if (!ItemCatalog.exists(item) || !seen.add(item)) throw new InvalidSaveException("bad item " + item);
            st.inventory().put(i, item);
        }
        for (String c : s.journal()) {
            if (content.clue(c).isEmpty()) throw new InvalidSaveException("unknown clue " + c);
            st.journal().record(c);
        }
        for (String f : s.flags()) {
            if (!ID.matcher(f).matches()) throw new InvalidSaveException("bad flag " + f);
            st.setFlag(f);
        }
        return new GameController(content, st);
    }

    public Optional<Clue> clue(String id) { return content.clue(id); }

    // ------------------------------------------------------------------ helpers

    private void fire(Consumer<GameListener> event) {
        for (GameListener l : listeners) event.accept(l);
    }

    private static String takenFlag(String itemId) { return "taken." + itemId; }
    private static String visitedFlag(String hotspotId) { return "seen." + hotspotId; }
}
