package com.nangorblast.view.gui;

/**
 * Draws whichever {@link GuiScreen} is showing (G-03). Every frame starts from a cleared window, so
 * a screen never has to know what was drawn before it.
 *
 * <p>The switch over the sealed screen type is checked by the compiler: a new screen without a
 * painter does not build.
 */
final class ScreenPainter {

    private ScreenPainter() {
    }

    /** The screen with nothing in motion. */
    static void paint(GuiCanvas canvas, GuiScreen screen) {
        paint(canvas, screen, new Animation());
    }

    static void paint(GuiCanvas canvas, GuiScreen screen, Animation animation) {
        canvas.fill(0, 0, GuiLayout.WIDTH, GuiLayout.HEIGHT, Tint.BACKGROUND);
        switch (screen) {
            case GuiScreen.Blank blank -> { }
            case GuiScreen.Menu menu -> MenuPainter.paint(canvas, menu);
            case GuiScreen.HowToPlay howToPlay -> HowToPlayPainter.paint(canvas, howToPlay);
            case GuiScreen.Game game -> GamePainter.paint(canvas, game, animation);
            case GuiScreen.Pause pause -> PausePainter.paint(canvas, pause, animation);
            case GuiScreen.GameOver over -> GameOverPainter.paint(canvas, over);
            case GuiScreen.Maker maker -> MakerPainter.paint(canvas, maker.frame());
        }
    }
}
