package com.nangorblast.view.gui;

import java.util.ArrayList;
import java.util.List;

import com.nangorblast.core.Direction;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.Position;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.Sprite;

/**
 * One character that went from one tile to another between two snapshots. Snapshots have no entity
 * IDs, so a move is recognised by what it looks like: the same kind is gone from a tile and new on
 * a tile next to it. Mantis is the only boss and may jump, so for it any distance is a move.
 */
record Step(EntityKind kind, Position from, Position to) {

    static List<Step> between(GameSnapshot before, GameSnapshot after) {
        List<Step> steps = new ArrayList<>();
        if (!wasHit(before, after)) { // being hit is a respawn, not a step
            match(steps, EntityKind.PLAYER, positions(before, EntityKind.PLAYER, ""), positions(after, EntityKind.PLAYER, ""));
        }
        match(steps, EntityKind.BOSS, positions(before, EntityKind.BOSS, ""), positions(after, EntityKind.BOSS, ""));
        match(steps, EntityKind.NORMAL_ENEMY, positions(before, EntityKind.NORMAL_ENEMY, ""),
                positions(after, EntityKind.NORMAL_ENEMY, ""));
        match(steps, EntityKind.NORMAL_ENEMY, positions(before, EntityKind.NORMAL_ENEMY, Sprite.HATCHLING),
                positions(after, EntityKind.NORMAL_ENEMY, Sprite.HATCHLING));
        return steps;
    }

    /** Lives alone can't tell: a Heart on the respawn tile gives the lost one straight back. */
    static boolean wasHit(GameSnapshot before, GameSnapshot after) {
        return after.hud().lives() < before.hud().lives() || isInvulnerable(after) && !isInvulnerable(before);
    }

    private static boolean isInvulnerable(GameSnapshot snapshot) {
        return snapshot.sprites().stream().anyMatch(
                sprite -> sprite.kind() == EntityKind.PLAYER && sprite.variant().equals(Sprite.INVULNERABLE));
    }

    Direction direction() {
        if (to.x() != from.x()) {
            return to.x() > from.x() ? Direction.RIGHT : Direction.LEFT;
        }
        return to.y() > from.y() ? Direction.DOWN : Direction.UP;
    }

    // Chasing is a mood and not another creature, so only Hatchlings are told apart.
    private static List<Position> positions(GameSnapshot snapshot, EntityKind kind, String breed) {
        boolean hatchlings = breed.equals(Sprite.HATCHLING);
        return snapshot.sprites().stream()
                .filter(sprite -> sprite.kind() == kind && sprite.variant().equals(Sprite.HATCHLING) == hatchlings)
                .map(Sprite::position)
                .toList();
    }

    private static void match(List<Step> steps, EntityKind kind, List<Position> before, List<Position> after) {
        List<Position> left = new ArrayList<>(before);
        left.removeAll(after);
        for (Position to : after) {
            if (before.contains(to)) {
                continue;
            }
            for (Position from : left) {
                if (kind == EntityKind.BOSS || from.manhattanDistanceTo(to) == 1) {
                    steps.add(new Step(kind, from, to));
                    left.remove(from);
                    break;
                }
            }
        }
    }
}
