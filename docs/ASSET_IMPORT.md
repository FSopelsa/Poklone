# Importing creature artwork

Game assets belong under `src/main/resources/assets/` and must be loaded as
classpath resources. Runtime code must not depend on an absolute path in a
developer's home folder.

## Codex pet v2 atlases

Singularity demonstrates direct reuse of a Codex pet v2 atlas:

- atlas size: 1536 by 2288 pixels;
- grid: 8 columns by 11 rows;
- cell size: 192 by 208 pixels;
- rows 0-8: standard animations;
- rows 9-10: look directions.

`PetSpriteSheet` validates those dimensions and slices frames. `PetAnimation`
contains the standard row numbers and timings. Another imported v2 pet can use
the same loader after its PNG atlas is copied into resources and loaded from a
new classpath path.

Java 21's built-in `ImageIO` has no WebP reader. Convert a source WebP atlas
losslessly to PNG during import, and retain `pet.json` beside it as provenance.
Do not change the user's installed Codex pet.

## Static PNG and JPEG artwork

A single PNG or JPEG is enough for a static map sprite, portrait, background,
or placeholder:

1. use PNG when transparency matters;
2. copy the file below `src/main/resources/assets/`;
3. load it with `Class.getResourceAsStream` and `ImageIO.read`;
4. draw it with `Graphics2D.drawImage`.

Animation needs either separate frame files or a documented sprite-atlas grid.
Keep visual identity separate from `Creature` battle state so artwork can be
replaced without changing domain rules.
