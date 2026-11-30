package com.avolu.aeropill.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object AeroWindLogger {
    private const val KEY_EVENTS = "diagnostic_events"
    private const val LIMIT = 80

    @Synchronized
    fun record(context: Context, message: String) {
        runCatching {
            val prefs = context.getSharedPreferences(AeroConstants.PREFS_NAME, Context.MODE_PRIVATE)
            val old = runCatching { JSONArray(prefs.getString(KEY_EVENTS, "[]")) }.getOrDefault(JSONArray())
            val next = JSONArray()
            val first = (old.length() - LIMIT + 1).coerceAtLeast(0)
            for (i in first until old.length()) next.put(old.optJSONObject(i) ?: JSONObject())
            next.put(JSONObject().put("time", System.currentTimeMillis()).put("message", message.take(240)))
            prefs.edit().putString(KEY_EVENTS, next.toString()).apply()
        }
    }

    fun read(context: Context): List<Pair<Long, String>> {
        val raw = context.getSharedPreferences(AeroConstants.PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_EVENTS, "[]") ?: "[]"
        val json = runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
        return buildList<Pair<Long, String>> {
            for (i in 0 until json.length()) {
                val item = json.optJSONObject(i) ?: continue
                add(item.optLong("time") to item.optString("message"))
            }
        }.asReversed()
    }
}
