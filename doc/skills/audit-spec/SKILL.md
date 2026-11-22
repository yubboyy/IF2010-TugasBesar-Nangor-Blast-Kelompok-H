---
name: audit-spec
description: Use when rechecking that the Nangor Blast code matches the IF2010 specification, for example after a pull request lands on main, before an assistance session, or before updating the README feature table and doc/TODO.md.
---

# Audit Spec

Check one or more specification sections against the code, then update the tracker. Every result must point to a line of code or a test result, never an estimate.

## Inputs

- The specification section to check, for example `F03` or `F05.3.5`. When none is given, check every section whose row in `doc/TODO.md` is not Done.
- The commit or pull request that just landed, if any.

## Steps

1. Read the section in `doc/IF2010_Spesifikasi_Tugas_Besar.md` (version 1.2). Split the section into clauses that can be tested one by one, with their numbers.
2. Find the code for each clause. The package map is in `doc/ARCHITECTURE.md` section 2. Code positions are 0-based `Position(x, y)`, while the specification's layout tables are 1-based.
3. Confirm the clause is wired into the game, not just present as a class. Follow the callers up to `engine/GameSession`.
4. Find the test that locks it. A good test fails when the condition is reversed. Record clauses with no test.
5. Run the checks from the repository root:

   ```bash
   ./gradlew build
   ./gradlew test --tests "com.nangorblast.<package>.*"
   ```

6. Classify each clause: matches, partial, missing, or differs from the specification.

## Project Rules

- Do not change code in another member's package. Record findings there for the owner.
- Do not mark a clause as matching just because its class exists. A past example: all five Power-Ups were built, but none ever dropped because no explosion published `BlockDestroyed`.
- Interim answers to specification questions (Q2, Q3, Q5, and the rest in `doc/PRD.md` section 7) are not violations. Note that the item waits for assistance.
- When a behaviour cannot be confirmed from code and tests, write "not checked" and how to check it.

## Output

1. A results table with the columns clause, status, evidence (`file:line` or test name), and notes.
2. Updates to `doc/TODO.md`: status, then the next step or verification for each affected row. A new task gets the next free `A-xx` ID and is also added to `doc/ARCHITECTURE.md` section 3.
3. A proposed change to the feature table in `README.md`, left unapplied until Nagita approves it.
4. A summary of three to five sentences: what changed since the last audit and what blocks progress now.
