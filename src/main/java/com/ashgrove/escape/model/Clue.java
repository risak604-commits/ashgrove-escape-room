package com.ashgrove.escape.model;

import java.util.Objects;

/** A piece of written evidence that is recorded in the journal once discovered. */
public record Clue(String id, String title, String text, boolean redHerring) {
    public Clue {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(text, "text");
    }
}
