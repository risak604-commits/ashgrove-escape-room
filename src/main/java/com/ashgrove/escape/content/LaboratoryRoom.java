package com.ashgrove.escape.content;

import com.ashgrove.escape.content.HotspotAction.Examine;
import com.ashgrove.escape.content.HotspotAction.Exit;
import com.ashgrove.escape.content.HotspotAction.OpenPuzzle;
import com.ashgrove.escape.content.HotspotAction.PickUp;
import com.ashgrove.escape.content.HotspotAction.UseItem;
import com.ashgrove.escape.model.Clue;
import com.ashgrove.escape.model.Difficulty;
import com.ashgrove.escape.puzzle.CombinationPuzzle;
import com.ashgrove.escape.puzzle.NumberLockPuzzle;
import com.ashgrove.escape.puzzle.SlidingTilePuzzle;
import com.ashgrove.escape.puzzle.WiringPuzzle;

import java.util.List;
import java.util.Map;

/** Chapter II: The Abandoned Laboratory. */
public final class LaboratoryRoom {
    public static final String ID = "lab";
    public static final String POWER = "lab.power";
    public static final String UV_REVEALED = "lab.uv";
    public static final String VAULT_OPEN = "lab.vault_open";

    private LaboratoryRoom() {
    }

    public static RoomDefinition create(Difficulty difficulty, long seed) {
        RoomDefinition r = new RoomDefinition(ID, "The Abandoned Laboratory", "Chapter II",
                List.of("Beneath Ravenscar lighthouse, a rusted hatch opens onto iron stairs. The air smells of "
                                + "ozone and old chemicals.",
                        "Dr. Vesper's laboratory is pitch dark. Your lantern catches glass, brass and a vault door."),
                "lab");

        r.clue(new Clue("lab_schematic", "Burnt Schematic",
                "Half the wiring diagram has burned away. What survives:\n\n"
                        + "  (a) RED runs to terminal III.\n"
                        + "  (b) BLUE sits directly above RED.\n"
                        + "  (c) GREEN is never on terminal I.\n\n"
                        + "The terminals are numbered I to IV from top to bottom.", false));
        r.clue(new Clue("lab_poster", "Periodic Table",
                "A stained chart of the elements. Some boxes are circled in pencil:\n\n"
                        + "  H  Hydrogen 01     C  Carbon 06\n"
                        + "  N  Nitrogen 07     O  Oxygen 08\n"
                        + "  Fe Iron 26         Cu Copper 29\n"
                        + "  Ag Silver 47       Au Gold 79\n"
                        + "  Hg Mercury 80", false));
        r.clue(new Clue("lab_uv", "Invisible Ink",
                "Under ultraviolet light, glowing letters appear across the slate:\n\n"
                        + "\"My vault remembers the Great Work in order: GOLD · IRON · CARBON. Two digits each.\"", false));
        r.clue(new Clue("lab_notes", "Vesper's Notebook",
                "\"The stair behind my vault goes down into the cliff. The lighthouse builders never knew what they "
                        + "had built on. Queen Nefer-Ankh's physicians sealed the elixir in the tomb with her.\n\n"
                        + "Thorne is getting close. Too close.\"", false));
        r.clue(new Clue("lab_oldcode", "Torn Memo",
                "\"Vault combination: 1-2-3-4-5-6.\"\n\nSomeone has scrawled CHANGED across it in red pencil.", true));

        r.puzzle(new WiringPuzzle("lab_wiring", "The Power Panel",
                        "Connect each cable to a terminal, then throw the switch. A wrong circuit will trip the breaker.",
                        List.of("The burnt schematic pinned beside the panel has three rules.",
                                "Red goes to III and Blue sits above it on II. Green can't use I, so it takes IV. Yellow gets I."),
                        List.of("RED", "BLUE", "YELLOW", "GREEN"), List.of("I", "II", "III", "IV"),
                        Map.of("RED", "III", "BLUE", "II", "YELLOW", "I", "GREEN", "IV")),
                new Reward(List.of(), List.of(), List.of(POWER),
                        "The generator coughs into life. The lights flicker on across the laboratory."));

        int shuffle = switch (difficulty) {
            case EASY -> 18;
            case MEDIUM -> 30;
            case HARD -> 46;
        };
        r.puzzle(new SlidingTilePuzzle("lab_tiles", "The Specimen Cabinet",
                        "The cabinet's lock is a sliding-tile picture. Slide the tiles to rebuild the image on the lid.",
                        List.of("Solve the top row first, then the left column, then the remaining four tiles.",
                                "Use the gap like a parking space: move tiles round in small loops instead of "
                                        + "pushing one tile across the board."),
                        3, shuffle, seed ^ 0x5EEDL),
                new Reward(List.of("uv_bulb"), List.of(), List.of("lab.cabinet_open"),
                        "The tiles lock into place and the cabinet opens. On a velvet cushion sits a violet bulb."));

        r.puzzle(new CombinationPuzzle("lab_uvlamp", "The Ultraviolet Lamp",
                        "A bulb with no lamp, and a lamp with no bulb.",
                        List.of("The UV bulb needs something to screw into.",
                                "Drag the UV Bulb onto the Lamp Housing from the workbench."),
                        "uv_bulb", "lamp_housing", "uv_lamp"),
                Reward.message("The bulb screws into the housing and glows a deep violet. You've made a UV Lamp."));

        r.puzzle(new NumberLockPuzzle("lab_vault", "Vesper's Vault",
                        "A round vault door with six numbered dials.",
                        List.of("Invisible ink on the chalkboard names three elements. You need a way to see it.",
                                "Gold 79, Iron 26, Carbon 06: the periodic table gives two digits for each."),
                        "792606"),
                new Reward(List.of(), List.of("lab_notes"), List.of(VAULT_OPEN),
                        "The bolts retract one by one. Behind the vault, a stone stair spirals down into the dark."));

        r.hotspot(Hotspot.of("panel", "Power Panel", 60, 150, 160, 250, new OpenPuzzle("lab_wiring")));
        r.hotspot(Hotspot.of("schematic", "Burnt Schematic", 250, 130, 120, 150, new Examine("lab_schematic")));
        r.hotspot(Hotspot.of("chalkboard", "Chalkboard", 410, 90, 360, 210,
                new UseItem("uv_lamp", UV_REVEALED,
                        "Old equations, mostly wiped away. The slate has a strange sheen, as if something "
                                + "was written there in ink you can't see.", "lab_uv", true)));
        r.hotspot(Hotspot.of("poster", "Periodic Table", 800, 90, 170, 210, new Examine("lab_poster")));
        r.hotspot(Hotspot.of("vault", "Vault Door", 1010, 110, 230, 360,
                new OpenPuzzle("lab_vault", POWER,
                        "The vault dials are frozen solid. Its magnetic bolts need power.")).hiddenIf(VAULT_OPEN));
        r.hotspot(Hotspot.of("tunnel", "Stairway into the Cliff", 1010, 110, 230, 360,
                new Exit(null, "", "")).visibleIf(VAULT_OPEN));
        r.hotspot(Hotspot.of("lamp", "Lamp Housing", 330, 372, 90, 58,
                new PickUp("lamp_housing", "A brass lamp body with an empty socket. You take it.")));
        r.hotspot(Hotspot.of("specimen", "Specimen Cabinet", 820, 330, 160, 280,
                new OpenPuzzle("lab_tiles", POWER,
                        "The cabinet's electromagnetic lock is dead. Nothing here will move without power.")));
        if (difficulty.redHerrings()) {
            r.hotspot(Hotspot.of("oldcode", "Torn Memo", 262, 300, 80, 58, new Examine("lab_oldcode")).herring());
            r.hotspot(Hotspot.of("phosphor", "Glowing Jar", 540, 375, 60, 55,
                    new PickUp("phosphor", "A jar of faintly glowing powder. You pocket it.")).herring());
        }
        return r;
    }
}
