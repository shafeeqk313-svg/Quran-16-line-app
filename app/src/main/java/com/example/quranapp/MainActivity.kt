package com.example.quranapp

import android.Manifest
import android.app.Application
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ListAlt
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.quranapp.ui.theme.AmiriQuranFontFamily
import com.example.quranapp.ui.theme.JameelNooriFontFamily
import com.example.quranapp.ui.theme.LocalQuranExtendedColors
import com.example.quranapp.ui.theme.QuranMajeedTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MainUiState(
    val lastReadPage: Int = 0,
    val bookmarks: List<QuranBookmark> = emptyList(),
    val reminders: List<QuranReminder> = emptyList(),
    val volumePagingEnabled: Boolean = true,
    val volumeReversed: Boolean = false,
    val fullScreenMode: Boolean = false,
    val colorMode: ReadingColorMode = ReadingColorMode.DAY,
    val appTheme: AppThemeOption = AppThemeOption.CLASSIC_LIGHT,
    val currentEpochDay: Long = DailyAyahs.getCurrentEpochDay()
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = PrefsRepository(application)

    init {
        DailyAyahs.ensureLoaded(application)
    }

    private val _uiState = MutableStateFlow(loadState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private fun loadState(): MainUiState = MainUiState(
        lastReadPage = repo.getLastReadPage(),
        bookmarks = repo.getBookmarks(),
        reminders = repo.getReminders(),
        volumePagingEnabled = repo.isVolumePagingEnabled(),
        volumeReversed = repo.isVolumeReversed(),
        fullScreenMode = repo.isFullScreenMode(),
        colorMode = repo.getColorMode(),
        appTheme = repo.getAppTheme(),
        currentEpochDay = DailyAyahs.getCurrentEpochDay()
    )

    fun refresh() {
        _uiState.value = loadState()
    }

    fun deleteBookmark(id: String) {
        repo.deleteBookmark(id)
        _uiState.update { it.copy(bookmarks = repo.getBookmarks()) }
    }

    fun addReminder(title: String, hour: Int, minute: Int) {
        val added = repo.addReminder(title, hour, minute)
        ReminderScheduler.scheduleReminder(getApplication(), added)
        _uiState.update { it.copy(reminders = repo.getReminders()) }
    }

    fun toggleReminder(id: Int, enabled: Boolean) {
        val updated = repo.toggleReminder(id, enabled)
        if (updated != null) {
            if (updated.enabled) {
                ReminderScheduler.scheduleReminder(getApplication(), updated)
            } else {
                ReminderScheduler.cancelReminder(getApplication(), updated.id)
            }
        }
        _uiState.update { it.copy(reminders = repo.getReminders()) }
    }

    fun deleteReminder(id: Int) {
        ReminderScheduler.cancelReminder(getApplication(), id)
        repo.deleteReminder(id)
        _uiState.update { it.copy(reminders = repo.getReminders()) }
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

    fun setColorMode(mode: ReadingColorMode) {
        repo.setColorMode(mode)
        _uiState.update { it.copy(colorMode = mode) }
    }

    fun setAppTheme(theme: AppThemeOption) {
        repo.setAppTheme(theme)
        _uiState.update { it.copy(appTheme = theme) }
    }
}

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ReminderScheduler.createNotificationChannel(this)

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            QuranMajeedTheme(appTheme = state.appTheme) {
                MainDashboardScreen(
                    state = state,
                    onRefresh = { viewModel.refresh() },
                    onOpenReader = { pageIndex ->
                        val intent = Intent(this, ReaderActivity::class.java).apply {
                            putExtra(ReaderActivity.EXTRA_PAGE_INDEX, pageIndex)
                        }
                        startActivity(intent)
                    },
                    onDeleteBookmark = { viewModel.deleteBookmark(it) },
                    onAddReminder = { title, hour, minute ->
                        viewModel.addReminder(title, hour, minute)
                    },
                    onToggleReminder = { id, enabled ->
                        viewModel.toggleReminder(id, enabled)
                    },
                    onDeleteReminder = { viewModel.deleteReminder(it) },
                    onToggleVolumePaging = { viewModel.setVolumePagingEnabled(it) },
                    onToggleVolumeReversed = { viewModel.setVolumeReversed(it) },
                    onSetFullScreenMode = { viewModel.setFullScreenMode(it) },
                    onSelectColorMode = { viewModel.setColorMode(it) },
                    onSelectAppTheme = { viewModel.setAppTheme(it) }
                )
            }
        }
    }
}

@Composable
fun MainDashboardScreen(
    state: MainUiState,
    onRefresh: () -> Unit,
    onOpenReader: (Int) -> Unit,
    onDeleteBookmark: (String) -> Unit,
    onAddReminder: (String, Int, Int) -> Unit,
    onToggleReminder: (Int, Boolean) -> Unit,
    onDeleteReminder: (Int) -> Unit,
    onToggleVolumePaging: (Boolean) -> Unit,
    onToggleVolumeReversed: (Boolean) -> Unit,
    onSetFullScreenMode: (Boolean) -> Unit,
    onSelectColorMode: (ReadingColorMode) -> Unit,
    onSelectAppTheme: (AppThemeOption) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var hasNotificationPermission by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var canScheduleExact by remember {
        mutableStateOf(ReminderScheduler.canScheduleExactAlarms(context))
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                onRefresh()
                hasNotificationPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                canScheduleExact = ReminderScheduler.canScheduleExactAlarms(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val navItems = listOf(
        Triple(0, stringResource(R.string.tab_home), Icons.Rounded.Home),
        Triple(1, stringResource(R.string.tab_paras), Icons.AutoMirrored.Rounded.ListAlt),
        Triple(2, stringResource(R.string.tab_bookmarks), Icons.Rounded.Bookmark),
        Triple(3, stringResource(R.string.tab_reminders), Icons.Rounded.Notifications),
        Triple(4, stringResource(R.string.tab_settings), Icons.Rounded.Settings)
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navItems.forEach { (index, label, icon) ->
                            NavigationBarItem(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_tab_$index")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        navItems.forEach { (index, label, icon) ->
                            NavigationRailItem(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("rail_tab_$index")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 760.dp)
                            .fillMaxWidth()
                    ) {
                        when (selectedTab) {
                            0 -> HomeTab(
                                state = state,
                                onOpenReader = onOpenReader
                            )
                            1 -> ParaIndexTab(onOpenPage = onOpenReader)
                            2 -> BookmarksTab(
                                bookmarks = state.bookmarks,
                                onOpenPage = onOpenReader,
                                onDeleteBookmark = onDeleteBookmark
                            )
                            3 -> RemindersTab(
                                reminders = state.reminders,
                                hasNotificationPermission = hasNotificationPermission,
                                canScheduleExact = canScheduleExact,
                                onRequestNotificationPermission = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                },
                                onAddReminder = onAddReminder,
                                onToggleReminder = onToggleReminder,
                                onDeleteReminder = onDeleteReminder
                            )
                            4 -> SettingsTab(
                                appTheme = state.appTheme,
                                volumePagingEnabled = state.volumePagingEnabled,
                                volumeReversed = state.volumeReversed,
                                fullScreenMode = state.fullScreenMode,
                                colorMode = state.colorMode,
                                onSelectAppTheme = onSelectAppTheme,
                                onToggleVolumePaging = onToggleVolumePaging,
                                onToggleVolumeReversed = onToggleVolumeReversed,
                                onSetFullScreenMode = onSetFullScreenMode,
                                onSelectColorMode = onSelectColorMode
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTab(
    state: MainUiState,
    onOpenReader: (Int) -> Unit
) {
    val currentPara = QuranIndex.getParaForPage(state.lastReadPage)
    val ext = LocalQuranExtendedColors.current
    val context = LocalContext.current
    val allAyahs = remember(context) { DailyAyahs.ensureLoaded(context) }
    val todayIndex = remember(state.currentEpochDay, allAyahs) {
        DailyAyahs.getIndexForCalendar(listSize = allAyahs.size)
    }
    val todayAyah = remember(todayIndex, allAyahs) {
        DailyAyahs.getAyahByIndex(todayIndex, allAyahs)
    }
    val todayStyle = remember(todayAyah) { StatusThemes.presetForAyah(todayAyah) }
    var showStatusDialog by rememberSaveable { mutableStateOf(false) }
    val pageBadge = when (state.lastReadPage) {
        0 -> stringResource(R.string.title_page_label)
        1 -> stringResource(R.string.index_page_label)
        else -> "صفحہ ${QuranIndex.toUrduDigits(state.lastReadPage)}"
    }
    val metaText = if (currentPara != null) {
        "$pageBadge • پارہ ${QuranIndex.toUrduDigits(currentPara.number)}"
    } else {
        pageBadge
    }

    val currentFontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceAtLeast(1f)
    val cappedScale = currentFontScale.coerceAtMost(1.06f)
    fun homeSp(dpTarget: Float) = (dpTarget * (cappedScale / currentFontScale)).sp

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        val useFlexibleBanner = maxHeight >= 560.dp
        val scrollModifier = if (useFlexibleBanner) {
            Modifier.fillMaxSize()
        } else {
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        }

        Column(
            modifier = scrollModifier,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Large HD Building Banner extending generously down the screen
            val bannerModifier = if (useFlexibleBanner) {
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
            } else {
                Modifier
                    .fillMaxWidth()
                    .height(340.dp)
            }

            BoxWithConstraints(
                modifier = bannerModifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(ext.heroScrimBase),
                contentAlignment = Alignment.Center
            ) {
                val targetTitleDp = (minOf(maxWidth.value * 0.165f, maxHeight.value * 0.21f)).coerceIn(42f, 62f)
                val heroTitleSize = (targetTitleDp * (currentFontScale.coerceAtMost(1.08f) / currentFontScale)).sp
                val heroLineHeight = heroTitleSize * 1.65f

                Image(
                    painter = painterResource(id = R.drawable.bg_darul_quran_building),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.Center,
                    modifier = Modifier.matchParentSize()
                )

                // Balanced scrim keeps the HD building sharp and sky vivid while giving white title strong contrast
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.00f to ext.heroScrimBase.copy(alpha = 0.08f),
                                    0.44f to ext.heroScrimBase.copy(alpha = 0.14f),
                                    0.76f to ext.heroScrimBase.copy(alpha = 0.48f),
                                    1.00f to ext.heroScrimBase.copy(alpha = 0.56f)
                                )
                            )
                        )
                )

                // Al-Asr Taleemi Markaz monogram in the visual top-left corner
                Surface(
                    color = ext.monogramBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, ext.monogramBorder),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .align(AbsoluteAlignment.TopLeft)
                        .padding(12.dp)
                        .size(58.dp)
                        .testTag("hero_monogram_badge")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_al_asr_monogram),
                        contentDescription = stringResource(R.string.monogram_content_desc),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Prominent single-line title framed across the lower-center arches/lawn
                // so the building's upper "دار القرآن الكريم" inscription remains unobstructed
                Text(
                    text = stringResource(R.string.app_name),
                    style = TextStyle(
                        fontFamily = JameelNooriFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = heroTitleSize,
                        lineHeight = heroLineHeight,
                        letterSpacing = 0.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = true),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.88f),
                            offset = Offset(0f, 4f),
                            blurRadius = 20f
                        )
                    ),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
                        .testTag("hero_quran_title")
                )
            }

            // Compact label directly below the large building image
            Text(
                text = stringResource(R.string.offline_only_label),
                style = TextStyle(
                    fontFamily = JameelNooriFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = homeSp(16f),
                    lineHeight = homeSp(26f),
                    letterSpacing = 0.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = true),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_offline_label")
            )

            // Compact Themed Daily Rotating Verse Card ("آج کی آیت" — 365 days + Status Preview/Share)
            Card(
                onClick = { showStatusDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("daily_ayah_card"),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF0D1B2A)
                ),
                border = BorderStroke(1.2.dp, todayStyle.accentColor.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = todayStyle.drawableRes),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        todayStyle.topOverlayColor.copy(alpha = 0.78f),
                                        todayStyle.centerOverlayColor.copy(alpha = 0.86f),
                                        todayStyle.bottomOverlayColor.copy(alpha = 0.90f)
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 12.dp, top = 5.dp, bottom = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.today_ayah_heading),
                                style = TextStyle(
                                    fontFamily = JameelNooriFontFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = homeSp(11f),
                                    lineHeight = homeSp(18f),
                                    letterSpacing = 0.sp,
                                    platformStyle = PlatformTextStyle(includeFontPadding = true),
                                    color = Color.White.copy(alpha = 0.88f),
                                    textAlign = TextAlign.Right
                                ),
                                modifier = Modifier
                                    .align(AbsoluteAlignment.TopRight)
                                    .padding(top = 1.dp, start = 2.dp)
                                    .testTag("daily_ayah_heading")
                            )

                            Surface(
                                onClick = { showStatusDialog = true },
                                color = todayStyle.accentColor.copy(alpha = 0.24f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(0.8.dp, todayStyle.accentColor.copy(alpha = 0.85f)),
                                modifier = Modifier
                                    .align(AbsoluteAlignment.TopLeft)
                                    .testTag("open_status_share_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = stringResource(R.string.open_status_btn),
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = stringResource(R.string.open_status_btn),
                                        style = TextStyle(
                                            fontFamily = JameelNooriFontFamily,
                                            fontSize = homeSp(10.5f),
                                            lineHeight = homeSp(17f),
                                            platformStyle = PlatformTextStyle(includeFontPadding = true),
                                            color = Color.White
                                        )
                                    )
                                }
                            }
                        }

                        Text(
                            text = todayAyah.topic,
                            style = TextStyle(
                                fontFamily = JameelNooriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = homeSp(if (todayAyah.topic.length <= 18) 18f else 15.5f),
                                lineHeight = homeSp(if (todayAyah.topic.length <= 18) 29f else 25f),
                                letterSpacing = 0.sp,
                                platformStyle = PlatformTextStyle(includeFontPadding = true),
                                color = todayStyle.accentColor,
                                textAlign = TextAlign.Center,
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.65f),
                                    offset = Offset(0f, 2f),
                                    blurRadius = 8f
                                )
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("daily_ayah_topic")
                        )

                        Spacer(modifier = Modifier.height(1.dp))

                        Text(
                            text = todayAyah.arabicText,
                            style = TextStyle(
                                fontFamily = AmiriQuranFontFamily,
                                fontSize = homeSp(if (todayAyah.arabicText.length <= 75) 18f else 15.5f),
                                lineHeight = homeSp(if (todayAyah.arabicText.length <= 75) 31f else 27f),
                                color = todayStyle.arabicTextColor,
                                textAlign = TextAlign.Center,
                                textDirection = TextDirection.Rtl
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("daily_ayah_arabic")
                        )

                        Spacer(modifier = Modifier.height(2.dp))
                        HorizontalDivider(
                            modifier = Modifier.fillMaxWidth(0.42f),
                            thickness = 0.8.dp,
                            color = todayStyle.accentColor.copy(alpha = 0.55f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = todayAyah.urduTranslation,
                            style = TextStyle(
                                fontFamily = JameelNooriFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = homeSp(12.5f),
                                lineHeight = homeSp(22f),
                                letterSpacing = 0.sp,
                                platformStyle = PlatformTextStyle(includeFontPadding = true),
                                color = todayStyle.urduTextColor,
                                textAlign = TextAlign.Center
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("daily_ayah_translation")
                        )

                        Spacer(modifier = Modifier.height(3.dp))

                        Surface(
                            color = Color.Black.copy(alpha = 0.42f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(0.6.dp, todayStyle.accentColor.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = "${todayAyah.surahName} • آیت ${QuranIndex.toUrduDigits(todayAyah.ayahNumber)}",
                                style = TextStyle(
                                    fontFamily = JameelNooriFontFamily,
                                    fontSize = homeSp(10.5f),
                                    lineHeight = homeSp(18f),
                                    platformStyle = PlatformTextStyle(includeFontPadding = true),
                                    color = todayStyle.accentColor
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }

            // Compact soft light-gold Resume Reading button placed below Today's Ayah
            Surface(
                onClick = { onOpenReader(state.lastReadPage) },
                color = ext.resumeCardBg,
                contentColor = ext.resumeCardInk,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ext.resumeCardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("resume_reading_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            tint = ext.resumeCardInk,
                            modifier = Modifier.size(21.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.resume_reading),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = homeSp(15f),
                                lineHeight = homeSp(26f)
                            ),
                            color = ext.resumeCardInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        color = ext.resumeBadgeBg,
                        shape = RoundedCornerShape(9.dp)
                    ) {
                        Text(
                            text = metaText,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = homeSp(11.5f),
                                lineHeight = homeSp(20f)
                            ),
                            color = ext.resumeCardInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }

    if (showStatusDialog) {
        StatusShareDialog(
            initialAyahIndex = todayIndex,
            todayAyahIndex = todayIndex,
            allAyahs = allAyahs,
            onDismiss = { showStatusDialog = false }
        )
    }
}
