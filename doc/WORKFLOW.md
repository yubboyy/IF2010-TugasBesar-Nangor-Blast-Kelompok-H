# WORKFLOW

Working rules for the coding agent and for any developer in the Nangor Blast repository. The agent works for Nagita (Person 4: map, views, documents). The repository has no `CLAUDE.md` or `AGENTS.md`. This file holds those instructions.

## Starting a Session

1. Read this file, then `doc/TODO.md`.
2. Pick a task owned by Nagita that is In progress, or Pending with its dependencies met.
3. Read its completion criteria in `doc/ARCHITECTURE.md` section 3 and the related story in `doc/PRD.md` section 4. `doc/ARCHITECTURE.md` section 2 has the directory layout, threads, and patterns.
4. For views, follow `doc/DESIGN.md`. To recheck the code against the specification, use `doc/skills/audit-spec/SKILL.md`. The specification is `doc/IF2010_Spesifikasi_Tugas_Besar.md`, version 1.2.

## Code Conventions

- Java 21, Gradle Wrapper 9.1.0, JUnit 5. Add no dependency without checking that the artifact is on Maven Central and stating why.
- Each package has a `package-info.java` naming its owner and task IDs. Keep it current.
- Game values (lives, fuses, speeds, sizes) live in `core/GameConstants`. Timers advance through `Tickable.tick(dt)`, never wall-clock time (D-06).
- Every change to the game world happens under the `World` lock. Views read only `GameSnapshot`, `Hud`, `Sprite`, and `MapMakerFrame`.
- Log through SLF4J (`LoggerFactory.getLogger`), never `System.out`, except the start-up error messages in `App`.
- In-game text is English and ASCII. Shared text lives in `view/UiText`.
- Map symbols come from `map/MapSymbol`. Positions in code are 0-based `Position(x, y)`. The specification's layout tables are 1-based.
- When a request is ambiguous, ask before writing code.

## Proceed Without Asking

- Changes in Nagita's packages: `map`, `map.loading`, `map.maker`, `view`, `view.gui`, files in `config/`, and documents in `doc/`.
- Adding or fixing tests for those packages.
- Updating `doc/TODO.md`, the feature table in `README.md`, and `config/how-to-play.txt` to match the code.

## Ask First

- **Shared contracts.** Discuss changes to `core` and `engine` with Yubi before making them. Keep changes to `app`, `input`, `player`, `build.gradle`, and `Makefile` as small as possible and list them in the summary so Yubi can review them.
- **Other members' packages.** Do not change `bomb`, `block`, `powerup`, `score`, `enemy`, or `rules`. Record problems there in `doc/TODO.md` for their owner.
- **Scope.** Features outside `doc/PRD.md` section 7 need Nagita's approval.
- **Unclear specification.** Do not guess. Mark the code with `SPEC-QUESTION(Qn)`, use the safest interim answer, and add the item to `doc/PRD.md` section 7 for the next assistance session.

## Do Not

- Do not make a unit test open a window. `./gradlew build` must pass on a machine without a screen, so GUI tests use the recording canvas.
- Do not reimplement game rules in a view.
- Do not add third-party image, model, font, or audio files. 3D models are built in `view/gui/Toys`, icons are drawn in `view/gui/IconArt`, text uses a system font through `view/gui/TextImages`, and sounds are recipes in `view/gui/Sfx`.
- Do not commit `logs/`, `build/`, `.gradle/`, or `config/custom/` (Map Maker save slots). `.gitignore` already excludes them.
- Do not submit code a member cannot explain. The specification sanctions the whole group for irresponsible use of generative AI.

## Testing and Build

Run every command from the repository root.

```bash
./gradlew build                                  # compile, test, and build the jar
./gradlew test --tests "com.nangorblast.map.*"   # one package
./gradlew jar && java -jar build/libs/nangor-blast.jar   # opens the game window
./gradlew guiPreview                             # screenshots and sounds in build/gui-preview/
```

A good build ends with `BUILD SUCCESSFUL` and no failing test. The test report is `build/reports/tests/test/index.html`. Screens are checked through the recording-canvas tests in `view/gui`, through `./gradlew guiPreview`, which needs a display, and by running the jar.

## Definition of Done

A task is finished when all of these hold:

1. Its completion criteria in `doc/ARCHITECTURE.md` are met, and so are the related acceptance criteria in `doc/PRD.md`.
2. New behaviour has a test, and the test fails when the behaviour is broken.
3. `./gradlew build` ends with `BUILD SUCCESSFUL` from the repository root.
4. The result of every check is written in the last column of `doc/TODO.md`, including checks not yet done.

Use **Done** only after the code is merged into `main` through a pull request. Before that, use **In progress** with "passes locally, waiting for PR".

## Git

Nagita stages, commits, and pushes. The agent never runs these, including through other tools. After code changes, the agent summarises the result and gives the commands for Nagita to run, following the team rules:

- One task per branch from `main`, for example `feat/G-03-gui-screens` or `docs/A-06-doc-folder`.
- Commit messages in English, in the form `type(package): summary (ID)`, for example `feat(map): add Map Maker editor model (X-03)`.
- Changes reach `main` only through a pull request reviewed by at least one other member, with `./gradlew build` passing.

Command order:

1. `git switch -c <branch>`
2. `git add -- <changed files>`
3. `git diff --cached`
4. `git commit -m "<message>"`
5. `git push -u origin <branch>`

## Keeping Documents Current

- A product decision changes: update `doc/PRD.md` and record it under "Scope changes".
- A technical design or criterion changes: update `doc/ARCHITECTURE.md`, then the related rows in `doc/TODO.md`.
- A colour, symbol, or layout changes: update `doc/DESIGN.md` together with the code files it names.
- A key changes: update `input/KeyBindings`, `config/how-to-play.txt`, and `README.md`. The key line in `view/UiText` follows `KeyBindings` by itself. M and F11 belong to the GUI window, so bind no game key to them.
- A task status changes: update `doc/TODO.md` in the same session, with the date.
