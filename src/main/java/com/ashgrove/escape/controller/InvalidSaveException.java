package com.ashgrove.escape.controller;

/** Thrown when a save cannot be restored because it is corrupt or from an incompatible version. */
public class InvalidSaveException extends Exception {
    private static final long serialVersionUID = 1L;

    public InvalidSaveException(String message) {
        super(message);
    }

    public InvalidSaveException(String message, Throwable cause) {
        super(message, cause);
    }
}
