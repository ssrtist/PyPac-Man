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

### Features (Version 2.0)
- Faithfully preserves 100% of the original mazes (`4` levels), ghost AI (`FOLLOW`, `AROUND`, `FLEE`, `DEAD`), scoring, lives, and MP3 audio effects.
- Brief retro launch splash screen with game credits and segmented loading bar.
- Strictly centered `4:3` playfield framed by a subtle, non-distracting midnight-navy blueprint grid and thin arcade bezel.
- Solid-filled yellow **PC-Boy** and solid-filled red/green ghosts with directional eyes (matching the original 1992 Pascal `FLOODFILL`).
- Swipe-anywhere steering, **double-tap to pause/unpause**, floating `SFX` toggle, persistent high scores, and hardware keyboard/D-pad support.

> The cleaned-up vanilla outline edition (**Version 1.0**) is preserved for nostalgic reference on branch `v1-vanilla` and tag `v1.0-android`.

### Download Prebuilt APKs
- **Version 2.0 (Latest):** [`dist/PC-Boy-v2.0-android.apk`](https://github.com/ssrtist/PyPac-Man/raw/v2.0-android/dist/PC-Boy-v2.0-android.apk)
- **Version 1.0 (Vanilla Pristine):** [`dist/PC-Boy-v1.0-android.apk`](https://github.com/ssrtist/PyPac-Man/raw/v1.0-android/dist/PC-Boy-v1.0-android.apk)

### Build & Install from Source

Requires JDK 17+ and Android SDK (API 35):

```bash
cd android
./gradlew testDebugUnitTest assembleRelease
```

Install the generated APK on a connected device or emulator:

```bash
adb install app/build/outputs/apk/release/app-release.apk
```


