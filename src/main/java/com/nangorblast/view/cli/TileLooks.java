package com.nangorblast.view.cli;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

import com.nangorblast.core.BlockType;
import com.nangorblast.core.BombType;
import com.nangorblast.core.PowerUpType;
import com.nangorblast.engine.Sprite;
import com.nangorblast.map.MapSymbol;
import com.nangorblast.map.SpawnKind;

/**
 * The look of every terrain tile and entity on the CLI map. Legend symbols come from
 * {@link MapSymbol} (F07.2), so the map file and the screen can never disagree. Sprite variants
 * follow the list in {@link Sprite}; an empty variant still draws correctly, just without a highlight.
 */
final class TileLooks {

    static final char EXPLOSION = '*';
    static final char WARNING = '!';

    private static final char UNKNOWN = '?';

    // D-13: bombs are not in the F07.2 legend, and 'R' is already the Reinforced Block.
    private static final Map<BombType, Character> BOMB_SYMBOLS = new EnumMap<>(Map.of(
            BombType.NORMAL, 'o',
            BombType.PUMPED, 'O',
            BombType.REMOTE, '@'));

    private static final Map<BombType, Style> BOMB_STYLES = new EnumMap<>(Map.of(
            BombType.NORMAL, Style.BOMB,
            BombType.PUMPED, Style.BOMB_PUMPED,
            BombType.REMOTE, Style.BOMB_REMOTE));

    private TileLooks() {
    }

    /**
     * A terrain symbol from {@code GameSnapshot.terrain}. Anything that is not '#', '.', 'I' or 'X' is
     * drawn as it is, so an unexpected symbol shows up on screen instead of disappearing.
     */
    static TileLook terrain(char symbol, boolean exitOpen) {
        Optional<MapSymbol> legend = MapSymbol.fromChar(symbol);
        if (legend.isEmpty()) {
            return new TileLook(symbol, Style.TEXT, false);
        }
        return switch (legend.get()) {
            case WALL -> new TileLook(symbol, Style.WALL, true);
            case ICE -> new TileLook(symbol, Style.ICE, false);
            case EXIT -> new TileLook(symbol, exitOpen ? Style.EXIT_OPEN : Style.EXIT, false);
            case FLOOR -> new TileLook(symbol, Style.FLOOR, false);
            default -> new TileLook(symbol, Style.TEXT, false);
        };
    }

    /** A legend symbol as the Map Maker shows it: spawns look like the entity that will stand there. */
    static TileLook symbol(MapSymbol symbol) {
        char character = symbol.symbol();
        return switch (symbol) {
            case WALL -> new TileLook(character, Style.WALL, true);
            case DESTRUCTIBLE_BLOCK -> new TileLook(character, Style.BLOCK_DESTRUCTIBLE, false);
            case REINFORCED_BLOCK -> new TileLook(character, Style.BLOCK_REINFORCED, false);
            case FLOOR -> new TileLook(character, Style.FLOOR, false);
            case PLAYER_SPAWN -> new TileLook(character, Style.PLAYER, false);
            case ENEMY_SPAWN -> new TileLook(character, Style.ENEMY, false);
            case BOSS_SPAWN -> new TileLook(character, Style.BOSS, false);
            case EXIT -> new TileLook(character, Style.EXIT, false);
            case ICE -> new TileLook(character, Style.ICE, false);
            case BOMB_UP, FIRE_UP, SPEED_UP, REMOTE_DETONATOR, HEART -> new TileLook(character, Style.POWER_UP, false);
        };
    }

    static TileLook sprite(Sprite sprite) {
        return switch (sprite.kind()) {
            case PLAYER -> new TileLook(spawnSymbol(SpawnKind.PLAYER),
                    hasVariant(sprite, Sprite.INVULNERABLE) ? Style.PLAYER_INVULNERABLE : Style.PLAYER, false);
            case NORMAL_ENEMY -> new TileLook(spawnSymbol(SpawnKind.NORMAL_ENEMY), enemyStyle(sprite), false);
            case BOSS -> new TileLook(spawnSymbol(SpawnKind.BOSS),
                    hasVariant(sprite, Sprite.VULNERABLE) ? Style.BOSS_VULNERABLE : Style.BOSS, false);
            case BOMB -> bomb(sprite);
            case POWER_UP -> powerUp(sprite);
            case BLOCK -> block(sprite);
        };
    }

    private static TileLook bomb(Sprite sprite) {
        BombType type = variantAs(sprite, BombType.class).orElse(BombType.NORMAL);
        return new TileLook(BOMB_SYMBOLS.get(type), BOMB_STYLES.get(type), false);
    }

    private static TileLook powerUp(Sprite sprite) {
        char symbol = variantAs(sprite, PowerUpType.class)
                .map(type -> MapSymbol.forPowerUp(type).symbol())
                .orElse(UNKNOWN);
        return new TileLook(symbol, Style.POWER_UP, false);
    }

    private static TileLook block(Sprite sprite) {
        BlockType kind = variantAs(sprite, BlockType.class).orElse(BlockType.DESTRUCTIBLE);
        char symbol = MapSymbol.forBlock(kind).symbol();
        return switch (kind) {
            case INDESTRUCTIBLE -> new TileLook(symbol, Style.WALL, true);
            case DESTRUCTIBLE -> new TileLook(symbol, Style.BLOCK_DESTRUCTIBLE, false);
            case REINFORCED -> new TileLook(symbol, Style.BLOCK_REINFORCED, false);
        };
    }

    private static Style enemyStyle(Sprite sprite) {
        if (hasVariant(sprite, Sprite.HATCHLING)) {
            return Style.HATCHLING;
        }
        return hasVariant(sprite, Sprite.CHASE) ? Style.ENEMY_CHASING : Style.ENEMY;
    }

    private static char spawnSymbol(SpawnKind kind) {
        return MapSymbol.forSpawn(kind).symbol();
    }

    private static boolean hasVariant(Sprite sprite, String variant) {
        return sprite.variant().equals(variant);
    }

    /** Reads the sprite's variant as a constant of {@code type}; empty when it is something else. */
    private static <E extends Enum<E>> Optional<E> variantAs(Sprite sprite, Class<E> type) {
        for (E constant : type.getEnumConstants()) {
            if (constant.name().equals(sprite.variant())) {
                return Optional.of(constant);
            }
        }
        return Optional.empty();
    }
}
