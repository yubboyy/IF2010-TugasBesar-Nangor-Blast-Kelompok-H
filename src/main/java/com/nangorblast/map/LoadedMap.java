package com.nangorblast.map;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.nangorblast.core.Position;

/**
 * Everything a map file describes: terrain and spawn points (inside {@link GameMap}), the blocks and
 * the power-ups placed at the start. It may still break F00.3 until a {@link MapValidator} accepts it.
 *
 * @param name where the map came from, used in messages (for example "white_glacier.txt")
 */
public record LoadedMap(String name, GameMap map, List<BlockSpec> blocks, List<PowerUpSpec> powerUps) {

    public LoadedMap {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(map, "map");
        blocks = List.copyOf(blocks);
        powerUps = List.copyOf(powerUps);
    }

    public List<SpawnSpec> spawns() {
        return map.spawns();
    }

    public Optional<BlockSpec> blockAt(Position position) {
        for (BlockSpec block : blocks) {
            if (block.position().equals(position)) {
                return Optional.of(block);
            }
        }
        return Optional.empty();
    }

    public Optional<PowerUpSpec> powerUpAt(Position position) {
        for (PowerUpSpec powerUp : powerUps) {
            if (powerUp.position().equals(position)) {
                return Optional.of(powerUp);
            }
        }
        return Optional.empty();
    }
}
