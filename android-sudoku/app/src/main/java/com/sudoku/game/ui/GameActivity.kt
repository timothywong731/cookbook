package com.sudoku.game.ui

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar
import com.sudoku.game.R
import com.sudoku.game.databinding.ActivityGameBinding
import com.sudoku.game.model.Difficulty

class GameActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_DIFFICULTY = "extra_difficulty"
        const val EXTRA_RESUME = "extra_resume"
    }

    private lateinit var binding: ActivityGameBinding
    private val vm: GameViewModel by viewModels()
    private val digitButtons = mutableListOf<Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGameBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupDigitButtons()
        setupActionButtons()
        setupBoardView()
        observeViewModel()

        if (savedInstanceState == null) {
            val resume = intent.getBooleanExtra(EXTRA_RESUME, false)
            if (resume) {
                vm.resumeSavedGame()
            } else {
                val diffName = intent.getStringExtra(EXTRA_DIFFICULTY) ?: Difficulty.EASY.name
                vm.startNewGame(Difficulty.fromName(diffName))
            }
        }
    }

    override fun onPause() {
        super.onPause()
        vm.pauseTimer()
    }

    override fun onResume() {
        super.onResume()
        vm.resumeTimer()
    }

    // -------- setup --------

    private fun setupBoardView() {
        binding.sudokuBoard.onCellSelected = { row, col ->
            vm.selectCell(row, col)
        }
    }

    private fun setupDigitButtons() {
        val btnIds = listOf(
            R.id.btn1, R.id.btn2, R.id.btn3,
            R.id.btn4, R.id.btn5, R.id.btn6,
            R.id.btn7, R.id.btn8, R.id.btn9
        )
        btnIds.forEachIndexed { index, id ->
            val btn = findViewById<Button>(id)
            btn.setOnClickListener { vm.enterDigit(index + 1) }
            digitButtons.add(btn)
        }
    }

    private fun setupActionButtons() {
        binding.btnErase.setOnClickListener { vm.clearCell() }
        binding.btnNote.setOnClickListener { vm.toggleNoteMode() }
        binding.btnHint.setOnClickListener { vm.requestHint() }
        binding.btnBack.setOnClickListener { finish() }
    }

    // -------- observers --------

    private fun observeViewModel() {
        vm.board.observe(this) { board ->
            binding.sudokuBoard.board = board
            binding.tvDifficulty.text = board.difficulty.label
            binding.tvHints.text = "Hints: ${vm.hintsRemaining()}"
            updateHintButtonState()
        }

        vm.selectedCell.observe(this) { pair ->
            val (row, col) = pair ?: (-1 to -1)
            binding.sudokuBoard.selectedRow = row
            binding.sudokuBoard.selectedCol = col
            binding.sudokuBoard.invalidate()
        }

        vm.elapsedSeconds.observe(this) { secs ->
            binding.tvTimer.text = formatTime(secs)
        }

        vm.noteMode.observe(this) { noteOn ->
            binding.btnNote.text = if (noteOn) "Notes ON" else "Notes"
            val color = if (noteOn)
                ContextCompat.getColor(this, R.color.note_active)
            else
                ContextCompat.getColor(this, R.color.note_inactive)
            binding.btnNote.setTextColor(color)
        }

        vm.event.observe(this) { event ->
            when (event) {
                is GameEvent.GameComplete -> showCompletionDialog()
                is GameEvent.HintResult -> {
                    binding.sudokuBoard.flashHint(event.row, event.col)
                    binding.tvHints.text = "Hints: ${vm.hintsRemaining()}"
                    updateHintButtonState()
                    Snackbar.make(binding.root, "Hint placed!", Snackbar.LENGTH_SHORT).show()
                }
                is GameEvent.HintError -> {
                    Snackbar.make(binding.root, event.message, Snackbar.LENGTH_LONG).show()
                }
                is GameEvent.ErrorFlash -> {
                    // subtle shake feedback; board redraws with red background
                }
                null -> {}
            }
            if (event != null) vm.consumeEvent()
        }
    }

    private fun updateHintButtonState() {
        val remaining = vm.hintsRemaining()
        binding.btnHint.isEnabled = remaining > 0
        binding.btnHint.alpha = if (remaining > 0) 1f else 0.4f
    }

    // -------- dialogs --------

    private fun showCompletionDialog() {
        val secs = vm.elapsedSeconds.value ?: 0L
        val board = vm.board.value
        val hintsUsed = board?.hintsUsed ?: 0

        AlertDialog.Builder(this)
            .setTitle("Puzzle Complete!")
            .setMessage(
                "Difficulty: ${board?.difficulty?.label}\n" +
                "Time: ${formatTime(secs)}\n" +
                "Hints used: $hintsUsed"
            )
            .setPositiveButton("New Game") { _, _ -> finish() }
            .setNegativeButton("Stay") { d, _ -> d.dismiss() }
            .setCancelable(false)
            .show()
    }

    private fun formatTime(totalSecs: Long): String {
        val h = totalSecs / 3600
        val m = (totalSecs % 3600) / 60
        val s = totalSecs % 60
        return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
    }
}
