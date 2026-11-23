package com.nangorblast.view.gui;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.BlockType;
import com.nangorblast.core.BombType;
import com.nangorblast.core.Direction;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.Position;
import com.nangorblast.core.PowerUpType;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.Hud;
import com.nangorblast.engine.Sprite;
import com.nangorblast.map.MapSymbol;
import com.nangorblast.view.UiText;
import com.nangorblast.view.cli.TestSnapshots;
import com.nangorblast.view.gui.RecordingCanvas.Kind;
import com.nangorblast.view.gui.RecordingCanvas.Op;

/** G-02: the board of the GUI shows the same things, in the same priority, as the CLI (F09.3, D-14). */
class GamePainterTest {

    @Test
    void layout_theMapIsFourteenByTenWholeSpriteMultiples() {
        assertEquals(14 * GuiLayout.TILE, GuiLayout.MAP_WIDTH);
        assertEquals(10 * GuiLayout.TILE, GuiLayout.MAP_HEIGHT);
        assertEquals(0, GuiLayout.TILE % SpriteArt.SIZE, "sprites must scale by a whole number to stay crisp");
    }

    @Test
    void layout_mapPanelAndBottomLinesFitTheWindowWithoutOverlapping() {
        assertTrue(GuiLayout.MAP_X + GuiLayout.MAP_WIDTH <= GuiLayout.PANEL_X);
        assertTrue(GuiLayout.PANEL_X + GuiLayout.PANEL_WIDTH + GuiLayout.MARGIN <= GuiLayout.WIDTH);
        assertTrue(GuiLayout.MAP_Y + GuiLayout.MAP_HEIGHT <= GuiLayout.HINT_Y);
        assertTrue(GuiLayout.HINT_Y + RecordingCanvas.LINE_HEIGHT <= GuiLayout.KEYS_Y);
        assertTrue(GuiLayout.KEYS_Y + RecordingCanvas.LINE_HEIGHT <= GuiLayout.HEIGHT);
        assertEquals(GuiLayout.MAP_Y, GuiLayout.PANEL_Y);
        assertEquals(GuiLayout.MAP_HEIGHT, GuiLayout.PANEL_HEIGHT);
    }

    @Test
    void chooser_groundSymbols() {
        assertEquals(SpriteId.WALL, SpriteChooser.terrain('#', false));
        assertEquals(SpriteId.FLOOR, SpriteChooser.terrain('.', false));
        assertEquals(SpriteId.ICE, SpriteChooser.terrain('I', false));
        assertEquals(SpriteId.EXIT, SpriteChooser.terrain('X', false));
        assertEquals(SpriteId.EXIT_OPEN, SpriteChooser.terrain('X', true));
        assertEquals(SpriteId.FLOOR, SpriteChooser.terrain('?', true), "an unexpected symbol is drawn as floor");
    }

    @Test
    void chooser_entitiesAndTheirStates() {
        assertEquals(SpriteId.PLAYER, entity(EntityKind.PLAYER, ""));
        assertEquals(SpriteId.PLAYER_INVULNERABLE, entity(EntityKind.PLAYER, Sprite.INVULNERABLE));
        assertEquals(SpriteId.ENEMY, entity(EntityKind.NORMAL_ENEMY, ""));
        assertEquals(SpriteId.ENEMY_CHASING, entity(EntityKind.NORMAL_ENEMY, Sprite.CHASE));
        assertEquals(SpriteId.HATCHLING, entity(EntityKind.NORMAL_ENEMY, Sprite.HATCHLING));
        assertEquals(SpriteId.BOSS, entity(EntityKind.BOSS, ""));
        assertEquals(SpriteId.BOSS_VULNERABLE, entity(EntityKind.BOSS, Sprite.VULNERABLE));
        assertEquals(SpriteId.BOMB_NORMAL, entity(EntityKind.BOMB, BombType.NORMAL.name()));
        assertEquals(SpriteId.BOMB_PUMPED, entity(EntityKind.BOMB, BombType.PUMPED.name()));
        assertEquals(SpriteId.BOMB_REMOTE, entity(EntityKind.BOMB, BombType.REMOTE.name()));
        assertEquals(SpriteId.POWER_BOMB_UP, entity(EntityKind.POWER_UP, PowerUpType.BOMB_UP.name()));
        assertEquals(SpriteId.POWER_FIRE_UP, entity(EntityKind.POWER_UP, PowerUpType.FIRE_UP.name()));
        assertEquals(SpriteId.POWER_SPEED_UP, entity(EntityKind.POWER_UP, PowerUpType.SPEED_UP.name()));
        assertEquals(SpriteId.POWER_REMOTE, entity(EntityKind.POWER_UP, PowerUpType.REMOTE_DETONATOR.name()));
        assertEquals(SpriteId.POWER_HEART, entity(EntityKind.POWER_UP, PowerUpType.HEART.name()));
        assertEquals(SpriteId.BLOCK_DESTRUCTIBLE, entity(EntityKind.BLOCK, BlockType.DESTRUCTIBLE.name()));
        assertEquals(SpriteId.BLOCK_REINFORCED, entity(EntityKind.BLOCK, BlockType.REINFORCED.name()));
        assertEquals(SpriteId.WALL, entity(EntityKind.BLOCK, BlockType.INDESTRUCTIBLE.name()));
    }

    @Test
    void chooser_anUnknownVariantStillDrawsTheBaseSprite() {
        assertEquals(SpriteId.PLAYER, entity(EntityKind.PLAYER, "SHIELDED"));
        assertEquals(SpriteId.ENEMY, entity(EntityKind.NORMAL_ENEMY, "FROZEN"));
        assertEquals(SpriteId.BOSS, entity(EntityKind.BOSS, "ENRAGED"));
        assertEquals(SpriteId.BOMB_NORMAL, entity(EntityKind.BOMB, ""));
        assertEquals(SpriteId.BLOCK_DESTRUCTIBLE, entity(EntityKind.BLOCK, ""));
    }

    @Test
    void chooser_everyLegendSymbolHasASpriteForTheMapMaker() {
        assertEquals(SpriteId.WALL, SpriteChooser.symbol(MapSymbol.WALL));
        assertEquals(SpriteId.BLOCK_DESTRUCTIBLE, SpriteChooser.symbol(MapSymbol.DESTRUCTIBLE_BLOCK));
        assertEquals(SpriteId.BLOCK_REINFORCED, SpriteChooser.symbol(MapSymbol.REINFORCED_BLOCK));
        assertEquals(SpriteId.FLOOR, SpriteChooser.symbol(MapSymbol.FLOOR));
        assertEquals(SpriteId.PLAYER, SpriteChooser.symbol(MapSymbol.PLAYER_SPAWN));
        assertEquals(SpriteId.ENEMY, SpriteChooser.symbol(MapSymbol.ENEMY_SPAWN));
        assertEquals(SpriteId.BOSS, SpriteChooser.symbol(MapSymbol.BOSS_SPAWN));
        assertEquals(SpriteId.EXIT, SpriteChooser.symbol(MapSymbol.EXIT));
        assertEquals(SpriteId.ICE, SpriteChooser.symbol(MapSymbol.ICE));
        assertEquals(SpriteId.POWER_BOMB_UP, SpriteChooser.symbol(MapSymbol.BOMB_UP));
        assertEquals(SpriteId.POWER_FIRE_UP, SpriteChooser.symbol(MapSymbol.FIRE_UP));
        assertEquals(SpriteId.POWER_SPEED_UP, SpriteChooser.symbol(MapSymbol.SPEED_UP));
        assertEquals(SpriteId.POWER_REMOTE, SpriteChooser.symbol(MapSymbol.REMOTE_DETONATOR));
        assertEquals(SpriteId.POWER_HEART, SpriteChooser.symbol(MapSymbol.HEART));
    }

    @Test
    void drawsEveryGroundTileAtItsPlace() {
        RecordingCanvas canvas = paint(TestSnapshots.snapshot(List.of(), Set.of(), Set.of(), TestSnapshots.startHud()));

        List<Op> ground = canvas.ofKind(Kind.SPRITE);
        assertEquals(140, ground.size());
        assertEquals(List.of(SpriteId.WALL), canvas.spritesAt(tileX(0), tileY(0)));
        assertEquals(List.of(SpriteId.FLOOR), canvas.spritesAt(tileX(1), tileY(1)));
        assertEquals(List.of(SpriteId.ICE), canvas.spritesAt(tileX(4), tileY(1)));
        assertEquals(List.of(SpriteId.EXIT_OPEN), canvas.spritesAt(tileX(12), tileY(1)),
                "with nobody left on the map the exit is open");
        assertEquals(List.of(SpriteId.WALL), canvas.spritesAt(tileX(13), tileY(9)));
        assertTrue(ground.stream().allMatch(op -> op.width() == GuiLayout.TILE));
    }

    @Test
    void entitiesStandOnTheGroundOfTheirTile() {
        RecordingCanvas canvas = paint(TestSnapshots.whiteGlacierAtStart());

        assertEquals(List.of(SpriteId.FLOOR, SpriteId.PLAYER), canvas.spritesAt(tileX(1), tileY(1)));
        assertEquals(List.of(SpriteId.FLOOR, SpriteId.BOSS), canvas.spritesAt(tileX(9), tileY(7)));
        assertEquals(List.of(SpriteId.FLOOR, SpriteId.BLOCK_DESTRUCTIBLE), canvas.spritesAt(tileX(8), tileY(1)));
        assertEquals(List.of(SpriteId.EXIT), canvas.spritesAt(tileX(12), tileY(1)), "enemies remain, so the exit is shut");
        assertEquals(5, canvas.sprites(SpriteId.ENEMY).size());
    }

    @Test
    void drawOrderInOneTileFollowsD14WhateverOrderTheEngineSends() {
        Position tile = at(2, 1);
        RecordingCanvas canvas = paint(TestSnapshots.snapshot(List.of(
                new Sprite(EntityKind.PLAYER, tile, ""),
                new Sprite(EntityKind.BOMB, tile, BombType.NORMAL.name()),
                new Sprite(EntityKind.BOSS, tile, ""),
                new Sprite(EntityKind.POWER_UP, tile, PowerUpType.HEART.name()),
                new Sprite(EntityKind.NORMAL_ENEMY, tile, ""),
                new Sprite(EntityKind.BLOCK, tile, BlockType.DESTRUCTIBLE.name())),
                Set.of(), Set.of(), TestSnapshots.startHud()));

        assertEquals(List.of(SpriteId.FLOOR, SpriteId.BLOCK_DESTRUCTIBLE, SpriteId.POWER_HEART, SpriteId.BOMB_NORMAL,
                SpriteId.ENEMY, SpriteId.BOSS, SpriteId.PLAYER), canvas.spritesAt(tileX(2), tileY(1)));
    }

    @Test
    void anExplosionCoversEverythingOnItsTile() {
        Position tile = at(2, 1);
        RecordingCanvas canvas = paint(TestSnapshots.snapshot(List.of(new Sprite(EntityKind.PLAYER, tile, "")),
                Set.of(tile), Set.of(tile), TestSnapshots.startHud()));

        List<SpriteId> drawn = canvas.spritesAt(tileX(2), tileY(1));
        assertEquals(SpriteId.EXPLOSION, drawn.get(drawn.size() - 1));
        assertEquals(1, canvas.sprites(SpriteId.EXPLOSION).size());
    }

    @Test
    void aWarningIsDrawnOverTheOccupantWhichStaysVisibleInTheMiddle() {
        Position tile = at(2, 1);
        RecordingCanvas canvas = paint(TestSnapshots.snapshot(List.of(new Sprite(EntityKind.PLAYER, tile, "")),
                Set.of(), Set.of(tile, at(3, 1)), TestSnapshots.startHud()));

        assertEquals(List.of(SpriteId.FLOOR, SpriteId.PLAYER, SpriteId.WARNING), canvas.spritesAt(tileX(2), tileY(1)));
        assertEquals(List.of(SpriteId.FLOOR, SpriteId.WARNING), canvas.spritesAt(tileX(3), tileY(1)));
    }

    @Test
    void showsTheGameTitleTheLevelNameAndTheKeys() {
        RecordingCanvas canvas = paint(new GuiScreen.Game(TestSnapshots.whiteGlacierAtStart(), "Custom Map"));

        assertEquals(Tint.TITLE, canvas.blockText(UiText.GAME_TITLE).tint());
        assertEquals(Tint.ACCENT, canvas.text("-  Custom Map").tint());
        assertEquals(GuiLayout.KEYS_Y, canvas.text(UiText.KEYS).y());
    }

    @Test
    void theHintLineOnlyAppearsWhenSomethingIsUrgent() {
        RecordingCanvas calm = paint(TestSnapshots.whiteGlacierAtStart());
        RecordingCanvas danger = paint(TestSnapshots.whiteGlacier(List.of(), Set.of(), Set.of(at(1, 1)),
                TestSnapshots.startHud()));

        assertFalse(calm.textContaining(">>").isPresent());
        Op hint = danger.text(">> Mantis attack incoming - get off the ! tiles! <<");
        assertEquals(Tint.ACCENT, hint.tint());
        assertEquals(GuiLayout.HINT_Y, hint.y());
    }

    @Test
    void aBusyFrameStaysInsideTheWindow() {
        Hud busiest = new Hud(5, 999_999, 59, BombType.REMOTE, 3, 5, true);
        GameSnapshot snapshot = TestSnapshots.whiteGlacier(List.of(
                new Sprite(EntityKind.BOMB, at(2, 1), BombType.PUMPED.name()),
                new Sprite(EntityKind.BOSS, at(9, 7), Sprite.VULNERABLE)),
                Set.of(at(3, 1), at(3, 2)), Set.of(at(1, 1)), busiest);

        paint(snapshot).assertInsideWindow();
    }

    @Test
    void chooser_deeperHasAPictureForEachDirectionAlsoWhileInvulnerable() {
        Sprite deeper = new Sprite(EntityKind.PLAYER, at(1, 1), "");
        Sprite ghost = new Sprite(EntityKind.PLAYER, at(1, 1), Sprite.INVULNERABLE);

        assertEquals(SpriteId.PLAYER, SpriteChooser.entity(deeper, Direction.DOWN));
        assertEquals(SpriteId.PLAYER_UP, SpriteChooser.entity(deeper, Direction.UP));
        assertEquals(SpriteId.PLAYER_LEFT, SpriteChooser.entity(deeper, Direction.LEFT));
        assertEquals(SpriteId.PLAYER_RIGHT, SpriteChooser.entity(deeper, Direction.RIGHT));
        assertEquals(SpriteId.PLAYER_INVULNERABLE_UP, SpriteChooser.entity(ghost, Direction.UP));
        assertEquals(SpriteId.PLAYER_INVULNERABLE_LEFT, SpriteChooser.entity(ghost, Direction.LEFT));
        assertEquals(SpriteId.PLAYER_INVULNERABLE_RIGHT, SpriteChooser.entity(ghost, Direction.RIGHT));
        assertEquals(SpriteId.BOSS, SpriteChooser.entity(new Sprite(EntityKind.BOSS, at(9, 7), ""), Direction.UP));
    }

    @Test
    void anAnimatedStepIsDrawnBetweenTheTilesFacingThatWay() {
        GuiScreen.Game before = new GuiScreen.Game(TestSnapshots.snapshot(List.of(
                new Sprite(EntityKind.PLAYER, at(1, 1), "")), Set.of(), Set.of(), TestSnapshots.startHud()), "Level");
        GuiScreen.Game after = new GuiScreen.Game(TestSnapshots.snapshot(List.of(
                new Sprite(EntityKind.PLAYER, at(2, 1), "")), Set.of(), Set.of(), TestSnapshots.startHud()), "Level");
        Animation animation = new Animation();
        animation.follow(before, after, Cues.between(before, after));
        animation.advance(0.09f, new GuiScreen.Blank());
        RecordingCanvas canvas = new RecordingCanvas();

        ScreenPainter.paint(canvas, after, animation);

        Op deeper = canvas.sprites(SpriteId.PLAYER_RIGHT).get(0);
        assertTrue(deeper.x() > tileX(1) && deeper.x() < tileX(2), deeper.toString());
        assertEquals(tileY(1), deeper.y());
    }

    @Test
    void effectsAreDrawnAtTheirTile() {
        Sprite bomb = new Sprite(EntityKind.BOMB, at(2, 1), BombType.NORMAL.name());
        GuiScreen.Game before = new GuiScreen.Game(TestSnapshots.snapshot(List.of(bomb), Set.of(), Set.of(),
                TestSnapshots.startHud()), "Level");
        GuiScreen.Game after = new GuiScreen.Game(TestSnapshots.snapshot(List.of(), Set.of(), Set.of(),
                TestSnapshots.startHud()), "Level");
        Animation animation = new Animation();
        animation.follow(before, after, Cues.between(before, after));
        RecordingCanvas canvas = new RecordingCanvas();

        ScreenPainter.paint(canvas, after, animation);

        assertEquals(List.of(SpriteId.FLOOR, SpriteId.PUFF), canvas.spritesAt(tileX(2), tileY(1)));
    }

    private static SpriteId entity(EntityKind kind, String variant) {
        return SpriteChooser.entity(new Sprite(kind, at(1, 1), variant));
    }

    private static int tileX(int x) {
        return GuiLayout.MAP_X + x * GuiLayout.TILE;
    }

    private static int tileY(int y) {
        return GuiLayout.MAP_Y + y * GuiLayout.TILE;
    }

    private static RecordingCanvas paint(GameSnapshot snapshot) {
        return paint(new GuiScreen.Game(snapshot, "White Glacier"));
    }

    private static RecordingCanvas paint(GuiScreen.Game game) {
        RecordingCanvas canvas = new RecordingCanvas();
        ScreenPainter.paint(canvas, game);
        // The HUD has its own test; here only the board and the lines around it matter.
        canvas.ops.removeIf(op -> op.kind() == Kind.SPRITE
                && (op.sprite() == SpriteId.HEART_FULL || op.sprite() == SpriteId.HEART_EMPTY));
        return canvas;
    }
}
