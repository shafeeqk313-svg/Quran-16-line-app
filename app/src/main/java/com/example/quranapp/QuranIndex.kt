package com.example.quranapp

data class ParaInfo(
    val number: Int,
    val arabicName: String,
    val pdfPageIndex: Int
)

object QuranIndex {

    val paras: List<ParaInfo> = listOf(
        ParaInfo(1, "الم", 2),
        ParaInfo(2, "سَيَقُولُ", 21),
        ParaInfo(3, "تِلْكَ الرُّسُلُ", 39),
        ParaInfo(4, "لَنْ تَنَالُوا", 57),
        ParaInfo(5, "وَالْمُحْصَنَاتُ", 75),
        ParaInfo(6, "لَا يُحِبُّ اللَّهُ", 93),
        ParaInfo(7, "وَإِذَا سَمِعُوا", 111),
        ParaInfo(8, "وَلَوْ أَنَّنَا", 129),
        ParaInfo(9, "قَالَ الْمَلَأُ", 147),
        ParaInfo(10, "وَاعْلَمُوا", 165),
        ParaInfo(11, "يَعْتَذِرُونَ", 183),
        ParaInfo(12, "وَمَا مِنْ دَابَّةٍ", 201),
        ParaInfo(13, "وَمَا أُبَرِّئُ", 219),
        ParaInfo(14, "رُبَمَا", 237),
        ParaInfo(15, "سُبْحَانَ الَّذِي", 255),
        ParaInfo(16, "قَالَ أَلَمْ", 273),
        ParaInfo(17, "اقْتَرَبَ لِلنَّاسِ", 291),
        ParaInfo(18, "قَدْ أَفْلَحَ", 309),
        ParaInfo(19, "وَقَالَ الَّذِينَ", 327),
        ParaInfo(20, "أَمَّنْ خَلَقَ", 345),
        ParaInfo(21, "اتْلُ مَا أُوحِيَ", 363),
        ParaInfo(22, "وَمَنْ يَقْنُتْ", 381),
        ParaInfo(23, "وَمَا لِيَ", 399),
        ParaInfo(24, "فَمَنْ أَظْلَمُ", 417),
        ParaInfo(25, "إِلَيْهِ يُرَدُّ", 435),
        ParaInfo(26, "حم", 453),
        ParaInfo(27, "قَالَ فَمَا خَطْبُكُمْ", 471),
        ParaInfo(28, "قَدْ سَمِعَ اللَّهُ", 489),
        ParaInfo(29, "تَبَارَكَ الَّذِي", 509),
        ParaInfo(30, "عَمَّ يَتَسَاءَلُونَ", 529)
    )

    fun getParaForPage(pdfPageIndex: Int): ParaInfo? {
        if (pdfPageIndex !in 2..549) return null
        return paras.lastOrNull { pdfPageIndex >= it.pdfPageIndex } ?: paras.first()
    }

    fun getEndPageForPara(paraNumber: Int, totalPages: Int): Int {
        val next = paras.firstOrNull { it.number == paraNumber + 1 }
        return if (next != null) {
            (next.pdfPageIndex - 1).coerceAtLeast(1)
        } else {
            (totalPages - 1).coerceAtLeast(548)
        }
    }

    fun clampPageIndex(pageIndex: Int, totalPages: Int): Int {
        if (totalPages <= 0) return 0
        return pageIndex.coerceIn(0, totalPages - 1)
    }

    fun parsePageNumberInput(raw: String): Int? {
        val normalized = buildString {
            for (ch in raw.trim()) {
                when (ch) {
                    in '0'..'9' -> append(ch)
                    in '\u06F0'..'\u06F9' -> append(('0'.code + (ch.code - '\u06F0'.code)).toChar())
                    in '\u0660'..'\u0669' -> append(('0'.code + (ch.code - '\u0660'.code)).toChar())
                }
            }
        }
        return normalized.toIntOrNull()
    }

    fun toUrduDigits(value: Int): String {
        val urduDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
        return value.toString().map { ch ->
            if (ch in '0'..'9') urduDigits[ch - '0'] else ch
        }.joinToString("")
    }

    fun formatUrduTime(hour24: Int, minute: Int): String {
        val period = if (hour24 < 12) "صبح" else if (hour24 < 17) "دوپہر" else if (hour24 < 20) "شام" else "رات"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        val minPadded = minute.toString().padStart(2, '0').map {
            charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')[it - '0']
        }.joinToString("")
        return "${toUrduDigits(hour12)}:$minPadded $period"
    }
}
