# Jade Transmutável 0.2 — NeoForge 1.21.1
Minecraft 1.21.1 · NeoForge 21.1.269 · Java 21.

## Controls
- **R** opens the circular form HUD. Move the mouse over a form and click to choose it.
- **'** toggles Vein Miner (Iron level and above).
- The held heart auto-switches to pickaxe/axe/shovel when mining matching blocks and to sword when a living target is hit.
- Form changes and tier upgrades play a one-second morph animation; attacks/mining are locked while it is playing.

## Material tiers and visuals
Moonwood → Stone → Copper → Iron → Gold → Diamond → Netherite.
Each tier and each form has its own animated pixel-art state in the living-jade atlas. The heart pulses slowly while idle and glows/pulses faster while active.

## Forms
Sword, scythe, pickaxe, axe, shovel, energy bow, Poseidon-style thrown trident, spear, living shield.
The energy bow creates flaming energy arrows and needs no ammunition. The trident is physically thrown, creates a slowing earth-bloom after 2.5 seconds and re-forms in the launch hotbar slot. Vein Miner extracts only adjacent identical blocks (it never mixes stone and deepslate).

## Armor sets
- Dragon Vine set (chestplate, leggings, boots): full set grants Creative-style flight.
- Living Hoverboard set (chestplate, leggings, boots): sprint acceleration and passive regeneration scaling with Netherite-heart kills.
- Moonshroom Soup gives nutrition and night vision.

## Crafting
The heart uses Green Jade in the center, Moon Sap in the cross and Moonwood in the corners. Upgrades use the heart in the center, Moon Sap in the cross and the next tier's material in the corners. The six armor pieces and the Moonshroom Soup have recipes in the recipe folder.

## Build
Use JDK 21 with Gradle 9.2.1: `gradle clean build`. GitHub Actions also compiles every commit.
