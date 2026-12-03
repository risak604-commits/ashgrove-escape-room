package com.ashgrove.escape.content;

import com.ashgrove.escape.content.HotspotAction.Examine;
import com.ashgrove.escape.content.HotspotAction.Exit;
import com.ashgrove.escape.content.HotspotAction.OpenPuzzle;
import com.ashgrove.escape.content.HotspotAction.PickUp;
import com.ashgrove.escape.model.Clue;
import com.ashgrove.escape.model.Difficulty;
import com.ashgrove.escape.puzzle.CipherPuzzle;
import com.ashgrove.escape.puzzle.CombinationPuzzle;
import com.ashgrove.escape.puzzle.NumberLockPuzzle;
import com.ashgrove.escape.puzzle.PatternSequencePuzzle;

import java.util.List;

/** Chapter I: The Detective's Study. */
public final class StudyRoom {
    public static final String ID = "study";
    public static final String SAFE_OPEN = "study.safe_open";
    public static final String DOOR_UNLOCKED = "study.door_unlocked";

    private StudyRoom() {
    }

    public static RoomDefinition create(Difficulty difficulty, long seed) {
        RoomDefinition r = new RoomDefinition(ID, "The Detective's Study", "Chapter I",
                List.of("Thorne's study is exactly as he left it: lamp still warm, pipe ash on the blotter, "
                                + "and the door locked from the inside.",
                        "He was a careful man. If he hid his trail, he hid it for someone clever enough to follow."),
                "study");

        r.clue(new Clue("study_note", "Note in Thorne's Hand",
                "If anything happens to me, the safe holds the rest.\n\n"
                        + "I never trust numbers I might forget, so I trust books instead. "
                        + "Only the red volumes matter. Read their spines from left to right.\n\n— E.T.", false));
        r.clue(new Clue("study_books", "The Bookshelf",
                "Case files, atlases and battered novels. Four volumes are bound in red leather. "
                        + "From left to right, their spines are stamped:\n\n    III  ·  VIII  ·  I  ·  VI\n\n"
                        + "Every other book is green or brown.", false));
        r.clue(new Clue("study_letter", "Encrypted Letter",
                "Typed on Ashgrove Society paper and locked away in the safe:\n\n"
                        + "    VHDUFK  EHQHDWK  WKH  OLJKWKRXVH\n\n"
                        + "Thorne has pencilled in the margin: \"Vesper's people still use the old brass disk.\"", false));
        r.clue(new Clue("study_disk", "Brass Cipher Disk",
                "Two alphabet rings, one inside the other. A brass pointer pins the outer A "
                        + "against the inner D, so every letter is shifted three places along.", false));
        r.clue(new Clue("study_diary", "Thorne's Diary",
                "\"Ravenscar lighthouse. Vesper keeps her laboratory beneath it, I'm certain of it now.\n\n"
                        + "I've locked my map in the cabinet that obeys nature's spiral: "
                        + "each number is the sum of the two before it.\n\n"
                        + "I've also split my door key. The bow hangs with my coat.\"", false));
        r.clue(new Clue("study_photo", "Framed Photograph",
                "Thorne stands beside a tall woman in a laboratory coat. The caption reads: "
                        + "\"Dr. Helena Vesper, Ashgrove Society, 1929.\" Someone has drawn a circle around her face in ink.", false));
        r.clue(new Clue("study_sticky", "Sticky Note",
                "Scrawled on the lampshade: \"SAFE = 1931? His birth year?\"\n\nThe handwriting isn't Thorne's.", true));

        r.puzzle(new NumberLockPuzzle("study_safe", "The Wall Safe",
                        "Behind the painting is a heavy safe with four brass dials.",
                        List.of("Thorne left a note on his desk about where he hides numbers.",
                                "Look at the red books on the shelf. Their Roman numerals, left to right: III, VIII, I, VI."),
                        "3816"),
                new Reward(List.of("key_blade"), List.of("study_letter"), List.of(SAFE_OPEN),
                        "The safe swings open. Inside: half of a broken key and a typed letter in gibberish."));

        r.puzzle(new CipherPuzzle("study_cipher", "Thorne's Diary",
                        "The diary's word lock takes ten letters. Turn the cipher disk to decode the letter, "
                                + "then enter the place it names.",
                        List.of("The cipher disk on the desk shows the shift: A becomes D.",
                                "Shift every letter of the letter back by three: V→S, H→E, D→A... "
                                        + "The last word names a building on the coast."),
                        "SEARCH BENEATH THE LIGHTHOUSE", 3, "LIGHTHOUSE"),
                new Reward(List.of(), List.of("study_diary"), List.of("study.diary_open"),
                        "The word lock clicks open. Thorne's last entries are about the lighthouse."));

        List<String> numbers = List.of("10", "11", "13", "15", "16", "21", "24", "34");
        r.puzzle(new PatternSequencePuzzle("study_spiral", "The Spiral Cabinet",
                        "A cabinet carved with a nautilus shell. Complete the sequence on its brass rollers.",
                        List.of("Thorne's diary describes this cabinet.",
                                "Each number is the sum of the two before it: 5 + 8 = 13, then 8 + 13 = 21."),
                        List.of("1", "1", "2", "3", "5", "8"), List.of("13", "21"), numbers, false),
                new Reward(List.of("lighthouse_map"), List.of(), List.of("study.cabinet_open"),
                        "The rollers turn and the cabinet opens. Inside lies Thorne's map of the Ravenscar coast."));

        r.puzzle(new CombinationPuzzle("study_key", "The Broken Key",
                        "Thorne split his door key in two.",
                        List.of("You need both halves of the key: one was in the safe, one in Thorne's coat.",
                                "Drag the Key Bow onto the Key Blade in your inventory to rejoin them."),
                        "key_bow", "key_blade", "brass_key"),
                Reward.message("The two halves lock together. You now have the Brass Key."));

        r.hotspot(Hotspot.of("door", "Study Door", 40, 110, 150, 360,
                new Exit("brass_key", "Locked. Thorne kept the only key, and the keyhole is solid brass.",
                        "The Brass Key turns with a heavy clunk.")));
        r.hotspot(Hotspot.of("coat", "Thorne's Coat", 212, 150, 78, 320,
                new PickUp("key_bow", "In the coat pocket, wrapped in a handkerchief: the bow of a broken brass key.")));
        r.hotspot(Hotspot.of("safe", "Painting / Wall Safe", 520, 100, 170, 170, new OpenPuzzle("study_safe")));
        r.hotspot(Hotspot.of("photo", "Framed Photograph", 722, 196, 86, 66, new Examine("study_photo")));
        r.hotspot(Hotspot.of("bookshelf", "Bookshelf", 880, 70, 330, 350, new Examine("study_books")));
        r.hotspot(Hotspot.of("note", "Note on the Desk", 418, 392, 84, 46, new Examine("study_note")));
        r.hotspot(Hotspot.of("disk", "Cipher Disk", 556, 382, 96, 56, new Examine("study_disk")));
        r.hotspot(Hotspot.of("diary", "Locked Diary", 690, 388, 110, 50,
                new OpenPuzzle("study_cipher", SAFE_OPEN,
                        "A leather diary with a ten-letter brass word lock. You have no idea what word Thorne chose... yet.")));
        r.hotspot(Hotspot.of("cabinet", "Spiral Cabinet", 960, 440, 230, 180, new OpenPuzzle("study_spiral")));
        if (difficulty.redHerrings()) {
            r.hotspot(Hotspot.of("sticky", "Sticky Note", 372, 318, 58, 44, new Examine("study_sticky")).herring());
            r.hotspot(Hotspot.of("rusty", "Rusty Key", 300, 566, 64, 40,
                    new PickUp("rusty_key", "Half-buried in the rug's fringe: a rusty old key.")).herring());
        }
        return r;
    }
}
