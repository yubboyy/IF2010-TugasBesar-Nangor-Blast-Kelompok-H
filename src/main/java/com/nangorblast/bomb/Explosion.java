package com.nangorblast.bomb;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

import com.nangorblast.core.DamageSource;
import com.nangorblast.core.DamageType;
import com.nangorblast.core.Damageable;
import com.nangorblast.core.Position;

/** The fixed area and successful hits of a single explosion activation (F03). */
final class Explosion {
    private final Set<Position> tiles;
    private final DamageSource source;
    private final Set<Damageable> hitTargets = Collections.newSetFromMap(new IdentityHashMap<>());

    Explosion(Set<Position> tiles, int bossDamage) {
        this.tiles = Set.copyOf(tiles);
        source = DamageSource.newActivation(DamageType.EXPLOSION, bossDamage);
    }

    Set<Position> tiles() {
        return tiles;
    }

    void hit(Damageable target) {
        if (!hitTargets.contains(target) && target.takeDamage(source)) {
            hitTargets.add(target);
        }
    }
}
