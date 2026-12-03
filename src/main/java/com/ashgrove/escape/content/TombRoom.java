package com.ashgrove.escape.content;

import com.ashgrove.escape.content.HotspotAction.Examine;
import com.ashgrove.escape.content.HotspotAction.Exit;
import com.ashgrove.escape.content.HotspotAction.OpenPuzzle;
import com.ashgrove.escape.content.HotspotAction.PickUp;
import com.ashgrove.escape.model.Clue;
import com.ashgrove.escape.model.Difficulty;
import com.ashgrove.escape.puzzle.CombinationPuzzle;
import com.ashgrove.escape.puzzle.NumberLockPuzzle;
import com.ashgrove.escape.puzzle.PatternSequencePuzzle;
import com.ashgrove.escape.puzzle.RiddlePuzzle;

import java.util.List;

/** Chapter III: The Ancient Tomb. */
public final class TombRoom {
    public static final String ID = "tomb";
    public static final String SCARAB_PLACED = "tomb.scarab_placed";
    public static final String SEAL_OPEN = "tomb.seal_open";

    public static final List<String> RA_GLYPHS = List.of("SUNRISE", "NOON", "SUNSET", "NIGHT");

    private TombRoom() {
    }

    public static RoomDefinition create(Difficulty difficulty, long seed) {
        RoomDefinition r = new RoomDefinition(ID, "The Ancient Tomb", "Chapter III",
                List.of("The stair ends in a chamber cut from living rock, far older than the lighthouse above it.",
                        "Torches still burn here. Someone lit them recently."),
                "tomb");

        r.clue(new Clue("tomb_hands", "Worn Glyph",
                "Carved at the Sphinx's feet, with a modern translation scratched beside it:\n\n"
                        + "\"The answer rests in your own hands.\"", false));
        r.clue(new Clue("tomb_mural", "Mural of Ra",
                "Ra sails his solar barque across the sky in four stages:\n\n"
                        + "    SUNRISE  →  NOON  →  SUNSET  →  NIGHT\n\n"
                        + "and is then reborn at sunrise.", false));
        r.clue(new Clue("tomb_lintel", "Carved Lintel",
                "Above the glyph wall: \"Here the journey is read as the dead read it: in reverse.\"", false));
        r.clue(new Clue("tomb_papyrus", "Papyrus Scroll",
                "\"The four sons of Horus guard the queen's seal in the order of their birth: "
                        + "IMSETY, HAPI, DUAMUTEF, QEBEHSENUEF.\n\nCount what each one keeps.\"", false));
        r.clue(new Clue("tomb_plaque", "Bronze Plaque",
                "Imsety wears the face of a man.\nHapi, the baboon.\nDuamutef, the jackal.\nQebehsenuef, the falcon.", false));
        r.clue(new Clue("tomb_jar_falcon", "Falcon-headed Jar", "A jar with a falcon's head. Nine notches are cut into its rim.", false));
        r.clue(new Clue("tomb_jar_human", "Human-headed Jar", "A jar with a man's head. Four notches are cut into its rim.", false));
        r.clue(new Clue("tomb_jar_jackal", "Jackal-headed Jar", "A jar with a jackal's head. Two notches are cut into its rim.", false));
        r.clue(new Clue("tomb_jar_baboon", "Baboon-headed Jar", "A jar with a baboon's head. Seven notches are cut into its rim.", false));
        r.clue(new Clue("tomb_graffiti", "Explorer's Graffiti",
                "Scratched in English: \"The jars read left to right! — R.H. 1898\"", true));

        r.puzzle(new RiddlePuzzle("tomb_riddle", "The Sphinx",
                        "The Sphinx's stone lips move: speak the answer.",
                        List.of("Read the worn glyph at the Sphinx's feet, then check what you're carrying.",
                                "Cities, mountains and water, all drawn on paper. Like the one in your inventory."),
                        "I have cities, but no houses.\nI have mountains, but no stone.\n"
                                + "I have water, but no fish.\nWhat am I?",
                        List.of("MAP", "CHART", "ATLAS")),
                new Reward(List.of("golden_wings"), List.of(), List.of("tomb.sphinx"),
                        "\"Wise one, pass.\" A hidden niche slides open in the plinth. Inside rest two golden wings."));

        r.puzzle(new PatternSequencePuzzle("tomb_glyphs", "The Glyph Wall",
                        "Carved suns and moons march across the wall. Complete the procession.",
                        List.of("The Mural of Ra shows the order of his journey, and the lintel says how to read it.",
                                "Walk Ra's path backwards: Sunrise, Night, Sunset, Noon, Sunrise... what comes next?"),
                        List.of("SUNRISE", "NIGHT", "SUNSET", "NOON", "SUNRISE"),
                        List.of("NIGHT", "SUNSET"), RA_GLYPHS, true),
                new Reward(List.of("scarab_amulet"), List.of(), List.of("tomb.glyphs"),
                        "The final glyphs sink into the wall. A stone drawer slides out holding a lapis scarab."));

        r.puzzle(new CombinationPuzzle("tomb_scarab", "The Winged Scarab",
                        "A scarab with a peg, and wings with a socket.",
                        List.of("The golden wings have an empty socket at their centre.",
                                "Drag the Scarab Amulet onto the Golden Wings."),
                        "scarab_amulet", "golden_wings", "winged_scarab"),
                Reward.message("The scarab's peg slots into the wings. You hold the Winged Scarab, the queen's seal-key."));

        r.puzzle(new NumberLockPuzzle("tomb_seal", "The Canopic Seal",
                        "Four stone dials surround the scarab socket.",
                        List.of("The papyrus gives the order of the sons of Horus, and the plaque says which animal each one is.",
                                "Imsety (human) 4, Hapi (baboon) 7, Duamutef (jackal) 2, Qebehsenuef (falcon) 9."),
                        "4729"),
                new Reward(List.of(), List.of(), List.of(SEAL_OPEN),
                        "With a groan of stone on stone, the sarcophagus lid slides aside..."));

        r.hotspot(Hotspot.of("sphinx", "The Sphinx", 50, 170, 250, 400, new OpenPuzzle("tomb_riddle")));
        r.hotspot(Hotspot.of("hands", "Worn Glyph", 90, 574, 170, 48, new Examine("tomb_hands")));
        r.hotspot(Hotspot.of("mural", "Mural of Ra", 330, 80, 300, 180, new Examine("tomb_mural")));
        r.hotspot(Hotspot.of("glyphs", "Glyph Wall", 660, 80, 300, 180, new OpenPuzzle("tomb_glyphs")));
        r.hotspot(Hotspot.of("lintel", "Carved Lintel", 660, 266, 300, 36, new Examine("tomb_lintel")));
        r.hotspot(Hotspot.of("plaque", "Bronze Plaque", 990, 90, 200, 120, new Examine("tomb_plaque")));
        r.hotspot(Hotspot.of("papyrus", "Papyrus Scroll", 1010, 250, 150, 90, new Examine("tomb_papyrus")));
        r.hotspot(Hotspot.of("jar_falcon", "Falcon-headed Jar", 360, 470, 70, 120, new Examine("tomb_jar_falcon")));
        r.hotspot(Hotspot.of("jar_human", "Human-headed Jar", 450, 470, 70, 120, new Examine("tomb_jar_human")));
        r.hotspot(Hotspot.of("jar_jackal", "Jackal-headed Jar", 540, 470, 70, 120, new Examine("tomb_jar_jackal")));
        r.hotspot(Hotspot.of("jar_baboon", "Baboon-headed Jar", 630, 470, 70, 120, new Examine("tomb_jar_baboon")));
        r.hotspot(Hotspot.of("sarcophagus", "Sarcophagus", 760, 400, 470, 210,
                new OpenPuzzle("tomb_seal", SCARAB_PLACED,
                        "A scarab-shaped socket sits empty at the centre of four stone dials. Something must fit there.",
                        "winged_scarab", "The Winged Scarab clicks into the socket. The four dials grind free."))
                .hiddenIf(SEAL_OPEN));
        r.hotspot(Hotspot.of("chamber", "Open Sarcophagus", 760, 400, 470, 210,
                new Exit(null, "", "")).visibleIf(SEAL_OPEN));
        if (difficulty.redHerrings()) {
            r.hotspot(Hotspot.of("graffiti", "Explorer's Graffiti", 360, 300, 160, 60,
                    new Examine("tomb_graffiti")).herring());
            r.hotspot(Hotspot.of("shard", "Clay Shard", 320, 600, 60, 34,
                    new PickUp("clay_shard", "A broken shard of pottery. You keep it, just in case.")).herring());
        }
        return r;
    }
}
