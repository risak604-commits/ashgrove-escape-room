package com.ashgrove.escape.content;

import com.ashgrove.escape.model.Item;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Every item in the game. */
public final class ItemCatalog {
    private static final Map<String, Item> ITEMS = new LinkedHashMap<>();

    static {
        add("key_bow", "Key Bow", "The ornate handle of a brass key, snapped cleanly at the neck. "
                + "The break looks deliberate.", false);
        add("key_blade", "Key Blade", "The toothed blade of a brass key. Its broken end would fit a matching bow.", false);
        add("brass_key", "Brass Key", "Thorne's study key, whole again. The bow and blade lock together with a click.", false);
        add("lighthouse_map", "Lighthouse Map", "A hand-drawn chart of the Ravenscar coast. A cross in red ink "
                + "marks the old lighthouse, and an arrow points down.", false);
        add("rusty_key", "Rusty Key", "A key corroded almost to nothing. It doesn't look like it fits anything here.", true);
        add("lamp_housing", "Lamp Housing", "A brass lamp body with a violet glass lens and an empty bulb socket.", false);
        add("uv_bulb", "UV Bulb", "A dark violet bulb etched 'WOOD'S GLASS - ULTRA-VIOLET'.", false);
        add("uv_lamp", "UV Lamp", "A working ultraviolet lamp. Invisible inks will glow beneath its light.", false);
        add("phosphor", "Phosphor Powder", "A jar of faintly glowing powder. Pretty, but it reacts to nothing here.", true);
        add("golden_wings", "Golden Wings", "Hammered gold wings with an empty socket at their centre.", false);
        add("scarab_amulet", "Scarab Amulet", "A lapis-lazuli scarab with a short golden peg beneath it.", false);
        add("winged_scarab", "Winged Scarab", "The royal seal-key of Queen Nefer-Ankh, wings spread wide.", false);
        add("clay_shard", "Clay Shard", "A broken piece of pottery covered in meaningless scratches.", true);
    }

    private ItemCatalog() {
    }

    private static void add(String id, String name, String desc, boolean herring) {
        ITEMS.put(id, new Item(id, name, desc, herring));
    }

    public static Optional<Item> find(String id) {
        return Optional.ofNullable(id == null ? null : ITEMS.get(id));
    }

    public static Item get(String id) {
        return find(id).orElseThrow(() -> new IllegalArgumentException("unknown item " + id));
    }

    public static boolean exists(String id) {
        return id != null && ITEMS.containsKey(id);
    }

    public static Map<String, Item> all() {
        return Map.copyOf(ITEMS);
    }
}
