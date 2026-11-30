package com.avolu.aeropill.core

import android.content.Context
import android.os.SystemClock
import com.avolu.aeropill.data.AeroPreferences

class StopwatchController(context: Context) {
    private val prefs = AeroPreferences(context)
    private val laps = mutableListOf<Long>()

    init {
        val started = prefs.stopwatchStartedAt
        if (started > SystemClock.elapsedRealtime()) {
            prefs.stopwatchStartedAt = 0L
            prefs.stopwatchBaseMs = 0L
        }
    }

    fun isRunning(): Boolean = prefs.stopwatchStartedAt > 0L

    fun elapsedMillis(): Long {
        val base = prefs.stopwatchBaseMs
        val started = prefs.stopwatchStartedAt
        return if (started > 0L) base + (SystemClock.elapsedRealtime() - started).coerceAtLeast(0L) else base
    }

    fun start() {
        if (!isRunning()) prefs.stopwatchStartedAt = SystemClock.elapsedRealtime()
    }

    fun pause() {
        if (isRunning()) {
            prefs.stopwatchBaseMs = elapsedMillis()
            prefs.stopwatchStartedAt = 0L
        }
    }

    fun reset() {
        prefs.stopwatchStartedAt = 0L
        prefs.stopwatchBaseMs = 0L
        laps.clear()
    }

    fun addLap(): Long = elapsedMillis().also { laps.add(0, it) }

    fun lapTimes(): List<Long> = laps.toList()
}
