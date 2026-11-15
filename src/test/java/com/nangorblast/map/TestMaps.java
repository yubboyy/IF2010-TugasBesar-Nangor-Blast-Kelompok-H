package com.nangorblast.map;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.nangorblast.core.InvalidMapException;
import com.nangorblast.core.Position;
import com.nangorblast.map.loading.TextMapLoader;

/** Small maps for tests, written the same way as a map file. */
public final class TestMaps {

    /** The spec layout of F07.3.4, row 0 at the top. */
    public static final List<String> WHITE_GLACIER = List.of(
            "##############",
            "#P..I...D...X#",
            "#.##I##.##.E.#",
            "#.E.I....I...#",
            "###.###.###..#",
            "#D..I...D.E..#",
            "#.##.###.##..#",
            "#...I....B...#",
            "#E..D....I..E#",
            "##############");

    private TestMaps() {
    }

    public static LoadedMap parse(String... rows) {
        return parse(Arrays.asList(rows));
    }

    public static LoadedMap parse(List<String> rows) {
        try {
            return new TextMapLoader().parse("test-map", rows);
        } catch (InvalidMapException e) {
            throw new AssertionError("Test map should parse: " + e.getMessage(), e);
        }
    }

    public static LoadedMap whiteGlacier() {
        return parse(WHITE_GLACIER);
    }

    /** The White Glacier rows with single tiles replaced; pass x, y, symbol triples. */
    public static List<String> whiteGlacierWith(Object... xYSymbol) {
        List<String> rows = new ArrayList<>(WHITE_GLACIER);
        for (int i = 0; i < xYSymbol.length; i += 3) {
            int x = (Integer) xYSymbol[i];
            int y = (Integer) xYSymbol[i + 1];
            char symbol = (Character) xYSymbol[i + 2];
            StringBuilder row = new StringBuilder(rows.get(y));
            row.setCharAt(x, symbol);
            rows.set(y, row.toString());
        }
        return rows;
    }

    /** Every White Glacier row with one symbol swapped for another. */
    public static List<String> whiteGlacierReplacing(char from, char to) {
        List<String> rows = new ArrayList<>();
        for (String row : WHITE_GLACIER) {
            rows.add(row.replace(from, to));
        }
        return rows;
    }

    public static Position at(int x, int y) {
        return new Position(x, y);
    }
}
