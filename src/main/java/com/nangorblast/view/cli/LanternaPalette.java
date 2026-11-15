package com.nangorblast.view.cli;

import java.util.EnumMap;
import java.util.Map;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.TextCharacter;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.TextColor.ANSI;

/**
 * Turns a {@link Style} into Lanterna colours. Only the 16 basic ANSI colours are used, because
 * every Windows terminal supports them. Ice is cyan, explosions red/yellow and warnings magenta,
 * as the role guide suggests.
 */
final class LanternaPalette {

    private record Look(TextColor foreground, TextColor background, SGR[] modifiers) {
    }

    private static final SGR[] PLAIN = {};
    private static final SGR[] BOLD = {SGR.BOLD};

    private final Map<Style, Look> looks = new EnumMap<>(Style.class);

    LanternaPalette() {
        define(Style.TEXT, ANSI.DEFAULT, ANSI.DEFAULT, PLAIN);
        define(Style.DIM, ANSI.BLACK_BRIGHT, ANSI.DEFAULT, PLAIN);
        define(Style.TITLE, ANSI.CYAN_BRIGHT, ANSI.DEFAULT, BOLD);
        define(Style.ACCENT, ANSI.YELLOW_BRIGHT, ANSI.DEFAULT, BOLD);
        define(Style.VICTORY, ANSI.GREEN_BRIGHT, ANSI.DEFAULT, BOLD);
        define(Style.ERROR, ANSI.RED_BRIGHT, ANSI.DEFAULT, BOLD);
        define(Style.FRAME, ANSI.CYAN, ANSI.DEFAULT, PLAIN);
        define(Style.SELECTED, ANSI.BLACK, ANSI.CYAN_BRIGHT, BOLD);
        define(Style.HUD_LABEL, ANSI.WHITE, ANSI.DEFAULT, PLAIN);
        define(Style.HUD_VALUE, ANSI.WHITE_BRIGHT, ANSI.DEFAULT, BOLD);
        define(Style.BAR_FULL, ANSI.GREEN_BRIGHT, ANSI.DEFAULT, BOLD);
        define(Style.BAR_LOW, ANSI.RED_BRIGHT, ANSI.DEFAULT, BOLD);
        define(Style.BAR_EMPTY, ANSI.BLACK_BRIGHT, ANSI.DEFAULT, PLAIN);
        define(Style.FLOOR, ANSI.BLACK_BRIGHT, ANSI.DEFAULT, PLAIN);
        define(Style.WALL, ANSI.WHITE, ANSI.BLACK_BRIGHT, PLAIN);
        define(Style.ICE, ANSI.BLUE, ANSI.CYAN_BRIGHT, BOLD);
        define(Style.EXIT, ANSI.GREEN_BRIGHT, ANSI.DEFAULT, BOLD);
        define(Style.EXIT_OPEN, ANSI.BLACK, ANSI.GREEN_BRIGHT, BOLD);
        define(Style.PLAYER, ANSI.YELLOW_BRIGHT, ANSI.DEFAULT, BOLD);
        define(Style.PLAYER_INVULNERABLE, ANSI.YELLOW, ANSI.DEFAULT, PLAIN);
        define(Style.ENEMY, ANSI.RED_BRIGHT, ANSI.DEFAULT, BOLD);
        define(Style.ENEMY_CHASING, ANSI.WHITE_BRIGHT, ANSI.RED, BOLD);
        define(Style.HATCHLING, ANSI.MAGENTA_BRIGHT, ANSI.DEFAULT, BOLD);
        define(Style.BOSS, ANSI.MAGENTA_BRIGHT, ANSI.DEFAULT, BOLD);
        define(Style.BOSS_VULNERABLE, ANSI.BLACK, ANSI.YELLOW_BRIGHT, BOLD);
        define(Style.BOMB, ANSI.WHITE_BRIGHT, ANSI.DEFAULT, BOLD);
        define(Style.BOMB_PUMPED, ANSI.RED_BRIGHT, ANSI.DEFAULT, BOLD);
        define(Style.BOMB_REMOTE, ANSI.BLUE_BRIGHT, ANSI.DEFAULT, BOLD);
        define(Style.EXPLOSION, ANSI.YELLOW_BRIGHT, ANSI.RED, BOLD);
        define(Style.WARNING, ANSI.WHITE_BRIGHT, ANSI.MAGENTA, BOLD);
        define(Style.POWER_UP, ANSI.GREEN_BRIGHT, ANSI.DEFAULT, BOLD);
        define(Style.BLOCK_DESTRUCTIBLE, ANSI.BLACK, ANSI.YELLOW, PLAIN);
        define(Style.BLOCK_REINFORCED, ANSI.WHITE_BRIGHT, ANSI.BLUE, BOLD);
        if (looks.size() != Style.values().length) {
            throw new IllegalStateException("Every Style needs colours; missing some of " + looks.keySet());
        }
    }

    TextCharacter toCharacter(char symbol, Style style) {
        Look look = looks.get(style);
        return TextCharacter.fromCharacter(symbol, look.foreground(), look.background(), look.modifiers())[0];
    }

    private void define(Style style, TextColor foreground, TextColor background, SGR[] modifiers) {
        looks.put(style, new Look(foreground, background, modifiers));
    }
}
