package com.nangorblast.view.gui;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The GUI's pixel art, written as text: 16 rows of 16 characters per sprite, one character per pixel.
 * Drawn for this game, so there are no image files and no third-party assets.
 *
 * <p>Characters: '.' is transparent; a lowercase letter is the normal VGA colour and the uppercase
 * letter its bright one: k black, r red, g green, y yellow (brown), b blue, m magenta, c cyan,
 * w white. A state of a sprite (chasing, vulnerable, invulnerable) is the same drawing with some
 * colours swapped, so its outline never changes (doc/DESIGN.md, Shapes).
 *
 * <p>A sprite may have more than one frame. {@link GdxCanvas} alternates them while time passes.
 */
final class SpriteArt {

    static final int SIZE = 16;

    private static final char TRANSPARENT = '.';
    private static final int NECK_ROW = 10;
    private static final int FUSE_ROWS = 3;

    private static final Map<Character, Integer> COLOURS = Map.ofEntries(
            Map.entry('k', GuiPalette.BLACK), Map.entry('K', GuiPalette.BLACK_BRIGHT),
            Map.entry('r', GuiPalette.RED), Map.entry('R', GuiPalette.RED_BRIGHT),
            Map.entry('g', GuiPalette.GREEN), Map.entry('G', GuiPalette.GREEN_BRIGHT),
            Map.entry('y', GuiPalette.YELLOW), Map.entry('Y', GuiPalette.YELLOW_BRIGHT),
            Map.entry('b', GuiPalette.BLUE), Map.entry('B', GuiPalette.BLUE_BRIGHT),
            Map.entry('m', GuiPalette.MAGENTA), Map.entry('M', GuiPalette.MAGENTA_BRIGHT),
            Map.entry('c', GuiPalette.CYAN), Map.entry('C', GuiPalette.CYAN_BRIGHT),
            Map.entry('w', GuiPalette.WHITE), Map.entry('W', GuiPalette.WHITE_BRIGHT));

    // Dark cave floor with specks of snow.
    private static final String[] FLOOR = {
        "Kkkkkkkkkkkkkkkk",
        "kkkkkkkkkkkkkkkk",
        "kkkkkkkkkkkkkkkk",
        "kkkkkkkkkkkkkkkk",
        "kkkkkkkkkkkKkkkk",
        "kkkkkkkkkkkkkkkk",
        "kkkkkkkkkkkkkkkk",
        "kkkkkkkkkkkkkkkk",
        "kkkkkkkkkkkkkkkk",
        "kkkkkkkkkkkkkkkk",
        "kkkkkkkkkkkkkkkk",
        "kkkkkKkkkkkkkkkk",
        "kkkkkkkkkkkkkkkk",
        "kkkkkkkkkkkkkkkk",
        "kkkkkkkkkkkkkkkk",
        "kkkkkkkkkkkkkkkk",
    };

    // Rock with a cap of snow.
    private static final String[] WALL = {
        "kwWWWWWWkkWWWWwk",
        "wWWWWWWWWWWWWWWw",
        "wWWWwWWWWWWwWWWw",
        "KwWwKwWWWwKKwWwK",
        "KKwKKKwWwKKKKwKK",
        "KKKKKKKwKKKKKKKK",
        "KwwKKKKKKKKwwKKK",
        "KwKKKKkKKKKwKKKK",
        "KKKKKkKKKKKKKKkK",
        "KKKKkkKKKKKKKkkK",
        "kkkkkkkkkkkkkkkk",
        "KKKKKKKkKKKKKKKK",
        "KwwKKKKkKKwwKKKK",
        "KwKKKKKkKKwKKKKK",
        "KKKKKKKkKKKKKKKK",
        "kkkkkkkkkkkkkkkk",
    };

    private static final String[] ICE = {
        "CCCCCCCCCCCCCCCc",
        "CWWWWCCCCCCCCCCc",
        "CWWCCCCCCCCWWCCc",
        "CWCCCCCCCCWWCCCc",
        "CCCCCCCCCWWCCCCc",
        "CCCCCCCCCCCCCCCc",
        "CCCCCCWCCCCCCCCc",
        "CCCCCWCCCCCBCCCc",
        "CCCCWCCCCCBCBCCc",
        "CCCCCCCCBBCCCBCc",
        "CCCCCCCCCBCCCCCc",
        "CCWCCCCCCCBCCWCc",
        "CCCCCCCCCCCCWCCc",
        "CCCCCCCCCCCWCCCc",
        "CCCCCCCCCCCCCCCc",
        "cccccccccccccccc",
    };

    // The exit while enemies are left: a barred gate with a lock.
    private static final String[] EXIT = {
        "kkkkkkkkkkkkkkkk",
        "kkkkGGGGGGGGkkkk",
        "kkGGGggggggGGGkk",
        "kGGggkkkkkkggGGk",
        "kGgkwkkwwkkwkgGk",
        "kGgkwkkwwkkwkgGk",
        "kGgwwwwwwwwwwgGk",
        "kGgkwkkwwkkwkgGk",
        "kGgkwkwKKwkwkgGk",
        "kGgkwkKkkKkwkgGk",
        "kGgkwYYYYYYwkgGk",
        "kGgkwYYkkYYwkgGk",
        "kGgkwYYYYYYwkgGk",
        "kGgkwkkwwkkwkgGk",
        "kGgkwkkwwkkwkgGk",
        "kGGGGGGGGGGGGGGk",
    };

    // The open exit carries the X of the legend.
    private static final String[] EXIT_OPEN = {
        "gggggggggggggggg",
        "ggggGGGGGGGGgggg",
        "ggGGGWWWWWWGGGgg",
        "gGGWWWWWWWWWWGGg",
        "gGWWWWWWWWWWWWGg",
        "gGWWkkWWWWkkWWGg",
        "gGWWWkkWWkkWWWGg",
        "gGWWWWkkkkWWWWGg",
        "gGWWWWWkkWWWWWGg",
        "gGWWWWkkkkWWWWGg",
        "gGWWWkkWWkkWWWGg",
        "gGWWkkWWWWkkWWGg",
        "gGWWWWWWWWWWWWGg",
        "gGWWWWWWWWWWWWGg",
        "gGGGGGGGGGGGGGGg",
        "gggggggggggggggg",
    };

    // A wooden crate under snow.
    private static final String[] BLOCK_DESTRUCTIBLE = {
        "kkkkkkkkkkkkkkkk",
        "kWWWWWWWWWWWWWWk",
        "kyWWWyyyWWWWyWyk",
        "kyyWyyyyyWWyyyyk",
        "kyykkkkkkkkkkyyk",
        "kyykkyyyyyykkyyk",
        "kyykykyyyykykyyk",
        "kyykyykyykyykyyk",
        "kyykyyykkyyykyyk",
        "kyykyyykkyyykyyk",
        "kyykyykyykyykyyk",
        "kyykykyyyykykyyk",
        "kyykkyyyyyykkyyk",
        "kyykkkkkkkkkkyyk",
        "kyyyyyyyyyyyyyyk",
        "kkkkkkkkkkkkkkkk",
    };

    // A bolted steel plate.
    private static final String[] BLOCK_REINFORCED = {
        "kkkkkkkkkkkkkkkk",
        "kBBBBBBBBBBBBBBk",
        "kBBBBBBBBBBBBBbk",
        "kBBWwbbbbbbWwbbk",
        "kBBwKbbbbbbwKbbk",
        "kBBbbbBBBBbbbbbk",
        "kBBbbBBkkBBbbbbk",
        "kBBbbBkWWkBbbbbk",
        "kBBbbBkWWkBbbbbk",
        "kBBbbBBkkBBbbbbk",
        "kBBbbbBBBBbbbbbk",
        "kBBWwbbbbbbWwbbk",
        "kBBwKbbbbbbwKbbk",
        "kBbbbbbbbbbbbbbk",
        "kbbbbbbbbbbbbbbk",
        "kkkkkkkkkkkkkkkk",
    };

    // Deeper: a cave explorer in a fur-trimmed parka, with a lamp on the hood and a pack.
    private static final String[] PLAYER = {
        "................",
        ".....kkkkkk.....",
        "....kYKWWKYk....",
        "...kYYKWWKYYk...",
        "...kYWWKKWWYk...",
        "..kYWWyyyyWWYk..",
        "..kYWykyykyWYk..",
        "..kYWykyykyWYk..",
        "..kYWWyyyyWWYk..",
        "...kYWWWWWWYk...",
        "..kkkYYKKYYkkk..",
        "..kYkyYKKYykYk..",
        "..kWkyYKKYykWk..",
        "...kkKKKKKKkk...",
        "....kyykkyyk....",
        ".....kk..kk.....",
    };

    private static final String[] PLAYER_UP = {
        "................",
        ".....kkkkkk.....",
        "....kYYYYYYk....",
        "...kYYYYYYYYk...",
        "...kKKKKKKKKk...",
        "..kYYYYYYYYYYk..",
        "..kYYYYYYYYYYk..",
        "..kYYYYYYYYYYk..",
        "..kYWYYYYYYWYk..",
        "...kWWWWWWWWk...",
        "..kkyyyyyyyykk..",
        "..kYyKKKKKKyYk..",
        "..kWyyywwyyyWk..",
        "...kyyyyyyyyk...",
        "....kkyykyykk...",
        ".....kkk.kkk....",
    };

    private static final String[] PLAYER_RIGHT = {
        "................",
        ".....kkkkkk.....",
        "....kYYYYYKKk...",
        "...kYYYYYKWWk...",
        "...kYYYYWWKKk...",
        "..kYYYYWWWWWWk..",
        "..kYYYYWyyyyWk..",
        "..kYYYYWyykyWk..",
        "..kYYYYWyykyWk..",
        "...kYYYYWWWWk...",
        ".kkkkYYYYYYk....",
        ".kyykYYkkYYk....",
        ".kywkYYkWWYk....",
        ".kkkkKKKKKKk....",
        "....kyykkyyyk...",
        ".....kk...kkk...",
    };

    // A Normal Enemy: a horned anomaly with one eye.
    private static final String[] ENEMY = {
        "................",
        "..kk........kk..",
        "..kwk......kwk..",
        "..kwwkkkkkkwwk..",
        "...kkRRRRRRkk...",
        "..kRRkkkkkkRRk..",
        ".kRRkWWWWWWkRRk.",
        ".kRRkWWkkWWkRRk.",
        ".kRRkWWkkWWkRRk.",
        ".kRRRkkkkkkRRRk.",
        ".kRRRRRRRRRRRRk.",
        ".krkkkkkkkkkkrk.",
        ".krrkWkrrkWkrrk.",
        "..krrrkrrkrrrk..",
        "..kkrrkkkkrrkk..",
        "...kkk....kkk...",
    };

    private static final String[] ENEMY_STEP = {
        "................",
        "..kk........kk..",
        "..kwk......kwk..",
        "..kwwkkkkkkwwk..",
        "...kkRRRRRRkk...",
        "..kRRkkkkkkRRk..",
        ".kRRkWWWWWWkRRk.",
        ".kRRkWkkWWWkRRk.",
        ".kRRkWkkWWWkRRk.",
        ".kRRRkkkkkkRRRk.",
        ".kRRRRRRRRRRRRk.",
        ".krkkkkkkkkkkrk.",
        ".krrkWkrrkWkrrk.",
        "..krrrkrrkrrrk..",
        "...kkrrkkrrkk...",
        ".....kk..kk.....",
    };

    // Mantis' young, mostly legs.
    private static final String[] HATCHLING = {
        "................",
        "................",
        "...M........M...",
        "....M......M....",
        ".....MkkkkM.....",
        ".....kMMMMk.....",
        ".M..kMWMMWMk..M.",
        "..MMkMkMMkMkMM..",
        "....kMMMMMMk....",
        "..mmkmMMMMmkmm..",
        ".m..kmmMMmmk..m.",
        "..mmkmMmmMmkmm..",
        ".m...kmmmmk...m.",
        "......kkkk......",
        "................",
        "................",
    };

    private static final String[] HATCHLING_STEP = {
        "................",
        "................",
        "....M......M....",
        "....M......M....",
        ".....MkkkkM.....",
        ".....kMMMMk.....",
        "....kMWMMWMk....",
        ".MMMkMkMMkMkMMM.",
        "....kMMMMMMk....",
        ".m..kmMMMMmk..m.",
        "..mmkmmMMmmkmm..",
        "....kmMmmMmk....",
        "..mm.kmmmmk.mm..",
        "......kkkk......",
        "................",
        "................",
    };

    // Mantis: triangle head, raised scythes.
    private static final String[] BOSS = {
        "..M..........M..",
        "...M........M...",
        ".W..MkkkkkkM..W.",
        "WW.kMMMMMMMMk.WW",
        "Ww.kYYkMMkYYk.wW",
        "Ww.kYkkMMkkYk.wW",
        "WW..kMMMMMMk..WW",
        ".WM..kMmmMk..MW.",
        ".WMM..kMMk..MMW.",
        "..MMMkMMMMkMMM..",
        "...kkMMmmMMkk...",
        "..mm.kMMMMk.mm..",
        ".m...kMmmMk...m.",
        "...mmkMMMMkmm...",
        "..m...kmmk...m..",
        ".......kk.......",
    };

    private static final String[] BOSS_STEP = {
        "...M........M...",
        "...M........M...",
        "....MkkkkkkM....",
        ".W.kMMMMMMMMk.W.",
        "WW.kYYkMMkYYk.WW",
        "Ww.kYkkMMkkYk.wW",
        "Ww..kMMMMMMk..wW",
        "WWM..kMmmMk..MWW",
        ".WMM..kMMk..MMW.",
        "..MMMkMMMMkMMM..",
        "...kkMMmmMMkk...",
        "..mm.kMMMMk.mm..",
        ".m...kMmmMk...m.",
        "..mm.kMMMMk.mm..",
        ".m....kmmk....m.",
        ".......kk.......",
    };

    // F02.3.10: each type has its own marking as well as its own colour.
    private static final String[] BOMB = {
        "................",
        ".........YR.....",
        "........RYYR....",
        ".........w......",
        "........w.......",
        "......kkkk......",
        "....kkWWWWkk....",
        "...kWWWWWWWWk...",
        "..kWWWWWWWWWWk..",
        "..kWWWWWWWWWWk..",
        "..kWWWWWWWWWWk..",
        "..kWWWWWWWWwwk..",
        "..kWWWWWWWwwwk..",
        "...kWWWWwwwwk...",
        "....kkwwwwkk....",
        "......kkkk......",
    };

    private static final String[] BOMB_PUMPED = {
        "................",
        ".........YR.....",
        "........RYYR....",
        ".........w......",
        "........w.......",
        "......kkkk......",
        "....kkRRRRkk....",
        "...kRRRRRRRRk...",
        "..kRRRRYYRRRRk..",
        "..kRRRRYYRRRRk..",
        "..kRRYYYYYYRRk..",
        "..kRRYYYYYYrrk..",
        "..kRRRRYYrrrrk..",
        "...kRRRYYrrrk...",
        "....kkrrrrkk....",
        "......kkkk......",
    };

    private static final String[] BOMB_REMOTE = {
        "................",
        ".........YR.....",
        "........RYYR....",
        ".........w......",
        "........w.......",
        "......kkkk......",
        "....kkBBBBkk....",
        "...kBBBBBBBBk...",
        "..kBBkkkkkkBBk..",
        "..kBBkRRWWkBBk..",
        "..kBBkRRWWkBBk..",
        "..kBBkkkkkkbbk..",
        "..kBBBBBBBbbbk..",
        "...kBBwBBwbbk...",
        "....kkbbbbkk....",
        "......kkkk......",
    };

    private static final String[] EXPLOSION = {
        "rrrrrrrrrrrrrrrr",
        "rRrrrrrYYrrrrrRr",
        "rrRrrrYYYYrrrRrr",
        "rrrRrYYWWYYrRrrr",
        "rrrrYYWWWWYYrrrr",
        "rrrYYWWWWWWYYrrr",
        "rYYYWWWWWWWWYYYr",
        "YYYWWWWWWWWWWYYY",
        "YYYWWWWWWWWWWYYY",
        "rYYYWWWWWWWWYYYr",
        "rrrYYWWWWWWYYrrr",
        "rrrrYYWWWWYYrrrr",
        "rrrRrYYWWYYrRrrr",
        "rrRrrrYYYYrrrRrr",
        "rRrrrrrYYrrrrrRr",
        "rrrrrrrrrrrrrrrr",
    };

    // Hazard stripes, open in the middle so whoever stands there stays visible.
    private static final String[] WARNING = {
        "WWMMWWMMWWMMWWMM",
        "WMMWWMMWWMMWWMMW",
        "MMmmmmmmmmmmmmWW",
        "MWm..........mWM",
        "WWm..........mMM",
        "WMm..........mMW",
        "MMm..........mWW",
        "MWm..........mWM",
        "WWm..........mMM",
        "WMm..........mMW",
        "MMm..........mWW",
        "MWm..........mWM",
        "WWm..........mMM",
        "WMmmmmmmmmmmmmMW",
        "MMWWMMWWMMWWMMWW",
        "MWWMMWWMMWWMMWWM",
    };

    private static final String[] CURSOR = {
        "WWWW........WWWW",
        "Wkkk........kkkW",
        "Wk............kW",
        "Wk............kW",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "Wk............kW",
        "Wk............kW",
        "Wkkk........kkkW",
        "WWWW........WWWW",
    };

    private static final String[] HEART = {
        "................",
        "................",
        "..kkkk....kkkk..",
        ".kRRRRk..kRRRRk.",
        "kRRWWRRkkRRRRRRk",
        "kRWWRRRRRRRRRRRk",
        "kRWRRRRRRRRRRRRk",
        "kRRRRRRRRRRRRRRk",
        "kRRRRRRRRRRRRRRk",
        ".kRRRRRRRRRRRRk.",
        "..kRRRRRRRRRRk..",
        "...kRRRRRRRRk...",
        "....kRRRRRRk....",
        ".....kRRRRk.....",
        "......kRRk......",
        ".......kk.......",
    };

    private static final String[] PUFF = {
        "................",
        "......wwww......",
        "....wwWWWWw..w..",
        "...wWWWWWWWwwWw.",
        "..wWWWWwwWWWWWw.",
        "..wWWWw..wWWWw..",
        ".wWWWw....wWWWw.",
        ".wWWw......wWWw.",
        ".wWWw......wWWw.",
        ".wWWWw....wWWWw.",
        "..wWWWw..wWWWw..",
        ".wWWWWWwwWWWWw..",
        ".wWwwWWWWWWWw...",
        "..w..wWWWWww....",
        "......wwww......",
        "................",
    };

    private static final String[] PUFF_FADE = {
        "....ww...ww.....",
        "..wwKKw.wKKw....",
        ".wKKKw...wKw.ww.",
        ".wKKw.......wKKw",
        "..ww.........ww.",
        "................",
        "w...............",
        "Kw............wK",
        "Kw............wK",
        "w..............w",
        "................",
        "..ww.........ww.",
        ".wKKw.......wKKw",
        ".wKKKw...ww..ww.",
        "..wwKKw.wKKw....",
        "....ww...ww.....",
    };

    private static final String[] SPARKLE = {
        ".......GG.......",
        ".......GG.......",
        "..G...GWWG...G..",
        "...G..GWWG..G...",
        "....G......G....",
        "................",
        "..GG........GG..",
        "GGWW........WWGG",
        "GGWW........WWGG",
        "..GG........GG..",
        "................",
        "....G......G....",
        "...G..GWWG..G...",
        "..G...GWWG...G..",
        ".......GG.......",
        ".......GG.......",
    };

    private static final String[] IMPACT = {
        "R..............R",
        ".RR....RR....RR.",
        ".RYR...YR...RYR.",
        "..RYY..YY..YYR..",
        "...YWY.YW.YWY...",
        "....YWWWWWWY....",
        ".....W....W.....",
        ".RYYWW....WWYYR.",
        ".RYYWW....WWYYR.",
        ".....W....W.....",
        "....YWWWWWWY....",
        "...YWY.WY.YWY...",
        "..RYY..YY..YYR..",
        ".RYR...RY...RYR.",
        ".RR....RR....RR.",
        "R..............R",
    };

    private static final Map<SpriteId, List<int[]>> FRAMES = new EnumMap<>(SpriteId.class);

    static {
        define(SpriteId.FLOOR, FLOOR);
        define(SpriteId.WALL, WALL);
        define(SpriteId.ICE, ICE);
        define(SpriteId.EXIT, EXIT);
        define(SpriteId.EXIT_OPEN, EXIT_OPEN, recoloured(EXIT_OPEN, "Gg", "gG"));
        define(SpriteId.BLOCK_DESTRUCTIBLE, BLOCK_DESTRUCTIBLE);
        define(SpriteId.BLOCK_REINFORCED, BLOCK_REINFORCED);
        deeper(SpriteId.PLAYER, SpriteId.PLAYER_INVULNERABLE, PLAYER);
        deeper(SpriteId.PLAYER_UP, SpriteId.PLAYER_INVULNERABLE_UP, PLAYER_UP);
        deeper(SpriteId.PLAYER_RIGHT, SpriteId.PLAYER_INVULNERABLE_RIGHT, PLAYER_RIGHT);
        deeper(SpriteId.PLAYER_LEFT, SpriteId.PLAYER_INVULNERABLE_LEFT, mirrored(PLAYER_RIGHT));
        define(SpriteId.ENEMY, ENEMY, ENEMY_STEP);
        define(SpriteId.ENEMY_CHASING, recoloured(ENEMY, "RW", "WR"), recoloured(ENEMY_STEP, "RW", "WR"));
        define(SpriteId.HATCHLING, HATCHLING, HATCHLING_STEP);
        define(SpriteId.BOSS, BOSS, BOSS_STEP);
        define(SpriteId.BOSS_VULNERABLE, recoloured(BOSS, "MmY", "YyW"), recoloured(BOSS_STEP, "MmY", "YyW"));
        define(SpriteId.BOMB_NORMAL, BOMB, flickeringFuse(BOMB));
        define(SpriteId.BOMB_PUMPED, BOMB_PUMPED, flickeringFuse(BOMB_PUMPED));
        define(SpriteId.BOMB_REMOTE, BOMB_REMOTE, flickeringFuse(BOMB_REMOTE));
        define(SpriteId.EXPLOSION, EXPLOSION, recoloured(EXPLOSION, "RY", "YR"));
        define(SpriteId.WARNING, WARNING, recoloured(WARNING, "MW", "WM"));
        define(SpriteId.CURSOR, CURSOR, recoloured(CURSOR, "k", "Y"));
        define(SpriteId.POWER_BOMB_UP, badge(
                "kkkkkkkkkkkk",
                "kkkkkkRYkkGk",
                "kkkkkwkkkGGG",
                "kkkWWWWkkkGk",
                "kkWWWWWWkkkk",
                "kWWWWWWWWkkk",
                "kWWWWWWWWkkk",
                "kWWWWWWWwkkk",
                "kWWWWWWwwkkk",
                "kkWWWWwwkkkk",
                "kkkwwwwkkkkk",
                "kkkkkkkkkkkk"));
        define(SpriteId.POWER_FIRE_UP, badge(
                "kkkkkkkkkkkk",
                "kkkkkkRkkkkk",
                "kkkkkRRkkkkk",
                "kkkkkRRRkkkk",
                "kkkkRRYRRkkk",
                "kkkRRYYRRkkk",
                "kkkRRYYYRRkk",
                "kkRRYYWYRRkk",
                "kkRRYWWYRRkk",
                "kkkRRYYRRkkk",
                "kkkkRRRRkkkk",
                "kkkkkkkkkkkk"));
        define(SpriteId.POWER_SPEED_UP, badge(
                "kkkkkkkkkkkk",
                "kkkkkkkYYkkk",
                "kkkkkkYYkkkk",
                "kkkkkYYkkkkk",
                "kkkkYYkkkkkk",
                "kkkYYYYYYkkk",
                "kkkkkkkYYkkk",
                "kkkkkkYYkkkk",
                "kkkkkYYkkkkk",
                "kkkkYYkkkkkk",
                "kkkYYkkkkkkk",
                "kkkkkkkkkkkk"));
        define(SpriteId.POWER_REMOTE, badge(
                "kkkkkkkkkkkk",
                "kkkkkkkBkBkk",
                "kkkkkkkkwkkk",
                "kkkkkkkkwkkk",
                "kkwwwwwwwwkk",
                "kkwKKKKKKwkk",
                "kkwKRRRRKwkk",
                "kkwKRRRRKwkk",
                "kkwKKKKKKwkk",
                "kkwKBKKWKwkk",
                "kkwwwwwwwwkk",
                "kkkkkkkkkkkk"));
        define(SpriteId.POWER_HEART, badge(
                "kkkkkkkkkkkk",
                "kkkkkkkkkkkk",
                "kkRRRkkRRRkk",
                "kRRWRRRRRRRk",
                "kRWRRRRRRRRk",
                "kRRRRRRRRRRk",
                "kRRRRRRRRRRk",
                "kkRRRRRRRRkk",
                "kkkRRRRRRkkk",
                "kkkkRRRRkkkk",
                "kkkkkRRkkkkk",
                "kkkkkkkkkkkk"));
        define(SpriteId.HEART_FULL, HEART);
        define(SpriteId.HEART_EMPTY, recoloured(HEART, "RW", "KK"));
        define(SpriteId.PUFF, PUFF, PUFF_FADE);
        define(SpriteId.SPARKLE, SPARKLE, recoloured(SPARKLE, "GW", "WG"));
        define(SpriteId.IMPACT, IMPACT, recoloured(IMPACT, "YW", "WY"));
        if (FRAMES.size() != SpriteId.values().length) {
            throw new IllegalStateException("Every SpriteId needs art; have only " + FRAMES.keySet());
        }
    }

    private SpriteArt() {
    }

    /** The first frame as 256 colours {@code 0xRRGGBBAA}, row by row from the top; 0 is transparent. */
    static int[] pixels(SpriteId id) {
        return FRAMES.get(id).get(0).clone();
    }

    /** Every frame of the sprite, the first one first. */
    static List<int[]> frames(SpriteId id) {
        return FRAMES.get(id).stream().map(int[]::clone).toList();
    }

    /** Turns text rows into colours. {@link AvatarArt} writes its portraits in the same way. */
    static int[] decode(String name, String[] rows, int size) {
        if (rows.length != size) {
            throw new IllegalStateException(name + " has " + rows.length + " rows, expected " + size);
        }
        int[] pixels = new int[size * size];
        for (int y = 0; y < size; y++) {
            if (rows[y].length() != size) {
                throw new IllegalStateException(name + " row " + y + " has " + rows[y].length() + " pixels: " + rows[y]);
            }
            for (int x = 0; x < size; x++) {
                char pixel = rows[y].charAt(x);
                if (pixel != TRANSPARENT && !COLOURS.containsKey(pixel)) {
                    throw new IllegalStateException(name + " uses unknown colour '" + pixel + "' in row " + y);
                }
                pixels[y * size + x] = pixel == TRANSPARENT ? 0 : COLOURS.get(pixel);
            }
        }
        return pixels;
    }

    private static void define(SpriteId id, String[]... frames) {
        List<int[]> decoded = new ArrayList<>();
        for (String[] frame : frames) {
            decoded.add(decode(id.name(), frame, SIZE));
        }
        FRAMES.put(id, List.copyOf(decoded));
    }

    /** One direction of Deeper: breathing, and the faded, flickering look after losing a life. */
    private static void deeper(SpriteId normal, SpriteId invulnerable, String[] rows) {
        define(normal, rows, breathing(rows));
        define(invulnerable, recoloured(rows, "Yy", "yK"), recoloured(breathing(rows), "Yy", "wK"));
    }

    /** The head and hood one pixel lower. */
    private static String[] breathing(String[] rows) {
        String[] lower = rows.clone();
        System.arraycopy(rows, 0, lower, 1, NECK_ROW);
        return lower;
    }

    private static String[] flickeringFuse(String[] bomb) {
        String[] lit = bomb.clone();
        System.arraycopy(recoloured(bomb, "YR", "RY"), 0, lit, 0, FUSE_ROWS);
        return lit;
    }

    private static String[] mirrored(String[] rows) {
        String[] result = new String[rows.length];
        for (int y = 0; y < rows.length; y++) {
            result[y] = new StringBuilder(rows[y]).reverse().toString();
        }
        return result;
    }

    /** The same drawing with each colour in {@code from} replaced by the one at the same index of {@code to}. */
    private static String[] recoloured(String[] rows, String from, String to) {
        String[] result = new String[rows.length];
        for (int y = 0; y < rows.length; y++) {
            StringBuilder row = new StringBuilder(rows[y]);
            for (int x = 0; x < row.length(); x++) {
                int index = from.indexOf(row.charAt(x));
                if (index >= 0) {
                    row.setCharAt(x, to.charAt(index));
                }
            }
            result[y] = row.toString();
        }
        return result;
    }

    /** A power-up: a 12 x 12 icon inside a green badge, so every pickup reads as one family. */
    private static String[] badge(String... icon) {
        String[] rows = new String[SIZE];
        rows[0] = "................";
        rows[1] = "..GGGGGGGGGGGG..";
        for (int i = 0; i < icon.length; i++) {
            rows[2 + i] = ".G" + icon[i] + "G.";
        }
        rows[14] = "..GGGGGGGGGGGG..";
        rows[15] = "................";
        return rows;
    }
}
