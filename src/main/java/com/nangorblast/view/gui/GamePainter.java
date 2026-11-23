package com.nangorblast.view.gui;

import java.util.Comparator;
import java.util.List;

import com.nangorblast.core.Position;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.Sprite;
import com.nangorblast.view.GameProgress;
import com.nangorblast.view.UiText;

/**
 * The running game (G-02, F09.3 "Print Map"): board, HUD, the most urgent hint and the keys. It
 * only reads the snapshot. Inside a tile the order is D-14: ground, block, power-up, bomb, enemy,
 * boss, player, then attack warning and short effects, then explosion on top.
 */
final class GamePainter {

    private static final int FRAME_THICKNESS = 2;
    private static final int MAP_CENTER_X = GuiLayout.MAP_X + GuiLayout.MAP_WIDTH / 2;

    private GamePainter() {
    }

    static void paint(GuiCanvas canvas, GuiScreen.Game game, Animation animation) {
        GameSnapshot snapshot = game.snapshot();
        GameProgress progress = GameProgress.of(snapshot);
        Panels.header(canvas, "-  " + game.levelName());
        mapFrame(canvas);
        ground(canvas, snapshot.terrain(), progress.isExitOpen());

        List<Sprite> bottomToTop = snapshot.sprites().stream()
                .sorted(Comparator.comparingInt(sprite -> SpriteChooser.layer(sprite.kind())))
                .toList();
        for (Sprite sprite : bottomToTop) {
            canvas.sprite(SpriteChooser.entity(sprite, animation.facing()),
                    GuiLayout.tileX(sprite.position().x()) + animation.shiftX(sprite),
                    GuiLayout.tileY(sprite.position().y()) + animation.shiftY(sprite), GuiLayout.TILE);
        }
        snapshot.warningTiles().forEach(position -> tile(canvas, SpriteId.WARNING, position));
        animation.effects().forEach(effect -> tile(canvas, effect.id(), effect.at()));
        snapshot.explosionTiles().forEach(position -> tile(canvas, SpriteId.EXPLOSION, position));

        HudPanel.paint(canvas, snapshot);
        progress.hint().ifPresent(hint ->
                canvas.textCentered(">> " + hint + " <<", MAP_CENTER_X, GuiLayout.HINT_Y, Tint.ACCENT));
        canvas.text(UiText.KEYS, GuiLayout.MARGIN, GuiLayout.KEYS_Y, Tint.HUD_LABEL);
    }

    /** The border around the board; the Map Maker uses the same one. */
    static void mapFrame(GuiCanvas canvas) {
        canvas.frame(GuiLayout.MAP_X - FRAME_THICKNESS, GuiLayout.MAP_Y - FRAME_THICKNESS,
                GuiLayout.MAP_WIDTH + 2 * FRAME_THICKNESS, GuiLayout.MAP_HEIGHT + 2 * FRAME_THICKNESS, Tint.FRAME);
    }

    private static void ground(GuiCanvas canvas, char[][] terrain, boolean exitOpen) {
        for (int y = 0; y < terrain.length; y++) {
            for (int x = 0; x < terrain[y].length; x++) {
                canvas.sprite(SpriteChooser.terrain(terrain[y][x], exitOpen), GuiLayout.tileX(x), GuiLayout.tileY(y),
                        GuiLayout.TILE);
            }
        }
    }

    private static void tile(GuiCanvas canvas, SpriteId id, Position at) {
        canvas.sprite(id, GuiLayout.tileX(at.x()), GuiLayout.tileY(at.y()), GuiLayout.TILE);
    }
}
