package com.nangorblast.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.utils.GdxNativesLoader;

/** The parts of the 3D look that are plain maths, so they are checked without a window (G-06 prototype). */
class Gui3dTest {

    private static final float SLACK = 0.002f;

    @BeforeAll
    static void loadMatrixMaths() {
        GdxNativesLoader.load(); // LibGDX multiplies matrices in native code; it needs no window or display
    }

    @Test
    void theWholeBoardFitsBetweenTheHudBarsAsCloseAsItCanAndCentred() {
        PerspectiveCamera camera = new PerspectiveCamera(30, GuiLayout.WIDTH, GuiLayout.HEIGHT);
        BoardCamera.frame(camera, 14, 10, 52, HudPainter.BOARD_TOP, HudPainter.BOARD_BOTTOM);

        float[] box = BoardCamera.span(camera, 14, 10);
        assertTrue(box[0] >= -BoardCamera.SIDE - SLACK && box[1] <= BoardCamera.SIDE + SLACK, "inside left and right");
        assertTrue(box[2] >= HudPainter.BOARD_BOTTOM - SLACK && box[3] <= HudPainter.BOARD_TOP + SLACK,
                "between the HUD bars");
        boolean filled = box[1] - box[0] > 2 * BoardCamera.SIDE - 0.02f
                || box[3] - box[2] > HudPainter.BOARD_TOP - HudPainter.BOARD_BOTTOM - 0.02f;
        assertTrue(filled, "no closer camera would still fit");
        assertEquals((HudPainter.BOARD_TOP + HudPainter.BOARD_BOTTOM) / 2, (box[2] + box[3]) / 2, 0.01f, "centred");
    }

    @Test
    void roundedBoxGridRunsFromCornerToCornerAndKeepsTheFlatMiddle() {
        float[] steps = Toys.rim(0.5f, 0.1f);

        assertEquals(-0.5f, steps[0], 1e-5f);
        assertEquals(0.5f, steps[steps.length - 1], 1e-5f);
        assertEquals(-0.4f, steps[steps.length / 2 - 1], 1e-5f, "where the flat middle starts");
        assertEquals(0.4f, steps[steps.length / 2], 1e-5f);
        for (int i = 1; i < steps.length; i++) {
            assertTrue(steps[i] >= steps[i - 1], "in order, so no face is turned inside out");
        }
    }

    @Test
    void bubbleLettersAreMeasuredLikeTheyAreDrawn() {
        assertEquals(69, GuiCanvas.bubbleWidth("Nangor Blast", 1), 1e-5f, "five-cell letters, one-cell gaps");
        assertTrue(GuiCanvas.bubbleWidth("Nangor Blast", 10.5f) < GuiLayout.WIDTH - 32, "the menu's title fits");
        assertEquals(50, GuiCanvas.bubbleWidth("05:00", 2), 1e-5f, "a colon is one cell wide");
    }

    @Test
    void theOutfitListWrapsAroundBothWays() {
        assertEquals(AvatarLook.ARCTIC_FOX, AvatarLook.GLACIER_SCOUT.step(-1));
        assertEquals(AvatarLook.GLACIER_SCOUT, AvatarLook.ARCTIC_FOX.step(1));
        assertEquals(AvatarLook.POLAR_BEAR, AvatarLook.GLACIER_SCOUT.step(1));
    }
}
