package com.nangorblast.map;

import java.util.Objects;

import com.nangorblast.core.Position;

/** How one Normal Enemy starts: where, which behaviour, and the route it patrols (F05.2). */
public record NormalEnemySetup(Position spawn, EnemyBehaviour behaviour, PatrolRoute route) {

    public NormalEnemySetup {
        Objects.requireNonNull(spawn, "spawn");
        Objects.requireNonNull(behaviour, "behaviour");
        Objects.requireNonNull(route, "route");
    }
}
