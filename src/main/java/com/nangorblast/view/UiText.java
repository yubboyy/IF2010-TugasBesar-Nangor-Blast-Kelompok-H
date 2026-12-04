package com.nangorblast.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.nangorblast.input.Command;
import com.nangorblast.input.KeyBindings;
import com.nangorblast.input.KeyInput;
import com.nangorblast.input.PlayerCommand;
import com.nangorblast.map.MapSymbol;

/** The words the game shows, kept in one place so every screen, and the tests, say the same thing. */
public final class UiText {

    public static final String GAME_TITLE = "Nangor Blast";
    public static final String MENU_SUBTITLE = "~  W H I T E   G L A C I E R  ~";
    public static final String MENU_TAGLINE = "Map D  |  Boss: Mantis  |  Watch out, the ice is slippery";
    public static final String CREDITS = "IF2010 Tugas Besar 2026  -  Kelompok K2-H";

    /** A How to Play line that starts with this is a heading (config/how-to-play.txt). */
    public static final String HEADING_PREFIX = "## ";
    public static final String HOW_TO_PLAY_TITLE = "HOW TO PLAY";
    public static final String BACK_TO_MENU_HINT = "Press any key to go back to the main menu";

    /** The keys of D-19, looked up in Yubi's KeyBindings so the screen cannot name a wrong key (C-03). */
    public static final String KEYS = "Keys    "
            + keysFor(Command.MOVE_UP, Command.MOVE_LEFT, Command.MOVE_DOWN, Command.MOVE_RIGHT) + " move   "
            + keysFor(Command.PLACE_BOMB) + " bomb   "
            + keysFor(Command.SELECT_NORMAL_BOMB, Command.SELECT_PUMPED_BOMB, Command.SELECT_REMOTE_BOMB) + " bomb type   "
            + keysFor(Command.DETONATE) + " detonate   "
            + keysFor(Command.PAUSE) + " pause";

    /** B04: every key of player 1 in a co-op game, read from KeyBindings like {@link #KEYS}. */
    public static final String KEYS_FIRST_PLAYER = "P1    "
            + keysFor(PlayerCommand.FIRST, Command.MOVE_UP, Command.MOVE_LEFT, Command.MOVE_DOWN, Command.MOVE_RIGHT) + " move   "
            + keysFor(PlayerCommand.FIRST, Command.PLACE_BOMB) + " bomb   "
            + keysFor(PlayerCommand.FIRST, Command.SELECT_NORMAL_BOMB, Command.SELECT_PUMPED_BOMB, Command.SELECT_REMOTE_BOMB)
            + " bomb type   "
            + keysFor(PlayerCommand.FIRST, Command.DETONATE) + " detonate   "
            + keysFor(PlayerCommand.FIRST, Command.PAUSE) + " pause";

    /** B04: every key of player 2; the arrows move player 2 and have no letter. */
    public static final String KEYS_SECOND_PLAYER = "P2    Arrows move   "
            + keysFor(PlayerCommand.SECOND, Command.PLACE_BOMB) + " bomb   "
            + keysFor(PlayerCommand.SECOND, Command.SELECT_NORMAL_BOMB, Command.SELECT_PUMPED_BOMB, Command.SELECT_REMOTE_BOMB)
            + " bomb type   "
            + keysFor(PlayerCommand.SECOND, Command.DETONATE) + " detonate   "
            + keysFor(PlayerCommand.FIRST, Command.PAUSE) + " pause";

    /** The window's menus also follow the arrows; Enter picks the lit button (G-06). */
    public static final String ARROWS_HINT = "or Up/Down + Enter";
    public static final String OUTFIT_HINT = "Left / Right: pick your outfit";

    public static final String PAUSED_TITLE = "Paused";
    public static final String FROZEN_NOTE = "Timer, bombs, enemies and Mantis are frozen.";

    public static final String WIN_TITLE = "You win";
    public static final String LOSE_TITLE = "Game over";
    public static final String WIN_LINE = "Deeper cleared White Glacier and made it out. Paman Frod is proud!";
    public static final String LOSE_LINE = "Deeper ran out of lives or time. The glacier wins this round.";
    public static final String FINAL_SCORE_LABEL = "F I N A L   S C O R E";
    /** Only Enter and Esc close the end screen, so a held move key cannot skip the final score. */
    public static final String END_SCREEN_HINT = "Press Enter or Esc to go back to the main menu";

    public static final String REMOTE_READY = "READY - " + keysFor(Command.DETONATE) + " detonates";
    public static final String REMOTE_LOCKED = "locked (find an 'r')";
    public static final String BOSS_DEFEATED = "DEFEATED";
    public static final String BOSS_VULNERABLE = "VULNERABLE - BOMB IT!";
    public static final String BOSS_GUARDED = "guarded";
    public static final String EXIT_OPEN = "OPEN - reach the X!";
    public static final String EXIT_LOCKED = "locked";

    public static final String MAKER_READY = "READY TO PLAY";
    public static final String MAKER_NO_PROBLEMS = "No problems. Press Enter, then 1 to play.";
    public static final String MAKER_KEYS = "Keys    Arrows move   type a symbol to place it   Space floor   Enter menu";
    public static final String MAKER_ESCAPE_HINT = "Esc goes back";
    public static final List<String> MAKER_LEGEND = List.of(
            "#  wall        D  block",
            "R  hard block  .  floor",
            "I  ice         X  exit",
            "P  you   E  enemy   B  Mantis",
            "+ f s r h  power-ups");

    private static final int SECONDS_PER_MINUTE = 60;

    private UiText() {
    }

    /** The letters that do these commands, for example "W A S D" for the four moves. */
    public static String keysFor(Command... commands) {
        List<String> keys = new ArrayList<>();
        for (Command command : commands) {
            for (char key = 'A'; key <= 'Z'; key++) {
                if (KeyBindings.toCommand(KeyInput.of(key)).filter(command::equals).isPresent()) {
                    keys.add(String.valueOf(key));
                }
            }
        }
        return String.join(" ", keys);
    }

    /**
     * The letters that do these commands for one player of a co-op game (B04), for example "L" for player 2's
     * bomb. Read from {@link KeyBindings#toPlayerCommand}, so the HUD can never name a key that does not work.
     */
    public static String keysFor(int player, Command... commands) {
        List<String> keys = new ArrayList<>();
        for (Command command : commands) {
            for (char key = 'A'; key <= 'Z'; key++) {
                if (KeyBindings.toPlayerCommand(KeyInput.of(key), 2)
                        .filter(found -> found.player() == player && found.command() == command).isPresent()) {
                    keys.add(String.valueOf(key));
                }
            }
        }
        return String.join(" ", keys);
    }

    /** "Press 1, 2 or 3 to choose", worded for however many options there are. */
    public static String choiceHint(int optionCount) {
        if (optionCount <= 1) {
            return "Press 1 to choose";
        }
        StringBuilder keys = new StringBuilder();
        for (int key = 1; key < optionCount; key++) {
            keys.append(key).append(key < optionCount - 1 ? ", " : "");
        }
        return "Press " + keys + " or " + optionCount + " to choose";
    }

    /** Splits {@code text} into lines of at most {@code width} characters, breaking between words. */
    public static List<String> wrap(String text, int width) {
        List<String> wrapped = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String word : text.split(" ")) {
            if (current.length() > 0 && current.length() + 1 + word.length() > width) {
                wrapped.add(current.toString());
                current.setLength(0);
            }
            if (current.length() > 0) {
                current.append(' ');
            }
            current.append(word);
        }
        wrapped.add(current.toString());
        return wrapped;
    }

    /** Game time as "mm:ss"; a negative value shows as 00:00. */
    public static String clock(int seconds) {
        int shown = Math.max(0, seconds);
        return String.format(Locale.ROOT, "%02d:%02d", shown / SECONDS_PER_MINUTE, shown % SECONDS_PER_MINUTE);
    }

    /** The score as six digits, the way the HUD shows it (F08.1.4). */
    public static String score(int score) {
        return String.format(Locale.ROOT, "%06d", score);
    }

    /** "1 problem" or "3 problems", for the Map Maker's status line. */
    public static String problemCount(int problems) {
        return problems + (problems == 1 ? " problem" : " problems");
    }

    /** What a legend symbol is called in the Map Maker. */
    public static String symbolName(MapSymbol symbol) {
        return switch (symbol) {
            case WALL -> "wall";
            case DESTRUCTIBLE_BLOCK -> "block";
            case REINFORCED_BLOCK -> "hard block";
            case FLOOR -> "floor";
            case PLAYER_SPAWN -> "player spawn";
            case ENEMY_SPAWN -> "enemy spawn";
            case BOSS_SPAWN -> "Mantis spawn";
            case EXIT -> "exit";
            case ICE -> "ice";
            case BOMB_UP -> "Bomb Up";
            case FIRE_UP -> "Fire Up";
            case SPEED_UP -> "Speed Up";
            case REMOTE_DETONATOR -> "Remote Detonator";
            case HEART -> "Heart";
        };
    }
}
