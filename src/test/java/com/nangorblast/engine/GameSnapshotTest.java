package com.nangorblast.engine;

import com.nangorblast.core.BombType;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.GameState;
import com.nangorblast.core.Position;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameSnapshotTest {

    private static final Hud HUD = new Hud(3, 0, 300, BombType.NORMAL, 1, 1, false);

    @Test
    void constructor_laterChangesToInputs_doNotLeakIn() {
        char[][] terrain = {{'#', '.'}, {'.', 'I'}};
        List<Sprite> sprites = new ArrayList<>();
        sprites.add(new Sprite(EntityKind.PLAYER, new Position(1, 0), ""));
        Set<Position> explosions = new HashSet<>();

        GameSnapshot snapshot = new GameSnapshot(terrain, sprites, explosions, Set.of(), HUD, GameState.PLAYING);
        terrain[0][1] = '*';
        sprites.clear();
        explosions.add(new Position(0, 0));

        assertEquals('.', snapshot.terrain()[0][1]);
        assertEquals(1, snapshot.sprites().size());
        assertEquals(0, snapshot.explosionTiles().size());
    }

    @Test
    void terrain_returnedArray_isACopy() {
        GameSnapshot snapshot = new GameSnapshot(new char[][] {{'.'}}, List.of(), Set.of(), Set.of(), HUD,
                GameState.PLAYING);

        snapshot.terrain()[0][0] = '#';

        assertEquals('.', snapshot.terrain()[0][0]);
    }

    @Test
    void sprites_cannotBeModified() {
        GameSnapshot snapshot = new GameSnapshot(new char[][] {{'.'}}, List.of(), Set.of(), Set.of(), HUD,
                GameState.PLAYING);

        assertThrows(UnsupportedOperationException.class,
                () -> snapshot.sprites().add(new Sprite(EntityKind.BOMB, new Position(0, 0), "NORMAL")));
    }

    @Test
    void widthAndHeight_followTerrain() {
        char[][] terrain = new char[10][14];

        GameSnapshot snapshot = new GameSnapshot(terrain, List.of(), Set.of(), Set.of(), HUD, GameState.PLAYING);

        assertEquals(14, snapshot.width());
        assertEquals(10, snapshot.height());
    }
}
