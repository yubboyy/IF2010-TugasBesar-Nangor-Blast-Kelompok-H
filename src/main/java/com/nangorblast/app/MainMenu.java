package com.nangorblast.app;

import com.nangorblast.core.InvalidInputException;
import com.nangorblast.input.KeyInput;

import java.util.Arrays;
import java.util.List;

/** Main menu choices (F09.1): number keys only, anything else is an invalid choice (F09.1.2.6). */
enum MainMenu {
    START_GAME("Start Game"),
    TWO_PLAYERS("2 Players (Co-op)"), // B04 Local Multiplayer
    HOW_TO_PLAY("How to Play"),
    MAP_MAKER("Map Maker"),
    EXIT("Exit");

    private final String label;

    MainMenu(String label) {
        this.label = label;
    }

    static List<String> labels() {
        return Arrays.stream(values()).map(option -> option.label).toList();
    }

    /** Turns a key into a menu choice, or explains why it is not one. */
    static MainMenu choose(KeyInput key) throws InvalidInputException {
        if (key.type() != KeyInput.Type.CHARACTER) {
            throw new InvalidInputException("Use the number keys 1-" + values().length + " to choose.");
        }
        char c = key.character();
        int index = c - '1';
        if (index < 0 || index >= values().length) {
            throw new InvalidInputException("'" + c + "' is not a menu option. Press 1-" + values().length + ".");
        }
        return values()[index];
    }
}
