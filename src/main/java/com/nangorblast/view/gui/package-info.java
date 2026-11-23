/**
 * The GUI (bonus B01): the game's only {@link com.nangorblast.view.GameView}, which draws the model in
 * 3D in a LibGDX window (MVC). The game threads only hand over an immutable
 * {@link com.nangorblast.view.gui.GuiScreen}; the LibGDX thread draws the latest one.
 *
 * <p>{@link com.nangorblast.view.gui.Scene3d} draws the board with the models of
 * {@link com.nangorblast.view.gui.Toys}. Painters draw the 2D layer through
 * {@link com.nangorblast.view.gui.GuiCanvas}, so they are tested without OpenGL. Sound and animation
 * are read from two screens in a row ({@link com.nangorblast.view.gui.Cues},
 * {@link com.nangorblast.view.gui.Animation}). Models, icons and sounds are written in code. Colours,
 * models, sound and layout follow doc/DESIGN.md.
 *
 * <p>Owner: Person 4 - Nagita. Tasks: G-01 to G-06. Spec: B01.
 */
package com.nangorblast.view.gui;
