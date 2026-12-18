package com.sazalstudy.blockpuzzle

import android.app.Activity
import android.os.Bundle
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import kotlin.random.Random

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(PuzzleView(this))
    }
}

private class PuzzleView(context: Context) : View(context) {
    private val board = Array(10) { BooleanArray(10) }
    private val shapes = listOf(
        arrayOf(0 to 0),
        arrayOf(0 to 0, 0 to 1),
        arrayOf(0 to 0, 1 to 0),
        arrayOf(0 to 0, 0 to 1, 1 to 0, 1 to 1),
        arrayOf(0 to 0, 0 to 1, 0 to 2),
        arrayOf(0 to 0, 1 to 0, 2 to 0),
        arrayOf(0 to 0, 1 to 0, 1 to 1),
        arrayOf(0 to 1, 1 to 0, 1 to 1),
        arrayOf(0 to 0, 0 to 1, 1 to 1)
    )
    private val colors = intArrayOf(0xFF4F8EF7.toInt(), 0xFFFF9F43.toInt(), 0xFF20B486.toInt())
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var pieces = MutableList(3) { randomShape() }
    private var selected = 0
    private var score = 0
    private var best = context.getSharedPreferences("game", Context.MODE_PRIVATE).getInt("best", 0)
    private var gameOver = false
    private var boardTop = 0f
    private var cell = 0f

    private fun randomShape() = shapes[Random.nextInt(shapes.size)]

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(0xFFFFF7EF.toInt())
        paint.color = 0xFF20243A.toInt()
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = width * 0.075f
        paint.isFakeBoldText = true
        canvas.drawText("BLOCK PUZZLE", width / 2f, height * 0.09f, paint)
        paint.textSize = width * 0.043f
        paint.isFakeBoldText = false
        canvas.drawText("Score: $score     Best: $best", width / 2f, height * 0.15f, paint)

        cell = (width * 0.88f) / 10f
        boardTop = height * 0.22f
        val left = (width - cell * 10) / 2f
        for (r in 0 until 10) for (c in 0 until 10) {
            val x = left + c * cell
            val y = boardTop + r * cell
            paint.color = if (board[r][c]) 0xFF4F8EF7.toInt() else 0xFFE5DFD8.toInt()
            canvas.drawRoundRect(RectF(x + 2, y + 2, x + cell - 2, y + cell - 2), 7f, 7f, paint)
        }

        val trayY = boardTop + cell * 10 + height * 0.07f
        paint.color = 0xFF20243A.toInt()
        paint.textSize = width * 0.04f
        canvas.drawText("Choose a block, then tap the board", width / 2f, trayY, paint)
        val slotW = width / 3f
        pieces.forEachIndexed { index, shape ->
            val cx = slotW * (index + 0.5f)
            paint.color = if (index == selected) 0xFFFFD6A8.toInt() else 0xFFFFFFFF.toInt()
            canvas.drawRoundRect(RectF(cx - slotW * .42f, trayY + 18, cx + slotW * .42f, trayY + height * .19f), 18f, 18f, paint)
            val mini = minOf(width * .055f, 28f)
            val shapeW = (shape.maxOf { it.second } + 1) * mini
            val shapeH = (shape.maxOf { it.first } + 1) * mini
            shape.forEach { (r, c) ->
                paint.color = colors[index]
                val sx = cx - shapeW / 2 + c * mini
                val sy = trayY + 18 + (height * .19f - 18 - shapeH) / 2 + r * mini
                canvas.drawRoundRect(RectF(sx + 2, sy + 2, sx + mini - 2, sy + mini - 2), 5f, 5f, paint)
            }
        }

        if (gameOver) {
            paint.color = 0xDD20243A.toInt()
            canvas.drawRoundRect(RectF(width * .1f, height * .39f, width * .9f, height * .58f), 24f, 24f, paint)
            paint.color = 0xFFFFFFFF.toInt()
            paint.textSize = width * .065f
            canvas.drawText("GAME OVER", width / 2f, height * .47f, paint)
            paint.textSize = width * .045f
            canvas.drawText("Tap to restart", width / 2f, height * .53f, paint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action != MotionEvent.ACTION_DOWN) return true
        val x = event.x
        val y = event.y
        if (gameOver) {
            resetGame()
            return true
        }
        val trayY = boardTop + cell * 10 + height * .07f
        if (y >= trayY + 10) {
            val index = (x / (width / 3f)).toInt().coerceIn(0, 2)
            if (pieces[index].isNotEmpty()) selected = index
            invalidate()
            return true
        }
        val left = (width - cell * 10) / 2f
        if (y >= boardTop && y < boardTop + cell * 10 && x >= left && x < left + cell * 10) {
            val row = ((y - boardTop) / cell).toInt()
            val col = ((x - left) / cell).toInt()
            placePiece(row, col)
        }
        return true
    }

    private fun placePiece(row: Int, col: Int) {
        val shape = pieces[selected]
        if (shape.isEmpty()) return
        if (shape.any { (r, c) -> row + r !in 0..9 || col + c !in 0..9 || board[row + r][col + c] }) {
            Toast.makeText(context, "Yahan block nahi lag sakta!", Toast.LENGTH_SHORT).show()
            return
        }
        shape.forEach { (r, c) -> board[row + r][col + c] = true }
        score += shape.size
        pieces[selected] = emptyArray()
        var cleared = 0
        for (r in 0 until 10) if ((0 until 10).all { board[r][it] }) {
            for (c in 0 until 10) board[r][c] = false
            cleared++
        }
        for (c in 0 until 10) if ((0 until 10).all { board[it][c] }) {
            for (r in 0 until 10) board[r][c] = false
            cleared++
        }
        score += cleared * 10
        if (score > best) {
            best = score
            context.getSharedPreferences("game", Context.MODE_PRIVATE).edit().putInt("best", best).apply()
        }
        if (pieces.all { it.isEmpty() }) {
            pieces = MutableList(3) { randomShape() }
            selected = 0
        }
        gameOver = pieces.filter { it.isNotEmpty() }.none { shapeFits(it) }
        invalidate()
    }

    private fun shapeFits(shape: Array<Pair<Int, Int>>): Boolean {
        for (r in 0 until 10) for (c in 0 until 10) {
            if (shape.all { (dr, dc) -> r + dr in 0..9 && c + dc in 0..9 && !board[r + dr][c + dc] }) return true
        }
        return false
    }

    private fun resetGame() {
        for (r in 0 until 10) for (c in 0 until 10) board[r][c] = false
        score = 0
        pieces = MutableList(3) { randomShape() }
        selected = 0
        gameOver = false
        invalidate()
    }
}
