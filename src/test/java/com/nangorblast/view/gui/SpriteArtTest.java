package com.nangorblast.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

/** G-02: the pixel art is 16 x 16, stays inside the sixteen VGA colours and keeps its states readable. */
class SpriteArtTest {

    private static final int TRANSPARENT = 0;

    @Test
    void everySpriteIsSixteenBySixteen() {
        assertEquals(16, SpriteArt.SIZE);
        for (SpriteId id : SpriteId.values()) {
            assertEquals(256, SpriteArt.pixels(id).length, id.name());
        }
    }

    @Test
    void everySpriteUsesOnlyPaletteColours() {
        Set<Integer> palette = GuiPalette.vgaColours();
        for (SpriteId id : SpriteId.values()) {
            for (int pixel : SpriteArt.pixels(id)) {
                assertTrue(pixel == TRANSPARENT || palette.contains(pixel),
                        id + " uses " + Integer.toHexString(pixel) + ", which is not a VGA colour");
            }
        }
    }

    @Test
    void everySpriteDrawsSomething() {
        for (SpriteId id : SpriteId.values()) {
            assertTrue(Arrays.stream(SpriteArt.pixels(id)).anyMatch(pixel -> pixel != TRANSPARENT), id.name());
        }
    }

    @Test
    void groundBlocksAndExplosionCoverTheWholeTile() {
        for (SpriteId id : List.of(SpriteId.FLOOR, SpriteId.WALL, SpriteId.ICE, SpriteId.EXIT, SpriteId.EXIT_OPEN,
                SpriteId.BLOCK_DESTRUCTIBLE, SpriteId.BLOCK_REINFORCED, SpriteId.EXPLOSION)) {
            assertTrue(Arrays.stream(SpriteArt.pixels(id)).noneMatch(pixel -> pixel == TRANSPARENT), id.name());
        }
    }

    @Test
    void stateVariantsKeepTheShapeOfTheirBaseButChangeColour() {
        assertSameShapeDifferentColours(SpriteId.PLAYER, SpriteId.PLAYER_INVULNERABLE);
        assertSameShapeDifferentColours(SpriteId.ENEMY, SpriteId.ENEMY_CHASING);
        assertSameShapeDifferentColours(SpriteId.BOSS, SpriteId.BOSS_VULNERABLE);
        assertSameShapeDifferentColours(SpriteId.BOMB_NORMAL, SpriteId.BOMB_PUMPED);
        assertSameShapeDifferentColours(SpriteId.BOMB_NORMAL, SpriteId.BOMB_REMOTE);
        assertSameShapeDifferentColours(SpriteId.BOMB_PUMPED, SpriteId.BOMB_REMOTE);
        assertSameShapeDifferentColours(SpriteId.HEART_FULL, SpriteId.HEART_EMPTY);
        assertSameShapeDifferentColours(SpriteId.EXIT, SpriteId.EXIT_OPEN);
    }

    @Test
    void everyAnimationFrameFollowsTheSameRules() {
        Set<Integer> palette = GuiPalette.vgaColours();
        for (SpriteId id : SpriteId.values()) {
            List<int[]> frames = SpriteArt.frames(id);
            assertTrue(!frames.isEmpty() && frames.size() <= 4, id.name());
            assertTrue(Arrays.equals(frames.get(0), SpriteArt.pixels(id)), id + ": pixels() is the first frame");
            for (int[] frame : frames) {
                assertEquals(256, frame.length, id.name());
                assertTrue(Arrays.stream(frame).allMatch(pixel -> pixel == TRANSPARENT || palette.contains(pixel)),
                        id.name());
            }
        }
    }

    @Test
    void charactersBombsAndMarkersAreAnimated() {
        for (SpriteId id : List.of(SpriteId.PLAYER, SpriteId.ENEMY, SpriteId.HATCHLING, SpriteId.BOSS,
                SpriteId.BOMB_NORMAL, SpriteId.EXPLOSION, SpriteId.WARNING)) {
            List<int[]> frames = SpriteArt.frames(id);
            assertTrue(frames.size() > 1, id.name());
            assertFalse(Arrays.equals(frames.get(0), frames.get(1)), id + " has the same frame twice");
        }
    }

    @Test
    void everyFacingOfAStateVariantKeepsItsShapeInEveryFrame() {
        assertSameShapeInEveryFrame(SpriteId.PLAYER, SpriteId.PLAYER_INVULNERABLE);
        assertSameShapeInEveryFrame(SpriteId.PLAYER_UP, SpriteId.PLAYER_INVULNERABLE_UP);
        assertSameShapeInEveryFrame(SpriteId.PLAYER_LEFT, SpriteId.PLAYER_INVULNERABLE_LEFT);
        assertSameShapeInEveryFrame(SpriteId.PLAYER_RIGHT, SpriteId.PLAYER_INVULNERABLE_RIGHT);
        assertSameShapeInEveryFrame(SpriteId.ENEMY, SpriteId.ENEMY_CHASING);
        assertSameShapeInEveryFrame(SpriteId.BOSS, SpriteId.BOSS_VULNERABLE);
    }

    @Test
    void deeperLooksDifferentInEachDirectionAndLeftIsRightMirrored() {
        int[] right = SpriteArt.pixels(SpriteId.PLAYER_RIGHT);
        int[] left = SpriteArt.pixels(SpriteId.PLAYER_LEFT);
        for (int y = 0; y < SpriteArt.SIZE; y++) {
            for (int x = 0; x < SpriteArt.SIZE; x++) {
                assertEquals(right[y * SpriteArt.SIZE + SpriteArt.SIZE - 1 - x], left[y * SpriteArt.SIZE + x]);
            }
        }
        Set<List<Integer>> different = new HashSet<>();
        for (SpriteId id : List.of(SpriteId.PLAYER, SpriteId.PLAYER_UP, SpriteId.PLAYER_LEFT, SpriteId.PLAYER_RIGHT)) {
            different.add(Arrays.stream(SpriteArt.pixels(id)).boxed().toList());
        }
        assertEquals(4, different.size());
    }

    @Test
    void eachBombTypeHasItsOwnMarkingSoItReadsWithoutColour() {
        Set<List<Integer>> patterns = new HashSet<>();
        for (SpriteId id : List.of(SpriteId.BOMB_NORMAL, SpriteId.BOMB_PUMPED, SpriteId.BOMB_REMOTE)) {
            patterns.add(patternWithoutColours(SpriteArt.pixels(id)));
        }

        assertEquals(3, patterns.size(), "F02.3.10, and colour never stands alone (doc/DESIGN.md)");
    }

    @Test
    void warningAndCursorLeaveTheMiddleOfTheTileVisible() {
        for (SpriteId id : List.of(SpriteId.WARNING, SpriteId.CURSOR)) {
            int[] pixels = SpriteArt.pixels(id);
            for (int y = 4; y < 12; y++) {
                for (int x = 4; x < 12; x++) {
                    assertEquals(TRANSPARENT, pixels[y * SpriteArt.SIZE + x], id + " covers " + x + "," + y);
                }
            }
        }
    }

    @Test
    void theCursorShowsOnIceAndOnDarkFloorInEveryFrame() {
        for (int[] frame : SpriteArt.frames(SpriteId.CURSOR)) {
            assertTrue(Arrays.stream(frame).noneMatch(pixel -> pixel == GuiPalette.CYAN_BRIGHT), "ice is this colour");
            assertTrue(Arrays.stream(frame).anyMatch(pixel -> pixel == GuiPalette.WHITE_BRIGHT), "seen on floor");
            assertTrue(Arrays.stream(frame).anyMatch(pixel -> pixel == GuiPalette.BLACK
                    || pixel == GuiPalette.YELLOW_BRIGHT), "seen on ice and snow");
        }
    }

    @Test
    void pixelsAreACopySoCallersCannotChangeTheArt() {
        int[] first = SpriteArt.pixels(SpriteId.PLAYER);
        first[0] = 0x12345678;

        assertFalse(Arrays.equals(first, SpriteArt.pixels(SpriteId.PLAYER)));
    }

    /** Numbers the colours by first appearance, so only the pattern is left. */
    private static List<Integer> patternWithoutColours(int[] pixels) {
        List<Integer> seen = new ArrayList<>();
        List<Integer> pattern = new ArrayList<>();
        for (int pixel : pixels) {
            if (!seen.contains(pixel)) {
                seen.add(pixel);
            }
            pattern.add(seen.indexOf(pixel));
        }
        return pattern;
    }

    private static void assertSameShapeInEveryFrame(SpriteId base, SpriteId variant) {
        List<int[]> baseFrames = SpriteArt.frames(base);
        List<int[]> variantFrames = SpriteArt.frames(variant);
        assertEquals(baseFrames.size(), variantFrames.size(), variant.name());
        for (int frame = 0; frame < baseFrames.size(); frame++) {
            for (int i = 0; i < baseFrames.get(frame).length; i++) {
                assertEquals(baseFrames.get(frame)[i] == TRANSPARENT, variantFrames.get(frame)[i] == TRANSPARENT,
                        variant + " changes the outline in frame " + frame);
            }
        }
    }

    private static void assertSameShapeDifferentColours(SpriteId base, SpriteId variant) {
        int[] basePixels = SpriteArt.pixels(base);
        int[] variantPixels = SpriteArt.pixels(variant);
        for (int i = 0; i < basePixels.length; i++) {
            assertEquals(basePixels[i] == TRANSPARENT, variantPixels[i] == TRANSPARENT,
                    variant + " changes the outline of " + base + " at pixel " + i);
        }
        assertFalse(Arrays.equals(basePixels, variantPixels), variant + " looks exactly like " + base);
    }
}
