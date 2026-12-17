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
    }
}
