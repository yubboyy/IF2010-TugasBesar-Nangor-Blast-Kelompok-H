# PRD: Nangor Blast

> **Status** Active
> **Author** Ayu Nagita Cahyaning Wulan (group K2-H)
> **Last updated** 23 November 2026
> **Source** `doc/IF2010_Spesifikasi_Tugas_Besar.md`, version 1.2 (revisions of 14 and 15 November 2026). When this document and the specification differ, the specification applies.

## 1. Problem Statement

The IF2010 Object-Oriented Programming course requires a terminal Bomberman game called Nangor Blast, written in Java, that shows the seven required OOP concepts and concurrency. The course assistant later agreed that this group hands in a window-only game (see Scope changes in section 7). Group K2-H has map type D, White Glacier, with the boss Mantis and the Ice Tile mechanic. One player controls Deeper and wins by defeating all five Normal Enemies and Mantis, then reaching the exit within 300 seconds.

On 23 November 2026 the game runs from the main menu in a 3D window (bonus B01): the map loads and is validated, Deeper moves and slides on ice, enemies patrol and chase, Mantis attacks in two phases, pause and restart work, and the Map Maker (bonus B03) edits, saves, and plays custom maps. Explosions (F03), Pumped and Remote Bombs, and the score (F08) are still missing. Without explosions, no enemy, boss, or block can be destroyed, so the game cannot be won yet.

Milestone 2 is due on 4 December 2026 at 20.10 WIB.

## 2. Goals

| Code | Outcome | Success measure |
| --- | --- | --- |
| T1 | All required features F00 to F09 work for White Glacier in the game | Every acceptance criterion in section 4 passes. Internal target: 26 November 2026 |
| T2 | The Milestone 2 submission is complete and on time | A GitHub release with the source code, the booklet, and the activity log is published before 4 December 2026, 20.10 WIB, and the repository is public |
| T3 | The technical requirements are met and every member can explain them | The seven OOP concepts, at least two design patterns, and at least three SOLID principles each point to named classes during assistance and the demo |
| T4 | `main` stays healthy | `./gradlew build` ends with `BUILD SUCCESSFUL` and no failing test |
| T5 | The game can be finished | One full run reaches WIN within 300 seconds (F07.1) |
| T6 | Bonuses add value without risking the required features | Each bonus the team takes on meets its completion criteria. Internal cut-off: 1 December 2026 |

Pending: Yubi, Almer, and Leon decide which of their bonuses (B02, B04, B05, BXX) they pursue.

## 3. Target Users

- **Players.** The assistants and testers at the demo, and anyone who tries the game. They start it with one command from `README.md`, without reading the code.
- **Owner and assessors.** The IF2010 assistant team and the group's supervising assistant. They own the specification, answer questions at assistance sessions and in the QnA sheet, and grade the result.
- **Builders.** The four K2-H members, helped by an AI coding agent that works for Nagita.

| Name | NIM | Role | Packages |
| --- | --- | --- | --- |
| Muhammad Alfath Yubi Sanovan | 18225100 | System architect and integrator | `app`, `core`, `engine`, `input`, `player` |
| Almer Elrasha Putra Kartaga | 18225012 | Bomb, Explosion, Block, Power-Up, Score | `bomb`, `block`, `powerup`, `score` |
| Leonardo Christian Lie | 18225114 | Enemies, boss Mantis, win and lose rules | `enemy`, `enemy.boss`, `rules` |
| Ayu Nagita Cahyaning Wulan | 18225024 | Map, environment, views, GUI, documents | `map`, `view`, `config/`, `doc/` |

## 4. User Stories

Each story names its specification section. Task status lives in `doc/TODO.md`.

**US-01 Main menu (F09.1).** As a player, I want to choose Start Game, How to Play, or Exit from a menu, so that I can start or read the instructions first.
- The menu shows when the program starts, and the player picks an option with a number key.
- How to Play shows the goal and the list of controls, then returns to the menu.
- A key outside the options shows an error message and the menu asks again.

**US-02 Valid map (F00, F07).** As a player, I want the game to start only with a valid map, so that every run can be finished.
- The map is 14 x 10 tiles with exactly one player spawn, five Normal Enemy spawns, one boss spawn, and one exit.
- Every spawn is on a walkable tile, and no two spawns share a tile.
- From the player spawn there is a path to the boss area, the exit, and every Normal Enemy, using the real movement rules including ice.
- A broken map or config shows a message that names the problem, and the game does not start.
- At start: score 0, timer 300 seconds, no bombs or explosions, state PLAYING.

**US-03 Movement (F01.2.1, F01.2.3).** As a player, I want to move Deeper in four directions in real time.
- W, A, S, and D move Deeper at the player's speed.
- Deeper cannot pass blocks, enemies, active bombs, or the map edge.

**US-04 Sliding on ice (F07.3.4).** As a player, I want Ice Tiles to be slippery, so that White Glacier has its own challenge.
- On an Ice Tile, Deeper keeps moving in the last direction and direction keys are ignored.
- Deeper stops on normal walkable ground or on the tile before an obstacle, and never passes a block, bomb, or enemy.
- Bombs do not slide.

**US-05 Lives and respawn (F01.2.2, F01.2.4).** As a player, I want losing a life to feel fair.
- Deeper starts with 3 lives, with a maximum of 5.
- One explosion, one boss attack, or one contact takes at most one life, even when Deeper stays in the area.
- After losing a life, Deeper respawns at the spawn point and is invulnerable for 1.5 seconds. When the spawn is occupied, Deeper respawns on the nearest free walkable tile.
- Running out of lives means LOSE.

**US-06 Placing and choosing bombs (F02.2.1, F02.2.2, F02.3).** As a player, I want to choose the bomb type before placing it.
- A bomb goes on Deeper's tile while capacity remains, only on a walkable tile without another active bomb. Capacity starts at 1, with a maximum of 3.
- Normal Bomb is selected at the start and explodes after 3 seconds with the player's `blastRange`.
- Pumped Bomb is available from the start, explodes after 4.5 seconds, reaches 2 tiles further (maximum 7), destroys Reinforced Blocks, and deals 2 damage to a vulnerable boss.
- The selected type shows on screen and stays until the player changes it or restarts. Changing it does not change bombs already placed.
- Each bomb type looks different on screen.
- Capacity returns after the bomb has exploded.

**US-07 Remote Bomb (F02.2.3, F02.3.3).** As a player, I want to detonate bombs when I choose after picking up the Remote Detonator.
- Remote Bomb can be chosen only after the Remote Detonator is collected.
- Remote Bomb does not explode by timer. The detonate command explodes all of the player's active Remote Bombs.
- Remote Bomb uses the player's `blastRange` and deals 1 damage to a vulnerable boss.

**US-08 Explosions and blocks (F03, F04).** As a player, I want explosions to open paths and hurt enemies.
- An explosion lasts 0.5 seconds and covers the centre and four directions up to its range.
- Indestructible Blocks stop it. Destructible Blocks are destroyed and stop it on their tile. Reinforced Blocks stop every explosion and are destroyed only by a Pumped Bomb. Ice Tiles do not stop it.
- Explosions hit players (including the bomb's owner), Normal Enemies, a vulnerable boss, and other bombs. Power-Ups are not hit.
- A bomb hit by an explosion explodes at once, each bomb explodes only once, and a chain never freezes the game.

**US-09 Normal Enemies (F05.2).** As a player, I want enemies with behaviour I can learn.
- There are exactly 5 Normal Enemies with 1 life each.
- Patrol Enemies always follow their patrol route.
- Chase Enemies chase when the player is within 3 tiles and return to their route when the player leaves.
- Contact with an enemy takes one life. An explosion always defeats a Normal Enemy.

**US-10 Boss Mantis (F05.3.1, F05.3.5).** As a player, I want a boss fight I can read and win.
- Mantis has 8 health and enters phase 2 at 4 health.
- Every attack starts with a 1-second `!` warning on the tiles it will hit. Direction and target are fixed when the warning starts.
- After an attack, Mantis rests for 5 seconds. Mantis is vulnerable only during the first 4 seconds of the rest after Scythe Swipe or Jump Slam.
- Four attacks with phase 2 variants: Scythe Swipe, Jump Slam, Spiderling, and Wall Crawl.
- The same attack is not chosen twice in a row when another can be used, and attacks stop at blocks.

**US-11 Power-Ups (F06).** As a player, I want to make Deeper stronger while playing.
- A destroyed Destructible Block drops one random Power-Up with a 30 percent chance.
- Bomb Up, Fire Up, Speed Up, Remote Detonator, and Heart work within their limits.
- The player collects a Power-Up by entering its tile. Enemies cannot collect them, and effects stay after losing a life.
- The map guarantees one reachable Remote Detonator.

**US-12 Score (F08).** As a player, I want to see what I achieved.
- The score starts at 0 and shows during play.
- A Normal Enemy gives 100 and Mantis gives 500.
- On WIN, the player gets 100 per remaining life and 10 per remaining second.
- The final score shows on the end screen for both WIN and LOSE, and restart sets the score to 0.

**US-13 Pause and restart (F09.5, F00.4).** As a player, I want to pause without losing my progress.
- While PAUSED, enemies, bomb fuses, boss attacks, and the timer stop.
- The options are resume, restart, and back to the main menu.
- Restart resets entities, lives, bomb capacity, blast range, score, and timer.

**US-14 Win and lose (F09.4).** As a player, I want a clear end to each run.
- WIN: all Normal Enemies and Mantis are defeated, then the player reaches the exit.
- LOSE: no lives left or the timer reaches 0.
- The end screen stays until the player presses Enter or Esc, so a held move key cannot skip it.

**US-15 Build and run (Deliverables).** As an assistant, I want to build and run the game from `README.md` alone.
- `make build` and `make run`, or the matching Gradle commands, work from the repository root.
- `README.md` covers a short description, requirements, compile steps, how to run, the task division, and the feature list with status.

**US-16 GUI (bonus B01).** As a player, I want a colourful 3D window that a child can enjoy.
- The game opens one LibGDX window with every screen: main menu, How to Play, game, pause, Map Maker, WIN, and GAME OVER.
- Rules and keys come from the model (MVC). The view only draws immutable snapshots and never changes the game.
- Deeper, the enemies, Mantis, every block, bomb type, and Power-Up are original 3D models built in code, with no image or model files. Deeper has four outfits, picked with Left and Right on the main menu.
- Menus are 3D buttons. The number keys still choose (F09.1.2), and Up/Down plus Enter choose the lit button.
- Important changes are heard as well as seen. M switches the sound off, and the game works without an audio device.
- Holding a move key keeps Deeper walking, and the picture scales with the window.

**US-17 Map Maker (bonus B03).** As a player, I want to create or change a map.
- The player places blocks, the player spawn, enemies, the boss, Power-Ups, ice, and the exit.
- F00.3 validation problems show while editing, and an invalid map cannot be played.
- A map can be saved, loaded again, and played.

## 5. Functional Requirements

This table summarises the required behaviour. The exact numbers are in the specification.

| Spec | Required behaviour |
| --- | --- |
| F00.1 | The system holds the map, player, enemies, bombs, explosions, blocks, Power-Ups, score, timer, and game state |
| F00.2 | Load the group's map, create entities from it, place them, then enter PLAYING |
| F00.3 | Validate size, spawn counts, spawn placement, and reachability, and show an error for an invalid map |
| F00.4 | Restart resets every state to its start value |
| F01 | Player attributes, movement, lives, respawn, and bomb interaction |
| F02 | Normal, Pumped, and Remote Bombs, type selection, detonate, and the bomb rules in F02.3 |
| F03 | Explosion spread, 0.5-second duration, damage, block destruction, and limited chain reactions |
| F04 | Indestructible, Destructible, and Reinforced Blocks |
| F05.2 | Five Normal Enemies with patrol or chase behaviour |
| F05.3.1 | Boss attack cycle: random choice, warning, active, rest, vulnerable window, two phases |
| F05.3.5 | The four Mantis attacks and Hatchlings |
| F06 | Five Power-Up types, 30 percent drop chance, guaranteed Remote Detonator |
| F07.1, F07.2 | Map size, symbol legend, required block types |
| F07.3.4 | The White Glacier layout exactly as specified, and the Ice Tile rules |
| F08 | Score sources, WIN bonus, score display |
| F09.1 | Main menu and validation of the choice |
| F09.2 | States MENU, PLAYING, PAUSED, WIN, LOSE |
| F09.3 | Input, player action, enemy loop, bomb and map loop, and map printing run in parallel |
| F09.4 | Check win and lose after every cycle and show the final score |
| F09.5 | Pause stops every process and offers resume, restart, and back to the menu |

## 6. Non-Functional Requirements

- **Language and build.** Java 21. Gradle through the wrapper, with a `Makefile` for compile, build, run, test, and clean.
- **Required concepts.** Inheritance, abstract class or interface, polymorphism, generics, exceptions, collections, and concurrency are all used and can be explained.
- **Design.** At least two design patterns and at least three SOLID principles.
- **Generative AI.** Every member can explain the code they submit at assistance and at the demo. The specification sanctions the whole group when a member cannot.
- **Real time.** Input is read without Enter. The logic tick is 50 ms and the render tick is 60 ms.
- **Safe concurrency.** No deadlock and no race condition. Every change to the game world happens under one lock, and views read only an immutable snapshot.
- **Window.** Every screen is laid out for 1024 x 576 and scales to the window. `./gradlew guiPreview` checks 800 x 600, 1024 x 576, and 1920 x 1080.
- **Input validation.** Every player input and every loaded file is validated.
- **Observability.** Structured logging through SLF4J to `logs/nangor-blast.log`, and every thread has a name.
- **Tests.** Every feature has unit tests, and all tests pass before a merge to `main`.
- **Repository contents.** The folders `src`, `config`, and `doc` (PDF documents), plus `Makefile` and `README.md`.
- **Tests without a display.** The unit tests open no window, so the build passes on a machine without a screen. The game itself needs OpenGL 2.0.

## 7. Scope

**In scope (required).** F00 to F09 for White Glacier with the boss Mantis, and the Milestone 2 submission: source code, an A5 booklet of at most 15 pages, the activity log, and a GitHub release on a public repository.

**Bonuses (after the required features are safe).**

| Code | Bonus | Owner | State |
| --- | --- | --- | --- |
| B01 | GUI with LibGDX and MVC, in 3D | Nagita | First window merged (pull request #19). The 3D version (G-06) is built, waiting for PR |
| B02 | Bomb Kick | Almer | Not confirmed |
| B03 | Map Maker | Nagita | Merged (pull requests #14 and #20). Its 3D board is part of G-06 |
| B04 | Local Multiplayer | Almer | Not confirmed |
| B05 | Up to five design patterns with explanations | Yubi | Not confirmed |
| BXX | Creativity | Leon | Not confirmed |

**Out of scope.**
- Map types A, B, C, and E and their mechanics: Water Tile, Switch, Gate, Lava Tile, and Laser Trap.
- Bosses other than Mantis.
- Network multiplayer, saving game progress, and background music.

**Open questions.** Each one uses an interim answer in the code, marked `SPEC-QUESTION`.

| Code | Question | Interim answer in the code |
| --- | --- | --- |
| Q2 | Must Hatchlings be defeated for WIN, and do they give points? | Yes, 100 points each |
| Q3 | How is the Remote Detonator guaranteed? | Block `D` at (8,1) always drops it |
| Q5 | Where are the Mantis arena bounds? | Columns x 5 to 12, rows y 6 to 8 |
| Q6 | Does the phase 2 Scythe Swipe after Wall Crawl make Mantis vulnerable? | Yes |
| Q7 | What happens when the player stands on the exit before every enemy is defeated? | Nothing |
| Q8 | Do enemies slide on ice? | No, only the player |
| Q11 | After stopping in front of an obstacle on ice, may the player pick a new direction? | Yes |
| D-L1 | May Mantis stay dormant until the player enters its arena? | Yes |
| D-L2 | May Spiderling be limited while many Hatchlings are alive? | Yes |

Positions use 0-based `(x, y)` as in the code. The specification's layout tables are 1-based. Pending: Yubi confirms these answers with the assistant by Assistance 2 (3 December 2026).

**Scope changes.**
- 22 November 2026: the GUI uses LibGDX. The Map Maker runs in the CLI and in the GUI. The working documents moved into `doc/` next to the PDFs. The specification source moved to version 1.2.
- 22 November 2026: at Nagita's request the GUI also has sound effects, portraits, and original pixel art. Sound was out of scope before.
- 22 November 2026: the end screen closes with Enter or Esc instead of any key (A-03). Nagita approved fixing eight reproduced bugs in built features of Yubi and Leon (`doc/TODO.md`, Audit Findings). Both still review them.
- 23 November 2026: the GUI is 3D (task G-06). Models are built in code, Deeper has four outfits, menus are 3D buttons that also answer Up/Down plus Enter, and the Map Maker edits a 3D board. Nagita approved the prototype before the rest was built.
- 23 November 2026: the terminal view (CLI with Lanterna) is removed, and the window is the only view. The specification describes a terminal game, so Nagita asked the course assistant first, and the assistant agreed. Keep the assistant's message with the team documents as proof. `--gui` is still accepted so older commands keep working.
