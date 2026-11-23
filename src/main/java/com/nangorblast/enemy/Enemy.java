package com.nangorblast.enemy;

import com.nangorblast.core.DamageSource;
import com.nangorblast.core.DamageType;
import com.nangorblast.core.Damageable;
import com.nangorblast.core.Entity;
import com.nangorblast.core.Position;
import com.nangorblast.core.Tickable;
import com.nangorblast.core.WorldMutator;
import com.nangorblast.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Base for every creature that fights the player: Normal Enemies, Hatchlings, and the boss (F05.1).
 *
 * <p>An enemy keeps a reference to the world because it has to look around (where is the player,
 * is that tile free) and report its own defeat through the event bus.
 *
 * <p>All state is guarded by the world lock. {@link #tick} runs on the enemy loop thread,
 * {@link #takeDamage} usually on the bomb-map thread; both hold the lock.
 */
public abstract class Enemy extends Entity implements Damageable, Tickable {

    protected final WorldMutator world;
    private final int scoreValue;
    private final double speedTilesPerSecond;
    private int health;
    private DamageSource contactHit;  // null while no player shares this tile
    private Position contactTile;

    protected Enemy(Position spawn, int health, int scoreValue, double speedTilesPerSecond, WorldMutator world) {
        super(spawn);
        if (health <= 0) {
            throw new IllegalArgumentException("health must be positive: " + health);
        }
        this.health = health;
        this.scoreValue = scoreValue;
        this.speedTilesPerSecond = speedTilesPerSecond;
        this.world = Objects.requireNonNull(world, "world");
    }

    public int getHealth() {
        return health;
    }

    /** Points the score system adds when this enemy is defeated (F08.1.3). */
    public int getScoreValue() {
        return scoreValue;
    }

    public final double getSpeedTilesPerSecond() {
        return speedTilesPerSecond;
    }

    /** Tiles this enemy is about to attack, drawn as {@code !} (F05.3.1.4). Only the boss has any. */
    public Set<Position> warningTiles() {
        return Set.of();
    }

    /** Tiles this enemy is hitting right now. Only the boss has any. */
    public Set<Position> activeAttackTiles() {
        return Set.of();
    }

    /** @return health left after the loss, never below 0 */
    protected int loseHealth(int amount) {
        health = Math.max(0, health - amount);
        return health;
    }

    /**
     * Contact damage (F01.2.2.1, F05.3.1.7). One contact episode is one activation: a player who
     * stays on this tile is hit once, not every tick (F01.2.2.2). The episode ends when the tiles
     * no longer match, e.g. after the player respawns, and meeting again on another tile is a new one.
     */
    protected void hurtPlayersOnMyTile() {
        List<Player> touching = livingPlayersAt(getPosition());
        if (touching.isEmpty()) {
            contactHit = null;
            return;
        }
        if (contactHit == null || !getPosition().equals(contactTile)) {
            contactTile = getPosition();
            contactHit = DamageSource.newActivation(DamageType.ENEMY_CONTACT, 0);
        }
        for (Player player : touching) {
            player.takeDamage(contactHit);
        }
    }

    /** Players that still have lives, on a given tile. */
    protected List<Player> livingPlayersAt(Position position) {
        List<Player> found = new ArrayList<>();
        for (Entity entity : world.entitiesAt(position)) {
            if (entity instanceof Player player && !player.isOutOfLives()) {
                found.add(player);
            }
        }
        return found;
    }

    /** True if no other active enemy (boss included) stands on the tile. Enemies don't stack. */
    protected boolean isFreeOfOtherEnemies(Position position) {
        for (Entity entity : world.entitiesAt(position)) {
            if (entity != this && entity instanceof Enemy) {
                return false;
            }
        }
        return true;
    }
}
