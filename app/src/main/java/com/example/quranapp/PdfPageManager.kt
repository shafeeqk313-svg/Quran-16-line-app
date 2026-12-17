package com.example.quranapp

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.LruCache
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

        prefs.edit()
            .putInt(KEY_CACHED_PDF_VERSION, PDF_ASSET_VERSION)
            .putLong(KEY_CACHED_PDF_SIZE, targetFile.length())
            .apply()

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

                    val bitmap = Bitmap.createBitmap(safeWidth, targetHeight, Bitmap.Config.ARGB_8888)
                    bitmap.eraseColor(Color.WHITE)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    pageCache.put(pageIndex, bitmap)
                    bitmap
                }
            }
        }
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
