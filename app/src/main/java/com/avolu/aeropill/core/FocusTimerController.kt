package com.avolu.aeropill.core

import android.content.Context
import android.os.CountDownTimer
import com.avolu.aeropill.data.AeroPreferences

class FocusTimerController(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = AeroPreferences(appContext)
    private var timer: CountDownTimer? = null
    private var observer: ((Long, Boolean) -> Unit)? = null

    init {
        val finishAt = prefs.timerFinishAt
        if (finishAt > System.currentTimeMillis()) {
            begin(finishAt - System.currentTimeMillis())
        } else {
            prefs.timerFinishAt = 0L
            if (finishAt > 0L) prefs.timerRemainingMs = 0L
        }
    }

    fun attach(callback: ((Long, Boolean) -> Unit)?) {
        observer = callback
        emit()
    }

    fun start(seconds: Long) {
        val duration = seconds.coerceIn(1L, 86_400L) * 1_000L
        prefs.timerRemainingMs = duration
        begin(duration)
    }

    fun pause() {
        val remaining = remainingMillis()
        timer?.cancel()
        timer = null
        prefs.timerFinishAt = 0L
        prefs.timerRemainingMs = remaining
        emit()
    }

    fun resume() {
        val remaining = prefs.timerRemainingMs
        if (remaining > 0L) begin(remaining)
    }

    fun stop() {
        timer?.cancel()
        timer = null
        prefs.timerFinishAt = 0L
        prefs.timerRemainingMs = 0L
        emit()
    }

    fun isRunning(): Boolean = prefs.timerFinishAt > System.currentTimeMillis()

    fun dispose() {
        timer?.cancel()
        timer = null
        observer = null
    }

    fun remainingMillis(): Long {
        val finishAt = prefs.timerFinishAt
        return if (finishAt > 0L) (finishAt - System.currentTimeMillis()).coerceAtLeast(0L)
        else prefs.timerRemainingMs.coerceAtLeast(0L)
    }

    private fun begin(durationMs: Long) {
        timer?.cancel()
        val safeDuration = durationMs.coerceAtLeast(1_000L)
        prefs.timerFinishAt = System.currentTimeMillis() + safeDuration
        prefs.timerRemainingMs = safeDuration
        timer = object : CountDownTimer(safeDuration, 1_000L) {
            override fun onTick(millisUntilFinished: Long) {
                prefs.timerRemainingMs = millisUntilFinished
                emit()
            }

            override fun onFinish() {
                timer = null
                prefs.timerFinishAt = 0L
                prefs.timerRemainingMs = 0L
                AeroWindLogger.record(appContext, "Focus timer completed")
                emit()
            }
        }.start()
        emit()
    }

    private fun emit() {
        observer?.invoke(remainingMillis(), isRunning())
    }
}
