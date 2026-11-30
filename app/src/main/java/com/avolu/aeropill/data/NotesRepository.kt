package com.avolu.aeropill.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class NotesRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("aerowind_notes", Context.MODE_PRIVATE)

    @Synchronized
    fun all(): List<Note> {
        val raw = prefs.getString("items", "[]") ?: "[]"
        val data = runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
        return buildList {
            for (i in 0 until data.length()) {
                val item = data.optJSONObject(i) ?: continue
                val id = item.optString("id")
                if (id.isBlank()) continue
                add(Note(id, item.optString("title"), item.optString("body"), item.optLong("updatedAt")))
            }
        }.sortedByDescending { it.updatedAt }
    }

    @Synchronized
    fun save(note: Note): Note {
        val items = all().filterNot { it.id == note.id }.toMutableList()
        val clean = note.copy(
            title = note.title.trim().take(80),
            body = note.body.take(20_000),
            updatedAt = System.currentTimeMillis()
        )
        items.add(clean)
        write(items)
        return clean
    }

    @Synchronized
    fun create(): Note = save(Note(UUID.randomUUID().toString(), "Catatan baru", "", System.currentTimeMillis()))

    @Synchronized
    fun delete(id: String) = write(all().filterNot { it.id == id })

    private fun write(items: List<Note>) {
        val json = JSONArray()
        items.take(100).forEach { note ->
            json.put(JSONObject()
                .put("id", note.id)
                .put("title", note.title)
                .put("body", note.body)
                .put("updatedAt", note.updatedAt))
        }
        prefs.edit().putString("items", json.toString()).apply()
    }
}
