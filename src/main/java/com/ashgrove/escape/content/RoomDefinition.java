package com.ashgrove.escape.content;

import com.ashgrove.escape.model.Clue;
import com.ashgrove.escape.puzzle.CombinationPuzzle;
import com.ashgrove.escape.puzzle.Puzzle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Data-only description of a room: hotspots, puzzles (in intended order), rewards and clues. */
public final class RoomDefinition {
    private final String id;
    private final String title;
    private final String chapter;
    private final List<String> arrivalText;
    private final String musicId;
    private final List<Hotspot> hotspots = new ArrayList<>();
    private final Map<String, Puzzle> puzzles = new LinkedHashMap<>();
    private final Map<String, Reward> rewards = new LinkedHashMap<>();
    private final Map<String, Clue> clues = new LinkedHashMap<>();

    public RoomDefinition(String id, String title, String chapter, List<String> arrivalText, String musicId) {
        this.id = id;
        this.title = title;
        this.chapter = chapter;
        this.arrivalText = List.copyOf(arrivalText);
        this.musicId = musicId;
    }

    public RoomDefinition hotspot(Hotspot h) {
        if (hotspots.stream().anyMatch(o -> o.id().equals(h.id()))) {
            throw new IllegalArgumentException("duplicate hotspot " + h.id());
        }
        hotspots.add(h);
        return this;
    }

    public RoomDefinition puzzle(Puzzle p, Reward reward) {
        if (puzzles.putIfAbsent(p.id(), p) != null) throw new IllegalArgumentException("duplicate puzzle " + p.id());
        rewards.put(p.id(), reward);
        return this;
    }

    public RoomDefinition clue(Clue c) {
        if (clues.putIfAbsent(c.id(), c) != null) throw new IllegalArgumentException("duplicate clue " + c.id());
        return this;
    }

    public String id() { return id; }
    public String title() { return title; }
    public String chapter() { return chapter; }
    public List<String> arrivalText() { return arrivalText; }
    public String musicId() { return musicId; }
    public List<Hotspot> hotspots() { return Collections.unmodifiableList(hotspots); }
    public List<Puzzle> puzzles() { return List.copyOf(puzzles.values()); }
    public Map<String, Clue> clues() { return Collections.unmodifiableMap(clues); }

    public Optional<Puzzle> puzzle(String puzzleId) { return Optional.ofNullable(puzzles.get(puzzleId)); }
    public Optional<Hotspot> hotspot(String hotspotId) {
        return hotspots.stream().filter(h -> h.id().equals(hotspotId)).findFirst();
    }
    public Reward reward(String puzzleId) {
        return rewards.getOrDefault(puzzleId, Reward.message("Solved."));
    }

    public List<CombinationPuzzle> combinations() {
        return puzzles.values().stream()
                .filter(CombinationPuzzle.class::isInstance)
                .map(CombinationPuzzle.class::cast)
                .toList();
    }

    /** Bounds of a hotspot, used by painters so art and click areas always line up. */
    public double[] rect(String hotspotId) {
        Hotspot h = hotspot(hotspotId).orElseThrow(() -> new IllegalArgumentException("no hotspot " + hotspotId));
        return new double[]{h.x(), h.y(), h.w(), h.h()};
    }
}
