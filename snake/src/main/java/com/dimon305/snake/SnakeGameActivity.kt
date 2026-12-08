package com.dimon305.snake

import android.app.Activity
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.abs
import kotlin.random.Random

class SnakeGameActivity : Activity() {
    private lateinit var board: SnakeBoard
    private lateinit var scoreText: TextView
    private lateinit var bestText: TextView
    private lateinit var statusText: TextView
    private lateinit var pauseButton: Button
    private var bestScore = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(10, 15, 25)
        window.navigationBarColor = Color.rgb(10, 15, 25)
        window.decorView.systemUiVisibility = 0
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        bestScore = getSharedPreferences("snake", MODE_PRIVATE).getInt("best", 0)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(18), dp(12), dp(18), dp(12))
            setBackgroundColor(Color.rgb(10, 15, 25))
        }

        val title = TextView(this).apply {
            text = "S N A K E"
            textSize = 25f
            letterSpacing = 0.12f
            setTextColor(Color.rgb(110, 231, 183))
            gravity = Gravity.CENTER
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        }
        root.addView(title, LinearLayout.LayoutParams(-1, dp(42)))

        val stats = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(6), 0, dp(12))
        }
        scoreText = statView("СЧЁТ  0")
        bestText = statView("РЕКОРД  $bestScore")
        stats.addView(scoreText, LinearLayout.LayoutParams(0, dp(42), 1f))
        stats.addView(bestText, LinearLayout.LayoutParams(0, dp(42), 1f))
        root.addView(stats)

        board = SnakeBoard(this).apply {
            onScoreChanged = { score ->
                scoreText.text = "СЧЁТ  $score"
                if (score > bestScore) {
                    bestScore = score
                    getSharedPreferences("snake", MODE_PRIVATE).edit().putInt("best", bestScore).apply()
                    bestText.text = "РЕКОРД  $bestScore"
                }
            }
            onGameOver = { statusText.text = "Игра окончена · Нажми «Заново»" }
        }
        root.addView(board, LinearLayout.LayoutParams(-1, 0, 1f))

        statusText = TextView(this).apply {
            text = "Собирай зелёные точки и не врезайся"
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(148, 163, 184))
            setPadding(0, dp(10), 0, dp(8))
        }
        root.addView(statusText, LinearLayout.LayoutParams(-1, dp(38)))

        val dpad = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        fun controlRow(vararg items: Pair<String, (() -> Unit)?>) {
            val row = LinearLayout(this@SnakeGameActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            items.forEach { (label, action) ->
                val button = controlButton(label, action)
                row.addView(button, LinearLayout.LayoutParams(dp(64), dp(48)).apply {
                    setMargins(dp(4), dp(3), dp(4), dp(3))
                })
            }
            dpad.addView(row)
        }
        controlRow(" " to null, "↑" to { board.changeDirection(SnakeBoard.Direction.UP) }, " " to null)
        controlRow("←" to { board.changeDirection(SnakeBoard.Direction.LEFT) },
            "↓" to { board.changeDirection(SnakeBoard.Direction.DOWN) },
            "→" to { board.changeDirection(SnakeBoard.Direction.RIGHT) })
        root.addView(dpad)

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, 0)
        }
        pauseButton = controlButton("Пауза") { togglePause() }
        val restart = controlButton("Заново") {
            board.restartGame()
            statusText.text = "Собирай зелёные точки и не врезайся"
            pauseButton.text = "Пауза"
        }
        actions.addView(pauseButton, LinearLayout.LayoutParams(0, dp(48), 1f).apply { setMargins(dp(4), 0, dp(4), 0) })
        actions.addView(restart, LinearLayout.LayoutParams(0, dp(48), 1f).apply { setMargins(dp(4), 0, dp(4), 0) })
        root.addView(actions)
        setContentView(root)
        board.resumeGame()
    }

    private fun togglePause() {
        if (board.isGameOver) {
            board.restartGame()
            statusText.text = "Собирай зелёные точки и не врезайся"
            pauseButton.text = "Пауза"
            return
        }
        if (board.isPaused) {
            board.resumeGame()
            pauseButton.text = "Пауза"
            statusText.text = "Игра продолжается"
        } else {
            board.pauseGame()
            pauseButton.text = "Продолжить"
            statusText.text = "Пауза"
        }
    }

    private fun statView(value: String) = TextView(this).apply {
        text = value
        textSize = 14f
        gravity = Gravity.CENTER
        setTextColor(Color.WHITE)
        setBackgroundColor(Color.rgb(24, 34, 49))
    }

    private fun controlButton(label: String, action: (() -> Unit)?) = Button(this).apply {
        text = label
        textSize = 14f
        isAllCaps = false
        setTextColor(Color.WHITE)
        backgroundTintList = android.content.res.ColorStateList.valueOf(Color.rgb(31, 45, 63))
        isEnabled = action != null
        alpha = if (action == null) 0f else 1f
        setOnClickListener { action?.invoke() }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onPause() {
        if (::board.isInitialized) board.pauseGame()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        if (::board.isInitialized && !board.isGameOver) {
            board.resumeGame()
            if (::pauseButton.isInitialized) pauseButton.text = "Пауза"
        }
    }

    override fun onDestroy() {
        if (::board.isInitialized) board.stopGame()
        super.onDestroy()
    }
}

private class SnakeBoard(activity: Activity) : View(activity) {
    enum class Direction { UP, DOWN, LEFT, RIGHT }
    private data class Cell(val x: Int, val y: Int)

    private val handler = Handler(Looper.getMainLooper())
    private val cols = 20
    private val rows = 28
    private val snake = mutableListOf<Cell>()
    private var food = Cell(14, 14)
    private var direction = Direction.RIGHT
    private var nextDirection = Direction.RIGHT
    private var score = 0
    var isPaused = true
        private set
    var isGameOver = false
        private set
    var onScoreChanged: ((Int) -> Unit)? = null
    var onGameOver: (() -> Unit)? = null

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(17, 26, 39) }
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(28, 148, 163, 184); strokeWidth = 1f }
    private val snakePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(52, 211, 153) }
    private val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(110, 231, 183) }
    private val foodPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(251, 113, 133) }
    private val overlayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(205, 8, 13, 22) }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        textSize = 22f
        typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
    }
    private var cellSize = 0f
    private var offsetX = 0f
    private var offsetY = 0f
    private var downX = 0f
    private var downY = 0f

    private val tick = object : Runnable {
        override fun run() {
            if (isPaused || isGameOver) return
            step()
            invalidate()
            if (!isGameOver && !isPaused) handler.postDelayed(this, (145L - (score / 5) * 7L).coerceAtLeast(70L))
        }
    }

    init { reset() }

    fun resumeGame() {
        if (isGameOver) return
        isPaused = false
        handler.removeCallbacks(tick)
        handler.postDelayed(tick, 160L)
        invalidate()
    }

    fun pauseGame() {
        isPaused = true
        handler.removeCallbacks(tick)
        invalidate()
    }

    fun stopGame() {
        isPaused = true
        handler.removeCallbacks(tick)
    }

    fun restartGame() {
        handler.removeCallbacks(tick)
        reset()
        isPaused = false
        isGameOver = false
        handler.postDelayed(tick, 160L)
        invalidate()
    }

    fun changeDirection(value: Direction) {
        val opposite = when (direction) {
            Direction.UP -> Direction.DOWN
            Direction.DOWN -> Direction.UP
            Direction.LEFT -> Direction.RIGHT
            Direction.RIGHT -> Direction.LEFT
        }
        if (value != opposite) nextDirection = value
    }

    private fun reset() {
        snake.clear()
        snake.add(Cell(10, 14))
        snake.add(Cell(9, 14))
        snake.add(Cell(8, 14))
        direction = Direction.RIGHT
        nextDirection = Direction.RIGHT
        score = 0
        isGameOver = false
        isPaused = true
        placeFood()
        onScoreChanged?.invoke(score)
    }

    private fun placeFood() {
        var candidate: Cell
        do {
            candidate = Cell(Random.nextInt(cols), Random.nextInt(rows))
        } while (snake.contains(candidate))
        food = candidate
    }

    private fun step() {
        direction = nextDirection
        val head = snake.first()
        val next = when (direction) {
            Direction.UP -> Cell(head.x, head.y - 1)
            Direction.DOWN -> Cell(head.x, head.y + 1)
            Direction.LEFT -> Cell(head.x - 1, head.y)
            Direction.RIGHT -> Cell(head.x + 1, head.y)
        }
        val grows = next == food
        val bodyToCheck = if (grows) snake else snake.dropLast(1)
        if (next.x !in 0 until cols || next.y !in 0 until rows || bodyToCheck.contains(next)) {
            isGameOver = true
            isPaused = true
            onGameOver?.invoke()
            return
        }
        snake.add(0, next)
        if (grows) {
            score++
            onScoreChanged?.invoke(score)
            placeFood()
        } else {
            snake.removeAt(snake.lastIndex)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val available = minOf(width.toFloat(), height.toFloat() * cols / rows)
        cellSize = available / cols
        val boardWidth = cellSize * cols
        val boardHeight = cellSize * rows
        offsetX = (width - boardWidth) / 2f
        offsetY = (height - boardHeight) / 2f

        canvas.drawRoundRect(RectF(offsetX - 5, offsetY - 5, offsetX + boardWidth + 5, offsetY + boardHeight + 5),
            18f, 18f, backgroundPaint)
        for (x in 0..cols) {
            val px = offsetX + x * cellSize
            canvas.drawLine(px, offsetY, px, offsetY + boardHeight, gridPaint)
        }
        for (y in 0..rows) {
            val py = offsetY + y * cellSize
            canvas.drawLine(offsetX, py, offsetX + boardWidth, py, gridPaint)
        }

        val foodRect = rect(food)
        canvas.drawCircle(foodRect.centerX(), foodRect.centerY(), cellSize * 0.34f, foodPaint)
        snake.forEachIndexed { index, cell ->
            val r = rect(cell).apply { inset(cellSize * 0.09f, cellSize * 0.09f) }
            canvas.drawRoundRect(r, cellSize * 0.28f, cellSize * 0.28f, if (index == 0) headPaint else snakePaint)
        }

        if (isPaused || isGameOver) {
            canvas.drawRoundRect(RectF(offsetX, offsetY, offsetX + boardWidth, offsetY + boardHeight),
                14f, 14f, overlayPaint)
            textPaint.textSize = cellSize * 1.15f
            canvas.drawText(if (isGameOver) "ИГРА ОКОНЧЕНА" else "ПАУЗА",
                width / 2f, height / 2f, textPaint)
            textPaint.textSize = cellSize * 0.58f
            textPaint.typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL)
            canvas.drawText(if (isGameOver) "Нажми «Заново»" else "Нажми «Продолжить»",
                width / 2f, height / 2f + cellSize * 1.5f, textPaint)
            textPaint.typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        }
    }

    private fun rect(cell: Cell) = RectF(
        offsetX + cell.x * cellSize,
        offsetY + cell.y * cellSize,
        offsetX + (cell.x + 1) * cellSize,
        offsetY + (cell.y + 1) * cellSize
    )

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                return true
            }
            MotionEvent.ACTION_UP -> {
                val dx = event.x - downX
                val dy = event.y - downY
                if (maxOf(abs(dx), abs(dy)) > 28f) {
                    if (abs(dx) > abs(dy)) changeDirection(if (dx > 0) Direction.RIGHT else Direction.LEFT)
                    else changeDirection(if (dy > 0) Direction.DOWN else Direction.UP)
                }
                return true
            }
        }
        return true
    }
}
