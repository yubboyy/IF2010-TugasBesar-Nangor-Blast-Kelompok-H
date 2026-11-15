package com.nangorblast.map.loading;

import java.util.ArrayList;
import java.util.List;

import com.nangorblast.core.BlockType;
import com.nangorblast.map.BlockSpec;
import com.nangorblast.map.LoadedMap;
import com.nangorblast.map.MapSymbol;
import com.nangorblast.map.TileType;

/**
 * F07.1.3: every map has Indestructible and Destructible Blocks.
 * F07.1.4: every map has its environment mechanic, which for White Glacier is the Ice Tile.
 */
final class RequiredTilesRule implements ValidationRule<LoadedMap> {

    @Override
    public List<String> check(LoadedMap loaded) {
        List<String> problems = new ArrayList<>();
        requireBlock(loaded, BlockType.INDESTRUCTIBLE, "Indestructible Block", problems);
        requireBlock(loaded, BlockType.DESTRUCTIBLE, "Destructible Block", problems);
        if (loaded.map().tilesOf(TileType.ICE).isEmpty()) {
            problems.add(String.format("Map has no Ice Tile '%c'; White Glacier's mechanic is ice (F07.1.4, F07.3.4)",
                    MapSymbol.ICE.symbol()));
        }
        return problems;
    }

    private static void requireBlock(LoadedMap loaded, BlockType kind, String name, List<String> problems) {
        for (BlockSpec block : loaded.blocks()) {
            if (block.kind() == kind) {
                return;
            }
        }
        problems.add(String.format("Map has no %s '%c'; every map needs some (F07.1.3)",
                name, MapSymbol.forBlock(kind).symbol()));
    }
}
