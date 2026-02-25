package com.sudoku.game.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.sudoku.game.model.SudokuBoard

class SudokuBoardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var board: SudokuBoard? = null
        set(value) {
            field = value
            invalidate()
        }

    var selectedRow = -1
    var selectedCol = -1

    var onCellSelected: ((row: Int, col: Int) -> Unit)? = null

    // -------- paints --------

    private val paintBackground = Paint().apply { color = Color.WHITE }
    private val paintSelected = Paint().apply { color = Color.parseColor("#BBDEFB") }
    private val paintRelated = Paint().apply { color = Color.parseColor("#E3F2FD") }
    private val paintHintHighlight = Paint().apply { color = Color.parseColor("#C8E6C9") }
    private val paintError = Paint().apply { color = Color.parseColor("#FFCDD2") }
    private val paintGiven = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1A237E")
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    private val paintUser = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1565C0")
        textAlign = Paint.Align.CENTER
    }
    private val paintUserError = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#C62828")
        textAlign = Paint.Align.CENTER
    }
    private val paintNote = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#78909C")
        textAlign = Paint.Align.CENTER
    }
    private val paintGridThin = Paint().apply {
        color = Color.parseColor("#90A4AE")
        strokeWidth = 1f
    }
    private val paintGridThick = Paint().apply {
        color = Color.parseColor("#263238")
        strokeWidth = 4f
    }

    // highlight for hinted cell
    private var hintRow = -1
    private var hintCol = -1

    fun flashHint(row: Int, col: Int) {
        hintRow = row
        hintCol = col
        invalidate()
        postDelayed({ hintRow = -1; hintCol = -1; invalidate() }, 1500)
    }

    // -------- sizing --------

    private var cellSize = 0f

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val size = minOf(
            MeasureSpec.getSize(widthMeasureSpec),
            MeasureSpec.getSize(heightMeasureSpec)
        )
        setMeasuredDimension(size, size)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        cellSize = w / 9f
        paintGiven.textSize = cellSize * 0.55f
        paintUser.textSize = cellSize * 0.55f
        paintUserError.textSize = cellSize * 0.55f
        paintNote.textSize = cellSize * 0.28f
    }

    // -------- drawing --------

    override fun onDraw(canvas: Canvas) {
        val b = board ?: run { canvas.drawColor(Color.WHITE); return }

        for (row in 0..8) {
            for (col in 0..8) {
                drawCellBackground(canvas, row, col, b)
                drawCellContent(canvas, row, col, b)
            }
        }
        drawGrid(canvas)
    }

    private fun drawCellBackground(canvas: Canvas, row: Int, col: Int, b: SudokuBoard) {
        val left = col * cellSize
        val top = row * cellSize
        val rect = RectF(left, top, left + cellSize, top + cellSize)

        val paint = when {
            row == hintRow && col == hintCol -> paintHintHighlight
            row == selectedRow && col == selectedCol -> paintSelected
            sameBoxOrLine(row, col) -> paintRelated
            !b.isCellCorrect(row, col) && b.userGrid[row][col] != 0 -> paintError
            else -> paintBackground
        }
        canvas.drawRect(rect, paint)

        // Also show error bg on top of related
        if (paint == paintRelated && !b.isCellCorrect(row, col) && b.userGrid[row][col] != 0) {
            canvas.drawRect(rect, paintError)
        }
    }

    private fun sameBoxOrLine(row: Int, col: Int): Boolean {
        if (selectedRow < 0) return false
        val boxRow = (row / 3) == (selectedRow / 3)
        val boxCol = (col / 3) == (selectedCol / 3)
        return row == selectedRow || col == selectedCol || (boxRow && boxCol)
    }

    private fun drawCellContent(canvas: Canvas, row: Int, col: Int, b: SudokuBoard) {
        val cx = col * cellSize + cellSize / 2
        val cy = row * cellSize + cellSize / 2 - (paintGiven.descent() + paintGiven.ascent()) / 2

        val value = b.userGrid[row][col]
        val notes = b.notes[row][col]

        when {
            value != 0 -> {
                val p = when {
                    b.isGiven(row, col) -> paintGiven
                    !b.isCellCorrect(row, col) -> paintUserError
                    else -> paintUser
                }
                canvas.drawText(value.toString(), cx, cy, p)
            }
            notes.isNotEmpty() -> drawNotes(canvas, row, col, notes)
        }
    }

    private fun drawNotes(canvas: Canvas, row: Int, col: Int, notes: Set<Int>) {
        val noteSize = cellSize / 3f
        for (d in 1..9) {
            if (d !in notes) continue
            val nr = (d - 1) / 3
            val nc = (d - 1) % 3
            val nx = col * cellSize + nc * noteSize + noteSize / 2
            val ny = row * cellSize + nr * noteSize + noteSize / 2 -
                    (paintNote.descent() + paintNote.ascent()) / 2
            canvas.drawText(d.toString(), nx, ny, paintNote)
        }
    }

    private fun drawGrid(canvas: Canvas) {
        for (i in 0..9) {
            val paint = if (i % 3 == 0) paintGridThick else paintGridThin
            val pos = i * cellSize
            canvas.drawLine(pos, 0f, pos, height.toFloat(), paint)
            canvas.drawLine(0f, pos, width.toFloat(), pos, paint)
        }
    }

    // -------- touch --------

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action != MotionEvent.ACTION_DOWN) return false
        val col = (event.x / cellSize).toInt().coerceIn(0, 8)
        val row = (event.y / cellSize).toInt().coerceIn(0, 8)
        selectedRow = row
        selectedCol = col
        onCellSelected?.invoke(row, col)
        invalidate()
        return true
    }
}
