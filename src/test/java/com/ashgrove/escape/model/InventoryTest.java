package com.ashgrove.escape.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InventoryTest {
    @Test
    void addsUntilFullAndRejectsDuplicates() {
        Inventory inv = new Inventory();
        for (int i = 0; i < Inventory.CAPACITY; i++) assertTrue(inv.add("item" + i));
        assertTrue(inv.isFull());
        assertFalse(inv.add("extra"));
        assertFalse(inv.add("item0"), "duplicates are rejected");
        assertEquals(8, inv.items().size());
    }

    @Test
    void removeFreesTheSlotAndAddReusesIt() {
        Inventory inv = new Inventory();
        inv.add("a");
        inv.add("b");
        inv.add("c");
        assertTrue(inv.remove("b"));
        assertEquals(-1, inv.slotOf("b"));
        inv.add("d");
        assertEquals(1, inv.slotOf("d"), "first free slot is reused");
    }

    @Test
    void swapReordersSlots() {
        Inventory inv = new Inventory();
        inv.add("a");
        inv.swap(0, 5);
        assertEquals(5, inv.slotOf("a"));
        assertTrue(inv.get(0).isEmpty());
        assertThrows(IndexOutOfBoundsException.class, () -> inv.swap(0, 8));
    }
}
