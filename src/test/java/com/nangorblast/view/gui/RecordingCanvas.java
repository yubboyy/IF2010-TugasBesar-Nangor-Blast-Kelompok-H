package com.nangorblast.view.gui;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.nangorblast.view.BlockLetters;

/**
 * A {@link GuiCanvas} that remembers every call in order, so painter tests can check what is drawn,
 * where, in which tint and in which order, without OpenGL.
 */
final class RecordingCanvas implements GuiCanvas {

    enum Kind { FILL, SCRIM, FRAME, SPRITE, AVATAR, TEXT, TEXT_CENTERED, BLOCK_TEXT }

    /** For TEXT_CENTERED and BLOCK_TEXT, {@code x} is the centre; {@code width} is the drawn width. */
    record Op(Kind kind, String text, SpriteId sprite, int x, int y, int width, int height, Tint tint) {

        boolean isText() {
            return kind == Kind.TEXT || kind == Kind.TEXT_CENTERED;
        }

        int left() {
            return kind == Kind.TEXT_CENTERED || kind == Kind.BLOCK_TEXT ? x - width / 2 : x;
        }

        int right() {
            return left() + width;
        }
    }

    /** Every character counts as this wide, a little more than the real font's average. */
    static final int CHAR_WIDTH = 8;
    static final int LINE_HEIGHT = 18;

    final List<Op> ops = new ArrayList<>();

    @Override
    public void fill(int x, int y, int width, int height, Tint tint) {
        ops.add(new Op(Kind.FILL, "", null, x, y, width, height, tint));
    }

    @Override
    public void scrim(float opacity) {
        ops.add(new Op(Kind.SCRIM, String.valueOf(opacity), null, 0, 0, GuiLayout.WIDTH, GuiLayout.HEIGHT, null));
    }

    @Override
    public void frame(int x, int y, int width, int height, Tint tint) {
        ops.add(new Op(Kind.FRAME, "", null, x, y, width, height, tint));
    }

    @Override
    public void sprite(SpriteId id, int x, int y, int size) {
        ops.add(new Op(Kind.SPRITE, "", id, x, y, size, size, null));
    }

    @Override
    public void avatar(AvatarId id, int x, int y, int size) {
        ops.add(new Op(Kind.AVATAR, id.name(), null, x, y, size, size, null));
    }

    @Override
    public void text(String text, int x, int y, Tint tint) {
        ops.add(new Op(Kind.TEXT, text, null, x, y, textWidth(text), LINE_HEIGHT, tint));
    }

    @Override
    public void textCentered(String text, int centerX, int y, Tint tint) {
        ops.add(new Op(Kind.TEXT_CENTERED, text, null, centerX, y, textWidth(text), LINE_HEIGHT, tint));
    }

    @Override
    public void blockText(String text, int centerX, int y, int cell, Tint tint) {
        int columns = BlockLetters.render(text).get(0).length();
        ops.add(new Op(Kind.BLOCK_TEXT, text, null, centerX, y, columns * cell, BlockLetters.HEIGHT * cell, tint));
    }

    @Override
    public int textWidth(String text) {
        return text.length() * CHAR_WIDTH;
    }

    // ---- queries ----------------------------------------------------------------------------------

    /** The first ordinary text with exactly these words. */
    Op text(String exact) {
        return ops.stream().filter(op -> op.isText() && op.text().equals(exact)).findFirst()
                .orElseThrow(() -> new AssertionError("no text '" + exact + "' in " + texts()));
    }

    Optional<Op> textContaining(String part) {
        return ops.stream().filter(op -> op.isText() && op.text().contains(part)).findFirst();
    }

    boolean hasText(String exact) {
        return ops.stream().anyMatch(op -> op.isText() && op.text().equals(exact));
    }

    List<String> texts() {
        return ops.stream().filter(Op::isText).map(Op::text).toList();
    }

    Op blockText(String exact) {
        return ops.stream().filter(op -> op.kind() == Kind.BLOCK_TEXT && op.text().equals(exact)).findFirst()
                .orElseThrow(() -> new AssertionError("no block text '" + exact + "'"));
    }

    List<Op> sprites(SpriteId id) {
        return ops.stream().filter(op -> op.kind() == Kind.SPRITE && op.sprite() == id).toList();
    }

    List<AvatarId> avatars() {
        return ofKind(Kind.AVATAR).stream().map(op -> AvatarId.valueOf(op.text())).toList();
    }

    /** Fails when a picture covers words, or another picture of the same list. */
    void assertClearOfWords(List<Op> pictures) {
        for (Op picture : pictures) {
            for (Op other : ops) {
                boolean words = other.isText() || other.kind() == Kind.BLOCK_TEXT;
                if (other == picture || !(words || pictures.contains(other))) {
                    continue;
                }
                boolean apart = other.right() <= picture.left() || other.left() >= picture.right()
                        || other.y() + other.height() <= picture.y() || other.y() >= picture.y() + picture.height();
                assertTrue(apart, picture + " covers " + other);
            }
        }
    }

    /** The sprites drawn exactly at this corner, in drawing order. */
    List<SpriteId> spritesAt(int x, int y) {
        return ops.stream().filter(op -> op.kind() == Kind.SPRITE && op.x() == x && op.y() == y)
                .map(Op::sprite).toList();
    }

    List<Op> ofKind(Kind kind) {
        return ops.stream().filter(op -> op.kind() == kind).toList();
    }

    int indexOf(Op op) {
        return ops.indexOf(op);
    }

    /** Fails when anything was drawn outside the 1024 x 576 reference window. */
    void assertInsideWindow() {
        for (Op op : ops) {
            boolean inside = op.left() >= 0 && op.right() <= GuiLayout.WIDTH
                    && op.y() >= 0 && op.y() + op.height() <= GuiLayout.HEIGHT;
            assertTrue(inside, "drawn outside the window: " + op);
        }
    }
}
