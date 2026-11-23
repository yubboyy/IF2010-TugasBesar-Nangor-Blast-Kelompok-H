package com.nangorblast.view.cli;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.nangorblast.core.BombType;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.GameState;
import com.nangorblast.core.Position;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.Hud;
import com.nangorblast.engine.Sprite;
import com.nangorblast.map.BlockSpec;
import com.nangorblast.map.LoadedMap;
import com.nangorblast.map.SpawnSpec;
import com.nangorblast.map.TestMaps;

/** Snapshots and HUDs for view tests, built the way the engine builds them from the map. */
public final class TestSnapshots {

    private TestSnapshots() {
    }

    /** The HUD at game start (F00.2, F01.1): 3 lives, score 0, 300 s, Normal Bomb, capacity 1, range 1. */
    public static Hud startHud() {
        return new Hud(3, 0, 300, BombType.NORMAL, 1, 1, false);
    }

    public static GameSnapshot whiteGlacierAtStart() {
        return whiteGlacier(List.of(), Set.of(), Set.of(), startHud());
    }

    /** White Glacier with every spawn and block as a sprite, plus {@code extra} sprites. */
    public static GameSnapshot whiteGlacier(List<Sprite> extra, Set<Position> explosions, Set<Position> warnings, Hud hud) {
        LoadedMap map = TestMaps.whiteGlacier();
        List<Sprite> sprites = new ArrayList<>();
        for (SpawnSpec spawn : map.spawns()) {
            sprites.add(new Sprite(kindOf(spawn), spawn.position(), ""));
        }
        for (BlockSpec block : map.blocks()) {
            sprites.add(new Sprite(EntityKind.BLOCK, block.position(), block.kind().name()));
        }
        sprites.addAll(extra);
        return snapshot(sprites, explosions, warnings, hud);
    }

    /** White Glacier terrain with exactly the given sprites, nothing else. */
    public static GameSnapshot snapshot(List<Sprite> sprites, Set<Position> explosions, Set<Position> warnings, Hud hud) {
        char[][] terrain = TestMaps.whiteGlacier().map().terrainSymbols();
        return new GameSnapshot(terrain, sprites, explosions, warnings, hud, GameState.PLAYING);
    }

    public static Hud hudWith(int secondsLeft, BombType selected, boolean remoteUnlocked) {
        return new Hud(3, 0, secondsLeft, selected, 1, 1, remoteUnlocked);
    }

    private static EntityKind kindOf(SpawnSpec spawn) {
        return switch (spawn.kind()) {
            case PLAYER -> EntityKind.PLAYER;
            case NORMAL_ENEMY -> EntityKind.NORMAL_ENEMY;
            case BOSS -> EntityKind.BOSS;
        };
    }
}
