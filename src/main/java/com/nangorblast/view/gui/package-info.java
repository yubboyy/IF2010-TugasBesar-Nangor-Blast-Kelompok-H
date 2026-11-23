/**
 * The GUI (bonus B01): a second {@link com.nangorblast.view.GameView} that draws the same model in a
 * LibGDX window (MVC). The game threads only hand over an immutable
 * {@link com.nangorblast.view.gui.GuiScreen}; the LibGDX thread draws the latest one.
 *
 * <p>Painters draw through {@link com.nangorblast.view.gui.GuiCanvas}, so they are tested without
 * OpenGL. Only {@link com.nangorblast.view.gui.GdxCanvas}, {@link com.nangorblast.view.gui.GdxSounds},
 * {@link com.nangorblast.view.gui.GdxApp} and {@link com.nangorblast.view.gui.GuiLauncher} need a window.
 * Sound and animation are read from two screens in a row ({@link com.nangorblast.view.gui.Cues},
 * {@link com.nangorblast.view.gui.Animation}). Pictures and sounds are written in code. Colours,
 * sprites, sound and layout follow doc/DESIGN.md.
 *
 * <p>Owner: Person 4 - Nagita. Tasks: G-01 to G-05. Spec: B01.
 */
package com.nangorblast.view.gui;
