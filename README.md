# Maze Quest

## How to install it on your Android phone or tablet

Maze Quest isn't on the Play Store, so you install it straight from this page. It only takes a minute, and you don't need a computer.

1. **Download it.** On the phone or tablet, open the [latest release](https://github.com/yuggniiks/kids-maze/releases/latest) and tap **KidsMaze.apk** under *Assets*. If Chrome warns *"File might be harmful"*, tap **Download anyway**.
2. **Open it.** Tap **Open** when the download finishes (or find **KidsMaze.apk** in the **Files** app under **Downloads**).
3. **Allow it.** The first time, Android asks to allow apps from "unknown sources". Tap **Settings**, turn on **Allow from this source**, and go back. (No developer mode needed.)
4. **Install.** Tap **Install**. If Google Play Protect warns about the app, tap **More details**, then **Install anyway**.

That's it: **Maze Quest** is now in your apps. To update, just repeat these steps; your stars are kept.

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
- **Trail button** (top right in the game) turns the dotted trail of where you've been ON or OFF. It starts OFF, which makes mazes harder; turn it ON to help younger players. The choice is remembered.
- **Retro 8-bit sound effects and background music**, all synthesised in the app (no audio files). Three songs to pick from:
  1. *Sunny Maze*, an original tune
  2. *Korobeiniki*, the Russian folk song
  3. *Minuet in G* (Petzold, from Bach's Notebook for Anna Magdalena)

  The **Music** button (menu and in-game) cycles Music 1 → 2 → 3 → OFF. **Sound** turns the effects on and off.
- **Celebration** with confetti and a victory jingle when the star is reached, plus a star counter per level on the menu.

![Level 2 with the trail turned on](docs/screenshots/game-trail.png)

![Arrow button controls](docs/screenshots/game-arrows.png)

## See it in action

Swiping through Level 1 to the star, with the confetti at the end:

![Swiping through Level 1](docs/gifs/swipe.gif)

Using the big arrow buttons on Level 3:

![Arrow buttons on Level 3](docs/gifs/arrows.gif)

Turning the trail on halfway through a Level 2 maze:

![Turning the trail on](docs/gifs/trail.gif)

## How it works

- `Maze.kt`: maze generation with a randomised depth-first search (a "perfect" maze: exactly one route between any two cells) and a breadth-first solver.
- `MazeView.kt`: the game screen, drawn on a Canvas, with swipe and arrow input, the trail toggle, sound and music buttons, and the win celebration.
- `MenuView.kt`: level picker and settings.
- `SoundFx.kt` / `Chiptune.kt`: square, triangle and noise waves rendered to PCM at start-up for the sound effects and the looping music.

Plain Android views, Kotlin, no third-party libraries. Minimum Android 11.
