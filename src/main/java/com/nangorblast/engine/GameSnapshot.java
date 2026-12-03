package com.nangorblast.engine;

import com.nangorblast.core.GameState;
import com.nangorblast.core.Position;

import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Everything the view needs to draw one frame, copied from the world while the lock is held.
 * The render thread then draws from this copy without the lock, so drawing can't freeze the
 * game loops and the game loops can't change what is being drawn.
 *
 * <p>Fully immutable: the constructor copies every collection and the terrain array, and
 * {@link #terrain()} returns a copy. Safe to hand to another thread.
 *
 * @param terrain map tiles as legend symbols (F07.2), indexed {@code terrain[y][x]}
 * @param cheat the cheat box and badge (X-05)
 */
public record GameSnapshot(
        char[][] terrain,
        List<Sprite> sprites,
        Set<Position> explosionTiles,
        Set<Position> warningTiles,
        Hud hud,
        GameState state,
        CheatStatus cheat) {

    public GameSnapshot {
        terrain = copyOf(Objects.requireNonNull(terrain, "terrain"));
        sprites = List.copyOf(sprites);
        explosionTiles = Set.copyOf(explosionTiles);
        warningTiles = Set.copyOf(warningTiles);
        Objects.requireNonNull(hud, "hud");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(cheat, "cheat");
    }

    /** A frame without the cheat box, as before X-05. */
    public GameSnapshot(char[][] terrain, List<Sprite> sprites, Set<Position> explosionTiles,
            Set<Position> warningTiles, Hud hud, GameState state) {
        this(terrain, sprites, explosionTiles, warningTiles, hud, state, CheatStatus.NONE);
    }

    /** A copy, so a caller can't change the snapshot that the render thread is reading. */
    @Override
    public char[][] terrain() {
        return copyOf(terrain);
    }

    public int width() {
        return terrain.length == 0 ? 0 : terrain[0].length;
    }

    public int height() {
        return terrain.length;
    }

    private static char[][] copyOf(char[][] source) {
        char[][] copy = new char[source.length][];
        for (int row = 0; row < source.length; row++) {
            copy[row] = source[row].clone();
        }
        return copy;
    }
}
