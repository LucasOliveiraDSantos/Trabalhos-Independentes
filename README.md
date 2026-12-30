# Jade Transmutável 0.2.0 — Texture QA build

Minecraft 1.21.1 · NeoForge 21.1.269 · Java 21.

## Texture QA
A second Creative Mode tab named **Jade Transmutável — Teste de Texturas** now contains a separate item for every material/form/state sprite (126 items) and every supporting item/block/armor icon texture. This makes every PNG directly inspectable in an inventory and in item frames.

The texture source sprite sheet is stored at `assets/source/jade_sprite_source.png`. Before Gradle packages resources, `scripts/prepare_textures.py` generates independent 16x16 animated PNGs and individual `.mcmeta` files for each texture. The build also generates separate block PNGs, unique Green Jade and Moon Sap sprites, the Jade Trident projectile sprite, armor layer files and the crisp circular HUD backing.

## Controls
- **R** opens the form wheel.
- **Shift + right-click** cycles armor mode: Basic / Dragon / Hoverboard. It no longer cycles the tool form.
- **'** toggles Vein Miner.

## Build
Run `python -m pip install Pillow && python scripts/prepare_textures.py`, then `gradle clean build` with JDK 21.
GitHub Actions performs the texture-generation step before Gradle automatically.
