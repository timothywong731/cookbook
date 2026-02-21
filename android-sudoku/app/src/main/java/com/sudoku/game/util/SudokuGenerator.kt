package com.sudoku.game.util

import com.sudoku.game.model.Difficulty
import com.sudoku.game.model.SudokuBoard

/**
 * Generates valid Sudoku puzzles by:
 * 1. Creating a fully solved grid via backtracking with shuffled candidates.
 * 2. Removing cells until the desired clue-count is reached while keeping
 *    a unique solution (verified with a fast solver count).
 */
object SudokuGenerator {

    fun generate(difficulty: Difficulty): SudokuBoard {
        val solution = Array(9) { IntArray(9) }
        fillGrid(solution)

        val puzzle = Array(9) { r -> solution[r].copyOf() }
        removeClues(puzzle, solution, difficulty.cluesCount)

        val userGrid = Array(9) { r -> puzzle[r].copyOf() }

        return SudokuBoard(
            difficulty = difficulty,
            puzzle = puzzle,
            solution = solution,
            userGrid = userGrid
        )
    }

    // --------------- grid fill ---------------

    private fun fillGrid(grid: Array<IntArray>): Boolean {
        val (row, col) = findEmpty(grid) ?: return true
        val digits = (1..9).shuffled()
        for (d in digits) {
            if (isValid(grid, row, col, d)) {
                grid[row][col] = d
                if (fillGrid(grid)) return true
                grid[row][col] = 0
            }
        }
        return false
    }

    // --------------- clue removal ---------------

    private fun removeClues(puzzle: Array<IntArray>, solution: Array<IntArray>, clues: Int) {
        val cells = (0..8).flatMap { r -> (0..8).map { c -> Pair(r, c) } }.shuffled().toMutableList()
        var filled = 81

        for ((r, c) in cells) {
            if (filled <= clues) break
            val backup = puzzle[r][c]
            puzzle[r][c] = 0
            // Keep unique solution: count solutions, cap at 2
            val copy = Array(9) { puzzle[it].copyOf() }
            if (countSolutions(copy, 0) == 1) {
                filled--
            } else {
                puzzle[r][c] = backup  // restore if ambiguous
            }
        }
    }

    /** Counts solutions up to [limit] to avoid full enumeration. */
    private fun countSolutions(grid: Array<IntArray>, count: Int, limit: Int = 2): Int {
        if (count >= limit) return count
        val (row, col) = findEmpty(grid) ?: return count + 1
        var total = count
        for (d in 1..9) {
            if (isValid(grid, row, col, d)) {
                grid[row][col] = d
                total = countSolutions(grid, total, limit)
                grid[row][col] = 0
                if (total >= limit) break
            }
        }
        return total
    }

    // --------------- helpers ---------------

    private fun findEmpty(grid: Array<IntArray>): Pair<Int, Int>? {
        for (r in 0..8) for (c in 0..8) if (grid[r][c] == 0) return Pair(r, c)
        return null
    }

    fun isValid(grid: Array<IntArray>, row: Int, col: Int, digit: Int): Boolean {
        // Row check
        if (grid[row].contains(digit)) return false
        // Column check
        if ((0..8).any { grid[it][col] == digit }) return false
        // Box check
        val br = (row / 3) * 3
        val bc = (col / 3) * 3
        for (r in br until br + 3) for (c in bc until bc + 3) {
            if (grid[r][c] == digit) return false
        }
        return true
    }
}
