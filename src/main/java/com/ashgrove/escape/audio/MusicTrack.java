package com.ashgrove.escape.audio;

/** Background music tracks. Room definitions refer to them by id. */
public enum MusicTrack {
    MENU("menu"), STUDY("study"), LAB("lab"), TOMB("tomb"), ENDING("ending");

    private final String id;

    MusicTrack(String id) { this.id = id; }

    public String id() { return id; }

    public static MusicTrack byId(String id) {
        for (MusicTrack t : values()) if (t.id.equals(id)) return t;
        return MENU;
    }
}
