package com.example.threestones

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.hypot
import kotlin.math.min

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(GameView(this))
    }
}

class GameView(context: Context) : View(context) {

    companion object {
        const val RED = 1
        const val BLUE = 2
        // Rows and columns win. Diagonals ("the cross") do NOT count.
        // Set to false if only columns should count.
        const val ROWS_COUNT = true
    }

    private val board = IntArray(9)          // 0 empty, 1 red, 2 blue. Index = row*3 + col
    private val placed = intArrayOf(0, 0, 0) // stones placed per player
    private var turn = RED
    private var selected = -1
    private var winner = 0

    private val bg = Color.parseColor("#FFFDEB")
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK; strokeWidth = 8f; style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val spot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#DDDDCC") }
    private val stone = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = 10f; color = Color.BLACK
    }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER; textSize = 56f; color = Color.BLACK
    }

    private var left = 0f
    private var top = 0f
    private var size = 0f

    private fun px(i: Int) = left + (i % 3) * size / 2f
    private fun py(i: Int) = top + (i / 3) * size / 2f
    private fun colorOf(p: Int) = if (p == RED) Color.parseColor("#E53935") else Color.parseColor("#1E88E5")
    private fun name(p: Int) = if (p == RED) "Red" else "Blue"

    override fun onDraw(c: Canvas) {
        c.drawColor(bg)
        val w = width.toFloat(); val h = height.toFloat()
        size = min(w * 0.8f, h * 0.6f)
        left = (w - size) / 2f
        top = (h - size) / 2f + h * 0.04f
        val r = size / 2f

        // Square
        c.drawRect(left, top, left + size, top + size, line)
        // Big plus
        c.drawLine(left + r, top, left + r, top + size, line)
        c.drawLine(left, top + r, left + size, top + r, line)

        val sr = size * 0.09f
        for (i in 0 until 9) {
            val x = px(i); val y = py(i)
            c.drawCircle(x, y, sr * 0.35f, spot)
            if (board[i] != 0) {
                stone.color = colorOf(board[i])
                c.drawCircle(x, y, sr, stone)
            }
            if (i == selected) c.drawCircle(x, y, sr * 1.25f, ring)
        }

        // Status
        val status = when {
            winner != 0 -> "${name(winner)} wins! Tap to play again"
            placed[turn] < 3 -> "${name(turn)}: place a stone (${placed[turn]}/3)"
            selected == -1 -> "${name(turn)}: pick a stone to move"
            else -> "${name(turn)}: tap an empty spot"
        }
        text.color = if (winner != 0) colorOf(winner) else colorOf(turn)
        c.drawText(status, w / 2f, top - size * 0.12f, text)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.action != MotionEvent.ACTION_DOWN) return true
        if (winner != 0) { reset(); return true }

        var hit = -1
        val reach = size * 0.15f
        for (i in 0 until 9) {
            if (hypot(e.x - px(i), e.y - py(i)) < reach) { hit = i; break }
        }
        if (hit == -1) return true

        if (placed[turn] < 3) {
            if (board[hit] == 0) {
                board[hit] = turn
                placed[turn]++
                endTurn()
            }
        } else {
            when {
                board[hit] == turn -> selected = if (selected == hit) -1 else hit
                board[hit] == 0 && selected != -1 -> {
                    board[selected] = 0
                    board[hit] = turn
                    selected = -1
                    endTurn()
                }
            }
        }
        invalidate()
        return true
    }

    private fun endTurn() {
        if (hasWon(turn)) winner = turn else turn = if (turn == RED) BLUE else RED
    }

    private fun hasWon(p: Int): Boolean {
        for (k in 0 until 3) {
            if ((0 until 3).all { board[it * 3 + k] == p }) return true            // column
            if (ROWS_COUNT && (0 until 3).all { board[k * 3 + it] == p }) return true // row
        }
        return false
    }

    private fun reset() {
        board.fill(0); placed.fill(0)
        turn = RED; selected = -1; winner = 0
        invalidate()
    }
}
