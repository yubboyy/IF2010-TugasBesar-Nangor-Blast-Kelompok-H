package com.nangorblast.view.gui;

/**
 * The outfits Deeper can wear in the window (custom avatar). The player picks one on the main menu with
 * the left and right arrows. Only the look changes, never a rule, so the model knows nothing about it.
 *
 * <p>Colours are {@code 0xRRGGBBAA}, like {@link GuiPalette}. What sits on the hood (ears, a beak) is
 * chosen in {@link Toys} from the constant itself.
 */
enum AvatarLook {
    GLACIER_SCOUT("Glacier Scout", 0xFFC93CFF, 0xFFC93CFF, 0xFFFFFFFF, 0xFF7F50FF, 0x6B3E26FF),
    POLAR_BEAR("Polar Bear", 0x7EC8E3FF, 0xFFF7EAFF, 0xFFF7EAFF, 0xFFF7EAFF, 0x3D5A80FF),
    PENGUIN("Penguin", 0x2B2D42FF, 0x2B2D42FF, 0xFFFFFFFF, 0xFF9F1CFF, 0xFF9F1CFF),
    ARCTIC_FOX("Arctic Fox", 0xFF7B39FF, 0xFF7B39FF, 0xFFFFFFFF, 0xFFFFFFFF, 0x5C3D2EFF);

    final String title;
    final int coat;
    final int hood;
    final int trim;
    final int mittens;
    final int boots;

    AvatarLook(String title, int coat, int hood, int trim, int mittens, int boots) {
        this.title = title;
        this.coat = coat;
        this.hood = hood;
        this.trim = trim;
        this.mittens = mittens;
        this.boots = boots;
    }

    /** The next outfit, or the one before it for a negative step; the list wraps around. */
    AvatarLook step(int step) {
        int count = values().length;
        return values()[Math.floorMod(ordinal() + step, count)];
    }
}
