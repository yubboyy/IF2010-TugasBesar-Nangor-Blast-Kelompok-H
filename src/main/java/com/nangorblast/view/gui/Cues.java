package com.nangorblast.view.gui;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.nangorblast.core.EntityKind;
import com.nangorblast.core.GameState;
import com.nangorblast.core.Position;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.Hud;
import com.nangorblast.engine.Sprite;
import com.nangorblast.map.MapSymbol;
import com.nangorblast.map.maker.MapMakerFrame;
import com.nangorblast.view.GameProgress;

/**
 * Finds what changed from one screen to the next and names it with a {@link Cue} (G-05).
 *
 * <p>MVC: the view works only from what it is shown. It compares two immutable screens and never
 * asks the model, so no game rule is repeated here and the engine needs no code for sound.
 */
final class Cues {

    private static final int COUNTDOWN_SECONDS = 10;

    private Cues() {
    }

    static List<Cue> between(GuiScreen before, GuiScreen after) {
        return switch (after) {
            case GuiScreen.Game game -> intoGame(before, game);
            case GuiScreen.Pause pause -> before instanceof GuiScreen.Pause ? List.of() : List.of(Cue.of(Sfx.PAUSE));
            case GuiScreen.GameOver over -> before instanceof GuiScreen.GameOver
                    ? List.of() // the engine shows the end screen again every frame
                    : List.of(Cue.of(over.result() == GameState.WIN ? Sfx.WIN : Sfx.LOSE));
            case GuiScreen.Menu menu -> intoMenu(before, menu);
            case GuiScreen.HowToPlay howToPlay ->
                    before instanceof GuiScreen.HowToPlay ? List.of() : List.of(Cue.of(Sfx.SELECT));
            case GuiScreen.Maker maker -> before instanceof GuiScreen.Maker editor
                    ? editing(editor.frame(), maker.frame())
                    : List.of(Cue.of(Sfx.SELECT));
            case GuiScreen.Blank blank -> List.of();
        };
    }

    private static List<Cue> intoMenu(GuiScreen before, GuiScreen.Menu menu) {
        if (menu.error().isPresent()) {
            return List.of(Cue.of(Sfx.ERROR));
        }
        boolean nothingChosen = before instanceof GuiScreen.Blank || before instanceof GuiScreen.Menu;
        return nothingChosen ? List.of() : List.of(Cue.of(Sfx.SELECT));
    }

    private static List<Cue> intoGame(GuiScreen before, GuiScreen.Game game) {
        if (before instanceof GuiScreen.Game previous) {
            return playing(previous.snapshot(), game.snapshot());
        }
        if (before instanceof GuiScreen.Pause pause) {
            // The clock only goes up when Restart made a new game (F00.4).
            boolean restarted = pause.frozen()
                    .map(frozen -> game.snapshot().hud().secondsLeft() > frozen.snapshot().hud().secondsLeft())
                    .orElse(false);
            return List.of(Cue.of(restarted ? Sfx.START : Sfx.RESUME));
        }
        return List.of(Cue.of(Sfx.START));
    }

    private static List<Cue> playing(GameSnapshot before, GameSnapshot after) {
        List<Cue> cues = new ArrayList<>();
        List<Step> steps = Step.between(before, after);
        player(cues, before, after, steps);
        bombsAndBlocks(cues, before, after);
        enemies(cues, before, after, steps);
        boss(cues, before, after);
        level(cues, before, after);
        return cues;
    }

    private static void player(List<Cue> cues, GameSnapshot before, GameSnapshot after, List<Step> steps) {
        Hud was = before.hud();
        Hud now = after.hud();
        if (Step.wasHit(before, after)) {
            before.sprites().stream().filter(sprite -> sprite.kind() == EntityKind.PLAYER).findFirst()
                    .ifPresent(deeper -> cues.add(Cue.at(Sfx.HURT, deeper.position())));
        }
        for (Step step : steps) {
            if (step.kind() == EntityKind.PLAYER) {
                boolean ice = after.terrain()[step.to().y()][step.to().x()] == MapSymbol.ICE.symbol();
                cues.add(Cue.of(ice ? Sfx.SLIDE : Sfx.STEP));
            }
        }
        // Enemies and explosions can't take Power-Ups (F03.2.3, F06.3.3), so one that is gone was collected.
        Sfx pickup = now.remoteUnlocked() && !was.remoteUnlocked() ? Sfx.REMOTE_UNLOCK : Sfx.PICKUP;
        for (Position tile : gone(before, after, EntityKind.POWER_UP)) {
            cues.add(Cue.at(pickup, tile));
        }
        if (now.selectedBomb() != was.selectedBomb()) {
            cues.add(Cue.of(Sfx.SELECT));
        }
    }

    private static void bombsAndBlocks(List<Cue> cues, GameSnapshot before, GameSnapshot after) {
        for (Position tile : gone(after, before, EntityKind.BOMB)) {
            cues.add(Cue.at(Sfx.BOMB_PLACE, tile));
        }
        List<Position> detonated = gone(before, after, EntityKind.BOMB);
        for (Position tile : detonated) {
            cues.add(Cue.at(Sfx.EXPLOSION, tile));
        }
        if (detonated.isEmpty() && !before.explosionTiles().containsAll(after.explosionTiles())) {
            cues.add(Cue.of(Sfx.EXPLOSION));
        }
        for (Position tile : gone(before, after, EntityKind.BLOCK)) {
            cues.add(Cue.at(Sfx.BLOCK_BREAK, tile));
        }
    }

    private static void enemies(List<Cue> cues, GameSnapshot before, GameSnapshot after, List<Step> steps) {
        // Who walked is in the steps; of the rest, only as many as the count changed were born or defeated.
        int defeated = count(before, EntityKind.NORMAL_ENEMY) - count(after, EntityKind.NORMAL_ENEMY);
        gone(before, after, EntityKind.NORMAL_ENEMY).stream()
                .filter(tile -> steps.stream().noneMatch(step -> step.from().equals(tile)))
                .limit(Math.max(0, defeated))
                .forEach(tile -> cues.add(Cue.at(Sfx.ENEMY_DOWN, tile)));

        long born = hatchlings(after).size() - (long) hatchlings(before).size();
        hatchlings(after).stream()
                .filter(tile -> !hatchlings(before).contains(tile))
                .filter(tile -> steps.stream().noneMatch(step -> step.to().equals(tile)))
                .limit(Math.max(0, born))
                .forEach(tile -> cues.add(Cue.at(Sfx.HATCH, tile)));
    }

    private static void boss(List<Cue> cues, GameSnapshot before, GameSnapshot after) {
        GameProgress was = GameProgress.of(before);
        GameProgress now = GameProgress.of(after);
        if (was.bossAlive() && !now.bossAlive()) {
            before.sprites().stream().filter(sprite -> sprite.kind() == EntityKind.BOSS).findFirst()
                    .ifPresent(mantis -> cues.add(Cue.at(Sfx.BOSS_DOWN, mantis.position())));
            return;
        }
        if (before.warningTiles().isEmpty() && !after.warningTiles().isEmpty()) {
            cues.add(Cue.of(Sfx.BOSS_WARNING));
        } else if (before.warningTiles().size() > 1 && after.warningTiles().isEmpty() && !hatched(cues)) {
            // shortcut: one marked tile is read as Wall Crawl's destination, so a one-tile strike would be
            // silent. Compare attack names instead once the snapshot carries them.
            for (Position tile : before.warningTiles()) { // F05.3.1.6: the attack starts when the warning ends
                cues.add(Cue.at(Sfx.BOSS_STRIKE, tile));
            }
        }
        if (!was.bossVulnerable() && now.bossVulnerable()) {
            cues.add(Cue.of(Sfx.BOSS_VULNERABLE));
        }
    }

    /** A warning that ends in Hatchlings was Spiderling, which hurts nobody (F05.3.5). */
    private static boolean hatched(List<Cue> cues) {
        return cues.stream().anyMatch(cue -> cue.sfx() == Sfx.HATCH);
    }

    private static void level(List<Cue> cues, GameSnapshot before, GameSnapshot after) {
        GameProgress was = GameProgress.of(before);
        GameProgress now = GameProgress.of(after);
        if (!was.isExitOpen() && now.isExitOpen()) {
            cues.add(Cue.of(Sfx.EXIT_OPEN));
        }
        if (!was.isTimeLow() && now.isTimeLow()) {
            cues.add(Cue.of(Sfx.LOW_TIME));
        } else if (now.secondsLeft() < was.secondsLeft() && now.secondsLeft() > 0
                && now.secondsLeft() <= COUNTDOWN_SECONDS) {
            cues.add(Cue.of(Sfx.COUNTDOWN));
        }
    }

    private static List<Cue> editing(MapMakerFrame before, MapMakerFrame after) {
        if (after.failed()) {
            return List.of(Cue.of(Sfx.ERROR)); // first, because a failure also closes the menu
        }
        if (!before.rows().equals(after.rows())) {
            boolean fixed = !before.isPlayable() && after.isPlayable();
            return fixed ? List.of(Cue.of(Sfx.TILE), Cue.of(Sfx.EXIT_OPEN)) : List.of(Cue.of(Sfx.TILE));
        }
        if (!before.menuTitle().equals(after.menuTitle())) {
            return List.of(Cue.of(Sfx.SELECT));
        }
        if (!before.cursor().equals(after.cursor())) {
            return List.of(Cue.of(Sfx.CURSOR));
        }
        return List.of();
    }

    /** Tiles that hold this kind in {@code first} and not in {@code second}. */
    private static List<Position> gone(GameSnapshot first, GameSnapshot second, EntityKind kind) {
        Set<Position> still = new HashSet<>(positions(second, kind));
        return positions(first, kind).stream().filter(tile -> !still.contains(tile)).toList();
    }

    private static List<Position> positions(GameSnapshot snapshot, EntityKind kind) {
        return snapshot.sprites().stream().filter(sprite -> sprite.kind() == kind).map(Sprite::position).toList();
    }

    private static int count(GameSnapshot snapshot, EntityKind kind) {
        return positions(snapshot, kind).size();
    }

    private static List<Position> hatchlings(GameSnapshot snapshot) {
        return snapshot.sprites().stream().filter(sprite -> sprite.variant().equals(Sprite.HATCHLING))
                .map(Sprite::position).toList();
    }
}
