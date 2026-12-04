package com.nangorblast.view.gui;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.EntityKind;
import com.nangorblast.engine.Sprite;
import com.nangorblast.view.TestSnapshots;

/** B04: Mantis turns to the nearest player. */
class MantisFocusTest {

    private static final Sprite DEEPER = new Sprite(EntityKind.PLAYER, at(1, 1), "");
    private static final Sprite SECOND = new Sprite(EntityKind.PLAYER, at(9, 9), Sprite.SECOND_PLAYER);

    @Test
    void facesTheNearestPlayer() {
        Sprite mantis = new Sprite(EntityKind.BOSS, at(10, 8), "");
        assertEquals(Optional.of(SECOND), focus(DEEPER, SECOND, mantis));
    }

    @Test
    void aTieStaysOnDeeper() {
        Sprite mantis = new Sprite(EntityKind.BOSS, at(5, 5), "");
        assertEquals(Optional.of(DEEPER), focus(DEEPER, SECOND, mantis));
    }

    @Test
    void withOnePlayerItIsAlwaysDeeper() {
        Sprite mantis = new Sprite(EntityKind.BOSS, at(10, 8), "");
        assertEquals(Optional.of(DEEPER), focus(DEEPER, mantis));
    }

    private static Optional<Sprite> focus(Sprite... sprites) {
        return MantisFocus.nearestPlayer(TestSnapshots.snapshot(List.of(sprites), Set.of(), Set.of(), TestSnapshots.startHud()));
    }
}
