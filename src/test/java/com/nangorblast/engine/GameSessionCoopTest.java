package com.nangorblast.engine;

import com.nangorblast.bomb.Bomb;
import com.nangorblast.core.BombType;
import com.nangorblast.core.DamageSource;
import com.nangorblast.core.DamageType;
import com.nangorblast.core.Direction;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.GameState;
import com.nangorblast.core.Position;
import com.nangorblast.input.Command;
import com.nangorblast.input.PlayerCommand;
import com.nangorblast.map.MapSetup;
import com.nangorblast.map.loading.MapSetupLoader;
import com.nangorblast.player.Player;
import com.nangorblast.rules.Cheat;
import com.nangorblast.rules.Difficulty;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** B04 Local Multiplayer: two players on one map, one world, one score and one timer. */
class GameSessionCoopTest {

    private final GameSession session = GameSession.start(load(), new Random(7), Difficulty.HARD, 2);
    private final World world = session.world();
    private final Player first = session.players().get(0);
    private final Player second = session.players().get(1);

    private static MapSetup load() {
        try {
            return new MapSetupLoader().load(Path.of("config", "white_glacier.properties"));
        } catch (Exception broken) {
            throw new IllegalStateException(broken);
        }
    }

    private static void loseEveryLife(Player player, GameSession session) {
        for (int i = 0; i < GameConstants.PLAYER_START_LIVES; i++) {
            player.tick(GameConstants.RESPAWN_INVULNERABILITY_SECONDS + 1);
            player.takeDamage(DamageSource.newActivation(DamageType.EXPLOSION, 1));
            session.tickBombsAndMap(0);
        }
    }

    @Test
    void startsTwoPlayersOnTheirOwnFreeTiles() {
        assertEquals(2, session.playerCount());
        assertEquals(first, session.player(), "cheats and the 1P code keep using Deeper");
        assertEquals(new Position(1, 1), first.getPosition());
        assertNotEquals(first.getPosition(), second.getPosition());
        assertTrue(world.isWalkableFor(second.getPosition(), EntityKind.PLAYER));
        assertEquals(GameConstants.PLAYER_START_LIVES, second.getLives());
    }

    @Test
    void onlyOneOrTwoPlayers() {
        assertThrows(IllegalArgumentException.class,
                () -> GameSession.start(load(), new Random(7), Difficulty.HARD, 3));
        assertThrows(IllegalArgumentException.class,
                () -> GameSession.start(load(), new Random(7), Difficulty.HARD, 0));
    }

    @Test
    void aCommandMovesOnlyItsOwnPlayer() {
        Position firstStart = first.getPosition();
        Position secondStart = second.getPosition();
        boolean moved = false;
        for (Command move : List.of(Command.MOVE_RIGHT, Command.MOVE_DOWN, Command.MOVE_LEFT, Command.MOVE_UP)) {
            session.handle(new PlayerCommand(PlayerCommand.SECOND, move));
            session.tickLogic(0.25);
            if (!second.getPosition().equals(secondStart)) {
                moved = true;
                break;
            }
        }
        assertTrue(moved, "player 2 has a free tile next to the spawn");
        assertEquals(firstStart, first.getPosition());
    }

    @Test
    void theGameGoesOnWhileOnePlayerIsLeft() {
        loseEveryLife(first, session);
        session.tickLogic(0.05);
        assertTrue(first.isOutOfLives());
        assertEquals(GameState.PLAYING, world.state());
        assertTrue(session.snapshot().sprites().stream()
                .filter(sprite -> sprite.kind() == EntityKind.PLAYER)
                .allMatch(Sprite::isSecondPlayer), "a player out of lives is not drawn");

        loseEveryLife(second, session);
        session.tickLogic(0.05);
        assertEquals(GameState.LOSE, world.state());
    }

    @Test
    void aPlayerOutOfLivesIgnoresCommands() {
        loseEveryLife(second, session);
        session.tickLogic(0.05);
        Position where = second.getPosition();
        session.handle(new PlayerCommand(PlayerCommand.SECOND, Command.MOVE_RIGHT));
        session.tickLogic(0.25);
        assertEquals(where, second.getPosition());
    }

    @Test
    void snapshotShowsBothPlayers() {
        GameSnapshot snapshot = session.snapshot();
        assertTrue(snapshot.secondPlayer().isPresent());
        assertEquals(second.getLives(), snapshot.secondPlayer().get().lives());
        List<Sprite> players = snapshot.sprites().stream().filter(s -> s.kind() == EntityKind.PLAYER).toList();
        assertEquals(2, players.size());
        assertEquals(1, players.stream().filter(Sprite::isSecondPlayer).count());
    }

    @Test
    void onePlayerGameHasNoSecondHud() {
        GameSession solo = GameSession.start(load(), new Random(7));
        assertEquals(1, solo.playerCount());
        assertFalse(solo.snapshot().secondPlayer().isPresent());
        solo.handle(new PlayerCommand(PlayerCommand.SECOND, Command.MOVE_RIGHT)); // ignored, no crash
        solo.tickLogic(0.25);
        assertEquals(new Position(1, 1), solo.player().getPosition());
    }

    @Test
    void playerTwoHasEveryBombActionOfPlayerOne() { // B04 rule 3
        session.handle(new PlayerCommand(PlayerCommand.SECOND, Command.SELECT_PUMPED_BOMB));
        assertEquals(BombType.PUMPED, second.getSelectedBombType());
        assertEquals(BombType.NORMAL, first.getSelectedBombType(), "player 1 keeps its own choice");

        session.handle(new PlayerCommand(PlayerCommand.SECOND, Command.PLACE_BOMB));
        List<Bomb> bombs = world.entitiesOf(Bomb.class);
        assertEquals(1, bombs.size());
        assertEquals(second, bombs.get(0).getOwner());
        assertEquals(second.getPosition(), bombs.get(0).getPosition());

        second.unlockRemote();
        session.handle(new PlayerCommand(PlayerCommand.SECOND, Command.SELECT_REMOTE_BOMB));
        assertEquals(BombType.REMOTE, second.getSelectedBombType());
    }

    @Test
    void playersBlockEachOther() {
        Position firstStart = first.getPosition();
        Direction towardsSecond = towards(firstStart, second.getPosition());
        session.handle(new PlayerCommand(PlayerCommand.FIRST, move(towardsSecond)));
        session.tickLogic(0.25);
        assertEquals(firstStart, first.getPosition(), "player 2 stands there");
        assertNotEquals(first.getPosition(), second.getPosition());
    }

    @Test
    void aPlayerOutOfLivesBlocksNoOne() {
        loseEveryLife(second, session);
        session.tickLogic(0.05);
        Position secondTile = second.getPosition();
        Direction towardsSecond = towards(first.getPosition(), secondTile);
        session.handle(new PlayerCommand(PlayerCommand.FIRST, move(towardsSecond)));
        session.tickLogic(0.25);
        assertEquals(secondTile, first.getPosition());
    }

    @Test
    void aRespawnAvoidsTheOtherPlayer() {
        Position spawn = first.getSpawn();
        second.respawnAt(spawn);                  // player 2 waits on Deeper's spawn
        first.tick(GameConstants.RESPAWN_INVULNERABILITY_SECONDS + 1);
        first.takeDamage(DamageSource.newActivation(DamageType.ENEMY_CONTACT, 0));
        session.tickLogic(0.05);
        assertNotEquals(spawn, first.getPosition());
        assertNotEquals(second.getPosition(), first.getPosition());
    }

    @Test
    void cheatsHelpBothPlayers() {
        Cheat.BIGBOOM.apply(session);
        Cheat.CLICK.apply(session);
        Cheat.DEEPERGOD.apply(session);
        for (Player player : List.of(first, second)) {
            assertEquals(GameConstants.PLAYER_MAX_BLAST_RANGE, player.getBlastRange());
            assertTrue(player.isRemoteUnlocked());
            assertTrue(player.isInvincible());
        }
        Cheat.DEEPERGOD.apply(session);
        assertFalse(first.isInvincible());
        assertFalse(second.isInvincible(), "one code turns god mode off for both");
    }

    @Test
    void aCheatDoesNotBringBackAPlayerOutOfLives() {
        loseEveryLife(second, session);
        session.tickLogic(0.05);
        Cheat.FULLHEART.apply(session);
        assertTrue(second.isOutOfLives());
        assertEquals(GameConstants.PLAYER_MAX_LIVES, first.getLives());
    }

    private static Direction towards(Position from, Position to) {
        for (Direction direction : Direction.values()) {
            if (from.step(direction).equals(to)) {
                return direction;
            }
        }
        throw new AssertionError(to + " is not next to " + from);
    }

    private static Command move(Direction direction) {
        return switch (direction) {
            case UP -> Command.MOVE_UP;
            case DOWN -> Command.MOVE_DOWN;
            case LEFT -> Command.MOVE_LEFT;
            case RIGHT -> Command.MOVE_RIGHT;
        };
    }
}
