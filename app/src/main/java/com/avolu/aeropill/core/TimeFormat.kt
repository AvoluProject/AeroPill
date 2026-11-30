package com.avolu.aeropill.core

import java.util.Locale

object TimeFormat {
    fun clock(millis: Long): String {
        val seconds = (millis.coerceAtLeast(0L) / 1000L)
        val hours = seconds / 3600L
        val minutes = (seconds % 3600L) / 60L
        val remainder = seconds % 60L
        return if (hours > 0L) String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, remainder)
        else String.format(Locale.US, "%02d:%02d", minutes, remainder)
    }

    fun shortDate(epochMillis: Long): String =
        java.text.SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(java.util.Date(epochMillis))
}
