package com.ashgrove.escape.app;

import javafx.application.Application;

/**
 * Plain entry point. Launching through a class that does not extend Application lets the
 * shaded (fat) jar start on the classpath without the JavaFX module-path check.
 */
public final class Launcher {
    private Launcher() {
    }

    public static void main(String[] args) {
        Application.launch(EscapeRoomApp.class, args);
    }
}
