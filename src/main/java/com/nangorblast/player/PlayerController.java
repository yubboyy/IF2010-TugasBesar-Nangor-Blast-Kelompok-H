package com.nangorblast.player;

import com.nangorblast.core.Direction;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;
import com.nangorblast.core.Tickable;
import com.nangorblast.core.WorldView;
import com.nangorblast.map.TerrainRule;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Moves the player one tile at a time at the player's speed (C-04, F01.2.1, F01.2.3, F07.3.4).
 *
 * <p>Rules:
 * <ul>
 *   <li>A step happens only if the target tile is walkable for the player. Bombs block the target, but the
 *       player may always leave the tile it stands on, so it can walk off a bomb it just placed (F01.2.5).</li>
 *   <li>In co-op (B04) the other player blocks the target too, so two players never share a tile. The
 *       world itself lets anything onto a player, so a bomb can still go under the player's own feet.</li>
 *   <li>The newest move key wins; holding a key keeps moving because the terminal repeats it.</li>
 *   <li>Ice Tile: when a step ends on ice, {@link TerrainRule} forces the same direction. The player keeps
 *       sliding one tile per step interval, move keys are ignored and the facing does not change. The
 *       slide stops when the next tile is blocked or the rule no longer forces a direction (D-23).</li>
 *   <li>After every successful step, including each slide step, {@code onStep} runs. The engine passes
 *       {@code PowerUpCollector::collectAt} here (CCR B-07).</li>
 * </ul>
 *
 * <p>Not thread-safe on purpose: the engine calls it only from the logic thread while holding the world lock.
 * Time comes from {@link #tick(double)}, so pausing (dt = 0) also freezes movement and sliding.
 */
public final class PlayerController implements Tickable {

    /** Kicks the bomb on {@code bombAt} one tile in {@code direction}; true when it moved (B02). */
    @FunctionalInterface
    public interface Kicker {
        boolean tryKick(Position bombAt, Direction direction);
    }

    private final WorldView world;
    private final Player player;
    private final TerrainRule terrainRule;
    private final Consumer<Player> onStep;
    private final Kicker kicker;
    private final Predicate<Position> otherPlayerAt;
    private Direction requested;
    private Direction sliding;
    private double secondsUntilNextStep;
    private double lateBySeconds; // how far this tick is past the moment a step became due

    public PlayerController(WorldView world, Player player, TerrainRule terrainRule, Consumer<Player> onStep) {
        this(world, player, terrainRule, onStep, (bombAt, direction) -> false);
    }

    public PlayerController(WorldView world, Player player, TerrainRule terrainRule, Consumer<Player> onStep,
            Kicker kicker) {
        this(world, player, terrainRule, onStep, kicker, tile -> false);
    }

    /** @param otherPlayerAt true where another player in the game stands (B04), so this one cannot step there */
    public PlayerController(WorldView world, Player player, TerrainRule terrainRule, Consumer<Player> onStep,
            Kicker kicker, Predicate<Position> otherPlayerAt) {
        this.otherPlayerAt = Objects.requireNonNull(otherPlayerAt, "otherPlayerAt");
        this.world = Objects.requireNonNull(world, "world");
        this.player = Objects.requireNonNull(player, "player");
        this.terrainRule = Objects.requireNonNull(terrainRule, "terrainRule");
        this.onStep = Objects.requireNonNull(onStep, "onStep");
        this.kicker = Objects.requireNonNull(kicker, "kicker");
    }

    /** Remembers the newest move key. Ignored while sliding on ice (F07.3.4.2). */
    public void requestMove(Direction direction) {
        if (sliding == null) {
            requested = Objects.requireNonNull(direction, "direction");
        }
    }

    public boolean isSliding() {
        return sliding != null;
    }

    @Override
    public void tick(double deltaSeconds) {
        if (deltaSeconds <= 0 || player.isOutOfLives()) {
            return;
        }
        lateBySeconds = secondsUntilNextStep > 0 ? Math.max(0, deltaSeconds - secondsUntilNextStep) : 0;
        secondsUntilNextStep = Math.max(0, secondsUntilNextStep - deltaSeconds);
        if (secondsUntilNextStep > GameConstants.TIME_EPSILON_SECONDS) {
            return;
        }
        if (sliding != null) {
            slideOnce();
        } else if (requested != null) {
            Direction direction = requested;
            requested = null;
            if (tryStep(direction) || tryKickAndStep(direction)) {
                sliding = terrainRule.forcedDirection(player.getPosition(), direction).orElse(null);
            }
        }
    }

    /** Called after a respawn so an old slide or key press does not carry over. */
    public void reset() {
        requested = null;
        sliding = null;
        secondsUntilNextStep = 0;
    }

    private void slideOnce() {
        Direction direction = sliding;
        if (!tryStep(direction)) {
            sliding = null; // stopped in front of an obstacle; the player may choose a new direction (Q11)
            return;
        }
        Optional<Direction> forced = terrainRule.forcedDirection(player.getPosition(), direction);
        sliding = forced.orElse(null);
    }

    // Only a deliberate step kicks; a slide on ice stops in front of the bomb instead (X-02).
    private boolean tryKickAndStep(Direction direction) {
        return kicker.tryKick(player.getPosition().step(direction), direction) && tryStep(direction);
    }

    private boolean tryStep(Direction direction) {
        Position target = player.getPosition().step(direction);
        if (!world.isWalkableFor(target, EntityKind.PLAYER) || otherPlayerAt.test(target)) {
            return false;
        }
        player.step(direction);
        // Less the lateness, otherwise every step rounds up to whole ticks and +50 % becomes +33 % (F06.2).
        secondsUntilNextStep = Math.max(0, 1.0 / player.getSpeedTilesPerSecond() - lateBySeconds);
        onStep.accept(player);
        return true;
    }
}
