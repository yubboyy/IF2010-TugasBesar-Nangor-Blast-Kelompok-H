package com.nangorblast.view.gui;

import java.util.EnumMap;
import java.util.Map;

/**
 * The portraits of Deeper and Mantis (G-05): 32 x 32 pixel art written as text, with the colour
 * letters of {@link SpriteArt}. They appear on the menu, beside the HUD and on the end screen.
 * Drawn for this game; no third-party assets.
 */
final class AvatarArt {

    static final int SIZE = 32;

    private static final String[] DEEPER = {
        "................................",
        "...........kkkkkkkkkk...........",
        ".........kkYYKKKKKKYykk.........",
        "........kYYYKwWWWWwKYYyk........",
        ".......kYYYYKWWWWWWKYYYyk.......",
        "......kYYYKKKWWWWWWKKKYYyk......",
        ".....kYYYYKKKwWWWWwKKKYYYyk.....",
        "....kYYYYYYYYKKKKKKYYYYYYyyk....",
        "....kYYYYYYYYWWWWWWYYYYYYYyk....",
        "...kYYYYYYYwWWWWWWWWwYYYYYyyk...",
        "...kYYYYYWWWWWWWWWWWWWWYYYyyk...",
        "...kYYYYWWWWyyyyyyyyWWWWYYyyk...",
        "...kYYYWWWWyyyyyyyyyyWWWWYyyk...",
        "..kYYYYWWWykkyyyyyykkyWWwYyyyk..",
        "..kYYYYwWyyWkyyyyyyWkyyWWYyyyk..",
        "..kYYYWWWyykkyyyyyykkyyWWWyyyk..",
        "...kYYWWyyykkyyyyyykkyyyWWyyk...",
        "...kYYwWyyyyyyyyyyyyyyyyWwyyk...",
        "...kYYWWWyyyyyyyyyyyyyyWWWyyk...",
        "....kYYWWyyyyyyyyyyyyyyWWyyk....",
        "....kYYWWWyyyykyykyyyyWWWyyk....",
        ".....kYYwWyyyyykkyyyyyWwyyk.....",
        "......kYYWWWyyyyyyyyWWWyyk......",
        ".......kYYWWWWWyyWWWWWyyk.......",
        ".......kkYYwWWWwWWWwWyykk.......",
        ".....kkYYYYYYYYYYyyyyyyyykk.....",
        "...kkYyYyyyYYYYYYYYYYyyyYyYkk...",
        "..kyyyyYyyyYYYYKKYYYYyyyYyyyyk..",
        "..kyyyyYyyyYYYYKKYYYYyyyYyyyyk..",
        ".kyyyyYYywyYYYYKKYYYYywyYYyyyyk.",
        ".kyyyyYYyyyYYYYKKYYYYyyyYYyyyyk.",
        "kyyyyyYYyyyYYYYKKYYYYyyyYYyyyyyk",
    };

    private static final String[] DEEPER_HURT = {
        "................................",
        "...........kkkkkkkkkk......k....",
        ".........kkYYKKKKKKYykk...kRk...",
        "........kYYYKwWWWWwKYYyk.kRk....",
        ".......kYYYYKWWWWWWKYYYykRk.....",
        "......kYYYKKKWWWWWWKKKYYyk...kk.",
        ".....kYYYYKKKwWWWWwKKKYYYyk.kRRk",
        "....kYYYYYYYYKKKKKKYYYYYYyykRkk.",
        "....kYYYYYYYYWWWWWWYYYYYYYykk...",
        "...kYYYYYYYwWWWWWWWWwYYYYYyykk..",
        "...kYYYYYWWWWWWWWWWWWWWYYYyyRRk.",
        "...kYYYYWWWWyyyyyyyyWWWWYYyykkRk",
        "...kYYYWWWkkyyyyyyyykkWWWYyyk.k.",
        "..kYYYYWWWykkyyyyyykkyWWwYyyyk..",
        "..kYYYYwWyyykkyyyykkyyyWWYyyyk..",
        "..kYYYWWWyykkyyyyyykkyyWWWyyyk..",
        "...kYYWWyykkyyyyyyyykkyyWWyyk...",
        "...kYYwWyRRyyyyyyyyyyyyyWwyyk...",
        "...kYYWWWRyyyyyyyyyyyyyWWWyyk...",
        "....kYYWWyyyyykkkkyyyyyWWyyk....",
        "....kYYWWWyyykWWWWkyyyWWWyyk....",
        ".....kYYwWyyykrrrrkyyyWwyyk.....",
        "......kYYWWWyykkkkyyWWWyyk......",
        ".......kYYWWWWWyyWWWWWyyk.......",
        ".......kkYYwWWWwWWWwWyykk.......",
        ".....kkYYYYYYYYYYyyyyyyyykk.....",
        "...kkYyYyyyYYYYYYYYYYyyyYyYkk...",
        "..kyyyyYyyyYYYYKKYYYYyyyYyyyyk..",
        "..kyyyyYyyyYYYYKKYYYYyyyYyyyyk..",
        ".kyyyyYYywyYYYYKKYYYYywyYYyyyyk.",
        ".kyyyyYYyyyYYYYKKYYYYyyyYYyyyyk.",
        "kyyyyyYYyyyYYYYKKYYYYyyyYYyyyyyk",
    };

    private static final String[] DEEPER_HAPPY = {
        "................................",
        "...........kkkkkkkkkk........Y..",
        ".........kkYYKKKKKKYykk....YYWYY",
        "..Y.....kYYYKwWWWWwKYYyk.....Y..",
        "..Y....kYYYYKWWWWWWKYYYyk.......",
        "YYWYY.kYYYKKKWWWWWWKKKYYyk......",
        "..Y..kYYYYKKKwWWWWwKKKYYYyk.....",
        "..Y.kYYYYYYYYKKKKKKYYYYYYyyk....",
        "....kYYYYYYYYWWWWWWYYYYYYYyk.Y..",
        "...kYYYYYYYwWWWWWWWWwYYYYYyyYWY.",
        "...kYYYYYWWWWWWWWWWWWWWYYYyykY..",
        "...kYYYYWWWWyyyyyyyyWWWWYYyyk...",
        "...kYYYWWWWyyyyyyyyyyWWWWYyyk...",
        "..kYYYYWWWyyyyyyyyyyyyWWwYyyyk..",
        "..kYYYYwWyykkyyyyyykkyyWWYyyyk..",
        "..kYYYWWWykyykyyyykyykyWWWyyyk..",
        "...kYYWWyyyyyyyyyyyyyyyyWWyyk...",
        "...kYYwWyyyyyyyyyyyyyyyyWwyyk...",
        "...kYYWWWyyykkkkkkkkyyyWWWyyk...",
        "....kYYWWyyykWWWWWWkyyyWWyyk....",
        "....kYYWWWyyykrrrrkyyyWWWyyk....",
        ".....kYYwWyyyykkkkyyyyWwyyk.....",
        "......kYYWWWyyyyyyyyWWWyyk......",
        ".......kYYWWWWWyyWWWWWyyk.......",
        ".......kkYYwWWWwWWWwWyykk.......",
        ".....kkYYYYYYYYYYyyyyyyyykk.....",
        "...kkYyYyyyYYYYYYYYYYyyyYyYkk...",
        "..kyyyyYyyyYYYYKKYYYYyyyYyyyyk..",
        "..kyyyyYyyyYYYYKKYYYYyyyYyyyyk..",
        ".kyyyyYYywyYYYYKKYYYYywyYYyyyyk.",
        ".kyyyyYYyyyYYYYKKYYYYyyyYYyyyyk.",
        "kyyyyyYYyyyYYYYKKYYYYyyyYYyyyyyk",
    };

    private static final String[] DEEPER_DOWN = {
        "................................",
        "...........kkkkkkkkkk...........",
        ".........kkYYKKKKKKYykk.........",
        "........kYYYKKKKKKKKYYyk........",
        ".......kYYYYKKKKwKKKYYYyk.......",
        "......kYYYKKKKKwKKKKKKYYyk......",
        ".....kYYYYKKKKKKwKKKKKYYYyk.....",
        "....kYYYYYYYYKKKKKKYYYYYYyyk....",
        "....kYYYYYYYYWWWWWWYYYYYYYyk....",
        "...kYYYYYYYwWWWWWWWWwYYYYYyyk...",
        "...kYYYYYWWWWWWWWWWWWWWYYYyyk...",
        "...kYYYYWWWWyyyyyyyyWWWWYYyyk...",
        "...kYYYWWWWyyyyyyyyyyWWWWYyyk...",
        "..kYYYYWWWkyykyyyykyykWWwYyyyk..",
        "..kYYYYwWyykkyyyyyykkyyWWYyyyk..",
        "..kYYYWWWyykkyyyyyykkyyWWWyyyk..",
        "...kYYWWyykyykyyyykyykyyWWyyk...",
        "...kYYwWyyyyyyyyyyyyyyyyWwyyk...",
        "...kYYWWWyyyyyyyyyyyyyyWWWyyk...",
        "....kYYWWyyyyyyyyyyyyyyWWyyk....",
        "....kYYWWWyyyykykyyyyyWWWyyk....",
        ".....kYYwWyyykykykkyyyWwyyk.....",
        "......kYYWWWyyyyyyyyWWWyyk......",
        ".......kYYWWWWWyyWWWWWyyk.......",
        ".......kkYYwWWWwWWWwWyykk.......",
        ".....kkYYYYYYYYYYyyyyyyyykk.....",
        "...kkYyYyyyYYYYYYYYYYyyyYyYkk...",
        "..kyyyyYyyyYYYYKKYYYYyyyYyyyyk..",
        "..kyyyyYyyyYYYYKKYYYYyyyYyyyyk..",
        ".kyyyyYYywyYYYYKKYYYYywyYYyyyyk.",
        ".kyyyyYYyyyYYYYKKYYYYyyyYYyyyyk.",
        "kyyyyyYYyyyYYYYKKYYYYyyyYYyyyyyk",
    };

    private static final String[] MANTIS = {
        ".....kMMk..............kMMk.....",
        "......kkMkk..........kkMkk......",
        "........kMMk........kMMk........",
        ".........kkMk......kMkk.........",
        "..........kMkkkkkkkkMk..........",
        ".........kkMMMMMmmmMmkk.........",
        "......k.kMMMMMMMMmmmmmmk.k......",
        ".....kMkMMMMMMMMMmmmmmmmkmk.....",
        ".....kYYkkMMMMMmmMmmmmkkYYk.....",
        "....kWYYYYkkMMMmmMmmkkYYYYWk....",
        "...kWWMYYYYYkkMmmMkkYYYYYmWWk...",
        "..kWWWMYYYYkYYkmmkYYkYYYYmWWWk..",
        ".kWWWWkYYYkkYYMmmMYYkkYYYkWWWWk.",
        ".kWWWkkMYYkkYYYMMYYYkkYYmkkWWWk.",
        "kWWWWWkkMMYYYYYMMYYYYYmmkkWWWWWk",
        "kWWwWk..kMMYMMMMMMMmYmmk..kWwWWk",
        "WWWWk....kMMMMMMMMMmmmk....kWWWW",
        "WWWWWk...kMMMMMMMMmmmmk...kWWWWW",
        "WWWWk.....kMMMMMMMmmmk.....kWWWW",
        "WWwWk......kMkMMMmkmk......kWwWW",
        "WWWWkk.....kMkWMMWkmk.....kkWWWW",
        "WWWWWWk.....kMkWWkmk.....kWWWWWW",
        "WwWwWk......kkMkkmkk......kWwWwW",
        "WwWWWk.....kMMMMmMMMk.....kWWWwW",
        "WWwWWkk....kMMMmmMMMk....kkWWwWW",
        "WWwWwWWkk..kMMMmmMMMk..kkWWwWwWW",
        "kWwWWWMMMkkmmmmmmmmmmkkMMMWWWwWk",
        "kWWwWWWMMMMMMMMmmMMMMMMMMWWWwWWk",
        "kWWwWWMMMMMMMMmmmmMMMMMMMMWWwWWk",
        "kWWWWkkMMMMMmmmmmmmmMMMMMkkWWWWk",
        ".kkkk..kkkMMMMmmmmMMMMkkk..kkkk.",
        ".........kMMMMmmmmMMMMk.........",
    };

    private static final String[] MANTIS_VULNERABLE = {
        ".....kYYk.........W....kYYk.....",
        "......kkYkk..W...WWW.kkYkk......",
        "........kYYkWWW...W.kYYk........",
        ".........kkYkW.....kYkk.........",
        "..........kYkkkkkkkkYk..........",
        ".........kkYYYYYyyyYykk.........",
        "......kkkYYYYYYYYyyyyyykkk......",
        ".....kYYYYYYYYYYYyyyyyyyyyk.....",
        ".....kYYYYWYYYYyyYyyyWyyyyk.....",
        "....kWYYkkkkWYYyyYykkkkWyyWk....",
        "...kWWYWkWWWkWYyyYWkWWWkWyWWk...",
        "..kWWWYWkWkWkWYyyYWkWkWkWyWWWk..",
        ".kWWWWkWkWkkWWYyyYWkWkkWWkWWWWk.",
        ".kWWWkkWWkWWWWYYYYWWkWWWWkkWWWk.",
        "kWWWWWkkWWWWWYYYYYYWWWWWkkWWWWWk",
        "kWWwWk..kYWYYYYYYYYyyWyk..kWwWWk",
        "WWWWk....kYYYYYYYYYyyyk....kWWWW",
        "WWWWWk...kYYYYYYYYyyyyk...kWWWWW",
        "WWWWk.....kYYYYYYYyyyk.....kWWWW",
        "WWwWk......kYkYYYykyk......kWwWW",
        "WWWWkk.....kYkWYYWkyk.....kkWWWW",
        "WWWWWWk.....kYkWWkyk.....kWWWWWW",
        "WwWwWk......kkYkkykk......kWwWwW",
        "WwWWWk.....kYYYYyYYYk.....kWWWwW",
        "WWwWWkk....kYYYyyYYYk....kkWWwWW",
        "WWwWwWWkk..kYYYyyYYYk..kkWWwWwWW",
        "kWwWWWYYYkkyyyyyyyyyykkYYYWWWwWk",
        "kWWwWWWYYYYYYYYyyYYYYYYYYWWWwWWk",
        "kWWwWWYYYYYYYYyyyyYYYYYYYYWWwWWk",
        "kWWWWkkYYYYYyyyyyyyyYYYYYkkWWWWk",
        ".kkkk..kkkYYYYyyyyYYYYkkk..kkkk.",
        ".........kYYYYyyyyYYYYk.........",
    };

    private static final String[] MANTIS_DEFEATED = {
        ".....kwwk..............kwwk.....",
        "......kkwkk..........kkwkk......",
        "........kwwk........kwwk........",
        ".........kkwk......kwkk.........",
        "..........kwkkkkkkkkwk..........",
        ".........kkwwwwwKKKwKkk.........",
        "......kkkwwwwwwwwKKKKKKkkk......",
        ".....kwwwwwwwwwwwKKKKKKKKKk.....",
        ".....kwwwwwwwwwKKwKKKKKKKKk.....",
        "....kwwwkwwwkwwKKwKkKKKkKKwk....",
        "...kwwwwwkwkwwwKKwwKkKkKKKwwk...",
        "..kwwwwwwwkwwwwKKwwKKkKKKKwwwk..",
        ".kwwwwkwwkwkwwwKKwwwkKkKKkwwwwk.",
        ".kwwwkkwkwwwkwwwwwwkKKKkKkkwwwk.",
        "kwwwwwkkwwwwwwwwwwwKKKKKkkwwwwwk",
        "kwwwwk..kwwwwwwwwwwKKKKk..kwwwwk",
        "wwwwk....kwwwwwwwwwKKKk....kwwww",
        "wwwwwk...kwwwwwwwwKKKKk...kwwwww",
        "wwwwk.....kwwwwwwwKKKk.....kwwww",
        "wwwwk......kwkwwwKkKk......kwwww",
        "wwwwkk.....kwkwwwwkKk.....kkwwww",
        "wwwwwwk.....kwkwwkKk.....kwwwwww",
        "wwwwwk......kkwkkKkk......kwwwww",
        "wwwwwk.....kwwwwKwwwk.....kwwwww",
        "wwwwwkk....kwwwKKwwwk....kkwwwww",
        "wwwwwwwkk..kwwwKKwwwk..kkwwwwwww",
        "kwwwwwwwwkkKKKKKKKKKKkkwwwwwwwwk",
        "kwwwwwwwwwwwwwwKKwwwwwwwwwwwwwwk",
        "kwwwwwwwwwwwwwKKKKwwwwwwwwwwwwwk",
        "kwwwwkkwwwwwKKKKKKKKwwwwwkkwwwwk",
        ".kkkk..kkkwwwwKKKKwwwwkkk..kkkk.",
        ".........kwwwwKKKKwwwwk.........",
    };

    private static final Map<AvatarId, int[]> PIXELS = new EnumMap<>(AvatarId.class);

    static {
        define(AvatarId.DEEPER, DEEPER);
        define(AvatarId.DEEPER_HURT, DEEPER_HURT);
        define(AvatarId.DEEPER_HAPPY, DEEPER_HAPPY);
        define(AvatarId.DEEPER_DOWN, DEEPER_DOWN);
        define(AvatarId.MANTIS, MANTIS);
        define(AvatarId.MANTIS_VULNERABLE, MANTIS_VULNERABLE);
        define(AvatarId.MANTIS_DEFEATED, MANTIS_DEFEATED);
        if (PIXELS.size() != AvatarId.values().length) {
            throw new IllegalStateException("Every AvatarId needs art; have only " + PIXELS.keySet());
        }
    }

    private AvatarArt() {
    }

    /** The portrait as 1024 colours {@code 0xRRGGBBAA}, row by row from the top; 0 is transparent. */
    static int[] pixels(AvatarId id) {
        return PIXELS.get(id).clone();
    }

    private static void define(AvatarId id, String[] rows) {
        PIXELS.put(id, SpriteArt.decode(id.name(), rows, SIZE));
    }
}
