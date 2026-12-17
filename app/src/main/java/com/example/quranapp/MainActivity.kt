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
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ListAlt
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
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
import com.example.quranapp.ui.theme.EmeraldDeep
import com.example.quranapp.ui.theme.EmeraldPrimary
import com.example.quranapp.ui.theme.GoldAccent
import com.example.quranapp.ui.theme.GoldBright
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
    val colorMode: ReadingColorMode = ReadingColorMode.DAY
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
        colorMode = repo.getColorMode()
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
}

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ReminderScheduler.createNotificationChannel(this)

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            QuranMajeedTheme(darkTheme = state.colorMode == ReadingColorMode.DARK) {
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
                    onSelectColorMode = { viewModel.setColorMode(it) }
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
    onSelectColorMode: (ReadingColorMode) -> Unit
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
                                volumePagingEnabled = state.volumePagingEnabled,
                                volumeReversed = state.volumeReversed,
                                fullScreenMode = state.fullScreenMode,
                                colorMode = state.colorMode,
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
    var showGoToPageDialog by remember { mutableStateOf(false) }
    val currentPara = QuranIndex.getParaForPage(state.lastReadPage)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Ornamental Bismillah & Title Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(EmeraldPrimary, EmeraldDeep)
                        )
                    )
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val goldStroke = GoldBright.copy(alpha = 0.22f)
                    drawCircle(
                        color = goldStroke,
                        radius = size.minDimension * 0.65f,
                        center = Offset(size.width * 0.12f, size.height * 0.15f),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawCircle(
                        color = goldStroke,
                        radius = size.minDimension * 0.45f,
                        center = Offset(size.width * 0.12f, size.height * 0.15f),
                        style = Stroke(width = 1.dp.toPx())
                    )
                    val archPath = Path().apply {
                        moveTo(size.width * 0.65f, size.height)
                        quadraticTo(size.width * 0.85f, size.height * 0.15f, size.width, size.height * 0.45f)
                    }
                    drawPath(archPath, color = goldStroke, style = Stroke(width = 1.5.dp.toPx()))
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                        fontFamily = AmiriArabicFontFamily,
                        fontSize = 20.sp,
                        color = GoldBright
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White
                    )
                    Text(
                        text = stringResource(R.string.app_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        color = Color.White.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            val pageText = when (state.lastReadPage) {
                                0 -> stringResource(R.string.title_page_label)
                                1 -> stringResource(R.string.index_page_label)
                                else -> "آخری پڑھا گیا صفحہ: ${QuranIndex.toUrduDigits(state.lastReadPage)}"
                            }
                            Text(
                                text = pageText,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            if (currentPara != null) {
                                Text(
                                    text = "پارہ ${QuranIndex.toUrduDigits(currentPara.number)} — ${currentPara.arabicName}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = GoldBright
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { onOpenReader(state.lastReadPage) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("resume_reading_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldAccent,
                            contentColor = Color(0xFF1F1600)
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (state.lastReadPage > 0) {
                                stringResource(R.string.resume_reading)
                            } else {
                                stringResource(R.string.start_reading)
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onOpenReader(0) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("open_title_page_button"),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.open_title_page),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        OutlinedButton(
                            onClick = { showGoToPageDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_goto_page_button"),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Pin,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.go_to_page),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        // Hafiz Quick Bookmarks (Sabaq, Sabqi, Manzil)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.quick_bookmarks_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(onClick = { onOpenTab(2) }) {
                    Text(stringResource(R.string.tab_bookmarks))
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val hafizTypes = listOf(BookmarkType.SABAQ, BookmarkType.SABQI, BookmarkType.MANZIL)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                hafizTypes.forEach { type ->
                    val saved = state.bookmarks.firstOrNull { it.type == type }
                    val accent = Color(type.colorHex)
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_hafiz_${type.key}")
                            .clickable {
                                onOpenReader(saved?.pageIndex ?: state.lastReadPage)
                            },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                color = accent,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = type.defaultUrduLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (saved != null) {
                                    "صفحہ ${QuranIndex.toUrduDigits(saved.pageIndex)}"
                                } else {
                                    "مقرر نہیں"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Quick 30-Para Highlight Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.paras_header),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(
                    onClick = { onOpenTab(1) },
                    modifier = Modifier.testTag("view_all_paras_btn")
                ) {
                    Text("مکمل فہرست")
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            val quickParas = listOf(
                QuranIndex.paras[0],
                QuranIndex.paras[14],
                QuranIndex.paras[28],
                QuranIndex.paras[29]
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                quickParas.forEach { para ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenReader(para.pdfPageIndex) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "پارہ ${QuranIndex.toUrduDigits(para.number)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = para.arabicName,
                                    fontFamily = AmiriArabicFontFamily,
                                    fontSize = 20.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "صفحہ ${QuranIndex.toUrduDigits(para.pdfPageIndex)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showGoToPageDialog) {
        var pageInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showGoToPageDialog = false },
            title = { Text(stringResource(R.string.go_to_page)) },
            text = {
                OutlinedTextField(
                    value = pageInput,
                    onValueChange = { pageInput = it },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    placeholder = { Text("۰ تا ۵۵۸") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_goto_page_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = QuranIndex.parsePageNumberInput(pageInput)
                        if (parsed != null) {
                            showGoToPageDialog = false
                            onOpenReader(parsed.coerceAtLeast(0))
                        }
                    },
                    modifier = Modifier.testTag("home_goto_confirm_btn")
                ) {
                    Text(stringResource(R.string.go_action))
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoToPageDialog = false }) {
                    Text(stringResource(R.string.cancel_action))
                }
            }
        )
    }
}
