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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ListAlt
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.example.quranapp.ui.theme.AmiriArabicFontFamily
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
                                onOpenReader = onOpenReader,
                                onOpenTab = { selectedTab = it }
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
    onOpenReader: (Int) -> Unit,
    onOpenTab: (Int) -> Unit
) {
    val currentPara = QuranIndex.getParaForPage(state.lastReadPage)
    val ext = LocalQuranExtendedColors.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Building Banner: Enlarged height (230.dp) for better visibility
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(ext.heroScrimBase),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.bg_darul_quran_building),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )

                // Balanced translucent scrim so the building stays visible and title is crisp
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ext.heroScrimBase.copy(alpha = 0.34f),
                                    ext.heroScrimBase.copy(alpha = 0.48f),
                                    ext.heroScrimBase.copy(alpha = 0.36f)
                                )
                            )
                        )
                )

                // Compact Al-Asr Taleemi Markaz monogram in the visual top-left corner
                Surface(
                    color = ext.monogramBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, ext.monogramBorder),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .align(AbsoluteAlignment.TopLeft)
                        .padding(10.dp)
                        .size(48.dp)
                        .testTag("hero_monogram_badge")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_al_asr_monogram),
                        contentDescription = stringResource(R.string.monogram_content_desc),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Text(
                    text = stringResource(R.string.app_name),
                    style = TextStyle(
                        fontFamily = AmiriArabicFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 48.sp,
                        lineHeight = 62.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.78f),
                            offset = Offset(0f, 4f),
                            blurRadius = 14f
                        )
                    ),
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .testTag("hero_quran_title")
                )
            }
        }

        // Prominent compact label directly below the building image
        item {
            Text(
                text = stringResource(R.string.offline_only_label),
                fontFamily = JameelNooriFontFamily,
                fontSize = 21.sp,
                lineHeight = 36.sp,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_offline_label")
            )
        }

        // Daily Rotating Reformative Verse Card ("آج کی آیت") moved above Resume Reading
        item {
            val todayAyah = remember(state.currentEpochDay) {
                DailyAyahs.getAyahForCalendar()
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("daily_ayah_card"),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, ext.resumeCardBorder.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            thickness = 1.dp,
                            color = ext.resumeCardBorder.copy(alpha = 0.7f)
                        )
                        Text(
                            text = stringResource(R.string.today_ayah_heading),
                            fontFamily = JameelNooriFontFamily,
                            fontSize = 23.sp,
                            lineHeight = 38.sp,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .padding(horizontal = 12.dp)
                                .testTag("daily_ayah_heading")
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            thickness = 1.dp,
                            color = ext.resumeCardBorder.copy(alpha = 0.7f)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = todayAyah.arabicText,
                        fontFamily = AmiriArabicFontFamily,
                        fontSize = 22.sp,
                        lineHeight = 38.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("daily_ayah_arabic")
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth(0.5f),
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = todayAyah.urduTranslation,
                        fontFamily = JameelNooriFontFamily,
                        fontSize = 17.sp,
                        lineHeight = 30.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("daily_ayah_translation")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${todayAyah.surahName} • آیت ${QuranIndex.toUrduDigits(todayAyah.ayahNumber)} • ${todayAyah.topic}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        // Enlarged Resume Reading bar moved below Today's Ayah (height increased to 64.dp)
        item {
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

            Surface(
                onClick = { onOpenReader(state.lastReadPage) },
                color = ext.resumeCardBg,
                contentColor = ext.resumeCardInk,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.2.dp, ext.resumeCardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .testTag("resume_reading_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            tint = ext.resumeCardInk,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.resume_reading),
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 19.sp,
                            color = ext.resumeCardInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        color = ext.resumeBadgeBg,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = metaText,
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.resumeCardInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Compact 30-Para List Entry
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("view_all_paras_btn")
                    .clickable { onOpenTab(1) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ListAlt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.paras_header),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "مکمل فہرست",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
