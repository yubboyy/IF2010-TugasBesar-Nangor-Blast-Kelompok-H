package com.nangorblast.rules;

import com.nangorblast.core.GameConstants;
import com.nangorblast.core.InvalidInputException;
import com.nangorblast.enemy.EnemyStats;
import com.nangorblast.enemy.boss.BossStats;
import com.nangorblast.input.KeyInput;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * The four levels chosen after Start Game (X-05, creativity bonus). The map, the timer and the WIN and
 * LOSE rules are the same on every level, so even Easy is won by defeating Mantis and reaching the exit.
 *
 * <ul>
 *   <li>EASY: no Normal Enemies and no Hatchlings, two bombs beat Mantis, it warns longer and stays
 *       vulnerable for the whole cooldown, and Deeper starts with 5 lives.</li>
 *   <li>MEDIUM: slower Normal Enemies that notice a player only 2 tiles away, and no Hatchlings.</li>
 *   <li>HARD: exactly the game in the spec (F05).</li>
 *   <li>IMPOSSIBLE: fast enemies that see 5 tiles far, a tougher and quicker Mantis, one life.</li>
 * </ul>
 */
public enum Difficulty {
    EASY("Easy", Optional.empty(),
            new BossStats(Difficulty.EASY_BOSS_HEALTH, 1.5, GameConstants.BOSS_COOLDOWN_SECONDS, false),
            GameConstants.PLAYER_MAX_LIVES),
    MEDIUM("Medium", Optional.of(new EnemyStats(1.5, 2)),
            new BossStats(GameConstants.BOSS_MAX_HEALTH, GameConstants.BOSS_WARNING_SECONDS,
                    GameConstants.BOSS_VULNERABLE_SECONDS, false),
            GameConstants.PLAYER_START_LIVES),
    HARD("Hard", Optional.of(EnemyStats.STANDARD), BossStats.STANDARD,
            GameConstants.PLAYER_START_LIVES),
    IMPOSSIBLE("Impossible", Optional.of(new EnemyStats(3.5, 5)),
            new BossStats(12, 0.6, 2.5, true), 1);

    /** On Easy two bombs of any type beat Mantis. */
    public static final int EASY_BOSS_HEALTH = 2;

    private final String name;
    private final Optional<EnemyStats> normalEnemies;
    private final BossStats boss;
    private final int startLives;

    Difficulty(String name, Optional<EnemyStats> normalEnemies, BossStats boss, int startLives) {
        this.name = name;
        this.normalEnemies = normalEnemies;
        this.boss = boss;
        this.startLives = startLives;
    }

    /** Speed and detection range of the Normal Enemies, or empty when the level has none. */
    public Optional<EnemyStats> normalEnemies() {
        return normalEnemies;
    }

    /** Mantis on this level: health, warning, vulnerable window, and whether it calls Hatchlings. */
    public BossStats boss() {
        return boss;
    }

    /** Deeper's lives at the start. */
    public int startLives() {
        return startLives;
    }

    /** Button text in the level menu, for example "Easy". */
    public String label() {
        return name;
    }

    public static List<String> labels() {
        return Arrays.stream(values()).map(Difficulty::label).toList();
    }

    /** Number keys 1 to 4, like the main menu (F09.1.2.6); anything else is explained, not guessed. */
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
