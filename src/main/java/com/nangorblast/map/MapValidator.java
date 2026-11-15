package com.nangorblast.map;

import com.nangorblast.core.InvalidMapException;

/** Checks a loaded map against F00.3 before the game may start (M-02). */
public interface MapValidator {

    /**
     * Returns normally when the map is playable.
     *
     * @throws InvalidMapException listing every broken rule at once, so they can all be fixed in one go
     */
    void validate(LoadedMap map) throws InvalidMapException;
}
