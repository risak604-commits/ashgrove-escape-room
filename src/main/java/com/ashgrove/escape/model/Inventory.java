package com.ashgrove.escape.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** Fixed-size, slot-based inventory of item ids. Empty slots hold null. */
public final class Inventory {
    public static final int CAPACITY = 8;

    private final String[] slots = new String[CAPACITY];

    /** Adds the item to the first free slot. Returns false if full or already present. */
    public boolean add(String itemId) {
        if (itemId == null || contains(itemId)) return false;
        for (int i = 0; i < CAPACITY; i++) {
            if (slots[i] == null) {
                slots[i] = itemId;
                return true;
            }
        }
        return false;
    }

    /** Places an item into a specific slot (used when restoring saves). */
    public void put(int slot, String itemId) {
        checkSlot(slot);
        slots[slot] = itemId;
    }

    public boolean remove(String itemId) {
        int slot = slotOf(itemId);
        if (slot < 0) return false;
        slots[slot] = null;
        return true;
    }

    public boolean contains(String itemId) {
        return slotOf(itemId) >= 0;
    }

    public int slotOf(String itemId) {
        if (itemId == null) return -1;
        for (int i = 0; i < CAPACITY; i++) {
            if (itemId.equals(slots[i])) return i;
        }
        return -1;
    }

    public Optional<String> get(int slot) {
        checkSlot(slot);
        return Optional.ofNullable(slots[slot]);
    }

    /** Swaps the contents of two slots (drag to reorder). */
    public void swap(int a, int b) {
        checkSlot(a);
        checkSlot(b);
        String t = slots[a];
        slots[a] = slots[b];
        slots[b] = t;
    }

    public boolean isFull() {
        return freeSlots() == 0;
    }

    public int freeSlots() {
        int n = 0;
        for (String s : slots) if (s == null) n++;
        return n;
    }

    /** Snapshot of the slots in order; nulls for empty slots. */
    public List<String> slots() {
        return Collections.unmodifiableList(Arrays.asList(slots.clone()));
    }

    public List<String> items() {
        List<String> out = new ArrayList<>();
        for (String s : slots) if (s != null) out.add(s);
        return out;
    }

    public void clear() {
        Arrays.fill(slots, null);
    }

    private static void checkSlot(int slot) {
        if (slot < 0 || slot >= CAPACITY) {
            throw new IndexOutOfBoundsException("slot " + slot);
        }
    }
}
