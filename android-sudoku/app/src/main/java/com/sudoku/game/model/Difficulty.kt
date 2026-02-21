package com.sudoku.game.model

enum class Difficulty(val label: String, val cluesCount: Int, val hintsAllowed: Int) {
    EASY("Easy", 46, 5),
    MEDIUM("Medium", 32, 3),
    HARD("Hard", 24, 1);

    companion object {
        fun fromName(name: String): Difficulty =
            values().find { it.name == name } ?: EASY
    }
}
