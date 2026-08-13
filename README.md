# Poklone

Poklone is an original creature-battling game and Java/OOP learning project.
The current desktop prototype has a small practice room: move through a tile
map, collide with walls, find the animated Singularity encounter, battle or
catch it with a two-creature party, then return to the room. A terminal battle adapter
remains available for debugging and accessibility.

The project is inspired by the creature-battling genre, but it does not use
Pokemon characters, names, world-building, or assets.

## Current status

- Java 21 release target; runs with any installed JDK 21 or newer
- Swing room UI with WASD/arrow/button movement, walls, and one encounter
- Imported Codex pet v2 atlas renders Singularity on the map and in battle
- Singularity uses idle, waiting, and defeated animation rows from the atlas
- Quiet looping room music plus movement, collision, encounter, battle, and outcome sounds
- Shared `Sound: on/off` control; missing audio devices degrade without stopping the game
- Swing and terminal battles with party selection and voluntary switching
- Catch attempts in both adapters; lower-health creatures are easier to catch
- Caught creatures join the persistent player party after returning to the map
- Forced player replacement and automatic opponent replacement after fainting
- `GameSession` owns the player's persistent party, world position, and
  exploration/battle transitions
- Attack, defence, speed, elemental effectiveness, and speed-based turn order
- Deterministic `--demo` mode for smoke testing
- 46 passing JUnit tests across domain, application, console, assets, and Swing layers

## Gameplay loop

```mermaid
flowchart TD
    A[Explore practice room] --> B{Walk onto Singularity's tile?}
    B -- No --> A
    B -- Yes --> C[Start party battle]
    C --> D[Choose move, switch, or catch]
    D --> E[Resolve ordered battle events]
    E --> I{Creature caught?}
    I -- Yes --> J[Add creature to player party]
    J --> H
    I -- No --> F
    F{Active creature fainted?}
    F -- Reserves remain --> G[Choose or auto-select replacement]
    G --> D
    F -- Party defeated --> H[Return to room]
    F -- No --> D
    H --> A
```

Damage is `max(1, round(power * attack / defence * effectiveness))`. Fire,
water, and grass form a 1.5/0.75 effectiveness triangle; normal and matching
types are neutral. Faster creatures attack first and the player wins speed ties.

Catch chance is 15% at full health and rises linearly toward 90% as health
approaches zero. A failed catch consumes the player's turn and lets the
opponent attack; a successful catch ends the encounter.

## Architecture

```mermaid
flowchart LR
    Main --> SwingGame --> GamePanel
    GamePanel --> WorldPanel
    GamePanel --> BattlePanel
    WorldPanel --> GameSession
    BattlePanel --> GameSession
    GameSession --> WorldMap
    GameSession --> Battle
    ConsoleGame --> GameContent --> Battle
    Battle --> Trainer --> Creature
```

- `domain` contains renderer-independent battle and map rules. `Battle` owns
  active party slots; `TurnResult` exposes ordered `BattleEvent` values.
- `application.GameSession` owns cross-screen state and transitions.
  `GameContent` creates fresh built-in creatures, parties, and the practice map.
- `ui.swing.GamePanel` switches between `WorldPanel` and `BattlePanel`.
  Neither UI class decides battle outcomes or collision rules.
- `ui.swing.AudioPlayer` keeps Java Sound playback behind an injectable adapter;
  tests use silent or recording implementations instead of desktop audio hardware.
- `ui.swing.PetSpriteSheet` validates and slices the imported 1536x2288 Codex
  pet atlas; `WorldPanel` and `BattlePanel` only select animation state and draw it.
- `ConsoleGame` is a second adapter over the same battle model.

This Swing world is deliberately a mechanics prototype. It validates movement,
collision, encounters, and screen transitions before committing to LibGDX,
JavaFX, a map editor, or an asset pipeline.

## Placeholder audio

Audio files live under `src/main/resources/audio/` and ship inside the JAR.
Current music comes from Not Jam Music Pack 2; effects come from 8-Bit Sound
Effect Pack Vol. 001. Both are CC0. Exact authors, original filenames, links,
and licenses are recorded in `src/main/resources/audio/LICENSES.md`.

## Singularity artwork

The installed pet under `C:\Users\F\.codex\pets\singularity` is not modified
or read at runtime. A game-local copy lives under
`src/main/resources/assets/pets/singularity/`, so packaged builds are
self-contained. The source WebP was losslessly converted to PNG because Java
21's built-in `ImageIO` does not include a WebP decoder.

The reusable loader expects a Codex pet v2 atlas: 8 columns by 11 rows,
192-by-208 pixel cells, and a total size of 1536 by 2288 pixels. See
[`docs/ASSET_IMPORT.md`](docs/ASSET_IMPORT.md) for adding other pets or static
PNG/JPEG artwork.

## Run and verify

From the project root in PowerShell:

```powershell
.\run.cmd
.\run.cmd --console
.\run.cmd --demo
.\mvn.cmd test
.\mvn.cmd clean package
```

The desktop UI is the default. `run.cmd` launches from `target\classes`, so a
running game does not lock the packaged JAR. The scripts use `POKLONE_JAVA_HOME`
when set, otherwise `JAVA_HOME`, otherwise Java from `PATH`. The installed JDK
must be version 21 or newer; compilation still targets Java 21 bytecode. To be clear, 
the project does not require Maven or any IDE to run, but Maven is used for 
dependency management and testing. Be sure to check this if problems arise on a new machine!

## Project layout

```text
src/main/java/se/poklone/
|-- Main.java
|-- application/        GameContent, GameSession, console adapter
|-- domain/             battle, party, event, stats, and world-map rules
`-- ui/swing/           room, battle, card transition, desktop launcher

src/main/resources/
|-- assets/pets/        imported creature artwork and metadata
`-- audio/              CC0 music and sound effects

src/test/java/se/poklone/
|-- application/        session transitions, content isolation, demo
|-- domain/             battle/party/map contracts
`-- ui/swing/           component-level room and battle flows
```

See [`docs/NEXT_STEPS.md`](docs/NEXT_STEPS.md) for the recommended expansion
order and [`docs/PROJECT_PLAN.md`](docs/PROJECT_PLAN.md) for milestone decisions.

## Verification snapshot

```text
Tests                 -> 46 passed, 0 failed against the Java 21 release target
.\run.cmd --demo      -> completes with "You won the practice battle!"
```
