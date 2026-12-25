package com.example.quranapp

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject

enum class ReadingColorMode(val key: String) {
    DAY("day"),
    SEPIA("sepia"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): ReadingColorMode {
            return entries.firstOrNull { it.key == key } ?: DAY
        }
    }
}

enum class AppThemeOption(val key: String, val isDark: Boolean) {
    CLASSIC_LIGHT("classic_light", false),
    DEEP_NAVY("deep_navy", true),
    DARK_EMERALD("dark_emerald", true),
    CHARCOAL_DARK("charcoal_dark", true),
    ROYAL_PLUM("royal_plum", true);

    companion object {
        fun fromKey(key: String?): AppThemeOption {
            return entries.firstOrNull { it.key == key } ?: CLASSIC_LIGHT
        }
    }
}

enum class BookmarkType(
    val key: String,
    val defaultUrduLabel: String,
    val colorHex: Long
) {
    SABAQ("sabaq", "سبق", 0xFF146C4B),
    SABQI("sabqi", "سبقی", 0xFF1B5E86),
    MANZIL("manzil", "منزل", 0xFFC5891B),
    CUSTOM("custom", "ذاتی نشانی", 0xFF7B3759);

    companion object {
        fun fromKey(key: String?): BookmarkType {
            return entries.firstOrNull { it.key == key } ?: CUSTOM
        }
    }
}

data class QuranBookmark(
    val id: String,
    val type: BookmarkType,
    val label: String,
    val pageIndex: Int,
    val createdAtMillis: Long
)

data class QuranReminder(
    val id: Int,
    val title: String,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean
)

class PrefsRepository(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getLastReadPage(): Int = prefs.getInt(KEY_LAST_READ_PAGE, 0).coerceAtLeast(0)

    fun setLastReadPage(pageIndex: Int) {
        prefs.edit { putInt(KEY_LAST_READ_PAGE, pageIndex.coerceAtLeast(0)) }
    }

    fun getColorMode(): ReadingColorMode =
        ReadingColorMode.fromKey(prefs.getString(KEY_COLOR_MODE, ReadingColorMode.DAY.key))

    fun setColorMode(mode: ReadingColorMode) {
        prefs.edit { putString(KEY_COLOR_MODE, mode.key) }
    }

    fun getAppTheme(): AppThemeOption {
        val saved = prefs.getString(KEY_APP_THEME, null)
        return if (saved != null) {
            AppThemeOption.fromKey(saved)
        } else {
            AppThemeOption.CLASSIC_LIGHT
        }
    }

    fun setAppTheme(theme: AppThemeOption) {
        prefs.edit { putString(KEY_APP_THEME, theme.key) }
    }

    fun isVolumePagingEnabled(): Boolean = prefs.getBoolean(KEY_VOLUME_PAGING_ENABLED, true)

    fun setVolumePagingEnabled(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_VOLUME_PAGING_ENABLED, enabled) }
    }

    fun isVolumeReversed(): Boolean = prefs.getBoolean(KEY_VOLUME_REVERSED, false)

    fun setVolumeReversed(reversed: Boolean) {
        prefs.edit { putBoolean(KEY_VOLUME_REVERSED, reversed) }
    }

    fun isFullScreenMode(): Boolean = prefs.getBoolean(KEY_FULL_SCREEN_MODE, false)

    fun setFullScreenMode(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_FULL_SCREEN_MODE, enabled) }
    }

    fun getBookmarks(): List<QuranBookmark> {
        val raw = prefs.getString(KEY_BOOKMARKS_JSON, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        QuranBookmark(
                            id = obj.getString("id"),
                            type = BookmarkType.fromKey(obj.optString("type")),
                            label = obj.optString("label"),
                            pageIndex = obj.getInt("pageIndex").coerceAtLeast(0),
                            createdAtMillis = obj.optLong("createdAtMillis", 0L)
                        )
                    )
                }
            }.sortedByDescending { it.createdAtMillis }
        }.getOrDefault(emptyList())
    }

    fun upsertHafizBookmark(type: BookmarkType, pageIndex: Int, customLabel: String? = null): QuranBookmark {
        val current = getBookmarks().toMutableList()
        val now = System.currentTimeMillis()
        val bookmark = if (type != BookmarkType.CUSTOM) {
            current.removeAll { it.type == type }
            QuranBookmark(
                id = "hafiz_${type.key}",
                type = type,
                label = type.defaultUrduLabel,
                pageIndex = pageIndex.coerceAtLeast(0),
                createdAtMillis = now
            )
        } else {
            val label = customLabel?.trim().takeUnless { it.isNullOrEmpty() } ?: type.defaultUrduLabel
            QuranBookmark(
                id = "custom_${now}",
                type = BookmarkType.CUSTOM,
                label = label,
                pageIndex = pageIndex.coerceAtLeast(0),
                createdAtMillis = now
            )
        }
        current.add(0, bookmark)
        saveBookmarks(current)
        return bookmark
    }

    fun deleteBookmark(id: String) {
        val updated = getBookmarks().filterNot { it.id == id }
        saveBookmarks(updated)
    }

    private fun saveBookmarks(list: List<QuranBookmark>) {
        val arr = JSONArray()
        list.forEach { b ->
            arr.put(
                JSONObject().apply {
                    put("id", b.id)
                    put("type", b.type.key)
                    put("label", b.label)
                    put("pageIndex", b.pageIndex)
                    put("createdAtMillis", b.createdAtMillis)
                }
            )
        }
        prefs.edit { putString(KEY_BOOKMARKS_JSON, arr.toString()) }
    }

    fun getReminders(): List<QuranReminder> {
        val raw = prefs.getString(KEY_REMINDERS_JSON, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        QuranReminder(
                            id = obj.getInt("id"),
                            title = obj.getString("title"),
                            hour = obj.getInt("hour").coerceIn(0, 23),
                            minute = obj.getInt("minute").coerceIn(0, 59),
                            enabled = obj.optBoolean("enabled", true)
                        )
                    )
                }
            }.sortedWith(compareBy({ it.hour }, { it.minute }))
        }.getOrDefault(emptyList())
    }

    fun addReminder(title: String, hour: Int, minute: Int): QuranReminder {
        val current = getReminders().toMutableList()
        val nextId = prefs.getInt(KEY_NEXT_REMINDER_ID, 1001)
        prefs.edit { putInt(KEY_NEXT_REMINDER_ID, nextId + 1) }
        val reminder = QuranReminder(
            id = nextId,
            title = title.trim().ifEmpty { "تلاوتِ قرآن مجید" },
            hour = hour.coerceIn(0, 23),
            minute = minute.coerceIn(0, 59),
            enabled = true
        )
        current.add(reminder)
        saveReminders(current)
        return reminder
    }

    fun toggleReminder(id: Int, enabled: Boolean): QuranReminder? {
        var updatedItem: QuranReminder? = null
        val updated = getReminders().map { item ->
            if (item.id == id) {
                item.copy(enabled = enabled).also { updatedItem = it }
            } else {
                item
            }
        }
        saveReminders(updated)
        return updatedItem
    }

    fun deleteReminder(id: Int) {
        saveReminders(getReminders().filterNot { it.id == id })
    }

    private fun saveReminders(list: List<QuranReminder>) {
        val arr = JSONArray()
        list.forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("title", r.title)
                    put("hour", r.hour)
                    put("minute", r.minute)
                    put("enabled", r.enabled)
                }
            )
        }
        prefs.edit { putString(KEY_REMINDERS_JSON, arr.toString()) }
    }

    companion object {
        private const val PREFS_NAME = "quran_hafiz_prefs"
        private const val KEY_LAST_READ_PAGE = "last_read_page"
        private const val KEY_COLOR_MODE = "reading_color_mode"
        private const val KEY_APP_THEME = "app_theme"
        private const val KEY_VOLUME_PAGING_ENABLED = "volume_paging_enabled"
        private const val KEY_VOLUME_REVERSED = "volume_reversed"
        private const val KEY_FULL_SCREEN_MODE = "full_screen_mode"
        private const val KEY_BOOKMARKS_JSON = "bookmarks_json"
        private const val KEY_REMINDERS_JSON = "reminders_json"
        private const val KEY_NEXT_REMINDER_ID = "next_reminder_id"
    }
}
