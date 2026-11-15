package com.nangorblast.map.loading;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.nangorblast.core.InvalidMapException;
import com.nangorblast.map.LoadedMap;
import com.nangorblast.map.MapValidator;

/**
 * The F00.3 map checks that run before every game start (M-02). The Map Maker (X-03) reuses
 * {@link #problemsIn(LoadedMap)} to show every problem while a map is being edited.
 */
public final class SpecMapValidator implements MapValidator {

    private static final Logger log = LoggerFactory.getLogger(SpecMapValidator.class);

    private final RuleSet<LoadedMap> rules;

    public SpecMapValidator() {
        this(List.of(
                new MapSizeRule(),
                new SpawnCountRule(),
                new SpawnPlacementRule(),
                new RequiredTilesRule(),
                new ReachabilityRule()));
    }

    SpecMapValidator(List<ValidationRule<LoadedMap>> rules) {
        this.rules = new RuleSet<>(rules);
    }

    @Override
    public void validate(LoadedMap map) throws InvalidMapException {
        List<String> problems = problemsIn(map);
        if (!problems.isEmpty()) {
            log.warn("Map {} rejected with {} problem(s)", map.name(), problems.size());
            throw new InvalidMapException(RuleSet.describe("Map " + map.name() + " cannot be played", problems));
        }
        log.info("Map {} passed validation", map.name());
    }

    /** Every broken rule, or an empty list when the map is playable. */
    public List<String> problemsIn(LoadedMap map) {
        return rules.problemsIn(map);
    }
}
