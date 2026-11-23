package com.nangorblast.view.gui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.nangorblast.core.Direction;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.Position;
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

    /** A short effect on a tile. */
    record Effect(SpriteId id, Position at) {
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
                case PLAYER -> playerStep(step);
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
                    .ifPresent(id -> running.add(new Running(new Effect(id, tile), time + EFFECT_SECONDS))));
        }
    }

    /** With Speed Up the steps come faster, so the glide gets shorter instead of falling behind. */
    private float playerStep(Step step) {
        facing = step.direction();
        float sinceLast = time - lastPlayerStep;
        lastPlayerStep = time;
        return sinceLast < FASTEST_GLIDE ? PLAYER_GLIDE : Math.min(PLAYER_GLIDE, sinceLast);
    }

    private void reset() {
        glides.clear();
        running.clear();
        facing = Direction.DOWN;
    }

    private static Optional<SpriteId> effectOf(Sfx sfx) {
        return switch (sfx) {
            case EXPLOSION, BLOCK_BREAK, ENEMY_DOWN, HATCH, BOSS_DOWN -> Optional.of(SpriteId.PUFF);
            case PICKUP, REMOTE_UNLOCK -> Optional.of(SpriteId.SPARKLE);
            case HURT, BOSS_STRIKE -> Optional.of(SpriteId.IMPACT);
            default -> Optional.empty();
        };
    }

    Direction facing() {
        return facing;
    }

    /** How many pixels left or right of its tile this sprite is drawn right now. */
    int shiftX(Sprite sprite) {
        Glide glide = glides.get(new Key(sprite.kind(), sprite.position()));
        return glide == null ? 0 : shift(glide, glide.from().x() - sprite.position().x());
    }

    int shiftY(Sprite sprite) {
        Glide glide = glides.get(new Key(sprite.kind(), sprite.position()));
        return glide == null ? 0 : shift(glide, glide.from().y() - sprite.position().y());
    }

    private int shift(Glide glide, int tiles) {
        float toGo = Math.max(0, 1 - (time - glide.start()) / glide.seconds());
        return Math.round(tiles * GuiLayout.TILE * toGo);
    }

    List<Effect> effects() {
        return running.stream().map(Running::effect).toList();
    }
}
