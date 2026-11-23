---
version: alpha
name: Nangor Blast
description: One visual language for both Nangor Blast views, the terminal (Lanterna) and the GUI window (LibGDX). Sixteen VGA colours, plain type, and square corners.
colors:
  black: "#000000"
  black-bright: "#555555"
  red: "#AA0000"
  red-bright: "#FF5555"
  green: "#00AA00"
  green-bright: "#55FF55"
  yellow: "#AA5500"
  yellow-bright: "#FFFF55"
  blue: "#0000AA"
  blue-bright: "#5555FF"
  magenta: "#AA00AA"
  magenta-bright: "#FF55FF"
  cyan: "#00AAAA"
  cyan-bright: "#55FFFF"
  white: "#AAAAAA"
  white-bright: "#FFFFFF"
typography:
  cli-text:
    fontFamily: the terminal's monospace font
    fontSize: 1 cell
    fontWeight: 400
    lineHeight: 1
  cli-strong:
    fontFamily: the terminal's monospace font
    fontSize: 1 cell
    fontWeight: 700
    lineHeight: 1
  block-title:
    fontFamily: BlockLetters (custom 5-row block letters)
    fontSize: 5 rows x 5 columns per letter
    fontWeight: 700
    lineHeight: 1
  gui-text:
    fontFamily: LSans (LibGDX default bitmap font)
    fontSize: 15px
    fontWeight: 400
    lineHeight: 18px
rounded:
  none: 0px
spacing:
  cli-cell: 1ch
  cli-tile: 3ch
  gui-unit: 8px
  gui-margin: 16px
  gui-row: 24px
  gui-tile: 48px
components:
  surface:
    backgroundColor: "{colors.black}"
    textColor: "{colors.white}"
  text-dim:
    textColor: "{colors.black-bright}"
  title:
    textColor: "{colors.cyan-bright}"
  accent:
    textColor: "{colors.yellow-bright}"
  victory:
    textColor: "{colors.green-bright}"
  error:
    textColor: "{colors.red-bright}"
  frame:
    textColor: "{colors.cyan}"
    rounded: "{rounded.none}"
  selected:
    backgroundColor: "{colors.cyan-bright}"
    textColor: "{colors.black-bright}"
  hud-label:
    textColor: "{colors.white}"
  hud-value:
    textColor: "{colors.white-bright}"
  bar-full:
    textColor: "{colors.green-bright}"
  bar-low:
    textColor: "{colors.red-bright}"
  bar-empty:
    textColor: "{colors.black-bright}"
  tile-floor:
    backgroundColor: "{colors.black}"
    textColor: "{colors.black-bright}"
  tile-wall:
    backgroundColor: "{colors.black-bright}"
    textColor: "{colors.white}"
  tile-ice:
    backgroundColor: "{colors.cyan-bright}"
    textColor: "{colors.blue-bright}"
  tile-exit:
    textColor: "{colors.green-bright}"
  tile-exit-open:
    backgroundColor: "{colors.green-bright}"
    textColor: "{colors.black-bright}"
  block-destructible:
    backgroundColor: "{colors.yellow}"
    textColor: "{colors.black}"
  block-reinforced:
    backgroundColor: "{colors.blue}"
    textColor: "{colors.white-bright}"
  player:
    textColor: "{colors.yellow-bright}"
  player-invulnerable:
    textColor: "{colors.yellow}"
  enemy:
    textColor: "{colors.red-bright}"
  enemy-chasing:
    backgroundColor: "{colors.red}"
    textColor: "{colors.white-bright}"
  hatchling:
    textColor: "{colors.magenta-bright}"
  boss:
    textColor: "{colors.magenta-bright}"
  boss-vulnerable:
    backgroundColor: "{colors.yellow-bright}"
    textColor: "{colors.black-bright}"
  bomb-normal:
    textColor: "{colors.white-bright}"
  bomb-pumped:
    textColor: "{colors.red-bright}"
  bomb-remote:
    textColor: "{colors.blue-bright}"
  explosion:
    backgroundColor: "{colors.red}"
    textColor: "{colors.yellow-bright}"
  warning:
    backgroundColor: "{colors.magenta}"
    textColor: "{colors.white-bright}"
  power-up:
    textColor: "{colors.green-bright}"
---

## Overview

Nangor Blast is a terminal game. The CLI view (required) is the reference, and the GUI view (bonus B01) is a pixel translation of the same screens. A player who moves from the CLI to the GUI recognises the map, the HUD, and the meaning of every colour at once.

- Only the sixteen VGA colours. This is the palette the Lanterna terminal window shows, so the GUI uses the same values.
- Every colour has a game meaning. Bright cyan is ice, magenta is Mantis and its attacks, red is danger, bright green is something good.
- Colour never stands alone. Every state also has a symbol or word (`VULNERABLE`, `!`, `locked`), so the game reads on a terminal without colour and for colour-blind players.

The frontmatter tokens are the source of every value. In code they live in `view/cli/Style.java` and `view/cli/LanternaPalette.java` for the CLI, and in `view/gui/Tint.java` and `view/gui/GuiPalette.java` for the GUI. Pictures and sounds are original and written in code. The only third-party asset is the bitmap font built into LibGDX (LSans).

## Colors

The hexadecimal values are Lanterna 3.1.5's `STANDARD_VGA` palette, the default of the terminal window the game opens on Windows. In a real Linux or macOS terminal the exact values follow the terminal theme, but the roles stay the same.

`LanternaPalette` writes the basic ANSI colours plus the bold attribute. The Lanterna window shows bold text in a basic colour as its bright variant, so `tile-ice`, `selected`, `tile-exit-open`, and `boss-vulnerable` record the colour seen on screen, not the constant written in code.

| Role | Token | Used for |
| --- | --- | --- |
| Background | `{colors.black}` | Screen background and floor |
| Body text | `{colors.white}` | Content, HUD labels |
| Strong text | `{colors.white-bright}` | HUD values, Normal Bomb |
| Dim | `{colors.black-bright}` | Secondary hints, locked items, walls, floor dots |
| Title | `{colors.cyan-bright}` | Screen titles, box titles, ice |
| Frame | `{colors.cyan}` | Box lines |
| Accent | `{colors.yellow-bright}` | Player, important hints, vulnerable Mantis, explosion core |
| Danger | `{colors.red-bright}` and `{colors.red}` | Enemies, lives, low time, error messages, explosion background |
| Good | `{colors.green-bright}` | Power-Ups, exit, win, safe time |
| Boss | `{colors.magenta-bright}` and `{colors.magenta}` | Mantis, Hatchlings, attack zones |
| Blocks | `{colors.yellow}` and `{colors.blue}` | Destructible (brown), Reinforced (blue) |
| Remote | `{colors.blue-bright}` | Remote Bomb, text on ice |

A colour never changes role. Bright green is never used for an enemy, and magenta is never used for something safe.

## Typography

- The CLI uses the terminal's monospace font. Hierarchy comes from `cli-strong` (bold) and colour, not size, because the game cannot set the terminal font size.
- Large titles (NANGOR BLAST, PAUSED, YOU WIN, GAME OVER, final score) use `block-title`: five-row block letters from `view/BlockLetters.java`. In the CLI each cell is `#`. In the GUI each cell is one square.
- The GUI uses `gui-text` for all other text, in one size. Emphasis comes from colour. GUI text scales with the window.
- In-game text is English and ASCII only, and one How to Play line is at most 76 characters.

## Layout

**CLI.** Every screen is designed for exactly 80 x 24 cells and is centred in a larger terminal. The numbers live in `view/cli/Layout.java`. One map tile is `{spacing.cli-tile}` wide, so the 14 x 10 map takes 42 x 10 cells. The map is on the left, a 34-cell HUD panel on the right, then the legend, the key list, and the message row below. A terminal smaller than 80 x 24 shows the "too small" screen.

**GUI.** The reference size is 1024 x 576. Content scales as a whole to the window with a fixed aspect ratio, and the leftover space becomes black bars. The window opens at the largest half step of the reference size (1, 1.5, 2) that fits 80 percent of the screen, or smaller on a small screen. The numbers live in `view/gui/GuiLayout.java`. Every distance between panels is a multiple of `{spacing.gui-unit}`.

| Part | Position at the reference size |
| --- | --- |
| Title row | y 0 to 56. The window keys (`M sound: on`, `F11 fullscreen`) are top right on every screen, in `text-dim` |
| Map | x 16, y 56, size 672 x 480 (tile `{spacing.gui-tile}`) |
| HUD panel | x 704, y 56, size 304 x 480 |
| Hint row and key row | y 538 and y 556 |
| Edge | `{spacing.gui-margin}` on every side |

Both views use the same arrangement: map on the left, status on the right, the most urgent hint at the bottom.

## Elevation & Depth

The views are flat. No shadows, gradients, or glass effects.

Depth appears in two forms only.

- **Draw order inside one tile.** From the top: explosion, short GUI effect, attack warning, player, boss, enemy, bomb, Power-Up, block, then ground. The CLI draws only the top one and has no effects. A warned tile still shows its occupant in the middle (`!P!`).
- **Pause layer.** The frozen game stays visible behind the pause box. The CLI dims the whole frame with `text-dim`. The GUI covers the frame with `{colors.black}` at 70 percent opacity.

## Shapes

Every corner uses `{rounded.none}`.

- CLI boxes are drawn with `+`, `-`, and `|`, because not every Windows terminal has line-drawing characters.
- GUI boxes are straight 2 px lines in the `frame` colour.
- GUI sprites are 16 x 16 pixel art scaled three times with no smoothing. Each sprite uses only palette colours, with a `{colors.black}` outline on characters. The art is written as text in `view/gui/SpriteArt.java`, so there are no image files.
- A sprite may have several frames, changing every 0.35 seconds. Only Deeper has four facings.
- The three bombs differ in shape as well as colour: plain, a plus sign (Pumped), and a screen (Remote).
- The Map Maker cursor is four white corners outlined in black, so it reads on floor and on ice, and it blinks.
- State variants (chasing enemy, vulnerable Mantis, invulnerable player) swap the palette of the same sprite instead of redrawing it.

## Components

- **Map tiles.** `tile-floor`, `tile-wall`, `tile-ice`, `tile-exit`. The exit becomes `tile-exit-open` once every enemy and Mantis are defeated.
- **Blocks.** `block-destructible` and `block-reinforced`. Border walls use `tile-wall`.
- **Characters.** `player`, `enemy`, `hatchling`, `boss`. States: `player-invulnerable` after losing a life, `enemy-chasing` while a Chase Enemy chases, `boss-vulnerable` while Mantis can be hurt.
- **Bombs.** `bomb-normal`, `bomb-pumped`, `bomb-remote`. CLI symbols are `o`, `O`, and `@`, so each type looks different (F02.3).
- **Markers.** `explosion` (`***`) and `warning` (`!!!`). Both cover the tile except the occupant of a warned tile.
- **Power-Ups.** `power-up` with the legend symbols `+`, `f`, `s`, `r`, `h`.
- **HUD.** Labels use `hud-label` and values use `hud-value`. Lives show as five hearts. Time shows as `mm:ss` with a `bar-full` bar that turns `bar-low` under 60 seconds. The selected bomb type uses `selected`, and Remote Bomb uses `text-dim` while locked.
- **Boxes and menus.** A `frame` border with a `title` on the top edge. Menu options are always numbered and chosen with number keys. Error messages use `error` right below the choice prompt.
- **Hint row.** One `accent` sentence for the most urgent thing: an attack is coming, Mantis is vulnerable, the exit is open, or time is low.
- **Large titles.** `block-title` in `title`, `victory`, or `error` depending on the screen.

### Avatars

Portraits are 32 x 32 pixel art in `view/gui/AvatarArt.java`, shown only at whole multiples: five times in the menu, six on the end screen, four in the HUD.

| Avatar | States |
| --- | --- |
| Deeper | Normal, hurt (while invulnerable), happy (WIN), down (no lives left or LOSE) |
| Mantis | Normal, vulnerable, defeated |

A portrait repeats what the HUD says in words. It is never the only sign of a state.

### Motion

- Motion is short and never changes where something is. A step glides for 0.18 seconds (Deeper, Mantis) or 0.28 seconds (enemies). A respawn does not glide.
- Effects last 0.35 seconds: a puff where something disappears or hatches, a sparkle for a pickup, an impact for a hurt or a strike.
- Nothing moves during Pause.

### Sound

Every sound is a recipe in `view/gui/Sfx.java`, synthesised as 22,050 Hz mono in a chip-tune style. There is no music.

| Level | Sounds |
| --- | --- |
| Quiet, because they repeat | Step, slide, cursor |
| Medium | Menu choices, error, bomb placed, pickup, hatch, countdown, editor tile |
| Loud, because they matter | Explosion, hurt, Mantis strike and defeat, exit open, WIN and LOSE jingles |

One kind of sound plays once per frame, however many tiles caused it. Repeated sounds vary slightly in pitch. Every sound has a visible counterpart, so the game can be played muted.

## Do's and Don'ts

- **Do** take colours from the tokens. In code, use `Style` or `Tint`, never a raw colour value.
- **Do** pair every colour-coded state with a symbol or word.
- **Do** change `Style.java` and `LanternaPalette.java` together, and `Tint.java` and `GuiPalette.java` together. When a role changes, update this file's frontmatter too.
- **Do** take legend symbols from `map/MapSymbol.java`, so map files and screens never differ.
- **Do** give every new sound a visible counterpart and keep M free: the window uses it for sound.
- **Don't** add colours outside the sixteen VGA colours. For a new distinction, use a symbol, a word, or a palette background colour.
- **Don't** use rounded corners, shadows, gradients, or emoji.
- **Don't** reimplement game rules in a view. Views read only `GameSnapshot`.
- **Don't** put text longer than its space. In the CLI, `TextCanvas` silently cuts text that is too long.
