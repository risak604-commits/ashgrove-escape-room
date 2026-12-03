package com.ashgrove.escape.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Ordered record of discovered clue ids. */
public final class Journal {
    private final Set<String> entries = new LinkedHashSet<>();

    /** Records a clue. Returns true if it was new. */
    public boolean record(String clueId) {
        return clueId != null && entries.add(clueId);
    }

    public boolean contains(String clueId) {
        return entries.contains(clueId);
    }

    public List<String> entries() {
        return Collections.unmodifiableList(new ArrayList<>(entries));
    }

    public int size() {
        return entries.size();
    }

    public void clear() {
        entries.clear();
    }
}
