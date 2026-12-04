package com.nangorblast.rules;

import com.nangorblast.core.GameConstants;
import com.nangorblast.enemy.NormalEnemy;
import com.nangorblast.enemy.boss.Boss;
import com.nangorblast.player.Player;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * The cheat codes of X-05 (creativity bonus), typed into the cheat box during a game. They make a test or
 * a demo quick: the assistant can see Mantis vulnerable, the exit open or the WIN screen without playing
 * five minutes.
 *
 * <p>Command pattern: every code is one object with its own effect, so a new code is one more constant and
 * nothing else changes (Open/Closed). Each effect answers the message shown to the player.
 *
 * <p>The player cheats work on every player still in the game, so in co-op (B04) both get them.
 *
 * <p>A cheat never earns points: enemies it removes are deactivated without an {@code EnemyDefeated} or
 * {@code BossDefeated} event.
 */
public enum Cheat {

    /** More time for a demo: +60 s, never past the full 300 s. */
    NANGOR("+60 seconds on the clock", target -> {
        target.addSeconds(Cheat.EXTRA_SECONDS);
        return "+" + Cheat.EXTRA_SECONDS + " seconds!";
    }),

    /**
     * Every player ignores every hit until the code is typed again. In co-op the first player's state decides,
     * so one code always turns both on or both off.
     */
    DEEPERGOD("God mode on/off", target -> {
        boolean on = !target.player().isInvincible();
        target.playersInGame().forEach(player -> player.setInvincible(on));
        return on ? "God mode on" : "God mode off";
    }),

    BIGBOOM("Biggest blast range", target -> {
        for (Player player : target.playersInGame()) {
            while (player.getBlastRange() < GameConstants.PLAYER_MAX_BLAST_RANGE) {
                player.increaseBlastRange();
            }
        }
        return "Blast range " + GameConstants.PLAYER_MAX_BLAST_RANGE + "!";
    }),

    MOREBOMB("Most bombs at once", target -> {
        for (Player player : target.playersInGame()) {
            while (player.getBombCapacity() < GameConstants.PLAYER_MAX_BOMB_CAPACITY) {
                player.increaseBombCapacity();
            }
        }
        return GameConstants.PLAYER_MAX_BOMB_CAPACITY + " bombs at once!";
    }),

    CLICK("Remote Detonator", target -> {
        target.playersInGame().forEach(Player::unlockRemote);
        return "Remote Detonator unlocked!";
    }),

    FULLHEART("Full lives", target -> {
        for (Player player : target.playersInGame()) {
            while (player.getLives() < GameConstants.PLAYER_MAX_LIVES) {
                player.addLife();
            }
        }
        return "Lives full!";
    }),

    /** Mantis starts its 4-second vulnerable window right now (F05.3.1.6). */
    MANTISNAP("Mantis vulnerable now", target -> {
        var bosses = target.world().entitiesOf(Boss.class);
        bosses.forEach(Boss::openVulnerableWindow);
        return bosses.isEmpty() ? "Mantis is already beaten" : "Mantis is vulnerable, bomb it!";
    }),

    /** Every enemy and Mantis gone, so the exit opens: the quickest way to the WIN screen. */
    OPENSESAME("Clear all enemies, open exit", target -> {
        target.world().entitiesOf(NormalEnemy.class).forEach(NormalEnemy::deactivate); // Hatchlings too
        target.world().entitiesOf(Boss.class).forEach(Boss::deactivate);
        return "All enemies gone, the exit is open!";
    });

    /** Seconds that {@link #NANGOR} adds. */
    public static final int EXTRA_SECONDS = 60;

    private static final Map<String, Cheat> BY_CODE = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(Cheat::code, cheat -> cheat));

    private final String description;
    private final Function<CheatTarget, String> effect;

    Cheat(String description, Function<CheatTarget, String> effect) {
        this.description = description;
        this.effect = effect;
    }

    /** One short line for the list inside the cheat box. */
    public String description() {
        return description;
    }

    /** What the player types, for example "NANGOR". */
    public String code() {
        return name();
    }

    /** Runs the effect under the world lock and returns the message for the player. */
    public String apply(CheatTarget target) {
        return effect.apply(target);
    }

    /** The cheat with this code, ignoring case and spaces around it; empty for an unknown code. */
    public static Optional<Cheat> find(String typed) {
        return Optional.ofNullable(BY_CODE.get(typed.strip().toUpperCase(Locale.ROOT)));
    }
}
