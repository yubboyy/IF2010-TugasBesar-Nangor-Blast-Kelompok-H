package com.nangorblast.enemy;

import com.nangorblast.core.DamageSource;
import com.nangorblast.core.DamageType;
import com.nangorblast.core.Direction;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.GameEvent;
import com.nangorblast.core.Position;
import com.nangorblast.core.WorldMutator;

/**
 * A Normal Enemy: 1 health, walks one tile at a time, hurts the player on contact, and is defeated
 * by any explosion that reaches it (F05.2, F03.2.5).
 *
 * <p>Subclasses only decide <em>where</em> to walk by returning a {@link MovementStrategy};
 * timing, collision, contact damage and defeat are the same for all of them.
 *
 * <p>Pattern: Template Method. {@link #tick} is the fixed routine; {@link #currentMovement()} is
 * the step that subclasses fill in.
 */
public abstract class NormalEnemy extends Enemy {

    private double secondsUntilNextStep;

    protected NormalEnemy(Position spawn, int scoreValue, double speedTilesPerSecond, WorldMutator world) {
        super(spawn, GameConstants.NORMAL_ENEMY_HEALTH, scoreValue, speedTilesPerSecond, world);
        this.secondsUntilNextStep = 1.0 / speedTilesPerSecond;
    }

    @Override
    public EntityKind kind() {
        return EntityKind.NORMAL_ENEMY;
    }

    /** Which way to walk right now. Called once per step, so stateful strategies are fine. */
    protected abstract MovementStrategy currentMovement();

    @Override
    public void tick(double deltaSeconds) {
        if (!isActive()) {
            return;
        }
        secondsUntilNextStep -= deltaSeconds;
        if (secondsUntilNextStep <= GameConstants.TIME_EPSILON_SECONDS) {
            currentMovement().nextStep(this, world).ifPresent(this::stepIfFree);
            // Add, don't reset: the rest of this tick counts, so speed does not round down to whole ticks.
            secondsUntilNextStep = Math.max(0, secondsUntilNextStep + stepIntervalSeconds());
        }
        hurtPlayersOnMyTile();
    }

    /** Only explosions hurt a Normal Enemy, and one is always enough (F03.2.5). */
    @Override
    public boolean takeDamage(DamageSource source) {
        if (!isActive() || source.type() != DamageType.EXPLOSION) {
            return false;
        }
        if (loseHealth(1) == 0) {
            deactivate();
            world.events().publish(new GameEvent.EnemyDefeated(this));
        }
        return true;
    }

    /**
     * The tile rule for every Normal Enemy: the world's collision check (blocks, bombs, walls)
     * plus "don't walk into another enemy". Strategies use this when searching for a path.
     */
    public boolean canEnter(Position position) {
        return world.isWalkableFor(position, kind()) && isFreeOfOtherEnemies(position);
    }

    private void stepIfFree(Direction direction) {
        Position next = getPosition().step(direction);
        // The world may have changed since the strategy looked (a bomb was just placed), so check again.
        if (canEnter(next)) {
            moveTo(next);
        }
    }

    private double stepIntervalSeconds() {
        return 1.0 / getSpeedTilesPerSecond();
    }
}
