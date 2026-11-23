# ARCHITECTURE: Nangor Blast

This plan turns the scope in `doc/PRD.md` into implementation steps. Sections 1 and 2 describe the system in the working tree on 23 November 2026 and mark what is still planned. Section 3 is the ID-based plan that `doc/TODO.md` tracks.

## 1. Technical Stack

| Area | Choice | Notes |
| --- | --- | --- |
| Language | Java 21 | `options.release = 21` in `build.gradle` |
| Build | Gradle Wrapper 9.1.0 and `Makefile` | `./gradlew build` also runs the tests. The Makefile starts the wrapper through `java -jar`, so it works in sh and in cmd |
| Terminal view | Lanterna 3.1.5 | On Windows it opens its own terminal window (D-01) |
| GUI view (bonus B01) | LibGDX 1.14.2 with the LWJGL3 backend | Natives for Windows x64, Linux, and macOS are in the jar. Loaded only with `--gui` |
| Logging | SLF4J 2.0.16 and Logback 1.5.12 | Written to `logs/nangor-blast.log`, never to the screen |
| Tests | JUnit 5 (BOM 5.11.3) | 805 tests pass on JDK 21.0.13 (23 November 2026). None needs a display |
| Package | Fat jar `build/libs/nangor-blast.jar` | Run from the repository root so `config/` is found |
| Repository | GitHub, changes through pull requests | The Milestone 2 release is cut from `main` |

Pending: the GUI has been run only on Windows 11. On macOS it selects LWJGL's `glfw_async`, so it needs no `-XstartOnFirstThread`, but neither macOS nor Linux has been tested.

## 2. System Structure

### Directory layout

```text
src/main/java/com/nangorblast/
  app/            App (entry point, menu flow), MainMenu                   Yubi
  core/           Shared types, interfaces, events, constants, exceptions  Yubi
  engine/         World, GameSession, GameEngine (five threads), GameSnapshot, Hud, Sprite  Yubi
  input/          Command, KeyInput, KeyBindings, InputSource              Yubi
  player/         Player, PlayerController (movement, ice sliding)         Yubi
  bomb/           Bomb, NormalBomb, BombSystem                             Almer
  block/          Block, three block types, BlockFactory                   Almer
  powerup/        PowerUp, PowerUpCollector, PowerUpDropper                Almer
  enemy/          Patrol, Chase, Hatchling, EnemySystem, PathFinder        Leon
    boss/         Boss, Mantis, four attacks                               Leon
  rules/          WinLoseChecker, WinLoseRules                             Leon
  map/            GameMap, Grid, MapSymbol, IceTileRule, SlideSimulator, EntityFactory  Nagita
    loading/      TextMapLoader, MapConfigLoader, MapSetupLoader, validation rules     Nagita
    maker/        Map Maker: MapDraft, AutoMapConfig, CustomMapStore, MapMaker         Nagita
  view/           GameView, GameProgress, BlockLetters, UiText (shared by both views)  Nagita
    cli/          CliGameView, screens, MapPainter, HudPainter, TerminalSession        Nagita
    gui/          LibGDX view: painters, pixel art, sound, animation       Nagita
src/main/resources/logback.xml
src/test/java/    JUnit 5 tests, same package layout, plus testing/ helpers
config/           white_glacier.properties, maps/white_glacier.txt, how-to-play.txt
doc/              Project documents, specification, PDFs, project skills
```

### Packages and state

| Package | State |
| --- | --- |
| `core`, `engine`, `app`, `input`, `player` | Built |
| `bomb` | Partial. Normal Bomb only. No Explosion, Pumped Bomb, or Remote Bomb |
| `block` | Built. Blocks cannot be destroyed until explosions exist |
| `powerup` | Built. Drops wait for `BlockDestroyed`, which explosions will publish |
| `score` | Planned (B-08) |
| `enemy`, `enemy.boss`, `rules` | Built |
| `map`, `map.loading` | Built |
| `map.maker` | Built in the working tree (X-03), waiting for a pull request |
| `view` | Built in the working tree (A-13), waiting for a pull request |
| `view.cli` | Built. The Map Maker screen is in the working tree |
| `view.gui` | Built in the working tree (G-01 to G-05), waiting for a pull request |

### Flow of one run

1. `App` calls `MapSetupLoader.load(config/white_glacier.properties)`. The loader reads the config and the map it names, runs five map rules (`MapSizeRule`, `RequiredTilesRule`, `SpawnCountRule`, `SpawnPlacementRule`, `ReachabilityRule`) and three config rules (`BossArenaRule`, `EnemyConfigRule`, `RemoteDetonatorRule`), then returns an immutable `MapSetup`. On any error the program stops with a message before the terminal opens.
2. Start Game and Restart call `GameSession.start(setup, random)`. An empty `World` is created, then `EntityFactory` fills it with blocks, Power-Ups, five Normal Enemies, Mantis, and the player.
3. `GameEngine` runs five threads. Three of them change the world while holding the `World` lock.
4. After each logic cycle, `GameSession.snapshot()` copies the state into an immutable `GameSnapshot`. The render thread reads it without the lock and hands it to `GameView`.
5. The Map Maker reuses the same view and input. A custom map is played by a second `GameEngine`, so the White Glacier game is never affected.
6. With `--gui`, `App` gives the same menu flow to `GuiLauncher`. Only the `GameView`, `MapMakerView`, and `InputSource` implementations differ.

### Threads

| Thread | Work | World lock |
| --- | --- | --- |
| `nb-input` | Reads keys into a `LinkedBlockingQueue` | No |
| `nb-logic` | Applies keys, timer, player movement, win and lose check, snapshot | Yes |
| `nb-enemy` | Normal Enemies, Hatchlings, Mantis | Yes |
| `nb-bomb-map` | Bomb fuses, and explosions once B-02 lands | Yes |
| `nb-render` | Draws the latest snapshot from an `AtomicReference<GameSnapshot>` | No |

With `--gui` two more threads exist, and neither takes the world lock. `main` belongs to LibGDX: it reads keys, plays sound, and draws the latest `GuiScreen`. `nb-menu` runs the menu flow and waits for each game.

The game world has one `ReentrantLock`, and no thread waits for another lock while holding it, so no lock order can deadlock. The terminal has its own lock in `TerminalSession`, never held together with the world lock. The GUI shares only an `AtomicReference<GuiScreen>`, a concurrent key queue, and volatile flags with the game threads.

### Events on the EventBus

| Event | Published by | Listener |
| --- | --- | --- |
| `EnemyDefeated` | `NormalEnemy.takeDamage` | None yet. Planned: `ScoreService` (B-08) |
| `BossDamaged`, `BossDefeated` | `Boss.takeDamage` | None yet. Planned: `ScoreService` (B-08) |
| `BlockDestroyed` | None yet. Planned: explosions (B-02) | `PowerUpDropper` |
| `BombPlaced`, `BombExploded` | `BombSystem` | None |
| `PlayerDamaged`, `PlayerDied` | `GameSession` | None |
| `PowerUpCollected` | `PowerUpCollector` | None |
| `PlayerReachedExit` | None | None. `WinLoseRules` reads positions directly |

### OOP concepts, patterns, and SOLID

| Requirement | Where |
| --- | --- |
| Inheritance | `core.Entity` is the base of every map object. `Enemy` to `NormalEnemy` to Patrol, Chase, and `Hatchling`, and `Enemy` to `Boss` to `Mantis`. Three block types extend `block.Block`. Exceptions extend `core.GameException` |
| Abstract class and interface | Abstract `Entity`, `Block`, `GameException`. Interfaces `Tickable`, `Damageable`, `WorldView`, `GameView`, `InputSource`, `TerrainRule`, `ValidationRule`, `MapMakerView` |
| Polymorphism | `kind()`, `tick(dt)`, `takeDamage(...)`, and `Block.isDestroyedBy(BombType)` are called without knowing the concrete type |
| Generics | `EventBus.subscribe(Class<E>, Consumer<? super E>)`, `WorldView.entitiesOf(Class<T>)`, `EntityFactory<B, E, U>`, `ValidationRule<T>`, `RuleSet<T>`, `Grid<T>` |
| Exceptions | Checked `InvalidMapException`, `ConfigException`, and `InvalidInputException` for a broken map or config and an invalid menu key |
| Collections | `List`, `Set`, `Map`, `ConcurrentHashMap`, `CopyOnWriteArrayList`, `LinkedBlockingQueue` |
| Concurrency | Five named threads, one `ReentrantLock` for the world, an immutable `GameSnapshot` handed over through `AtomicReference`, `AtomicLong` attack IDs in `DamageSource`, `synchronized` terminal access in `TerminalSession` |
| Observer | `EventBus` and `GameEvent`. `PowerUpDropper` listens for `BlockDestroyed` |
| Command | `KeyBindings` turns keys into `input.Command`, queued from the input thread to the logic thread |
| MVC | Model (`World`, `GameSession`) is separate from `GameView`. The engine knows only interfaces, so the CLI and the GUI are two views of one model |
| State | `Boss.Stage`, `ChaseEnemy.Mode`, and the PLAYING, PAUSED, WIN, LOSE flow in `GameEngine` |
| Factory | `BlockFactory`, and `EntityFactory`, which builds entities from the map without depending on other packages |
| Strategy | `MovementStrategy` (`PatrolMovement`, `ChaseMovement`), each Mantis attack as a `BossAttack`, each map rule as a `ValidationRule`, and each CLI screen as a `CliScreen` |
| Template Method | `Bomb.tick` (fuse, then explosion), `NormalEnemy.tick` with `currentMovement()`, and the fixed attack cycle in `Boss.tick` |
| Single Responsibility | `Player` holds state, `PlayerController` moves it, `World` stores the world, `GameSession` runs one game's rules, `GameEngine` runs the threads |
| Open/Closed | New entity kinds and events need no change to `core`. A new map rule is a new `ValidationRule` |
| Interface Segregation | Read-only `WorldView` is separate from read-write `WorldMutator` |
| Dependency Inversion | The engine depends on `GameView` and `WorldView`. `EntityFactory` takes constructor functions, so `map` does not depend on `block` or `enemy` |

### GUI design (B01)

The GUI is a second `GameView` and `MapMakerView`. Game threads only put an immutable `GuiScreen` into an `AtomicReference`, and the LibGDX thread draws the latest one. Painters draw through the `GuiCanvas` interface, so tests use a recording canvas and need no OpenGL.

```text
game and menu threads                          LibGDX thread (main)
GameView, MapMakerView -> GdxGameView --GuiScreen--> GdxApp -> Cues ----------> GdxSounds
                                                           +-> Animation
                                                           +-> ScreenPainter -> GuiCanvas (GdxCanvas)
InputSource <-------------- key queue --------------- GdxInputSource (+ HeldMoveRepeater)
```

| Class | Responsibility |
| --- | --- |
| `GuiLauncher` | Opens the window on `main`, runs the menu flow on `nb-menu`, and ends both together. `nb-exit` closes the window first when the process is stopped |
| `GdxApp` | One frame: take the latest screen, find what changed, play sound, repeat a held key, paint |
| `GdxGameView` | `GameView` and `MapMakerView`. Only stores the screen to show |
| `GuiScreen` | The immutable screen: Blank, Menu, HowToPlay, Game, Pause, GameOver, or Maker |
| `GdxInputSource` | Turns LibGDX keys into `KeyInput`. Drops the operating system's repeats. Sends `?` for a character the font lacks. Keeps M and F11 for the window |
| `HeldMoveRepeater` | Sends a held move key again: after 0.17 s every 1/30 s in the game, after 0.3 s every 0.1 s in the Map Maker. After a turn tap it waits until 0.27 s from that press. Enter and Esc end it |
| `ScreenPainter` and one painter per screen | Draw one screen through `GuiCanvas`, with numbers from `GuiLayout` |
| `SpriteChooser`, `HudPanel`, `Panels` | Choose the picture for an entity, draw the HUD, and shared boxes and text |
| `SpriteArt`, `AvatarArt` | 16 x 16 sprites and 32 x 32 portraits written as text |
| `Step`, `Cues`, `Cue` | Compare two screens and name what happened, with no engine change. Where a snapshot says too little, the guess is marked `shortcut` in the code |
| `Animation` | Glide between tiles, facing, and short effects. Its clock ignores frames of the pause screen |
| `Sfx`, `SfxSynth` | 26 sound recipes and the small synthesiser that turns one into a WAV in memory |
| `GdxCanvas`, `GdxSounds` | The LibGDX drawing (one atlas, `FitViewport`) and sound output |
| `Tint`, `GuiPalette` | Colour roles and their sixteen VGA values |

Only `GdxCanvas`, `GdxSounds`, `GdxApp`, and `GuiLauncher` need a window. They are checked by running the game and `./gradlew guiPreview`, which writes every screen at three sizes, the art, and the sounds to `build/gui-preview/`.

### Team decisions recorded in the code

| Code | Decision | Location |
| --- | --- | --- |
| D-01 | On Windows the game opens a Lanterna terminal window | `view/cli/TerminalSession` |
| D-06 | Every timer advances through `Tickable.tick(dt)`, not wall-clock time, so pause freezes everything | `core/Tickable` |
| D-07 | Logic tick 50 ms, render tick 60 ms | `core/GameConstants` |
| D-08 | Base player speed 5 tiles per second | `core/GameConstants` |
| D-09 | Normal Enemy 2.5, Hatchling 3.0, and Mantis 2.0 tiles per second | `core/GameConstants` |
| D-10 | Chase detection is Manhattan distance 3, and walls do not block it | `enemy/ChaseEnemy` |
| D-11 | Pathfinding uses BFS | `enemy/PathFinder` |
| D-12 | Three Patrol Enemies and two Chase Enemies | `config/white_glacier.properties` |
| D-13 | Bombs are drawn `o`, `O`, and `@` | `view/cli/TileLooks` |
| D-14 | Draw order inside one tile | `view/cli/MapPainter`, `view/gui/GamePainter` |
| D-16 | Restart creates a new `Player` and `World` | `player/Player`, `engine/GameSession` |
| D-18 | `Random` is injected so tests can use a seed | `enemy/boss/Mantis` |
| D-19 | Key layout. The key line on screen is looked up from it | `input/KeyBindings`, `view/UiText` |
| A-03 | Only Enter and Esc close the end screen | `engine/GameEngine` |
| D-23 | An ice slide stops when the next tile is blocked or on normal ground | `player/PlayerController` |
| D-L1 | Mantis stays dormant until the player enters its arena | `enemy/boss/Boss` |
| D-L2 | Spiderling is used only while fewer Hatchlings are alive than one summon creates | `enemy/boss/Spiderling` |

The open specification questions (Q2, Q3, Q5, Q6, Q7, Q8, Q11) are listed in `doc/PRD.md` section 7.

## 3. Implementation Plan

Steps are in dependency order. IDs starting with B, C, E, M, G, and X come from the team's task division. IDs starting with A were added for steps without a team ID.

### 3.1 Critical path for required features

| ID | Step | Owner | Depends on | Completion criteria |
| --- | --- | --- | --- | --- |
| B-02 | Explosion spread and damage (F03) | Almer | B-01, B-03 | An explosion covers the centre and four directions up to its range for 0.5 seconds and stops at blocks as F03.2 states. One explosion uses one `DamageSource`, takes one life from a player, defeats Normal Enemies, and hurts the boss only while vulnerable. A destroyed block publishes `BlockDestroyed`. Tests cover each rule |
| A-01 | Explosion tiles reach the views | Yubi, Almer | B-02 | `GameSnapshot.explosionTiles` holds the active explosion tiles, and the CLI shows them as `***` while they last |
| B-04 | Pumped Bomb and type selection (F02.2.2) | Almer | B-02 | Key E selects Pumped. Fuse 4.5 seconds, range `blastRange` + 2 capped at 7, destroys Reinforced Blocks, 2 damage to a vulnerable boss, uses one capacity |
| B-05 | Remote Bomb and detonate (F02.2.3) | Almer, Yubi | B-02 | Placeable only after the Remote Detonator is collected. No timer. Key Q explodes all of the player's active Remote Bombs and does nothing when there are none. 1 damage to a vulnerable boss. `GameSession.handle(DETONATE)` is wired |
| B-06 | Limited chain reaction (F02.3, F03.2) | Almer | B-02 | A bomb hit by an explosion explodes at once. Each bomb makes one explosion. A test with three bombs in a row finishes without an endless loop |
| B-08 | Score (F08) | Almer, Yubi | B-02 | Normal Enemy 100, Mantis 500. On WIN add 100 per life and 10 per remaining second. The HUD and end screen show `GameSession.score()`. Restart sets it to 0 |
| A-02 | Combat integration test | Leon, Almer | B-02, B-04 | With real explosions: Normal Enemies die, Mantis is hurt only while vulnerable (1 damage, or 2 for Pumped), Power-Ups drop from blocks and can be collected, and the Remote Detonator drops from block (8,1) |
| A-03 | End screen survives held keys | Yubi | None | When a run ends while a move key is held, the WIN or LOSE screen stays until the player presses Enter or Esc. A test in `GameEngineTest` sends repeated keys |
| A-04 | Full play test | All | B-02 to B-08 | Tried and recorded: a win under 300 seconds, a loss by lives, a loss by time, pause and resume, restart, back to menu, and a rejected broken map |
| A-05 | Confirm answers to specification questions | Yubi | None | Every item in `doc/PRD.md` section 7 has an answer from the assistant or the QnA sheet, and the related constants and tests match it |
| A-17 | Review the fixes in built features | Yubi, Leon | None | Each owner has read the fix and its regression test for their findings in `doc/TODO.md`, and has accepted or replaced it |

### 3.2 Nagita's steps

| ID | Step | Owner | Depends on | Completion criteria |
| --- | --- | --- | --- | --- |
| A-14 | Audit test logic in `map`, `map.loading`, `view.cli` | Nagita | None | Each confirmed finding is fixed or recorded, and all tests pass |
| A-13 | Shared view code | Nagita | None | `GameProgress`, `BlockLetters`, and shared text (`UiText`) are in package `view` and used by the CLI. Existing CLI tests still pass |
| X-03.1 | Map Maker model and generated config | Nagita | None | `MapDraft` can be filled, edited, and turned into a `LoadedMap`. `AutoMapConfig` for the White Glacier layout produces the arena (5,6) to (12,8) and passes `MapSetupValidator` |
| X-03.2 | Map Maker save and load | Nagita | X-03.1 | Five slots in `config/custom/`. A saved map loads back identical. A broken file is rejected with a message, not a crash |
| X-03.3 | Map Maker editor controller | Nagita | X-03.1, X-03.2 | Arrows move the cursor, legend symbols place tiles, Enter opens the menu. Validation problems are recomputed on every change. An invalid map cannot be played. Unsaved changes are confirmed before they are dropped |
| X-03.4 | Map Maker CLI screen and main menu | Nagita, Yubi | X-03.3 | The main menu has a Map Maker option. The editor fits an 80 x 24 terminal. A custom map can be played and the player returns to the editor |
| G-01 | GUI foundation | Nagita, Yubi | A-13 | `--gui` opens a LibGDX window. Menu, game, pause, and end screens switch correctly through `GameView` and `InputSource`. Without `--gui`, no LibGDX class is loaded |
| G-02 | GUI map and sprites | Nagita | G-01 | Ground, blocks, characters, bombs, Power-Ups, explosions, and warnings are drawn from `GameSnapshot` in D-14 order. Every sprite is 16 x 16 and uses only the `doc/DESIGN.md` palette |
| G-03 | GUI HUD and every screen | Nagita | G-02 | Lives, score, time, bomb type, capacity, range, Remote status, Mantis status, remaining enemies, and exit status show. Menu, How to Play, pause, end screen, and Map Maker are available. `./gradlew build` compiles the GUI tests again |
| G-04 | GUI held keys, window scaling, preview | Nagita | G-03 | Holding a move key keeps the player walking. Content stays whole from 800 x 600 to 1920 x 1080. Preview screenshots of every screen have been checked |
| G-05 | GUI art, animation, and sound | Nagita | G-03 | Every picture and sound is written in code. Sound and animation come only from comparing screens. The game works with the sound off or without an audio device |
| M-06 | README and How to Play | Nagita | X-03.4, G-04 | Feature table, keys, how to run the GUI, and how to use the Map Maker match the code |
| A-16 | On-screen key list comes from `KeyBindings` | Nagita | None | The key text in `UiText` is no longer written by hand. A test checks every command. (C-03 stays the team's ID of the CLI renderer.) |

### 3.3 Other members' bonuses

| ID | Step | Owner | Depends on | Completion criteria |
| --- | --- | --- | --- | --- |
| X-01 | Explain up to five design patterns (B05) | Yubi | None | Each pattern has its purpose, the reason for choosing it, and the classes that apply it, written in the booklet |
| X-02 | Bomb Kick (B02) | Almer | B-02 | A kicked bomb moves until blocked and still follows its fuse and the explosion rules |
| X-04 | Local Multiplayer (B04) | Almer, Yubi | B-08 | Two players with separate keys, shared score and timer, WIN and LOSE rules as B04 states |
| X-05 | Creativity (BXX) | Leon | None | The feature has a clear gameplay benefit and is explained in the booklet |

### 3.4 Milestone 2 submission

| ID | Step | Owner | Depends on | Completion criteria |
| --- | --- | --- | --- | --- |
| A-06 | Document folder matches the specification | Nagita | None | The repository has one document folder named `doc` holding the PDFs |
| A-07 | Booklet | Nagita, all | A-04, A-09 | A5 PDF of at most 15 pages with a cover (group name and number, member names and NIMs), user manual and gameplay, roles and task division, final class diagram, design patterns, and the development story with the first design and the changes made |
| A-08 | Activity log | Nagita, all | None | One PDF with a Waktu, Kegiatan, and Hasil table for each member |
| A-09 | Final class diagram | Nagita, all | B-02 to B-08 | The diagram shows the classes in `main` at release time |
| A-10 | Final README | Nagita, Yubi | A-04 | Every feature status is correct, and the compile and run steps have been retried |
| A-11 | Assistance 2 | Yubi, all | A-05 | Held by 3 December 2026, 20.10 WIB. The assistant is contacted at least 24 hours earlier. Each attending member fills in the form within 1 hour, with proof of attendance |
| A-12 | Release and public repository | Yubi | A-07, A-08, A-10 | A GitHub release before 4 December 2026, 20.10 WIB, with the source code, booklet, and activity log. The repository is public |
| A-15 | Follow up audit findings in other packages | Package owner | A-14 | Each finding recorded in `doc/TODO.md` has been fixed or rejected with a reason by its owner |
