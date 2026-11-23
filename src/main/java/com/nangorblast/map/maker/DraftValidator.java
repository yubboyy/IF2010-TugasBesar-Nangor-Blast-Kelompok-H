package com.nangorblast.map.maker;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.nangorblast.map.LoadedMap;
import com.nangorblast.map.MapSetup;
import com.nangorblast.map.loading.MapSetupValidator;
import com.nangorblast.map.loading.SpecMapValidator;

/**
 * Checks a draft with the very rules the game uses at start-up (F00.3, M-02, M-05), so a map the
 * Map Maker calls playable is a map the game accepts (B03: "harus melalui proses validasi").
 */
public final class DraftValidator {

    private final SpecMapValidator mapRules = new SpecMapValidator();
    private final MapSetupValidator configRules = new MapSetupValidator();

    public Result check(MapDraft draft, String name) {
        LoadedMap map = draft.toLoadedMap(name);
        MapSetup setup = new MapSetup(map, AutoMapConfig.forMap(Path.of(name), map));
        List<String> problems = new ArrayList<>(mapRules.problemsIn(map));
        problems.addAll(configRules.problemsIn(setup));
        return new Result(problems, setup);
    }

    /**
     * @param problems every broken rule, empty when the map can be played
     * @param setup the map with its generated config; only start a game from it when there are no problems
     */
    public record Result(List<String> problems, MapSetup setup) {

        public Result {
            problems = List.copyOf(problems);
            Objects.requireNonNull(setup, "setup");
        }

        public boolean isPlayable() {
            return problems.isEmpty();
        }
    }
}
