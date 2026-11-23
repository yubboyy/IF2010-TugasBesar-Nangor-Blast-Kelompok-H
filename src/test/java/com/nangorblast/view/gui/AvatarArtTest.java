package com.nangorblast.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

/** G-05: the portraits are 32 x 32, use only the game's palette, and each one shows its own expression. */
class AvatarArtTest {

    @Test
    void everyAvatarIsThirtyTwoPixelsSquareInPaletteColours() {
        assertEquals(32, AvatarArt.SIZE);
        Set<Integer> palette = GuiPalette.vgaColours();
        for (AvatarId id : AvatarId.values()) {
            int[] pixels = AvatarArt.pixels(id);
            assertEquals(32 * 32, pixels.length, id.name());
            assertTrue(Arrays.stream(pixels).allMatch(pixel -> pixel == 0 || palette.contains(pixel)), id.name());
            assertTrue(Arrays.stream(pixels).filter(pixel -> pixel != 0).count() > 200, id + " is nearly empty");
        }
    }

    @Test
    void everyExpressionIsDifferent() {
        Set<List<Integer>> different = new HashSet<>();
        for (AvatarId id : AvatarId.values()) {
            different.add(Arrays.stream(AvatarArt.pixels(id)).boxed().toList());
        }

        assertEquals(AvatarId.values().length, different.size());
    }
}
