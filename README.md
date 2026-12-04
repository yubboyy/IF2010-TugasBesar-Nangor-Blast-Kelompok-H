# Nangor Blast

A bomb-and-maze game in Java where one player guides Deeper through White Glacier, defeats five Normal Enemies and the boss Mantis, and reaches the exit within 300 seconds. It runs in a 3D window with toy-like models, 3D buttons, and synthesised sound (bonus B01). Built by group K2-H for the IF2010 Object-Oriented Programming course (2026).

| Item | Value |
| --- | --- |
| Group | K2-H |
| Map | Type D, White Glacier (boss Mantis, Ice Tile mechanic) |
| Language | Java 21 |
| Build | Gradle (through the Gradle Wrapper) and `Makefile` |
| Specification | `doc/IF2010_Spesifikasi_Tugas_Besar.md`, version 1.2 |

## Problem Solved

The IF2010 assignment asks for a Bomberman game that shows the seven required OOP concepts (inheritance, abstract class or interface, polymorphism, generics, exceptions, collections, concurrency), at least two design patterns, and at least three SOLID principles. The specification describes a terminal game. On 23 November 2026 the course assistant agreed that this group ships the window only, so the terminal view was removed (see Scope Changes in `doc/PRD.md`). Nangor Blast meets the assignment with one White Glacier level where ice makes Deeper slide until normal ground or an obstacle, and with a five-thread game loop that keeps input, enemies, bombs, and drawing running at the same time.

## Key Features

- Main menu with Start Game, 2 Players (Co-op), How to Play, Map Maker, and Exit, drawn as 3D buttons. Choose with the number keys, or with Up/Down and Enter.
- The White Glacier map loads from `config/` and is validated before play. A broken map stops the game with a message.
- Deeper moves in real time and slides on Ice Tiles.
- Five Normal Enemies patrol or chase, and Mantis attacks in two phases with warnings on the targeted tiles.
- Normal Bombs, Power-Ups, lives with respawn, pause, restart, and win or lose screens.
- Map Maker: edit a map on a 3D board with live validation, save it to one of five slots, load it, and play it.
- 3D look: every model (Deeper, enemies, Mantis, blocks, bombs, Power-Ups) is built in code, with no image or model files. Deeper has four outfits, picked with Left and Right on the main menu. Small animations, lights from bombs, and 26 synthesised sound effects.

## Screenshot or Demo

No screenshot is committed yet. `./gradlew guiPreview` renders every screen (menu, How to Play, game, pause, Map Maker, win, game over) and the sounds into `build/gui-preview/`. It opens a hidden window, so it needs a desktop with OpenGL.

## Tech Stack and Rationale

- **Java 21** because the specification requires Java.
- **Gradle** through the wrapper, for build and packaging. The specification recommends Gradle or Maven.
- **LibGDX 1.14.2** (LWJGL3 backend) for the window (B01). It gives a frame loop, 3D models built in code, lights, key press and release events (needed for holding a move key), and sound in one library.
- **Java AWT**, headless, to draw button and label text with a rounded system font (Arial Rounded MT Bold when the computer has it), so no font file is shipped.
- **SLF4J and Logback** for structured logging to `logs/nangor-blast.log`. The specification recommends SLF4J.
- **JUnit 5** for unit tests.

## Installation and Setup

### Requirements

| Software | Version | Notes |
| --- | --- | --- |
| JDK | 21 or newer | Check with `java -version`. Make uses `JAVA_HOME` when it is set, otherwise `java` on the PATH |
| Gradle | None | Not needed. The repository has the Gradle Wrapper (`gradlew`), which downloads Gradle 9.1.0 |
| GNU Make | Any | Optional. Git Bash does not include it. On Windows, MinGW-w64 provides it as `mingw32-make`, which works from Git Bash, PowerShell, and cmd. Without it, use the Gradle commands |
| Display | OpenGL 2.0 or newer | A desktop with a graphics driver. The game does not run on a machine without a screen |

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
make run       # opens the game window
```

Without Make:

```bash
./gradlew jar
java -jar build/libs/nangor-blast.jar
```

- Run from the repository root, because the game reads `config/white_glacier.properties` (enemy routes, Mantis arena, Remote Detonator), `config/maps/white_glacier.txt` (layout), and `config/how-to-play.txt`.
- The window opens at a size that fits the screen. If it cannot open, the game says so and exits with code 1.
- The old `--gui` argument and `make run-gui` still work and do the same as the commands above. Any other argument prints the usage and exits with code 2.
- macOS and Linux have not been tested. On macOS the window should need no extra JVM option. If it still refuses to open, try `java -XstartOnFirstThread -jar build/libs/nangor-blast.jar`. Windows on ARM has no LWJGL natives in the jar.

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
| Number keys, or `Up`/`Down` then `Enter` | Choose a menu option |
| `Left` / `Right` on the main menu | Pick Deeper's outfit |
| `Enter` or `Esc` | Leave the WIN or GAME OVER screen |
| `M` | Sound on or off |
| `F11` | Fullscreen |

### Local Multiplayer (bonus B04)

Choose **2 Players (Co-op)** in the main menu. Both players share the map, the enemies, the score and the timer. Each player has their own lives, bombs and power-ups, and a blast hurts both players, its owner included. The game is lost when the timer reaches 0 or both players are out of lives. It is won when Mantis is defeated and one living player reaches the exit.

| Action | Player 1 | Player 2 |
| --- | --- | --- |
| Move | `W` `A` `S` `D` | Arrow keys |
| Place a bomb | `B` | `L` |
| Select Normal / Pumped / Remote Bomb | `N` / `E` / `R` | `J` / `K` / `I` |
| Detonate Remote Bombs | `Q` | `O` |
| Pause | `P` | `P` |

Player 2 appears on the free tile nearest to Player 1's spawn and wears the next outfit. The two players block each other, so they never share a tile (a player out of lives no longer blocks). A slide on ice stops in front of the other player, as it stops in front of a bomb (F07.3.4 rule 3). Mantis turns to face the nearest player. Cheat codes help every player who still has lives. The HUD shows both players in one card.

### Map Maker

Choose **Map Maker** in the main menu. The map is drawn in 3D on the left, with a glowing frame on the cursor. Arrow keys move the cursor, a legend symbol (for example `#`, `D`, `I`, `E`, `X`) places that tile, and Space clears it. Symbols are case-sensitive. The card on the right shows the tile under the cursor and every validation problem as you edit. Enter or Esc opens the menu: play this map, save to a slot, load from a slot, start from White Glacier, start a new blank map, or go back to the main menu. Saved maps go to `config/custom/slot-1.txt` to `slot-5.txt`. A map with validation problems cannot be played.

### Symbols

Map files and the Map Maker use the legend of the specification (F07.2). The window draws each symbol as a 3D model.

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
| Ayu Nagita Cahyaning Wulan | 18225024 | Map loader and validator, Ice Tile, config files, 3D GUI view, Map Maker, documents | `map`, `view`, `config/`, `doc/` |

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
| B01 | GUI (LibGDX, MVC), now 3D | Nagita | Local. The first window is in `main` (pull request #19). The 3D version (G-06) waits for its pull request |
| B02 | Bomb Kick | Almer | Pending |
| B03 | Map Maker | Nagita | Done (pull requests #14 and #20). Its 3D board is part of G-06 |
| B04 | Local Multiplayer (co-op, two players on one keyboard) | Yubi, Almer | Done (branch `feat/X-04-local-multiplayer`) |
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
| 26 November 2026 | Internal target: every required feature works in the game |
| 1 December 2026 | Internal target: bonus cut-off |
| 3 December 2026, 20.10 | Assistance 2 |
| 4 December 2026, 20.10 | Milestone 2: public GitHub release with source code, booklet, and activity log |
