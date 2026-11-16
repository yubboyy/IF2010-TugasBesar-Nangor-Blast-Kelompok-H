package com.nangorblast.enemy.boss;

import com.nangorblast.core.Direction;
import com.nangorblast.core.Position;

import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Everything an attack decided when its warning started. It is not recomputed afterwards, so the
 * direction and target can't follow the player during the warning (F05.3.1.5).
 *
 * @param facing direction the boss faces for this attack
 * @param target main tile of the attack (landing tile, destination, front tile)
 * @param zone   tiles shown as {@code !} during the warning and hit while the attack is active
 * @param path   tiles the boss walks through while active (Wall Crawl); empty for other attacks
 */
public record AttackPlan(Direction facing, Position target, Set<Position> zone, List<Position> path) {

    public AttackPlan {
        Objects.requireNonNull(facing, "facing");
        Objects.requireNonNull(target, "target");
        zone = Set.copyOf(zone);
        path = List.copyOf(path);
    }

    public static AttackPlan area(Direction facing, Position target, Set<Position> zone) {
        return new AttackPlan(facing, target, zone, List.of());
    }
}
