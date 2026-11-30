package com.avolu.aeropill.miniapps.time

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.avolu.aeropill.core.FocusTimerController
import com.avolu.aeropill.core.StopwatchController
import com.avolu.aeropill.core.TimeFormat
import com.avolu.aeropill.ui.UiKit
import com.avolu.aeropill.workspace.MiniAppScreen

class TimeScreen(
    private val context: Context,
    private val focusTimer: FocusTimerController,
    private val stopwatch: StopwatchController
) : MiniAppScreen {
    private val handler = Handler(Looper.getMainLooper())
    private val timerValue = UiKit.text(context, "00:00", 34f, UiKit.WHITE, true)
    private val timerState = UiKit.text(context, "Siap fokus", 12f, UiKit.MUTED)
    private val stopwatchValue = UiKit.text(context, "00:00", 34f, UiKit.WHITE, true)
    private val laps = UiKit.column(context)
    private lateinit var timerPanel: View
    private lateinit var stopwatchPanel: View
    private lateinit var timerInput: android.widget.EditText
    private val tick = object : Runnable {
        override fun run() {
            updateStopwatch()
            if (stopwatch.isRunning()) handler.postDelayed(this, 250L)
        }
    }
    override val view: View = buildView()

    init {
        focusTimer.attach { remaining, running ->
            timerValue.text = TimeFormat.clock(remaining)
            timerState.text = if (running) "Sedang berjalan" else if (remaining > 0L) "Dijeda" else "Siap fokus"
        }
        updateStopwatch()
    }

    private fun buildView(): View {
        val root = UiKit.column(context, 2)
        root.addView(UiKit.title(context, "Waktu & fokus"))
        root.addView(UiKit.text(context, "Timer tetap berjalan selama AeroWind aktif.", 12f, UiKit.MUTED))
        val switcher = UiKit.row(context)
        switcher.addView(UiKit.button(context, "Timer fokus", true) { showTimer() }, LinearLayout.LayoutParams(0, UiKit.dp(context, 42), 1f))
        switcher.addView(UiKit.button(context, "Stopwatch", false) { showStopwatch() }, LinearLayout.LayoutParams(0, UiKit.dp(context, 42), 1f).apply { leftMargin = UiKit.dp(context, 8) })
        root.addView(switcher, LinearLayout.LayoutParams(-1, -2).apply { topMargin = UiKit.dp(context, 12) })

        val panels = UiKit.column(context)
        timerPanel = buildTimerPanel()
        stopwatchPanel = buildStopwatchPanel().apply { visibility = View.GONE }
        panels.addView(timerPanel)
        panels.addView(stopwatchPanel)
        root.addView(panels, LinearLayout.LayoutParams(-1, 0, 1f).apply { topMargin = UiKit.dp(context, 12) })
        return root
    }

    private fun buildTimerPanel(): View {
        val panel = UiKit.card(context)
        panel.addView(UiKit.text(context, "TIMER FOKUS", 10f, UiKit.MUTED, true))
        timerValue.gravity = android.view.Gravity.CENTER
        timerValue.setPadding(0, UiKit.dp(context, 22), 0, UiKit.dp(context, 4))
        panel.addView(timerValue)
        timerState.gravity = android.view.Gravity.CENTER
        panel.addView(timerState)
        timerInput = UiKit.input(context, "Durasi dalam detik")
        timerInput.setText("1500")
        panel.addView(timerInput, LinearLayout.LayoutParams(-1, UiKit.dp(context, 48)).apply { topMargin = UiKit.dp(context, 17) })
        val presets = UiKit.row(context)
        listOf(5, 15, 25, 45).forEach { minutes ->
            presets.addView(UiKit.button(context, "${minutes}m") { timerInput.setText((minutes * 60).toString()) },
                LinearLayout.LayoutParams(0, UiKit.dp(context, 40), 1f).apply { rightMargin = UiKit.dp(context, 4) })
        }
        panel.addView(presets, LinearLayout.LayoutParams(-1, -2).apply { topMargin = UiKit.dp(context, 8) })
        val actions = UiKit.row(context)
        actions.addView(UiKit.button(context, "Mulai / Lanjut", true) {
            if (!focusTimer.isRunning() && focusTimer.remainingMillis() > 0L) {
                focusTimer.resume()
            } else {
                val seconds = timerInput.text.toString().toLongOrNull()?.coerceIn(1L, 86_400L) ?: 1500L
                focusTimer.start(seconds)
            }
        }, LinearLayout.LayoutParams(0, UiKit.dp(context, 44), 1f))
        actions.addView(UiKit.button(context, "Jeda", false) { focusTimer.pause() },
            LinearLayout.LayoutParams(0, UiKit.dp(context, 44), 1f).apply { leftMargin = UiKit.dp(context, 7) })
        actions.addView(UiKit.button(context, "Reset", false) { focusTimer.stop() },
            LinearLayout.LayoutParams(0, UiKit.dp(context, 44), 1f).apply { leftMargin = UiKit.dp(context, 7) })
        panel.addView(actions, LinearLayout.LayoutParams(-1, -2).apply { topMargin = UiKit.dp(context, 12) })
        return panel
    }

    private fun buildStopwatchPanel(): View {
        val panel = UiKit.card(context)
        panel.addView(UiKit.text(context, "STOPWATCH", 10f, UiKit.MUTED, true))
        stopwatchValue.gravity = android.view.Gravity.CENTER
        stopwatchValue.setPadding(0, UiKit.dp(context, 24), 0, UiKit.dp(context, 20))
        panel.addView(stopwatchValue)
        val actions = UiKit.row(context)
        actions.addView(UiKit.button(context, "Mulai", true) {
            stopwatch.start()
            updateStopwatch()
        }, LinearLayout.LayoutParams(0, UiKit.dp(context, 44), 1f))
        actions.addView(UiKit.button(context, "Putaran", false) { addLap() },
            LinearLayout.LayoutParams(0, UiKit.dp(context, 44), 1f).apply { leftMargin = UiKit.dp(context, 7) })
        actions.addView(UiKit.button(context, "Jeda", false) {
            stopwatch.pause()
            updateStopwatch()
        }, LinearLayout.LayoutParams(0, UiKit.dp(context, 44), 1f).apply { leftMargin = UiKit.dp(context, 7) })
        actions.addView(UiKit.button(context, "Reset", false) {
            stopwatch.reset()
            laps.removeAllViews()
            updateStopwatch()
        }, LinearLayout.LayoutParams(0, UiKit.dp(context, 44), 1f).apply { leftMargin = UiKit.dp(context, 7) })
        panel.addView(actions)
        panel.addView(UiKit.text(context, "PUTARAN", 10f, UiKit.MUTED, true).apply {
            setPadding(0, UiKit.dp(context, 17), 0, UiKit.dp(context, 7))
        })
        panel.addView(laps)
        return UiKit.scroll(context, panel)
    }

    private fun showTimer() {
        timerPanel.visibility = View.VISIBLE
        stopwatchPanel.visibility = View.GONE
    }

    private fun showStopwatch() {
        timerPanel.visibility = View.GONE
        stopwatchPanel.visibility = View.VISIBLE
        updateStopwatch()
    }

    private fun updateStopwatch() {
        stopwatchValue.text = TimeFormat.clock(stopwatch.elapsedMillis())
        if (stopwatch.isRunning()) handler.removeCallbacks(tick).also { handler.postDelayed(tick, 250L) }
        else handler.removeCallbacks(tick)
    }

    private fun addLap() {
        if (!stopwatch.isRunning()) return
        val time = stopwatch.addLap()
        val item = UiKit.text(context, "Putaran ${stopwatch.lapTimes().size}     ${TimeFormat.clock(time)}", 12f, UiKit.WHITE)
        item.setPadding(0, UiKit.dp(context, 7), 0, UiKit.dp(context, 7))
        laps.addView(item, 0)
    }

    override fun onShown() {
        updateStopwatch()
    }

    override fun onHidden() {
        handler.removeCallbacks(tick)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        focusTimer.attach(null)
    }
}
