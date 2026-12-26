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

## Android Port

A native Android (Kotlin) port lives in the `android/` directory.

### Features
- Faithfully reproduces both classic mazes (`4` levels), ghost AI (`FOLLOW`, `AROUND`, `FLEE`, `DEAD`), scoring, lives, and all retro vector graphics and MP3 audio effects.
- Resolution-independent scaling for both **Portrait** and **Landscape** screens.
- **Swipe gestures**, a toggleable translucent **on-screen D-pad**, and hardware keyboard/D-pad support.
- Persistent high scores (`SharedPreferences`), pause/resume lifecycle handling, and fixes for the original case-sensitive audio paths and Level 2 maze bounds.

### Build & Install

Requires JDK 17+ and Android SDK (API 35):

```bash
cd android
./gradlew testDebugUnitTest assembleDebug
```

Install the generated debug APK on a connected device or emulator:

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

