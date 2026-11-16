package com.nangorblast.enemy.boss;

import com.nangorblast.core.EntityKind;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;
import com.nangorblast.core.WorldMutator;
import com.nangorblast.core.WorldView;
import com.nangorblast.enemy.Hatchling;
import com.nangorblast.enemy.PathFinder;

import java.util.LinkedHashSet;
import java.util.List;

/**
 * Spiderling (F05.3.5): Mantis summons 3 Hatchlings on the nearest empty tiles (phase 2: 4).
 * The warning marks the tiles where they will appear. No direct damage, no vulnerability.
 *
 * <p>SPEC-QUESTION(D-L2): only usable while fewer Hatchlings are alive than one summon makes,
 * so they can't pile up endlessly and make the map impossible to clear.
 */
final class Spiderling implements BossAttack {

    @Override
    public String name() {
        return "Spiderling";
    }

    @Override
    public boolean isUsable(Boss boss, WorldView world) {
        int alive = world.entitiesOf(Hatchling.class).size();
        return alive < hatchlingCount(boss.getPhase()) && !spawnTiles(boss, world).isEmpty();
    }

    @Override
    public AttackPlan lockTarget(Boss boss, WorldView world) {
        List<Position> tiles = spawnTiles(boss, world);
        Position first = tiles.isEmpty() ? boss.getPosition() : tiles.get(0);
        return AttackPlan.area(boss.getFacing(), first, new LinkedHashSet<>(tiles));
    }

    @Override
    public double activeSeconds(int phase) {
        return GameConstants.MANTIS_SPIDERLING_SECONDS;
    }

    @Override
    public boolean makesBossVulnerable() {
        return false;
    }

    @Override
    public boolean hurtsPlayersInZone() {
        return false;
    }

    /** Tiles were chosen a second ago; skip any that got taken during the warning. */
    @Override
    public void onActivate(Boss boss, AttackPlan plan, WorldMutator world) {
        for (Position tile : plan.zone()) {
            if (isEmptyWalkable(world, tile)) {
                world.add(new Hatchling(tile, world));
            }
        }
    }

    static int hatchlingCount(int phase) {
        return phase == 1
                ? GameConstants.SPIDERLING_HATCHLINGS_PHASE_ONE
                : GameConstants.SPIDERLING_HATCHLINGS_PHASE_TWO;
    }

    private static List<Position> spawnTiles(Boss boss, WorldView world) {
        return PathFinder.nearestTiles(
                boss.getPosition(),
                hatchlingCount(boss.getPhase()),
                tile -> world.isWalkableFor(tile, EntityKind.NORMAL_ENEMY),
                tile -> isEmptyWalkable(world, tile));
    }

    private static boolean isEmptyWalkable(WorldView world, Position tile) {
        return world.isWalkableFor(tile, EntityKind.NORMAL_ENEMY) && world.entitiesAt(tile).isEmpty();
    }
}
