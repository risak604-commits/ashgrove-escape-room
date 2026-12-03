package com.ashgrove.escape.content;

import java.util.List;

/** Narrative text for the intro, ending and failure screens. */
public final class Story {
    private Story() {
    }

    public static final String TITLE = "The Ashgrove Affair";

    public static final List<String> INTRO = List.of(
            "TELEGRAM — LONDON — 14 OCTOBER 1931\n\n"
                    + "INSPECTOR E. THORNE MISSING THREE NIGHTS STOP STUDY FOUND LOCKED FROM WITHIN STOP "
                    + "YARD WILL NOT ACT STOP YOU ARE HIS APPRENTICE STOP FIND HIM STOP",
            "For a year Thorne had been watching the Ashgrove Society, a circle of wealthy scientists "
                    + "who were rumoured to be hunting an elixir older than the pharaohs.",
            "Three nights ago he went into his study and never came out.\n\n"
                    + "You have the spare key to the building, a lantern, and whatever he left behind.\n\n"
                    + "The clock is already running.");

    public static final List<String> ENDING = List.of(
            "The lid grinds aside. There is no queen inside the sarcophagus.\n\n"
                    + "Inspector Elias Thorne is lying there, bound, pale and very much alive.",
            "\"Vesper,\" he croaks as you cut him free. \"She found the elixir and drank it in front of me. "
                    + "Then she sealed me in with the queen's dust and left me for dead.\"",
            "\"She's sailing for Cairo on the morning tide.\" He takes your hand and stands, unsteady. "
                    + "\"Well done, my friend. The Ashgrove Affair is far from over... and we're going after her.\"");

    public static final String LOSE =
            "Your lantern gutters and dies. In the darkness you hear stone settle and a distant door seal shut.\n\n"
                    + "Thorne's trail has gone cold. But the truth is still down there, waiting for a sharper mind "
                    + "and a steadier hand.";

    public static final List<String> CREDITS = List.of(
            "DIGITAL ESCAPE ROOM",
            "The Ashgrove Affair",
            "",
            "Game Design & Programming",
            "The Ashgrove Studio",
            "",
            "Art Direction",
            "Every scene, prop and glyph painted in code with JavaFX",
            "",
            "Music & Sound",
            "Procedurally synthesised in pure Java",
            "",
            "Built with",
            "Java 21 · JavaFX · SQLite · JUnit 5",
            "",
            "Characters",
            "Inspector Elias Thorne",
            "Dr. Helena Vesper",
            "Queen Nefer-Ankh",
            "and you, the Apprentice",
            "",
            "Thank you for playing.");
}
