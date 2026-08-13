# Singularity game asset

This folder contains a game-local copy of the user's Codex pet:

- source pet id: `singularity`
- source manifest: `C:\Users\F\.codex\pets\singularity\pet.json`
- source atlas: `C:\Users\F\.codex\pets\singularity\spritesheet.webp`
- imported atlas: `spritesheet.png`
- atlas contract: Codex pet v2, 8 columns by 11 rows, 192 by 208 pixels per cell

The PNG is a lossless format conversion so Java's built-in `ImageIO` can load
the asset without a third-party WebP dependency. The installed Codex pet is not
read at runtime and can be moved or removed without breaking the packaged game.

