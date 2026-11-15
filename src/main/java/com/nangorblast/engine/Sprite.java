package com.nangorblast.engine;

import com.nangorblast.core.EntityKind;
import com.nangorblast.core.Position;

import java.util.Objects;

/**
 * One entity as the view should draw it.
 *
 * <p>Agreed values of {@code variant} per kind (CCR-A):
 * <ul>
 *   <li>BOMB: {@link com.nangorblast.core.BombType#name()} (NORMAL, PUMPED, REMOTE)</li>
 *   <li>POWER_UP: {@link com.nangorblast.core.PowerUpType#name()}
 *       (BOMB_UP, FIRE_UP, SPEED_UP, REMOTE_DETONATOR, HEART)</li>
 *   <li>BLOCK: {@link com.nangorblast.core.BlockType#name()}
 *       (INDESTRUCTIBLE, DESTRUCTIBLE, REINFORCED)</li>
 *   <li>NORMAL_ENEMY: "CHASE" while chasing, "HATCHLING" for a Hatchling, otherwise ""</li>
 *   <li>BOSS: "VULNERABLE" during the vulnerable window (F05.3.1), otherwise ""</li>
 *   <li>PLAYER: "INVULNERABLE" while invulnerable after a hit (F01.2.4), otherwise ""</li>
 * </ul>
 *
 * @param variant subtype the view needs to pick a symbol or highlight; empty string when the
 *                kind is enough
 */
public record Sprite(EntityKind kind, Position position, String variant) {

    public static final String CHASE = "CHASE";
    public static final String HATCHLING = "HATCHLING";
    public static final String VULNERABLE = "VULNERABLE";
    public static final String INVULNERABLE = "INVULNERABLE";

    public Sprite {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(position, "position");
        Objects.requireNonNull(variant, "variant");
    }
}
