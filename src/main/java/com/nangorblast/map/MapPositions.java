package com.nangorblast.map;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.nangorblast.core.Position;

/** Turns positions into text people read (error messages, config files) and back. */
public final class MapPositions {

    private static final Pattern COORDINATES = Pattern.compile("\\s*(\\d+)\\s*,\\s*(\\d+)\\s*");

    private MapPositions() {
    }

    /** "row 2, col 13": 1-based like the layout tables in the spec, so a message can be checked against them. */
    public static String describe(Position position) {
        return "row " + (position.y() + 1) + ", col " + (position.x() + 1);
    }

    /** "12,1": 0-based x,y, the way positions are written in config files. */
    public static String coordinates(Position position) {
        return position.x() + "," + position.y();
    }

    /** Reads "x,y" (0-based, spaces allowed). Empty when the text is not two numbers separated by a comma. */
    public static Optional<Position> parse(String text) {
        Matcher matcher = COORDINATES.matcher(text);
        if (!matcher.matches()) {
            return Optional.empty();
        }
        try {
            return Optional.of(new Position(Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2))));
        } catch (NumberFormatException tooLarge) {
            return Optional.empty();
        }
    }
}
