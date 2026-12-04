package com.nangorblast.view.gui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.nangorblast.core.Direction;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.Position;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.Sprite;

/**
 * The little that moves between two snapshots (G-05): characters glide to the tile they already
 * stand on, Deeper faces the way of the last step, and short effects play. The model stays on the
 * grid. A glide is only an offset for drawing and never changes where anything is.
 *
 * <p>Time passes only through {@link #advance}, and not while the pause screen shows, so the picture
 * freezes with the game (F09.5). Used by the LibGDX thread only.
 */
final class Animation {

    /** The short effects: a puff where something disappears or hatches, a sparkle for a pickup, a burst for a hit. */
    enum Kind { PUFF, SPARKLE, IMPACT }

    /** A short effect on a tile. */
    record Effect(Kind kind, Position at) {
    }

    /** A short effect and how far it has played, from 0 to 1 (the 3D view grows and fades it). */
    record Playing(Effect effect, float progress) {
    }

    /**
     * Where a character is drawn on its way to its tile.
     *
     * @param dx tiles still to go across, as an offset from the tile it already stands on
     * @param dy tiles still to go down
     * @param progress 0 when the step starts, 1 when it is done
     * @param tiles how long the step is (Mantis can jump several tiles)
     */
    record Motion(float dx, float dy, float progress, int tiles) {
        static final Motion STILL = new Motion(0, 0, 1, 0);

        boolean moving() {
            return progress < 1;
        }
    }

    private static final float PLAYER_GLIDE = 0.18f; // just under one step at the base speed
    private static final float BOSS_GLIDE = 0.18f;
    private static final float ENEMY_GLIDE = 0.28f;
    private static final float EFFECT_SECONDS = 0.35f;
    private static final float FASTEST_GLIDE = 0.08f;

    private record Key(EntityKind kind, Position to) {
    }

    private record Glide(Position from, float start, float seconds) {
    }

    private record Running(Effect effect, float until) {
    }

    private final Map<Key, Glide> glides = new HashMap<>();
    private final List<Running> running = new ArrayList<>();
    private Direction facing = Direction.DOWN;
    private Direction secondFacing = Direction.DOWN; // B04: player 2 turns on its own
    private float time;
    private float lastPlayerStep;

    float time() {
        return time;
    }

    void advance(float deltaSeconds, GuiScreen showing) {
        if (showing instanceof GuiScreen.Pause) {
            return;
        }
        time += deltaSeconds;
        glides.values().removeIf(glide -> time >= glide.start() + glide.seconds());
        running.removeIf(effect -> time >= effect.until());
    }

    void follow(GuiScreen before, GuiScreen after, List<Cue> cues) {
        if (cues.stream().anyMatch(cue -> cue.sfx() == Sfx.START)) {
            reset();
        }
        if (!(before instanceof GuiScreen.Game was && after instanceof GuiScreen.Game now)) {
            return;
        }
        for (Step step : Step.between(was.snapshot(), now.snapshot())) {
            float seconds = switch (step.kind()) {
                case PLAYER -> playerStep(step, now.snapshot());
                case BOSS -> BOSS_GLIDE;
                default -> ENEMY_GLIDE;
            };
            glides.put(new Key(step.kind(), step.to()), new Glide(step.from(), time, seconds));
        }
        for (Cue cue : cues) {
            if (cue.sfx() == Sfx.HURT) {
                glides.keySet().removeIf(key -> key.kind() == EntityKind.PLAYER);
            }
            cue.at().ifPresent(tile -> effectOf(cue.sfx())
                    .ifPresent(kind -> running.add(new Running(new Effect(kind, tile), time + EFFECT_SECONDS))));
        }
    }

    /** With Speed Up the steps come faster, so the glide gets shorter instead of falling behind. */
    private float playerStep(Step step, GameSnapshot now) {
        boolean second = now.sprites().stream().anyMatch(sprite -> sprite.kind() == EntityKind.PLAYER
                && sprite.position().equals(step.to()) && sprite.isSecondPlayer());
        if (second) {
            secondFacing = step.direction();
        } else {
            facing = step.direction();
        }
        float sinceLast = time - lastPlayerStep;
        lastPlayerStep = time;
        return sinceLast < FASTEST_GLIDE ? PLAYER_GLIDE : Math.min(PLAYER_GLIDE, sinceLast);
    }

    private void reset() {
        glides.clear();
        running.clear();
        facing = Direction.DOWN;
        secondFacing = Direction.DOWN;
    }

    private static Optional<Kind> effectOf(Sfx sfx) {
        return switch (sfx) {
            case EXPLOSION, BLOCK_BREAK, ENEMY_DOWN, HATCH, BOSS_DOWN -> Optional.of(Kind.PUFF);
            case PICKUP, REMOTE_UNLOCK -> Optional.of(Kind.SPARKLE);
            case HURT, BOSS_STRIKE -> Optional.of(Kind.IMPACT);
            default -> Optional.empty();
        };
    }

    Direction facing() {
        return facing;
    }

    /** The way this player last walked: Deeper, or player 2 in a co-op game (B04). */
    Direction facing(Sprite player) {
        return player.isSecondPlayer() ? secondFacing : facing;
    }

    List<Effect> effects() {
        return running.stream().map(Running::effect).toList();
    }

    List<Playing> playing() {
        return running.stream()
                .map(effect -> new Playing(effect.effect(), Math.max(0, 1 - (effect.until() - time) / EFFECT_SECONDS)))
                .toList();
    }

    Motion motion(Sprite sprite) {
        Glide glide = glides.get(new Key(sprite.kind(), sprite.position()));
        if (glide == null) {
            return Motion.STILL;
        }
        float progress = Math.max(0, Math.min(1, (time - glide.start()) / glide.seconds()));
        int tilesX = glide.from().x() - sprite.position().x();
        int tilesY = glide.from().y() - sprite.position().y();
        return new Motion(tilesX * (1 - progress), tilesY * (1 - progress), progress,
                Math.abs(tilesX) + Math.abs(tilesY));
    }
}
