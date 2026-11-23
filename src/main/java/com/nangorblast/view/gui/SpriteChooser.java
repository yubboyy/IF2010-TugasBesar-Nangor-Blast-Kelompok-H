package com.nangorblast.view.gui;

import java.util.Map;

import com.nangorblast.core.BlockType;
import com.nangorblast.core.BombType;
import com.nangorblast.core.Direction;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.PowerUpType;
import com.nangorblast.engine.Sprite;
import com.nangorblast.map.MapSymbol;

/**
 * Which picture stands for what: the GUI's counterpart of the CLI's {@code TileLooks}. Variants
 * follow the list in {@link Sprite}; one nobody knows still draws the base picture of its kind.
 */
final class SpriteChooser {

    private static final Map<String, SpriteId> BOMBS = Map.of(
            BombType.NORMAL.name(), SpriteId.BOMB_NORMAL,
            BombType.PUMPED.name(), SpriteId.BOMB_PUMPED,
            BombType.REMOTE.name(), SpriteId.BOMB_REMOTE);

    private static final Map<String, SpriteId> POWER_UPS = Map.of(
            PowerUpType.BOMB_UP.name(), SpriteId.POWER_BOMB_UP,
            PowerUpType.FIRE_UP.name(), SpriteId.POWER_FIRE_UP,
            PowerUpType.SPEED_UP.name(), SpriteId.POWER_SPEED_UP,
            PowerUpType.REMOTE_DETONATOR.name(), SpriteId.POWER_REMOTE,
            PowerUpType.HEART.name(), SpriteId.POWER_HEART);

    private static final Map<String, SpriteId> BLOCKS = Map.of(
            BlockType.INDESTRUCTIBLE.name(), SpriteId.WALL,
            BlockType.DESTRUCTIBLE.name(), SpriteId.BLOCK_DESTRUCTIBLE,
            BlockType.REINFORCED.name(), SpriteId.BLOCK_REINFORCED);

    private SpriteChooser() {
    }

    /** The ground of a tile from {@code GameSnapshot.terrain}; anything unexpected is drawn as floor. */
    static SpriteId terrain(char symbol, boolean exitOpen) {
        if (symbol == MapSymbol.WALL.symbol()) {
            return SpriteId.WALL;
        }
        if (symbol == MapSymbol.ICE.symbol()) {
            return SpriteId.ICE;
        }
        if (symbol == MapSymbol.EXIT.symbol()) {
            return exitOpen ? SpriteId.EXIT_OPEN : SpriteId.EXIT;
        }
        return SpriteId.FLOOR;
    }

    static SpriteId entity(Sprite sprite) {
        String variant = sprite.variant();
        return switch (sprite.kind()) {
            case PLAYER -> variant.equals(Sprite.INVULNERABLE) ? SpriteId.PLAYER_INVULNERABLE : SpriteId.PLAYER;
            case NORMAL_ENEMY -> switch (variant) {
                case Sprite.CHASE -> SpriteId.ENEMY_CHASING;
                case Sprite.HATCHLING -> SpriteId.HATCHLING;
                default -> SpriteId.ENEMY;
            };
            case BOSS -> variant.equals(Sprite.VULNERABLE) ? SpriteId.BOSS_VULNERABLE : SpriteId.BOSS;
            case BOMB -> BOMBS.getOrDefault(variant, SpriteId.BOMB_NORMAL);
            case POWER_UP -> POWER_UPS.getOrDefault(variant, SpriteId.POWER_BOMB_UP);
            case BLOCK -> BLOCKS.getOrDefault(variant, SpriteId.BLOCK_DESTRUCTIBLE);
        };
    }

    /** The same, with Deeper turned to face {@code facing}. Nobody else has a direction. */
    static SpriteId entity(Sprite sprite, Direction facing) {
        SpriteId id = entity(sprite);
        if (sprite.kind() != EntityKind.PLAYER) {
            return id;
        }
        boolean faded = id == SpriteId.PLAYER_INVULNERABLE;
        return switch (facing) {
            case DOWN -> id;
            case UP -> faded ? SpriteId.PLAYER_INVULNERABLE_UP : SpriteId.PLAYER_UP;
            case LEFT -> faded ? SpriteId.PLAYER_INVULNERABLE_LEFT : SpriteId.PLAYER_LEFT;
            case RIGHT -> faded ? SpriteId.PLAYER_INVULNERABLE_RIGHT : SpriteId.PLAYER_RIGHT;
        };
    }

    /** D-14: a higher layer is drawn later, so it ends up on top. */
    static int layer(EntityKind kind) {
        return switch (kind) {
            case BLOCK -> 0;
            case POWER_UP -> 1;
            case BOMB -> 2;
            case NORMAL_ENEMY -> 3;
            case BOSS -> 4;
            case PLAYER -> 5;
        };
    }

    /** A legend symbol in the Map Maker: a spawn looks like whoever will stand there. */
    static SpriteId symbol(MapSymbol symbol) {
        return switch (symbol) {
            case WALL -> SpriteId.WALL;
            case DESTRUCTIBLE_BLOCK -> SpriteId.BLOCK_DESTRUCTIBLE;
            case REINFORCED_BLOCK -> SpriteId.BLOCK_REINFORCED;
            case FLOOR -> SpriteId.FLOOR;
            case PLAYER_SPAWN -> SpriteId.PLAYER;
            case ENEMY_SPAWN -> SpriteId.ENEMY;
            case BOSS_SPAWN -> SpriteId.BOSS;
            case EXIT -> SpriteId.EXIT;
            case ICE -> SpriteId.ICE;
            case BOMB_UP -> SpriteId.POWER_BOMB_UP;
            case FIRE_UP -> SpriteId.POWER_FIRE_UP;
            case SPEED_UP -> SpriteId.POWER_SPEED_UP;
            case REMOTE_DETONATOR -> SpriteId.POWER_REMOTE;
            case HEART -> SpriteId.POWER_HEART;
        };
    }
}
