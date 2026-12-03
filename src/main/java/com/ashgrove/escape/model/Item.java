package com.ashgrove.escape.model;

import java.util.Objects;

/** An inventory item. Items are immutable; identity is the id. */
public record Item(String id, String name, String description, boolean redHerring) {
    public Item {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(description, "description");
    }
}
