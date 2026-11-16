package com.nangorblast.rules;

import com.nangorblast.core.GameConstants;
import com.nangorblast.core.GameState;
import com.nangorblast.core.Position;
import com.nangorblast.core.WorldView;
import com.nangorblast.enemy.Hatchling;
import com.nangorblast.enemy.Enemy;
import com.nangorblast.player.Player;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * The win and lose conditions for our map (F09.4, F01.2.2.5).
 *
 * <ul>
 *   <li>LOSE: no player has lives left, or the timer reached 0.</li>
 *   <li>WIN: every Normal Enemy and the boss are defeated, and a player with lives left stands on
 *       the exit. Standing on the exit earlier does nothing (Q7, interim).</li>
 * </ul>
 *
 * <p>Order matters when two things happen in the same cycle: running out of lives is checked
 * first, then WIN, then the timer. So a player who reaches the exit in the last second still wins.
 *
 * <p>Works for one or two players (B04: LOSE only when every player is out of lives).
 */
public final class WinLoseRules implements WinLoseChecker {

    private final Position exit;

    /** @param exit the {@code X} tile from the map (Nagita's loader) */
    public WinLoseRules(Position exit) {
        this.exit = Objects.requireNonNull(exit, "exit");
    }

    @Override
    public Optional<GameState> check(WorldView world) {
        if (world.state() != GameState.PLAYING) {
            return Optional.empty();
        }
        List<Player> livingPlayers = world.entitiesOf(Player.class).stream()
                .filter(player -> !player.isOutOfLives())
                .toList();
        if (livingPlayers.isEmpty()) {
            return Optional.of(GameState.LOSE);
        }
        boolean someoneOnExit = livingPlayers.stream().anyMatch(player -> player.getPosition().equals(exit));
        if (someoneOnExit && allEnemiesDefeated(world)) {
            return Optional.of(GameState.WIN);
        }
        if (world.remainingSeconds() <= 0) {
            return Optional.of(GameState.LOSE);
        }
        return Optional.empty();
    }

    /** Normal Enemies, Hatchlings and the boss all extend Enemy, so one query covers them all. */
    private static boolean allEnemiesDefeated(WorldView world) {
        for (Enemy enemy : world.entitiesOf(Enemy.class)) {
            // SPEC-QUESTION(Q2): Hatchlings may not have to be defeated, depending on asistensi.
            boolean countsForWin = !(enemy instanceof Hatchling) || GameConstants.HATCHLINGS_REQUIRED_FOR_WIN;
            if (countsForWin) {
                return false;
            }
        }
        return true;
    }
}
