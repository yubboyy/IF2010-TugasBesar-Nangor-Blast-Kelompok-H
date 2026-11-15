package com.nangorblast.core;

/**
 * Anything that changes over game time: fuses, explosions, enemies, boss attacks, invulnerability.
 *
 * <p>{@code deltaSeconds} is game time since the previous tick. The engine passes 0 while the
 * game is paused, which is why every timer must count down through this method instead of
 * reading the wall clock (F09.5, D-06). Called while the world lock is held: keep it short,
 * no I/O, no sleeping.
 */
@FunctionalInterface
public interface Tickable {

    void tick(double deltaSeconds);
}
