package com.nangorblast.engine;

import java.util.Objects;
import java.util.Optional;

/**
 * The cheat box as the view draws it (X-05): open or not, what is typed, the last answer, and whether a
 * cheat changed this game (the HUD then shows a CHEAT badge). Immutable, part of {@link GameSnapshot}.
 *
 * @param typing true while the box is open; the game holds still meanwhile
 * @param typed the code typed so far
 * @param message the answer to the last code, shown for a moment after Enter
 * @param accepted true if that code worked, false for an unknown one
 * @param used true once any cheat worked in this game
 */
public record CheatStatus(boolean typing, String typed, Optional<String> message, boolean accepted, boolean used) {

    /** No box, no message, no cheat used: what an ordinary game shows. */
    public static final CheatStatus NONE = new CheatStatus(false, "", Optional.empty(), false, false);

    public CheatStatus {
        Objects.requireNonNull(typed, "typed");
        Objects.requireNonNull(message, "message");
    }
}
