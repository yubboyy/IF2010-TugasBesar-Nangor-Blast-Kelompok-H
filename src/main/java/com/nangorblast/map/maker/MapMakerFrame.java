package com.nangorblast.map.maker;

import java.util.List;
import java.util.Objects;

import com.nangorblast.core.Position;

/**
 * Everything a view needs to draw the Map Maker once. Immutable, so the GUI can hand it from the
 * thread that runs the editor to the thread that draws.
 *
 * @param rows the map as legend symbols, one string per row
 * @param cursor the tile the next symbol goes on
 * @param mapName where the map came from: "New map", "Slot 2", "White Glacier (copy)"
 * @param unsaved whether there are changes that are not in a slot yet
 * @param problems every broken F00.3 rule; empty when the map can be played
 * @param message the answer to the last key, or an empty string
 * @param failed whether that answer says the key was refused or the action did not work
 * @param menuTitle title of the open menu, or an empty string while editing
 * @param menuOptions numbered choices of the open menu; empty while editing
 */
public record MapMakerFrame(
        List<String> rows,
        Position cursor,
        String mapName,
        boolean unsaved,
        List<String> problems,
        String message,
        boolean failed,
        String menuTitle,
        List<String> menuOptions) {

    public MapMakerFrame {
        rows = List.copyOf(rows);
        Objects.requireNonNull(cursor, "cursor");
        Objects.requireNonNull(mapName, "mapName");
        problems = List.copyOf(problems);
        Objects.requireNonNull(message, "message");
        Objects.requireNonNull(menuTitle, "menuTitle");
        menuOptions = List.copyOf(menuOptions);
    }

    public boolean isMenuOpen() {
        return !menuOptions.isEmpty();
    }

    public boolean isPlayable() {
        return problems.isEmpty();
    }
}
