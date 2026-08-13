# Poklone

Poklone is an original creature-battling game and Java/OOP learning project.
The current proof of concept combines a small top-down Java2D map with the
existing turn-based battle domain. The first animated encounter is Singularity,
a user-created Codex pet imported as a game-local sprite atlas.

The project is inspired by the creature-battling genre, but it does not use
Pokémon characters, names, world-building, or assets.

## Current status

The visual exploration slice is implemented and runnable:

- 15-by-10 top-down map rendered with dependency-free Java Swing/Java2D
- keyboard movement, boundaries, tree collision, and NPC collision
- animated Singularity encounter using the real Codex pet v2 sprite atlas
- proximity prompt followed by an interactive graphical battle
- health bars, battle log, keyboard and mouse move selection, victory/defeat
- Singularity remains on the map after battle with a defeated animation
- `R` resets the encounter for a rematch
- original console battle retained through `--console`
- deterministic terminal smoke demo retained through `--demo`
- 11 passing tests covering domain rules, exploration, atlas geometry,
  animation timing, console behavior, and headless rendering of both scenes

## Run the visual game

Requirements:

- JDK 21 or newer
- Maven 3.9 or newer

From the project root in PowerShell:

```powershell
mvn.cmd clean package
java -jar target/Poklone-1.0-SNAPSHOT.jar
```

Controls:

| Context | Input | Action |
| --- | --- | --- |
| Map | `WASD` or arrow keys | Move one tile |
| Map | `E`, `SPACE`, or `ENTER` | Challenge adjacent Singularity |
| Map | `R` | Reset the encounter after battle |
| Battle | `1` / `2` or mouse | Select a move |
| Battle result | `ENTER` | Return to the map |

The original console version is still available:

```powershell
java -jar target/Poklone-1.0-SNAPSHOT.jar --console
```

The non-interactive smoke demo remains useful for CI and quick checks:

```powershell
java -jar target/Poklone-1.0-SNAPSHOT.jar --demo
```

Run all tests with:

```powershell
mvn.cmd test
```

## Gameplay flow

```mermaid
flowchart TD
    A[Explore Verdant Crossing] --> B[Approach Singularity]
    B --> C[Press E or SPACE]
    C --> D[Create a Battle using the existing domain model]
    D --> E[Select Nudge or Vine Snap]
    E --> F[Resolve player and opponent attacks]
    F --> G{Someone fainted?}
    G -- No --> E
    G -- Player won --> H[Return to map with defeated Singularity]
    G -- Player lost --> I[Return to map and retry]
    H --> J[Press R for a rematch]
    J --> A
    I --> A
```

## Architecture

Rendering stays outside the battle domain. Swing owns the window and drawing;
the same `Battle`, `Creature`, `Move`, and result objects still power terminal
and graphical play.

```mermaid
classDiagram
    Main --> VisualGame
    Main --> ConsoleGame
    VisualGame --> GamePanel
    GamePanel --> ExplorationModel
    GamePanel --> PetSpriteSheet
    PetSpriteSheet --> PetAnimation
    GamePanel --> Battle
    ConsoleGame --> Battle
    Battle --> Trainer
    Trainer --> Creature
    Creature "1" o-- "1..*" Move
    Battle --> TurnResult
    TurnResult "1" o-- "1..2" AttackResult
```

Main responsibilities:

- `domain`: rendering-independent creature and battle rules
- `application`: starter content and the original console adapter
- `visual.ExplorationModel`: map positions, collision, proximity, encounter state
- `visual.PetSpriteSheet`: validates and slices any Codex pet v2 atlas
- `visual.GamePanel`: map/battle presentation plus keyboard and mouse input
- `visual.VisualGame`: creates the desktop window

## Singularity asset import

The installed pet at `C:\Users\F\.codex\pets\singularity` is never changed.
Its WebP atlas was losslessly converted to PNG and copied under:

```text
src/main/resources/assets/pets/singularity/
|-- pet.json
|-- spritesheet.png
`-- README.md
```

The PNG conversion lets standard Java `ImageIO` load it without adding a WebP
library. The atlas remains 1536 by 2288 pixels: 8 columns by 11 rows of
192-by-208 cells. `PetAnimation` maps the approved idle, locomotion, waiting,
waving, failed, working, and review rows with their original frame timings.

Other visuals can use the same architecture:

1. A single PNG/JPEG can be drawn as a static map or battle portrait.
2. A regular grid atlas can be supported by supplying its cell size and frame
   order to a small atlas reader.
3. Another Codex v2 pet can reuse `PetSpriteSheet` immediately after being
   copied into resources and loaded by resource path.

See [docs/ASSET_IMPORT.md](docs/ASSET_IMPORT.md) for the asset workflow and
[docs/PROJECT_PLAN.md](docs/PROJECT_PLAN.md) for the updated milestones.

## Project structure

```text
src/main/
|-- java/se/poklone/
|   |-- Main.java
|   |-- application/
|   |-- domain/
|   `-- visual/
|       |-- ExplorationModel.java
|       |-- GamePanel.java
|       |-- PetAnimation.java
|       |-- PetSpriteSheet.java
|       `-- VisualGame.java
`-- resources/assets/pets/singularity/
    |-- pet.json
    |-- spritesheet.png
    `-- README.md
```

## Verification

The implementation is checked with:

```text
mvn.cmd clean package       -> compile, tests, executable JAR
Tests                        -> 11 passed, 0 failed
GamePanelTest                -> renders map.png and battle.png headlessly
java -jar ... --demo        -> deterministic terminal victory
java -jar ... --console     -> original interactive terminal mode
```
