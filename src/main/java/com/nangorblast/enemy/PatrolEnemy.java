package com.nangorblast.enemy;

import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;
import com.nangorblast.core.WorldMutator;

import java.util.List;

/** A Normal Enemy that always follows its patrol route, whatever the player does (F05.2.1). */
public class PatrolEnemy extends NormalEnemy {

    private final PatrolMovement patrol;

    public PatrolEnemy(Position spawn, List<Position> patrolRoute, WorldMutator world) {
        this(spawn, patrolRoute, EnemyStats.STANDARD, world);
    }

    /** @param stats walking speed for the chosen difficulty (X-05); a Patrol Enemy ignores the chase range */
    public PatrolEnemy(Position spawn, List<Position> patrolRoute, EnemyStats stats, WorldMutator world) {
        super(spawn, GameConstants.SCORE_NORMAL_ENEMY, stats.speedTilesPerSecond(), world);
        this.patrol = new PatrolMovement(patrolRoute, spawn);
    }

    @Override
    protected MovementStrategy currentMovement() {
        return patrol;
    }

    public List<Position> getPatrolRoute() {
        return patrol.waypoints();
    }
}
