package com.sudoku.game.ui

import android.app.Application
import android.os.CountDownTimer
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.sudoku.game.data.GameRepository
import com.sudoku.game.model.Difficulty
import com.sudoku.game.model.SudokuBoard
import com.sudoku.game.util.SudokuGenerator

sealed class GameEvent {
    object GameComplete : GameEvent()
    data class HintResult(val row: Int, val col: Int, val value: Int) : GameEvent()
    data class HintError(val message: String) : GameEvent()
    object ErrorFlash : GameEvent()
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = GameRepository(application)

    private val _board = MutableLiveData<SudokuBoard>()
    val board: LiveData<SudokuBoard> = _board

    private val _selectedCell = MutableLiveData<Pair<Int, Int>?>()
    val selectedCell: LiveData<Pair<Int, Int>?> = _selectedCell

    private val _elapsedSeconds = MutableLiveData(0L)
    val elapsedSeconds: LiveData<Long> = _elapsedSeconds

    private val _noteMode = MutableLiveData(false)
    val noteMode: LiveData<Boolean> = _noteMode

    private val _event = MutableLiveData<GameEvent?>()
    val event: LiveData<GameEvent?> = _event

    private var timer: CountDownTimer? = null

    // -------- game lifecycle --------

    fun startNewGame(difficulty: Difficulty) {
        stopTimer()
        val newBoard = SudokuGenerator.generate(difficulty)
        _board.value = newBoard
        _selectedCell.value = null
        _elapsedSeconds.value = 0
        _noteMode.value = false
        repo.saveGame(newBoard)
        startTimer()
    }

    fun resumeSavedGame() {
        val saved = repo.loadGame() ?: return
        _board.value = saved
        _elapsedSeconds.value = saved.elapsedSeconds
        _noteMode.value = false
        _selectedCell.value = null
        if (!saved.isComplete) startTimer()
    }

    fun hasSavedGame() = repo.hasSavedGame()

    // -------- cell interaction --------

    fun selectCell(row: Int, col: Int) {
        _selectedCell.value = Pair(row, col)
    }

    fun enterDigit(digit: Int) {
        val (row, col) = _selectedCell.value ?: return
        val board = _board.value ?: return
        if (board.isGiven(row, col)) return

        if (_noteMode.value == true) {
            board.toggleNote(row, col, digit)
        } else {
            board.setUserValue(row, col, digit)
            if (!board.isCellCorrect(row, col)) {
                _event.value = GameEvent.ErrorFlash
            } else if (board.checkComplete()) {
                stopTimer()
                repo.saveGame(board)
                _event.value = GameEvent.GameComplete
            }
        }
        repo.saveGame(board)
        _board.value = board  // trigger observers
    }

    fun clearCell() {
        val (row, col) = _selectedCell.value ?: return
        val board = _board.value ?: return
        if (board.isGiven(row, col)) return
        board.setUserValue(row, col, 0)
        board.notes[row][col].clear()
        repo.saveGame(board)
        _board.value = board
    }

    fun toggleNoteMode() {
        _noteMode.value = !(_noteMode.value ?: false)
    }

    // -------- hints --------

    fun requestHint() {
        val board = _board.value ?: return
        val diff = board.difficulty
        if (board.hintsUsed >= diff.hintsAllowed) {
            _event.value = GameEvent.HintError("No hints remaining for ${diff.label} difficulty")
            return
        }
        val (row, col) = _selectedCell.value
            ?: findBestHintCell(board)
            ?: run {
                _event.value = GameEvent.HintError("No empty cells left")
                return
            }

        val hintValue = board.getHint(row, col)
            ?: run {
                _event.value = GameEvent.HintError("Cell is already correct")
                return
            }

        board.hintsUsed++
        board.setUserValue(row, col, hintValue)
        repo.saveGame(board)
        _board.value = board
        _event.value = GameEvent.HintResult(row, col, hintValue)

        if (board.checkComplete()) {
            stopTimer()
            _event.value = GameEvent.GameComplete
        }
    }

    /** Picks an empty cell that has an incorrect or blank value. */
    private fun findBestHintCell(board: SudokuBoard): Pair<Int, Int>? {
        for (r in 0..8) for (c in 0..8) {
            if (!board.isGiven(r, c) && board.userGrid[r][c] != board.solution[r][c]) {
                return Pair(r, c)
            }
        }
        return null
    }

    fun hintsRemaining(): Int {
        val board = _board.value ?: return 0
        return maxOf(0, board.difficulty.hintsAllowed - board.hintsUsed)
    }

    fun consumeEvent() {
        _event.value = null
    }

    // -------- timer --------

    private fun startTimer() {
        timer?.cancel()
        timer = object : CountDownTimer(Long.MAX_VALUE, 1000) {
            override fun onTick(p0: Long) {
                val current = _elapsedSeconds.value ?: 0L
                val updated = current + 1
                _elapsedSeconds.value = updated
                _board.value?.elapsedSeconds = updated
            }
            override fun onFinish() {}
        }.start()
    }

    fun pauseTimer() = timer?.cancel()
    fun resumeTimer() { if (_board.value?.isComplete == false) startTimer() }

    private fun stopTimer() = timer?.cancel().also { timer = null }

    override fun onCleared() {
        super.onCleared()
        _board.value?.let { repo.saveGame(it) }
        stopTimer()
    }
}
