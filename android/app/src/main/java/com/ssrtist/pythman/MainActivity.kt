package com.ssrtist.pythman

import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Choreographer
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.ssrtist.pythman.audio.SoundManager
import com.ssrtist.pythman.engine.Direction
import com.ssrtist.pythman.engine.GameConstants
import com.ssrtist.pythman.engine.GameEngine
import com.ssrtist.pythman.engine.GameState
import com.ssrtist.pythman.storage.HighScoreStore
import com.ssrtist.pythman.ui.DPadView
import com.ssrtist.pythman.ui.GameView

class MainActivity : AppCompatActivity(), Choreographer.FrameCallback {

    private lateinit var store: HighScoreStore
    private lateinit var soundManager: SoundManager
    private lateinit var engine: GameEngine

    private lateinit var rootContainer: FrameLayout
    private lateinit var contentColumn: LinearLayout
    private lateinit var topBar: LinearLayout
    private lateinit var gameView: GameView
    private lateinit var dpadContainer: FrameLayout
    private lateinit var dpadView: DPadView

    private lateinit var pauseButton: TextView
    private lateinit var soundButton: TextView
    private lateinit var dpadButton: TextView

    private var loopRunning = false
    private var lastFrameNanos = 0L
    private var accumulatorNanos = 0L
    private val tickNanos = 1_000_000_000L / GameConstants.FPS

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        store = HighScoreStore(this)
        soundManager = SoundManager(this, initialEnabled = store.soundEnabled)
        engine = GameEngine(
            initialHighScore = store.highScore,
            onSoundEvent = { event -> soundManager.handleEvent(event) },
            onHighScoreChanged = { newHigh -> store.highScore = newHigh }
        )

        buildLayout()
        enableImmersiveFullscreen()
        applyOrientationLayout(resources.configuration.orientation)
        updateHudButtons()
        registerBackNavigation()
    }

    private fun buildLayout() {
        rootContainer = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
        }

        contentColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT)
        }

        topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL or Gravity.END
            setPadding(dp(12), dp(8), dp(12), dp(6))
        }

        pauseButton = createHudButton(getString(R.string.pause)) {
            engine.togglePause()
            updateHudButtons()
            gameView.invalidate()
        }
        soundButton = createHudButton(getString(R.string.sound_on)) {
            val next = !soundManager.enabled
            soundManager.enabled = next
            store.soundEnabled = next
            updateHudButtons()
        }
        dpadButton = createHudButton(getString(R.string.dpad_on)) {
            val next = !store.dpadVisible
            store.dpadVisible = next
            applyOrientationLayout(resources.configuration.orientation)
            updateHudButtons()
        }

        topBar.addView(pauseButton)
        topBar.addView(soundButton)
        topBar.addView(dpadButton)

        gameView = GameView(this).apply {
            engine = this@MainActivity.engine
            onSwipeDirection = { dir ->
                this@MainActivity.engine.requestDirection(dir)
            }
            onTapOverlay = {
                if (this@MainActivity.engine.onPrimaryAction()) {
                    updateHudButtons()
                    invalidate()
                }
            }
        }

        dpadView = DPadView(this).apply {
            onDirectionSelected = { dir ->
                this@MainActivity.engine.requestDirection(dir)
            }
        }

        dpadContainer = FrameLayout(this)

        contentColumn.addView(topBar, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        contentColumn.addView(gameView, LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f))
        contentColumn.addView(dpadContainer, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))

        rootContainer.addView(contentColumn)
        setContentView(rootContainer)

        // Respect display cutouts and system bar insets cleanly
        ViewCompat.setOnApplyWindowInsetsListener(rootContainer) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.displayCutout())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
    }

    private fun createHudButton(label: String, onClick: () -> Unit): TextView {
        val bg = GradientDrawable().apply {
            setColor(Color.rgb(16, 22, 42))
            setStroke(dp(1), Color.rgb(173, 216, 230))
            cornerRadius = dp(8).toFloat()
        }
        return TextView(this).apply {
            text = label
            setTextColor(Color.YELLOW)
            textSize = 12f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            background = bg
            setPadding(dp(12), dp(6), dp(12), dp(6))
            layoutParams = LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT).apply {
                marginStart = dp(8)
            }
            setOnClickListener { onClick() }
        }
    }

    private fun applyOrientationLayout(orientation: Int) {
        // Detach D-Pad from previous parent before re-attaching
        (dpadView.parent as? android.view.ViewGroup)?.removeView(dpadView)

        val showDpad = store.dpadVisible
        if (!showDpad) {
            dpadContainer.visibility = View.GONE
            return
        }

        if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
            // Landscape: keep full height for the 4:3 maze and float D-pad in bottom-right margin
            dpadContainer.visibility = View.GONE
            val padSize = dp(156)
            val params = FrameLayout.LayoutParams(padSize, padSize, Gravity.BOTTOM or Gravity.END).apply {
                setMargins(dp(12), dp(12), dp(16), dp(16))
            }
            dpadView.alpha = 0.85f
            rootContainer.addView(dpadView, params)
        } else {
            // Portrait: dedicate a comfortable thumb zone below the maze
            dpadContainer.visibility = View.VISIBLE
            val padSize = dp(196)
            val params = FrameLayout.LayoutParams(padSize, padSize, Gravity.CENTER).apply {
                setMargins(0, dp(8), 0, dp(16))
            }
            dpadView.alpha = 1.0f
            dpadContainer.addView(dpadView, params)
        }
    }

    private fun updateHudButtons() {
        val state = engine.state
        pauseButton.visibility = if (state == GameState.PLAYING || state == GameState.PAUSED || state == GameState.READY) {
            View.VISIBLE
        } else {
            View.INVISIBLE
        }
        pauseButton.text = if (state == GameState.PAUSED) {
            getString(R.string.resume)
        } else {
            getString(R.string.pause)
        }
        soundButton.text = if (soundManager.enabled) {
            getString(R.string.sound_on)
        } else {
            getString(R.string.sound_off)
        }
        dpadButton.text = if (store.dpadVisible) {
            getString(R.string.dpad_on)
        } else {
            getString(R.string.dpad_off)
        }
    }

    private fun enableImmersiveFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    private fun registerBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when (engine.state) {
                    GameState.PLAYING, GameState.READY -> {
                        engine.pauseGame()
                        updateHudButtons()
                        gameView.invalidate()
                    }
                    GameState.PAUSED, GameState.GAME_OVER, GameState.VICTORY, GameState.LEVEL_CLEARED -> {
                        engine.returnToTitle()
                        updateHudButtons()
                        gameView.invalidate()
                    }
                    GameState.DYING -> Unit
                    GameState.TITLE -> {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        })
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        applyOrientationLayout(newConfig.orientation)
    }

    override fun onResume() {
        super.onResume()
        enableImmersiveFullscreen()
        soundManager.onResume()
        startGameLoop()
    }

    override fun onPause() {
        super.onPause()
        stopGameLoop()
        if (engine.state == GameState.PLAYING || engine.state == GameState.READY) {
            engine.pauseGame()
            updateHudButtons()
        }
        soundManager.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopGameLoop()
        soundManager.release()
    }

    private fun startGameLoop() {
        if (loopRunning) return
        loopRunning = true
        lastFrameNanos = 0L
        accumulatorNanos = 0L
        Choreographer.getInstance().postFrameCallback(this)
    }

    private fun stopGameLoop() {
        if (!loopRunning) return
        loopRunning = false
        Choreographer.getInstance().removeFrameCallback(this)
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (!loopRunning) return

        if (lastFrameNanos != 0L) {
            // Clamp delta to avoid multi-tick spikes after pauses
            val delta = (frameTimeNanos - lastFrameNanos).coerceIn(0L, 100_000_000L)
            accumulatorNanos += delta
            val prevState = engine.state
            while (accumulatorNanos >= tickNanos) {
                engine.tick()
                accumulatorNanos -= tickNanos
            }
            if (engine.state != prevState) {
                updateHudButtons()
            }
        }
        lastFrameNanos = frameTimeNanos
        gameView.invalidate()
        Choreographer.getInstance().postFrameCallback(this)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_W -> {
                engine.requestDirection(Direction.UP)
                return true
            }
            KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_S -> {
                engine.requestDirection(Direction.DOWN)
                return true
            }
            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_A -> {
                engine.requestDirection(Direction.LEFT)
                return true
            }
            KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_D -> {
                engine.requestDirection(Direction.RIGHT)
                return true
            }
            KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_DPAD_CENTER -> {
                if (engine.onPrimaryAction()) {
                    updateHudButtons()
                    gameView.invalidate()
                    return true
                }
            }
            KeyEvent.KEYCODE_P -> {
                engine.togglePause()
                updateHudButtons()
                gameView.invalidate()
                return true
            }
            KeyEvent.KEYCODE_M -> {
                val next = !soundManager.enabled
                soundManager.enabled = next
                store.soundEnabled = next
                updateHudButtons()
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
