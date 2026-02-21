package com.sudoku.game.data

import android.content.Context
import com.sudoku.game.model.SudokuBoard

/**
 * Persists game state to SharedPreferences as JSON so no database migration
 * is needed and the game state survives process death.
 */
class GameRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveGame(board: SudokuBoard) {
        prefs.edit()
            .putString(KEY_BOARD, board.toJson())
            .putLong(KEY_SAVED_AT, System.currentTimeMillis())
            .apply()
    }

    fun loadGame(): SudokuBoard? {
        val json = prefs.getString(KEY_BOARD, null) ?: return null
        return try {
            SudokuBoard.fromJson(json)
        } catch (e: Exception) {
            null
        }
    }

    fun clearGame() {
        prefs.edit().remove(KEY_BOARD).remove(KEY_SAVED_AT).apply()
    }

    fun hasSavedGame(): Boolean = prefs.contains(KEY_BOARD)

    fun savedAt(): Long = prefs.getLong(KEY_SAVED_AT, 0L)

    companion object {
        private const val PREFS_NAME = "sudoku_prefs"
        private const val KEY_BOARD = "saved_board"
        private const val KEY_SAVED_AT = "saved_at"
    }
}
