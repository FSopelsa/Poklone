# Singularity game asset

This folder is a self-contained game copy of the user's Codex pet:

- pet id: `singularity`
- format: Codex pet v2
- atlas: 8 columns by 11 rows
- cell size: 192 by 208 pixels

The original WebP was losslessly converted to PNG so Java 21's built-in
`ImageIO` can load it without a third-party WebP dependency. The installed pet
under `.codex/pets/singularity` is not read or changed at runtime.
