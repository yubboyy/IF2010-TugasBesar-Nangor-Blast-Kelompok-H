package com.nangorblast.core;

/** Game states from F09.2. */
public enum GameState {
    MENU,
    PLAYING,
    PAUSED,
    WIN,
    LOSE;

    public boolean isFinished() {
        return this == WIN || this == LOSE;
    }
}
