package com.nangorblast.view.cli;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.nangorblast.core.EntityKind;
import com.nangorblast.core.Position;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.Sprite;
import com.nangorblast.view.GameProgress;

/**
 * Draws the board of a snapshot, three characters per tile (C-03, F09.3 "Print Map").
 *
 * <p>Draw priority follows D-14: explosion, then attack warning, then player, boss, enemy, bomb,
 * power-up, block, terrain. One refinement: a warned tile that holds someone keeps their symbol
 * between the warning marks ("!P!"), so players never lose sight of themselves in a Mantis attack
 * zone. An empty warned tile is "!!!" and an exploding tile is "***".
 */
final class MapPainter {

    // D-14: when several entities share a tile, the earliest kind in this list is the one drawn.
    private static final List<EntityKind> DRAW_ORDER = List.of(
            EntityKind.PLAYER,
            EntityKind.BOSS,
            EntityKind.NORMAL_ENEMY,
            EntityKind.BOMB,
            EntityKind.POWER_UP,
            EntityKind.BLOCK);

    private MapPainter() {
    }

    /** Draws the map with its top-left tile at ({@code left}, {@code top}). */
    static void paint(TextCanvas canvas, int left, int top, GameSnapshot snapshot) {
        char[][] terrain = snapshot.terrain(); // a copy, so take it once per frame
        Map<Position, Sprite> topSprites = topSpritePerTile(snapshot.sprites());
        boolean exitOpen = GameProgress.of(snapshot).isExitOpen();
        for (int y = 0; y < terrain.length; y++) {
            for (int x = 0; x < terrain[y].length; x++) {
                Position tile = new Position(x, y);
                TileLook ground = TileLooks.terrain(terrain[y][x], exitOpen);
                drawTile(canvas, left + x * Layout.TILE_WIDTH, top + y,
                        lookAt(tile, ground, topSprites.get(tile), snapshot));
            }
        }
    }

    private static Cell lookAt(Position tile, TileLook ground, Sprite occupant, GameSnapshot snapshot) {
        if (snapshot.explosionTiles().contains(tile)) {
            return new Cell(TileLooks.EXPLOSION, TileLooks.EXPLOSION, Style.EXPLOSION);
        }
        if (snapshot.warningTiles().contains(tile)) {
            char middle = occupant == null ? TileLooks.WARNING : TileLooks.sprite(occupant).symbol();
            return new Cell(TileLooks.WARNING, middle, Style.WARNING);
        }
        TileLook look = occupant == null ? ground : TileLooks.sprite(occupant);
        return new Cell(look.fillsTile() ? look.symbol() : ' ', look.symbol(), look.style());
    }

    private static Map<Position, Sprite> topSpritePerTile(List<Sprite> sprites) {
        Map<Position, Sprite> top = new HashMap<>();
        for (Sprite sprite : sprites) {
            Sprite current = top.get(sprite.position());
            if (current == null || drawsAbove(sprite, current)) {
                top.put(sprite.position(), sprite);
            }
        }
        return top;
    }

    private static boolean drawsAbove(Sprite candidate, Sprite current) {
        return DRAW_ORDER.indexOf(candidate.kind()) < DRAW_ORDER.indexOf(current.kind());
    }

    private static void drawTile(TextCanvas canvas, int column, int row, Cell cell) {
        canvas.put(column, row, cell.side(), cell.style());
        canvas.put(column + 1, row, cell.middle(), cell.style());
        canvas.put(column + 2, row, cell.side(), cell.style());
    }

    /** The three characters of one tile: side, middle, side. */
    private record Cell(char side, char middle, Style style) {
    }
}
