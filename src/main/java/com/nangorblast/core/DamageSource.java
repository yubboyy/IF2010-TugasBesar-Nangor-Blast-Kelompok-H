package com.nangorblast.core;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

/**
 * One hit. Every tile of the same explosion or boss attack shares one {@code activationId},
 * so a target that is still inside the area on the next tick can ignore it (F01.2.2.2).
 *
 * @param bossDamage damage dealt to a vulnerable boss: 1 for Normal/Remote, 2 for Pumped (F05.3.1.5)
 */
public record DamageSource(DamageType type, int bossDamage, long activationId) {

    // AtomicLong because explosions and boss attacks are created on different loop threads.
    private static final AtomicLong NEXT_ACTIVATION_ID = new AtomicLong(1);

    public DamageSource {
        Objects.requireNonNull(type, "type");
        if (bossDamage < 0) {
            throw new IllegalArgumentException("bossDamage must not be negative: " + bossDamage);
        }
    }

    /** Starts a new activation. Create one per explosion or attack, then reuse it for every tile. */
    public static DamageSource newActivation(DamageType type, int bossDamage) {
        return new DamageSource(type, bossDamage, NEXT_ACTIVATION_ID.getAndIncrement());
    }
}
