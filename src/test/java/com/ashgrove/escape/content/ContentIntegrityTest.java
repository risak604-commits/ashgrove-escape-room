package com.ashgrove.escape.content;

import com.ashgrove.escape.model.Clue;
import com.ashgrove.escape.model.Difficulty;
import com.ashgrove.escape.puzzle.CombinationPuzzle;
import com.ashgrove.escape.puzzle.Puzzle;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Structural checks on every room at every difficulty. */
class ContentIntegrityTest {

    @ParameterizedTest
    @EnumSource(Difficulty.class)
    void everyReferenceResolves(Difficulty d) {
        GameContent content = GameContent.create(d, 7);
        assertEquals(3, content.roomCount());
        assertEquals(12, content.totalPuzzles());
        for (RoomDefinition room : content.rooms()) {
            assertEquals(4, room.puzzles().size(), room.id() + " has four puzzles");
            for (Hotspot h : room.hotspots()) {
                assertTrue(h.x() >= 0 && h.y() >= 60 && h.x() + h.w() <= 1280 && h.y() + h.h() <= 640,
                        h.id() + " sits inside the playfield");
                switch (h.action()) {
                    case HotspotAction.Examine e -> assertNotNull(room.clues().get(e.clueId()), h.id());
                    case HotspotAction.PickUp p -> assertTrue(ItemCatalog.exists(p.itemId()), h.id());
                    case HotspotAction.OpenPuzzle o -> {
                        assertTrue(room.puzzle(o.puzzleId()).isPresent(), h.id());
                        if (o.unlockItem() != null) assertTrue(ItemCatalog.exists(o.unlockItem()));
                    }
                    case HotspotAction.UseItem u -> {
                        assertTrue(ItemCatalog.exists(u.itemId()));
                        assertNotNull(room.clues().get(u.revealedClueId()));
                    }
                    case HotspotAction.Exit x -> {
                        if (x.requiredItem() != null) assertTrue(ItemCatalog.exists(x.requiredItem()));
                    }
                }
            }
            for (Puzzle p : room.puzzles()) {
                assertTrue(p.hints().size() >= 2, p.id() + " has progressive hints");
                assertEquals(p.hints().size(), new HashSet<>(p.hints()).size(), p.id() + " hints differ");
                Reward r = room.reward(p.id());
                r.items().forEach(i -> assertTrue(ItemCatalog.exists(i), i));
                r.clues().forEach(c -> assertNotNull(room.clues().get(c), c));
                boolean opened = room.hotspots().stream().anyMatch(h -> h.action() instanceof HotspotAction.OpenPuzzle o
                        && o.puzzleId().equals(p.id()));
                assertTrue(opened || p instanceof CombinationPuzzle, p.id() + " can be reached");
            }
            assertTrue(room.hotspots().stream().anyMatch(h -> h.action() instanceof HotspotAction.Exit), "exit in " + room.id());
        }
    }

    @ParameterizedTest
    @EnumSource(Difficulty.class)
    void combinationInputsAreObtainableInTheirRoom(Difficulty d) {
        GameContent content = GameContent.create(d, 7);
        for (RoomDefinition room : content.rooms()) {
            Set<String> obtainable = new HashSet<>();
            room.hotspots().forEach(h -> {
                if (h.action() instanceof HotspotAction.PickUp p) obtainable.add(p.itemId());
            });
            room.puzzles().forEach(p -> obtainable.addAll(room.reward(p.id()).items()));
            for (CombinationPuzzle c : room.combinations()) {
                assertTrue(obtainable.contains(c.itemA()), c.itemA());
                assertTrue(obtainable.contains(c.itemB()), c.itemB());
            }
        }
    }

    @ParameterizedTest
    @EnumSource(Difficulty.class)
    void redHerringsAppearOnlyOnHard(Difficulty d) {
        GameContent content = GameContent.create(d, 7);
        long herrings = content.rooms().stream().flatMap(r -> r.hotspots().stream()).filter(Hotspot::redHerring).count();
        if (d.redHerrings()) {
            assertEquals(6, herrings, "two false leads per room");
        } else {
            assertEquals(0, herrings);
        }
        for (RoomDefinition room : content.rooms()) {
            for (Hotspot h : room.hotspots()) {
                if (!h.redHerring()) continue;
                if (h.action() instanceof HotspotAction.Examine e) assertTrue(room.clues().get(e.clueId()).redHerring());
                if (h.action() instanceof HotspotAction.PickUp p) assertTrue(ItemCatalog.get(p.itemId()).redHerring());
            }
        }
        for (RoomDefinition room : content.rooms()) {
            for (Clue c : room.clues().values()) {
                boolean referencedByHerringOnly = room.hotspots().stream().anyMatch(h -> h.redHerring()
                        && h.action() instanceof HotspotAction.Examine e && e.clueId().equals(c.id()));
                if (c.redHerring()) assertTrue(!d.redHerrings() || referencedByHerringOnly, c.id());
            }
        }
    }
}
