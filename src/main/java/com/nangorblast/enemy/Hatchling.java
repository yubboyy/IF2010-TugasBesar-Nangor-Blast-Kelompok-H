package com.nangorblast.enemy;

import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;
import com.nangorblast.core.WorldMutator;

/**
 * Small Normal Enemy summoned by Mantis' Spiderling attack (F05.3.5). Always walks toward the
 * player and hurts on contact. It has no patrol route, so it never stops chasing.
 *
 * <p>SPEC-QUESTION(Q2): whether Hatchlings count for WIN and give points is decided by
 * {@link GameConstants#HATCHLINGS_REQUIRED_FOR_WIN} and {@link GameConstants#SCORE_HATCHLING}.
 */
public class Hatchling extends NormalEnemy {

    private final ChaseMovement chase = new ChaseMovement();

    public Hatchling(Position spawn, WorldMutator world) {
        super(spawn, GameConstants.SCORE_HATCHLING, GameConstants.HATCHLING_SPEED_TILES_PER_SECOND, world);
    }

    @Override
    protected MovementStrategy currentMovement() {
        return chase;
    }
}
