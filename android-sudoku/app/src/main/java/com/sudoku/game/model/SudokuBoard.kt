package com.sudoku.game.model

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Represents a 9x9 Sudoku board with full game state.
 */
data class SudokuBoard(
    val difficulty: Difficulty,
    val puzzle: Array<IntArray>,     // original clues (0 = blank)
    val solution: Array<IntArray>,   // full solved grid
    val userGrid: Array<IntArray>,   // current user-entered values
    val notes: Array<Array<MutableSet<Int>>> = Array(9) { Array(9) { mutableSetOf() } },
    var hintsUsed: Int = 0,
    var elapsedSeconds: Long = 0,
    var isComplete: Boolean = false
) {
    fun isGiven(row: Int, col: Int) = puzzle[row][col] != 0

    fun isCellCorrect(row: Int, col: Int): Boolean {
        val v = userGrid[row][col]
        return v == 0 || v == solution[row][col]
    }

    fun setUserValue(row: Int, col: Int, value: Int) {
        userGrid[row][col] = value
        notes[row][col].clear()
    }

    fun toggleNote(row: Int, col: Int, digit: Int) {
        val set = notes[row][col]
        if (digit in set) set.remove(digit) else set.add(digit)
        userGrid[row][col] = 0
    }

    fun getHint(row: Int, col: Int): Int? {
        if (isGiven(row, col)) return null
        if (userGrid[row][col] == solution[row][col]) return null
        return solution[row][col]
    }

    fun checkComplete(): Boolean {
        for (r in 0..8) for (c in 0..8) {
            if (userGrid[r][c] != solution[r][c]) return false
        }
        isComplete = true
        return true
    }

    fun hasErrors(): Boolean {
        for (r in 0..8) for (c in 0..8) {
            val v = userGrid[r][c]
            if (v != 0 && v != solution[r][c]) return true
        }
        return false
    }

    // Serialisation helpers for persistence
    fun toJson(): String = Gson().toJson(this.toSerializable())

    private fun toSerializable() = SerializableBoard(
        difficulty = difficulty.name,
        puzzle = puzzle.map { it.toList() },
        solution = solution.map { it.toList() },
        userGrid = userGrid.map { it.toList() },
        notes = notes.map { row -> row.map { it.toList() } },
        hintsUsed = hintsUsed,
        elapsedSeconds = elapsedSeconds,
        isComplete = isComplete
    )

    companion object {
        fun fromJson(json: String): SudokuBoard {
            val type = object : TypeToken<SerializableBoard>() {}.type
            val s: SerializableBoard = Gson().fromJson(json, type)
            return SudokuBoard(
                difficulty = Difficulty.fromName(s.difficulty),
                puzzle = Array(9) { r -> s.puzzle[r].toIntArray() },
                solution = Array(9) { r -> s.solution[r].toIntArray() },
                userGrid = Array(9) { r -> s.userGrid[r].toIntArray() },
                notes = Array(9) { r -> Array(9) { c -> s.notes[r][c].toMutableSet() } },
                hintsUsed = s.hintsUsed,
                elapsedSeconds = s.elapsedSeconds,
                isComplete = s.isComplete
            )
        }
    }

    // Needed because Array doesn't play nice with data class equals/hashCode
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SudokuBoard) return false
        return difficulty == other.difficulty &&
                puzzle.contentDeepEquals(other.puzzle) &&
                solution.contentDeepEquals(other.solution) &&
                userGrid.contentDeepEquals(other.userGrid)
    }

    override fun hashCode(): Int {
        var result = difficulty.hashCode()
        result = 31 * result + puzzle.contentDeepHashCode()
        result = 31 * result + solution.contentDeepHashCode()
        result = 31 * result + userGrid.contentDeepHashCode()
        return result
    }
}

private data class SerializableBoard(
    val difficulty: String,
    val puzzle: List<List<Int>>,
    val solution: List<List<Int>>,
    val userGrid: List<List<Int>>,
    val notes: List<List<List<Int>>>,
    val hintsUsed: Int,
    val elapsedSeconds: Long,
    val isComplete: Boolean
)
