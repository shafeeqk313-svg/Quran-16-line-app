package com.example.quranapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QuranAppTest {

    @Test
    fun verify30ParaIndexMapping() {
        assertEquals(30, QuranIndex.paras.size)
        assertEquals(2, QuranIndex.paras[0].pdfPageIndex)
        assertEquals("الم", QuranIndex.paras[0].arabicName)
        assertEquals(21, QuranIndex.paras[1].pdfPageIndex)
        assertEquals(39, QuranIndex.paras[2].pdfPageIndex)
        assertEquals(255, QuranIndex.paras[14].pdfPageIndex)
        assertEquals(489, QuranIndex.paras[27].pdfPageIndex)
        assertEquals(509, QuranIndex.paras[28].pdfPageIndex)
        assertEquals(529, QuranIndex.paras[29].pdfPageIndex)
        assertEquals("عَمَّ يَتَسَاءَلُونَ", QuranIndex.paras[29].arabicName)
    }

    @Test
    fun verifyParaLookupAndUrduNumerals() {
        assertNull(QuranIndex.getParaForPage(0))
        assertNull(QuranIndex.getParaForPage(1))
        assertEquals(1, QuranIndex.getParaForPage(2)?.number)
        assertEquals(1, QuranIndex.getParaForPage(20)?.number)
        assertEquals(2, QuranIndex.getParaForPage(21)?.number)
        assertEquals(30, QuranIndex.getParaForPage(548)?.number)
        assertEquals(30, QuranIndex.getParaForPage(549)?.number)
        assertNull(QuranIndex.getParaForPage(550))
        assertEquals(549, QuranIndex.getEndPageForPara(30, 550))

        assertEquals(129, QuranIndex.parsePageNumberInput("129"))
        assertEquals(129, QuranIndex.parsePageNumberInput("۱۲۹"))
        assertEquals("۵۲۹", QuranIndex.toUrduDigits(529))
        assertEquals(558, QuranIndex.clampPageIndex(999, 559))
        assertEquals(0, QuranIndex.clampPageIndex(-5, 559))
    }

    @Test
    fun verifyEnumsAndFormatting() {
        assertEquals(ReadingColorMode.SEPIA, ReadingColorMode.fromKey("sepia"))
        assertEquals(ReadingColorMode.DARK, ReadingColorMode.fromKey("dark"))
        assertEquals(ReadingColorMode.DAY, ReadingColorMode.fromKey("unknown"))

        assertEquals(BookmarkType.SABAQ, BookmarkType.fromKey("sabaq"))
        assertEquals("سبق", BookmarkType.SABAQ.defaultUrduLabel)
        assertEquals("سبقی", BookmarkType.SABQI.defaultUrduLabel)
        assertEquals("منزل", BookmarkType.MANZIL.defaultUrduLabel)

        assertEquals(5, AppThemeOption.entries.size)
        assertEquals(AppThemeOption.DEEP_NAVY, AppThemeOption.fromKey("deep_navy"))
        assertEquals(AppThemeOption.ROYAL_PLUM, AppThemeOption.fromKey("royal_plum"))
        assertEquals(AppThemeOption.CLASSIC_LIGHT, AppThemeOption.fromKey("missing"))
    }

    @Test
    fun verify365DailyAyahsAnd30StatusStyles() {
        val assetFile = java.io.File("src/main/assets/daily_ayahs_365.json")
        org.junit.Assert.assertTrue("daily_ayahs_365.json should exist", assetFile.exists())
        val raw = assetFile.readText(Charsets.UTF_8)
        val objRegex = Regex("""\{"n":(\d+),"ar":"((?:\\.|[^"])*)","ur":"((?:\\.|[^"])*)","surah":"((?:\\.|[^"])*)","a":(\d+),"topic":"((?:\\.|[^"])*)","theme":"((?:\\.|[^"])*)","style":(\d+)\}""")
        val parsed = objRegex.findAll(raw).map { m ->
            DailyAyah(
                number = m.groupValues[1].toInt(),
                arabicText = m.groupValues[2],
                urduTranslation = m.groupValues[3],
                surahName = m.groupValues[4],
                ayahNumber = m.groupValues[5].toInt(),
                topic = m.groupValues[6],
                theme = m.groupValues[7],
                styleVariant = m.groupValues[8].toInt()
            )
        }.toList()
        assertEquals(365, parsed.size)

        val uniquePairs = HashSet<Pair<String, Int>>()
        parsed.forEachIndexed { idx, ayah ->
            assertEquals(idx + 1, ayah.number)
            org.junit.Assert.assertTrue(ayah.arabicText.isNotBlank())
            org.junit.Assert.assertTrue(ayah.urduTranslation.isNotBlank())
            org.junit.Assert.assertTrue(ayah.surahName.isNotBlank())
            org.junit.Assert.assertTrue(ayah.ayahNumber > 0)
            org.junit.Assert.assertTrue(ayah.topic.isNotBlank())
            org.junit.Assert.assertTrue(
                "Duplicate verse ${ayah.surahName}:${ayah.ayahNumber}",
                uniquePairs.add(ayah.surahName to ayah.ayahNumber)
            )
            // Ensure status preset resolves cleanly for every single verse
            val preset = StatusThemes.presetForAyah(ayah)
            org.junit.Assert.assertTrue(preset.id in 0..29)
        }

        // Verify 30 distinct daily status style presets
        assertEquals(30, StatusThemes.presets.size)

        // Verify Day-of-Year rotation stability & progression
        val morning = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.MARCH, 15, 6, 0, 0)
        }
        val night = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.MARCH, 15, 23, 55, 0)
        }
        val nextDay = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.MARCH, 16, 0, 5, 0)
        }
        val leapDec31 = java.util.Calendar.getInstance().apply {
            set(2024, java.util.Calendar.DECEMBER, 31, 12, 0, 0)
        }

        val first = DailyAyahs.getAyahForCalendar(morning, parsed)
        assertEquals(first, DailyAyahs.getAyahForCalendar(night, parsed))
        val second = DailyAyahs.getAyahForCalendar(nextDay, parsed)
        org.junit.Assert.assertNotEquals(first.number, second.number)
        // Leap day 366 wraps safely to day 1
        assertEquals(parsed[0].number, DailyAyahs.getAyahForCalendar(leapDec31, parsed).number)
    }
}
