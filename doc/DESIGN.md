---
version: alpha
name: Nangor Blast
description: The look of the Nangor Blast window, its only view since 23 November 2026. A bright, toy-like 3D world for children, chunky 3D buttons, rounded bold text, and a navy outline on everything that must be read.
colors:
  sky-top: "#63C1F7"
  sky-bottom: "#E6F7FF"
  card: "#FFFFFF"
  ink: "#1F2A44"
  outline: "#14213D"
  muted: "#5B6B8C"
  sunny: "#FFC93C"
  sunny-soft: "#FFF2C2"
  amber: "#B45309"
  mint: "#2ED47A"
  mint-soft: "#DDFBEA"
  forest: "#15803D"
  coral: "#FF5A5F"
  coral-soft: "#FFE1E1"
  sky: "#3FA9F5"
  grape: "#9B5DE5"
  pink: "#FF6FB5"
  orange: "#FF8C42"
  locked: "#B9C3D6"
  floor: "#E9F3FE"
  floor-shade: "#D5E5F7"
  ice: "#8FE3F7"
  wall: "#7F9CC6"
  wall-border: "#6079B2"
  crate: "#EFA95F"
  steel: "#6F84B3"
  bomb-normal: "#2E3354"
  bomb-pumped: "#F25C54"
  bomb-remote: "#3A86FF"
  enemy: "#FF6B6B"
  enemy-chasing: "#FF3030"
  hatchling: "#E86BD4"
  mantis: "#C45BD8"
  warning: "#FF3D6E"
  fire: "#FF6A00"
typography:
  display:
    fontFamily: Bubble letters (the five-row cells of BlockLetters, each cell a glossy ball)
    fontSize: 5 rows of cells, 10.5px cells for the menu title
    fontWeight: 700
    lineHeight: 1
  digits:
    fontFamily: Rounded block digits (the same cells, one colour)
    fontSize: 5px cells on the clock, 4.4px on the score
    fontWeight: 700
    lineHeight: 1
  title:
    fontFamily: Arial Rounded MT Bold, then Varela Round, Nunito, Segoe UI Black, Verdana, DejaVu Sans, SansSerif
    fontSize: 26px
    fontWeight: 700
    lineHeight: 1.2
  label:
    fontFamily: Same as title
    fontSize: 21px
    fontWeight: 700
    lineHeight: 1.2
  body:
    fontFamily: Same as title
    fontSize: 17px
    fontWeight: 700
    lineHeight: 1.3
  small:
    fontFamily: Same as title
    fontSize: 14px
    fontWeight: 700
    lineHeight: 1.3
rounded:
  button: 0.42 of the button height
  card: 22px to 30px
  chip: 18px
  pill: half the pill height
spacing:
  edge: 12px
  gap: 8px to 10px
  button-height: 54px
  button-step: 66px
  hud-top: 64px
  hud-bottom: 514px
components:
  menu-button:
    backgroundColor: "{colors.mint}"
    textColor: "{colors.card}"
    rounded: "{rounded.button}"
  menu-button-lit:
    backgroundColor: "{colors.mint}"
    textColor: "{colors.card}"
    rounded: "{rounded.button}"
  button-off:
    backgroundColor: "{colors.locked}"
    textColor: "{colors.muted}"
  card:
    backgroundColor: "{colors.card}"
    textColor: "{colors.ink}"
    rounded: "{rounded.card}"
  card-heading:
    textColor: "{colors.grape}"
  hud-chip:
    backgroundColor: "{colors.card}"
    textColor: "{colors.ink}"
    rounded: "{rounded.chip}"
  hud-chip-chosen:
    backgroundColor: "{colors.sunny}"
    textColor: "{colors.ink}"
    rounded: "{rounded.chip}"
  hud-chip-locked:
    backgroundColor: "{colors.locked}"
    textColor: "{colors.muted}"
    rounded: "{rounded.chip}"
  clock-low:
    backgroundColor: "{colors.coral-soft}"
    textColor: "{colors.coral}"
  exit-open:
    backgroundColor: "{colors.mint-soft}"
    textColor: "{colors.forest}"
  boss-vulnerable:
    backgroundColor: "{colors.sunny}"
    textColor: "{colors.ink}"
  hint-pill:
    backgroundColor: "{colors.sunny}"
    textColor: "{colors.ink}"
    rounded: "{rounded.pill}"
  error-pill:
    backgroundColor: "{colors.coral}"
    textColor: "{colors.card}"
    rounded: "{rounded.pill}"
  ready:
    textColor: "{colors.forest}"
  problem:
    textColor: "{colors.coral}"
  key-badge:
    backgroundColor: "{colors.ink}"
    textColor: "{colors.card}"
---

## Overview

Nangor Blast is a 3D window game made for children (bonus B01, task G-06). It looks like a box of toys on a snowy island: soft round models, bright colours on a light blue sky, and big chunky buttons that stand up from the screen like keys. The terminal view was removed on 23 November 2026 with the course assistant's agreement, so this file describes the window only.

- Bright, soft colours on a sky gradient. Navy ink and navy outlines keep every word readable on any colour.
- Every model is built in code (`view/gui/Toys.java`) and every icon is drawn in code (`view/gui/IconArt.java`). No image, model, font, or sound file is shipped.
- Colour never stands alone. Every state also has a word, an icon, or a shape: `Exit locked` with a closed door, `Bomb Mantis now!`, a lock on the Remote chip, empty hearts.
- The characters are original: Deeper in a parka, round blob enemies with horns, Hatchlings in egg shells, and a purple Mantis with a crown. Nothing is copied from another game.

The frontmatter tokens are the source of every value. In code, the 2D colours live in `view/gui/GuiPalette.java`, the 3D colours in `view/gui/Toys.java`, the outfits in `view/gui/AvatarLook.java`, and the text sizes in `view/gui/Widgets.java`.

## Colors

The 2D layer (buttons, cards, HUD):

| Role | Token | Used for |
| --- | --- | --- |
| Sky | `{colors.sky-top}` to `{colors.sky-bottom}` | The gradient behind every screen |
| Card | `{colors.card}` | Panels, HUD chips, pills, number badges |
| Ink | `{colors.ink}` | Text on cards |
| Outline | `{colors.outline}` | The rim of every button and card, and the outline of white text |
| Muted | `{colors.muted}` | Secondary hints, locked text, `Exit locked` |
| Buttons | `{colors.mint}`, `{colors.sky}`, `{colors.orange}`, `{colors.coral}`, `{colors.grape}`, `{colors.pink}` | Menu buttons in this order, so every choice has its own colour |
| Highlight | `{colors.sunny}` | The glow of the lit button, the chosen bomb chip, hint pills, vulnerable Mantis |
| Good | `{colors.mint}`, `{colors.mint-soft}`, `{colors.forest}` | Open exit, a map that is ready to play |
| Danger | `{colors.coral}`, `{colors.coral-soft}` | Errors, low time (under 60 seconds), Map Maker problems |
| Heading | `{colors.grape}` | Headings inside cards (How to Play, the Map Maker legend) |
| Locked | `{colors.locked}` | The Remote Bomb chip before the Remote Detonator is found |

The 3D world:

| Thing | Token | Look |
| --- | --- | --- |
| Floor | `{colors.floor}`, `{colors.floor-shade}` | A soft checker of snow tiles |
| Ice | `{colors.ice}` | Pale blue tiles with white streaks |
| Walls | `{colors.wall}`, `{colors.wall-border}` | Rounded blocks with a snow cap. The outer ring is darker |
| Destructible Block | `{colors.crate}` | A wooden crate with straps |
| Reinforced Block | `{colors.steel}` | A riveted steel box |
| Bombs | `{colors.bomb-normal}`, `{colors.bomb-pumped}`, `{colors.bomb-remote}` | See Shapes |
| Normal Enemy | `{colors.enemy}`, `{colors.enemy-chasing}` | A blob with horns. Redder with an angry face while it chases |
| Hatchling | `{colors.hatchling}` | A small pink creature in an egg shell |
| Mantis | `{colors.mantis}` | A purple insect with a crown and hooked scythe arms |
| Attack warning | `{colors.warning}` | A see-through tile with a `!` above it |
| Explosion | `{colors.fire}` | Bright puffs of fire with a yellow core |

A colour never changes role. Green is never used for an enemy, and red is never used for something safe.

## Typography

- Big titles (NANGOR BLAST, PAUSED, YOU WIN, GAME OVER) use `display`: the five-row cells of `view/BlockLetters.java`, each cell drawn as a glossy ball, the letters in rainbow colours that bob a little.
- The clock and the score use `digits`, the same cells in one colour.
- All other text is drawn by Java AWT with the first rounded bold font the computer has, in the order of `typography.title.fontFamily`, and kept as textures. Sizes are `title` 26, `label` 21, `body` 17, and `small` 14. A button label is 0.4 of the button height.
- White text on a coloured button always has a navy outline. Text on a white card is `{colors.ink}`.
- In-game text is English and ASCII only. A How to Play line is at most 76 characters, and the page at most 19 lines (`ScreenPainterTest` checks the real file).

## Layout

The reference size is 1024 x 576. The 2D layer scales as a whole to the window with a fixed aspect ratio. The sky fills the whole window, so a window of another shape shows more sky instead of black bars. The window opens at the largest half step of the reference size (1, 1.5, 2) that fits 80 percent of the screen, or smaller on a small screen. The numbers live in `GuiLayout`, `HudPainter`, `MakerPainter`, and `ScreenPainter`.

| Screen | Arrangement at the reference size |
| --- | --- |
| Main menu | Bubble title on top. The cast on an island on the left. Buttons on the right (x 600, 360 x 54, 66 apart) with the choice hint under them. The outfit picker at the bottom left |
| Game | HUD cards along the top (Deeper, clock, score). The board in 3D between y 64 and y 514. Bomb chips at the bottom left, goal chips at the bottom right, the hint pill above them |
| Pause | The frozen game under a 50 percent scrim. A white card with PAUSED and the buttons. The key list below it |
| Map Maker | The map in 3D on the left 64 percent, between y 62 and y 500. A side card on the right with the cursor, the tile under it, the status, the legend, and the problems. The last message and the key list under the map. Its menu is a card of buttons over a 45 percent scrim |
| How to Play | One white card with the page, and a yellow pill to go back |
| WIN and GAME OVER | Bubble title, one sentence in a pill, the cast on the island, the final score card, and a pill with the keys |

The window keys (`M sound: on`, `F11 fullscreen`) are in the bottom right corner of the menu, How to Play, and end screens, and under the pause card.

## Elevation & Depth

The window has real depth, drawn in three layers every frame.

1. **Sky.** A vertical gradient.
2. **3D scene.** A perspective camera looks down at 52 degrees on the board (60 in the Map Maker, so every tile is easy to aim at) and is framed so the whole board fits between the HUD bars. A soft blue ambient light, a warm key light from above, a cool fill light, and up to five point lights from explosions and bomb sparks. Characters, bombs, and Power-Ups cast a soft round shadow.
3. **2D layer.** Buttons, cards, chips, and pills are extruded 3D keycaps, 16 px deep with a bevelled front edge, seen through an orthographic camera and lit from the top left. The side of a key shows below its face as a lip, a soft shadow sits under it, and the upper part of the face has a gloss.

- **Scrims.** Pause darkens the game by 50 percent, the Map Maker menu by 45 percent.
- **Inside one tile.** The depth buffer keeps the order. See-through things (Power-Up bubbles, attack warnings, the fill of the Map Maker cursor) are drawn last.

## Shapes

- Everything is round. Models are made of balls, capsules, cones, and rounded boxes, with no sharp corners.
- Buttons are pills (`{rounded.button}`) with a 2.5 px navy rim. Cards use `{rounded.card}`, chips `{rounded.chip}`, and hint pills `{rounded.pill}`.
- The three bombs differ in shape as well as colour: plain and round (Normal), bigger with a white band and a plus sign (Pumped), and with an antenna and a screen (Remote).
- A Power-Up floats in a see-through bubble on a coloured base, each type with its own icon inside.
- The exit is an igloo. Its wooden door is locked until every enemy is defeated, then the doorway glows green and an arrow bobs above it.
- The Map Maker cursor is a thick glowing yellow frame with a see-through yellow fill and a bead on each corner, and a big green arrow bobs above it.

## Components

- **Menu button.** A coloured key per option, its number on a white badge, an icon read from the label (play, book, pencil, door, restart, home, save, folder, star, check, cross), and the label in white with a navy outline. The number keys choose. Up and Down light another button, and Enter chooses the lit one.
- **Lit button.** Stands up 4 px, its face gets lighter, three soft yellow glow rings surround it, and a band of light sweeps across it every 2.6 seconds.
- **Off button or chip.** The face fades 70 percent towards `{colors.locked}`, without gloss, and its text is `{colors.muted}`.
- **Card.** A white keycap with ink text, used for HUD values, the Map Maker side card, and the pause and How to Play pages. Headings inside use `card-heading`.
- **HUD.** Top left: Deeper's coat colour, hearts for up to five lives (a full red heart or an empty outline), the bomb key with the capacity, and the flame with the range. Top middle: the clock in `digits`, which turns `clock-low` and bounces under 60 seconds. Top right: the score with a star. Bottom left: the three bomb types with their keys. The chosen one is lit, and Remote shows a lock until it is found. Bottom right: enemies left, the state of Mantis (`Mantis guarded`, `Bomb Mantis now!` bouncing on yellow, `Mantis beaten`), and the exit (`Exit locked`, or `Exit open!` lit on mint).
- **Hint pill.** One yellow pill above the bottom chips with the most urgent thing: an attack is coming, Mantis is vulnerable, the exit is open, or time is low.
- **Key badge.** A navy disc with a white letter: the key to press.
- **Outfit picker.** A white card with the coat colour, the outfit's name, and two arrows, under the line `Left / Right: pick your outfit`.
- **Error pill.** A coral pill with white text under the menu, for example `'9' is not a menu option. Press 1-4.`

### Avatars and cast

Deeper wears one of four outfits from `AvatarLook`. Only the look changes, never a rule.

| Outfit | Coat | On the hood |
| --- | --- | --- |
| Glacier Scout | Yellow | Goggles, and a backpack |
| Polar Bear | Light blue with a cream hood | Round ears |
| Penguin | Navy | An orange beak |
| Arctic Fox | Orange | Pointed ears with white tips |

Each state shows in the model as well as in the HUD. Deeper blinks while it cannot be hurt (F01.2.4). Mantis raises its scythes before a strike, and while vulnerable it droops, flashes, and has dizzy stars above its head. On the island Deeper waves on the menu, jumps under confetti on WIN, and stands sad under a rain cloud on GAME OVER.

### Motion

- Motion is short and never changes where something is. A step glides for 0.18 seconds (Deeper, Mantis) or 0.28 seconds (enemies). A respawn does not glide.
- Effects last 0.35 seconds: a puff where something disappears or hatches, sparkles for a pickup, and a burst for a hurt or a strike.
- Characters bob and sway while they stand, Power-Ups turn in their bubbles, title letters bob, and snow falls.
- Panels spring into place in 0.3 seconds from 22 px lower, with a small overshoot (`swingOut`).
- During Pause the game behind the card does not move. Only the lit button keeps its shine.

### Sound

Every sound is a recipe in `view/gui/Sfx.java`, synthesised as 22,050 Hz mono in a chip-tune style. There is no music.

| Level | Sounds |
| --- | --- |
| Quiet, because they repeat | Step, slide, cursor, outfit change |
| Medium | Menu choices, error, bomb placed, pickup, hatch, countdown, editor tile |
| Loud, because they matter | Explosion, hurt, Mantis strike and defeat, exit open, WIN and LOSE jingles |

One kind of sound plays once per frame, however many tiles caused it. Repeated sounds vary slightly in pitch. Every sound has a visible counterpart, so the game can be played muted.

## Do's and Don'ts

- **Do** take 2D colours from `GuiPalette` and 3D colours from the constants in `Toys`, never a raw value in a painter. When a role changes, update this file's frontmatter too.
- **Do** pair every colour-coded state with a word, an icon, or a shape.
- **Do** build new models from the shapes in `Toys` (balls, capsules, cones, rounded boxes), round and chunky, and keep them original.
- **Do** number every menu option. Up/Down plus Enter then work through `MenuFocus` with no extra code.
- **Do** take legend symbols from `map/MapSymbol.java`, so map files, the Map Maker, and How to Play never differ.
- **Do** give every new sound a visible counterpart, and keep M and F11 free, because the window uses them.
- **Do** check a changed screen with `./gradlew guiPreview` at 800 x 600, 1024 x 576, and 1920 x 1080.
- **Don't** add image, model, font, or sound files. Draw them in code.
- **Don't** put text on the 3D board without a card, a pill, or an outline behind it.
- **Don't** reimplement game rules in a view. Views read only `GameSnapshot` and `MapMakerFrame`.
- **Don't** let text run past its card. Measure it with `GuiCanvas.width` and wrap it with `Widgets.wrap`.
- **Don't** use emoji. Use an icon from `IconArt`.
