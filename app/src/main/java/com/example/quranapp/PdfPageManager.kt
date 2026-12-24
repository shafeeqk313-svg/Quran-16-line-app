package com.example.quranapp

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.LruCache
import androidx.core.content.edit
import androidx.core.graphics.createBitmap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class PdfPageManager(private val context: Context) {

    private val mutex = Mutex()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var fileDescriptor: ParcelFileDescriptor? = null
    private var pdfRenderer: PdfRenderer? = null

    val pageCache: LruCache<Int, Bitmap> by lazy {
        val maxKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt()
        val cacheKb = (maxKb / 8).coerceIn(16 * 1024, 48 * 1024)
        object : LruCache<Int, Bitmap>(cacheKb) {
            override fun sizeOf(key: Int, value: Bitmap): Int = value.byteCount / 1024
        }
    }

    var pageCount: Int = 0
        private set

    suspend fun initialize(): Result<Int> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                if (pdfRenderer != null) {
                    return@runCatching pageCount
                }
                val pdfFile = ensureAssetCopiedToInternalStorage()
                val fd = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
                val renderer = PdfRenderer(fd)
                fileDescriptor = fd
                pdfRenderer = renderer
                pageCount = renderer.pageCount
                pageCount
            }
        }
    }

    private fun ensureAssetCopiedToInternalStorage(): File {
        val targetFile = File(context.filesDir, CACHED_PDF_NAME)
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val cachedVersion = prefs.getInt(KEY_CACHED_PDF_VERSION, 0)
        val cachedSize = prefs.getLong(KEY_CACHED_PDF_SIZE, -1L)

        if (cachedVersion == PDF_ASSET_VERSION &&
            cachedSize > 0L &&
            targetFile.exists() &&
            targetFile.length() == cachedSize
        ) {
            return targetFile
        }

        val tempFile = File(context.filesDir, "$CACHED_PDF_NAME.tmp")
        context.assets.open(ASSET_PDF_NAME).use { input ->
            FileOutputStream(tempFile).use { out ->
                input.copyTo(out, bufferSize = 32 * 1024)
                out.flush()
            }
        }
        if (targetFile.exists()) {
            targetFile.delete()
        }
        if (!tempFile.renameTo(targetFile)) {
            tempFile.copyTo(targetFile, overwrite = true)
            tempFile.delete()
        }

        prefs.edit {
            putInt(KEY_CACHED_PDF_VERSION, PDF_ASSET_VERSION)
            putLong(KEY_CACHED_PDF_SIZE, targetFile.length())
        }

        return targetFile
    }

    suspend fun renderPage(pageIndex: Int, targetWidthPx: Int): Bitmap? {
        pageCache.get(pageIndex)?.let { return it }

        return withContext(Dispatchers.IO) {
            mutex.withLock {
                pageCache.get(pageIndex)?.let { return@withLock it }
                val renderer = pdfRenderer ?: return@withLock null
                if (pageIndex < 0 || pageIndex >= renderer.pageCount) return@withLock null

                renderer.openPage(pageIndex).use { page ->
                    val safeWidth = targetWidthPx.coerceIn(720, 1680)
                    val aspect = page.height.toFloat() / page.width.toFloat().coerceAtLeast(1f)
                    val targetHeight = (safeWidth * aspect).toInt().coerceAtLeast(1)

                    val rawBitmap = createBitmap(safeWidth, targetHeight, Bitmap.Config.ARGB_8888)
                    rawBitmap.eraseColor(Color.WHITE)
                    page.render(rawBitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    val trimmedBitmap = trimOuterWhiteMargins(rawBitmap)
                    if (trimmedBitmap !== rawBitmap) {
                        rawBitmap.recycle()
                    }
                    pageCache.put(pageIndex, trimmedBitmap)
                    trimmedBitmap
                }
            }
        }
    }

    private fun trimOuterWhiteMargins(source: Bitmap): Bitmap {
        val w = source.width
        val h = source.height
        if (w < 100 || h < 100) return source

        fun isWhitePixel(argb: Int): Boolean {
            val r = (argb ushr 16) and 0xFF
            val g = (argb ushr 8) and 0xFF
            val b = argb and 0xFF
            return r >= 242 && g >= 242 && b >= 242
        }

        val maxCropY = (h * 0.14f).toInt()
        val maxCropX = (w * 0.14f).toInt()
        val stride = 4
        val rowBuffer = IntArray(w)
        val colBuffer = IntArray(h)

        fun isRowBlank(y: Int): Boolean {
            source.getPixels(rowBuffer, 0, w, 0, y, w, 1)
            var x = 0
            while (x < w) {
                if (!isWhitePixel(rowBuffer[x])) return false
                x += stride
            }
            return true
        }

        fun isColBlank(x: Int, top: Int, bottom: Int): Boolean {
            val span = bottom - top + 1
            if (span <= 0) return true
            source.getPixels(colBuffer, 0, 1, x, top, 1, span)
            var idx = 0
            while (idx < span) {
                if (!isWhitePixel(colBuffer[idx])) return false
                idx += stride
            }
            return true
        }

        var top = 0
        while (top < maxCropY && isRowBlank(top)) {
            top++
        }

        var bottom = h - 1
        while (bottom > h - 1 - maxCropY && bottom > top + 100 && isRowBlank(bottom)) {
            bottom--
        }

        var left = 0
        while (left < maxCropX && isColBlank(left, top, bottom)) {
            left++
        }

        var right = w - 1
        while (right > w - 1 - maxCropX && right > left + 100 && isColBlank(right, top, bottom)) {
            right--
        }

        val pad = 3
        val cropLeft = (left - pad).coerceAtLeast(0)
        val cropTop = (top - pad).coerceAtLeast(0)
        val cropRight = (right + pad).coerceAtMost(w - 1)
        val cropBottom = (bottom + pad).coerceAtMost(h - 1)

        val cropW = cropRight - cropLeft + 1
        val cropH = cropBottom - cropTop + 1

        if (cropW >= w - 8 && cropH >= h - 8) {
            return source
        }
        if (cropW < w / 2 || cropH < h / 2) {
            return source
        }
        return runCatching {
            Bitmap.createBitmap(source, cropLeft, cropTop, cropW, cropH)
        }.getOrDefault(source)
    }

    fun prefetchNeighbors(currentIndex: Int, targetWidthPx: Int) {
        scope.launch {
            val candidates = listOf(currentIndex + 1, currentIndex - 1, currentIndex + 2)
            for (idx in candidates) {
                if (idx in 0 until pageCount && pageCache.get(idx) == null) {
                    renderPage(idx, targetWidthPx)
                }
            }
        }
    }

    fun close() {
        scope.cancel()
        pageCache.evictAll()
        runCatching { pdfRenderer?.close() }
        runCatching { fileDescriptor?.close() }
        pdfRenderer = null
        fileDescriptor = null
    }

    companion object {
        private const val ASSET_PDF_NAME = "quran.pdf"
        private const val CACHED_PDF_NAME = "quran_offline_reader.pdf"
        private const val PREFS_NAME = "quran_hafiz_prefs"
        private const val KEY_CACHED_PDF_VERSION = "cached_pdf_asset_version"
        private const val KEY_CACHED_PDF_SIZE = "cached_pdf_asset_size"
        private const val PDF_ASSET_VERSION = 2
    }
}
