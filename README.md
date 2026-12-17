<p align="center">
  <img src="design/work-hd-0.12.3/mainlogo.svg" width="334" alt="Snakes">
</p>

<h1 align="center">Snakes 3D for Android</h1>

<p align="center">
  <a href="README.md">English</a> · <a href="README_zh-CN.md">简体中文</a>
</p>

<p align="center">
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-30855b?logo=android&logoColor=white">
  <img alt="Java" src="https://img.shields.io/badge/Java-8-b95927">
  <img alt="OpenGL ES 2.0" src="https://img.shields.io/badge/OpenGL_ES-2.0-366995">
  <img alt="Preview" src="https://img.shields.io/badge/Status-Preview-8057ab">
</p>

**Play Nokia’s classic 3D snake game on Android.**

This unofficial native Android port brings *Snakes* from Symbian to Android phones, foldables and tablets. It pairs the original level designs, music and sound effects with high-resolution rendering, a vector interface and one-handed touch controls. No emulator is required.

<p align="center">
  <a href="docs/screenshots/menu.webp"><img src="docs/screenshots/menu.webp" width="24%" alt="Main menu"></a>
  <a href="docs/screenshots/level-select.webp"><img src="docs/screenshots/level-select.webp" width="24%" alt="Level select · Level 36"></a>
  <a href="docs/screenshots/level-opening.webp"><img src="docs/screenshots/level-opening.webp" width="24%" alt="Opening · Level 22"></a>
  <a href="docs/screenshots/gameplay.webp"><img src="docs/screenshots/gameplay.webp" width="24%" alt="Gameplay · 3× multiplier"></a>
</p>

### Tablet screenshots (landscape)

<p align="center">
  <a href="docs/screenshots/tablet-menu.webp"><img src="docs/screenshots/tablet-menu.webp" width="48%" alt="Main menu"></a>
  <a href="docs/screenshots/tablet-level-select.webp"><img src="docs/screenshots/tablet-level-select.webp" width="48%" alt="Level select · Level 36"></a>
</p>
<p align="center">
  <a href="docs/screenshots/tablet-level-opening.webp"><img src="docs/screenshots/tablet-level-opening.webp" width="48%" alt="Opening · Level 31"></a>
  <a href="docs/screenshots/tablet-gameplay.webp"><img src="docs/screenshots/tablet-gameplay.webp" width="48%" alt="Gameplay · 2× multiplier"></a>
</p>

## How to play

Your snake keeps moving. Collect energy before the clock runs out, dodge hunters and steer clear of walls. Following a chain of energy blocks through a channel earns you more points. When time runs short, you’ll have to decide whether that last detour is worth it.

Play through the story or revisit a favorite map in level select. Across the 37 original levels, flat boards give way to waves, rings and honeycomb patterns. What looks like the edge of the board may wrap around to the other side. Switch cameras to see where your next turn will take you.

> [!TIP]
> **Unlock all levels** — On the level selection screen, press and hold the **Select Level** title at the top for **0.6 seconds**. This temporarily unlocks every level, including bonus stages, and reveals map previews without changing your story progress.

## Installation

Check [Releases](https://github.com/MonaziteC/Snakes_3D-Android/releases) for available APKs and release notes. The game requires Android 8.0 (API 26) or later, OpenGL ES 2.0 and a touchscreen.

### Device compatibility

- **Phones and foldable cover screens:** The compact layout stays in portrait. Terrain visibility adjusts to the game window’s aspect ratio.
- **Foldable inner screens and tablets:** The game adapts to wider windows, keeps the HUD clear of system bars and cutouts, and puts virtual buttons on both sides. On eligible large screens it follows the system rotation setting.

## Controls

Use the on-screen buttons or play directly on the game surface.

| Gesture or button | Action |
| --- | --- |
| Swipe left or right | Turn left or right |
| Tap the left or right steering zone | Turn left or right |
| Swipe up or down | Speed up or slow down |
| Double-tap the far left or right edge | Make a sharp turn in that direction |
| Double-tap the center | Use an item |
| Camera button | Change the view |
| Pause button | Pause the game |

## Development status

Most gameplay features and core device layouts are in place. Current work focuses on performance and fidelity to the original.

| Area | Status |
| --- | --- |
| Levels, story, level select and bonus stages | Largely complete |
| Energy channels, scoring, hunters and items | Largely complete |
| 3D terrain, cameras and snake movement | Largely complete |
| Menus, HD HUD, transitions and audio | Largely complete |
| Touch gestures and on-screen controls | Largely complete |
| Device compatibility and large-screen layouts | Largely complete |
| Frame pacing on complex maps and high refresh rates | In progress |

Some animation timings and movement details may still differ from the original. Comparison footage from Symbian devices is welcome.

## Build from source

We recommend Linux or WSL with JDK 21, Android SDK Platform 35, Build-Tools 35.0.0, Bash, zip and unzip. Adjust `ANDROID_HOME` to match your SDK installation.

```bash
git clone https://github.com/MonaziteC/Snakes_3D-Android.git
cd Snakes_3D-Android
export ANDROID_HOME="$HOME/Android/Sdk"
bash build.sh
```

The locally signed debug APK appears in `build/`. See [src](src/) for game code, [assets](assets/) for game data and [res](res/) for Android resources. Tests and regression checks live in [tests](tests/) and [verification](verification/). See the [development guide](docs/development-workflow.md) for the contribution workflow.

## Report a problem

Open an [issue](https://github.com/MonaziteC/Snakes_3D-Android/issues) with the game version, device model, Android version, level, camera view and steps to reproduce. For frame drops, mention whether you were moving straight, turning or crossing to the reverse side of a map. A short recording helps.

## Project credits

**ChatGPT 6.3 Astra** handled most of the development work for the Android port of *Snakes*.

**[MonaziteC](https://github.com/MonaziteC)** coordinated the project and tested the game.

## Rights

This independent, non-commercial fan project is unaffiliated with and is not endorsed by Nokia or the original rights holders. The original names, trademarks, artwork, music, sound effects, maps and other game assets belong to their respective owners. Any license for the project’s code excludes those third-party assets.
