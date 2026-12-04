package com.nangorblast.view.gui;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import com.nangorblast.core.EntityKind;
import com.nangorblast.core.Position;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.Sprite;

/**
 * Which player Mantis turns to face (B04): the one nearest to it, counted in tiles. With one player that is
 * always Deeper. Without Mantis on the board the first player is kept, so nothing turns for no reason.
 *
 * <p>Only decides the picture; the attacks already aim at every living player in the engine.
 */
final class MantisFocus {

    private MantisFocus() {
    }

    static Optional<Sprite> nearestPlayer(GameSnapshot snapshot) {
        List<Sprite> players = snapshot.sprites().stream().filter(sprite -> sprite.kind() == EntityKind.PLAYER).toList();
        Optional<Position> mantis = snapshot.sprites().stream()
                .filter(sprite -> sprite.kind() == EntityKind.BOSS)
                .map(Sprite::position)
                .findFirst();
        if (mantis.isEmpty()) {
            return players.stream().findFirst();
        }
        // min keeps the first of equal distances, so a tie stays on Deeper
        return players.stream().min(Comparator.comparingInt(player -> player.position().manhattanDistanceTo(mantis.get())));
    }
}
