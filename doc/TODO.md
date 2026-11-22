# Project Tasks

Local tracker for Nangor Blast (K2-H). IDs and completion criteria follow `doc/ARCHITECTURE.md` section 3. Status is one of **Pending**, **In progress**, **Blocked**, or **Done**. A task is **Done** only after its criteria are checked and its code is merged into `main` through a pull request. Before that, it stays **In progress** with "passes locally, waiting for PR".

Last updated: 22 November 2026.

## Key Dates

| Date (WIB) | Event |
| --- | --- |
| 26 November 2026 | Internal target: every required feature works in the CLI |
| 1 December 2026 | Internal target: bonus cut-off |
| 2 December 2026, 20.10 | Last moment to contact the assistant for Assistance 2 (24 hours before) |
| 3 December 2026, 20.10 | Assistance 2 deadline |
| 4 December 2026, 20.10 | Milestone 2: GitHub release, public repository |

## Critical Path for Required Features

The game cannot be won until B-02 is done. The last commit on `main` is from 17 November 2026.

| ID | Task | Owner | Status | Next step or verification |
| --- | --- | --- | --- | --- |
| B-02 | Explosion spread and damage (F03) | Almer | Pending | No explosion class exists. `Bomb.detonateNow()` only deactivates the bomb. Start with spread and `BlockDestroyed` |
| A-01 | Explosion tiles reach the views | Yubi, Almer | Blocked | Waits for B-02. `GameSession.snapshot()` still sends `Set.of()` for `explosionTiles`. The view side is ready and tested |
| B-04 | Pumped Bomb and type selection | Almer | Pending | `Player.selectBombType` exists, but `BombSystem.placeBomb` rejects every type except NORMAL |
| B-05 | Remote Bomb and detonate | Almer, Yubi | Pending | `GameSession.handle(DETONATE)` only logs. Needs a Remote Bomb class, a detonate method in `BombSystem`, and 1 damage to a vulnerable boss (spec v1.2) |
| B-06 | Limited chain reaction | Almer | Blocked | Waits for B-02 |
| B-08 | Score (F08) | Almer, Yubi | Pending | Package `score` does not exist. `GameSession.score()` is always 0. `EnemyDefeated` and `BossDefeated` are already published, so `ScoreService` only needs to listen |
| A-02 | Combat integration test | Leon, Almer | Blocked | Waits for B-02 and B-04 |
| A-03 | End screen survives held keys | Yubi | Pending | From reading the code: `GameEngine.applyKey` treats any key as "back to menu" once the state is WIN or LOSE, while the queue can still hold repeated move keys. Needs a test that reproduces it |
| A-04 | Full play test | All | Blocked | Waits for B-02 to B-08 |
| A-05 | Confirm answers to specification questions | Yubi | Pending | Nine items in `doc/PRD.md` section 7 still use interim answers |

## Nagita's Tasks

| ID | Task | Owner | Status | Next step or verification |
| --- | --- | --- | --- | --- |
| G-03 | GUI HUD and every screen | Nagita | In progress | Blocks the build: `GamePainterTest`, `HudPanelTest`, `MakerPainterTest`, and `SimpleScreensTest` call `ScreenPainter`, `SpriteChooser`, and `HudPanel`, which do not exist yet, so `./gradlew build` fails with 27 compile errors. Build those painters next |
| G-01 | GUI foundation | Nagita, Yubi | In progress | LibGDX 1.14.2 is in `build.gradle`. `GdxCanvas`, `GdxApp`, `GuiLauncher`, and the `--gui` branch in `App.main` are still missing, so the GUI cannot be opened |
| G-02 | GUI map and sprites | Nagita | In progress | `Tint`, `GuiPalette`, `SpriteId`, and `SpriteArt` are built with `GuiPaletteTest` and `SpriteArtTest`. `GamePainter` and `SpriteChooser` remain |
| G-04 | GUI held keys, window scaling, preview | Nagita | Pending | Waits for G-03 |
| A-13 | Shared view code | Nagita | In progress | Passes locally, waiting for PR. `GameProgress`, `BlockLetters`, and `UiText` are in package `view` |
| X-03.1 | Map Maker model and generated config | Nagita | In progress | Passes locally, waiting for PR. `MapDraftTest`, `AutoMapConfigTest`, `DraftValidatorTest` |
| X-03.2 | Map Maker save and load | Nagita | In progress | Passes locally, waiting for PR. `CustomMapStoreTest` |
| X-03.3 | Map Maker editor controller | Nagita | In progress | Passes locally, waiting for PR. `MapMakerTest`, `MapMakerPlaytestTest` |
| X-03.4 | Map Maker CLI screen and main menu | Nagita, Yubi | In progress | Passes locally, waiting for PR. Touches Yubi's `app/MainMenu` and `app/App`, so Yubi reviews it. `MapMakerScreenTest`, `MainMenuTest` |
| A-14 | Audit test logic in `map`, `map.loading`, `view.cli` | Nagita | In progress | No confirmed findings recorded yet. Record them under "Audit Findings" |
| M-06 | README and How to Play | Nagita | In progress | README rewritten on 22 November 2026 to match the working tree. GUI and Map Maker usage get their final text after G-04 |
| C-03 | On-screen key list comes from `KeyBindings` | Nagita | Blocked | Waits for Yubi to let `KeyBindings` describe its keys (`TODO(nagita)` in `view/UiText`) |

On 22 November 2026, with the GUI tests set aside, `./gradlew test` ran 514 tests on JDK 21.0.13 with 0 failures.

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
| A-06 | Document folder matches the specification | Nagita, Yubi | In progress | Passes locally, waiting for PR. Every document is in `doc/`, the folder name the specification requires. `docs/` and `skill/` are removed |
| A-07 | Booklet (`doc/`, A5, at most 15 pages) | Nagita, all | Pending | Nagita drafts the outline. Each member adds their part of the development story and meeting records |
| A-08 | Activity log (`doc/`) | Nagita, all | Pending | Nagita drafts it from the git history. Each member completes their own rows |
| A-09 | Final class diagram | Nagita, all | Blocked | Waits for B-02 to B-08 on `main` |
| A-10 | Final README | Nagita, Yubi | Pending | After A-04 |
| A-11 | Assistance 2 | Yubi, all | Pending | Schedule by 2 December 2026, 20.10 |
| A-12 | Release and public repository | Yubi | Blocked | Waits for A-07, A-08, and A-10 |
| A-15 | Follow up audit findings in other packages | Package owner | Pending | See "Audit Findings" |

## Audit Findings

This section lists findings from the test-logic audit that have been rechecked against the code. None recorded yet.

## Done

| ID | Task | Owner | Status | Verification |
| --- | --- | --- | --- | --- |
| C-01 | Core types and contracts between systems | Yubi | Done | PR #3 |
| C-02, C-04, C-05, C-06, C-07, C-09 | Five-thread game loop, player movement and lives, menu, pause, restart, integration | Yubi | Done | PR #10 |
| C-03 | CLI renderer, HUD, and every screen | Nagita | Done | PR #5 |
| C-08 | Win and lose check | Leon | Done | PR #7 |
| B-01 | Base bomb and Normal Bomb | Almer | Done | PR #8 |
| B-03 | Three block types and `BlockFactory` | Almer | Done | Commit `650eab8` |
| B-07 | Five Power-Ups, collection, and drops | Almer | Done | PR #9. Drops show only after B-02 |
| E-01 to E-07 | Normal Enemies, Hatchlings, boss framework, Mantis phases 1 and 2 | Leon | Done | PR #7 |
| M-01 to M-05 | Map format, loader, validator, Ice Tile, config | Nagita | Done | PR #4 |
| None | Milestone 1 documents (task division, class diagram) | Leon | Done | PR #11 and #12 |
