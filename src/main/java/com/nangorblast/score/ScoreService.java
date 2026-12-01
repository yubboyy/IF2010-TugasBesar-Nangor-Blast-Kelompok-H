package com.nangorblast.score;

import java.util.Objects;

import com.nangorblast.core.Entity;
import com.nangorblast.core.EventBus;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.GameEvent;
import com.nangorblast.enemy.Enemy;

/**
 * Tracks the score for one game session (F08).
 * Create one service per session event bus. Read and update it under the world lock.
 */
public final class ScoreService {
    private int score = GameConstants.STARTING_SCORE;
    private boolean winBonusAwarded;

    public ScoreService(EventBus events) {
        Objects.requireNonNull(events, "events");
        events.subscribe(GameEvent.EnemyDefeated.class,
                event -> score += scoreValue(event.enemy(), GameConstants.SCORE_NORMAL_ENEMY));
        events.subscribe(GameEvent.BossDefeated.class,
                event -> score += scoreValue(event.boss(), GameConstants.SCORE_BOSS));
    }

    public int score() {
        return score;
    }

    /** Adds the remaining-life and remaining-time bonus once after the engine declares a win. */
    public void awardWinBonus(int livesLeft, int secondsLeft) {
        if (winBonusAwarded) {
            return;
        }
        score += livesLeft * GameConstants.SCORE_PER_LIFE_ON_WIN
                + secondsLeft * GameConstants.SCORE_PER_SECOND_ON_WIN;
        winBonusAwarded = true;
    }

    private static int scoreValue(Entity defeated, int defaultPoints) {
        return defeated instanceof Enemy enemy ? enemy.getScoreValue() : defaultPoints;
    }
}
