package com.nangorblast.view.gui;

import static com.nangorblast.view.gui.SfxSynth.layer;
import static com.nangorblast.view.gui.SfxSynth.noise;
import static com.nangorblast.view.gui.SfxSynth.rest;
import static com.nangorblast.view.gui.SfxSynth.sine;
import static com.nangorblast.view.gui.SfxSynth.square;
import static com.nangorblast.view.gui.SfxSynth.triangle;

import java.util.List;

import com.nangorblast.view.gui.SfxSynth.Layer;

/**
 * Every sound of the GUI, written as a recipe of tones the way {@link SpriteArt} writes pictures as
 * text. They were composed for this game: there are no audio files and no third-party assets.
 *
 * <p>A tone is (start Hz, end Hz, seconds, volume 0..1). Tones of one layer follow each other and
 * layers play together. Volume is the mix: footsteps and the cursor are quiet because they repeat
 * several times a second, explosions, hurt and the end jingles are the loudest (doc/DESIGN.md).
 */
enum Sfx {
    // Screens and menus
    SELECT(layer(square(520, 520, 0.04, 0.16), square(780, 780, 0.06, 0.16))),
    ERROR(layer(square(170, 160, 0.09, 0.22), rest(0.03), square(140, 120, 0.14, 0.22))),
    PAUSE(layer(triangle(659, 659, 0.08, 0.34), triangle(440, 440, 0.14, 0.34))),
    RESUME(layer(triangle(440, 440, 0.08, 0.34), triangle(659, 659, 0.14, 0.34))),
    START(
            layer(square(294, 294, 0.09, 0.18), square(440, 440, 0.09, 0.18), square(392, 392, 0.09, 0.18),
                    square(587, 587, 0.26, 0.2)),
            layer(triangle(147, 147, 0.27, 0.3), triangle(147, 147, 0.26, 0.3))),
    WIN(
            layer(square(587, 587, 0.12, 0.2), square(740, 740, 0.12, 0.2), square(659, 659, 0.12, 0.2),
                    square(880, 880, 0.2, 0.2), rest(0.06), square(1175, 1175, 0.55, 0.22)),
            layer(triangle(147, 147, 0.36, 0.34), triangle(220, 220, 0.26, 0.34), triangle(147, 147, 0.55, 0.36))),
    LOSE(
            layer(triangle(349, 349, 0.22, 0.4), triangle(311, 311, 0.22, 0.4), triangle(233, 233, 0.22, 0.4),
                    triangle(156, 110, 0.7, 0.45)),
            layer(rest(0.66), noise(700, 90, 0.7, 0.2))),

    // Deeper
    STEP(layer(noise(1500, 500, 0.045, 0.07))),
    SLIDE(layer(noise(9000, 3800, 0.16, 0.06)), layer(sine(2100, 1300, 0.16, 0.05))),
    HURT(layer(square(520, 110, 0.3, 0.3)), layer(noise(2500, 300, 0.22, 0.3))),
    PICKUP(layer(square(659, 659, 0.05, 0.18), square(880, 880, 0.05, 0.18), square(1109, 1109, 0.14, 0.18))),
    REMOTE_UNLOCK(
            layer(square(1200, 1200, 0.05, 0.16), rest(0.04), square(1200, 1200, 0.05, 0.16), rest(0.04),
                    square(1600, 1800, 0.22, 0.18)),
            layer(sine(300, 900, 0.4, 0.2))),

    // Bombs and blocks
    BOMB_PLACE(layer(sine(190, 70, 0.11, 0.36)), layer(noise(3000, 900, 0.03, 0.06))),
    EXPLOSION(layer(noise(5000, 180, 0.6, 0.44)), layer(sine(130, 32, 0.5, 0.42))),
    BLOCK_BREAK(layer(noise(2800, 600, 0.08, 0.3), noise(1600, 300, 0.14, 0.24))),

    // Enemies and Mantis
    ENEMY_DOWN(layer(square(700, 160, 0.16, 0.2), square(240, 90, 0.12, 0.18))),
    HATCH(layer(square(900, 1400, 0.06, 0.13), rest(0.03), square(1000, 1600, 0.06, 0.13), rest(0.03),
            square(1100, 1900, 0.09, 0.13))),
    BOSS_WARNING(layer(square(880, 880, 0.08, 0.2), square(622, 622, 0.08, 0.2), square(880, 880, 0.08, 0.2),
            square(622, 622, 0.14, 0.2))),
    BOSS_STRIKE(layer(noise(11000, 1200, 0.2, 0.36)), layer(sine(240, 55, 0.26, 0.36))),
    BOSS_VULNERABLE(layer(triangle(740, 740, 0.09, 0.4), triangle(988, 988, 0.09, 0.4), triangle(1480, 1480, 0.3, 0.4))),
    BOSS_DOWN(
            layer(square(520, 60, 0.9, 0.28)),
            layer(noise(4000, 120, 1.1, 0.34)),
            layer(rest(0.55), triangle(440, 880, 0.45, 0.24))),

    // The level
    EXIT_OPEN(layer(triangle(523, 523, 0.1, 0.36), triangle(784, 784, 0.1, 0.36), triangle(698, 698, 0.1, 0.36),
            triangle(1047, 1047, 0.34, 0.38))),
    LOW_TIME(layer(square(988, 988, 0.1, 0.18), rest(0.08), square(988, 988, 0.1, 0.18), rest(0.08),
            square(988, 988, 0.16, 0.18))),
    COUNTDOWN(layer(sine(1320, 1320, 0.07, 0.3))),

    // Map Maker
    CURSOR(layer(sine(980, 980, 0.025, 0.06))),
    TILE(layer(triangle(392, 294, 0.07, 0.32)));

    private final List<Layer> layers;

    Sfx(Layer... layers) {
        this.layers = List.of(layers);
    }

    List<Layer> layers() {
        return layers;
    }
}
