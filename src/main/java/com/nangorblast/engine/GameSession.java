package com.nangorblast.engine;

import com.nangorblast.block.Block;
import com.nangorblast.block.BlockFactory;
import com.nangorblast.block.DestructibleBlock;
import com.nangorblast.block.IndestructibleBlock;
import com.nangorblast.block.ReinforcedBlock;
import com.nangorblast.bomb.Bomb;
import com.nangorblast.bomb.BombSystem;
import com.nangorblast.core.BlockType;
import com.nangorblast.core.BombType;
import com.nangorblast.core.DamageSource;
import com.nangorblast.core.Direction;
import com.nangorblast.core.Entity;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.EventBus;
import com.nangorblast.core.GameEvent;
import com.nangorblast.core.GameState;
import com.nangorblast.core.Position;
import com.nangorblast.enemy.ChaseEnemy;
import com.nangorblast.enemy.Enemy;
import com.nangorblast.enemy.EnemyStats;
import com.nangorblast.enemy.EnemySystem;
import com.nangorblast.enemy.Hatchling;
import com.nangorblast.enemy.NormalEnemies;
import com.nangorblast.enemy.boss.Boss;
import com.nangorblast.enemy.boss.Mantis;
import com.nangorblast.input.Command;
import com.nangorblast.input.KeyInput;
import com.nangorblast.input.PlayerCommand;
import com.nangorblast.map.EntityFactory;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.IceTileRule;
import com.nangorblast.map.MapSetup;
import com.nangorblast.map.TileType;
import com.nangorblast.player.Player;
import com.nangorblast.player.PlayerController;
import com.nangorblast.powerup.PowerUp;
import com.nangorblast.powerup.PowerUpCollector;
import com.nangorblast.powerup.PowerUpDropper;
import com.nangorblast.rules.CheatConsole;
import com.nangorblast.rules.CheatTarget;
import com.nangorblast.rules.Difficulty;
import com.nangorblast.rules.WinLoseChecker;
import com.nangorblast.rules.WinLoseRules;
import com.nangorblast.score.ScoreService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import java.util.Random;
import java.util.Set;

/**
 * One play-through: the {@link World} plus every system that changes it (C-09, F00.2).
 *
 * <p>Built in two stages ({@link #start}): first an empty World with a new {@link EventBus}, then the
 * entities from Nagita's {@link EntityFactory}, because enemies and Mantis need the world when they are
 * created. A restart builds a brand-new session, so listeners of the old one (for example the old
 * {@link PowerUpDropper}) are never called again (F00.4).
 *
 * <p><b>Threading contract.</b> Every public method except {@link #world()} must be called while holding
 * {@code world().lock()}. The engine's logic, enemy and bomb/map threads each lock, call one tick method,
 * and unlock. The render thread only uses the {@link GameSnapshot} returned by {@link #snapshot()}.
 *
 * <p><b>One door for player damage (C-06).</b> Enemy contact (Leon) and explosions (Almer) only call
 * {@link Player#takeDamage}. After every system tick, still under the same lock, this class takes the
 * pending hit and either respawns the player and publishes {@link GameEvent.PlayerDamaged}, or publishes
 * {@link GameEvent.PlayerDied}. One lost life therefore gives exactly one respawn and one event.
 *
 * <p><b>Local Multiplayer (B04).</b> A co-op game has two players on the same map, each with its own
 * {@link PlayerController}, lives, bombs and power-ups. Score and timer are shared. A player with no lives
 * left stops moving and is no longer drawn; the game is lost when every player is out of lives (F09.4,
 * B04 rule 7). With one player everything works exactly as before.
 */
public final class GameSession implements CheatTarget {

    private static final Logger log = LoggerFactory.getLogger(GameSession.class);

    private final World world;
    private final List<Player> players;               // index 0 is Deeper, index 1 the co-op partner (B04)
    private final List<PlayerController> controllers; // same order as players
    private final PowerUpCollector collector;
    private final EnemySystem enemies;
    private final BombSystem bombs;
    private final WinLoseChecker rules;
    private final CheatConsole cheats;
    private final Difficulty difficulty;
    private final char[][] terrain;
    @SuppressWarnings("unused") // kept so the session visibly owns its subscribed dropper (one per world)
    private final PowerUpDropper dropper;
    private final ScoreService scoring;

    private GameSession(World world, List<Player> players, Random random, Difficulty difficulty) {
        this.world = world;
        this.players = List.copyOf(players);
        this.difficulty = difficulty;
        this.cheats = new CheatConsole(this);
        this.enemies = new EnemySystem(world);
        this.bombs = new BombSystem(world);
        this.scoring = new ScoreService(world.events());
        this.rules = new WinLoseRules(world.map().exit());
        this.terrain = world.map().terrainSymbols();
        this.dropper = new PowerUpDropper(world, random);
        this.collector = new PowerUpCollector(world);
        IceTileRule ice = new IceTileRule(world.map());
        this.controllers = this.players.stream()
                .map(each -> new PlayerController(world, each, ice, collector::collectAt, bombs::tryKick,
                        tile -> otherPlayerAt(tile, each)))
                .toList();
    }

    /** Builds a fresh session from a loaded and validated map setup, on the spec's level (HARD). */
    public static GameSession start(MapSetup setup, Random random) {
        return start(setup, random, Difficulty.HARD);
    }

    /**
     * Builds a fresh session on the chosen level (X-05): the level decides the Normal Enemies, how tough
     * Mantis is and whether it calls Hatchlings, and Deeper's starting lives. Restart reuses the level.
     */
    public static GameSession start(MapSetup setup, Random random, Difficulty difficulty) {
        return start(setup, random, difficulty, 1);
    }

    /**
     * Builds a fresh session for one or two players (B04 Local Multiplayer). The second player starts on
     * the free tile nearest to Deeper's spawn and respawns there.
     *
     * @param playerCount 1 for a normal game, 2 for co-op
     */
    public static GameSession start(MapSetup setup, Random random, Difficulty difficulty, int playerCount) {
        if (playerCount < 1 || playerCount > 2) {
            throw new IllegalArgumentException("A game has 1 or 2 players, not " + playerCount);
        }
        Objects.requireNonNull(setup, "setup");
        Objects.requireNonNull(random, "random");
        Objects.requireNonNull(difficulty, "difficulty");
        EnemyStats enemyStats = difficulty.normalEnemies().orElse(EnemyStats.STANDARD);
        GameMap map = setup.gameMap();
        World world = new World(map, new EventBus());               // stage 1: empty world
        world.lock().lock();
        try {
            BlockFactory blockFactory = new BlockFactory();
            EntityFactory<Block, Enemy, PowerUp> factory = new EntityFactory<>(
                    blockFactory::create,
                    enemySetup -> NormalEnemies.create(enemySetup, enemyStats, world),
                    (spawn, arena) -> new Mantis(spawn, arena, random, world, difficulty.boss()),
                    PowerUp::new);
            factory.createBlocks(setup).forEach(world::add);          // stage 2: fill it
            factory.createPowerUps(setup).forEach(world::add);
            if (difficulty.normalEnemies().isPresent()) {
                factory.createNormalEnemies(setup).forEach(world::add);
            }
            world.add(factory.createBoss(setup));
            List<Player> players = new ArrayList<>();
            players.add(new Player(map.playerSpawn(), difficulty.startLives()));
            if (playerCount == 2) {
                players.add(new Player(secondSpawn(world, map.playerSpawn()), difficulty.startLives()));
            }
            players.forEach(world::add);
            GameSession session = new GameSession(world, players, random, difficulty);
            log.info("New {} game for {} player(s): {} entities, {} s on the clock", difficulty, playerCount,
                    world.activeEntities().size(), world.remainingSeconds());
            return session;
        } finally {
            world.lock().unlock();
        }
    }

    /** Safe to call without the lock: the reference never changes. */
    @Override
    public World world() {
        return world;
    }

    /** Deeper, the first player. The cheat codes (X-05) work on this player. */
    @Override
    public Player player() {
        return players.get(0);
    }

    /** Every player, Deeper first (B04). */
    public List<Player> players() {
        return players;
    }

    /** The players a cheat helps (X-05 with B04): every player who still has lives. */
    @Override
    public List<Player> playersInGame() {
        return players.stream().filter(each -> !each.isOutOfLives()).toList();
    }

    /** 1 for a normal game, 2 for co-op (B04). Safe to call without the lock: it never changes. */
    public int playerCount() {
        return players.size();
    }

    public Difficulty difficulty() {
        return difficulty;
    }

    /** The cheat box of this game (X-05). */
    public CheatConsole cheats() {
        return cheats;
    }

    /** The NANGOR cheat: more time, never past the full game length. */
    @Override
    public void addSeconds(int seconds) {
        world.addSeconds(seconds);
    }

    /**
     * Gives a key typed while PLAYING to the cheat box first (X-05): '/' opens it, and while it is open
     * every key belongs to it.
     *
     * @return true if the box took the key, so it must not become a game command
     */
    public boolean handleCheatKey(KeyInput key) {
        return world.state() == GameState.PLAYING && cheats.accept(key);
    }

    /** While the cheat box is open the game holds still, as in a pause, but without the pause menu. */
    private boolean running() {
        return world.state() == GameState.PLAYING && !cheats.isOpen();
    }

    /** Applies one command of the first player (logic thread). PAUSE is handled by the engine, not here. */
    public void handle(Command command) {
        handle(PlayerCommand.first(command));
    }

    /**
     * Applies one command of the player who gave it (logic thread, B04). A command of a player who is not in
     * this game, or who has no lives left, is ignored.
     */
    public void handle(PlayerCommand playerCommand) {
        if (world.state() != GameState.PLAYING || playerCommand.player() >= players.size()) {
            return;
        }
        Player player = players.get(playerCommand.player());
        PlayerController controller = controllers.get(playerCommand.player());
        if (player.isOutOfLives()) {
            return;
        }
        switch (playerCommand.command()) {
            case MOVE_UP -> controller.requestMove(Direction.UP);
            case MOVE_DOWN -> controller.requestMove(Direction.DOWN);
            case MOVE_LEFT -> controller.requestMove(Direction.LEFT);
            case MOVE_RIGHT -> controller.requestMove(Direction.RIGHT);
            case PLACE_BOMB -> bombs.placeBomb(player);
            case SELECT_NORMAL_BOMB -> player.selectBombType(BombType.NORMAL);
            case SELECT_PUMPED_BOMB -> player.selectBombType(BombType.PUMPED);
            case SELECT_REMOTE_BOMB -> player.selectBombType(BombType.REMOTE);
            case DETONATE -> bombs.detonateRemoteBombs(player);
            case PAUSE -> { }
        }
    }

    /** Logic thread: timer, invulnerability, movement, then the game-over check (F09.3, F09.4). */
    public void tickLogic(double deltaSeconds) {
        if (!running()) {
            return;
        }
        cheats.tick(deltaSeconds);
        world.countDown(deltaSeconds);
        players.forEach(each -> each.tick(deltaSeconds));
        controllers.forEach(each -> each.tick(deltaSeconds));
        resolvePlayerHits();
        rules.check(world).ifPresent(result -> {
            if (result == GameState.WIN && !cheats.wasUsed()) { // X-05: a cheated run earns no bonus
                scoring.awardWinBonus(livesLeft(), world.remainingSeconds());
            }
            world.setState(result);
            log.info("Game over: {} with {} s left, score {}", result, world.remainingSeconds(), scoring.score());
        });
    }

    /** Enemy thread: Normal Enemies, Hatchlings and Mantis (Leon's {@link EnemySystem}). */
    public void tickEnemies(double deltaSeconds) {
        if (!running()) {
            return;
        }
        enemies.tick(deltaSeconds);
        resolvePlayerHits();
    }

    /** Bomb/map thread: bomb fuses and explosions (Almer's {@link BombSystem}). */
    public void tickBombsAndMap(double deltaSeconds) {
        if (!running()) {
            return;
        }
        bombs.tick(deltaSeconds);
        resolvePlayerHits();
    }

    public void pause() {
        if (world.state() == GameState.PLAYING && !allOutOfLives()) { // LOSE is due next tick, don't hold it back
            world.setState(GameState.PAUSED);
        }
    }

    public void resume() {
        if (world.state() == GameState.PAUSED) {
            world.setState(GameState.PLAYING);
        }
    }

    /** Score so far. Points arrive with Almer's ScoreService (B-08); until then this stays 0. */
    public int score() {
        return scoring.score();
    }

    /** Copies everything the view needs into an immutable snapshot (read by the render thread). */
    public GameSnapshot snapshot() {
        List<Sprite> sprites = new ArrayList<>();
        for (Entity entity : world.activeEntities()) {
            spriteOf(entity).ifPresent(sprites::add);
        }
        int bossHealth = world.entitiesOf(Boss.class).stream().mapToInt(Boss::getHealth).sum();
        Hud hud = hudOf(players.get(0), bossHealth);
        Optional<Hud> secondPlayer = players.size() > 1 ? Optional.of(hudOf(players.get(1), bossHealth)) : Optional.empty();
        CheatStatus cheat = new CheatStatus(cheats.isOpen(), cheats.typed(),
                cheats.message().map(CheatConsole.Message::text),
                cheats.message().map(CheatConsole.Message::accepted).orElse(false), cheats.wasUsed());
        return new GameSnapshot(terrain, sprites, bombs.explosionTiles(), enemies.warningTiles(), hud, world.state(),
                cheat, secondPlayer);
    }

    private Hud hudOf(Player player, int bossHealth) {
        return new Hud(Math.max(0, player.getLives()), scoring.score(), world.remainingSeconds(),
                player.getSelectedBombType(), player.getBombCapacity(), player.getBlastRange(),
                player.isRemoteUnlocked(), difficulty.label(), bossHealth, difficulty.boss().maxHealth());
    }

    /** Lives of every player together, for the win bonus (F08); the score is shared in co-op (B04 rule 5). */
    private int livesLeft() {
        return players.stream().mapToInt(each -> Math.max(0, each.getLives())).sum();
    }

    private boolean allOutOfLives() {
        return players.stream().allMatch(Player::isOutOfLives);
    }

    private void resolvePlayerHits() {
        for (int index = 0; index < players.size(); index++) {
            resolveHit(players.get(index), controllers.get(index));
        }
    }

    private void resolveHit(Player player, PlayerController controller) {
        Optional<DamageSource> hit = player.consumePendingHit();
        if (hit.isEmpty()) {
            return;
        }
        if (player.isOutOfLives()) {
            log.info("Player lost the last life");
            world.events().publish(new GameEvent.PlayerDied(player));
            return;
        }
        Position respawn = respawnTile(player);
        player.respawnAt(respawn);
        controller.reset();
        log.info("Player hit by {}, {} lives left, respawn at {}", hit.get().type(), player.getLives(), respawn);
        world.events().publish(new GameEvent.PlayerDamaged(player, hit.get(), player.getLives()));
        collector.collectAt(player); // F06.3.1: a respawn enters that tile too, and a Heart heals after the hit
    }

    /** The spawn tile, or the nearest free walkable tile if an enemy or bomb is standing there (F01.2.2). */
    private Position respawnTile(Player player) {
        Position spawn = player.getSpawn();
        Queue<Position> queue = new ArrayDeque<>(List.of(spawn));
        Set<Position> seen = new HashSet<>(List.of(spawn));
        while (!queue.isEmpty()) {
            Position at = queue.remove();
            if (world.isWalkableFor(at, EntityKind.PLAYER) && !otherPlayerAt(at, player)) {
                return at;
            }
            for (Direction direction : Direction.values()) {
                Position next = at.step(direction);
                if (world.isInside(next) && world.map().tileAt(next).isWalkable() && seen.add(next)) {
                    queue.add(next);
                }
            }
        }
        return spawn;
    }

    /** True when a player other than {@code mover} and still in the game stands on {@code tile} (B04). */
    private boolean otherPlayerAt(Position tile, Player mover) {
        return players.stream().anyMatch(other -> other != mover && !other.isOutOfLives()
                && other.getPosition().equals(tile));
    }

    /**
     * The second player's start (B04): the walkable tile nearest to Deeper's spawn that is empty, so it is
     * not a block, an enemy or a power-up. Called while the world is being filled, under the lock.
     */
    private static Position secondSpawn(World world, Position firstSpawn) {
        Queue<Position> queue = new ArrayDeque<>(List.of(firstSpawn));
        Set<Position> seen = new HashSet<>(List.of(firstSpawn));
        while (!queue.isEmpty()) {
            Position at = queue.remove();
            if (!at.equals(firstSpawn) && world.isWalkableFor(at, EntityKind.PLAYER) && world.entitiesAt(at).isEmpty()) {
                return at;
            }
            for (Direction direction : Direction.values()) {
                Position next = at.step(direction);
                if (world.isInside(next) && world.map().tileAt(next).isWalkable() && seen.add(next)) {
                    queue.add(next);
                }
            }
        }
        return firstSpawn; // a map with no free tile at all: both players share the spawn
    }

    private Optional<Sprite> spriteOf(Entity entity) {
        return switch (entity) {
            case Player p when players.size() > 1 && p.isOutOfLives() -> Optional.empty(); // out of a co-op game
            case Player p -> Optional.of(new Sprite(EntityKind.PLAYER, p.getPosition(), playerVariant(p)));
            case Hatchling h -> Optional.of(new Sprite(EntityKind.NORMAL_ENEMY, h.getPosition(), Sprite.HATCHLING));
            case ChaseEnemy c -> Optional.of(new Sprite(EntityKind.NORMAL_ENEMY, c.getPosition(),
                    c.getMode() == ChaseEnemy.Mode.CHASE ? Sprite.CHASE : ""));
            case Boss b -> Optional.of(new Sprite(EntityKind.BOSS, b.getPosition(),
                    b.isVulnerable() ? Sprite.VULNERABLE : ""));
            case Bomb b -> Optional.of(new Sprite(EntityKind.BOMB, b.getPosition(), b.type().name()));
            case PowerUp u -> Optional.of(new Sprite(EntityKind.POWER_UP, u.getPosition(), u.type().name()));
            case IndestructibleBlock b when world.map().tileAt(b.getPosition()) == TileType.WALL ->
                    Optional.empty(); // the terrain already draws '#'
            case IndestructibleBlock b -> Optional.of(blockSprite(b, BlockType.INDESTRUCTIBLE));
            case ReinforcedBlock b -> Optional.of(blockSprite(b, BlockType.REINFORCED));
            case DestructibleBlock b -> Optional.of(blockSprite(b, BlockType.DESTRUCTIBLE));
            default -> Optional.of(new Sprite(entity.kind(), entity.getPosition(), ""));
        };
    }

    private String playerVariant(Player player) {
        boolean second = players.indexOf(player) == PlayerCommand.SECOND;
        if (player.isInvulnerable()) {
            return second ? Sprite.SECOND_PLAYER_INVULNERABLE : Sprite.INVULNERABLE;
        }
        return second ? Sprite.SECOND_PLAYER : "";
    }

    private static Sprite blockSprite(Block block, BlockType type) {
        return new Sprite(EntityKind.BLOCK, block.getPosition(), type.name());
    }
}
