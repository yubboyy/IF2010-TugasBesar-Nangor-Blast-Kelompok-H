package com.nangorblast.core;

/**
 * Something that can be hurt: Player, Normal Enemy, boss.
 * Each type decides what a hit means (invulnerability, boss vulnerability window), so callers
 * never need to check the concrete type.
 */
public interface Damageable {

    /** @return true if the hit actually did damage, false if it was ignored */
    boolean takeDamage(DamageSource source);
}
