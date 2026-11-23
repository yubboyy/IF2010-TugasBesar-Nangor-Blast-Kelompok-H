package com.nangorblast.view.cli;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.BombType;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.GameState;
import com.nangorblast.core.Position;
import com.nangorblast.core.PowerUpType;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.Sprite;

/** C-03: the board shows the F07.2 legend, three characters per tile, with D-14 priorities. */
class MapPainterTest {

    @Test
    void paint_whiteGlacierAtStart_drawsTheSpecLayout() {
        TextCanvas canvas = paint(TestSnapshots.whiteGlacierAtStart());

        assertEquals("#".repeat(42), canvas.rowText(0));
        assertEquals("### P  .  .  I  .  .  .  D  .  .  .  X ###", canvas.rowText(1));
        assertEquals("### .  .  .  I  .  .  .  .  B  .  .  . ###", canvas.rowText(7));
        assertEquals("### E  .  .  D  .  .  .  .  I  .  .  E ###", canvas.rowText(8));
    }

    @Test
    void paint_playerStandingOnOwnBomb_showsPlayer() {
        TextCanvas canvas = paint(with(new Sprite(EntityKind.BOMB, at(1, 1), BombType.NORMAL.name())));

        assertEquals('P', symbolOf(canvas, at(1, 1)));
    }

    @Test
    void paint_enemyAndBombShareATile_showsEnemy() {
        TextCanvas canvas = paint(with(new Sprite(EntityKind.BOMB, at(11, 2), BombType.NORMAL.name())));

        assertEquals('E', symbolOf(canvas, at(11, 2)));
    }

    @Test
    void paint_eachBombType_usesItsD13Symbol() {
        TextCanvas canvas = paint(with(
                new Sprite(EntityKind.BOMB, at(2, 1), BombType.NORMAL.name()),
                new Sprite(EntityKind.BOMB, at(3, 1), BombType.PUMPED.name()),
                new Sprite(EntityKind.BOMB, at(5, 1), BombType.REMOTE.name())));

        assertEquals('o', symbolOf(canvas, at(2, 1)));
        assertEquals('O', symbolOf(canvas, at(3, 1)));
        assertEquals('@', symbolOf(canvas, at(5, 1)));
        assertEquals(Style.BOMB_PUMPED, styleOf(canvas, at(3, 1)));
    }

    @Test
    void paint_bombWithoutVariant_stillDrawsABomb() {
        assertEquals('o', symbolOf(paint(with(new Sprite(EntityKind.BOMB, at(2, 1), ""))), at(2, 1)));
    }

    @Test
    void paint_powerUps_useLegendSymbols() {
        TextCanvas canvas = paint(with(
                new Sprite(EntityKind.POWER_UP, at(2, 1), PowerUpType.FIRE_UP.name()),
                new Sprite(EntityKind.POWER_UP, at(3, 1), PowerUpType.REMOTE_DETONATOR.name())));

        assertEquals('f', symbolOf(canvas, at(2, 1)));
        assertEquals('r', symbolOf(canvas, at(3, 1)));
    }

    @Test
    void paint_enemyOnPowerUp_showsEnemy() {
        TextCanvas canvas = paint(with(new Sprite(EntityKind.POWER_UP, at(11, 2), PowerUpType.HEART.name())));

        assertEquals('E', symbolOf(canvas, at(11, 2)));
    }

    @Test
    void paint_explosionOverPlayer_showsTheBlast() {
        TextCanvas canvas = paint(TestSnapshots.whiteGlacier(List.of(), Set.of(at(1, 1)), Set.of(),
                TestSnapshots.startHud()));

        assertEquals("***", tileText(canvas, at(1, 1)));
        assertEquals(Style.EXPLOSION, styleOf(canvas, at(1, 1)));
    }

    @Test
    void paint_warningOnEmptyFloor_showsWarningMarks() {
        TextCanvas canvas = paint(TestSnapshots.whiteGlacier(List.of(), Set.of(), Set.of(at(7, 7)),
                TestSnapshots.startHud()));

        assertEquals("!!!", tileText(canvas, at(7, 7)));
        assertEquals(Style.WARNING, styleOf(canvas, at(7, 7)));
    }

    @Test
    void paint_warningOverPlayer_keepsThePlayerVisible() {
        TextCanvas canvas = paint(TestSnapshots.whiteGlacier(List.of(), Set.of(), Set.of(at(1, 1)),
                TestSnapshots.startHud()));

        assertEquals("!P!", tileText(canvas, at(1, 1)));
    }

    @Test
    void paint_iceTile_usesIceStyle() {
        assertEquals(Style.ICE, styleOf(paint(TestSnapshots.whiteGlacierAtStart()), at(4, 1)));
    }

    @Test
    void paint_chasingEnemyAndVulnerableBoss_standOut() {
        TextCanvas canvas = paint(with(
                new Sprite(EntityKind.NORMAL_ENEMY, at(5, 1), Sprite.CHASE),
                new Sprite(EntityKind.BOSS, at(5, 7), Sprite.VULNERABLE)));

        assertEquals(Style.ENEMY_CHASING, styleOf(canvas, at(5, 1)));
        assertEquals(Style.BOSS_VULNERABLE, styleOf(canvas, at(5, 7)));
    }

    @Test
    void paint_everyoneDefeated_exitLooksOpen() {
        TextCanvas canvas = paint(TestSnapshots.snapshot(List.of(new Sprite(EntityKind.PLAYER, at(1, 1), "")),
                Set.of(), Set.of(), TestSnapshots.startHud()));

        assertEquals(Style.EXIT_OPEN, styleOf(canvas, at(12, 1)));
    }

    @Test
    void paint_destroyedBlock_showsFloorAgain() {
        TextCanvas canvas = paint(TestSnapshots.snapshot(List.of(), Set.of(), Set.of(), TestSnapshots.startHud()));

        assertEquals(" . ", tileText(canvas, at(8, 1)));
    }

    @Test
    void paint_unexpectedTerrainSymbol_isShownInsteadOfHidden() {
        GameSnapshot odd = new GameSnapshot(new char[][] {{'#', 'Z'}}, List.of(), Set.of(), Set.of(),
                TestSnapshots.startHud(), GameState.PLAYING);

        assertEquals(" Z ", tileText(paint(odd), at(1, 0)));
    }

    private static GameSnapshot with(Sprite... extra) {
        return TestSnapshots.whiteGlacier(List.of(extra), Set.of(), Set.of(), TestSnapshots.startHud());
    }

    private static TextCanvas paint(GameSnapshot snapshot) {
        TextCanvas canvas = new TextCanvas(snapshot.width() * Layout.TILE_WIDTH, snapshot.height());
        MapPainter.paint(canvas, 0, 0, snapshot);
        return canvas;
    }

    private static char symbolOf(TextCanvas canvas, Position tile) {
        return canvas.symbolAt(tile.x() * Layout.TILE_WIDTH + 1, tile.y());
    }

    private static Style styleOf(TextCanvas canvas, Position tile) {
        return canvas.styleAt(tile.x() * Layout.TILE_WIDTH + 1, tile.y());
    }

    private static String tileText(TextCanvas canvas, Position tile) {
        int start = tile.x() * Layout.TILE_WIDTH;
        return canvas.rowText(tile.y()).substring(start, start + Layout.TILE_WIDTH);
    }
}
