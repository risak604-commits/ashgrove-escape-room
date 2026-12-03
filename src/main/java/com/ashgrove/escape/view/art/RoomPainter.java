package com.ashgrove.escape.view.art;

import com.ashgrove.escape.content.RoomDefinition;
import com.ashgrove.escape.model.GameState;
import javafx.scene.canvas.GraphicsContext;

/** Paints a room. Static art is repainted when state changes; ambient art every frame. */
public interface RoomPainter {
    void paint(GraphicsContext g, RoomDefinition room, GameState state);

    /** Animated lighting/particles on a transparent layer; {@code t} is seconds since the room opened. */
    void paintAmbient(GraphicsContext g, double t, GameState state);

    /** Whether the room is dark and the lantern cone should follow the mouse. */
    default boolean isDark(GameState state) { return false; }

    static RoomPainter forRoom(String roomId) {
        return switch (roomId) {
            case "study" -> new StudyPainter();
            case "lab" -> new LabPainter();
            case "tomb" -> new TombPainter();
            default -> throw new IllegalArgumentException("no painter for " + roomId);
        };
    }
}
