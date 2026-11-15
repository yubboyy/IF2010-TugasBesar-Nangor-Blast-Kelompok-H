package com.nangorblast.map.loading;

import java.util.List;

import com.nangorblast.core.ConfigException;
import com.nangorblast.map.MapSetup;

/** Checks that a map's config fits the map it belongs to (M-05). Runs after the map itself passed F00.3. */
public final class MapSetupValidator {

    private final RuleSet<MapSetup> rules = new RuleSet<>(List.of(
            new EnemyConfigRule(),
            new BossArenaRule(),
            new RemoteDetonatorRule()));

    public void validate(MapSetup setup) throws ConfigException {
        List<String> problems = problemsIn(setup);
        if (!problems.isEmpty()) {
            throw new ConfigException(RuleSet.describe(
                    "The config does not fit map " + setup.map().name(), problems));
        }
    }

    public List<String> problemsIn(MapSetup setup) {
        return rules.problemsIn(setup);
    }
}
