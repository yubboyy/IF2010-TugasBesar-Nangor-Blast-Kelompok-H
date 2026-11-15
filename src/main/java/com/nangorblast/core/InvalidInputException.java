package com.nangorblast.core;

/** A menu choice that isn't one of the options. The menu shows the message and asks again (F09.1.2.6). */
public class InvalidInputException extends GameException {

    private static final long serialVersionUID = 1L;

    public InvalidInputException(String message) {
        super(message);
    }
}
