package com.nangorblast.player;

import com.nangorblast.core.BombType;
import com.nangorblast.core.DamageSource;
import com.nangorblast.core.Damageable;
import com.nangorblast.core.Direction;
import com.nangorblast.core.Entity;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;
import com.nangorblast.core.Tickable;

import java.util.Objects;
import java.util.Optional;

/**
 * The player's state and the rules that only depend on that state (F01.1, F01.2.2, F06.2).
 *
 * <p>Movement timing, ice sliding, and choosing a respawn tile need the world, so they live in
 * PlayerController (C-04, C-06). This class only answers "may I?" and keeps counters within the
 * spec's limits. Restart builds a new Player instead of resetting this one (D-16).
 *
 * <p>All state is guarded by the world lock.
 */
public class Player extends Entity implements Damageable, Tickable {

    private static final long NO_HIT_YET = 0;

    private final Position spawn;
    private Direction direction = Direction.DOWN;
    private int lives = GameConstants.PLAYER_START_LIVES;
    private int bombCapacity = GameConstants.PLAYER_START_BOMB_CAPACITY;
    private int activeBombs;
    private int blastRange = GameConstants.PLAYER_START_BLAST_RANGE;
    private double speedTilesPerSecond = GameConstants.BASE_PLAYER_SPEED_TILES_PER_SECOND;
    private double invulnerableSecondsLeft;
    private boolean remoteUnlocked;
    private boolean invincible;
    private BombType selectedBombType = BombType.NORMAL;
    private long lastHitActivationId = NO_HIT_YET;
    private DamageSource pendingHit;

    public Player(Position spawn) {
        this(spawn, GameConstants.PLAYER_START_LIVES);
    }

    /** @param startLives lives at the start, 1 to the maximum; the levels of X-05 change it */
    public Player(Position spawn, int startLives) {
        super(spawn);
        if (startLives < 1 || startLives > GameConstants.PLAYER_MAX_LIVES) {
            throw new IllegalArgumentException("start lives must be 1-" + GameConstants.PLAYER_MAX_LIVES
                    + ": " + startLives);
        }
        this.spawn = spawn;
        this.lives = startLives;
    }

    @Override
    public EntityKind kind() {
        return EntityKind.PLAYER;
    }

    /** Counts down the respawn invulnerability (F01.2.4.2). */
    @Override
    public void tick(double deltaSeconds) {
        invulnerableSecondsLeft = Math.max(0, invulnerableSecondsLeft - deltaSeconds);
    }

    /**
     * Loses one life unless invulnerable or already hit by this activation (F01.2.2.2–3).
     * The controller then respawns the player or ends the game (C-06).
     */
    @Override
    public boolean takeDamage(DamageSource source) {
        if (invincible || isOutOfLives() || isInvulnerable() || source.activationId() == lastHitActivationId) {
            return false;
        }
        lastHitActivationId = source.activationId();
        lives--;
        invulnerableSecondsLeft = GameConstants.RESPAWN_INVULNERABILITY_SECONDS; // F01.2.4: no second hit this tick
        pendingHit = source;
        return true;
    }

    /**
     * Returns the hit that has not been handled yet and forgets it, so one lost life leads to exactly
     * one respawn (C-06). Only the engine calls this, under the world lock, right after each system tick.
     */
    public Optional<DamageSource> consumePendingHit() {
        Optional<DamageSource> hit = Optional.ofNullable(pendingHit);
        pendingHit = null;
        return hit;
    }

    /** Moves one tile. The caller has already checked the target with WorldView.isWalkableFor (C-04). */
    public void step(Direction movedDirection) {
        direction = Objects.requireNonNull(movedDirection, "movedDirection");
        moveTo(getPosition().step(movedDirection));
    }

    /** Puts the player back on the map with 1.5 s of invulnerability (F01.2.2.4, F01.2.4). */
    public void respawnAt(Position position) {
        moveTo(position);
        invulnerableSecondsLeft = GameConstants.RESPAWN_INVULNERABILITY_SECONDS;
    }

    /** Remote is only selectable after picking up a Remote Detonator (F01.2.5.5). */
    public boolean selectBombType(BombType type) {
        if (type == BombType.REMOTE && !remoteUnlocked) {
            return false;
        }
        selectedBombType = Objects.requireNonNull(type, "type");
        return true;
    }

    /** Free capacity and, for Remote, an unlocked detonator (F01.2.5.1, F01.2.5.5). */
    public boolean canPlaceBomb() {
        boolean hasCapacity = activeBombs < bombCapacity;
        boolean typeAllowed = selectedBombType != BombType.REMOTE || remoteUnlocked;
        return hasCapacity && typeAllowed;
    }

    /** Called by the bomb system right after it places a bomb for this player. */
    public void onBombPlaced() {
        if (activeBombs >= bombCapacity) {
            throw new IllegalStateException("Bomb placed while capacity is full; check canPlaceBomb first");
        }
        activeBombs++;
    }

    /** Called by the bomb system when one of this player's bombs has finished exploding (F01.2.5.3). */
    public void onBombFinished() {
        if (activeBombs == 0) {
            throw new IllegalStateException("onBombFinished called with no active bombs");
        }
        activeBombs--;
    }

    /** Heart power-up (F06.2). */
    public void addLife() {
        lives = Math.min(lives + 1, GameConstants.PLAYER_MAX_LIVES);
    }

    /** Bomb Up power-up (F06.2). */
    public void increaseBombCapacity() {
        bombCapacity = Math.min(bombCapacity + 1, GameConstants.PLAYER_MAX_BOMB_CAPACITY);
    }

    /** Fire Up power-up (F06.2). */
    public void increaseBlastRange() {
        blastRange = Math.min(blastRange + 1, GameConstants.PLAYER_MAX_BLAST_RANGE);
    }

    /** Speed Up power-up: +50 % of base speed, at most +100 % in total (F06.2). */
    public void increaseSpeed() {
        double base = GameConstants.BASE_PLAYER_SPEED_TILES_PER_SECOND;
        double max = base * (1 + GameConstants.SPEED_UP_MAX_BONUS_FRACTION);
        speedTilesPerSecond = Math.min(speedTilesPerSecond + base * GameConstants.SPEED_UP_BONUS_FRACTION, max);
    }

    /** Remote Detonator power-up (F06.2). */
    public void unlockRemote() {
        remoteUnlocked = true;
    }

    public Position getSpawn() {
        return spawn;
    }

    /** Last movement direction; ice sliding keeps going this way (F07.3.4). */
    public Direction getDirection() {
        return direction;
    }

    public int getLives() {
        return lives;
    }

    public boolean isOutOfLives() {
        return lives <= 0;
    }

    public int getBombCapacity() {
        return bombCapacity;
    }

    public int getActiveBombs() {
        return activeBombs;
    }

    public int getBlastRange() {
        return blastRange;
    }

    public double getSpeedTilesPerSecond() {
        return speedTilesPerSecond;
    }

    /** The DEEPERGOD cheat (X-05): while on, no hit costs a life. */
    public void setInvincible(boolean invincible) {
        this.invincible = invincible;
    }

    public boolean isInvincible() {
        return invincible;
    }

    public boolean isInvulnerable() {
        return invulnerableSecondsLeft > GameConstants.TIME_EPSILON_SECONDS;
    }

    public boolean isRemoteUnlocked() {
        return remoteUnlocked;
    }

    public BombType getSelectedBombType() {
        return selectedBombType;
    }
}
