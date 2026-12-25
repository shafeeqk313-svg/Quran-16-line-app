package com.example.quranapp

import android.app.Application
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import android.widget.Toast
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Brightness5
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.quranapp.ui.theme.AmiriArabicFontFamily
import com.example.quranapp.ui.theme.GoldBright
import com.example.quranapp.ui.theme.QuranMajeedTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReaderUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val totalPages: Int = 0,
    val initialPage: Int = 0,
    val colorMode: ReadingColorMode = ReadingColorMode.DAY,
    val appTheme: AppThemeOption = AppThemeOption.CLASSIC_LIGHT,
    val volumePagingEnabled: Boolean = true,
    val volumeReversed: Boolean = false,
    val fullScreenMode: Boolean = false,
    val bookmarks: List<QuranBookmark> = emptyList()
)

class ReaderViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = PrefsRepository(application)
    val pdfManager = PdfPageManager(application)

    private val _uiState = MutableStateFlow(
        ReaderUiState(
            colorMode = repo.getColorMode(),
            appTheme = repo.getAppTheme(),
            volumePagingEnabled = repo.isVolumePagingEnabled(),
            volumeReversed = repo.isVolumeReversed(),
            fullScreenMode = repo.isFullScreenMode(),
            bookmarks = repo.getBookmarks()
        )
    )
    val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()

    private val _volumePageTurnEvents = MutableSharedFlow<Boolean>(extraBufferCapacity = 8)
    val volumePageTurnEvents: SharedFlow<Boolean> = _volumePageTurnEvents.asSharedFlow()

    private var initialized = false

    fun initialize(requestedPage: Int) {
        if (initialized) return
        initialized = true
        viewModelScope.launch {
            val result = pdfManager.initialize()
            result.fold(
                onSuccess = { count ->
                    val target = if (requestedPage >= 0) requestedPage else repo.getLastReadPage()
                    val clamped = QuranIndex.clampPageIndex(target, count)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            totalPages = count,
                            initialPage = clamped
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = getApplication<Application>().getString(R.string.pdf_missing_error)
                        )
                    }
                }
            )
        }
    }

    fun saveLastReadPage(pageIndex: Int) {
        repo.setLastReadPage(pageIndex)
    }

    fun cycleColorMode() {
        val next = when (_uiState.value.colorMode) {
            ReadingColorMode.DAY -> ReadingColorMode.SEPIA
            ReadingColorMode.SEPIA -> ReadingColorMode.DARK
            ReadingColorMode.DARK -> ReadingColorMode.DAY
        }
        setColorMode(next)
    }

    fun setColorMode(mode: ReadingColorMode) {
        repo.setColorMode(mode)
        _uiState.update { it.copy(colorMode = mode) }
    }

    fun setVolumePagingEnabled(enabled: Boolean) {
        repo.setVolumePagingEnabled(enabled)
        _uiState.update { it.copy(volumePagingEnabled = enabled) }
    }

    fun setVolumeReversed(reversed: Boolean) {
        repo.setVolumeReversed(reversed)
        _uiState.update { it.copy(volumeReversed = reversed) }
    }

    fun setFullScreenMode(enabled: Boolean) {
        repo.setFullScreenMode(enabled)
        _uiState.update { it.copy(fullScreenMode = enabled) }
    }

    fun saveBookmark(type: BookmarkType, pageIndex: Int, customLabel: String?): QuranBookmark {
        val saved = repo.upsertHafizBookmark(type, pageIndex, customLabel)
        _uiState.update { it.copy(bookmarks = repo.getBookmarks()) }
        return saved
    }

    fun deleteBookmark(id: String) {
        repo.deleteBookmark(id)
        _uiState.update { it.copy(bookmarks = repo.getBookmarks()) }
    }

    fun emitVolumeTurn(goNext: Boolean) {
        _volumePageTurnEvents.tryEmit(goNext)
    }

    override fun onCleared() {
        super.onCleared()
        pdfManager.close()
    }
}

class ReaderActivity : ComponentActivity() {

    private val viewModel: ReaderViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val requestedPage = intent.getIntExtra(EXTRA_PAGE_INDEX, -1)
        viewModel.initialize(requestedPage)

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(state.fullScreenMode) {
                applyFullScreenMode(state.fullScreenMode)
            }
            QuranMajeedTheme(appTheme = state.appTheme) {
                ReaderScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { finish() }
                )
            }
        }
    }

    private fun applyFullScreenMode(enabled: Boolean) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (enabled) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        val state = viewModel.uiState.value
        if (state.volumePagingEnabled && !state.isLoading && state.totalPages > 0) {
            if (keyCode == KeyEvent.KEYCODE_VOLUME_UP ||
                keyCode == KeyEvent.KEYCODE_VOLUME_DOWN
            ) {
                if (event?.repeatCount == 0) {
                    val goNext = if (state.volumeReversed) {
                        keyCode == KeyEvent.KEYCODE_VOLUME_UP
                    } else {
                        keyCode == KeyEvent.KEYCODE_VOLUME_DOWN
                    }
                    viewModel.emitVolumeTurn(goNext)
                }
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        val state = viewModel.uiState.value
        if (state.volumePagingEnabled && !state.isLoading && state.totalPages > 0) {
            if (keyCode == KeyEvent.KEYCODE_VOLUME_UP ||
                keyCode == KeyEvent.KEYCODE_VOLUME_DOWN
            ) {
                return true
            }
        }
        return super.onKeyUp(keyCode, event)
    }

    companion object {
        const val EXTRA_PAGE_INDEX = "extra_page_index"
    }
}

@Composable
private fun ReaderScreen(
    state: ReaderUiState,
    viewModel: ReaderViewModel,
    onBack: () -> Unit
) {
    val backdropColor = when (state.colorMode) {
        ReadingColorMode.DAY -> Color(0xFFF6F2E8)
        ReadingColorMode.SEPIA -> Color(0xFFEADBC0)
        ReadingColorMode.DARK -> Color(0xFF0E1210)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backdropColor)
    ) {
        when {
            state.isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            state.errorMessage != null || state.totalPages <= 0 -> {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = state.errorMessage ?: stringResource(R.string.pdf_missing_error),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    TextButton(onClick = onBack) {
                        Text(stringResource(R.string.back_description))
                    }
                }
            }
            else -> {
                ReaderPagerContent(
                    state = state,
                    viewModel = viewModel,
                    backdropColor = backdropColor,
                    onBack = onBack
                )
            }
        }
    }
}

@Composable
private fun ReaderPagerContent(
    state: ReaderUiState,
    viewModel: ReaderViewModel,
    backdropColor: Color,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val pagerState = rememberPagerState(
        initialPage = state.initialPage,
        pageCount = { state.totalPages }
    )

    var controlsVisible by remember { mutableStateOf(true) }
    var isCurrentPageZoomed by remember { mutableStateOf(false) }
    var showGoToPageDialog by remember { mutableStateOf(false) }
    var showBookmarkSheet by remember { mutableStateOf(false) }
    var showQuickSettings by remember { mutableStateOf(false) }
    var isScrubbingSlider by remember { mutableStateOf(false) }
    var sliderValue by remember { mutableFloatStateOf(state.initialPage.toFloat()) }
    var zoomResetTrigger by remember { mutableIntStateOf(0) }
    var viewportWidthPx by remember { mutableIntStateOf(with(density) { 400.dp.roundToPx() }) }

    // Save current page & prefetch adjacent pages smoothly
    LaunchedEffect(pagerState, viewportWidthPx) {
        snapshotFlow { pagerState.currentPage }.collectLatest { page ->
            if (!isScrubbingSlider) {
                sliderValue = page.toFloat()
            }
            isCurrentPageZoomed = false
            viewModel.saveLastReadPage(page)
            viewModel.pdfManager.prefetchNeighbors(page, viewportWidthPx)
        }
    }

    // Intercepted hardware Volume Up/Down page turn events
    LaunchedEffect(pagerState, state.totalPages) {
        viewModel.volumePageTurnEvents.collect { goNext ->
            val target = if (goNext) {
                (pagerState.currentPage + 1).coerceAtMost(state.totalPages - 1)
            } else {
                (pagerState.currentPage - 1).coerceAtLeast(0)
            }
            if (target != pagerState.currentPage) {
                pagerState.animateScrollToPage(target)
            }
        }
    }

    // Auto-hide toolbars after 4.5s of idle reading
    LaunchedEffect(
        controlsVisible,
        pagerState.currentPage,
        showGoToPageDialog,
        showBookmarkSheet,
        showQuickSettings,
        isScrubbingSlider
    ) {
        if (controlsVisible && !showGoToPageDialog && !showBookmarkSheet && !showQuickSettings && !isScrubbingSlider) {
            delay(4500L)
            controlsVisible = false
        }
    }

    val colorFilter = remember(state.colorMode) {
        when (state.colorMode) {
            ReadingColorMode.DAY -> null
            ReadingColorMode.SEPIA -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        0.95f, 0f, 0f, 0f, 8f,
                        0f, 0.88f, 0f, 0f, 2f,
                        0f, 0f, 0.72f, 0f, -6f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            ReadingColorMode.DARK -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        -0.90f, 0f, 0f, 0f, 238f,
                        0f, -0.90f, 0f, 0f, 232f,
                        0f, 0f, -0.90f, 0f, 218f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { size ->
                if (size.width > 0) {
                    viewportWidthPx = (size.width * 1.25f).toInt().coerceIn(900, 1680)
                }
            }
    ) {
        // HorizontalPager respects LocalLayoutDirection.Rtl so page 0 starts on right
        // and swiping left-to-right turns to the next page naturally.
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = !isCurrentPageZoomed,
            beyondViewportPageCount = 1,
            modifier = Modifier
                .fillMaxSize()
                .testTag("quran_pdf_pager")
        ) { pageIndex ->
            ZoomablePdfPage(
                pageIndex = pageIndex,
                targetWidthPx = viewportWidthPx,
                pdfManager = viewModel.pdfManager,
                fullScreenMode = state.fullScreenMode,
                colorFilter = colorFilter,
                backdropColor = backdropColor,
                resetSignal = if (pageIndex == pagerState.currentPage) zoomResetTrigger else 0,
                onTap = { controlsVisible = !controlsVisible },
                onZoomChanged = { zoomed ->
                    if (pageIndex == pagerState.currentPage) {
                        isCurrentPageZoomed = zoomed
                    }
                }
            )
        }

        // Top Auto-Hiding Toolbar
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            val activePara = QuranIndex.getParaForPage(pagerState.currentPage)
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                tonalElevation = 6.dp,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("reader_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back_description)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (pagerState.currentPage) {
                                0 -> stringResource(R.string.title_page_label)
                                1 -> stringResource(R.string.index_page_label)
                                else -> activePara?.let {
                                    "پارہ ${QuranIndex.toUrduDigits(it.number)} — ${it.arabicName}"
                                } ?: stringResource(R.string.app_name)
                            },
                            fontFamily = if (activePara != null) AmiriArabicFontFamily else MaterialTheme.typography.titleMedium.fontFamily,
                            fontSize = 18.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "صفحہ ${QuranIndex.toUrduDigits(pagerState.currentPage)} از ${QuranIndex.toUrduDigits((state.totalPages - 1).coerceAtLeast(0))}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = { viewModel.cycleColorMode() },
                        modifier = Modifier.testTag("reader_color_mode_btn")
                    ) {
                        Icon(
                            imageVector = when (state.colorMode) {
                                ReadingColorMode.DAY -> Icons.Rounded.WbSunny
                                ReadingColorMode.SEPIA -> Icons.Rounded.Brightness5
                                ReadingColorMode.DARK -> Icons.Rounded.DarkMode
                            },
                            contentDescription = stringResource(R.string.color_mode_action)
                        )
                    }

                    IconButton(
                        onClick = { showBookmarkSheet = true },
                        modifier = Modifier.testTag("reader_bookmark_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkAdd,
                            contentDescription = stringResource(R.string.bookmark_action)
                        )
                    }

                    IconButton(
                        onClick = { showGoToPageDialog = true },
                        modifier = Modifier.testTag("reader_goto_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Pin,
                            contentDescription = stringResource(R.string.go_to_page)
                        )
                    }

                    IconButton(
                        onClick = { showQuickSettings = true },
                        modifier = Modifier.testTag("reader_settings_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.settings_header)
                        )
                    }
                }
            }
        }

        // Bottom Auto-Hiding Toolbar with Page Slider
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            val previewPage = if (isScrubbingSlider) {
                sliderValue.toInt().coerceIn(0, (state.totalPages - 1).coerceAtLeast(0))
            } else {
                pagerState.currentPage
            }
            val previewPara = QuranIndex.getParaForPage(previewPage)

            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                tonalElevation = 6.dp,
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (previewPara != null) {
                                "صفحہ ${QuranIndex.toUrduDigits(previewPage)}  •  پارہ ${QuranIndex.toUrduDigits(previewPara.number)} (${previewPara.arabicName})"
                            } else {
                                "صفحہ ${QuranIndex.toUrduDigits(previewPage)}"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isCurrentPageZoomed) {
                                Surface(
                                    onClick = { zoomResetTrigger++ },
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("zoom_reset_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ZoomOutMap,
                                            contentDescription = stringResource(R.string.zoom_reset),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(R.string.zoom_reset),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }

                            Surface(
                                onClick = {
                                    val nextFullScreen = !state.fullScreenMode
                                    viewModel.setFullScreenMode(nextFullScreen)
                                    if (nextFullScreen) {
                                        controlsVisible = false
                                        Toast.makeText(
                                            context,
                                            context.getString(R.string.fullscreen_enabled_toast),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (state.fullScreenMode) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("reader_fullscreen_toggle_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (state.fullScreenMode) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                        contentDescription = stringResource(
                                            if (state.fullScreenMode) R.string.fullscreen_exit else R.string.fullscreen_enter
                                        ),
                                        modifier = Modifier.size(18.dp),
                                        tint = if (state.fullScreenMode) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(
                                            if (state.fullScreenMode) R.string.fullscreen_exit else R.string.fullscreen_enter
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (state.fullScreenMode) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                val prev = (pagerState.currentPage - 1).coerceAtLeast(0)
                                scope.launch { pagerState.animateScrollToPage(prev) }
                            },
                            enabled = pagerState.currentPage > 0,
                            modifier = Modifier.testTag("reader_prev_page_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.NavigateBefore,
                                contentDescription = "پچھلا صفحہ"
                            )
                        }

                        Slider(
                            value = sliderValue,
                            onValueChange = { value ->
                                isScrubbingSlider = true
                                sliderValue = value
                            },
                            onValueChangeFinished = {
                                isScrubbingSlider = false
                                val target = sliderValue.toInt().coerceIn(0, (state.totalPages - 1).coerceAtLeast(0))
                                scope.launch { pagerState.scrollToPage(target) }
                            },
                            valueRange = 0f..(state.totalPages - 1).coerceAtLeast(1).toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reader_page_slider")
                        )

                        IconButton(
                            onClick = {
                                val next = (pagerState.currentPage + 1).coerceAtMost(state.totalPages - 1)
                                scope.launch { pagerState.animateScrollToPage(next) }
                            },
                            enabled = pagerState.currentPage < state.totalPages - 1,
                            modifier = Modifier.testTag("reader_next_page_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.NavigateNext,
                                contentDescription = "اگلا صفحہ"
                            )
                        }
                    }
                }
            }
        }
    }

    if (showGoToPageDialog) {
        GoToPageDialog(
            currentPage = pagerState.currentPage,
            totalPages = state.totalPages,
            onDismiss = { showGoToPageDialog = false },
            onJumpToPage = { target ->
                scope.launch { pagerState.scrollToPage(target) }
            }
        )
    }

    if (showBookmarkSheet) {
        HafizBookmarkSheet(
            currentPage = pagerState.currentPage,
            bookmarks = state.bookmarks,
            onDismiss = { showBookmarkSheet = false },
            onSaveBookmark = { type, customLabel ->
                val saved = viewModel.saveBookmark(type, pagerState.currentPage, customLabel)
                Toast.makeText(
                    context,
                    context.getString(R.string.bookmark_saved_toast, saved.pageIndex, saved.label),
                    Toast.LENGTH_SHORT
                ).show()
            },
            onJumpToPage = { target ->
                scope.launch {
                    pagerState.scrollToPage(QuranIndex.clampPageIndex(target, state.totalPages))
                }
            },
            onDeleteBookmark = { viewModel.deleteBookmark(it) }
        )
    }

    if (showQuickSettings) {
        ReaderQuickSettingsDialog(
            volumePagingEnabled = state.volumePagingEnabled,
            volumeReversed = state.volumeReversed,
            fullScreenMode = state.fullScreenMode,
            colorMode = state.colorMode,
            onToggleVolumePaging = { viewModel.setVolumePagingEnabled(it) },
            onToggleVolumeReversed = { viewModel.setVolumeReversed(it) },
            onSetFullScreenMode = { enabled ->
                viewModel.setFullScreenMode(enabled)
                if (enabled) {
                    controlsVisible = false
                    Toast.makeText(
                        context,
                        context.getString(R.string.fullscreen_enabled_toast),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onSelectColorMode = { viewModel.setColorMode(it) },
            onDismiss = { showQuickSettings = false }
        )
    }
}

@Composable
private fun ZoomablePdfPage(
    pageIndex: Int,
    targetWidthPx: Int,
    pdfManager: PdfPageManager,
    fullScreenMode: Boolean,
    colorFilter: ColorFilter?,
    backdropColor: Color,
    resetSignal: Int,
    onTap: () -> Unit,
    onZoomChanged: (Boolean) -> Unit
) {
    val bitmap by produceState<Bitmap?>(initialValue = pdfManager.pageCache.get(pageIndex), pageIndex, targetWidthPx) {
        value = pdfManager.renderPage(pageIndex, targetWidthPx)
    }

    var scale by remember(pageIndex, resetSignal) { mutableFloatStateOf(1f) }
    var offset by remember(pageIndex, resetSignal) { mutableStateOf(Offset.Zero) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(scale) {
        onZoomChanged(scale > 1.03f)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backdropColor)
            .onSizeChanged { containerSize = it }
            .pointerInput(pageIndex) {
                detectTapGestures(
                    onTap = { onTap() },
                    onDoubleTap = { tapOffset ->
                        if (scale > 1.05f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            scale = 2.2f
                            val centerX = containerSize.width / 2f
                            val centerY = containerSize.height / 2f
                            val maxX = (containerSize.width * (scale - 1f)) / 2f
                            val maxY = (containerSize.height * (scale - 1f)) / 2f
                            offset = Offset(
                                x = ((centerX - tapOffset.x) * 1.2f).coerceIn(-maxX, maxX),
                                y = ((centerY - tapOffset.y) * 1.2f).coerceIn(-maxY, maxY)
                            )
                        }
                    }
                )
            }
            .pointerInput(pageIndex) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val pointerCount = event.changes.count { it.pressed }
                        val isPinching = pointerCount >= 2
                        val isPanningWhileZoomed = scale > 1.03f

                        if (isPinching || isPanningWhileZoomed) {
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()
                            val newScale = (scale * zoomChange).coerceIn(1f, 3.5f)
                            scale = newScale

                            if (newScale <= 1.03f) {
                                scale = 1f
                                offset = Offset.Zero
                            } else {
                                val maxX = (containerSize.width * (newScale - 1f)) / 2f
                                val maxY = (containerSize.height * (newScale - 1f)) / 2f
                                val nextOffset = offset + panChange
                                offset = Offset(
                                    x = nextOffset.x.coerceIn(-maxX, maxX),
                                    y = nextOffset.y.coerceIn(-maxY, maxY)
                                )
                            }

                            event.changes.forEach { change ->
                                if (change.positionChanged()) {
                                    change.consume()
                                }
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            },
        contentAlignment = Alignment.Center
    ) {
        val currentBitmap = bitmap
        if (currentBitmap != null) {
            Image(
                bitmap = currentBitmap.asImageBitmap(),
                contentDescription = "صفحہ ${QuranIndex.toUrduDigits(pageIndex)}",
                contentScale = if (fullScreenMode) ContentScale.FillBounds else ContentScale.Fit,
                colorFilter = colorFilter,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = offset.x
                        translationY = offset.y
                    }
            )
        } else {
            CircularProgressIndicator(
                color = GoldBright,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}
