package com.nangorblast.core;

/**
 * Something that happened in the game that other systems may react to.
 * Systems publish events through {@link EventBus} instead of calling each other directly,
 * e.g. an explosion defeats an enemy, then ScoreService adds 100 points (F08).
 *
 * <p>Sealed: the full list of events lives here, so a {@code switch} over an event is checked
 * by the compiler. Adding an event is a contract change (owner: Yubi).
 *
 * <p>Pattern: Observer, together with {@link EventBus}.
 */
public sealed interface GameEvent {

    /** A Normal Enemy or Hatchling was defeated (F05.2, F08.1.3). */
    record EnemyDefeated(Entity enemy) implements GameEvent {
    }

    /** The boss lost health (F05.3.1.5). */
    record BossDamaged(Entity boss, int healthLeft) implements GameEvent {
    }

    /** The boss was defeated (F05.3.1.9). */
    record BossDefeated(Entity boss) implements GameEvent {
    }

    /** An explosion destroyed a block; the tile is now walkable (F03.2.8, F04). */
    record BlockDestroyed(Entity block, Position at) implements GameEvent {
    }

    record BombPlaced(Entity bomb, Entity owner) implements GameEvent {
    }

    /** A bomb finished exploding, so its owner gets the capacity back (F01.2.5.3). */
    record BombExploded(Entity bomb, Entity owner) implements GameEvent {
    }

    record PlayerDamaged(Entity player, DamageSource source, int livesLeft) implements GameEvent {
    }

    /** The player has no lives left (F01.2.2.5). */
    record PlayerDied(Entity player) implements GameEvent {
    }

    record PowerUpCollected(Entity player, Entity powerUp) implements GameEvent {
    }

    record PlayerReachedExit(Entity player) implements GameEvent {
    }
}
