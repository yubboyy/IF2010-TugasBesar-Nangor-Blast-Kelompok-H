package com.nangorblast.rules;

import com.nangorblast.core.InvalidInputException;
import com.nangorblast.enemy.EnemyStats;
import com.nangorblast.input.KeyInput;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * The three levels chosen after Start Game (X-05, creativity bonus). Only the Normal Enemies change:
 * Mantis, the map, the timer and the WIN and LOSE rules are the same on every level, so even Easy is won
 * by defeating Mantis and reaching the exit.
 *
 * <ul>
 *   <li>EASY: no Normal Enemies at all. A first game to learn the bombs, the ice and Mantis.</li>
 *   <li>MEDIUM: the five Normal Enemies walk slower and a Chase Enemy only notices a player 2 tiles away.</li>
 *   <li>HARD: exactly the game in the spec (F05.2).</li>
 * </ul>
 */
public enum Difficulty {
    EASY("Easy", "Mantis only", Optional.empty()),
    MEDIUM("Medium", "slower enemies", Optional.of(new EnemyStats(1.5, 2))),
    HARD("Hard", "full challenge", Optional.of(EnemyStats.STANDARD));

    private final String name;
    private final String summary;
    private final Optional<EnemyStats> normalEnemies;

    Difficulty(String name, String summary, Optional<EnemyStats> normalEnemies) {
        this.name = name;
        this.summary = summary;
        this.normalEnemies = normalEnemies;
    }

    /** Speed and detection range of the Normal Enemies, or empty when the level has none. */
    public Optional<EnemyStats> normalEnemies() {
        return normalEnemies;
    }

    /** Button text in the level menu, for example "Easy - Mantis only". */
    public String label() {
        return name + " - " + summary;
    }

    public static List<String> labels() {
        return Arrays.stream(values()).map(Difficulty::label).toList();
    }

    /** Number keys 1 to 3, like the main menu (F09.1.2.6); anything else is explained, not guessed. */
    public static Difficulty choose(KeyInput key) throws InvalidInputException {
        int count = values().length;
        if (key.type() != KeyInput.Type.CHARACTER) {
            throw new InvalidInputException("Use the number keys 1-" + count + " to choose a level, or Esc to go back.");
        }
        int index = key.character() - '1';
        if (index < 0 || index >= count) {
            throw new InvalidInputException("'" + key.character() + "' is not a level. Press 1-" + count + ".");
        }
        return values()[index];
    }
}
