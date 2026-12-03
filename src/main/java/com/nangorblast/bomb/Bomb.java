package com.nangorblast.bomb;

import java.util.Objects;

import com.nangorblast.core.BombType;
import com.nangorblast.core.Direction;
import com.nangorblast.core.Entity;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;
import com.nangorblast.core.Tickable;
import com.nangorblast.player.Player;

/** Pattern: Template Method — advances the fuse and then the explosion in game time. */
public abstract class Bomb extends Entity implements Tickable {
    // The kick advances one tile immediately, then one tile per interval (X-02).
    private static final double KICK_STEP_SECONDS = 0.2;

    private final Player owner;
    private final int blastRange;
    private double remainingFuseSeconds;
    private double remainingExplosionSeconds = GameConstants.EXPLOSION_DURATION_SECONDS;
    private boolean detonated;
    private Direction kickDirection;
    private double secondsUntilStep;

    /** Creates a bomb that waits for a manual trigger. */
    protected Bomb(Player owner) {
        this(owner, Double.POSITIVE_INFINITY);
    }

    protected Bomb(Player owner, double fuseSeconds) {
        this(owner, fuseSeconds, Objects.requireNonNull(owner, "owner").getBlastRange());
    }

    protected Bomb(Player owner, double fuseSeconds, int blastRange) {
        super(Objects.requireNonNull(owner, "owner").getPosition());
        this.owner = owner;
        this.blastRange = blastRange;
        remainingFuseSeconds = fuseSeconds;
    }

    public abstract BombType type();

    public abstract int bossDamage();

    public abstract boolean breaksReinforced();

    @Override
    public final EntityKind kind() {
        return EntityKind.BOMB;
    }

    public final Player getOwner() {
        return owner;
    }

    public final int getBlastRange() {
        return blastRange;
    }

    final Direction kickDirection() {
        return kickDirection;
    }

    final double secondsUntilStep() {
        return kickDirection == null ? Double.POSITIVE_INFINITY : secondsUntilStep;
    }

    final double secondsUntilFuse() {
        return detonated ? Double.POSITIVE_INFINITY : remainingFuseSeconds;
    }

    final void rollTo(Position next, Direction direction) {
        moveTo(next);
        kickDirection = direction;
        secondsUntilStep = KICK_STEP_SECONDS;
    }

    final void stopRolling() {
        kickDirection = null;
    }

    /** Starts this activation once and frees its tile for movement. */
    public final boolean detonateNow() {
        if (detonated) {
            return false;
        }
        detonated = true;
        stopRolling();
        deactivate();
        return true;
    }

    public final boolean isFinished() {
        return detonated && remainingExplosionSeconds <= GameConstants.TIME_EPSILON_SECONDS;
    }

    @Override
    public final void tick(double deltaSeconds) {
        if (deltaSeconds <= 0 || isFinished()) {
            return;
        }
        if (!detonated) {
            if (kickDirection != null) {
                secondsUntilStep -= deltaSeconds;
            }
            if (remainingFuseSeconds == Double.POSITIVE_INFINITY) {
                return;
            }
            remainingFuseSeconds -= deltaSeconds;
            if (remainingFuseSeconds > GameConstants.TIME_EPSILON_SECONDS) {
                return;
            }
            deltaSeconds = Math.max(0, -remainingFuseSeconds);
            detonateNow();
        }
        remainingExplosionSeconds -= deltaSeconds;
    }
}
