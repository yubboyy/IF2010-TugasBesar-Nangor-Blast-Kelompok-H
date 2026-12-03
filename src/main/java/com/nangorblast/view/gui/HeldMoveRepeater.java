package com.nangorblast.view.gui;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import com.nangorblast.input.Command;
import com.nangorblast.input.KeyBindings;
import com.nangorblast.input.KeyInput;

/**
 * Keeps Deeper walking while a move key is held (G-04). The engine takes one key per step, like a
 * keyboard's own key repeat, so the GUI sends the newest held move key again and again.
 *
 * <p>The repeat starts after a short delay, so a tap is exactly one tile, and it only runs where it
 * makes sense: moving in the game, and moving the cursor in the Map Maker. It never runs on a menu,
 * on the pause screen or on the end screen, and Enter or Esc ends it, because they open menus.
 *
 * <p>Used by the LibGDX thread only.
 */
final class HeldMoveRepeater {

    private static final float GAME_DELAY = 0.17f;       // just under one step at the base speed (0.2 s)
    private static final float GAME_INTERVAL = 1f / 30;  // more often than the fastest step (0.1 s)
    private static final float AFTER_A_TURN = 0.27f;     // one step and one tick from the turn's key press
    private static final float EDITOR_DELAY = 0.3f;
    private static final float EDITOR_INTERVAL = 0.1f;

    private final Map<Integer, KeyInput> held = new LinkedHashMap<>(); // oldest first
    private float heldFor;
    private float untilNext;
    private float earliestRepeat;

    void press(int keycode, KeyInput key) {
        if (key.type() == KeyInput.Type.ENTER || key.type() == KeyInput.Type.ESCAPE) {
            clear(); // the old screen still shows until the menu thread has answered
            return;
        }
        if (!moves(key)) {
            return; // placing a bomb while walking must not restart the delay
        }
        held.remove(keycode);
        held.put(keycode, key);
        heldFor = 0;
        untilNext = 0;
        earliestRepeat = 0;
    }

    void release(int keycode) {
        Integer newest = null;
        for (Integer key : held.keySet()) {
            newest = key;
        }
        held.remove(keycode);
        if (newest != null && newest == keycode && !held.isEmpty()) {
            earliestRepeat = AFTER_A_TURN; // the older key would overwrite the turn before the engine took it
        }
    }

    void clear() {
        held.clear();
    }

    /** The key to send again in this frame, if it is time for one. */
    Optional<KeyInput> update(float deltaSeconds, GuiScreen screen) {
        boolean editor = screen instanceof GuiScreen.Maker maker && !maker.frame().isMenuOpen();
        if (!editor && !(screen instanceof GuiScreen.Game)) {
            return Optional.empty();
        }
        if (screen instanceof GuiScreen.Game game && game.snapshot().cheat().typing()) {
            return Optional.empty(); // a held W must not type WWWW into the cheat box (X-05)
        }
        KeyInput newest = null;
        for (KeyInput key : held.values()) {
            if (!editor || key.type() != KeyInput.Type.CHARACTER) { // in the editor a letter is a tile, not a step
                newest = key;
            }
        }
        if (newest == null) {
            return Optional.empty();
        }
        heldFor += deltaSeconds;
        if (heldFor < Math.max(earliestRepeat, editor ? EDITOR_DELAY : GAME_DELAY)) {
            return Optional.empty();
        }
        untilNext -= deltaSeconds;
        if (untilNext > 0) {
            return Optional.empty();
        }
        float interval = editor ? EDITOR_INTERVAL : GAME_INTERVAL;
        untilNext = Math.max(0, untilNext + interval); // never a burst after a slow frame
        return Optional.of(newest);
    }

    private static boolean moves(KeyInput key) {
        Optional<Command> command = KeyBindings.toCommand(key);
        return command.isPresent() && switch (command.get()) {
            case MOVE_UP, MOVE_DOWN, MOVE_LEFT, MOVE_RIGHT -> true;
            default -> false;
        };
    }
}
