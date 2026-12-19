package com.aeronotes.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class NoteItem(val id: Long, val text: String, val done: Boolean = false)

data class NoteTab(val id: Long, val name: String, val items: List<NoteItem> = emptyList())

private var lastId = 0L

/** Unique, increasing id (timestamp-based). */
fun newId(): Long {
    val now = System.currentTimeMillis()
    lastId = if (now > lastId) now else lastId + 1
    return lastId
}

/**
 * Saves every tab and note to a single JSON file in the app's private storage.
 * Nothing ever leaves the phone.
 */
enum class TextSize(val label: String, val scale: Float) {
    SMALL("Small", 0.85f),
    MEDIUM("Medium", 1.0f),
    LARGE("Large", 1.25f),
    EXTRA_LARGE("Extra large", 1.5f)
}

class NoteStore(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun loadTextSize(): TextSize =
        TextSize.entries.firstOrNull { it.name == prefs.getString("text_size", null) } ?: TextSize.MEDIUM

    fun saveTextSize(size: TextSize) {
        prefs.edit().putString("text_size", size.name).apply()
    }

    private val file = File(context.filesDir, "notes.json")
    private val tmp = File(context.filesDir, "notes.json.tmp")
    private val backup = File(context.filesDir, "notes.json.bak")

    fun load(): List<NoteTab> {
        val tabs = parse(file) ?: parse(backup) ?: emptyList()
        return tabs.ifEmpty { listOf(NoteTab(newId(), "My List")) }
    }

    private fun parse(f: File): List<NoteTab>? = try {
        if (!f.exists()) null else {
            val arr = JSONArray(f.readText())
            (0 until arr.length()).map { i ->
                val t = arr.getJSONObject(i)
                val itemsArr = t.optJSONArray("items") ?: JSONArray()
                NoteTab(
                    id = t.getLong("id"),
                    name = t.optString("name", "List"),
                    items = (0 until itemsArr.length()).map { j ->
                        val n = itemsArr.getJSONObject(j)
                        NoteItem(n.getLong("id"), n.optString("text"), n.optBoolean("done"))
                    }
                )
            }
        }
    } catch (e: Exception) {
        null
    }

    fun save(tabs: List<NoteTab>) {
        val arr = JSONArray()
        tabs.forEach { t ->
            val items = JSONArray()
            t.items.forEach { n ->
                items.put(JSONObject().put("id", n.id).put("text", n.text).put("done", n.done))
            }
            arr.put(JSONObject().put("id", t.id).put("name", t.name).put("items", items))
        }
        try {
            tmp.writeText(arr.toString())
            if (file.exists()) file.copyTo(backup, overwrite = true)
            if (!tmp.renameTo(file)) {
                file.writeText(arr.toString())
                tmp.delete()
            }
        } catch (e: Exception) {
            // Storage full or similar: keep the in-memory state; next change retries.
        }
    }
}
