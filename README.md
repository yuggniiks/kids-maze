# Maze Quest

## How to install it on your Android phone or tablet

You don't need a computer for this. Do it all on the phone or tablet.

1. **Download the app.** On the phone or tablet, open this link in Chrome:
   **[Download KidsMaze.apk](https://github.com/yuggniiks/kids-maze/releases/latest/download/KidsMaze.apk)**
   (or go to the [latest release page](https://github.com/yuggniiks/kids-maze/releases/latest) and tap **KidsMaze.apk** under *Assets*).
2. **Keep the file.** Chrome may say *"File might be harmful"*. Tap **Download anyway**. This appears for any app that doesn't come from the Play Store.
3. **Open it.** When the download finishes, tap **Open** at the bottom of the screen. If you missed it, open the **Files** app, go to **Downloads**, and tap **KidsMaze.apk**.
4. **Allow installing.** The first time, Android says something like *"For your security, your phone is not allowed to install unknown apps from this source."* Tap **Settings**, turn on **Allow from this source**, then tap the back arrow.
5. **Install.** Tap **Install**.
6. **If Google Play Protect pops up** and says *"Unsafe app blocked"* or *"App not recognised"*, tap **More details**, then **Install anyway**. (If it asks to scan the app, you can tap **Don't send** or **Scan app**; either is fine.)
7. **Play.** Tap **Open**, or find **Maze Quest** on your home screen or in your app list.

**Updating later:** repeat the same steps with the newest download. It installs over the old version and keeps your stars.

**Optional:** once it's installed, you can turn *Allow from this source* back off for Chrome (Settings → Apps → Chrome → *Install unknown apps*).

---

A maze game for kids aged 4 to 10, made for the Google Pixel Tablet (landscape).
Every maze is randomly generated and always solvable, so there's a new puzzle every time.

![Main menu](docs/screenshots/menu.png)

## Features

- **5 difficulty levels**, each with a fresh random maze every game:

  | Level | For | Grid |
  |---|---|---|
  | 1. Tiny | Age 4 | 6 × 4 |
  | 2. Easy | Ages 5-6 | 10 × 6 |
  | 3. Medium | Ages 6-7 | 14 × 8 |
  | 4. Hard | Ages 8-9 | 20 × 12 |
  | 5. Expert | Ages 10+ | 28 × 17 |

- **Two ways to move** (pick on the main menu):
  - **Swipe**: one swipe anywhere on the screen moves one step in that direction.
  - **Arrow buttons**: big on-screen up / down / left / right buttons. Hold one to keep moving.
- **Hint button** shows the way to the star for a few seconds.
- **Retro 8-bit sound effects and background music**, all synthesised in the app (no audio files). Three songs to pick from:
  1. *Sunny Maze*, an original tune
  2. *Korobeiniki*, the Russian folk song
  3. *Minuet in G* (Petzold, from Bach's Notebook for Anna Magdalena)

  The **Music** button (menu and in-game) cycles Music 1 → 2 → 3 → OFF. **Sound** turns the effects on and off.
- **Celebration** with confetti and a victory jingle when the star is reached, plus a star counter per level on the menu.
- A trail of dots shows where you've already been.

![Playing with a hint](docs/screenshots/game-hint.png)

![Arrow button controls](docs/screenshots/game-arrows.png)

## Installing on the tablet

The app isn't on the Play Store. Each push to `main` builds a signed APK with GitHub Actions and publishes it under [Releases](../../releases/latest) as `KidsMaze.apk`.

**With a USB cable and adb** (USB debugging on):

```sh
adb install -r KidsMaze.apk
```

**Without adb:** connect the tablet, choose *File transfer*, copy `KidsMaze.apk` into the tablet's `Download` folder, then open it from the **Files** app and allow installs from Files the first time.

New builds install over the old one and keep the star counts, because every build is signed with the same key (`keystore/`).

## Building it yourself

Requires JDK 17 and the Android SDK (compile SDK 35).

```sh
./gradlew assembleRelease
# output: app/build/outputs/apk/release/app-release.apk
```

## How it works

- `Maze.kt`: maze generation with a randomised depth-first search (a "perfect" maze: exactly one route between any two cells) and a breadth-first solver for hints.
- `MazeView.kt`: the game screen, drawn on a Canvas, with swipe and arrow input, the hint, and the win celebration.
- `MenuView.kt`: level picker and settings.
- `SoundFx.kt` / `Chiptune.kt`: square, triangle and noise waves rendered to PCM at start-up for the sound effects and the looping music.

Plain Android views, Kotlin, no third-party libraries. Minimum Android 11.
