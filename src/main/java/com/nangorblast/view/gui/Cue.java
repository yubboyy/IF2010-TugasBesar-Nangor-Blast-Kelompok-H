package com.nangorblast.view.gui;

import java.util.Objects;
import java.util.Optional;

import com.nangorblast.core.Position;

/**
 * Something worth hearing, and sometimes worth flashing, that happened between two screens.
 *
 * @param at the tile it happened on, for a short effect; empty for sounds that have no place
 */
record Cue(Sfx sfx, Optional<Position> at) {

    Cue {
        Objects.requireNonNull(sfx, "sfx");
        Objects.requireNonNull(at, "at");
    }

    static Cue of(Sfx sfx) {
        return new Cue(sfx, Optional.empty());
    }

    static Cue at(Sfx sfx, Position position) {
        return new Cue(sfx, Optional.of(position));
    }
}
