package com.nangorblast.input;

/**
 * A player action during PLAYING or PAUSED. The input thread turns keys into commands and puts
 * them on a queue; the logic thread applies them under the world lock. Keys are mapped in
 * KeyBindings (C-04, D-19).
 *
 * <p>Pattern: Command.
 */
public enum Command {
    MOVE_UP,
    MOVE_DOWN,
    MOVE_LEFT,
    MOVE_RIGHT,
    PLACE_BOMB,
    SELECT_NORMAL_BOMB,
    SELECT_PUMPED_BOMB,
    SELECT_REMOTE_BOMB,
    DETONATE,
    PAUSE
}
