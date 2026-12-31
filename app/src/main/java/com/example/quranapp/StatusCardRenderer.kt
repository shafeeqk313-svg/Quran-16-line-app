package com.example.quranapp

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min

/**
 * Renders crisp 1080x1920 (9:16) WhatsApp/Social-Media Status PNG cards using
 * authentic bundled Amiri Quran (Arabic) and Noto Nastaliq Urdu fonts, themed HD
 * backgrounds, Al-Asr Taleemi Markaz monogram, and Islamic ornamental borders.
 */
object StatusCardRenderer {

    const val WIDTH = 1080
    const val HEIGHT = 1920
    private const val SHARE_DIR = "shared_status"

    fun renderStatusBitmap(
        context: Context,
        ayah: DailyAyah,
        style: StatusStylePreset
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Draw HD themed background with center-crop scaling (inScaled = false keeps native HD pixels)
        val bgOpts = BitmapFactory.Options().apply {
            inPreferredConfig = Bitmap.Config.ARGB_8888
            inScaled = false
        }
        val bg = BitmapFactory.decodeResource(context.resources, style.drawableRes, bgOpts)
        if (bg != null) {
            drawCenterCrop(canvas, bg, WIDTH, HEIGHT)
            bg.recycle()
        } else {
            canvas.drawColor(Color.parseColor("#0D1B2A"))
        }

        // 2. Smooth vertical gradient scrim + gentle radial center softening
        // Ensures crisp legibility and completely blends any texture variation
        val gradientPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, HEIGHT.toFloat(),
                intArrayOf(
                    style.topOverlayArgb.toInt(),
                    style.centerOverlayArgb.toInt(),
                    style.bottomOverlayArgb.toInt()
                ),
                floatArrayOf(0f, 0.50f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), gradientPaint)

        val vignettePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                WIDTH / 2f,
                HEIGHT * 0.48f,
                WIDTH * 0.92f,
                intArrayOf(Color.argb(40, 0, 0, 0), Color.argb(120, 0, 0, 0)),
                floatArrayOf(0.2f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), vignettePaint)

        val accent = style.accentArgb.toInt()

        // 3. Draw ornamental Islamic frame matching preset style
        drawFrame(canvas, style.frameStyle, accent)

        // Load bundled authentic fonts
        val amiriQuran: Typeface = ResourcesCompat.getFont(context, R.font.amiri_quran)
            ?: Typeface.DEFAULT
        val nastaliqUrdu: Typeface = ResourcesCompat.getFont(context, R.font.jameel_noori_nastaleeq)
            ?: Typeface.DEFAULT
        val nastaliqBold: Typeface = ResourcesCompat.getFont(context, R.font.jameel_noori_nastaleeq_bold)
            ?: nastaliqUrdu

        // 4. Enlarged monogram badge neatly inset inside the ornamental frame borders
        val monogram = BitmapFactory.decodeResource(context.resources, R.drawable.ic_al_asr_monogram, bgOpts)
        if (monogram != null) {
            val badgeSize = 148f
            val badgeLeft = 122f
            val badgeTop = 122f
            val badgeRect = RectF(badgeLeft, badgeTop, badgeLeft + badgeSize, badgeTop + badgeSize)

            val bgFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#131C25") }
            canvas.drawRoundRect(badgeRect, 30f, 30f, bgFill)

            canvas.save()
            val clipPath = Path().apply { addRoundRect(badgeRect, 28f, 28f, Path.Direction.CW) }
            canvas.clipPath(clipPath)
            drawCenterCropIntoRect(canvas, monogram, badgeRect)
            canvas.restore()

            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.style = Paint.Style.STROKE
                strokeWidth = 3.5f
                color = accent
            }
            canvas.drawRoundRect(badgeRect, 30f, 30f, borderPaint)
            monogram.recycle()
        }

        // Theme-matched bold calligraphic topic pill chip at top center
        val topicText = ayah.topic
        val maxPillWidth = WIDTH - 200f
        var topicTextSize = if (topicText.length <= 18) 58f else 50f
        val topicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = nastaliqBold
            textSize = topicTextSize
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            setShadowLayer(10f, 0f, 3f, Color.argb(175, 0, 0, 0))
        }
        while (topicTextSize > 38f && topicPaint.measureText(topicText) + 112f > maxPillWidth) {
            topicTextSize -= 2f
            topicPaint.textSize = topicTextSize
        }
        val topicWidth = (topicPaint.measureText(topicText) + 112f).coerceAtMost(maxPillWidth)
        val pillTop = 296f
        val pillHeight = 122f
        val pillRect = RectF(
            (WIDTH - topicWidth) / 2f,
            pillTop,
            (WIDTH + topicWidth) / 2f,
            pillTop + pillHeight
        )
        val pillFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(105, Color.red(accent), Color.green(accent), Color.blue(accent))
        }
        val pillStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = 2.6f
            color = Color.argb(215, Color.red(accent), Color.green(accent), Color.blue(accent))
        }
        canvas.drawRoundRect(pillRect, pillHeight / 2f, pillHeight / 2f, pillFill)
        canvas.drawRoundRect(pillRect, pillHeight / 2f, pillHeight / 2f, pillStroke)
        val topicBaseline = pillRect.centerY() - (topicPaint.descent() + topicPaint.ascent()) / 2f
        canvas.drawText(topicText, WIDTH / 2f, topicBaseline, topicPaint)

        // 5. Measure & center Arabic verse + gold ornament + Urdu translation + Surah reference
        val maxContentWidth = (WIDTH - 190)
        val arabicSize = chooseArabicTextSize(ayah.arabicText.length)
        val urduSize = chooseUrduTextSize(ayah.urduTranslation.length)

        val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = amiriQuran
            textSize = arabicSize
            color = style.arabicTextArgb.toInt()
            setShadowLayer(16f, 0f, 4f, Color.argb(190, 0, 0, 0))
        }
        val arabicLayout = buildRtlLayout(
            text = ayah.arabicText,
            paint = arabicPaint,
            width = maxContentWidth,
            lineSpacingMultiplier = 1.48f
        )

        val urduPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = nastaliqUrdu
            textSize = urduSize
            color = style.urduTextArgb.toInt()
            setShadowLayer(12f, 0f, 3f, Color.argb(175, 0, 0, 0))
        }
        val urduLayout = buildRtlLayout(
            text = ayah.urduTranslation,
            paint = urduPaint,
            width = maxContentWidth,
            lineSpacingMultiplier = 1.15f
        )

        val dividerGap = 62f
        val postDividerGap = 54f
        val refGap = 58f
        val refHeight = 76f
        val totalCenterHeight =
            arabicLayout.height + dividerGap + postDividerGap + urduLayout.height + refGap + refHeight

        val centerTop = max(510f, ((HEIGHT - totalCenterHeight) / 2f) + 46f)
        val contentLeft = (WIDTH - maxContentWidth) / 2f

        // Arabic Verse
        canvas.save()
        canvas.translate(contentLeft, centerTop)
        arabicLayout.draw(canvas)
        canvas.restore()

        // Ornamental Gold Divider
        val dividerY = centerTop + arabicLayout.height + dividerGap
        drawOrnamentalDivider(canvas, WIDTH / 2f, dividerY, 270f, accent)

        // Urdu Translation
        val urduTop = dividerY + postDividerGap
        canvas.save()
        canvas.translate(contentLeft, urduTop)
        urduLayout.draw(canvas)
        canvas.restore()

        // Surah & Ayah Reference Pill
        val refText = "${ayah.surahName}  •  آیت ${QuranIndex.toUrduDigits(ayah.ayahNumber)}"
        val refPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = nastaliqUrdu
            textSize = 34f
            color = accent
            textAlign = Paint.Align.CENTER
        }
        val refWidth = max(310f, refPaint.measureText(refText) + 84f)
        val refTop = urduTop + urduLayout.height + refGap
        val refRect = RectF(
            (WIDTH - refWidth) / 2f,
            refTop,
            (WIDTH + refWidth) / 2f,
            refTop + refHeight
        )
        val refBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(120, 0, 0, 0) }
        val refBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.argb(165, Color.red(accent), Color.green(accent), Color.blue(accent))
        }
        canvas.drawRoundRect(refRect, 38f, 38f, refBg)
        canvas.drawRoundRect(refRect, 38f, 38f, refBorder)
        val refBaseline = refRect.centerY() - (refPaint.descent() + refPaint.ascent()) / 2f
        canvas.drawText(refText, WIDTH / 2f, refBaseline, refPaint)

        return bitmap
    }

    private fun chooseArabicTextSize(len: Int): Float = when {
        len <= 32 -> 78f
        len <= 60 -> 66f
        len <= 95 -> 56f
        len <= 130 -> 49f
        else -> 43f
    }

    private fun chooseUrduTextSize(len: Int): Float = when {
        len <= 45 -> 48f
        len <= 85 -> 42f
        len <= 125 -> 38f
        else -> 34f
    }

    private fun buildRtlLayout(
        text: String,
        paint: TextPaint,
        width: Int,
        lineSpacingMultiplier: Float
    ): StaticLayout {
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setLineSpacing(0f, lineSpacingMultiplier)
            .setIncludePad(true)
            .build()
    }

    private fun drawCenterCrop(canvas: Canvas, src: Bitmap, destW: Int, destH: Int) {
        drawCenterCropIntoRect(canvas, src, RectF(0f, 0f, destW.toFloat(), destH.toFloat()))
    }

    private fun drawCenterCropIntoRect(canvas: Canvas, src: Bitmap, dest: RectF) {
        val scale = max(dest.width() / src.width, dest.height() / src.height)
        val scaledW = dest.width() / scale
        val scaledH = dest.height() / scale
        val left = ((src.width - scaledW) / 2f).toInt().coerceAtLeast(0)
        val top = ((src.height - scaledH) / 2f).toInt().coerceAtLeast(0)
        val srcRect = Rect(
            left,
            top,
            min(src.width, (left + scaledW).toInt()),
            min(src.height, (top + scaledH).toInt())
        )
        canvas.drawBitmap(src, srcRect, dest, Paint(Paint.FILTER_BITMAP_FLAG))
    }

    private fun drawFrame(canvas: Canvas, frameStyle: StatusFrameStyle, accent: Int) {
        val outer = RectF(46f, 46f, WIDTH - 46f, HEIGHT - 46f)
        val inner = RectF(64f, 64f, WIDTH - 64f, HEIGHT - 64f)

        val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.argb(170, Color.red(accent), Color.green(accent), Color.blue(accent))
        }
        val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
            color = Color.argb(105, Color.red(accent), Color.green(accent), Color.blue(accent))
        }

        when (frameStyle) {
            StatusFrameStyle.DOUBLE_GOLD -> {
                canvas.drawRoundRect(outer, 36f, 36f, outerPaint)
                canvas.drawRoundRect(inner, 28f, 28f, innerPaint)
                drawCornerDiamond(canvas, outer.left + 20f, outer.top + 20f, 11f, accent)
                drawCornerDiamond(canvas, outer.right - 20f, outer.top + 20f, 11f, accent)
                drawCornerDiamond(canvas, outer.left + 20f, outer.bottom - 20f, 11f, accent)
                drawCornerDiamond(canvas, outer.right - 20f, outer.bottom - 20f, 11f, accent)
            }
            StatusFrameStyle.ARCH_CRESCENT -> {
                canvas.drawRoundRect(outer, 52f, 52f, outerPaint)
                canvas.drawRoundRect(inner, 44f, 44f, innerPaint)
                drawCornerDiamond(canvas, WIDTH / 2f, outer.top, 12f, accent)
                drawCornerDiamond(canvas, WIDTH / 2f, outer.bottom, 12f, accent)
            }
            StatusFrameStyle.CORNER_DIAMOND -> {
                canvas.drawRect(outer, outerPaint)
                canvas.drawRect(inner, innerPaint)
                val size = 28f
                val cornerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 2.5f
                    color = accent
                }
                canvas.drawRect(outer.left - 8f, outer.top - 8f, outer.left + size, outer.top + size, cornerPaint)
                canvas.drawRect(outer.right - size, outer.top - 8f, outer.right + 8f, outer.top + size, cornerPaint)
                canvas.drawRect(outer.left - 8f, outer.bottom - size, outer.left + size, outer.bottom + 8f, cornerPaint)
                canvas.drawRect(outer.right - size, outer.bottom - size, outer.right + 8f, outer.bottom + 8f, cornerPaint)
            }
            StatusFrameStyle.MINIMAL_GLOW -> {
                val subtle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 2f
                    color = Color.argb(120, Color.red(accent), Color.green(accent), Color.blue(accent))
                }
                canvas.drawRoundRect(outer, 48f, 48f, subtle)
            }
        }
    }

    private fun drawOrnamentalDivider(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        halfLen: Float,
        accent: Int
    ) {
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(190, Color.red(accent), Color.green(accent), Color.blue(accent))
            strokeWidth = 2.5f
        }
        canvas.drawLine(cx - halfLen, cy, cx - 28f, cy, linePaint)
        canvas.drawLine(cx + 28f, cy, cx + halfLen, cy, linePaint)
        drawCornerDiamond(canvas, cx, cy, 13f, accent)
        drawCornerDiamond(canvas, cx - 34f, cy, 6f, accent)
        drawCornerDiamond(canvas, cx + 34f, cy, 6f, accent)
    }

    private fun drawCornerDiamond(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        val path = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + r, cy)
            lineTo(cx, cy + r)
            lineTo(cx - r, cy)
            close()
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            this.color = color
        }
        canvas.drawPath(path, fill)
    }

    /**
     * Saves the rendered status PNG to Pictures/QuranMajeed using MediaStore
     * (zero storage permissions needed on Android 10+).
     */
    fun saveStatusToGallery(
        context: Context,
        bitmap: Bitmap,
        ayah: DailyAyah
    ): Result<Uri> = runCatching {
        val fileName = "Quran_Ayah_${ayah.number}_${System.currentTimeMillis()}.png"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/QuranMajeed")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("MediaStore insert failed")
            resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            } ?: error("Unable to open output stream")
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            uri
        } else {
            @Suppress("DEPRECATION")
            val dir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                "QuranMajeed"
            )
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, fileName)
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            Uri.fromFile(file)
        }
    }

    /**
     * Writes the status PNG to cacheDir/shared_status/ and exposes a FileProvider URI
     * for instant sharing to WhatsApp Status, Instagram, Facebook, Telegram, etc.
     */
    fun createShareUri(
        context: Context,
        bitmap: Bitmap,
        ayah: DailyAyah
    ): Result<Uri> = runCatching {
        val dir = File(context.cacheDir, SHARE_DIR)
        if (!dir.exists()) dir.mkdirs()
        // Clean up older temporary status PNGs to keep cache minimal
        dir.listFiles()?.forEach { old ->
            if (old.isFile && System.currentTimeMillis() - old.lastModified() > 3_600_000L) {
                old.delete()
            }
        }
        val file = File(dir, "ayah_status_${ayah.number}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun buildShareCaption(ayah: DailyAyah): String {
        return "${ayah.arabicText}\n\n${ayah.urduTranslation}\n\n(${ayah.surahName} • آیت ${QuranIndex.toUrduDigits(ayah.ayahNumber)})"
    }

    fun shareImage(
        context: Context,
        uri: Uri,
        ayah: DailyAyah,
        preferWhatsApp: Boolean
    ) {
        val caption = buildShareCaption(ayah)
        val baseIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        if (preferWhatsApp) {
            val waPackages = listOf("com.whatsapp", "com.whatsapp.w4b")
            val pm = context.packageManager
            val matchedPkg = waPackages.firstOrNull { pkg ->
                val test = Intent(baseIntent).setPackage(pkg)
                test.resolveActivity(pm) != null
            }
            if (matchedPkg != null) {
                val waIntent = Intent(baseIntent).setPackage(matchedPkg)
                context.startActivity(waIntent)
                return
            }
        }

        val chooser = Intent.createChooser(
            baseIntent,
            context.getString(R.string.share_status_title)
        )
        context.startActivity(chooser)
    }

    fun copyAyahText(context: Context, ayah: DailyAyah) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(
            context.getString(R.string.today_ayah_heading),
            buildShareCaption(ayah)
        )
        cm.setPrimaryClip(clip)
    }
}
