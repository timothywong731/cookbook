package com.sudoku.game.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.sudoku.game.data.GameRepository
import com.sudoku.game.databinding.ActivityMainBinding
import com.sudoku.game.model.Difficulty
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var repo: GameRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repo = GameRepository(this)

        setupButtons()
        refreshResumeSection()
    }

    override fun onResume() {
        super.onResume()
        refreshResumeSection()
    }

    private fun refreshResumeSection() {
        if (repo.hasSavedGame()) {
            val savedAt = repo.savedAt()
            val fmt = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
            binding.tvLastSaved.text = "Last saved: ${fmt.format(Date(savedAt))}"
            binding.btnResume.visibility = View.VISIBLE
            binding.tvLastSaved.visibility = View.VISIBLE
        } else {
            binding.btnResume.visibility = View.GONE
            binding.tvLastSaved.visibility = View.GONE
        }
    }

    private fun setupButtons() {
        binding.btnEasy.setOnClickListener { startGame(Difficulty.EASY) }
        binding.btnMedium.setOnClickListener { startGame(Difficulty.MEDIUM) }
        binding.btnHard.setOnClickListener { startGame(Difficulty.HARD) }

        binding.btnResume.setOnClickListener {
            startActivity(Intent(this, GameActivity::class.java).apply {
                putExtra(GameActivity.EXTRA_RESUME, true)
            })
        }
    }

    private fun startGame(difficulty: Difficulty) {
        startActivity(Intent(this, GameActivity::class.java).apply {
            putExtra(GameActivity.EXTRA_DIFFICULTY, difficulty.name)
        })
    }
}
