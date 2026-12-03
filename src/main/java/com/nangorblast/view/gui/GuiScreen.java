package com.nangorblast.view.gui;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.nangorblast.core.GameState;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.map.maker.MapMakerFrame;

/**
 * What the GUI window shows right now. The game threads replace it through {@link GdxGameView}; the
 * LibGDX thread only reads it. Every screen is immutable, so no lock is needed between the two.
 */
sealed interface GuiScreen {

    /** Before the first screen arrives. */
    record Blank() implements GuiScreen {
    }

    /** @param spacious true for the level menu (X-05), whose few short buttons get more room between them */
    record Menu(List<String> options, Optional<String> error, boolean spacious) implements GuiScreen {
        public Menu {
            options = List.copyOf(options);
            Objects.requireNonNull(error, "error");
        }

        public Menu(List<String> options, Optional<String> error) {
            this(options, error, false);
        }
    }

    record HowToPlay(List<String> lines) implements GuiScreen {
        public HowToPlay {
            lines = List.copyOf(lines);
        }
    }

    record Game(GameSnapshot snapshot, String levelName) implements GuiScreen {
        public Game {
            Objects.requireNonNull(snapshot, "snapshot");
            Objects.requireNonNull(levelName, "levelName");
        }
    }

    /** @param frozen the last frame of the game, drawn darkened behind the menu; empty before any frame */
    record Pause(List<String> options, Optional<Game> frozen) implements GuiScreen {
        public Pause {
            options = List.copyOf(options);
            Objects.requireNonNull(frozen, "frozen");
        }
    }

    /** @param cheated true if a cheat code was used in this game (X-05); the score is then marked */
    record GameOver(GameState result, int finalScore, boolean cheated) implements GuiScreen {
        public GameOver {
            if (result != GameState.WIN && result != GameState.LOSE) {
                throw new IllegalArgumentException("Game over needs WIN or LOSE, got " + result);
            }
        }

        public GameOver(GameState result, int finalScore) {
            this(result, finalScore, false);
        }
    }

    record Maker(MapMakerFrame frame) implements GuiScreen {
        public Maker {
            Objects.requireNonNull(frame, "frame");
        }
    }
}
