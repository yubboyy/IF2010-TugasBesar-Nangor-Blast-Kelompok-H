package com.nangorblast.enemy;

import com.nangorblast.core.Position;
import com.nangorblast.core.Tickable;
import com.nangorblast.core.WorldMutator;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The Enemy Loop from F09.3.3: one tick moves every Normal Enemy and Hatchling and runs the boss'
 * attack cycle. The engine schedules this on the {@code nb-enemy} thread (C-02).
 *
 * <p>It also removes defeated enemies from the world. Defeat happens inside {@code takeDamage},
 * usually while the bomb system is walking through the tiles of an explosion, so removing the
 * entity right there would change the world under its feet. Removing it here, on the next enemy
 * tick, is safe.
 *
 * <p>Guarded by the world lock: call {@link #tick} only while holding it.
 */
public final class EnemySystem implements Tickable {

    private final WorldMutator world;
    private final Set<Enemy> known = new LinkedHashSet<>();

    public EnemySystem(WorldMutator world) {
        this.world = world;
    }

    @Override
    public void tick(double deltaSeconds) {
        known.addAll(world.entitiesOf(Enemy.class));  // picks up Hatchlings summoned last tick
        // Copy: an enemy may add new entities while ticking (Spiderling).
        for (Enemy enemy : new ArrayList<>(known)) {
            if (enemy.isActive()) {
                enemy.tick(deltaSeconds);
            } else {
                world.remove(enemy);
                known.remove(enemy);
            }
        }
    }

    /** Tiles to draw as {@code !}: every attack currently in its warning second (F05.3.1.4). */
    public Set<Position> warningTiles() {
        Set<Position> tiles = new HashSet<>();
        for (Enemy enemy : world.entitiesOf(Enemy.class)) {
            tiles.addAll(enemy.warningTiles());
        }
        return tiles;
    }

    /** Tiles where an attack is hitting right now, if the view wants to draw them. */
    public Set<Position> activeAttackTiles() {
        Set<Position> tiles = new HashSet<>();
        for (Enemy enemy : world.entitiesOf(Enemy.class)) {
            tiles.addAll(enemy.activeAttackTiles());
        }
        return tiles;
    }

    /** Normal Enemies and Hatchlings still alive. */
    public List<NormalEnemy> normalEnemies() {
        return world.entitiesOf(NormalEnemy.class);
    }
}
