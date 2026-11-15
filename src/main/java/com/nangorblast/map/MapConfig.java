package com.nangorblast.map;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.nangorblast.core.Position;

/**
 * The gameplay settings that belong to one map but are not drawn in it (M-05).
 *
 * @param mapFile the map text file this config is for
 * @param enemies one setup per Normal Enemy spawn
 * @param bossArena the area Mantis stays in (Q5)
 * @param remoteDetonatorBlock the Destructible Block that always drops a Remote Detonator (F06.3.9, Q3),
 *     empty when the map places an 'r' power-up instead
 */
public record MapConfig(
        Path mapFile,
        List<NormalEnemySetup> enemies,
        BossArena bossArena,
        Optional<Position> remoteDetonatorBlock) {

    public MapConfig {
        Objects.requireNonNull(mapFile, "mapFile");
        enemies = List.copyOf(enemies);
        Objects.requireNonNull(bossArena, "bossArena");
        Objects.requireNonNull(remoteDetonatorBlock, "remoteDetonatorBlock");
    }
}
