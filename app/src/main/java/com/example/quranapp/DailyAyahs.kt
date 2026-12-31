package com.example.quranapp

import android.content.Context
import org.json.JSONArray
import java.util.Calendar
import java.util.TimeZone

data class DailyAyah(
    val number: Int,
    val arabicText: String,
    val urduTranslation: String,
    val surahName: String,
    val ayahNumber: Int,
    val topic: String,
    val theme: String = "hereafter",
    val styleVariant: Int = 0
)

object DailyAyahs {

    private const val ASSET_FILE = "daily_ayahs_365.json"
    private const val MILLIS_PER_DAY = 86_400_000L

    @Volatile
    private var loadedAyahs: List<DailyAyah>? = null

    /**
     * Minimal built-in fallback used only if assets haven't been initialized yet
     * (e.g., pure JVM unit tests without an Android Context).
     */
    private val fallbackAyahs: List<DailyAyah> = listOf(
        DailyAyah(
            number = 1,
            arabicText = "إِنَّ مَعَ ٱلْعُسْرِ يُسْرًۭا",
            urduTranslation = "(اور) بے شک مشکل کے ساتھ آسانی ہے",
            surahName = "سورۃ الشرح",
            ayahNumber = 6,
            topic = "امید اور آسانی",
            theme = "ocean",
            styleVariant = 0
        ),
        DailyAyah(
            number = 2,
            arabicText = "أَلَا بِذِكْرِ ٱللَّهِ تَطْمَئِنُّ ٱلْقُلُوبُ",
            urduTranslation = "سن رکھو کہ خدا کی یاد سے دل آرام پاتے ہیں",
            surahName = "سورۃ الرعد",
            ayahNumber = 28,
            topic = "سکونِ قلب",
            theme = "ocean",
            styleVariant = 1
        ),
        DailyAyah(
            number = 3,
            arabicText = "لَئِن شَكَرْتُمْ لَأَزِيدَنَّكُمْ",
            urduTranslation = "اگر شکر کرو گے تو تمہیں اور زیادہ دوں گا",
            surahName = "سورۃ ابراہیم",
            ayahNumber = 7,
            topic = "شکر گزاری",
            theme = "garden",
            styleVariant = 2
        )
    )

    val ayahs: List<DailyAyah>
        get() = loadedAyahs ?: fallbackAyahs

    /**
     * Loads all 365 verified short reformative & Hereafter Quranic ayahs from assets once.
     * Safe to call multiple times from UI or Application startup.
     */
    fun ensureLoaded(context: Context): List<DailyAyah> {
        loadedAyahs?.let { return it }
        synchronized(this) {
            loadedAyahs?.let { return it }
            val parsed = runCatching {
                val jsonText = context.assets.open(ASSET_FILE).bufferedReader(Charsets.UTF_8).use {
                    it.readText()
                }
                parseJson(jsonText)
            }.getOrElse { emptyList() }
            val result = if (parsed.isNotEmpty()) parsed else fallbackAyahs
            loadedAyahs = result
            return result
        }
    }

    internal fun parseJson(jsonText: String): List<DailyAyah> {
        val array = JSONArray(jsonText)
        val list = ArrayList<DailyAyah>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            list.add(
                DailyAyah(
                    number = obj.getInt("n"),
                    arabicText = obj.getString("ar"),
                    urduTranslation = obj.getString("ur"),
                    surahName = obj.getString("surah"),
                    ayahNumber = obj.getInt("a"),
                    topic = obj.getString("topic"),
                    theme = obj.optString("theme", "hereafter"),
                    styleVariant = obj.optInt("style", i % 30)
                )
            )
        }
        return list
    }

    /**
     * Returns the 0-based verse index for the given local calendar date using Day-of-Year
     * (1..365, with Dec 31 on leap years gracefully wrapping cleanly via modulo).
     */
    fun getIndexForCalendar(
        calendar: Calendar = Calendar.getInstance(),
        listSize: Int = ayahs.size
    ): Int {
        if (listSize <= 0) return 0
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR) - 1
        return ((dayOfYear % listSize) + listSize) % listSize
    }

    fun getAyahForCalendar(
        calendar: Calendar = Calendar.getInstance(),
        source: List<DailyAyah> = ayahs
    ): DailyAyah {
        val index = getIndexForCalendar(calendar, source.size)
        return source[index]
    }

    fun getAyahByIndex(index: Int, source: List<DailyAyah> = ayahs): DailyAyah {
        val size = source.size
        val safe = ((index % size) + size) % size
        return source[safe]
    }

    fun getCurrentEpochDay(calendar: Calendar = Calendar.getInstance()): Long {
        val utcNoon = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH),
                12,
                0,
                0
            )
        }
        return utcNoon.timeInMillis / MILLIS_PER_DAY
    }
}
