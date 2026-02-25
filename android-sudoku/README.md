# Sudoku Game — Android

A clean, fully-featured Sudoku app for Android built with Kotlin.

## Features

| Feature | Details |
|---|---|
| **3 Difficulty Levels** | Easy (46 clues, 5 hints), Medium (32 clues, 3 hints), Hard (24 clues, 1 hint) |
| **Save & Resume** | Game state is automatically saved after every move and resumed on next launch |
| **Hint System** | Tap "Hint" to reveal the correct digit for a selected cell (limited per difficulty) |
| **Note Mode** | Toggle pencil-mark mode to jot candidate digits in any cell |
| **Error Highlighting** | Wrong digits shown in red immediately |
| **Timer** | Elapsed time shown; pauses when app is backgrounded |
| **Cell Highlighting** | Tapping a cell highlights its row, column, and 3×3 box |

## Architecture

```
app/src/main/java/com/sudoku/game/
├── model/
│   ├── Cell.kt            # Single cell data (value, notes, flags)
│   ├── Difficulty.kt      # Enum: EASY / MEDIUM / HARD
│   └── SudokuBoard.kt     # Full board state + JSON serialisation
├── util/
│   └── SudokuGenerator.kt # Backtracking puzzle generator with uniqueness check
├── data/
│   └── GameRepository.kt  # SharedPreferences persistence layer
└── ui/
    ├── MainActivity.kt    # Difficulty picker + resume button
    ├── GameActivity.kt    # Game screen, event handling
    ├── GameViewModel.kt   # Game logic, timer, LiveData
    └── SudokuBoardView.kt # Custom canvas-drawn 9×9 board
```

## How to Build

1. Open the `android-sudoku/` folder in **Android Studio Giraffe** (or later).
2. Sync Gradle.
3. Run on an emulator (API 24+) or physical device.

## Puzzle Generation Algorithm

1. **Fill**: A solved 9×9 grid is generated via backtracking with **randomised candidate order** — ensuring each puzzle is unique.
2. **Remove**: Cells are removed one at a time in random order. After each removal the solver counts solutions (capped at 2). The cell is only removed if a **unique solution** still exists, guaranteeing every puzzle is solvable with a single answer.

## Persistence

Game state (board, notes, timer, hints used) is serialised to **JSON via Gson** and stored in `SharedPreferences`. No database schema means zero migration headaches. The state is saved:
- After every digit entry or note toggle
- When the app is backgrounded (`onCleared`)
