package com.nangorblast.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DamageSourceTest {

    @Test
    void newActivation_twice_givesDifferentIds() {
        DamageSource first = DamageSource.newActivation(DamageType.EXPLOSION, 1);
        DamageSource second = DamageSource.newActivation(DamageType.EXPLOSION, 1);

        assertNotEquals(first.activationId(), second.activationId());
    }

    @Test
    void constructor_negativeBossDamage_isRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new DamageSource(DamageType.EXPLOSION, -1, 1));
    }
}
