package com.nangorblast.view.cli;

import java.util.Objects;

import com.nangorblast.engine.GameSnapshot;

/** The running game (F09.3 "Print Map"): title, map, HUD, legend, keys and a hint for the moment. */
final class GameScreen implements CliScreen {

    // D-19 keys. TODO(nagita): read them from Yubi's KeyBindings (C-04) once it can describe its keys.
    static final String KEYS = "Keys    W A S D move   B bomb   N E R bomb type   Q detonate   P pause";

    private static final int LEFT_MARGIN = 1;
    private static final int LEVEL_NAME_COLUMN = 15;
    private static final String LEGEND = "Legend  P you  E enemy  B Mantis  # wall  D block  R hard block  I ice  X exit";
    private static final String LEGEND_MORE = "        o O @ bombs   * blast   ! attack zone   + f s r h power-ups";

    private final GameSnapshot snapshot;
    private final String levelName;

    GameScreen(GameSnapshot snapshot, String levelName) {
        this.snapshot = Objects.requireNonNull(snapshot, "snapshot");
        this.levelName = Objects.requireNonNull(levelName, "levelName");
    }

    @Override
    public void paint(TextCanvas canvas) {
        canvas.write(LEFT_MARGIN, Layout.TITLE_ROW, "NANGOR BLAST", Style.TITLE);
        canvas.write(LEVEL_NAME_COLUMN, Layout.TITLE_ROW, "-  " + levelName, Style.ACCENT);
        int mapWidth = snapshot.width() * Layout.TILE_WIDTH + 2;
        int mapHeight = snapshot.height() + 2;
        canvas.frame(Layout.MAP_BOX_LEFT, Layout.BOX_TOP, mapWidth, mapHeight, "", Style.FRAME);
        MapPainter.paint(canvas, Layout.MAP_BOX_LEFT + 1, Layout.BOX_TOP + 1, snapshot);
        HudPainter.paint(canvas, Layout.HUD_BOX_LEFT, Layout.BOX_TOP, snapshot);
        canvas.write(LEFT_MARGIN, Layout.LEGEND_ROW, LEGEND, Style.DIM);
        canvas.write(LEFT_MARGIN, Layout.LEGEND_ROW + 1, LEGEND_MORE, Style.DIM);
        canvas.write(LEFT_MARGIN, Layout.KEYS_ROW, KEYS, Style.HUD_LABEL);
        GameProgress.of(snapshot).hint()
                .ifPresent(hint -> canvas.writeCentered(Layout.MESSAGE_ROW, ">> " + hint + " <<", Style.ACCENT));
    }
}
