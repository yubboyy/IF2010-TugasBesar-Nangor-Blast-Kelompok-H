# Project Tasks

Local tracker for Nangor Blast (K2-H). IDs and completion criteria follow `doc/ARCHITECTURE.md` section 3. Status is one of **Pending**, **In progress**, **Blocked**, or **Done**. A task is **Done** only after its criteria are checked and its code is merged into `main` through a pull request. Before that, it stays **In progress** with "passes locally, waiting for PR".

Last updated: 23 November 2026.

## Key Dates

| Date (WIB) | Event |
| --- | --- |
| 26 November 2026 | Internal target: every required feature works in the game |
| 1 December 2026 | Internal target: bonus cut-off |
| 2 December 2026, 20.10 | Last moment to contact the assistant for Assistance 2 (24 hours before) |
| 3 December 2026, 20.10 | Assistance 2 deadline |
| 4 December 2026, 20.10 | Milestone 2: GitHub release, public repository |

## Critical Path for Required Features

The game cannot be won until B-02 is done. The last commit on `main` is pull request #20, merged on 23 November 2026.

| ID | Task | Owner | Status | Next step or verification |
| --- | --- | --- | --- | --- |
| B-02 | Explosion spread and damage (F03) | Almer | Pending | No explosion class exists. `Bomb.detonateNow()` only deactivates the bomb. Use one `DamageSource` per explosion, remove the bomb and expose the explosion tiles in the same locked tick, and publish `BlockDestroyed`. The window, the sound, and the animation are ready for it |
| A-01 | Explosion tiles reach the views | Yubi, Almer | Blocked | Waits for B-02. `GameSession.snapshot()` still sends `Set.of()` for `explosionTiles`. The view side is ready and tested |
| B-04 | Pumped Bomb and type selection | Almer | Pending | `Player.selectBombType` exists, but `BombSystem.placeBomb` rejects every type except NORMAL |
| B-05 | Remote Bomb and detonate | Almer, Yubi | Pending | `GameSession.handle(DETONATE)` only logs. Needs a Remote Bomb class, a detonate method in `BombSystem`, and 1 damage to a vulnerable boss (spec v1.2) |
| B-06 | Limited chain reaction | Almer | Blocked | Waits for B-02 |
| B-08 | Score (F08) | Almer, Yubi | Pending | Package `score` does not exist. `GameSession.score()` is always 0. `EnemyDefeated` and `BossDefeated` are already published, so `ScoreService` only needs to listen |
| A-02 | Combat integration test | Leon, Almer | Blocked | Waits for B-02 and B-04 |
| A-04 | Full play test | All | Blocked | Waits for B-02 to B-08 |
| A-05 | Confirm answers to specification questions | Yubi | Pending | Nine items in `doc/PRD.md` section 7 still use interim answers |
| A-17 | Review the fixes in built features | Yubi, Leon | In progress | The fixes are merged (pull requests #16, #17, and #20). Yubi and Leon still confirm that they read AF-01 to AF-08, AF-12, and the changes listed below the audit findings |

## Nagita's Tasks

| ID | Task | Owner | Status | Next step or verification |
| --- | --- | --- | --- | --- |
| G-06 | GUI in 3D, the only view | Nagita | In progress | Passes locally, waiting for PR. 640 tests pass. `HudPainterTest`, `ScreenPainterTest`, `MakerPainterTest`, `MenuFocusTest`, `Gui3dTest`, `GdxInputSourceTest`, `AppTest`. The real jar, started with no argument, was driven by key messages through the menu (number keys, Up/Down + Enter, outfits), How to Play, the game, pause, and the Map Maker with its menu, and exited with code 0. Previews checked at three sizes. The terminal view and the 2D GUI are removed (the assistant agreed). Yubi reviews the files listed below the audit findings |

On 23 November 2026 `./gradlew build` ran 640 tests on JDK 21.0.13 with 0 failures, after the terminal view and its tests were removed. Not tried: macOS and Linux. Every other task of Nagita is in the Done table.

## Other Members' Bonuses

| ID | Task | Owner | Status | Next step or verification |
| --- | --- | --- | --- | --- |
| X-01 | Explain up to five design patterns (B05) | Yubi | Pending | The pattern table in `doc/ARCHITECTURE.md` is a starting point |
| X-02 | Bomb Kick (B02) | Almer | Blocked | Waits for B-02 |
| X-04 | Local Multiplayer (B04) | Almer, Yubi | Pending | `WinLoseRules` and enemy chasing already handle more than one player |
| X-05 | Creativity (BXX) | Leon | Pending | No feature proposed yet |

## Milestone 2 Submission

| ID | Task | Owner | Status | Next step or verification |
| --- | --- | --- | --- | --- |
| A-07 | Booklet (`doc/`, A5, at most 15 pages) | Nagita, all | In progress | A 15-page text draft is in `doc/drafts/BUKLET.md`. Each member fills in every `[LENGKAPI]`, then it is laid out and exported to PDF |
| A-08 | Activity log (`doc/`) | Nagita, all | In progress | A draft from the git history is in `doc/drafts/LOG_ACTIVITY.md`. Each member completes their own rows, then it is exported to PDF |
| A-09 | Final class diagram | Nagita, all | Blocked | Waits for B-02 to B-08 on `main` |
| A-10 | Final README | Nagita, Yubi | Pending | After A-04 |
| A-11 | Assistance 2 | Yubi, all | Pending | Schedule by 2 December 2026, 20.10 |
| A-12 | Release and public repository | Yubi | Blocked | Waits for A-07, A-08, and A-10 |
| A-15 | Follow up audit findings in other packages | Package owner | Pending | See "Audit Findings" |

## Audit Findings

Every bug below was reproduced before it was fixed, and each fix has a test. **Fixed** means the fix and its test are in `main`. The owners of other packages still review theirs (A-17).

| ID | Owner | Finding | Evidence | State |
| --- | --- | --- | --- | --- |
| AF-01 | Yubi | A held move key closed the end screen at once (`GameEngine`) | Visible for 0 to 80 ms. Now it stays until Enter or Esc | Fixed |
| AF-02 | Yubi | Movement was slower than the configured speed (`PlayerController`) | 4.35, 5.93, and 8.71 tiles/s instead of 5, 7.5, and 10. Now exact in simulation and within 4 percent in real time | Fixed |
| AF-03 | Yubi | Respawning onto a Power-Up did not collect it (`GameSession`, F06.3.1) | Fire Up stayed on the tile. The hit is still reported before a Heart heals | Fixed |
| AF-04 | Yubi | Pause could hold back LOSE after the last life (`GameSession`) | 0 lives with state PAUSED | Fixed |
| AF-05 | Leon | Overlapping explosions hurt Mantis on every tick (`Boss`) | Health 8 to 0 from two explosions, now 8 to 6. Shows only once B-02 exists | Fixed |
| AF-06 | Leon | Contact could stop hurting after a respawn (`Enemy`) | Up to 8.25 s on one tile unhurt in a constructed case. Not seen in 1,500 random games | Fixed |
| AF-07 | Leon | Two patrols that met could stand still for good (`PatrolMovement`) | 100 permanent freezes on an auto-route map, and 2 of 1,500 random games. Now 0 | Fixed |
| AF-08 | Leon | Hatchlings walked slower than configured (`NormalEnemy`) | 2.857 instead of 3.0 tiles/s | Fixed |
| AF-09 | Nagita | A hostile config crashed or exhausted the loader (`MapConfigLoader`) | Invalid path, huge enemy number, route to column 3,000,000, byte-order mark | Fixed |
| AF-10 | Nagita | A typed control character crashed the CLI (`TextCanvas`) | Lanterna threw. Now it shows `?`. The terminal view was removed in G-06 | Fixed |
| AF-11 | Nagita | Three rules could break without a failing test | Arena clamp, route through a block, bomb drawn over an enemy | Fixed |
| AF-12 | Yubi | Every Make target failed on Windows (`Makefile`) | `'.' is not recognized`, and `rm` is missing in cmd. Now compile, build, test, and clean pass from Git Bash and from plain PowerShell, with `JAVA_HOME` or PATH, and run and run-gui open the game | Fixed |
| AF-13 | Yubi, Leon | An active Mantis attack is not drawn after its 1 s warning | The snapshot has only `warningTiles`. `EnemySystem.activeAttackTiles()` exists but is unused. The specification only requires the warning, so this is a proposal | Open |
| AF-14 | Yubi | A crashed game thread returns to the menu without a message | `TickLoop` logs it and calls `finish(BACK_TO_MENU)`. No crash was seen in testing | Open |
| AF-15 | Leon | `PatrolEnemyTest` used sparse waypoints that real routes don't have | Read during the audit | Open |
| AF-16 | Almer | `PowerUpTest` repeats the implementation's `Random` calls, and `BlockTest` removes blocks by itself | Both can pass while the behaviour is wrong | Open |
| AF-17 | Nagita | The GUI played a strike for Spiderling and Wall Crawl, which hit nobody (`view/gui/Cues`) | Wall Crawl: 2,298 false strikes in 200 simulated games. Now 0 for both. A strike that marks only one tile would be silent until the snapshot names the attack (`shortcut` in the code) | Fixed |
| AF-18 | Leon | Hatchlings that stand still | 0 cases over 5 s in 6,000 random games. It needs a player who can never lose, so it is a test artefact | Not a bug |
| AF-19 | Nagita | The GUI could not start on macOS without a JVM flag | LWJGL's thread check in the bytecode. `useGlfwAsync()` now passes it. Checked with a spoofed `os.name`, not on a Mac | Fixed |
| AF-20 | Nagita | GUI input: a key that types nothing kept Deeper walking, turn taps were lost, an arrow leaked into the editor's menu, and some invalid keys got no answer | Lost taps: 284 of 2,500, now 0. Leaks: 14 of 40, now 0. A stray key no longer keeps Deeper walking | Fixed |
| AF-21 | Nagita | Numbers became empty boxes with some system languages (`UiText`, map messages) | Seen with `ar-SA`. Now `Locale.ROOT` | Fixed |
| AF-22 | Nagita | A map wider than about 140 tiles crashed start-up (`ReachabilityRule`) | `IllegalStateException`. Now an F00.3.1 message | Fixed |
| AF-23 | Nagita | The GUI aborted the JVM on Ctrl+C or when no window could open | Exit code 0xC0000409, because the audio device stayed open. Now 0 and 1 | Fixed |
| AF-24 | Nagita | Failed actions in the Map Maker sounded like success | `MapMakerFrame.failed` now tells the view | Fixed |
| AF-25 | Nagita | The test of the frozen picture during Pause could not fail | The guard moved into `Animation.advance` | Fixed |
| AF-26 | Nagita | Restart within the first second sounds like Resume | Both clocks show 300. A session number in the snapshot would fix it | Open |
| AF-27 | Yubi, Nagita | Releasing a held move key often gives one more tile, also onto ice | 633 of 1,000 simulated releases moved later than 60 ms, at most 0.2 s. `PlayerController` buffers a repeat like a new press. A repeat flag on `KeyInput` would fix it, which changes the input contract | Open |

Changes outside Nagita's packages that their owners review:

| Owner | Files | Why |
| --- | --- | --- |
| Yubi | `engine/GameEngine`, `engine/GameSession`, `player/PlayerController` | AF-01 to AF-04 |
| Yubi | `app/App`, `app/MainMenu` | `--gui` and the Map Maker option |
| Yubi | `build.gradle` | LibGDX, the `guiPreview` task, and `clean` deletes `logs/` |
| Yubi | `Makefile` | AF-12 and the `run-gui` target |
| Yubi | `app/App`, `app/package-info`, `AppTest` | G-06: the window is the only view. `--gui` is still accepted, any other argument is refused |
| Yubi | `build.gradle`, `Makefile` | G-06: Lanterna is removed, and `make run` opens the window |
| Yubi | `engine/GameEngine`, `input/InputSource`, `input/KeyInput` | G-06: comments only, so they no longer mention the terminal |
| Leon | `enemy/Enemy`, `enemy/NormalEnemy`, `enemy/PatrolMovement`, `enemy/boss/Boss` | AF-05 to AF-08 |

## Done

| ID | Task | Owner | Status | Verification |
| --- | --- | --- | --- | --- |
| C-01 | Core types and contracts between systems | Yubi | Done | PR #3 |
| C-02, C-04, C-05, C-06, C-07, C-09 | Five-thread game loop, player movement and lives, menu, pause, restart, integration | Yubi | Done | PR #10 |
| C-03 | CLI renderer, HUD, and every screen | Nagita | Done | PR #5. Removed in G-06, with the assistant's agreement |
| C-08 | Win and lose check | Leon | Done | PR #7 |
| B-01 | Base bomb and Normal Bomb | Almer | Done | PR #8 |
| B-03 | Three block types and `BlockFactory` | Almer | Done | Commit `650eab8` |
| B-07 | Five Power-Ups, collection, and drops | Almer | Done | PR #9. Drops show only after B-02 |
| E-01 to E-07 | Normal Enemies, Hatchlings, boss framework, Mantis phases 1 and 2 | Leon | Done | PR #7 |
| M-01 to M-05 | Map format, loader, validator, Ice Tile, config | Nagita | Done | PR #4 |
| A-06 | Document folder matches the specification | Nagita, Yubi | Done | PR #13 |
| X-03.1 to X-03.3, A-13, A-16 | Map Maker model, save and load, editor controller; shared view code; key list from `KeyBindings` | Nagita | Done | PR #14 |
| A-14 | Audit test logic in `map`, `map.loading`, `view.cli` | Nagita | Done | PR #15. AF-09 to AF-11 |
| A-03 | End screen survives held keys | Yubi | Done | PR #17. AF-01 |
| M-06 | README and How to Play | Nagita | Done | PR #18 |
| G-01 to G-05 | First GUI: window, map, HUD and screens, held keys and scaling, art, animation, and sound | Nagita, Yubi | Done | PR #19 |
| X-03.4 | Map Maker screen and main menu | Nagita, Yubi | Done | PR #20 |
| None | Milestone 1 documents (task division, class diagram) | Leon | Done | PR #11 and #12 |
