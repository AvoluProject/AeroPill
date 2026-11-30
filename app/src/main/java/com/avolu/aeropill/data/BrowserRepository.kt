package com.avolu.aeropill.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class BrowserRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("aerowind_browser", Context.MODE_PRIVATE)

    fun addHistory(url: String, title: String?) {
        if (!url.startsWith("http://") && !url.startsWith("https://")) return
        val data = readObjects("history")
        data.removeAll { it.optString("url") == url }
        data.add(0, JSONObject().put("url", url).put("title", title.orEmpty().take(160)).put("time", System.currentTimeMillis()))
        writeObjects("history", data.take(80))
    }

    fun history(): List<Pair<String, String>> = readObjects("history").map {
        it.optString("url") to it.optString("title")
    }

    fun addBookmark(url: String, title: String?) {
        if (!url.startsWith("http://") && !url.startsWith("https://")) return
        val data = readObjects("bookmarks")
        data.removeAll { it.optString("url") == url }
        data.add(0, JSONObject().put("url", url).put("title", title.orEmpty().take(160)))
        writeObjects("bookmarks", data.take(100))
    }

    fun bookmarks(): List<Pair<String, String>> = readObjects("bookmarks").map {
        it.optString("url") to it.optString("title")
    }

    fun removeBookmark(url: String) = writeObjects("bookmarks", readObjects("bookmarks").filterNot { it.optString("url") == url })

    private fun readObjects(key: String): MutableList<JSONObject> {
        val array = runCatching { JSONArray(prefs.getString(key, "[]")) }.getOrDefault(JSONArray())
        return buildList {
            for (i in 0 until array.length()) array.optJSONObject(i)?.let(::add)
        }.toMutableList()
    }

    private fun writeObjects(key: String, values: List<JSONObject>) {
        val array = JSONArray()
        values.forEach(array::put)
        prefs.edit().putString(key, array.toString()).apply()
    }
}
