# Pyth-Man
Simple Pac-man clone originally coded in PASCAL decades ago. Used Deepseek AI to help convert to Python. Got a decent start out of it.

## Installation
Pyth-Man is tested on Windows and MacOS (Mac Mini M4) with **python = 3.12, = 3.13.**.

```bash
pip install pygame
```

```bash
git clone https://github.com/ssrtist/pyth-man.git
```

## Run

```bash
$ cd pyth-man
$ python pyth-man
```

## Android Port (PC-Boy)

A native Android (Kotlin) port named **PC-Boy** (after the original 1992 Pascal game) lives in the `android/` directory.

### Features (Version 1.0 — Vanilla Pristine)
- Faithfully reproduces both classic mazes (`4` levels), ghost AI (`FOLLOW`, `AROUND`, `FLEE`, `DEAD`), scoring, lives, original outline sprites, and all MP3 audio effects.
- Centered `4:3` playfield in both **Landscape** and **Portrait** with a solid low-contrast background filling the outer margins.
- Intuitive **swipe-anywhere** steering, **double-tap to pause/unpause**, floating `SFX` mute toggle, and hardware keyboard/D-pad support.
- Persistent high scores (`SharedPreferences`) and clean Android lifecycle handling.

### Build & Install

Requires JDK 17+ and Android SDK (API 35):

```bash
cd android
./gradlew testDebugUnitTest assembleRelease
```

Install the generated APK on a connected device or emulator:

```bash
adb install app/build/outputs/apk/release/app-release.apk
```


