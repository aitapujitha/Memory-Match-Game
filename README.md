# Memory Matching Game

A single-player desktop memory puzzle built with **Java** and **JavaFX**. Find all the matching pairs of symbols hidden behind the cards, in as few moves as you can.

Course project for *Object Oriented Programming in Java* (II Year B.Tech, Semester I), Vasireddy Venkatadri International Technological University, 2026-27.

## Features

- Home screen and difficulty selection
- Three difficulty levels: Easy (2 × 2), Medium (4 × 4), Hard (6 × 6)
- Randomized card layout every round (`Collections.shuffle()`)
- 800 ms preview of all cards at the start of a round
- Two-card selection with automatic comparison after 700 ms
- Move counter and elapsed-time display
- Best move count saved separately for each board size
- Reset, Back, Play Again and Exit controls

## How to Play

1. Click **START**, then choose a difficulty.
2. Memorize the symbols shown briefly at the start.
3. Click two cards at a time to flip them.
4. Matching cards turn green and stay locked; non-matching cards are hidden again.
5. Match every pair to finish. Fewer moves means a better score.

| Difficulty | Board | Cards | Pairs |
|------------|-------|-------|-------|
| Easy       | 2 × 2 | 4     | 2     |
| Medium     | 4 × 4 | 16    | 8     |
| Hard       | 6 × 6 | 36    | 18    |

## Requirements

- JDK compatible with your JavaFX SDK (for example JDK 17 or later)
- JavaFX SDK (download from https://openjfx.io)
- Windows, Linux or macOS; 4 GB RAM recommended
- Any IDE: IntelliJ IDEA, Eclipse, NetBeans or VS Code

## Build and Run

Replace `/path/to/javafx-sdk/lib` with the `lib` folder of your JavaFX SDK.

```bash
javac --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls MemoryGameFX.java
java  --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls MemoryGameFX
```

In an IDE, add the JavaFX SDK as a library and put the same two options in the VM options of the run configuration.

## High Scores

Scores are stored in `highscores.properties` in the working directory, created automatically after the first game. The board size is the key and the best move count is the value:

```
2=4
4=13
6=29
```

(Example values only.) Delete the file to reset all high scores.

## Project Structure

```
MemoryGameFX.java        # entire application (single class)
highscores.properties    # created at runtime
```

Main parts of `MemoryGameFX`:

| Part | Responsibility |
|------|----------------|
| `start()` | Sets up the stage and scene |
| `homeScreen()` / `difficultyScreen()` | Title and difficulty selection |
| `startGame()` / `createGameScreen()` | Builds, shuffles and lays out the cards |
| `cardClicked()` / `compareCards()` | Click handling, match checking, move count |
| `startTimer()` | Updates elapsed time every second (`Timeline`) |
| `checkWin()` / `showWinScreen()` | Win detection and completion screen |
| `updateHighScore()`, `loadHighScores()`, `saveHighScores()` | High-score file handling |
| `backToMenu()`, `stopTimers()` | Navigation and timer control |

## Java Concepts Demonstrated

- Inheritance (`MemoryGameFX extends Application`)
- Event-driven GUI programming with JavaFX
- Collections (`ArrayList`) and arrays
- `Timeline`, `KeyFrame` and `PauseTransition` for timing
- File handling with `Properties`, `FileInputStream` and `FileOutputStream`

## Limitations

- Single local player; scores are not synced online
- No database; fixed set of 18 symbols
- High scores rank by moves only, not time

## Future Enhancements

- Player profiles and score history (e.g. MySQL)
- Sound effects, themes and custom board sizes
- Leaderboard and multiplayer mode
