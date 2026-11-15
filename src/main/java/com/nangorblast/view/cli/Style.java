package com.nangorblast.view.cli;

/**
 * What a character on screen means, independent of colour. {@link LanternaPalette} gives each style
 * its colours; every style also comes with its own symbol or words, so the game stays readable on a
 * terminal without colour, and for colour-blind players.
 */
enum Style {
    TEXT,
    DIM,
    TITLE,
    ACCENT,
    VICTORY,
    ERROR,
    FRAME,
    SELECTED,
    HUD_LABEL,
    HUD_VALUE,
    BAR_FULL,
    BAR_LOW,
    BAR_EMPTY,
    FLOOR,
    WALL,
    ICE,
    EXIT,
    EXIT_OPEN,
    PLAYER,
    PLAYER_INVULNERABLE,
    ENEMY,
    ENEMY_CHASING,
    HATCHLING,
    BOSS,
    BOSS_VULNERABLE,
    BOMB,
    BOMB_PUMPED,
    BOMB_REMOTE,
    EXPLOSION,
    WARNING,
    POWER_UP,
    BLOCK_DESTRUCTIBLE,
    BLOCK_REINFORCED
}
