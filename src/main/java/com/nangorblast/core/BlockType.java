package com.nangorblast.core;

/**
 * The three block types (F04). Lives in core so the map loader (Person 4) and the block package
 * (Person 2) agree on the names without depending on each other (CCR-A).
 *
 * <p>Owner of the block rules is Person 2 (Almer); this enum only names the types.
 */
public enum BlockType {
    INDESTRUCTIBLE,
    DESTRUCTIBLE,
    REINFORCED
}
