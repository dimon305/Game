# Тихая долина — Pixel RPG (Android)

A landscape pixel-art farming and exploration RPG prototype for Android.

## Current gameplay
- Explore a scrolling 72 × 54 tile valley with a village, river, farm, forest and a locked mine entrance.
- Meet villagers and complete the guided first farming quest.
- Hoe soil, plant seeds, water crops and harvest turnips after a few in-game days.
- Carry resources in an inventory, switch tools, manage energy and health.
- Progress is saved locally on the device.
- Touch D-pad controls, action button, inventory and tool switching. Keyboard controls are supported too.

The game uses a low-resolution canvas renderer with nearest-neighbour scaling for a crisp pixel look. The current graphics are drawn from original pixel primitives in the game renderer; they are not a 60 MB imported texture pack.

## Build APK
GitHub Actions workflow: **Forest Quest Android APK**.

Open **Actions → Forest Quest Android APK → latest successful run → Artifacts → forest-quest-debug-apk** and download the ZIP. Extract it and install the APK on Android.

## About APK size
The project is being expanded for real gameplay and assets. It is not padded with empty files just to hit a size target: a larger APK should come from real sprite sheets, music, sound effects, maps, dialogue and additional content.
