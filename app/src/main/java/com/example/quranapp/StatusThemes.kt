package com.example.quranapp

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class StatusFrameStyle {
    DOUBLE_GOLD,
    ARCH_CRESCENT,
    CORNER_DIAMOND,
    MINIMAL_GLOW
}

data class StatusStylePreset(
    val id: Int,
    val labelUrdu: String,
    @DrawableRes val drawableRes: Int,
    val themeKey: String,
    val topOverlayArgb: Long,
    val centerOverlayArgb: Long,
    val bottomOverlayArgb: Long,
    val accentArgb: Long,
    val arabicTextArgb: Long,
    val urduTextArgb: Long,
    val frameStyle: StatusFrameStyle
) {
    val topOverlayColor: Color get() = Color(topOverlayArgb)
    val centerOverlayColor: Color get() = Color(centerOverlayArgb)
    val bottomOverlayColor: Color get() = Color(bottomOverlayArgb)
    val accentColor: Color get() = Color(accentArgb)
    val arabicTextColor: Color get() = Color(arabicTextArgb)
    val urduTextColor: Color get() = Color(urduTextArgb)
}

object StatusThemes {

    /**
     * 30 curated daily visual status presets built over 5 HD thematic portrait artworks.
     * Every day of the month gets a distinct aesthetic pairing (color grading, lighting,
     * ornamental frame, and typography tone), while matching each ayah's spiritual subject.
     */
    val presets: List<StatusStylePreset> = listOf(
        // 1..6: Hereafter & Contemplation (Night Sky)
        StatusStylePreset(0, "شبِ فکر ۱", R.drawable.img_status_night_hereafter, "hereafter", 0x99050B1C, 0xA8071026, 0xC8040814, 0xFFE5C46F, 0xFFFFFFFF, 0xFFE9EEF7, StatusFrameStyle.DOUBLE_GOLD),
        StatusStylePreset(1, "باغِ رحمت ۲", R.drawable.img_status_garden_paradise, "garden", 0x8A082218, 0xB8061F17, 0xD2041610, 0xFFE8CA7A, 0xFFFFFFFF, 0xFFEEF5EE, StatusFrameStyle.CORNER_DIAMOND),
        StatusStylePreset(2, "فجرِ نور ۳", R.drawable.img_status_dawn_prayer, "dawn", 0x8F182436, 0xA6231C18, 0xC814100D, 0xFFF2CF82, 0xFFFFFFFF, 0xFFFDF3DF, StatusFrameStyle.ARCH_CRESCENT),
        StatusStylePreset(3, "سکونِ بحر ۴", R.drawable.img_status_ocean_tawakkul, "ocean", 0x8A07242C, 0x9E07202A, 0xC404151D, 0xFF9EE0D8, 0xFFFFFFFF, 0xFFEDF6F6, StatusFrameStyle.MINIMAL_GLOW),
        StatusStylePreset(4, "محرابِ دعا ۵", R.drawable.img_status_arch_lantern, "arch", 0x921B1118, 0xAE140D12, 0xCC0D080C, 0xFFEAC584, 0xFFFFFFFF, 0xFFF5ECE6, StatusFrameStyle.DOUBLE_GOLD),

        StatusStylePreset(5, "کہکشاں ۶", R.drawable.img_status_night_hereafter, "hereafter", 0x990D0D2B, 0xAB0E0D26, 0xCC070617, 0xFF9CC8FA, 0xFFFFFFFF, 0xFFEAF2FC, StatusFrameStyle.ARCH_CRESCENT),
        StatusStylePreset(6, "سبزۂ جنت ۷", R.drawable.img_status_garden_paradise, "garden", 0x8A0B2922, 0xBC08231D, 0xD4051612, 0xFF8EE0B8, 0xFFFFFFFF, 0xFFEAF7F0, StatusFrameStyle.DOUBLE_GOLD),
        StatusStylePreset(7, "سحرِ امید ۸", R.drawable.img_status_dawn_prayer, "dawn", 0x8A221828, 0xAD261A20, 0xC8160F12, 0xFFF5C99A, 0xFFFFFFFF, 0xFFFCF0E3, StatusFrameStyle.CORNER_DIAMOND),
        StatusStylePreset(8, "نیلگوں لہر ۹", R.drawable.img_status_ocean_tawakkul, "ocean", 0x8A091E30, 0xA4071B2C, 0xC804101C, 0xFFE8C87A, 0xFFFFFFFF, 0xFFECF3FA, StatusFrameStyle.DOUBLE_GOLD),
        StatusStylePreset(9, "چراغِ توبہ ۱۰", R.drawable.img_status_arch_lantern, "arch", 0x961F170F, 0xB218120B, 0xCE0F0B07, 0xFFF0C978, 0xFFFFFFFF, 0xFFF8F0E2, StatusFrameStyle.MINIMAL_GLOW),

        StatusStylePreset(10, "فلکِ آخرت ۱۱", R.drawable.img_status_night_hereafter, "hereafter", 0x9E071422, 0xAE06111F, 0xCE030912, 0xFFD9C79E, 0xFFFDF8EA, 0xFFEAE8E0, StatusFrameStyle.CORNER_DIAMOND),
        StatusStylePreset(11, "سایۂ رحمت ۱۲", R.drawable.img_status_garden_paradise, "garden", 0x8A0D2518, 0xBE0A2114, 0xD605140C, 0xFFE3C87E, 0xFFFFFFFF, 0xFFF0F4E8, StatusFrameStyle.ARCH_CRESCENT),
        StatusStylePreset(12, "طلوعِ حق ۱۳", R.drawable.img_status_dawn_prayer, "dawn", 0x8C12202E, 0xAA17202B, 0xCA0D131A, 0xFFF2D48E, 0xFFFFFFFF, 0xFFF6F2E8, StatusFrameStyle.MINIMAL_GLOW),
        StatusStylePreset(13, "اطمینان ۱۴", R.drawable.img_status_ocean_tawakkul, "ocean", 0x8A0A2624, 0xA4082221, 0xC8041414, 0xFF9EE0C5, 0xFFFFFFFF, 0xFFEDF6F3, StatusFrameStyle.CORNER_DIAMOND),
        StatusStylePreset(14, "رواقِ نور ۱۵", R.drawable.img_status_arch_lantern, "arch", 0x9424121C, 0xB01C0E16, 0xCE12080D, 0xFFEBC0CF, 0xFFFFFFFF, 0xFFF8EDF2, StatusFrameStyle.ARCH_CRESCENT),

        StatusStylePreset(15, "تاریک شب ۱۶", R.drawable.img_status_night_hereafter, "hereafter", 0xA2090F1E, 0xB2080D1B, 0xD204060E, 0xFF9FD0F8, 0xFFFFFFFF, 0xFFE6EEF7, StatusFrameStyle.MINIMAL_GLOW),
        StatusStylePreset(16, "زمردی نور ۱۷", R.drawable.img_status_garden_paradise, "garden", 0x8C062624, 0xBC052220, 0xD4031514, 0xFFE8C86E, 0xFFFFFFFF, 0xFFEBF5F3, StatusFrameStyle.MINIMAL_GLOW),
        StatusStylePreset(17, "سپیدہ دم ۱۸", R.drawable.img_status_dawn_prayer, "dawn", 0x8E291C12, 0xAC22160D, 0xCA140C07, 0xFFF8D88A, 0xFFFFFFFF, 0xFFFBF3E6, StatusFrameStyle.DOUBLE_GOLD),
        StatusStylePreset(18, "ساحلِ صبر ۱۹", R.drawable.img_status_ocean_tawakkul, "ocean", 0x8C0B2233, 0xA4081B2B, 0xC8040F1A, 0xFF92C5F5, 0xFFFFFFFF, 0xFFE9F2FB, StatusFrameStyle.ARCH_CRESCENT),
        StatusStylePreset(19, "قندیلِ سحر ۲۰", R.drawable.img_status_arch_lantern, "arch", 0x9416141B, 0xAE111016, 0xCC0A090E, 0xFFE9C772, 0xFFFFFFFF, 0xFFF2EFEA, StatusFrameStyle.CORNER_DIAMOND),

        StatusStylePreset(20, "ہلالِ حساب ۲۱", R.drawable.img_status_night_hereafter, "hereafter", 0x9C120E24, 0xAE0D0A1D, 0xCE070512, 0xFFE6BFA5, 0xFFFFFFFF, 0xFFF3EDF6, StatusFrameStyle.DOUBLE_GOLD),
        StatusStylePreset(21, "چمنِ دعا ۲۲", R.drawable.img_status_garden_paradise, "garden", 0x8C112416, 0xBE0C1E12, 0xD607130B, 0xFF96E0B4, 0xFFFFFFFF, 0xFFEDF6EE, StatusFrameStyle.DOUBLE_GOLD),
        StatusStylePreset(22, "شفقِ صبح ۲۳", R.drawable.img_status_dawn_prayer, "dawn", 0x8C231823, 0xAC1D131D, 0xCA120B12, 0xFFF4C498, 0xFFFFFFFF, 0xFFFAF0F4, StatusFrameStyle.ARCH_CRESCENT),
        StatusStylePreset(23, "آبِ سکون ۲۴", R.drawable.img_status_ocean_tawakkul, "ocean", 0x8C0A252E, 0xA4071E26, 0xC8031217, 0xFFE6D08A, 0xFFFFFFFF, 0xFFECF4F5, StatusFrameStyle.MINIMAL_GLOW),
        StatusStylePreset(24, "درِ مغفرت ۲۵", R.drawable.img_status_arch_lantern, "arch", 0x92211414, 0xB0190E0E, 0xCE0E0808, 0xFFF0C684, 0xFFFFFFFF, 0xFFF7EFEA, StatusFrameStyle.DOUBLE_GOLD),

        StatusStylePreset(25, "نورِ نجوم ۲۶", R.drawable.img_status_night_hereafter, "hereafter", 0x9A081728, 0xAC061221, 0xCC030A14, 0xFF8ECAE8, 0xFFFFFFFF, 0xFFE8F3FA, StatusFrameStyle.CORNER_DIAMOND),
        StatusStylePreset(26, "فردوسِ بریں ۲۷", R.drawable.img_status_garden_paradise, "garden", 0x8A08251E, 0xBC061E18, 0xD603130F, 0xFFF0D07E, 0xFFFFFFFF, 0xFFEDF6F1, StatusFrameStyle.CORNER_DIAMOND),
        StatusStylePreset(27, "روشنیِ فجر ۲۸", R.drawable.img_status_dawn_prayer, "dawn", 0x8C171E2C, 0xAA131926, 0xCA0B0F17, 0xFFEEC878, 0xFFFFFFFF, 0xFFF5F2EC, StatusFrameStyle.CORNER_DIAMOND),
        StatusStylePreset(28, "توکل ۲۹", R.drawable.img_status_ocean_tawakkul, "ocean", 0x8C0C2329, 0xA4091D23, 0xC8051116, 0xFF9AD9CF, 0xFFFFFFFF, 0xFFEDF5F6, StatusFrameStyle.DOUBLE_GOLD),
        StatusStylePreset(29, "نورِ ہدایت ۳۰", R.drawable.img_status_arch_lantern, "arch", 0x921B1520, 0xAE140F19, 0xCC0C0810, 0xFFEAC878, 0xFFFFFFFF, 0xFFF5EFF7, StatusFrameStyle.ARCH_CRESCENT)
    )

    fun presetForIndex(index: Int): StatusStylePreset {
        val size = presets.size
        val safe = ((index % size) + size) % size
        return presets[safe]
    }

    /**
     * Picks a daily style preset that matches the ayah's spiritual subject
     * while rotating cleanly across the month so every day feels fresh and distinct.
     */
    fun presetForAyah(ayah: DailyAyah): StatusStylePreset {
        val themeMatches = presets.filter { it.themeKey == ayah.theme }
        if (themeMatches.isEmpty()) {
            return presetForIndex(ayah.styleVariant)
        }
        val safe = ((ayah.styleVariant % themeMatches.size) + themeMatches.size) % themeMatches.size
        return themeMatches[safe]
    }

    fun drawableForTheme(themeKey: String): Int = when (themeKey) {
        "hereafter" -> R.drawable.img_status_night_hereafter
        "garden" -> R.drawable.img_status_garden_paradise
        "dawn" -> R.drawable.img_status_dawn_prayer
        "ocean" -> R.drawable.img_status_ocean_tawakkul
        "arch" -> R.drawable.img_status_arch_lantern
        else -> R.drawable.img_status_night_hereafter
    }
}
