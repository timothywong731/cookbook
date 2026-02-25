package com.sudoku.game.model

data class Cell(
    val row: Int,
    val col: Int,
    var value: Int = 0,          // 0 = empty
    val isGiven: Boolean = false, // pre-filled clue cell
    var isError: Boolean = false,
    var isHighlighted: Boolean = false,
    var notes: MutableSet<Int> = mutableSetOf()
)
