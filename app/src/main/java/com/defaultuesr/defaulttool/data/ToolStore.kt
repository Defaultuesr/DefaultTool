package com.defaultuesr.defaulttool.data


import com.defaultuesr.defaulttool.i18n.Loc
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

data class NoteItem(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val content: String,
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * 本地偏好与轻量数据仓储，全部数据仅保存在设备本地，不联网、不上传。
 */
class ToolStore(context: Context) {
    private val prefs = context.getSharedPreferences("defaulttool_prefs", Context.MODE_PRIVATE)

    init {
        com.defaultuesr.defaulttool.i18n.Loc.init(context)
        com.defaultuesr.defaulttool.i18n.Loc.applyPreference(prefs.getString("language", "system") ?: "system")
    }

    var language by mutableStateOf(prefs.getString("language", "system") ?: "system")
        private set

    fun updateLanguage(value: String) {
        language = value
        prefs.edit().putString("language", value).apply()
        com.defaultuesr.defaulttool.i18n.Loc.applyPreference(value)
    }

    var darkMode by mutableStateOf(prefs.getString("dark_mode", "system") ?: "system")
        private set

    var glassEnabled by mutableStateOf(prefs.getBoolean("glass", false))
        private set

    var accentColor by mutableStateOf(
        Color(prefs.getLong("accent", 0xFF6B5CE7L))
    )
        private set

    var autoCopy by mutableStateOf(prefs.getBoolean("auto_copy", true))
        private set

    var showFavoritesOnly by mutableStateOf(prefs.getBoolean("favorites_only", false))
        private set

    val favorites = mutableStateListOf<String>().apply {
        addAll(prefs.getStringSet("favorites", emptySet()) ?: emptySet())
    }

    val clipboardHistory = mutableStateListOf<String>().apply {
        addAll(prefs.getStringList("clipboard_history").take(20))
    }

    val notes = mutableStateListOf<NoteItem>().apply {
        addAll(prefs.getStringList("notes").mapNotNull { noteFromJson(it) })
    }

    fun updateDarkMode(value: String) {
        darkMode = value
        prefs.edit().putString("dark_mode", value).apply()
    }

    fun updateGlassEnabled(value: Boolean) {
        glassEnabled = value
        prefs.edit().putBoolean("glass", value).apply()
    }

    fun updateAccentColor(value: Color) {
        accentColor = value
        prefs.edit().putLong("accent", value.value.toLong()).apply()
    }

    fun updateAutoCopy(value: Boolean) {
        autoCopy = value
        prefs.edit().putBoolean("auto_copy", value).apply()
    }

    fun updateFavoritesOnly(value: Boolean) {
        showFavoritesOnly = value
        prefs.edit().putBoolean("favorites_only", value).apply()
    }

    fun toggleFavorite(id: String) {
        if (id in favorites) favorites.remove(id) else favorites.add(id)
        prefs.edit().putStringSet("favorites", favorites.toSet()).apply()
    }

    fun addClipboard(text: String) {
        if (text.isBlank()) return
        clipboardHistory.remove(text)
        clipboardHistory.add(0, text.take(400))
        while (clipboardHistory.size > 20) clipboardHistory.removeAt(clipboardHistory.size - 1)
        prefs.edit().putStringList("clipboard_history", clipboardHistory).apply()
    }

    fun clearClipboard() {
        clipboardHistory.clear()
        prefs.edit().putStringList("clipboard_history", emptyList()).apply()
    }

    fun addNote(title: String, content: String) {
        notes.add(0, NoteItem(title = title.ifBlank { Loc.t("未命名笔记") }, content = content))
        prefs.edit().putStringList("notes", notes.map { it.toJson() }).apply()
    }

    fun deleteNote(id: Long) {
        val index = notes.indexOfFirst { it.id == id }
        if (index >= 0) {
            notes.removeAt(index)
            prefs.edit().putStringList("notes", notes.map { it.toJson() }).apply()
        }
    }

    fun clearNotes() {
        notes.clear()
        prefs.edit().putStringList("notes", emptyList()).apply()
    }

    private fun android.content.SharedPreferences.getStringList(key: String): List<String> {
        val raw = getString(key, "") ?: ""
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = org.json.JSONArray(raw)
            (0 until arr.length()).map { arr.getString(it) }
        }.getOrDefault(emptyList())
    }

    private fun android.content.SharedPreferences.Editor.putStringList(
        key: String,
        items: List<String>
    ): android.content.SharedPreferences.Editor {
        val arr = org.json.JSONArray()
        items.forEach { arr.put(it) }
        return putString(key, arr.toString())
    }

    private fun NoteItem.toJson(): String = org.json.JSONObject()
        .put("id", id)
        .put("title", title)
        .put("content", content)
        .put("updatedAt", updatedAt)
        .toString()

}

private fun noteFromJson(raw: String): NoteItem? = runCatching {
    val obj = org.json.JSONObject(raw)
    NoteItem(
        id = obj.optLong("id"),
        title = obj.optString("title"),
        content = obj.optString("content"),
        updatedAt = obj.optLong("updatedAt")
    )
}.getOrNull()
