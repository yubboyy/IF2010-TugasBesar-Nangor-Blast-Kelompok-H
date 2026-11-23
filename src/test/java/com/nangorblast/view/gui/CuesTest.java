package com.nangorblast.view.gui;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.BlockType;
import com.nangorblast.core.BombType;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.GameState;
import com.nangorblast.core.Position;
import com.nangorblast.core.PowerUpType;
import com.nangorblast.engine.Hud;
import com.nangorblast.engine.Sprite;
import com.nangorblast.map.TestMaps;
import com.nangorblast.map.maker.MapMakerFrame;
import com.nangorblast.view.cli.TestSnapshots;

/**
 * G-05: what is heard and flashed is read from two screens in a row, never from the rules. Each test
 * is one real change the engine can send.
 */
class CuesTest {

    private static final Hud HUD = TestSnapshots.startHud();
    private static final Sprite PLAYER = new Sprite(EntityKind.PLAYER, at(1, 1), "");
    private static final Sprite BOSS = new Sprite(EntityKind.BOSS, at(9, 7), "");
    private static final Sprite ENEMY = new Sprite(EntityKind.NORMAL_ENEMY, at(11, 2), "");

    // ---- between screens --------------------------------------------------------------------------

    @Test
    void startingAGameFromTheMenuOrTheEditorPlaysTheStartJingle() {
        assertEquals(List.of(Sfx.START), sounds(menu(Optional.empty()), game(PLAYER, BOSS)));
        assertEquals(List.of(Sfx.START), sounds(editor(at(1, 1), "", List.of(), List.of("problem")), game(PLAYER, BOSS)));
    }

    @Test
    void theFirstMenuIsSilentAndEveryInvalidChoiceBuzzes() {
        assertEquals(List.of(), sounds(new GuiScreen.Blank(), menu(Optional.empty())));
        assertEquals(List.of(Sfx.ERROR), sounds(menu(Optional.empty()), menu(Optional.of("no"))));
        assertEquals(List.of(Sfx.ERROR), sounds(menu(Optional.of("no")), menu(Optional.of("no"))));
    }

    @Test
    void movingBetweenMenusClicks() {
        assertEquals(List.of(Sfx.SELECT), sounds(menu(Optional.empty()), new GuiScreen.HowToPlay(List.of("text"))));
        assertEquals(List.of(Sfx.SELECT), sounds(new GuiScreen.GameOver(GameState.LOSE, 0), menu(Optional.empty())));
    }

    @Test
    void pauseAndResumeHaveTheirOwnSoundsAndRepeatedPauseFramesAreSilent() {
        GuiScreen.Game frame = game(PLAYER, BOSS);
        GuiScreen pause = new GuiScreen.Pause(List.of("Resume"), Optional.of(frame));

        assertEquals(List.of(Sfx.PAUSE), sounds(frame, pause));
        assertEquals(List.of(), sounds(pause, new GuiScreen.Pause(List.of("Resume"), Optional.of(frame))));
        assertEquals(List.of(Sfx.RESUME), sounds(pause, game(PLAYER, BOSS)));
    }

    @Test
    void restartFromPauseSoundsLikeAStart() {
        GuiScreen.Game old = game(hud(3, 120), PLAYER, BOSS);
        GuiScreen pause = new GuiScreen.Pause(List.of("Restart"), Optional.of(old));

        assertEquals(List.of(Sfx.START), sounds(pause, game(hud(3, 300), PLAYER, BOSS)));
    }

    @Test
    void theEndJinglePlaysOnceAlthoughTheEngineShowsTheScreenEveryFrame() {
        GuiScreen win = new GuiScreen.GameOver(GameState.WIN, 10);

        assertEquals(List.of(Sfx.WIN), sounds(game(PLAYER), win));
        assertEquals(List.of(Sfx.LOSE), sounds(game(PLAYER), new GuiScreen.GameOver(GameState.LOSE, 10)));
        assertEquals(List.of(), sounds(win, new GuiScreen.GameOver(GameState.WIN, 10)));
    }

    // ---- the player -------------------------------------------------------------------------------

    @Test
    void aStepOnFloorAndASlideOnIceSoundDifferent() {
        assertEquals(List.of(Sfx.STEP), sounds(game(PLAYER, BOSS), game(player(2, 1), BOSS)));
        assertEquals(List.of(Sfx.SLIDE), sounds(game(player(3, 1), BOSS), game(player(4, 1), BOSS)));
    }

    @Test
    void anUnchangedFrameIsSilent() {
        assertEquals(List.of(), sounds(game(PLAYER, BOSS, ENEMY), game(PLAYER, BOSS, ENEMY)));
    }

    @Test
    void losingALifeHurtsWhereDeeperStoodAndRespawningIsNotAStep() {
        List<Cue> cues = Cues.between(game(hud(3, 300), player(2, 1), BOSS), game(hud(2, 300), PLAYER, BOSS));

        assertEquals(List.of(new Cue(Sfx.HURT, Optional.of(at(2, 1)))), cues);
    }

    @Test
    void respawningOntoAHeartStillHurtsAlthoughTheLivesLookUnchanged() {
        Sprite heart = new Sprite(EntityKind.POWER_UP, at(2, 1), PowerUpType.HEART.name());
        Sprite respawned = new Sprite(EntityKind.PLAYER, at(2, 1), Sprite.INVULNERABLE);

        List<Cue> cues = Cues.between(game(PLAYER, BOSS, heart), game(respawned, BOSS));

        assertEquals(List.of(new Cue(Sfx.HURT, Optional.of(at(1, 1))), new Cue(Sfx.PICKUP, Optional.of(at(2, 1)))), cues);
    }

    @Test
    void selectingAnotherBombClicks() {
        GuiScreen.Game pumped = game(TestSnapshots.hudWith(300, BombType.PUMPED, false), PLAYER, BOSS);

        assertEquals(List.of(Sfx.SELECT), sounds(game(PLAYER, BOSS), pumped));
    }

    // ---- bombs, blocks, pickups -------------------------------------------------------------------

    @Test
    void placingABombAndItGoingOffAreHeardAtItsTile() {
        Sprite bomb = new Sprite(EntityKind.BOMB, at(2, 1), BombType.NORMAL.name());

        assertEquals(List.of(new Cue(Sfx.BOMB_PLACE, Optional.of(at(2, 1)))),
                Cues.between(game(PLAYER, BOSS), game(PLAYER, BOSS, bomb)));
        assertEquals(List.of(new Cue(Sfx.EXPLOSION, Optional.of(at(2, 1)))),
                Cues.between(game(PLAYER, BOSS, bomb), game(PLAYER, BOSS)));
    }

    @Test
    void newExplosionTilesAreHeardOnceWhileTheyLast() {
        GuiScreen.Game burning = game(Set.of(at(2, 1), at(3, 1)), Set.of(), PLAYER, BOSS);

        assertEquals(List.of(Sfx.EXPLOSION), sounds(game(PLAYER, BOSS), burning));
        assertEquals(List.of(), sounds(burning, game(Set.of(at(2, 1), at(3, 1)), Set.of(), PLAYER, BOSS)));
    }

    @Test
    void aDestroyedBlockBreaks() {
        Sprite block = new Sprite(EntityKind.BLOCK, at(8, 1), BlockType.DESTRUCTIBLE.name());

        assertEquals(List.of(new Cue(Sfx.BLOCK_BREAK, Optional.of(at(8, 1)))),
                Cues.between(game(PLAYER, BOSS, block), game(PLAYER, BOSS)));
    }

    @Test
    void aPickupIsHeardAndTheDetonatorHasItsOwnSound() {
        Sprite heart = new Sprite(EntityKind.POWER_UP, at(2, 1), PowerUpType.HEART.name());
        assertTrue(sounds(game(PLAYER, BOSS, heart), game(player(2, 1), BOSS)).contains(Sfx.PICKUP));

        Sprite remote = new Sprite(EntityKind.POWER_UP, at(2, 1), PowerUpType.REMOTE_DETONATOR.name());
        List<Sfx> unlocked = sounds(game(PLAYER, BOSS, remote),
                game(TestSnapshots.hudWith(300, BombType.NORMAL, true), player(2, 1), BOSS));
        assertTrue(unlocked.contains(Sfx.REMOTE_UNLOCK) && !unlocked.contains(Sfx.PICKUP), unlocked.toString());
    }

    // ---- enemies and Mantis -----------------------------------------------------------------------

    @Test
    void aWalkingEnemyIsNotADefeatedEnemy() {
        Sprite walked = new Sprite(EntityKind.NORMAL_ENEMY, at(10, 2), Sprite.CHASE);

        assertEquals(List.of(), sounds(game(PLAYER, BOSS, ENEMY), game(PLAYER, BOSS, walked)));
    }

    @Test
    void theDefeatedEnemyIsTheOneThatDidNotWalkAway() {
        Sprite other = new Sprite(EntityKind.NORMAL_ENEMY, at(2, 3), "");
        Sprite otherWalked = new Sprite(EntityKind.NORMAL_ENEMY, at(3, 3), "");

        assertEquals(List.of(new Cue(Sfx.ENEMY_DOWN, Optional.of(at(11, 2)))),
                Cues.between(game(PLAYER, BOSS, ENEMY, other), game(PLAYER, BOSS, otherWalked)));
    }

    @Test
    void hatchlingsAreHeardWhereTheyAppear() {
        Sprite hatchling = new Sprite(EntityKind.NORMAL_ENEMY, at(8, 7), Sprite.HATCHLING);

        assertEquals(List.of(new Cue(Sfx.HATCH, Optional.of(at(8, 7)))),
                Cues.between(game(PLAYER, BOSS), game(PLAYER, BOSS, hatchling)));
    }

    @Test
    void theWarningSoundsWhenItStartsAndTheStrikeWhenItEnds() {
        Set<Position> zone = Set.of(at(8, 7), at(8, 8));
        GuiScreen.Game warned = game(Set.of(), zone, PLAYER, BOSS);

        assertEquals(List.of(Sfx.BOSS_WARNING), sounds(game(PLAYER, BOSS), warned));
        assertEquals(List.of(), sounds(warned, game(Set.of(), zone, PLAYER, BOSS)));
        List<Cue> strike = Cues.between(warned, game(PLAYER, BOSS));
        assertEquals(zone, Set.copyOf(strike.stream().map(cue -> cue.at().orElseThrow()).toList()));
        assertTrue(strike.stream().allMatch(cue -> cue.sfx() == Sfx.BOSS_STRIKE));
    }

    @Test
    void aWarningThatHatchesIsNotAlsoAStrike() {
        Set<Position> zone = Set.of(at(8, 7), at(8, 8));
        Sprite first = new Sprite(EntityKind.NORMAL_ENEMY, at(8, 7), Sprite.HATCHLING);
        Sprite second = new Sprite(EntityKind.NORMAL_ENEMY, at(8, 8), Sprite.HATCHLING);

        List<Sfx> heard = sounds(game(Set.of(), zone, PLAYER, BOSS), game(PLAYER, BOSS, first, second));

        assertEquals(List.of(Sfx.HATCH, Sfx.HATCH), heard, "Spiderling hurts nobody");
    }

    @Test
    void wallCrawlsOneMarkedTileIsADestinationAndNotAStrike() {
        assertEquals(List.of(), sounds(game(Set.of(), Set.of(at(5, 8)), PLAYER, BOSS), game(PLAYER, BOSS)));
    }

    @Test
    void theVulnerableWindowChimesWhenItOpens() {
        Sprite open = new Sprite(EntityKind.BOSS, at(9, 7), Sprite.VULNERABLE);

        assertEquals(List.of(Sfx.BOSS_VULNERABLE), sounds(game(PLAYER, BOSS), game(PLAYER, open)));
        assertEquals(List.of(), sounds(game(PLAYER, open), game(PLAYER, open)));
    }

    @Test
    void mantisDefeatedAlsoOpensTheExit() {
        assertEquals(List.of(Sfx.BOSS_DOWN, Sfx.EXIT_OPEN), sounds(game(PLAYER, BOSS), game(PLAYER)));
    }

    // ---- time -------------------------------------------------------------------------------------

    @Test
    void theLastMinuteWarnsOnceAndTheLastTenSecondsTick() {
        assertEquals(List.of(Sfx.LOW_TIME), sounds(game(hud(3, 60), PLAYER, BOSS), game(hud(3, 59), PLAYER, BOSS)));
        assertEquals(List.of(), sounds(game(hud(3, 59), PLAYER, BOSS), game(hud(3, 58), PLAYER, BOSS)));
        assertEquals(List.of(Sfx.COUNTDOWN), sounds(game(hud(3, 11), PLAYER, BOSS), game(hud(3, 10), PLAYER, BOSS)));
    }

    // ---- Map Maker --------------------------------------------------------------------------------

    @Test
    void editorKeysAreHeard() {
        GuiScreen idle = editor(at(1, 1), "", List.of(), List.of("problem"));

        assertEquals(List.of(Sfx.CURSOR), sounds(idle, editor(at(2, 1), "", List.of(), List.of("problem"))));
        assertEquals(List.of(Sfx.ERROR), sounds(idle, editor(at(1, 1), "'q' is not a legend symbol.", List.of(),
                List.of("problem"))));
        assertEquals(List.of(Sfx.SELECT), sounds(idle, editor(at(1, 1), "", List.of("Play this map"), List.of("problem"))));
    }

    @Test
    void placingATileIsHeardAndTheLastFixChimes() {
        GuiScreen broken = editor(TestMaps.whiteGlacierWith(12, 1, '.'), at(12, 1), "", List.of(), List.of("no exit"));
        GuiScreen fixed = editor(TestMaps.WHITE_GLACIER, at(12, 1), "", List.of(), List.of());

        assertEquals(List.of(Sfx.TILE, Sfx.EXIT_OPEN), sounds(broken, fixed));
    }

    @Test
    void aFailureThatClosesTheMenuBuzzesInsteadOfClicking() {
        GuiScreen open = editor(at(1, 1), "", List.of("Play this map"), List.of("no exit"));
        GuiScreen refused = new GuiScreen.Maker(new MapMakerFrame(TestMaps.WHITE_GLACIER, at(1, 1), "New map", false,
                List.of("no exit"), "Fix the 1 problem before playing.", true, "", List.of()));

        assertEquals(List.of(Sfx.ERROR), sounds(open, refused));
    }

    @Test
    void aWrongKeyInTheEditorMenuBuzzes() {
        GuiScreen open = editor(at(1, 1), "", List.of("Play this map"), List.of());

        assertEquals(List.of(Sfx.ERROR), sounds(open, editor(at(1, 1), "Press 1.", List.of("Play this map"), List.of())));
    }

    private static List<Sfx> sounds(GuiScreen before, GuiScreen after) {
        return Cues.between(before, after).stream().map(Cue::sfx).toList();
    }

    private static Sprite player(int x, int y) {
        return new Sprite(EntityKind.PLAYER, at(x, y), "");
    }

    private static Hud hud(int lives, int seconds) {
        return new Hud(lives, 0, seconds, BombType.NORMAL, 1, 1, false);
    }

    private static GuiScreen.Game game(Sprite... sprites) {
        return game(HUD, Set.of(), Set.of(), sprites);
    }

    private static GuiScreen.Game game(Hud hud, Sprite... sprites) {
        return game(hud, Set.of(), Set.of(), sprites);
    }

    private static GuiScreen.Game game(Set<Position> explosions, Set<Position> warnings, Sprite... sprites) {
        return game(HUD, explosions, warnings, sprites);
    }

    private static GuiScreen.Game game(Hud hud, Set<Position> explosions, Set<Position> warnings, Sprite... sprites) {
        return new GuiScreen.Game(TestSnapshots.snapshot(List.of(sprites), explosions, warnings, hud), "White Glacier");
    }

    private static GuiScreen menu(Optional<String> error) {
        return new GuiScreen.Menu(List.of("Start Game"), error);
    }

    private static GuiScreen editor(Position cursor, String message, List<String> menu, List<String> problems) {
        return editor(TestMaps.WHITE_GLACIER, cursor, message, menu, problems);
    }

    private static GuiScreen editor(List<String> rows, Position cursor, String message, List<String> menu,
            List<String> problems) {
        return new GuiScreen.Maker(new MapMakerFrame(rows, cursor, "New map", false, problems, message,
                !message.isEmpty(), menu.isEmpty() ? "" : "MAP MAKER", menu)); // these tests only pass refusals
    }
}
