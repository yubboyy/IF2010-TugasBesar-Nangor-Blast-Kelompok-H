package com.nangorblast.core;

/**
 * The five power-up types (F06). Lives in core so the map loader (Person 4) can read power-up
 * symbols from the map without depending on the powerup package (Person 2), and so the HUD can
 * name them (CCR-C).
 *
 * <p>Owner of the power-up rules is Person 2 (Almer); this enum only names the types.
 */
public enum PowerUpType {
    BOMB_UP("Bomb Up"),
    FIRE_UP("Fire Up"),
    SPEED_UP("Speed Up"),
    REMOTE_DETONATOR("Remote Detonator"),
    HEART("Heart");

    private final String displayName;

    PowerUpType(String displayName) {
        this.displayName = displayName;
    }

    /** Text the HUD or a message shows for this power-up. */
    public String displayName() {
        return displayName;
    }
}
