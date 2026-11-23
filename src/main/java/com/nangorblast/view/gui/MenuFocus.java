package com.nangorblast.view.gui;

import java.util.List;
import java.util.Optional;

import com.nangorblast.input.KeyInput;

/**
 * Which button of the menu on screen is lit, so the window's menus also work with the up and down arrows
 * and Enter. Enter is turned into the lit button's number, so every menu still only takes numbers (F09.1.2)
 * and no menu code had to change. A different menu starts with its first button lit.
 *
 * <p>Used by the LibGDX thread only: the input reads and moves it, the painters draw it.
 */
final class MenuFocus {

    private List<String> options = List.of();
    private int lit;

    /** The options of the menu on this screen, or an empty list when there is none to move through. */
    static List<String> optionsOf(GuiScreen screen) {
        return switch (screen) {
            case GuiScreen.Menu menu -> menu.options();
            case GuiScreen.Pause pause -> pause.options();
            case GuiScreen.Maker maker -> maker.frame().menuOptions(); // empty while editing
            default -> List.of();
        };
    }

    /** Called every frame with the screen that is showing. */
    void follow(GuiScreen screen) {
        List<String> showing = optionsOf(screen);
        if (!showing.equals(options)) {
            options = showing;
            lit = 0;
        }
    }

    boolean active() {
        return !options.isEmpty();
    }

    /** The lit button, counted from 0, or -1 when no menu is showing. */
    int lit() {
        return active() ? lit : -1;
    }

    void move(int step) {
        if (active()) {
            lit = Math.floorMod(lit + step, options.size());
        }
    }

    /** The number key of the lit button, which is what the menu understands. */
    Optional<KeyInput> choose() {
        return active() ? Optional.of(KeyInput.of((char) ('1' + lit))) : Optional.empty();
    }
}
