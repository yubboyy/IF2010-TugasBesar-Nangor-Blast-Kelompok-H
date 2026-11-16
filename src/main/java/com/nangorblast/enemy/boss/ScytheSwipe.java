package com.nangorblast.enemy.boss;

import com.nangorblast.core.Direction;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;
import com.nangorblast.core.WorldView;
import com.nangorblast.player.Player;

import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Scythe Swipe (F05.3.5): hits 3 tiles side by side in front of Mantis for 1 s.
 * Phase 2: 3 wide and 2 deep. The swipe stops at blocks, so a tile behind a block in the same
 * column is safe (F05.3.1.8). Mantis is vulnerable afterwards.
 *
 * <p>Usable only when a player is inside the area it would hit, so Mantis doesn't swing at air.
 */
final class ScytheSwipe implements BossAttack {

    // F05.3.5 sizes. TODO(leon): move to GameConstants via CCR to Yubi (D-L7).
    private static final int PHASE_ONE_DEPTH = 1;
    private static final int PHASE_TWO_DEPTH = 2;

    @Override
    public String name() {
        return "Scythe Swipe";
    }

    @Override
    public boolean isUsable(Boss boss, WorldView world) {
        Optional<Player> player = AttackAreas.nearestLivingPlayer(boss, world);
        if (player.isEmpty()) {
            return false;
        }
        Direction facing = AttackAreas.facingToward(boss.getPosition(), player.get().getPosition(), boss.getFacing());
        return zone(boss.getPosition(), facing, boss.getPhase(), world).contains(player.get().getPosition());
    }

    @Override
    public AttackPlan lockTarget(Boss boss, WorldView world) {
        Direction facing = AttackAreas.nearestLivingPlayer(boss, world)
                .map(player -> AttackAreas.facingToward(boss.getPosition(), player.getPosition(), boss.getFacing()))
                .orElse(boss.getFacing());
        Position front = boss.getPosition().step(facing);
        return AttackPlan.area(facing, front, zone(boss.getPosition(), facing, boss.getPhase(), world));
    }

    @Override
    public double activeSeconds(int phase) {
        return GameConstants.MANTIS_SCYTHE_SWIPE_SECONDS;
    }

    @Override
    public boolean makesBossVulnerable() {
        return true;
    }

    @Override
    public boolean hurtsPlayersInZone() {
        return true;
    }

    static Set<Position> zone(Position bossAt, Direction facing, int phase, WorldView world) {
        int depth = phase == 1 ? PHASE_ONE_DEPTH : PHASE_TWO_DEPTH;
        Direction[] sideways = AttackAreas.sidewaysOf(facing);
        Position front = bossAt.step(facing);
        Position[] columnStarts = {front.step(sideways[0]), front, front.step(sideways[1])};

        Set<Position> tiles = new LinkedHashSet<>();
        for (Position start : columnStarts) {
            Position tile = start;
            for (int row = 0; row < depth && !AttackAreas.isSolid(world, tile); row++) {
                tiles.add(tile);
                tile = tile.step(facing);
            }
        }
        return tiles;
    }
}
