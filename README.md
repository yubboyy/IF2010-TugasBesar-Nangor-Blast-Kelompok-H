# Nangor Blast

A bomb-and-maze game in Java where one player guides Deeper through White Glacier, defeats five Normal Enemies and the boss Mantis, and reaches the exit within 300 seconds. It runs in a terminal, or in a window with pixel art and sound (bonus B01). Built by group K2-H for the IF2010 Object-Oriented Programming course (2026).

| Item | Value |
| --- | --- |
| Group | K2-H |
| Map | Type D, White Glacier (boss Mantis, Ice Tile mechanic) |
| Language | Java 21 |
| Build | Gradle (through the Gradle Wrapper) and `Makefile` |
| Specification | `doc/IF2010_Spesifikasi_Tugas_Besar.md`, version 1.2 |

## Problem Solved

The IF2010 assignment asks for a Bomberman game that runs in a terminal and shows the seven required OOP concepts (inheritance, abstract class or interface, polymorphism, generics, exceptions, collections, concurrency), at least two design patterns, and at least three SOLID principles. Nangor Blast meets that with one White Glacier level where ice makes Deeper slide until normal ground or an obstacle, and with a five-thread game loop that keeps input, enemies, bombs, and drawing running at the same time.

## Key Features

- Main menu with Start Game, How to Play, Map Maker, and Exit.
- The White Glacier map loads from `config/` and is validated before play. A broken map stops the game with a message.
- Deeper moves in real time and slides on Ice Tiles.
- Five Normal Enemies patrol or chase, and Mantis attacks in two phases with warnings on the targeted tiles.
- Normal Bombs, Power-Ups, lives with respawn, pause, restart, and win or lose screens.
- Map Maker: edit a map with live validation, save it to one of five slots, load it, and play it, in the terminal or in the window.
- Window mode (`--gui`): every screen with original pixel art, portraits of Deeper and Mantis, small animations, and 26 synthesised sound effects.

## Screenshot or Demo

No screenshot is committed yet. `./gradlew guiPreview` renders every window screen, the art, and the sounds into `build/gui-preview/`.

## Tech Stack and Rationale

- **Java 21** because the specification requires Java.
- **Gradle** through the wrapper, for build and packaging. The specification recommends Gradle or Maven.
- **Lanterna 3.1.5** for real-time keyboard input and the terminal screen. The specification names JLine or Lanterna.
- **SLF4J and Logback** for structured logging to `logs/nangor-blast.log`. The specification recommends SLF4J.
- **JUnit 5** for unit tests.
- **LibGDX 1.14.2** for the GUI bonus (B01), loaded only with `--gui`. It gives a frame loop, a sprite batch, key press and release events (needed for holding a move key), and sound in one library. Pending: Nagita confirms this reason.

## Installation and Setup

### Requirements

| Software | Version | Notes |
| --- | --- | --- |
| JDK | 21 or newer | Check with `java -version`. Make uses `JAVA_HOME` when it is set, otherwise `java` on the PATH |
| Gradle | None | Not needed. The repository has the Gradle Wrapper (`gradlew`), which downloads Gradle 9.1.0 |
| GNU Make | Any | Optional. Git Bash does not include it. On Windows, MinGW-w64 provides it as `mingw32-make`, which works from Git Bash, PowerShell, and cmd. Without it, use the Gradle commands |
| Terminal | At least 80 x 24 | A Linux or macOS terminal, or PowerShell or cmd on Windows. Do not run it from an IDE output panel |

The first build downloads the libraries, so it needs an internet connection.

### Compile

Run every command from the repository root (the folder that holds `Makefile`).

```bash
make compile   # compile the Java sources
make build     # compile and create build/libs/nangor-blast.jar
make test      # run the unit tests
make clean     # delete build/ and logs/
```

Without Make:

```bash
./gradlew build          # Linux, macOS, Git Bash
.\gradlew.bat build      # Windows PowerShell or cmd
```

`./gradlew build` also runs every unit test. A successful build prints `BUILD SUCCESSFUL`, and the test report is `build/reports/tests/test/index.html`.

The tests need no display, so the build also works on a machine without a screen.

### Run

```bash
make run       # the terminal game
make run-gui   # the window (bonus B01)
```

Without Make:

```bash
./gradlew jar
java -jar build/libs/nangor-blast.jar         # the terminal game
java -jar build/libs/nangor-blast.jar --gui   # the window
```

- Run from the repository root, because the game reads `config/white_glacier.properties` (enemy routes, Mantis arena, Remote Detonator), `config/maps/white_glacier.txt` (layout), and `config/how-to-play.txt`.
- On Windows, Lanterna 3.1.5 cannot drive the PowerShell or cmd console directly, so the game opens its own text-based terminal window.
- `--gui` needs a desktop with OpenGL. The window opens at a size that fits the screen. If it cannot open, the game says so and the terminal game still works.
- macOS and Linux have not been tested. On macOS the window should need no extra JVM option. If it still refuses to open, try `java -XstartOnFirstThread -jar build/libs/nangor-blast.jar --gui`. Windows on ARM has no LWJGL natives in the jar.
- Any other argument prints the usage and exits with code 2.

## How to Play

### Goal

1. Defeat all five **Normal Enemies** (`E`) with bomb explosions.
2. Defeat the boss **Mantis** (`B`). Mantis can be hurt only while vulnerable, during the first 4 seconds after Scythe Swipe or Jump Slam. The Hatchlings Mantis calls must be defeated too (interim answer to Q2).
3. Reach the **exit** (`X`) before time runs out.

The game is lost when Deeper runs out of lives or the timer reaches 0.

Current state: explosions, Pumped Bombs, Remote Bombs, and the score are still being built, so enemies, Mantis, and blocks cannot be destroyed yet and the game cannot be won.

### Controls

| Key | Action |
| --- | --- |
| `W` `A` `S` `D` or arrow keys | Move |
| `B` | Place a bomb |
| `N` | Select Normal Bomb |
| `E` | Select Pumped Bomb |
| `R` | Select Remote Bomb (after collecting the Remote Detonator) |
| `Q` | Detonate all your Remote Bombs |
| `P` | Pause (resume, restart, or back to the main menu) |
| Number keys | Choose a menu option |
| `Enter` or `Esc` | Leave the WIN or GAME OVER screen |
| `M` | Sound on or off (window only) |
| `F11` | Fullscreen (window only) |

### Map Maker

Choose **Map Maker** in the main menu. It works the same in the terminal and in the window. Arrow keys move the cursor, a legend symbol (for example `#`, `D`, `I`, `E`, `X`) places that tile, and Space clears it. Symbols are case-sensitive. The panel shows validation problems as you edit. Enter or Esc opens the menu: play this map, save to a slot, load from a slot, start from White Glacier, start a new blank map, or go back to the main menu. Saved maps go to `config/custom/slot-1.txt` to `slot-5.txt`. A map with validation problems cannot be played.

### Symbols

| Symbol | Meaning | Symbol | Meaning |
| --- | --- | --- | --- |
| `P` | Player | `#` | Indestructible Block |
| `E` | Normal Enemy or Hatchling | `D` | Destructible Block |
| `B` | Boss Mantis | `R` | Reinforced Block |
| `X` | Exit | `I` | Ice Tile |
| `o` `O` `@` | Normal, Pumped, Remote Bomb | `.` | Empty tile |
| `*` | Explosion | `!` | Boss attack warning |
| `+` `f` `s` `r` `h` | Power-Up: Bomb Up, Fire Up, Speed Up, Remote Detonator, Heart | | |

### Rules

| Item | Value |
| --- | --- |
| Lives | Start at 3, maximum 5. Invulnerable for 1.5 seconds after losing a life |
| Bomb capacity | Starts at 1, maximum 3 |
| Blast range | Starts at 1 tile, maximum 5 |
| Normal Bomb | Explodes after 3 seconds |
| Pumped Bomb | Explodes after 4.5 seconds, range +2 (maximum 7), destroys Reinforced Blocks, 2 damage to Mantis |
| Remote Bomb | Explodes on detonate, 1 damage to Mantis |
| Explosion | Lasts 0.5 seconds and spreads in four directions |
| Power-Up | 30 percent chance when a Destructible Block is destroyed |
| Score | Normal Enemy 100, Mantis 500. On a win: +100 per remaining life, +10 per remaining second |

## Task Division

| Name | NIM | Role | Packages |
| --- | --- | --- | --- |
| Muhammad Alfath Yubi Sanovan | 18225100 | System architect and integrator: contracts, game loop and concurrency, player, menu and game flow, integration, release | `app`, `core`, `engine`, `input`, `player` |
| Almer Elrasha Putra Kartaga | 18225012 | Bombs, explosions, blocks, Power-Ups, score | `bomb`, `block`, `powerup`, `score` |
| Leonardo Christian Lie | 18225114 | Patrol and Chase Enemies, boss Mantis (two phases, four attacks, Hatchlings), win and lose check | `enemy`, `enemy.boss`, `rules` |
| Ayu Nagita Cahyaning Wulan | 18225024 | Map loader and validator, Ice Tile, config files, CLI and GUI views, Map Maker, documents | `map`, `view`, `config/`, `doc/` |

The full task division is in `doc/K2_H_PembagianTugas.pdf`, and the task status is in `doc/TODO.md`.

## Features and Status

Status values: **Done** (merged into `main`), **Local** (works in the working tree, waiting for a pull request), **In progress**, **Pending**.

### Required Features

| Code | Feature | Owner | Status |
| --- | --- | --- | --- |
| F00 | Game initialisation, map validation, restart | Yubi, Nagita | Done |
| F01 | Player: movement, lives, respawn, bomb interaction | Yubi | Done |
| F02 | Bombs: Normal, Pumped, Remote | Almer | In progress. Normal Bomb placement and fuse work. Pumped and Remote are pending |
| F03 | Explosion and chain reaction | Almer | Pending |
| F04 | Blocks: Indestructible, Destructible, Reinforced | Almer | In progress. Classes and `BlockFactory` exist. Destruction waits for F03 |
| F05 | Enemies: Patrol, Chase, boss Mantis | Leon | Done |
| F06 | Power-Ups: Bomb Up, Fire Up, Speed Up, Remote Detonator, Heart | Almer | In progress. Effects, pickup, and drops exist. Drops wait for F03 |
| F07 | White Glacier map and Ice Tile | Nagita, Yubi | Done |
| F08 | Score | Almer | Pending |
| F09 | Game flow: menu, states, pause, game over | Yubi, Leon, Nagita | In progress. Final score waits for F08 |

### Bonuses

| Code | Bonus | Owner | Status |
| --- | --- | --- | --- |
| B01 | GUI (LibGDX, MVC) | Nagita | Local |
| B02 | Bomb Kick | Almer | Pending |
| B03 | Map Maker | Nagita | Local |
| B04 | Local Multiplayer | Almer | Pending |
| B05 | Extra design patterns (up to five) | Yubi | Pending |
| BXX | Creativity | Leon | Pending |

## Documents

Every project document is in `doc/`:

- `PRD.md` for scope and acceptance criteria, `ARCHITECTURE.md` for the design and implementation plan (including where each OOP concept, design pattern, and SOLID principle is applied), `DESIGN.md` for visual rules, `TODO.md` for task status, and `WORKFLOW.md` for team and agent working rules.
- The specification, the Milestone 1 PDFs (task division and class diagram), and later the booklet and activity log.
- `skills/` for reusable agent procedures.

## Timeline

| Date (WIB) | Event |
| --- | --- |
| 16 November 2026, 20.10 | Assistance 1 |
| 17 November 2026, 20.10 | Milestone 1: repository, task division PDF, class diagram PDF |
| 26 November 2026 | Internal target: every required feature works in the CLI |
| 1 December 2026 | Internal target: bonus cut-off |
| 3 December 2026, 20.10 | Assistance 2 |
| 4 December 2026, 20.10 | Milestone 2: public GitHub release with source code, booklet, and activity log |
