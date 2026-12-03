package com.ashgrove.escape.puzzle;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Connect each wire to exactly one terminal, then verify the circuit. */
public final class WiringPuzzle extends AbstractPuzzle {
    private final List<String> wires;
    private final List<String> terminals;
    private final Map<String, String> solution;
    private final Map<String, String> connections = new LinkedHashMap<>();

    public WiringPuzzle(String id, String title, String prompt, List<String> hints,
                        List<String> wires, List<String> terminals, Map<String, String> solution) {
        super(id, title, prompt, hints);
        this.wires = List.copyOf(wires);
        this.terminals = List.copyOf(terminals);
        this.solution = Map.copyOf(solution);
        if (wires.size() != terminals.size() || !solution.keySet().containsAll(wires)
                || !terminals.containsAll(solution.values())) {
            throw new IllegalArgumentException("inconsistent wiring definition");
        }
    }

    @Override public PuzzleType type() { return PuzzleType.WIRING; }

    public List<String> wires() { return wires; }
    public List<String> terminals() { return terminals; }

    /** Connects a wire; any other wire already on that terminal is unplugged. */
    public void connect(String wire, String terminal) {
        if (isSolved()) return;
        if (!wires.contains(wire) || !terminals.contains(terminal)) {
            throw new IllegalArgumentException("unknown wire or terminal");
        }
        connections.entrySet().removeIf(e -> e.getValue().equals(terminal));
        connections.put(wire, terminal);
    }

    public void disconnect(String wire) {
        if (!isSolved()) connections.remove(wire);
    }

    public String terminalOf(String wire) {
        return connections.get(wire);
    }

    public Map<String, String> connections() {
        return Collections.unmodifiableMap(connections);
    }

    public boolean allConnected() {
        return connections.keySet().containsAll(wires);
    }

    /** Number of wires currently on their correct terminal (used for feedback). */
    public int correctCount() {
        int n = 0;
        for (var e : connections.entrySet()) {
            if (Objects.equals(solution.get(e.getKey()), e.getValue())) n++;
        }
        return n;
    }

    public AttemptResult verify() {
        if (isSolved()) return AttemptResult.ALREADY_SOLVED;
        if (!allConnected()) return AttemptResult.INVALID;
        return resolve(connections.equals(solution));
    }

    @Override
    public void markSolved() {
        super.markSolved();
        connections.clear();
        connections.putAll(solution);
    }

    @Override
    public void reset() {
        super.reset();
        connections.clear();
    }
}
