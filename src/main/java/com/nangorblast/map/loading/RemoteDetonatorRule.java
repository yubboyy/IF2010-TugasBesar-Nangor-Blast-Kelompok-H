package com.nangorblast.map.loading;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.nangorblast.core.BlockType;
import com.nangorblast.core.Position;
import com.nangorblast.core.PowerUpType;
import com.nangorblast.map.BlockSpec;
import com.nangorblast.map.LoadedMap;
import com.nangorblast.map.MapPositions;
import com.nangorblast.map.MapSetup;
import com.nangorblast.map.PowerUpSpec;
import com.nangorblast.map.SpawnKind;

/**
 * F06.3.9: the map guarantees at least one Remote Detonator the player can actually get, either an
 * 'r' on the map or a Destructible Block named in the config that always drops one (Q3).
 */
final class RemoteDetonatorRule implements ValidationRule<MapSetup> {

    @Override
    public List<String> check(MapSetup setup) {
        LoadedMap map = setup.map();
        List<Position> playerSpawns = map.map().spawnsOf(SpawnKind.PLAYER);
        if (playerSpawns.size() != 1) {
            return List.of(); // the map validator already rejected this map
        }
        Set<Position> reachable = new PlayerReachability(map).from(playerSpawns.get(0));
        Optional<Position> configuredBlock = setup.config().remoteDetonatorBlock();
        if (configuredBlock.isPresent()) {
            return checkConfiguredBlock(map, configuredBlock.get(), reachable);
        }
        for (PowerUpSpec powerUp : map.powerUps()) {
            if (powerUp.type() == PowerUpType.REMOTE_DETONATOR && reachable.contains(powerUp.position())) {
                return List.of();
            }
        }
        return List.of("No reachable Remote Detonator: set " + MapConfigLoader.REMOTE_DETONATOR_BLOCK
                + " to a Destructible Block or place an 'r' on the map (F06.3.9)");
    }

    private static List<String> checkConfiguredBlock(LoadedMap map, Position block, Set<Position> reachable) {
        String key = MapConfigLoader.REMOTE_DETONATOR_BLOCK + " " + MapPositions.coordinates(block);
        Optional<BlockType> kind = map.blockAt(block).map(BlockSpec::kind);
        if (kind.isEmpty() || kind.get() != BlockType.DESTRUCTIBLE) {
            return List.of(key + " is not a Destructible Block 'D', so nothing would drop there (F06.3.9)");
        }
        if (!reachable.contains(block)) {
            return List.of(key + " cannot be reached by the player (F06.3.9)");
        }
        return List.of();
    }
}
