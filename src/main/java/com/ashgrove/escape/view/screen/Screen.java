package com.ashgrove.escape.view.screen;

import javafx.scene.Parent;
import javafx.scene.input.KeyEvent;

/** A full screen or an overlay managed by the SceneManager. */
public interface Screen {
    Parent root();

    default void onShow() { }

    default void onHide() { }

    /** Returns true if the key was handled. */
    default boolean handleKey(KeyEvent e) { return false; }
}
