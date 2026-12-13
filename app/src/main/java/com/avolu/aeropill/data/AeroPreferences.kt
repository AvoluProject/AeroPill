package com.avolu.aeropill.data

import android.content.Context
import com.avolu.aeropill.core.AeroConstants

class AeroPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(AeroConstants.PREFS_NAME, Context.MODE_PRIVATE)

    var autoHideSeconds: Int
        get() = prefs.getInt("auto_hide_seconds", AeroConstants.AUTO_HIDE_DEFAULT_SECONDS)
            .coerceIn(AeroConstants.AUTO_HIDE_MIN_SECONDS, AeroConstants.AUTO_HIDE_MAX_SECONDS)
        set(value) = prefs.edit().putInt("auto_hide_seconds", value.coerceIn(1, 30)).apply()

    var edgeSnapEnabled: Boolean
        get() = prefs.getBoolean("edge_snap", true)
        set(value) = prefs.edit().putBoolean("edge_snap", value).apply()

    var hapticsEnabled: Boolean
        get() = prefs.getBoolean("haptics", true)
        set(value) = prefs.edit().putBoolean("haptics", value).apply()

    var panelHeightPercent: Int
        get() = prefs.getInt("panel_height_percent", 90).coerceIn(45, 96)
        set(value) = prefs.edit().putInt("panel_height_percent", value.coerceIn(45, 96)).apply()

    var panelWidthPercent: Int
        get() = prefs.getInt("panel_width_percent", 96).coerceIn(55, 100)
        set(value) = prefs.edit().putInt("panel_width_percent", value.coerceIn(55, 100)).apply()

    var panelX: Int
        get() = prefs.getInt("panel_x", -1)
        set(value) = prefs.edit().putInt("panel_x", value).apply()

    var panelY: Int
        get() = prefs.getInt("panel_y", -1)
        set(value) = prefs.edit().putInt("panel_y", value).apply()

    var googleWindowX: Int
        get() = prefs.getInt("google_window_x", -1)
        set(value) = prefs.edit().putInt("google_window_x", value).apply()

    var googleWindowY: Int
        get() = prefs.getInt("google_window_y", -1)
        set(value) = prefs.edit().putInt("google_window_y", value).apply()

    var googleWindowWidthPercent: Int
        get() = prefs.getInt("google_window_width_percent", 94).coerceIn(55, 100)
        set(value) = prefs.edit().putInt("google_window_width_percent", value.coerceIn(55, 100)).apply()

    var googleWindowHeightPercent: Int
        get() = prefs.getInt("google_window_height_percent", 72).coerceIn(40, 94)
        set(value) = prefs.edit().putInt("google_window_height_percent", value.coerceIn(40, 94)).apply()

    var accentColor: Int
        get() = prefs.getInt("accent_color", 0xFFC2CDFF.toInt())
        set(value) = prefs.edit().putInt("accent_color", value).apply()

    var pillX: Int
        get() = prefs.getInt("pill_x", -1)
        set(value) = prefs.edit().putInt("pill_x", value).apply()

    var pillY: Int
        get() = prefs.getInt("pill_y", -1)
        set(value) = prefs.edit().putInt("pill_y", value).apply()


    var floatingMode: String
        get() = prefs.getString("floating_mode", "PILL") ?: "PILL"
        set(value) = prefs.edit().putString("floating_mode", value.coerceInMode()).apply()

    var floatingOpacity: Int
        get() = prefs.getInt("floating_opacity", 96).coerceIn(0, 100)
        set(value) = prefs.edit().putInt("floating_opacity", value.coerceIn(0, 100)).apply()

    var floatingScale: Int
        get() = prefs.getInt("floating_scale", 100).coerceIn(70, 140)
        set(value) = prefs.edit().putInt("floating_scale", value.coerceIn(70, 140)).apply()

    var tapOpensLastPosition: Boolean
        get() = prefs.getBoolean("tap_last_position", true)
        set(value) = prefs.edit().putBoolean("tap_last_position", value).apply()

    var floatingAutoHide: Boolean
        get() = prefs.getBoolean("floating_auto_hide", true)
        set(value) = prefs.edit().putBoolean("floating_auto_hide", value).apply()

    private fun String.coerceInMode(): String = if (this in setOf("PILL", "BUBBLE", "SIDE", "ISLAND", "COMPACT")) this else "PILL"

    var lastTab: String
        get() = prefs.getString("last_tab", "BROWSER") ?: "BROWSER"
        set(value) = prefs.edit().putString("last_tab", value).apply()

    var browserHome: String
        get() = prefs.getString("browser_home", "https://www.google.com/") ?: "https://www.google.com/"
        set(value) = prefs.edit().putString("browser_home", value).apply()

    var timerFinishAt: Long
        get() = prefs.getLong("timer_finish_at", 0L)
        set(value) = prefs.edit().putLong("timer_finish_at", value).apply()

    var timerRemainingMs: Long
        get() = prefs.getLong("timer_remaining_ms", 0L)
        set(value) = prefs.edit().putLong("timer_remaining_ms", value.coerceAtLeast(0L)).apply()

    var stopwatchBaseMs: Long
        get() = prefs.getLong("stopwatch_base_ms", 0L)
        set(value) = prefs.edit().putLong("stopwatch_base_ms", value.coerceAtLeast(0L)).apply()

    var stopwatchStartedAt: Long
        get() = prefs.getLong("stopwatch_started_at", 0L)
        set(value) = prefs.edit().putLong("stopwatch_started_at", value.coerceAtLeast(0L)).apply()
}
