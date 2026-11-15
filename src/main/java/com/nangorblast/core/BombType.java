package com.nangorblast.core;

/**
 * The three bomb types (F02.2). Lives in core because player, bomb, input, and the HUD all use it.
 *
 * <p>Owner of the bomb rules is Person 2 (Almer); this enum only names the types.
 * Placement in core is pending Almer's agreement (decision D-03b).
 */
public enum BombType {
    NORMAL("Normal"),
    PUMPED("Pumped"),
    REMOTE("Remote");

    private final String displayName;

    BombType(String displayName) {
        this.displayName = displayName;
    }

    /** Text the HUD shows for the selected bomb (F02.3.3). */
    public String displayName() {
        return displayName;
    }
}
