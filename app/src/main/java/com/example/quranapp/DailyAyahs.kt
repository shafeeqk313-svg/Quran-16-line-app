package com.example.quranapp

import java.util.Calendar
import java.util.TimeZone

data class DailyAyah(
    val number: Int,
    val arabicText: String,
    val urduTranslation: String,
    val surahName: String,
    val ayahNumber: Int,
    val topic: String
)

object DailyAyahs {

    val ayahs: List<DailyAyah> = listOf(
        DailyAyah(
            number = 1,
            arabicText = "إِنَّ مَعَ الْعُسْرِ يُسْرًا",
            urduTranslation = "بے شک تنگی کے ساتھ آسانی ہے۔",
            surahName = "سورۃ الشرح",
            ayahNumber = 6,
            topic = "امید اور حوصلہ"
        ),
        DailyAyah(
            number = 2,
            arabicText = "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ",
            urduTranslation = "پس تم مجھے یاد کرو میں تمہیں یاد کروں گا، اور میرا شکر ادا کرو اور میری ناشکری نہ کرو۔",
            surahName = "سورۃ البقرہ",
            ayahNumber = 152,
            topic = "ذکر اور شکر"
        ),
        DailyAyah(
            number = 3,
            arabicText = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            urduTranslation = "سن لو! اللہ ہی کی یاد سے دلوں کو اطمینان نصیب ہوتا ہے۔",
            surahName = "سورۃ الرعد",
            ayahNumber = 28,
            topic = "سکونِ قلب"
        ),
        DailyAyah(
            number = 4,
            arabicText = "إِنَّ اللَّهَ مَعَ الصَّابِرِينَ",
            urduTranslation = "بے شک اللہ صبر کرنے والوں کے ساتھ ہے۔",
            surahName = "سورۃ البقرہ",
            ayahNumber = 153,
            topic = "صبر"
        ),
        DailyAyah(
            number = 5,
            arabicText = "لَئِن شَكَرْتُمْ لَأَزِيدَنَّكُمْ",
            urduTranslation = "اگر تم شکر کرو گے تو میں تمہیں ضرور زیادہ دوں گا۔",
            surahName = "سورۃ ابراہیم",
            ayahNumber = 7,
            topic = "شکر گزاری"
        ),
        DailyAyah(
            number = 6,
            arabicText = "وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ",
            urduTranslation = "اور جو اللہ پر بھروسا کرے تو وہی اس کے لیے کافی ہے۔",
            surahName = "سورۃ الطلاق",
            ayahNumber = 3,
            topic = "توکل"
        ),
        DailyAyah(
            number = 7,
            arabicText = "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
            urduTranslation = "اللہ کسی جان پر اس کی طاقت سے زیادہ بوجھ نہیں ڈالتا۔",
            surahName = "سورۃ البقرہ",
            ayahNumber = 286,
            topic = "آسانی اور رحمت"
        ),
        DailyAyah(
            number = 8,
            arabicText = "لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ ۚ إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا",
            urduTranslation = "اللہ کی رحمت سے ناامید نہ ہو، بے شک اللہ سارے گناہ معاف فرما دیتا ہے۔",
            surahName = "سورۃ الزمر",
            ayahNumber = 53,
            topic = "توبہ اور امید"
        ),
        DailyAyah(
            number = 9,
            arabicText = "فَإِذَا عَزَمْتَ فَتَوَكَّلْ عَلَى اللَّهِ ۚ إِنَّ اللَّهَ يُحِبُّ الْمُتَوَكِّلِينَ",
            urduTranslation = "پس جب تم پختہ ارادہ کر لو تو اللہ پر بھروسا کرو، بے شک اللہ بھروسا کرنے والوں کو پسند کرتا ہے۔",
            surahName = "سورۃ آل عمران",
            ayahNumber = 159,
            topic = "عزم اور توکل"
        ),
        DailyAyah(
            number = 10,
            arabicText = "وَاسْتَعِينُوا بِالصَّبْرِ وَالصَّلَاةِ",
            urduTranslation = "اور صبر اور نماز کے ذریعے مدد طلب کرو۔",
            surahName = "سورۃ البقرہ",
            ayahNumber = 45,
            topic = "صبر اور نماز"
        ),
        DailyAyah(
            number = 11,
            arabicText = "وَقُل رَّبِّ زِدْنِي عِلْمًا",
            urduTranslation = "اور دعا کرو کہ اے میرے رب! میرے علم میں اضافہ فرما۔",
            surahName = "سورۃ طہ",
            ayahNumber = 114,
            topic = "طلبِ علم"
        ),
        DailyAyah(
            number = 12,
            arabicText = "وَقَضَىٰ رَبُّكَ أَلَّا تَعْبُدُوا إِلَّا إِيَّاهُ وَبِالْوَالِدَيْنِ إِحْسَانًا",
            urduTranslation = "اور آپ کے رب نے فیصلہ فرما دیا ہے کہ اس کے سوا کسی کی عبادت نہ کرو اور والدین کے ساتھ اچھا سلوک کرو۔",
            surahName = "سورۃ الاسراء",
            ayahNumber = 23,
            topic = "والدین کا احترام"
        ),
        DailyAyah(
            number = 13,
            arabicText = "وَهُوَ مَعَكُمْ أَيْنَ مَا كُنتُمْ",
            urduTranslation = "اور تم جہاں کہیں بھی ہو وہ تمہارے ساتھ ہے۔",
            surahName = "سورۃ الحدید",
            ayahNumber = 4,
            topic = "معیتِ الٰہی"
        ),
        DailyAyah(
            number = 14,
            arabicText = "إِنَّ رَحْمَتَ اللَّهِ قَرِيبٌ مِّنَ الْمُحْسِنِينَ",
            urduTranslation = "بے شک اللہ کی رحمت نیکی کرنے والوں کے قریب ہے۔",
            surahName = "سورۃ الاعراف",
            ayahNumber = 56,
            topic = "احسان اور رحمت"
        ),
        DailyAyah(
            number = 15,
            arabicText = "هَلْ جَزَاءُ الْإِحْسَانِ إِلَّا الْإِحْسَانُ",
            urduTranslation = "نیکی کا بدلہ نیکی کے سوا کیا ہے؟",
            surahName = "سورۃ الرحمٰن",
            ayahNumber = 60,
            topic = "نیکی کا صلہ"
        ),
        DailyAyah(
            number = 16,
            arabicText = "إِنَّمَا الْمُؤْمِنُونَ إِخْوَةٌ فَأَصْلِحُوا بَيْنَ أَخَوَيْكُمْ",
            urduTranslation = "بے شک مومن آپس میں بھائی بھائی ہیں، پس اپنے دو بھائیوں کے درمیان صلح کراؤ۔",
            surahName = "سورۃ الحجرات",
            ayahNumber = 10,
            topic = "اخوت اور صلح"
        ),
        DailyAyah(
            number = 17,
            arabicText = "وَأَحْسِنُوا ۛ إِنَّ اللَّهَ يُحِبُّ الْمُحْسِنِينَ",
            urduTranslation = "اور نیکی اور احسان کرو، بے شک اللہ نیکی کرنے والوں سے محبت کرتا ہے۔",
            surahName = "سورۃ البقرہ",
            ayahNumber = 195,
            topic = "احسان"
        ),
        DailyAyah(
            number = 18,
            arabicText = "إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا",
            urduTranslation = "بے شک نماز مومنوں پر مقررہ وقت پر فرض کی گئی ہے۔",
            surahName = "سورۃ النساء",
            ayahNumber = 103,
            topic = "پابندیِ نماز"
        ),
        DailyAyah(
            number = 19,
            arabicText = "يَا أَيُّهَا الَّذِينَ آمَنُوا اتَّقُوا اللَّهَ وَكُونُوا مَعَ الصَّادِقِينَ",
            urduTranslation = "اے ایمان والو! اللہ سے ڈرو اور سچوں کے ساتھ ہو جاؤ۔",
            surahName = "سورۃ التوبہ",
            ayahNumber = 119,
            topic = "سچائی اور تقویٰ"
        ),
        DailyAyah(
            number = 20,
            arabicText = "وَاصْبِرُوا ۚ إِنَّ اللَّهَ مَعَ الصَّابِرِينَ",
            urduTranslation = "اور صبر کرو، بے شک اللہ صبر کرنے والوں کے ساتھ ہے۔",
            surahName = "سورۃ الانفال",
            ayahNumber = 46,
            topic = "استقامت"
        ),
        DailyAyah(
            number = 21,
            arabicText = "إِنَّمَا يُوَفَّى الصَّابِرُونَ أَجْرَهُم بِغَيْرِ حِسَابٍ",
            urduTranslation = "بے شک صبر کرنے والوں کو ان کا اجر بے حساب دیا جائے گا۔",
            surahName = "سورۃ الزمر",
            ayahNumber = 10,
            topic = "اجرِ صبر"
        ),
        DailyAyah(
            number = 22,
            arabicText = "فَمَنْ عَفَا وَأَصْلَحَ فَأَجْرُهُ عَلَى اللَّهِ",
            urduTranslation = "پس جو معاف کر دے اور اصلاح کرے تو اس کا اجر اللہ کے ذمے ہے۔",
            surahName = "سورۃ الشوریٰ",
            ayahNumber = 40,
            topic = "معافی اور درگزر"
        ),
        DailyAyah(
            number = 23,
            arabicText = "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ",
            urduTranslation = "اے ہمارے رب! ہمیں اپنی بیویوں اور اولاد کی طرف سے آنکھوں کی ٹھنڈک عطا فرما۔",
            surahName = "سورۃ الفرقان",
            ayahNumber = 74,
            topic = "گھرانے کی اصلاح"
        ),
        DailyAyah(
            number = 24,
            arabicText = "وَلَا تَهِنُوا وَلَا تَحْزَنُوا وَأَنتُمُ الْأَعْلَوْنَ إِن كُنتُم مُّؤْمِنِينَ",
            urduTranslation = "اور نہ ہمت ہارو اور نہ غم کرو، تم ہی غالب رہو گے اگر تم ایمان والے ہو۔",
            surahName = "سورۃ آل عمران",
            ayahNumber = 139,
            topic = "ثابت قدمی"
        ),
        DailyAyah(
            number = 25,
            arabicText = "وَاذْكُرِ اسْمَ رَبِّكَ وَتَبَتَّلْ إِلَيْهِ تَبْتِيلًا",
            urduTranslation = "اور اپنے رب کا نام یاد کرو اور سب سے کٹ کر اسی کی طرف متوجہ ہو جاؤ۔",
            surahName = "سورۃ المزمل",
            ayahNumber = 8,
            topic = "یکسوئی اور عبادت"
        ),
        DailyAyah(
            number = 26,
            arabicText = "وَكُلُوا وَاشْرَبُوا وَلَا تُسْرِفُوا ۚ إِنَّهُ لَا يُحِبُّ الْمُسْرِفِينَ",
            urduTranslation = "اور کھاؤ اور پیو مگر حد سے نہ بڑھو، بے شک وہ فضول خرچی کرنے والوں کو پسند نہیں کرتا۔",
            surahName = "سورۃ الاعراف",
            ayahNumber = 31,
            topic = "اعتدال پسندی"
        ),
        DailyAyah(
            number = 27,
            arabicText = "وَالْكَاظِمِينَ الْغَيْظَ وَالْعَافِينَ عَنِ النَّاسِ ۗ وَاللَّهُ يُحِبُّ الْمُحْسِنِينَ",
            urduTranslation = "اور غصہ پی جانے والے اور لوگوں کو معاف کرنے والے، اور اللہ نیکی کرنے والوں کو پسند کرتا ہے۔",
            surahName = "سورۃ آل عمران",
            ayahNumber = 134,
            topic = "غصے پر قابو"
        ),
        DailyAyah(
            number = 28,
            arabicText = "يَا أَيُّهَا الَّذِينَ آمَنُوا اجْتَنِبُوا كَثِيرًا مِّنَ الظَّنِّ إِنَّ بَعْضَ الظَّنِّ إِثْمٌ",
            urduTranslation = "اے ایمان والو! بہت سی بدگمانیوں سے بچو، بے شک بعض گمان گناہ ہوتے ہیں۔",
            surahName = "سورۃ الحجرات",
            ayahNumber = 12,
            topic = "بدگمانی سے پرہیز"
        ),
        DailyAyah(
            number = 29,
            arabicText = "يَا أَيُّهَا الَّذِينَ آمَنُوا اتَّقُوا اللَّهَ وَقُولُوا قَوْلًا سَدِيدًا",
            urduTranslation = "اے ایمان والو! اللہ سے ڈرو اور بالکل سیدھی اور سچی بات کہا کرو۔",
            surahName = "سورۃ الاحزاب",
            ayahNumber = 70,
            topic = "زبان کی حفاظت"
        ),
        DailyAyah(
            number = 30,
            arabicText = "وَقَالَ رَبُّكُمُ ادْعُونِي أَسْتَجِبْ لَكُمْ",
            urduTranslation = "اور تمہارے رب نے فرمایا: مجھے پکارو، میں تمہاری دعا قبول کروں گا۔",
            surahName = "سورۃ غافر",
            ayahNumber = 60,
            topic = "دعا"
        )
    )

    /**
     * Returns a deterministic verse for the user's local calendar date so one ayah
     * remains displayed all day and automatically advances at midnight.
     */
    fun getAyahForCalendar(calendar: Calendar = Calendar.getInstance()): DailyAyah {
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
        val epochDay = utcNoon.timeInMillis / MILLIS_PER_DAY
        val size = ayahs.size
        val index = (((epochDay % size) + size) % size).toInt()
        return ayahs[index]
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

    private const val MILLIS_PER_DAY = 86_400_000L
}
