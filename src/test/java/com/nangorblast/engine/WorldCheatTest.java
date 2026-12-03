package com.nangorblast.engine;

import com.nangorblast.core.EventBus;
import com.nangorblast.core.GameConstants;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.Grid;
import com.nangorblast.map.TileType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** {@link World#addSeconds}, used by the NANGOR cheat (X-05). */
class WorldCheatTest {

    private final World world = new World(new GameMap(Grid.of(3, 3, at -> TileType.FLOOR), List.of()), new EventBus());

    @Test
    void addSeconds_givesTimeBack() {
        world.countDown(120);

        world.addSeconds(60);

        assertEquals(GameConstants.GAME_DURATION_SECONDS - 60, world.remainingSeconds());
    }

    @Test
    void addSeconds_neverGoesPastTheFullGame() {
        world.countDown(10);

        world.addSeconds(60);

        assertEquals(GameConstants.GAME_DURATION_SECONDS, world.remainingSeconds());
    }
}
