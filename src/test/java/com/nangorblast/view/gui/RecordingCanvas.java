package com.nangorblast.view.gui;

import java.util.ArrayList;
import java.util.List;

/** A canvas that writes down what a painter drew, so painters are tested without OpenGL. */
final class RecordingCanvas implements GuiCanvas {

    record Block(float x, float y, float width, float height, int colour, Look look) {
    }

    record Text(String text, float x, float y, int rgba, float size) {
    }

    final List<Block> blocks = new ArrayList<>();
    final List<Text> texts = new ArrayList<>();
    final List<Icon> icons = new ArrayList<>();
    final List<String> bubbles = new ArrayList<>();
    float scrim;

    @Override
    public void block(float x, float y, float width, float height, float radius, int colour, float lip, Look look) {
        blocks.add(new Block(x, y, width, height, colour, look));
    }

    @Override
    public void disc(float centreX, float centreY, float radius, int rgba) {
    }

    @Override
    public void icon(Icon icon, float x, float y, float size) {
        icons.add(icon);
    }

    @Override
    public void text(String text, float x, float y, int rgba, float size) {
        texts.add(new Text(text, x, y, rgba, size));
    }

    @Override
    public void outlined(String text, float x, float y, int fill, int outline, float size) {
        texts.add(new Text(text, x, y, fill, size));
    }

    /** About as wide as the real font, which is all the layout needs. */
    @Override
    public float width(String text, float size) {
        return text.length() * size * 0.55f;
    }

    @Override
    public void bubbleText(String text, float centreX, float top, float cell, int[] colours, float time, float bounce) {
        bubbles.add(text);
    }

    @Override
    public void roundText(String text, float centreX, float top, float cell, int rgba) {
        bubbles.add(text);
    }

    @Override
    public void scrim(float opacity) {
        scrim = opacity;
    }

    boolean shows(String text) {
        return bubbles.contains(text) || texts.stream().anyMatch(drawn -> drawn.text().equals(text));
    }

    boolean showsPart(String part) {
        return texts.stream().anyMatch(drawn -> drawn.text().contains(part));
    }

    Text text(String text) {
        return texts.stream().filter(drawn -> drawn.text().equals(text)).findFirst()
                .orElseThrow(() -> new AssertionError("not drawn: " + text + " in " + texts));
    }

    List<Block> blocksLooking(Look look) {
        return blocks.stream().filter(block -> block.look() == look).toList();
    }

    long count(Icon icon) {
        return icons.stream().filter(drawn -> drawn == icon).count();
    }
}
