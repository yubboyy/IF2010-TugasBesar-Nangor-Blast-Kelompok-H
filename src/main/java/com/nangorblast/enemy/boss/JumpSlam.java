package com.nangorblast.enemy.boss;

import com.nangorblast.core.Direction;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;
import com.nangorblast.core.WorldMutator;
import com.nangorblast.core.WorldView;

/**
 * Jump Slam (F05.3.5): Mantis jumps to where the player stood when the warning started and hits
 * 3 × 3 tiles around the landing spot for 1 s (phase 2: 5 × 5). Walls and blocks inside the
 * square are not hit. Mantis is vulnerable afterwards.
 *
 * <p>The landing tile is clamped into the arena (Q5). If something now stands on it, Mantis
 * slams from where it is, but the area stays where the warning showed it.
 */
final class JumpSlam implements BossAttack {

    // F05.3.5: 3 × 3 is radius 1 around the landing tile, 5 × 5 is radius 2.
    // TODO(leon): move to GameConstants via CCR to Yubi (D-L7).
    private static final int PHASE_ONE_RADIUS = 1;
    private static final int PHASE_TWO_RADIUS = 2;

    @Override
    public String name() {
        return "Jump Slam";
    }

    /** Usable while a player is inside the arena. */
    @Override
    public boolean isUsable(Boss boss, WorldView world) {
        return AttackAreas.nearestLivingPlayer(boss, world)
                .map(player -> boss.getArena().contains(player.getPosition()))
                .orElse(false);
    }

    @Override
    public AttackPlan lockTarget(Boss boss, WorldView world) {
        Position playerAt = AttackAreas.nearestLivingPlayer(boss, world)
                .map(player -> player.getPosition())
                .orElse(boss.getPosition());
        Position landing = boss.getArena().clamp(playerAt);
        int radius = boss.getPhase() == 1 ? PHASE_ONE_RADIUS : PHASE_TWO_RADIUS;
        Direction facing = AttackAreas.facingToward(boss.getPosition(), landing, boss.getFacing());
        return AttackPlan.area(facing, landing, AttackAreas.square(world, landing, radius));
    }

    @Override
    public double activeSeconds(int phase) {
        return GameConstants.MANTIS_JUMP_SLAM_SECONDS;
    }

    @Override
    public boolean makesBossVulnerable() {
        return true;
    }

    @Override
    public boolean hurtsPlayersInZone() {
        return true;
    }

    @Override
    public void onActivate(Boss boss, AttackPlan plan, WorldMutator world) {
        if (!plan.target().equals(boss.getPosition()) && boss.canEnter(plan.target())) {
            boss.relocateTo(plan.target());
        }
    }
}
