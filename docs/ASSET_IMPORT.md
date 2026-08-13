# Importing visual assets

The current renderer supports both simple Java2D placeholders and animation
atlases. Assets should be copied into `src/main/resources/assets/` so Maven
packages them inside the executable JAR. Runtime code must load them through a
classpath resource path rather than an absolute path on one computer.

## Codex pet v2 atlases

A v2 Codex pet uses this fixed layout:

- atlas: 1536 by 2288 pixels;
- grid: 8 columns by 11 rows;
- cell: 192 by 208 pixels;
- rows 0-8: standard animations;
- rows 9-10: look directions.

`PetSpriteSheet` validates those dimensions and can load any imported v2 pet:

```java
PetSpriteSheet pet = PetSpriteSheet.load(
        "/assets/pets/another-pet/spritesheet.png"
);
```

Keep the copied `pet.json` beside the atlas so the asset's identity and source
metadata remain visible. Java does not currently parse the JSON at runtime.

WebP is not supported by Java 21's built-in `ImageIO`, so the current prototype
uses a lossless PNG conversion during asset import. Do not make the game read
directly from `.codex/pets`: packaged builds must remain self-contained.

## Single images

For a static picture:

1. Prefer PNG for transparency or JPEG for an opaque photograph.
2. Copy it into a named folder under `src/main/resources/assets/`.
3. Load it with `Class.getResourceAsStream` and `ImageIO.read`.
4. Draw it through `Graphics2D.drawImage` at the desired map or battle size.

A single picture is enough for a battle portrait. Animation requires either
separate frame files or a documented atlas layout.

## Adding another creature

Keep these concerns separate:

- visual identity: resource path and sprite/portrait renderer;
- battle identity: `Creature`, elemental type, health, and moves;
- encounter identity: map position and interaction rules.

This prevents a particular image format from leaking into battle rules and
makes later migration from Swing to LibGDX possible without rewriting the
domain model.

