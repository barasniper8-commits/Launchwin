package com.example.launchwin

import android.Manifest
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.graphics.drawable.AnimatedImageDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.view.ViewGroup
import android.webkit.MimeTypeMap
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.graphics.drawable.toBitmap
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.delay
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private const val MAX_DESKTOP_APPS = 8
private const val APPWIDGET_HOST_ID = 1024
private const val PREFS_NAME = "launchwin_win11_prefs_v20"
private const val KEY_DESKTOP_INITIALIZED = "desktop_initialized"
private const val KEY_DESKTOP_PKGS = "desktop_packages"
private const val KEY_DESKTOP_POSITIONS_PORTRAIT = "desktop_positions_portrait"
private const val KEY_DESKTOP_POSITIONS_LANDSCAPE = "desktop_positions_landscape"
private const val KEY_WIDGET_VISIBLE = "widget_visible"
private const val KEY_WIDGET_POS_PORTRAIT = "widget_pos_portrait"
private const val KEY_WIDGET_POS_LANDSCAPE = "widget_pos_landscape"
private const val KEY_ADDED_WIDGETS = "added_widget_types"
private const val KEY_WIDGET_CARD_POS_PORTRAIT = "widget_card_pos_portrait"
private const val KEY_WIDGET_CARD_POS_LANDSCAPE = "widget_card_pos_landscape"
private const val KEY_SYSTEM_WIDGET_IDS = "system_widget_ids"
private const val KEY_SYSTEM_WIDGET_POS_PORTRAIT = "system_widget_pos_portrait"
private const val KEY_SYSTEM_WIDGET_POS_LANDSCAPE = "system_widget_pos_landscape"
private const val KEY_LOCK_CREATED = "lock_number_created"
private const val KEY_LOCK_NUMBER_HASH = "lock_number_hash"
private const val KEY_USER_NAME = "user_name"
private const val KEY_CUSTOM_WALLPAPER_PATH = "custom_wallpaper_path"
private const val CUSTOM_WALLPAPER_FILE = "custom_wallpaper.img"

private const val INTERNAL_PKG_FILES = "internal://files"
private const val INTERNAL_PKG_SETTINGS = "internal://settings"

private val SETTINGS_CATEGORIES = listOf(
    "Home",
    "System",
    "Bluetooth & devices",
    "Network & internet",
    "Personalization",
    "Apps",
    "Accounts",
    "Time & language",
    "Gaming"
)

enum class CustomWidgetType(
    val id: String,
    val title: String,
    val subtitle: String
) {
    WEATHER("weather", "Weather Card", "Suhu, angin & kelembapan"),
    STOCKS("stocks", "Stocks Card", "Ringkasan indeks & perubahan"),
    WORKOUT("workout", "Workout Card", "Kalori, langkah & jarak"),
    SWITCHES("switches", "Switches Card", "Kontrol cepat perangkat"),
    CHECKLIST("checklist", "Checklist Card", "Daftar tugas singkat")
}

data class SystemWidgetCandidate(
    val title: String,
    val providerInfo: AppWidgetProviderInfo
)

data class InstalledAppItem(
    val label: String,
    val packageName: String,
    val icon: Drawable?
)

sealed class StartListRow {
    data class SectionHeader(val title: String) : StartListRow()
    data class AppRow(val app: InstalledAppItem) : StartListRow()
}

data class StorageInfo(
    val usedBytes: Long,
    val totalBytes: Long
) {
    val ratio: Float
        get() = if (totalBytes > 0L) (usedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f

    val formattedSummary: String
        get() = "${formatGb(usedBytes)} / ${formatGb(totalBytes)} GB"

    val totalGbFormatted: String
        get() = formatGb(totalBytes)

    fun formatGb(bytes: Long): String {
        val gb = bytes.toDouble() / (1024.0 * 1024.0 * 1024.0)
        return String.format(Locale.US, "%.1f", gb)
    }
}

sealed class WallpaperSource {
    data class CustomFile(val file: File, val version: Int) : WallpaperSource()
    data class ResourceDrawable(val drawable: Drawable) : WallpaperSource()
    data object None : WallpaperSource()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            LaunchwinWin11App()
        }

        window.decorView.post {
            hideSystemBars()
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemBars()
        }
    }

    private fun hideSystemBars() {
        try {
            WindowCompat.setDecorFitsSystemWindows(window, false)
            val controller = WindowInsetsControllerCompat(window, window.decorView)
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } catch (_: Exception) {
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LaunchwinWin11App() {
    val context = LocalContext.current
    val density = LocalDensity.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val focusManager = LocalFocusManager.current
    val searchFocusRequester = remember { FocusRequester() }
    val allApps = remember { loadInstalledApps(context.packageManager, context.packageName) }

    val appWidgetManager = remember(context) { AppWidgetManager.getInstance(context) }
    val appWidgetHost = remember(context) { AppWidgetHost(context, APPWIDGET_HOST_ID) }

    var customWallpaperPath by remember { mutableStateOf(loadCustomWallpaperPath(context)) }
    var wallpaperVersion by remember { mutableIntStateOf(0) }
    val fallbackDrawable = remember(context) {
        loadWallpaperDrawable(context, "desktop_bg")
    }

    val activeWallpaper: WallpaperSource = remember(customWallpaperPath, wallpaperVersion, fallbackDrawable) {
        resolveWallpaperSource(customWallpaperPath, wallpaperVersion, fallbackDrawable)
    }

    var showIntroLoading by remember { mutableStateOf(true) }
    var isLockCreated by remember { mutableStateOf(isLockNumberCreated(context)) }
    var isUnlocked by remember { mutableStateOf(false) }
    var savedUserName by remember { mutableStateOf(loadSavedUserName(context)) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val systemWidgetIds = remember {
        mutableStateListOf<Int>().apply {
            addAll(loadSavedSystemWidgetIds(context))
        }
    }
    val portraitSystemWidgetOffsets = remember {
        mutableStateMapOf<Int, Pair<Float, Float>>().apply {
            putAll(loadSavedSystemWidgetPositions(context, isLandscape = false))
        }
    }
    val landscapeSystemWidgetOffsets = remember {
        mutableStateMapOf<Int, Pair<Float, Float>>().apply {
            putAll(loadSavedSystemWidgetPositions(context, isLandscape = true))
        }
    }

    var showSystemWidgetPicker by remember { mutableStateOf(false) }
    var pendingBindWidgetId by remember { mutableStateOf<Int?>(null) }
    var pendingBindProviderInfo by remember { mutableStateOf<AppWidgetProviderInfo?>(null) }

    val systemWidgetCandidates = remember(appWidgetManager, showSystemWidgetPicker) {
        loadSystemWidgetProviders(context, appWidgetManager)
    }

    val bindWidgetPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val widgetId = pendingBindWidgetId
        val info = pendingBindProviderInfo
        pendingBindWidgetId = null
        pendingBindProviderInfo = null

        if (widgetId != null && info != null) {
            if (result.resultCode == ComponentActivity.RESULT_OK) {
                if (!systemWidgetIds.contains(widgetId)) {
                    systemWidgetIds.add(widgetId)
                    saveSystemWidgetIds(context, systemWidgetIds)
                }
                if (info.configure != null) {
                    try {
                        appWidgetHost.startAppWidgetConfigureActivityForResult(
                            context as ComponentActivity,
                            widgetId,
                            0,
                            0,
                            null
                        )
                    } catch (_: Exception) {
                    }
                }
                statusMessage = "Widget sistem terpasang."
            } else {
                appWidgetHost.deleteAppWidgetId(widgetId)
                statusMessage = "Izin widget sistem dibatalkan."
            }
        }
    }

    val finalizeOrBindSystemWidget: (AppWidgetProviderInfo) -> Unit = { providerInfo ->
        val allocatedId = appWidgetHost.allocateAppWidgetId()
        val boundDirectly = try {
            appWidgetManager.bindAppWidgetIdIfAllowed(allocatedId, providerInfo.provider)
        } catch (_: Exception) {
            false
        }

        if (boundDirectly) {
            if (!systemWidgetIds.contains(allocatedId)) {
                systemWidgetIds.add(allocatedId)
                saveSystemWidgetIds(context, systemWidgetIds)
            }
            if (providerInfo.configure != null) {
                try {
                    appWidgetHost.startAppWidgetConfigureActivityForResult(
                        context as ComponentActivity,
                        allocatedId,
                        0,
                        0,
                        null
                    )
                } catch (_: Exception) {
                }
            }
            showSystemWidgetPicker = false
            statusMessage = "Widget sistem ditambahkan. Tahan tekan di desktop untuk hapus."
        } else {
            pendingBindWidgetId = allocatedId
            pendingBindProviderInfo = providerInfo
            showSystemWidgetPicker = false
            val bindIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, allocatedId)
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, providerInfo.provider)
            }
            try {
                bindWidgetPermissionLauncher.launch(bindIntent)
            } catch (_: Exception) {
                appWidgetHost.deleteAppWidgetId(allocatedId)
                pendingBindWidgetId = null
                pendingBindProviderInfo = null
                statusMessage = "Perangkat tidak mendukung bind widget ini."
            }
        }
    }

    val removeSystemWidget: (Int) -> Unit = { widgetId ->
        systemWidgetIds.remove(widgetId)
        portraitSystemWidgetOffsets.remove(widgetId)
        landscapeSystemWidgetOffsets.remove(widgetId)
        try {
            appWidgetHost.deleteAppWidgetId(widgetId)
        } catch (_: Exception) {
        }
        saveSystemWidgetIds(context, systemWidgetIds)
        saveSystemWidgetPositions(context, false, portraitSystemWidgetOffsets)
        saveSystemWidgetPositions(context, true, landscapeSystemWidgetOffsets)
        statusMessage = "Widget sistem dihapus."
    }

    val wallpaperPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedFile = importWallpaperFromUri(context, uri)
            if (savedFile != null) {
                customWallpaperPath = savedFile.absolutePath
                wallpaperVersion++
                saveCustomWallpaperPath(context, savedFile.absolutePath)
                statusMessage = "Wallpaper desktop diperbarui dari internal HP."
            } else {
                statusMessage = "Gagal memuat gambar wallpaper."
            }
        }
    }

    DisposableEffect(lifecycleOwner, appWidgetHost) {
        try {
            appWidgetHost.startListening()
        } catch (_: Exception) {
        }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) {
                try {
                    appWidgetHost.startListening()
                } catch (_: Exception) {
                }
            } else if (event == Lifecycle.Event.ON_STOP) {
                try {
                    appWidgetHost.stopListening()
                } catch (_: Exception) {
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            try {
                appWidgetHost.stopListening()
            } catch (_: Exception) {
            }
        }
    }

    if (showIntroLoading) {
        FirstEntryLoadingScreen(
            hasExistingLock = isLockCreated,
            wallpaperSource = activeWallpaper,
            onLoadingFinished = {
                showIntroLoading = false
            }
        )
        return
    }

    if (!isUnlocked) {
        NumberLockScreen(
            isLockAlreadyCreated = isLockCreated,
            initialName = savedUserName,
            savedUserName = savedUserName,
            wallpaperSource = activeWallpaper,
            onCreateLockSuccess = { name, lockNumber ->
                saveFirstLockNumber(context, name, lockNumber)
                savedUserName = name
                isLockCreated = true
                isUnlocked = true
            },
            onVerifyLockNumber = { enteredNumber ->
                verifyLockNumber(context, enteredNumber)
            },
            onUnlockSuccess = {
                isUnlocked = true
            }
        )
        return
    }

    val desktopPackages = remember {
        mutableStateListOf<String>().apply {
            addAll(loadSavedDesktopPackages(context).take(MAX_DESKTOP_APPS))
        }
    }

    val portraitOffsets = remember {
        mutableStateMapOf<String, Pair<Float, Float>>().apply {
            putAll(loadSavedPositions(context, isLandscape = false))
        }
    }

    val landscapeOffsets = remember {
        mutableStateMapOf<String, Pair<Float, Float>>().apply {
            putAll(loadSavedPositions(context, isLandscape = true))
        }
    }

    val addedWidgets = remember {
        mutableStateListOf<CustomWidgetType>().apply {
            addAll(loadSavedCustomWidgets(context))
        }
    }

    val portraitWidgetCardOffsets = remember {
        mutableStateMapOf<String, Pair<Float, Float>>().apply {
            putAll(loadSavedWidgetCardPositions(context, isLandscape = false))
        }
    }

    val landscapeWidgetCardOffsets = remember {
        mutableStateMapOf<String, Pair<Float, Float>>().apply {
            putAll(loadSavedWidgetCardPositions(context, isLandscape = true))
        }
    }

    var switchLightOn by remember { mutableStateOf(true) }
    var switchFanOn by remember { mutableStateOf(false) }
    val checkedNotes = remember { mutableStateMapOf("task1" to true, "task2" to false, "task3" to false) }

    val openApps = remember { mutableStateListOf<InstalledAppItem>() }

    var isWidgetVisible by remember { mutableStateOf(loadWidgetVisible(context)) }
    var portraitWidgetOffset by remember { mutableStateOf<Pair<Float, Float>?>(loadWidgetPosition(context, isLandscape = false)) }
    var landscapeWidgetOffset by remember { mutableStateOf<Pair<Float, Float>?>(loadWidgetPosition(context, isLandscape = true)) }

    var isExplorerOpen by remember { mutableStateOf(false) }
    var explorerOffset by remember { mutableStateOf(Pair(8f, 24f)) }
    var currentDir by remember { mutableStateOf(resolveInitialExplorerDir(context)) }
    var selectedFileName by remember { mutableStateOf<String?>(null) }
    var refreshTick by remember { mutableIntStateOf(0) }

    var isSettingsOpen by remember { mutableStateOf(false) }
    var settingsOffset by remember { mutableStateOf(Pair(8f, 22f)) }
    var selectedSettingCategory by remember { mutableStateOf("System") }
    var settingSearchQuery by remember { mutableStateOf("") }

    var draggedPackage by remember { mutableStateOf<String?>(null) }
    var draggedWidgetId by remember { mutableStateOf<String?>(null) }
    var draggedSystemWidgetId by remember { mutableStateOf<Int?>(null) }
    var isStartOpen by remember { mutableStateOf(false) }
    var compactStartList by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchFocused by remember { mutableStateOf(false) }

    var currentTime by remember { mutableStateOf(formatNow("HH:mm")) }
    var currentDate by remember { mutableStateOf(formatNow("dd/MM/yyyy")) }
    var currentFullDate by remember { mutableStateOf(formatNow("EEEE, dd/MM/yyyy")) }
    var batteryLevel by remember { mutableStateOf(readBatteryPercent(context)) }
    var storageInfo by remember { mutableStateOf(readStorageInfo()) }

    val addCustomWidgetOneByOne: (CustomWidgetType) -> Unit = { type ->
        if (!addedWidgets.contains(type)) {
            addedWidgets.add(type)
            saveCustomWidgets(context, addedWidgets)
            statusMessage = "Widget ${type.title} ditambahkan. Tahan tekan untuk menghapus."
        } else {
            statusMessage = "${type.title} sudah ada di desktop."
        }
    }

    val removeCustomWidgetByLongPress: (CustomWidgetType) -> Unit = { type ->
        addedWidgets.remove(type)
        portraitWidgetCardOffsets.remove(type.id)
        landscapeWidgetCardOffsets.remove(type.id)
        saveCustomWidgets(context, addedWidgets)
        saveWidgetCardPositions(context, false, portraitWidgetCardOffsets)
        saveWidgetCardPositions(context, true, landscapeWidgetCardOffsets)
        statusMessage = "Widget dihapus: ${type.title}"
    }

    val markAppAsOpened: (InstalledAppItem) -> Unit = { item ->
        val existingIndex = openApps.indexOfFirst { it.packageName == item.packageName }
        if (existingIndex >= 0) {
            openApps.removeAt(existingIndex)
        }
        openApps.add(item)
    }

    val removeAppFromOpened: (String) -> Unit = { pkg ->
        openApps.removeAll { it.packageName == pkg }
        if (pkg == INTERNAL_PKG_FILES) isExplorerOpen = false
        if (pkg == INTERNAL_PKG_SETTINGS) isSettingsOpen = false
    }

    val openFilesWindow: (File?) -> Unit = { targetDir ->
        if (targetDir != null && targetDir.exists() && targetDir.canRead()) {
            currentDir = targetDir
        }
        isStartOpen = false
        isSettingsOpen = false
        isExplorerOpen = true
        focusManager.clearFocus()
        markAppAsOpened(
            InstalledAppItem(
                label = "Files",
                packageName = INTERNAL_PKG_FILES,
                icon = null
            )
        )
    }

    val openSettingsWindow: (String) -> Unit = { category ->
        selectedSettingCategory = category
        isStartOpen = false
        isExplorerOpen = false
        isSettingsOpen = true
        focusManager.clearFocus()
        markAppAsOpened(
            InstalledAppItem(
                label = "Settings",
                packageName = INTERNAL_PKG_SETTINGS,
                icon = null
            )
        )
    }

    val launchExternalApp: (InstalledAppItem) -> Unit = { app ->
        isStartOpen = false
        focusManager.clearFocus()
        markAppAsOpened(app)
        launchApp(context, app.packageName)
    }

    val legacyPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        refreshTick++
        statusMessage = "Izin penyimpanan diperbarui."
    }

    val requestFilePermissions: () -> Unit = {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !Environment.isExternalStorageManager()) {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                    data = Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                try {
                    context.startActivity(intent)
                } catch (_: Exception) {
                    val fallback = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(fallback)
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                legacyPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.READ_MEDIA_IMAGES,
                        Manifest.permission.READ_MEDIA_VIDEO,
                        Manifest.permission.READ_MEDIA_AUDIO
                    )
                )
            } else {
                legacyPermissionLauncher.launch(
                    arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
                )
            }
        } catch (_: Exception) {
            statusMessage = "Buka Pengaturan > Izin aplikasi untuk mengaktifkan akses file."
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshTick++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = formatNow("HH:mm")
            currentDate = formatNow("dd/MM/yyyy")
            currentFullDate = formatNow("EEEE, dd/MM/yyyy")
            batteryLevel = readBatteryPercent(context)
            storageInfo = readStorageInfo()
            delay(15_000L)
        }
    }

    val desktopApps = remember(allApps, desktopPackages.toList()) {
        val mapByPkg = allApps.associateBy { it.packageName }
        desktopPackages.mapNotNull { mapByPkg[it] }.take(MAX_DESKTOP_APPS)
    }

    val startListRows = remember(allApps, searchQuery, compactStartList) {
        buildStartListRows(
            apps = allApps,
            query = searchQuery,
            compactMode = compactStartList
        )
    }

    val productivityTiles = remember(allApps) {
        allApps.take(6)
    }

    val exploreTiles = remember(allApps) {
        if (allApps.size >= 9) allApps.drop(6).take(3) else allApps.take(3)
    }

    val explorerEntries = remember(currentDir, isExplorerOpen, refreshTick) {
        listDirectoryEntries(currentDir)
    }

    val filteredSettingCategories = remember(settingSearchQuery) {
        if (settingSearchQuery.isBlank()) {
            SETTINGS_CATEGORIES
        } else {
            SETTINGS_CATEGORIES.filter { it.contains(settingSearchQuery.trim(), ignoreCase = true) }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0A162E),
                        Color(0xFF14366E),
                        Color(0xFF2563EB),
                        Color(0xFF38BDF8)
                    )
                )
            )
    ) {
        WallpaperCanvas(
            source = activeWallpaper,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x1E050811))
        )

        // Area Desktop Responsif
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 10.dp, end = 10.dp, top = 14.dp, bottom = 54.dp)
                .clickable(enabled = isStartOpen || isSearchFocused) {
                    isStartOpen = false
                    focusManager.clearFocus()
                }
        ) {
            val isLandscape = maxWidth > maxHeight
            val areaWidthPx = with(density) { maxWidth.toPx() }
            val areaHeightPx = with(density) { maxHeight.toPx() }
            val widgetHeightPx = with(density) { 126.dp.toPx() }
            val iconItemWidthPx = with(density) { 74.dp.toPx() }
            val iconItemHeightPx = with(density) { 82.dp.toPx() }

            val defaultWidgetPos = if (isLandscape) {
                Pair(
                    with(density) { 14.dp.toPx() },
                    with(density) { 12.dp.toPx() }
                )
            } else {
                Pair(
                    with(density) { 10.dp.toPx() },
                    (areaHeightPx - widgetHeightPx - with(density) { 12.dp.toPx() }).coerceAtLeast(0f)
                )
            }

            val activeWidgetPos = if (isLandscape) {
                landscapeWidgetOffset ?: defaultWidgetPos
            } else {
                portraitWidgetOffset ?: defaultWidgetPos
            }

            val activeOffsets = if (isLandscape) landscapeOffsets else portraitOffsets
            val activeWidgetCardOffsets = if (isLandscape) landscapeWidgetCardOffsets else portraitWidgetCardOffsets
            val activeSystemWidgetOffsets = if (isLandscape) landscapeSystemWidgetOffsets else portraitSystemWidgetOffsets

            fun defaultAppPos(index: Int): Pair<Float, Float> {
                return if (isLandscape) {
                    val colGap = with(density) { 12.dp.toPx() }
                    val rowGap = with(density) { 12.dp.toPx() }
                    val cols = ((areaWidthPx - with(density) { 16.dp.toPx() }) / (iconItemWidthPx + colGap))
                        .toInt()
                        .coerceAtLeast(4)
                    val startY = if (isWidgetVisible) {
                        activeWidgetPos.second + widgetHeightPx + with(density) { 16.dp.toPx() }
                    } else {
                        with(density) { 12.dp.toPx() }
                    }
                    val col = index % cols
                    val row = index / cols
                    val x = with(density) { 14.dp.toPx() } + col * (iconItemWidthPx + colGap)
                    val y = startY + row * (iconItemHeightPx + rowGap)
                    Pair(x, y)
                } else {
                    val colGap = with(density) { 12.dp.toPx() }
                    val rowGap = with(density) { 12.dp.toPx() }
                    val cols = ((areaWidthPx - with(density) { 16.dp.toPx() }) / (iconItemWidthPx + colGap))
                        .toInt()
                        .coerceAtLeast(3)
                    val widgetTopLimit = if (isWidgetVisible) {
                        activeWidgetPos.second - with(density) { 16.dp.toPx() }
                    } else {
                        areaHeightPx - with(density) { 16.dp.toPx() }
                    }
                    val totalRows = ((desktopApps.size.coerceAtLeast(1) - 1) / cols) + 1
                    val stackHeight = totalRows * (iconItemHeightPx + rowGap)
                    val startY = (widgetTopLimit - stackHeight).coerceAtLeast(with(density) { 12.dp.toPx() })
                    val col = index % cols
                    val row = index / cols
                    val x = with(density) { 10.dp.toPx() } + col * (iconItemWidthPx + colGap)
                    val y = startY + row * (iconItemHeightPx + rowGap)
                    Pair(x, y)
                }
            }

            fun defaultCustomWidgetPos(index: Int): Pair<Float, Float> {
                return with(density) {
                    val x = 14.dp.toPx() + ((index % 2) * 18.dp.toPx())
                    val y = 18.dp.toPx() + (index * 116.dp.toPx())
                    Pair(x, y)
                }
            }

            fun defaultSystemWidgetPos(index: Int): Pair<Float, Float> {
                return with(density) {
                    val x = 18.dp.toPx() + ((index % 2) * 14.dp.toPx())
                    val y = 32.dp.toPx() + (index * 134.dp.toPx())
                    Pair(x, y)
                }
            }

            if (statusMessage != null) {
                Text(
                    text = statusMessage.orEmpty(),
                    color = Color(0xFFFDE047),
                    fontSize = 10.sp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xBB090D16))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .zIndex(20f)
                )
            }

            if (isWidgetVisible) {
                Box(
                    modifier = Modifier
                        .width(232.dp)
                        .zIndex(12f)
                        .offset {
                            IntOffset(
                                x = activeWidgetPos.first.roundToInt(),
                                y = activeWidgetPos.second.roundToInt()
                            )
                        }
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x66111827))
                        .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(16.dp))
                        .pointerInput(isLandscape, activeWidgetPos) {
                            detectDragGestures(
                                onDragEnd = {
                                    if (isLandscape) {
                                        landscapeWidgetOffset?.let { saveWidgetPosition(context, true, it) }
                                    } else {
                                        portraitWidgetOffset?.let { saveWidgetPosition(context, false, it) }
                                    }
                                },
                                onDragCancel = {
                                    if (isLandscape) {
                                        landscapeWidgetOffset?.let { saveWidgetPosition(context, true, it) }
                                    } else {
                                        portraitWidgetOffset?.let { saveWidgetPosition(context, false, it) }
                                    }
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val current = if (isLandscape) {
                                        landscapeWidgetOffset ?: activeWidgetPos
                                    } else {
                                        portraitWidgetOffset ?: activeWidgetPos
                                    }
                                    val updated = Pair(
                                        current.first + dragAmount.x,
                                        current.second + dragAmount.y
                                    )
                                    if (isLandscape) {
                                        landscapeWidgetOffset = updated
                                    } else {
                                        portraitWidgetOffset = updated
                                    }
                                }
                            )
                        }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = currentTime,
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "🔋 ${batteryLevel}%",
                                color = Color(0xFF38BDF8),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Text(
                            text = currentFullDate,
                            color = Color(0xFFE2E8F0),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Storage",
                                color = Color(0xFFF1F5F9),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = storageInfo.formattedSummary,
                                color = Color(0xFF93C5FD),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(5.dp))

                        LinearProgressIndicator(
                            progress = { storageInfo.ratio },
                            color = Color(0xFF38BDF8),
                            trackColor = Color(0x55334155),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }

            // Widget Kartu Gaya Referensi (Bisa Digeser, Tanpa Tombol X, Tahan Tekan untuk Hapus)
            addedWidgets.forEachIndexed { idx, widgetType ->
                val cardPos = activeWidgetCardOffsets[widgetType.id] ?: defaultCustomWidgetPos(idx)
                val isDraggingCard = draggedWidgetId == widgetType.id

                Box(
                    modifier = Modifier
                        .width(226.dp)
                        .zIndex(if (isDraggingCard) 18f else 13f)
                        .offset {
                            IntOffset(
                                x = cardPos.first.roundToInt(),
                                y = cardPos.second.roundToInt()
                            )
                        }
                        .pointerInput(widgetType.id, isLandscape) {
                            detectDragGestures(
                                onDragStart = { draggedWidgetId = widgetType.id },
                                onDragEnd = {
                                    draggedWidgetId = null
                                    saveWidgetCardPositions(context, isLandscape, activeWidgetCardOffsets)
                                },
                                onDragCancel = {
                                    draggedWidgetId = null
                                    saveWidgetCardPositions(context, isLandscape, activeWidgetCardOffsets)
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val latest = activeWidgetCardOffsets[widgetType.id] ?: cardPos
                                    activeWidgetCardOffsets[widgetType.id] = Pair(
                                        latest.first + dragAmount.x,
                                        latest.second + dragAmount.y
                                    )
                                }
                            )
                        }
                        .combinedClickable(
                            onClick = {
                                if (widgetType == CustomWidgetType.SWITCHES) {
                                    switchLightOn = !switchLightOn
                                } else if (widgetType == CustomWidgetType.CHECKLIST) {
                                    val firstKey = "task2"
                                    checkedNotes[firstKey] = !(checkedNotes[firstKey] ?: false)
                                }
                            },
                            onLongClick = {
                                removeCustomWidgetByLongPress(widgetType)
                            }
                        )
                ) {
                    ReferenceStyleWidgetCard(
                        type = widgetType,
                        batteryPercent = batteryLevel,
                        switchLightOn = switchLightOn,
                        switchFanOn = switchFanOn,
                        onToggleFan = { switchFanOn = !switchFanOn },
                        checkedNotes = checkedNotes,
                        onToggleNote = { key -> checkedNotes[key] = !(checkedNotes[key] ?: false) }
                    )
                }
            }

            // Widget Sistem dari Android AppWidgetHost (Bisa Digeser, Tahan Tekan untuk Hapus)
            systemWidgetIds.forEachIndexed { idx, widgetId ->
                val providerInfo = remember(appWidgetManager, widgetId) {
                    try {
                        appWidgetManager.getAppWidgetInfo(widgetId)
                    } catch (_: Exception) {
                        null
                    }
                }
                val sysPos = activeSystemWidgetOffsets[widgetId] ?: defaultSystemWidgetPos(idx)
                val isDraggingSys = draggedSystemWidgetId == widgetId

                Box(
                    modifier = Modifier
                        .width(248.dp)
                        .height(124.dp)
                        .zIndex(if (isDraggingSys) 19f else 14f)
                        .offset {
                            IntOffset(
                                x = sysPos.first.roundToInt(),
                                y = sysPos.second.roundToInt()
                            )
                        }
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x44111827))
                        .border(1.dp, Color(0x6693C5FD), RoundedCornerShape(14.dp))
                        .pointerInput(widgetId, isLandscape) {
                            detectDragGestures(
                                onDragStart = { draggedSystemWidgetId = widgetId },
                                onDragEnd = {
                                    draggedSystemWidgetId = null
                                    saveSystemWidgetPositions(context, isLandscape, activeSystemWidgetOffsets)
                                },
                                onDragCancel = {
                                    draggedSystemWidgetId = null
                                    saveSystemWidgetPositions(context, isLandscape, activeSystemWidgetOffsets)
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val latest = activeSystemWidgetOffsets[widgetId] ?: sysPos
                                    activeSystemWidgetOffsets[widgetId] = Pair(
                                        latest.first + dragAmount.x,
                                        latest.second + dragAmount.y
                                    )
                                }
                            )
                        }
                        .combinedClickable(
                            onClick = {
                                statusMessage = "Tahan tekan widget sistem untuk menghapus."
                            },
                            onLongClick = {
                                removeSystemWidget(widgetId)
                            }
                        )
                        .padding(4.dp)
                ) {
                    if (providerInfo != null) {
                        AndroidView(
                            factory = { ctx ->
                                val hostView: AppWidgetHostView = appWidgetHost.createView(
                                    ctx,
                                    widgetId,
                                    providerInfo
                                )
                                hostView.setAppWidget(widgetId, providerInfo)
                                hostView.layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                hostView
                            },
                            update = { hostView ->
                                hostView.setAppWidget(widgetId, providerInfo)
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Text(
                                text = "Widget #$widgetId tidak tersedia",
                                color = Color(0xFFE5E7EB),
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            desktopApps.forEachIndexed { index, app ->
                val fallbackPos = defaultAppPos(index)
                val currentPos = activeOffsets[app.packageName] ?: fallbackPos
                val isDraggingThis = draggedPackage == app.packageName

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(74.dp)
                        .zIndex(if (isDraggingThis) 15f else 1f)
                        .offset {
                            IntOffset(
                                x = currentPos.first.roundToInt(),
                                y = currentPos.second.roundToInt()
                            )
                        }
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isDraggingThis) Color(0x661E3A8A) else Color.Transparent)
                        .pointerInput(app.packageName, isLandscape) {
                            detectDragGestures(
                                onDragStart = {
                                    draggedPackage = app.packageName
                                },
                                onDragEnd = {
                                    draggedPackage = null
                                    savePositions(context, isLandscape, activeOffsets)
                                },
                                onDragCancel = {
                                    draggedPackage = null
                                    savePositions(context, isLandscape, activeOffsets)
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val latest = activeOffsets[app.packageName] ?: currentPos
                                    activeOffsets[app.packageName] = Pair(
                                        latest.first + dragAmount.x,
                                        latest.second + dragAmount.y
                                    )
                                }
                            )
                        }
                        .combinedClickable(
                            onClick = {
                                launchExternalApp(app)
                            },
                            onLongClick = {
                                desktopPackages.remove(app.packageName)
                                portraitOffsets.remove(app.packageName)
                                landscapeOffsets.remove(app.packageName)
                                saveDesktopPackages(context, desktopPackages)
                                savePositions(context, false, portraitOffsets)
                                savePositions(context, true, landscapeOffsets)
                                statusMessage = "Dilepas dari desktop: ${app.label}"
                            }
                        )
                        .padding(vertical = 6.dp, horizontal = 2.dp)
                ) {
                    AppIconImage(drawable = app.icon, sizeDp = 40)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = app.label,
                        color = Color.White,
                        fontSize = 10.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Dialog Pemilih Widget Sistem Android
        if (showSystemWidgetPicker) {
            Surface(
                color = Color(0xFCF8FAFC),
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 28.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .zIndex(45f)
                    .fillMaxWidth(0.92f)
                    .fillMaxHeight(0.76f)
                    .border(1.dp, Color(0xFF93C5FD), RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFEAF0F8))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "Pilih Widget Sistem (${systemWidgetCandidates.size})",
                            color = Color(0xFF111827),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFFEE2E2))
                                .clickable { showSystemWidgetPicker = false }
                        ) {
                            Text(text = "✕", color = Color(0xFFB91C1C), fontSize = 11.sp)
                        }
                    }

                    if (systemWidgetCandidates.isEmpty()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "Tidak ada widget sistem/aplikasi yang tersedia pada perangkat ini.",
                                color = Color(0xFF4B5563),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(systemWidgetCandidates) { candidate ->
                                val appIcon = remember(candidate.providerInfo) {
                                    try {
                                        candidate.providerInfo.loadIcon(context, 0)
                                    } catch (_: Exception) {
                                        null
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White)
                                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                                        .clickable { finalizeOrBindSystemWidget(candidate.providerInfo) }
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        AppIconImage(drawable = appIcon, sizeDp = 30)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = candidate.title,
                                                color = Color(0xFF111827),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = candidate.providerInfo.provider.packageName,
                                                color = Color(0xFF6B7280),
                                                fontSize = 9.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFF2563EB))
                                            .padding(horizontal = 8.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = "Pasang",
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Jendela Settings Windows 11 Style
        if (isSettingsOpen) {
            val initials = savedUserName
                .trim()
                .split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .joinToString(" ") { it.first().uppercaseChar().toString() }
                .ifBlank { "LW" }

            Surface(
                color = Color(0xFCF4F7FC),
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 24.dp,
                modifier = Modifier
                    .zIndex(38f)
                    .offset {
                        IntOffset(
                            x = settingsOffset.first.roundToInt(),
                            y = settingsOffset.second.roundToInt()
                        )
                    }
                    .fillMaxWidth(0.96f)
                    .fillMaxHeight(0.84f)
                    .border(1.dp, Color(0xFFD0D7DE), RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFEAF0F8))
                            .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    settingsOffset = Pair(
                                        settingsOffset.first + dragAmount.x,
                                        settingsOffset.second + dragAmount.y
                                    )
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "←", color = Color(0xFF1F2937), fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Settings",
                                color = Color(0xFF111827),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .clickable {
                                        settingsOffset = Pair(8f, 22f)
                                        statusMessage = "Posisi jendela Settings direset."
                                    }
                            ) {
                                Text(text = "□", color = Color(0xFF374151), fontSize = 11.sp)
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Color(0xFFFEE2E2))
                                    .clickable {
                                        isSettingsOpen = false
                                        removeAppFromOpened(INTERNAL_PKG_SETTINGS)
                                    }
                            ) {
                                Text(text = "✕", color = Color(0xFFB91C1C), fontSize = 11.sp)
                            }
                        }
                    }

                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .width(128.dp)
                                .fillMaxHeight()
                                .background(Color(0xFFEFF3F9))
                                .padding(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF1D4ED8))
                                ) {
                                    Text(
                                        text = initials,
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = savedUserName.ifBlank { "Arianto" },
                                    color = Color(0xFF111827),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            BasicTextField(
                                value = settingSearchQuery,
                                onValueChange = { settingSearchQuery = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = Color(0xFF111827),
                                    fontSize = 10.sp
                                ),
                                cursorBrush = SolidColor(Color(0xFF2563EB)),
                                decorationBox = { innerTextField ->
                                    Box(
                                        contentAlignment = Alignment.CenterStart,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(34.dp)
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(Color.White)
                                            .border(1.dp, Color(0xFFD1D5DB), RoundedCornerShape(7.dp))
                                            .padding(horizontal = 8.dp)
                                    ) {
                                        if (settingSearchQuery.isEmpty()) {
                                            Text(
                                                text = "Find a setting",
                                                color = Color(0xFF6B7280),
                                                fontSize = 10.sp,
                                                maxLines = 1
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                items(filteredSettingCategories) { category ->
                                    val isSelected = selectedSettingCategory == category
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                if (isSelected) Color(0xFFDCEAFE) else Color.Transparent
                                            )
                                            .clickable { selectedSettingCategory = category }
                                            .padding(horizontal = 6.dp, vertical = 6.dp)
                                    ) {
                                        if (isSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .width(3.dp)
                                                    .height(14.dp)
                                                    .clip(RoundedCornerShape(2.dp))
                                                    .background(Color(0xFF2563EB))
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                        }
                                        Text(
                                            text = "${settingIconFor(category)} $category",
                                            color = if (isSelected) Color(0xFF1E3A8A) else Color(0xFF1F2937),
                                            fontSize = 10.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(Color(0xFFF9FAFB))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "... > $selectedSettingCategory (${storageInfo.totalGbFormatted} GB)",
                                color = Color(0xFF111827),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White)
                                    .border(
                                        width = if (selectedSettingCategory == "Personalization") 1.2.dp else 1.dp,
                                        color = if (selectedSettingCategory == "Personalization") Color(0xFF2563EB) else Color(0xFFE5E7EB),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "🖼️ Wallpaper",
                                            color = Color(0xFF111827),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = if (customWallpaperPath != null) "Gambar internal HP aktif" else "Bawaan desktop_bg",
                                            color = Color(0xFF6B7280),
                                            fontSize = 9.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (customWallpaperPath != null) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(Color(0xFFF3F4F6))
                                                    .border(1.dp, Color(0xFFD1D5DB), RoundedCornerShape(6.dp))
                                                    .clickable {
                                                        resetCustomWallpaper(context, customWallpaperPath)
                                                        customWallpaperPath = null
                                                        wallpaperVersion++
                                                        statusMessage = "Wallpaper dikembalikan ke bawaan."
                                                    }
                                                    .padding(horizontal = 7.dp, vertical = 5.dp)
                                            ) {
                                                Text(
                                                    text = "Reset",
                                                    color = Color(0xFF374151),
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color(0xFF2563EB))
                                                .clickable {
                                                    wallpaperPickerLauncher.launch("image/*")
                                                }
                                                .padding(horizontal = 8.dp, vertical = 5.dp)
                                        ) {
                                            Text(
                                                text = "Pilih Gambar",
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White)
                                    .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Widget Desktop",
                                        color = Color(0xFF111827),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Jam, baterai & storage",
                                        color = Color(0xFF6B7280),
                                        fontSize = 9.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Switch(
                                    checked = isWidgetVisible,
                                    onCheckedChange = { checked ->
                                        isWidgetVisible = checked
                                        saveWidgetVisible(context, checked)
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = Color(0xFF2563EB),
                                        uncheckedThumbColor = Color.White,
                                        uncheckedTrackColor = Color(0xFF9CA3AF)
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Widget Sistem & Kartu",
                                    color = Color(0xFF111827),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFF1D4ED8))
                                        .clickable { showSystemWidgetPicker = true }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "+ Widget Sistem (${systemWidgetIds.size})",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                items(CustomWidgetType.entries) { wType ->
                                    val isAlreadyAdded = addedWidgets.contains(wType)
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.White)
                                            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(8.dp))
                                            .padding(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = wType.title,
                                                color = Color(0xFF111827),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = wType.subtitle,
                                                color = Color(0xFF6B7280),
                                                fontSize = 9.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    if (isAlreadyAdded) Color(0xFFE5E7EB) else Color(0xFF2563EB)
                                                )
                                                .clickable {
                                                    addCustomWidgetOneByOne(wType)
                                                }
                                                .padding(horizontal = 9.dp, vertical = 5.dp)
                                        ) {
                                            Text(
                                                text = if (isAlreadyAdded) "Terpasang" else "+ Tambah",
                                                color = if (isAlreadyAdded) Color(0xFF4B5563) else Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                item {
                                    StorageCategoryRow(
                                        icon = "💻",
                                        title = "System & reserved",
                                        subtitle = "System files help run properly",
                                        valueText = "${storageInfo.formatGb((storageInfo.totalBytes * 0.14f).toLong())} GB",
                                        progress = 0.28f
                                    )
                                }
                                item {
                                    StorageCategoryRow(
                                        icon = "📁",
                                        title = "Storage used",
                                        subtitle = "Internal storage allocation",
                                        valueText = storageInfo.formattedSummary,
                                        progress = storageInfo.ratio
                                    )
                                }
                                item {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.White)
                                            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(8.dp))
                                            .clickable { requestFilePermissions() }
                                            .padding(10.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "🔓 Minta Izin File",
                                                color = Color(0xFF111827),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "Akses file untuk Explorer",
                                                color = Color(0xFF6B7280),
                                                fontSize = 9.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = "Buka >",
                                            color = Color(0xFF2563EB),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                item {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.White)
                                            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(8.dp))
                                            .clickable {
                                                desktopPackages.clear()
                                                portraitOffsets.clear()
                                                landscapeOffsets.clear()
                                                addedWidgets.clear()
                                                portraitWidgetCardOffsets.clear()
                                                landscapeWidgetCardOffsets.clear()
                                                systemWidgetIds.toList().forEach { id ->
                                                    try {
                                                        appWidgetHost.deleteAppWidgetId(id)
                                                    } catch (_: Exception) {
                                                    }
                                                }
                                                systemWidgetIds.clear()
                                                portraitSystemWidgetOffsets.clear()
                                                landscapeSystemWidgetOffsets.clear()
                                                portraitWidgetOffset = null
                                                landscapeWidgetOffset = null
                                                clearDesktopAppsState(context)
                                                saveCustomWidgets(context, addedWidgets)
                                                saveWidgetCardPositions(context, false, portraitWidgetCardOffsets)
                                                saveWidgetCardPositions(context, true, landscapeWidgetCardOffsets)
                                                saveSystemWidgetIds(context, systemWidgetIds)
                                                saveSystemWidgetPositions(context, false, portraitSystemWidgetOffsets)
                                                saveSystemWidgetPositions(context, true, landscapeSystemWidgetOffsets)
                                                statusMessage = "Desktop dibersihkan & tata letak direset."
                                            }
                                            .padding(10.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "🧹 Bersihkan Desktop",
                                                color = Color(0xFF111827),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "Hapus semua ikon & widget di desktop",
                                                color = Color(0xFF6B7280),
                                                fontSize = 9.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = "Bersihkan",
                                            color = Color(0xFF2563EB),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Jendela File Explorer Tema Terang ala Settings Windows 11
        if (isExplorerOpen) {
            Surface(
                color = Color(0xFCF4F7FC),
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 24.dp,
                modifier = Modifier
                    .zIndex(35f)
                    .offset {
                        IntOffset(
                            x = explorerOffset.first.roundToInt(),
                            y = explorerOffset.second.roundToInt()
                        )
                    }
                    .fillMaxWidth(0.96f)
                    .fillMaxHeight(0.84f)
                    .border(1.dp, Color(0xFFD0D7DE), RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFEAF0F8))
                            .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    explorerOffset = Pair(
                                        explorerOffset.first + dragAmount.x,
                                        explorerOffset.second + dragAmount.y
                                    )
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = "📁", fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = currentDir.name.ifBlank { "File Explorer" },
                                color = Color(0xFF111827),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Color(0xFFDCEAFE))
                                    .clickable {
                                        currentDir.parentFile?.let { parent ->
                                            if (parent.canRead()) {
                                                currentDir = parent
                                                selectedFileName = null
                                            }
                                        }
                                    }
                            ) {
                                Text(text = "↑", color = Color(0xFF1E3A8A), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Color(0xFFFEE2E2))
                                    .clickable {
                                        isExplorerOpen = false
                                        removeAppFromOpened(INTERNAL_PKG_FILES)
                                    }
                            ) {
                                Text(text = "✕", color = Color(0xFFB91C1C), fontSize = 11.sp)
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF1F5F9))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "🏠 > ${currentDir.absolutePath}",
                            color = Color(0xFF1F2937),
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFEFF3F9))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.White)
                                    .border(1.dp, Color(0xFFD1D5DB), RoundedCornerShape(6.dp))
                                    .clickable {
                                        refreshTick++
                                        statusMessage = "Folder diperbarui."
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "↻ Refresh",
                                    color = Color(0xFF111827),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF2563EB))
                                    .clickable { requestFilePermissions() }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "🔓 Minta Izin File",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Text(
                            text = if (currentDir.canRead()) "Readable" else "Terbatas",
                            color = if (currentDir.canRead()) Color(0xFF1D4ED8) else Color(0xFFDC2626),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    HorizontalDivider(color = Color(0xFFE2E8F0))

                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .width(114.dp)
                                .fillMaxHeight()
                                .background(Color(0xFFEFF3F9))
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "Pinned",
                                color = Color(0xFF4B5563),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            ExplorerNavItem(label = "🏠 Home") {
                                currentDir = resolveInitialExplorerDir(context)
                            }
                            ExplorerNavItem(label = "⬇️ Download") {
                                val dl = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                                if (dl != null && dl.exists() && dl.canRead()) currentDir = dl
                            }
                            ExplorerNavItem(label = "📄 Documents") {
                                val doc = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
                                if (doc != null && doc.exists() && doc.canRead()) currentDir = doc
                            }
                            ExplorerNavItem(label = "🖼️ Pictures") {
                                val pic = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                                if (pic != null && pic.exists() && pic.canRead()) currentDir = pic
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Drives",
                                color = Color(0xFF4B5563),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            ExplorerNavItem(label = "💾 Storage (C:)") {
                                @Suppress("DEPRECATION")
                                val ext = Environment.getExternalStorageDirectory()
                                if (ext != null && ext.canRead()) currentDir = ext
                            }
                        }

                        if (explorerEntries.isEmpty()) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(Color(0xFFF9FAFB))
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = "Folder kosong atau akses penyimpanan terbatas.",
                                    color = Color(0xFF4B5563),
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { requestFilePermissions() },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF2563EB),
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text(
                                        text = "Minta Izin File",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(3),
                                contentPadding = PaddingValues(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(Color(0xFFF9FAFB))
                            ) {
                                items(explorerEntries, key = { it.absolutePath }) { entry ->
                                    val isSelected = selectedFileName == entry.name
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (isSelected) Color(0xFFDBEAFE)
                                                else Color.White
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) Color(0xFF2563EB) else Color(0xFFE5E7EB),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .clickable {
                                                selectedFileName = entry.name
                                                if (entry.isDirectory) {
                                                    if (entry.canRead()) {
                                                        currentDir = entry
                                                    } else {
                                                        statusMessage = "Tidak ada akses baca ke ${entry.name}"
                                                    }
                                                } else {
                                                    openFileWithExternalApp(context, entry) { msg ->
                                                        statusMessage = msg
                                                    }
                                                }
                                            }
                                            .padding(6.dp)
                                    ) {
                                        Text(
                                            text = if (entry.isDirectory) "📁" else fileEmojiFor(entry.name),
                                            fontSize = 24.sp
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = entry.name,
                                            color = Color(0xFF111827),
                                            fontSize = 10.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFEAF0F8))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${explorerEntries.size} items",
                            color = Color(0xFF374151),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = selectedFileName ?: storageInfo.formattedSummary,
                            color = Color(0xFF1D4ED8),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Start Menu Sejajar Posisi Tengah Taskbar
        if (isStartOpen) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 44.dp)
                    .fillMaxWidth(0.95f)
                    .fillMaxHeight(0.76f)
                    .background(Color(0xF51D2229))
                    .border(width = 1.dp, color = Color(0xFF343B46))
                    .zIndex(30f)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .width(38.dp)
                        .fillMaxHeight()
                        .background(Color(0xCC161A20))
                        .padding(vertical = 8.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .clickable { compactStartList = !compactStartList }
                    ) {
                        Text(
                            text = "☰",
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { openSettingsWindow("Accounts") }
                        ) {
                            Text(
                                text = "👤",
                                color = Color(0xFFE5E7EB),
                                fontSize = 14.sp
                            )
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { openFilesWindow(null) }
                        ) {
                            Text(
                                text = "📁",
                                color = Color(0xFFE5E7EB),
                                fontSize = 14.sp
                            )
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .clickable {
                                    val pic = Environment.getExternalStoragePublicDirectory(
                                        Environment.DIRECTORY_PICTURES
                                    )
                                    openFilesWindow(pic)
                                }
                        ) {
                            Text(
                                text = "🖼️",
                                color = Color(0xFFE5E7EB),
                                fontSize = 14.sp
                            )
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { openSettingsWindow("System") }
                        ) {
                            Text(
                                text = "⚙️",
                                color = Color(0xFFE5E7EB),
                                fontSize = 14.sp
                            )
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .clickable {
                                    isStartOpen = false
                                    isSettingsOpen = false
                                    isExplorerOpen = false
                                    focusManager.clearFocus()
                                    isUnlocked = false
                                }
                        ) {
                            Canvas(modifier = Modifier.size(16.dp)) {
                                val stroke = 1.8.dp.toPx()
                                val pad = 2.dp.toPx()
                                drawArc(
                                    color = Color(0xFFF3F4F6),
                                    startAngle = -55f,
                                    sweepAngle = 290f,
                                    useCenter = false,
                                    topLeft = Offset(pad, pad),
                                    size = Size(size.width - pad * 2f, size.height - pad * 2f),
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                                drawLine(
                                    color = Color(0xFFF3F4F6),
                                    start = Offset(size.width * 0.5f, 1.dp.toPx()),
                                    end = Offset(size.width * 0.5f, size.height * 0.52f),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier
                        .width(126.dp)
                        .fillMaxHeight()
                ) {
                    items(startListRows) { row ->
                        when (row) {
                            is StartListRow.SectionHeader -> {
                                Text(
                                    text = row.title,
                                    color = Color(0xFF9CA3AF),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(top = 6.dp, bottom = 3.dp, start = 2.dp)
                                )
                            }

                            is StartListRow.AppRow -> {
                                val app = row.app
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(3.dp))
                                        .combinedClickable(
                                            onClick = { launchExternalApp(app) },
                                            onLongClick = {
                                                if (!desktopPackages.contains(app.packageName) &&
                                                    desktopPackages.size < MAX_DESKTOP_APPS
                                                ) {
                                                    desktopPackages.add(app.packageName)
                                                    saveDesktopPackages(context, desktopPackages)
                                                    statusMessage = "Disematkan ke desktop: ${app.label}"
                                                }
                                            }
                                        )
                                        .padding(horizontal = 2.dp, vertical = 4.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .background(Color(0xFF1F4E78))
                                    ) {
                                        AppIconImage(drawable = app.icon, sizeDp = 18)
                                    }
                                    Spacer(modifier = Modifier.width(7.dp))
                                    Text(
                                        text = app.label,
                                        color = Color(0xFFF3F4F6),
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(start = 4.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    item {
                        Text(
                            text = "Productivity",
                            color = Color(0xFFE5E7EB),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )

                        val tilePalette = listOf(
                            Color(0xFF0F6CBD),
                            Color(0xFF185ABD),
                            Color(0xFF107C41),
                            Color(0xFF0078D4),
                            Color(0xFFC43E1C),
                            Color(0xFF038387)
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            productivityTiles.chunked(3).forEachIndexed { rowIdx, rowApps ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    rowApps.forEachIndexed { colIdx, app ->
                                        val color = tilePalette[(rowIdx * 3 + colIdx) % tilePalette.size]
                                        StartSquareTile(
                                            app = app,
                                            tileColor = color,
                                            onClick = { launchExternalApp(app) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(58.dp)
                                        )
                                    }
                                    repeat(3 - rowApps.size) {
                                        Spacer(modifier = Modifier.weight(1f).height(58.dp))
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Explore",
                            color = Color(0xFFE5E7EB),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )

                        val exploreColors = listOf(
                            Color(0xFF0078D7),
                            Color(0xFF1DB954),
                            Color(0xFF1E293B)
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                exploreTiles.take(2).forEachIndexed { idx, app ->
                                    StartSquareTile(
                                        app = app,
                                        tileColor = exploreColors[idx % exploreColors.size],
                                        onClick = { launchExternalApp(app) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(58.dp)
                                    )
                                }
                                if (exploreTiles.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f).height(58.dp))
                                }
                            }

                            if (exploreTiles.size >= 3) {
                                val thirdApp = exploreTiles[2]
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(58.dp)
                                        .background(exploreColors[2])
                                        .border(1.dp, Color(0x22FFFFFF))
                                        .clickable { launchExternalApp(thirdApp) }
                                        .padding(6.dp)
                                ) {
                                    AppIconImage(drawable = thirdApp.icon, sizeDp = 24)
                                    Text(
                                        text = thirdApp.label,
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.align(Alignment.BottomStart)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Taskbar Bawah (Ikon Utama di Tengah + Baterai, Jam, Tanggal, Notif di Kanan)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(44.dp)
                .background(Color(0xF8F2ECE8))
                .border(width = 0.5.dp, color = Color(0xFFD6CFC9))
                .zIndex(40f)
                .padding(horizontal = 6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 225.dp)
                    .horizontalScroll(rememberScrollState())
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (isStartOpen) Color(0xFFDBEAFE) else Color.Transparent)
                        .clickable { isStartOpen = !isStartOpen }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Box(modifier = Modifier.size(6.dp).background(Color(0xFF0078D4), RoundedCornerShape(1.dp)))
                            Box(modifier = Modifier.size(6.dp).background(Color(0xFF0078D4), RoundedCornerShape(1.dp)))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Box(modifier = Modifier.size(6.dp).background(Color(0xFF0078D4), RoundedCornerShape(1.dp)))
                            Box(modifier = Modifier.size(6.dp).background(Color(0xFF0078D4), RoundedCornerShape(1.dp)))
                        }
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (isSearchFocused || searchQuery.isNotEmpty()) Color(0xFFE0F2FE) else Color.Transparent)
                        .clickable {
                            isStartOpen = true
                            searchFocusRequester.requestFocus()
                        }
                ) {
                    Canvas(modifier = Modifier.size(14.dp)) {
                        val r = size.minDimension * 0.34f
                        val c = Offset(size.width * 0.44f, size.height * 0.44f)
                        drawCircle(
                            color = Color(0xFF1F2937),
                            radius = r,
                            center = c,
                            style = Stroke(width = 1.6.dp.toPx())
                        )
                        drawLine(
                            color = Color(0xFF1F2937),
                            start = Offset(c.x + r * 0.72f, c.y + r * 0.72f),
                            end = Offset(size.width * 0.84f, size.height * 0.84f),
                            strokeWidth = 1.6.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .clickable {
                            isWidgetVisible = !isWidgetVisible
                            saveWidgetVisible(context, isWidgetVisible)
                        }
                ) {
                    Canvas(modifier = Modifier.size(14.dp)) {
                        val s = 1.4.dp.toPx()
                        drawRoundRect(
                            color = Color(0xFF1F2937),
                            topLeft = Offset(1.dp.toPx(), 2.dp.toPx()),
                            size = Size(size.width * 0.48f, size.height * 0.58f),
                            cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
                            style = Stroke(width = s)
                        )
                        drawRoundRect(
                            color = Color(0xFF2563EB),
                            topLeft = Offset(size.width * 0.42f, size.height * 0.36f),
                            size = Size(size.width * 0.48f, size.height * 0.50f),
                            cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
                            style = Stroke(width = s)
                        )
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (isExplorerOpen) Color(0xFFDBEAFE) else Color.Transparent)
                        .clickable { openFilesWindow(null) }
                ) {
                    Text(
                        text = "📁",
                        fontSize = 14.sp
                    )
                }

                openApps.forEach { opened ->
                    val isActiveWindow = (opened.packageName == INTERNAL_PKG_FILES && isExplorerOpen) ||
                        (opened.packageName == INTERNAL_PKG_SETTINGS && isSettingsOpen)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(if (isActiveWindow) Color(0xFFDBEAFE) else Color(0xFFE7E2DC))
                            .border(
                                width = if (isActiveWindow) 1.dp else 0.5.dp,
                                color = if (isActiveWindow) Color(0xFF2563EB) else Color(0xFFD1C9C2),
                                shape = RoundedCornerShape(5.dp)
                            )
                            .combinedClickable(
                                onClick = {
                                    when (opened.packageName) {
                                        INTERNAL_PKG_FILES -> openFilesWindow(null)
                                        INTERNAL_PKG_SETTINGS -> openSettingsWindow(selectedSettingCategory)
                                        else -> launchApp(context, opened.packageName)
                                    }
                                },
                                onLongClick = {
                                    removeAppFromOpened(opened.packageName)
                                    statusMessage = "Ditutup dari taskbar: ${opened.label}"
                                }
                            )
                    ) {
                        if (opened.icon != null) {
                            AppIconImage(drawable = opened.icon, sizeDp = 18)
                        } else {
                            Text(
                                text = if (opened.packageName == INTERNAL_PKG_FILES) "📁" else "⚙️",
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (isSettingsOpen) Color(0xFFDBEAFE) else Color.Transparent)
                        .clickable { openSettingsWindow("System") }
                ) {
                    Text(
                        text = "⚙️",
                        fontSize = 14.sp
                    )
                }

                if (isSearchFocused || searchQuery.isNotEmpty()) {
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { typed ->
                            searchQuery = typed
                            if (typed.isNotEmpty() && !isStartOpen) {
                                isStartOpen = true
                            }
                        },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = Color(0xFF111827),
                            fontSize = 10.sp
                        ),
                        cursorBrush = SolidColor(Color(0xFF2563EB)),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                isStartOpen = true
                                focusManager.clearFocus()
                            }
                        ),
                        decorationBox = { innerTextField ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .width(88.dp)
                                    .height(26.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.White)
                                    .border(1.dp, Color(0xFF2563EB), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 5.dp)
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Search...",
                                            color = Color(0xFF6B7280),
                                            fontSize = 9.sp,
                                            maxLines = 1
                                        )
                                    }
                                    innerTextField()
                                }
                                Text(
                                    text = "✕",
                                    color = Color(0xFF6B7280),
                                    fontSize = 9.sp,
                                    modifier = Modifier.clickable {
                                        searchQuery = ""
                                        focusManager.clearFocus()
                                    }
                                )
                            }
                        },
                        modifier = Modifier
                            .focusRequester(searchFocusRequester)
                            .onFocusChanged { state ->
                                isSearchFocused = state.isFocused
                                if (state.isFocused) {
                                    isStartOpen = true
                                }
                            }
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(1.dp)
                            .alpha(0f)
                            .focusRequester(searchFocusRequester)
                            .onFocusChanged { state ->
                                isSearchFocused = state.isFocused
                            }
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { openSettingsWindow("System") }
                    .padding(horizontal = 3.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "⌃",
                    color = Color(0xFF1F2937),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Canvas(modifier = Modifier.size(width = 16.dp, height = 10.dp)) {
                        val stroke = 1.1.dp.toPx()
                        val bodyW = size.width - 2.5.dp.toPx()
                        drawRoundRect(
                            color = Color(0xFF1F2937),
                            topLeft = Offset(0f, 0.5.dp.toPx()),
                            size = Size(bodyW, size.height - 1.dp.toPx()),
                            cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
                            style = Stroke(width = stroke)
                        )
                        drawRect(
                            color = Color(0xFF1F2937),
                            topLeft = Offset(bodyW + 0.5.dp.toPx(), size.height * 0.30f),
                            size = Size(1.8.dp.toPx(), size.height * 0.40f)
                        )
                        val fillRatio = (batteryLevel / 100f).coerceIn(0.08f, 1f)
                        val fillColor = when {
                            batteryLevel <= 20 -> Color(0xFFDC2626)
                            batteryLevel <= 50 -> Color(0xFFD97706)
                            else -> Color(0xFF16A34A)
                        }
                        drawRect(
                            color = fillColor,
                            topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
                            size = Size((bodyW - 4.dp.toPx()) * fillRatio, size.height - 4.dp.toPx())
                        )
                    }
                    Text(
                        text = "$batteryLevel%",
                        color = Color(0xFF111827),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = currentTime,
                        color = Color(0xFF111827),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 10.5.sp
                    )
                    Text(
                        text = currentDate,
                        color = Color(0xFF111827),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Normal,
                        lineHeight = 10.sp
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1D63B8))
                ) {
                    Text(
                        text = "1",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 9.sp
                    )
                }
            }
        }
    }
}

private fun loadSystemWidgetProviders(
    context: Context,
    appWidgetManager: AppWidgetManager
): List<SystemWidgetCandidate> {
    return try {
        val providers = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            appWidgetManager.installedProvidersForPackage(null, null)
        } else {
            @Suppress("DEPRECATION")
            appWidgetManager.installedProviders
        }
        providers.orEmpty()
            .map { info ->
                val label = try {
                    info.loadLabel(context.packageManager)?.toString()?.trim()
                } catch (_: Exception) {
                    null
                }
                SystemWidgetCandidate(
                    title = if (!label.isNullOrBlank()) label else info.provider.shortClassName,
                    providerInfo = info
                )
            }
            .sortedBy { it.title.lowercase(Locale.getDefault()) }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun loadSavedSystemWidgetIds(context: Context): List<Int> {
    return try {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_SYSTEM_WIDGET_IDS, "")
            .orEmpty()
        if (raw.isBlank()) emptyList()
        else raw.split(",").mapNotNull { it.trim().toIntOrNull() }.distinct()
    } catch (_: Exception) {
        emptyList()
    }
}

private fun saveSystemWidgetIds(context: Context, ids: List<Int>) {
    try {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SYSTEM_WIDGET_IDS, ids.distinct().joinToString(","))
            .apply()
    } catch (_: Exception) {
    }
}

private fun loadSavedSystemWidgetPositions(
    context: Context,
    isLandscape: Boolean
): Map<Int, Pair<Float, Float>> {
    return try {
        val key = if (isLandscape) KEY_SYSTEM_WIDGET_POS_LANDSCAPE else KEY_SYSTEM_WIDGET_POS_PORTRAIT
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(key, "")
            .orEmpty()
        if (raw.isBlank()) return emptyMap()
        raw.split(";").mapNotNull { entry ->
            val parts = entry.split("|")
            if (parts.size != 3) return@mapNotNull null
            val id = parts[0].trim().toIntOrNull() ?: return@mapNotNull null
            val x = parts[1].toFloatOrNull() ?: return@mapNotNull null
            val y = parts[2].toFloatOrNull() ?: return@mapNotNull null
            id to Pair(x, y)
        }.toMap()
    } catch (_: Exception) {
        emptyMap()
    }
}

private fun saveSystemWidgetPositions(
    context: Context,
    isLandscape: Boolean,
    positions: Map<Int, Pair<Float, Float>>
) {
    try {
        val key = if (isLandscape) KEY_SYSTEM_WIDGET_POS_LANDSCAPE else KEY_SYSTEM_WIDGET_POS_PORTRAIT
        val serialized = positions.entries.joinToString(";") { (id, xy) ->
            "$id|${xy.first}|${xy.second}"
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(key, serialized)
            .apply()
    } catch (_: Exception) {
    }
}

@Composable
private fun ReferenceStyleWidgetCard(
    type: CustomWidgetType,
    batteryPercent: Int,
    switchLightOn: Boolean,
    switchFanOn: Boolean,
    onToggleFan: () -> Unit,
    checkedNotes: Map<String, Boolean>,
    onToggleNote: (String) -> Unit
) {
    when (type) {
        CustomWidgetType.WEATHER -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xDC1B241E))
                    .border(1.dp, Color(0x44A7F3D0), RoundedCornerShape(18.dp))
                    .padding(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Weather",
                        color = Color(0xFFA7F3D0),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "☀ 29°",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Lumajang • Partly Cloudy",
                    color = Color(0xFFE5E7EB),
                    fontSize = 10.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Wind 11 km/h   Humidity 68%",
                    color = Color(0xFF9CA3AF),
                    fontSize = 9.sp
                )
            }
        }

        CustomWidgetType.STOCKS -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xDC14171A))
                    .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(18.dp))
                    .padding(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Stocks",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "BAT $batteryPercent%",
                        color = Color(0xFF38BDF8),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "NASDAQ", color = Color(0xFFE5E7EB), fontSize = 10.sp)
                    Text(text = "+1.42%", color = Color(0xFF4ADE80), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "AUD/USD", color = Color(0xFFE5E7EB), fontSize = 10.sp)
                    Text(text = "+0.38%", color = Color(0xFF4ADE80), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        CustomWidgetType.WORKOUT -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xE6E7F5EC))
                    .border(1.dp, Color(0xFFBBF7D0), RoundedCornerShape(18.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = "Workout",
                    color = Color(0xFF14532D),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(text = "866", color = Color(0xFF111827), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Calories", color = Color(0xFF4B5563), fontSize = 9.sp)
                    }
                    Column {
                        Text(text = "4,526", color = Color(0xFF111827), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Steps", color = Color(0xFF4B5563), fontSize = 9.sp)
                    }
                    Column {
                        Text(text = "4.6 km", color = Color(0xFF111827), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Distance", color = Color(0xFF4B5563), fontSize = 9.sp)
                    }
                }
            }
        }

        CustomWidgetType.SWITCHES -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xE6FEF3C7))
                    .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(18.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = "Switches",
                    color = Color(0xFF78350F),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Desk Lamp: ${if (switchLightOn) "On" else "Off"}",
                        color = Color(0xFF1F2937),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (switchLightOn) "● ON" else "○ OFF",
                        color = if (switchLightOn) Color(0xFF15803D) else Color(0xFF6B7280),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleFan() }
                ) {
                    Text(
                        text = "Cooler Fan: ${if (switchFanOn) "On" else "Off"}",
                        color = Color(0xFF1F2937),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (switchFanOn) "● ON" else "○ OFF",
                        color = if (switchFanOn) Color(0xFF15803D) else Color(0xFF6B7280),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        CustomWidgetType.CHECKLIST -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xE61E2433))
                    .border(1.dp, Color(0x5593C5FD), RoundedCornerShape(18.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = "Checklist",
                    color = Color(0xFF93C5FD),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                val items = listOf(
                    "task1" to "Cek VPS & RDP",
                    "task2" to "Update katalog produk",
                    "task3" to "Backup file proyek"
                )
                items.forEach { (key, label) ->
                    val done = checkedNotes[key] ?: false
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleNote(key) }
                            .padding(vertical = 2.dp)
                    ) {
                        Text(
                            text = if (done) "☑" else "☐",
                            color = if (done) Color(0xFF4ADE80) else Color(0xFFE5E7EB),
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = label,
                            color = if (done) Color(0xFF9CA3AF) else Color.White,
                            fontSize = 10.sp,
                            textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None
                        )
                    }
                }
            }
        }
    }
}

private fun loadSavedCustomWidgets(context: Context): List<CustomWidgetType> {
    return try {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ADDED_WIDGETS, "")
            .orEmpty()
        if (raw.isBlank()) return emptyList()
        raw.split(",").mapNotNull { id ->
            CustomWidgetType.entries.firstOrNull { it.id == id.trim() }
        }.distinct()
    } catch (_: Exception) {
        emptyList()
    }
}

private fun saveCustomWidgets(context: Context, widgets: List<CustomWidgetType>) {
    try {
        val serialized = widgets.distinct().joinToString(",") { it.id }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ADDED_WIDGETS, serialized)
            .apply()
    } catch (_: Exception) {
    }
}

private fun loadSavedWidgetCardPositions(
    context: Context,
    isLandscape: Boolean
): Map<String, Pair<Float, Float>> {
    return try {
        val key = if (isLandscape) KEY_WIDGET_CARD_POS_LANDSCAPE else KEY_WIDGET_CARD_POS_PORTRAIT
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(key, "")
            .orEmpty()
        if (raw.isBlank()) return emptyMap()
        raw.split(";").mapNotNull { entry ->
            val parts = entry.split("|")
            if (parts.size != 3) return@mapNotNull null
            val id = parts[0].trim()
            val x = parts[1].toFloatOrNull() ?: return@mapNotNull null
            val y = parts[2].toFloatOrNull() ?: return@mapNotNull null
            id to Pair(x, y)
        }.toMap()
    } catch (_: Exception) {
        emptyMap()
    }
}

private fun saveWidgetCardPositions(
    context: Context,
    isLandscape: Boolean,
    positions: Map<String, Pair<Float, Float>>
) {
    try {
        val key = if (isLandscape) KEY_WIDGET_CARD_POS_LANDSCAPE else KEY_WIDGET_CARD_POS_PORTRAIT
        val serialized = positions.entries.joinToString(";") { (id, xy) ->
            "$id|${xy.first}|${xy.second}"
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(key, serialized)
            .apply()
    } catch (_: Exception) {
    }
}

@Composable
private fun WallpaperCanvas(
    source: WallpaperSource,
    modifier: Modifier = Modifier
) {
    when (source) {
        is WallpaperSource.ResourceDrawable -> {
            AnimatedWallpaperView(
                drawable = source.drawable,
                modifier = modifier
            )
        }

        is WallpaperSource.CustomFile -> {
            val animatedDrawable = remember(source.file.absolutePath, source.version) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    try {
                        val decoded = android.graphics.ImageDecoder.decodeDrawable(
                            android.graphics.ImageDecoder.createSource(source.file)
                        )
                        if (decoded is AnimatedImageDrawable) decoded else null
                    } catch (_: Exception) {
                        null
                    }
                } else {
                    null
                }
            }

            if (animatedDrawable != null) {
                AnimatedWallpaperView(
                    drawable = animatedDrawable,
                    modifier = modifier
                )
            } else {
                val bitmap: ImageBitmap? = remember(source.file.absolutePath, source.version) {
                    try {
                        BitmapFactory.decodeFile(source.file.absolutePath)?.asImageBitmap()
                    } catch (_: Exception) {
                        null
                    }
                }
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = modifier
                    )
                }
            }
        }

        WallpaperSource.None -> Unit
    }
}

private fun resolveWallpaperSource(
    customPath: String?,
    version: Int,
    fallbackDrawable: Drawable?
): WallpaperSource {
    if (!customPath.isNullOrBlank()) {
        val file = File(customPath)
        if (file.exists() && file.length() > 0L) {
            return WallpaperSource.CustomFile(file = file, version = version)
        }
    }
    return if (fallbackDrawable != null) {
        WallpaperSource.ResourceDrawable(fallbackDrawable)
    } else {
        WallpaperSource.None
    }
}

private fun importWallpaperFromUri(context: Context, uri: Uri): File? {
    return try {
        val destFile = File(context.filesDir, CUSTOM_WALLPAPER_FILE)
        val tempFile = File(context.filesDir, "temp_$CUSTOM_WALLPAPER_FILE")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(tempFile).use { output ->
                input.copyTo(output)
            }
        } ?: return null

        if (!tempFile.exists() || tempFile.length() <= 0L) {
            tempFile.delete()
            return null
        }

        if (destFile.exists()) {
            destFile.delete()
        }
        if (tempFile.renameTo(destFile)) {
            destFile
        } else {
            tempFile.copyTo(destFile, overwrite = true)
            tempFile.delete()
            destFile
        }
    } catch (_: Exception) {
        null
    }
}

private fun loadCustomWallpaperPath(context: Context): String? {
    return try {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_CUSTOM_WALLPAPER_PATH, null)
        if (!raw.isNullOrBlank() && File(raw).exists()) raw else null
    } catch (_: Exception) {
        null
    }
}

private fun saveCustomWallpaperPath(context: Context, path: String) {
    try {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CUSTOM_WALLPAPER_PATH, path)
            .apply()
    } catch (_: Exception) {
    }
}

private fun resetCustomWallpaper(context: Context, currentPath: String?) {
    try {
        if (!currentPath.isNullOrBlank()) {
            val file = File(currentPath)
            if (file.exists()) file.delete()
        }
        val defaultFile = File(context.filesDir, CUSTOM_WALLPAPER_FILE)
        if (defaultFile.exists()) defaultFile.delete()
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_CUSTOM_WALLPAPER_PATH)
            .apply()
    } catch (_: Exception) {
    }
}

@Composable
private fun StartSquareTile(
    app: InstalledAppItem,
    tileColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(tileColor)
            .border(1.dp, Color(0x22FFFFFF))
            .clickable(onClick = onClick)
            .padding(6.dp)
    ) {
        AppIconImage(
            drawable = app.icon,
            sizeDp = 24,
            modifier = Modifier.align(Alignment.Center)
        )
        Text(
            text = app.label,
            color = Color.White,
            fontSize = 9.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.BottomStart)
        )
    }
}

private fun buildStartListRows(
    apps: List<InstalledAppItem>,
    query: String,
    compactMode: Boolean
): List<StartListRow> {
    val filtered = if (query.isBlank()) {
        apps
    } else {
        apps.filter { it.label.contains(query.trim(), ignoreCase = true) }
    }
    if (filtered.isEmpty()) return emptyList()

    val rows = mutableListOf<StartListRow>()
    if (query.isBlank()) {
        rows.add(StartListRow.SectionHeader("Recently added"))
        filtered.take(2).forEach { rows.add(StartListRow.AppRow(it)) }
    }

    val grouped = filtered.groupBy { app ->
        val first = app.label.trim().firstOrNull()?.uppercaseChar() ?: '#'
        if (first in 'A'..'Z') first.toString() else "#"
    }

    val orderedKeys = grouped.keys.sortedWith { a, b ->
        when {
            a == "#" && b == "#" -> 0
            a == "#" -> -1
            b == "#" -> 1
            else -> a.compareTo(b)
        }
    }

    orderedKeys.forEach { key ->
        val itemsForKey = if (compactMode) grouped[key].orEmpty().take(2) else grouped[key].orEmpty()
        if (itemsForKey.isNotEmpty()) {
            rows.add(StartListRow.SectionHeader(key))
            itemsForKey.forEach { rows.add(StartListRow.AppRow(it)) }
        }
    }

    return rows
}

@Composable
private fun FirstEntryLoadingScreen(
    hasExistingLock: Boolean,
    wallpaperSource: WallpaperSource,
    onLoadingFinished: () -> Unit
) {
    var rawProgress by remember { mutableStateOf(0f) }
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "loadingProgress"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "loadingPulse")
    val ringAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ringAngle"
    )
    val logoScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logoScale"
    )

    LaunchedEffect(Unit) {
        val steps = listOf(0.18f, 0.42f, 0.68f, 0.89f, 1.0f)
        for (target in steps) {
            rawProgress = target
            delay(420L)
        }
        delay(220L)
        onLoadingFinished()
    }

    val statusText = when {
        animatedProgress < 0.30f -> "Memuat komponen Launchwin..."
        animatedProgress < 0.60f -> "Menyiapkan desktop & widget..."
        animatedProgress < 0.85f -> if (hasExistingLock) "Memverifikasi kunci nomor..." else "Menyiapkan kunci nomor pertama..."
        else -> "Hampir siap..."
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF060B17))
    ) {
        if (wallpaperSource !is WallpaperSource.None) {
            WallpaperCanvas(
                source = wallpaperSource,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99060B17))
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF050B16),
                                Color(0xFF0B1F42),
                                Color(0xFF133875),
                                Color(0xFF071124)
                            )
                        )
                    )
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(112.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFF38BDF8),
                                Color(0xFF60A5FA),
                                Color.Transparent
                            )
                        ),
                        startAngle = ringAngle,
                        sweepAngle = 260f,
                        useCenter = false,
                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(78.dp)
                        .scale(logoScale)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF2563EB), Color(0xFF0284C7))
                            )
                        )
                        .border(1.5.dp, Color(0x88FFFFFF), RoundedCornerShape(22.dp))
                ) {
                    Text(
                        text = "W11",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "LAUNCHWIN OS",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = statusText,
                color = Color(0xFFBAE6FD),
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            LinearProgressIndicator(
                progress = { animatedProgress.coerceIn(0f, 1f) },
                color = Color(0xFF38BDF8),
                trackColor = Color(0x33FFFFFF),
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .height(7.dp)
                    .clip(RoundedCornerShape(99.dp))
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "${(animatedProgress * 100f).roundToInt().coerceIn(0, 100)}%",
                color = Color(0xFF93C5FD),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.alpha(0.95f)
            )
        }
    }
}

@Composable
private fun NumberLockScreen(
    isLockAlreadyCreated: Boolean,
    initialName: String,
    savedUserName: String,
    wallpaperSource: WallpaperSource,
    onCreateLockSuccess: (String, String) -> Unit,
    onVerifyLockNumber: (String) -> Boolean,
    onUnlockSuccess: () -> Unit
) {
    var isSignUpMode by remember { mutableStateOf(!isLockAlreadyCreated) }
    var nameInput by remember { mutableStateOf(initialName) }
    var numberInput by remember { mutableStateOf("") }
    var confirmNumberInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A1020))
    ) {
        if (wallpaperSource !is WallpaperSource.None) {
            WallpaperCanvas(
                source = wallpaperSource,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x4D060B17))
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF070D1A),
                                Color(0xFF0F2347),
                                Color(0xFF173A7A)
                            )
                        )
                    )
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .zIndex(10f)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF22D3EE))
            ) {
                Text(
                    text = "W11",
                    color = Color(0xFF061326),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "LAUNCHWIN",
                color = Color(0xFF67E8F9),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "←",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable {
                        if (isSignUpMode && isLockAlreadyCreated) {
                            isSignUpMode = false
                            errorMessage = null
                        } else {
                            numberInput = ""
                            confirmNumberInput = ""
                            errorMessage = null
                        }
                    }
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.92f)
                .height(IntrinsicSize.Min)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xE61C2029))
                .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(4.dp))
        ) {
            Column(
                modifier = Modifier
                    .weight(1.22f)
                    .fillMaxHeight()
                    .background(Color(0xE61C2029))
                    .padding(horizontal = 16.dp, vertical = 18.dp)
            ) {
                Text(
                    text = if (isSignUpMode) "Sign Up" else "Login",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (isSignUpMode) {
                    AuthUnderlineField(
                        value = nameInput,
                        onValueChange = {
                            nameInput = it
                            errorMessage = null
                        },
                        placeholder = "Your name / account",
                        isPassword = false,
                        keyboardType = KeyboardType.Text
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                AuthUnderlineField(
                    value = numberInput,
                    onValueChange = { raw ->
                        numberInput = raw.filter { it.isDigit() }
                        errorMessage = null
                    },
                    placeholder = if (isSignUpMode) "Create lock number" else "Your lock number",
                    isPassword = true,
                    keyboardType = KeyboardType.NumberPassword
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (isSignUpMode) {
                    AuthUnderlineField(
                        value = confirmNumberInput,
                        onValueChange = { raw ->
                            confirmNumberInput = raw.filter { it.isDigit() }
                            errorMessage = null
                        },
                        placeholder = "Confirm lock number",
                        isPassword = true,
                        keyboardType = KeyboardType.NumberPassword
                    )
                } else {
                    Text(
                        text = if (savedUserName.isNotBlank()) "Account: $savedUserName" else "Enter first created number",
                        color = Color(0xFF9CA3AF),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    )
                    HorizontalDivider(color = Color(0xFF4B5563), thickness = 1.dp)
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage.orEmpty(),
                        color = Color(0xFFF87171),
                        fontSize = 10.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .background(Color(0xFF26A6D1), RoundedCornerShape(2.dp))
                            .clickable {
                                if (isSignUpMode) {
                                    val cleanName = nameInput.trim()
                                    if (cleanName.isEmpty()) {
                                        errorMessage = "Nama wajib diisi."
                                        return@clickable
                                    }
                                    if (numberInput.length < 4) {
                                        errorMessage = "Nomor minimal 4 digit."
                                        return@clickable
                                    }
                                    if (numberInput != confirmNumberInput) {
                                        errorMessage = "Konfirmasi nomor tidak sama."
                                        return@clickable
                                    }
                                    onCreateLockSuccess(cleanName, numberInput)
                                } else {
                                    if (numberInput.isBlank()) {
                                        errorMessage = "Masukkan nomor kunci."
                                        return@clickable
                                    }
                                    if (onVerifyLockNumber(numberInput)) {
                                        onUnlockSuccess()
                                    } else {
                                        errorMessage = "Nomor tidak cocok dengan kunci pertama."
                                    }
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = if (isSignUpMode) "SIGN UP" else "LOGIN",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = if (isSignUpMode) "Back to login?" else "First lock info?",
                        color = Color(0xFFD1D5DB),
                        fontSize = 10.sp,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable {
                            errorMessage = if (isSignUpMode) {
                                null
                            } else {
                                "Nomor pertama bersifat permanen setelah dibuat."
                            }
                            if (isSignUpMode && isLockAlreadyCreated) {
                                isSignUpMode = false
                            }
                        }
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(0.98f)
                    .fillMaxHeight()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xE622B8CF),
                                Color(0xE61C7ED6)
                            )
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 18.dp)
            ) {
                Text(
                    text = "Login |",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (isSignUpMode) {
                        "Already set your lock number? Switch below."
                    } else {
                        "Don't have a lock number? Click below."
                    },
                    color = Color(0xF5FFFFFF),
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .background(Color(0xF2262B35), RoundedCornerShape(2.dp))
                        .clickable {
                            errorMessage = null
                            if (isSignUpMode && isLockAlreadyCreated) {
                                isSignUpMode = false
                            } else if (!isSignUpMode && !isLockAlreadyCreated) {
                                isSignUpMode = true
                            } else if (isLockAlreadyCreated) {
                                errorMessage = "Kunci nomor pertama sudah dibuat dan permanen."
                            } else {
                                isSignUpMode = true
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = if (isSignUpMode) "LOGIN" else "SIGN UP",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isLockAlreadyCreated) "Lock Active" else "First Setup",
                    color = Color(0xCCE0F2FE),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun AuthUnderlineField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isPassword: Boolean,
    keyboardType: KeyboardType
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(
                color = Color.White,
                fontSize = 11.sp
            ),
            cursorBrush = SolidColor(Color(0xFF22D3EE)),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
            decorationBox = { innerTextField ->
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = Color(0xFF9CA3AF),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    innerTextField()
                }
            }
        )
        HorizontalDivider(color = Color(0xFF4B5563), thickness = 1.dp)
    }
}

@Composable
private fun StorageCategoryRow(
    icon: String,
    title: String,
    subtitle: String,
    valueText: String,
    progress: Float
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White)
            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Text(text = icon, fontSize = 14.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = Color(0xFF111827),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        color = Color(0xFF6B7280),
                        fontSize = 9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = valueText,
                color = Color(0xFF1F2937),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            color = Color(0xFF2563EB),
            trackColor = Color(0xFFE5E7EB),
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
        )
    }
}

private fun settingIconFor(category: String): String {
    return when (category) {
        "Home" -> "🏠"
        "System" -> "💻"
        "Bluetooth & devices" -> "🔵"
        "Network & internet" -> "🌐"
        "Personalization" -> "🎨"
        "Apps" -> "📦"
        "Accounts" -> "👤"
        "Time & language" -> "🕒"
        "Gaming" -> "🎮"
        else -> "⚙️"
    }
}

@Composable
private fun ExplorerNavItem(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(Color.White)
            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            color = Color(0xFF1F2937),
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun resolveInitialExplorerDir(context: Context): File {
    return try {
        val docs = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
        if (docs != null && docs.exists() && docs.canRead()) return docs
        @Suppress("DEPRECATION")
        val ext = Environment.getExternalStorageDirectory()
        if (ext != null && ext.exists() && ext.canRead()) return ext
        context.filesDir
    } catch (_: Exception) {
        context.filesDir
    }
}

private fun listDirectoryEntries(dir: File): List<File> {
    return try {
        if (!dir.exists() || !dir.canRead()) return emptyList()
        val children = dir.listFiles() ?: return emptyList()
        children
            .filter { !it.name.startsWith(".") }
            .sortedWith(
                compareBy<File> { !it.isDirectory }
                    .thenBy { it.name.lowercase(Locale.getDefault()) }
            )
    } catch (_: Exception) {
        emptyList()
    }
}

private fun fileEmojiFor(name: String): String {
    val ext = name.substringAfterLast('.', "").lowercase(Locale.getDefault())
    return when (ext) {
        "png", "jpg", "jpeg", "webp" -> "🖼️"
        "mp3", "wav", "ogg", "m4a" -> "🎵"
        "mp4", "mkv", "avi" -> "🎬"
        "pdf" -> "📕"
        "txt", "md", "log", "json", "csv" -> "📄"
        "zip", "rar", "7z" -> "🗜️"
        "apk" -> "📦"
        else -> "📄"
    }
}

private fun openFileWithExternalApp(
    context: Context,
    file: File,
    onMessage: (String) -> Unit
) {
    try {
        val ext = MimeTypeMap.getFileExtensionFromUrl(file.name)?.lowercase(Locale.getDefault())
            .orEmpty()
            .ifBlank { file.extension.lowercase(Locale.getDefault()) }
        val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "*/*"
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        onMessage("Tidak ada aplikasi untuk membuka ${file.name}")
    }
}

@Composable
private fun AnimatedWallpaperView(
    drawable: Drawable,
    modifier: Modifier = Modifier
) {
    AndroidView(
        factory = { ctx ->
            ImageView(ctx).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                setImageDrawable(drawable)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && drawable is AnimatedImageDrawable) {
                    drawable.start()
                }
            }
        },
        update = { imageView ->
            imageView.setImageDrawable(drawable)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && drawable is AnimatedImageDrawable) {
                if (!drawable.isRunning) {
                    drawable.start()
                }
            }
        },
        modifier = modifier
    )
}

private fun loadWallpaperDrawable(context: Context, drawableName: String): Drawable? {
    return try {
        val resId = context.resources.getIdentifier(drawableName, "drawable", context.packageName)
        if (resId != 0) {
            ContextCompat.getDrawable(context, resId)
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }
}

@Composable
private fun AppIconImage(
    drawable: Drawable?,
    sizeDp: Int,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(drawable) {
        if (drawable == null) return@remember null
        try {
            val w = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth.coerceAtMost(192) else 128
            val h = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight.coerceAtMost(192) else 128
            drawable.toBitmap(width = w, height = h).asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = null,
            modifier = modifier
                .size(sizeDp.dp)
                .clip(RoundedCornerShape(8.dp))
        )
    } else {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .size(sizeDp.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF2563EB))
        ) {
            Text(
                text = "App",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun loadInstalledApps(
    packageManager: PackageManager,
    selfPackageName: String
): List<InstalledAppItem> {
    return try {
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                mainIntent,
                PackageManager.ResolveInfoFlags.of(0L)
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(mainIntent, 0)
        }

        resolveInfos
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == selfPackageName) return@mapNotNull null
                val label = info.loadLabel(packageManager)?.toString()?.trim().orEmpty()
                if (label.isEmpty()) return@mapNotNull null
                val icon = info.loadIcon(packageManager)
                InstalledAppItem(label = label, packageName = pkg, icon = icon)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun launchApp(context: Context, packageName: String) {
    try {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    } catch (_: Exception) {
    }
}

private fun readStorageInfo(): StorageInfo {
    return try {
        val path = Environment.getDataDirectory()
        val stat = StatFs(path.path)
        val total = stat.totalBytes
        val free = stat.availableBytes
        val used = (total - free).coerceAtLeast(0L)
        StorageInfo(usedBytes = used, totalBytes = total.coerceAtLeast(1L))
    } catch (_: Exception) {
        StorageInfo(usedBytes = 0L, totalBytes = 1L)
    }
}

private fun readBatteryPercent(context: Context): Int {
    return try {
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val intent = context.registerReceiver(null, filter)
        val level = intent?.getIntExtra("level", -1) ?: -1
        val scale = intent?.getIntExtra("scale", -1) ?: -1
        if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 0
    } catch (_: Exception) {
        0
    }
}

private fun formatNow(pattern: String): String {
    return try {
        SimpleDateFormat(pattern, Locale.getDefault()).format(Date())
    } catch (_: Exception) {
        ""
    }
}

private fun loadWidgetVisible(context: Context): Boolean {
    return try {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_WIDGET_VISIBLE, true)
    } catch (_: Exception) {
        true
    }
}

private fun saveWidgetVisible(context: Context, visible: Boolean) {
    try {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_WIDGET_VISIBLE, visible)
            .apply()
    } catch (_: Exception) {
    }
}

private fun loadWidgetPosition(context: Context, isLandscape: Boolean): Pair<Float, Float>? {
    return try {
        val key = if (isLandscape) KEY_WIDGET_POS_LANDSCAPE else KEY_WIDGET_POS_PORTRAIT
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(key, null)
            ?: return null
        val parts = raw.split("|")
        val x = parts.getOrNull(0)?.toFloatOrNull() ?: return null
        val y = parts.getOrNull(1)?.toFloatOrNull() ?: return null
        Pair(x, y)
    } catch (_: Exception) {
        null
    }
}

private fun saveWidgetPosition(context: Context, isLandscape: Boolean, pos: Pair<Float, Float>) {
    try {
        val key = if (isLandscape) KEY_WIDGET_POS_LANDSCAPE else KEY_WIDGET_POS_PORTRAIT
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(key, "${pos.first}|${pos.second}")
            .apply()
    } catch (_: Exception) {
    }
}

private fun hashLockNumber(rawNumber: String): String {
    return try {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("launchwin_lock:$rawNumber".toByteArray(Charsets.UTF_8))
        bytes.joinToString("") { "%02x".format(it) }
    } catch (_: Exception) {
        rawNumber
    }
}

private fun isLockNumberCreated(context: Context): Boolean {
    return try {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.getBoolean(KEY_LOCK_CREATED, false) && !prefs.getString(KEY_LOCK_NUMBER_HASH, "").isNullOrBlank()
    } catch (_: Exception) {
        false
    }
}

private fun loadSavedUserName(context: Context): String {
    return try {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_USER_NAME, "")
            .orEmpty()
    } catch (_: Exception) {
        ""
    }
}

private fun saveFirstLockNumber(context: Context, name: String, lockNumber: String) {
    try {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_LOCK_CREATED, false)) {
            prefs.edit()
                .putString(KEY_USER_NAME, name)
                .putString(KEY_LOCK_NUMBER_HASH, hashLockNumber(lockNumber))
                .putBoolean(KEY_LOCK_CREATED, true)
                .apply()
        }
    } catch (_: Exception) {
    }
}

private fun verifyLockNumber(context: Context, enteredNumber: String): Boolean {
    return try {
        val savedHash = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LOCK_NUMBER_HASH, "")
            .orEmpty()
        savedHash.isNotBlank() && savedHash == hashLockNumber(enteredNumber)
    } catch (_: Exception) {
        false
    }
}

private fun loadSavedDesktopPackages(context: Context): List<String> {
    return try {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_DESKTOP_INITIALIZED, false)) {
            prefs.edit()
                .putBoolean(KEY_DESKTOP_INITIALIZED, true)
                .putString(KEY_DESKTOP_PKGS, "")
                .putString(KEY_DESKTOP_POSITIONS_PORTRAIT, "")
                .putString(KEY_DESKTOP_POSITIONS_LANDSCAPE, "")
                .apply()
            return emptyList()
        }
        val raw = prefs.getString(KEY_DESKTOP_PKGS, "").orEmpty()
        if (raw.isBlank()) emptyList() else raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun loadSavedPositions(context: Context, isLandscape: Boolean): Map<String, Pair<Float, Float>> {
    return try {
        val key = if (isLandscape) KEY_DESKTOP_POSITIONS_LANDSCAPE else KEY_DESKTOP_POSITIONS_PORTRAIT
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(key, "").orEmpty()
        if (raw.isBlank()) return emptyMap()
        raw.split(";").mapNotNull { entry ->
            val parts = entry.split("|")
            if (parts.size != 3) return@mapNotNull null
            val pkg = parts[0].trim()
            val x = parts[1].toFloatOrNull() ?: return@mapNotNull null
            val y = parts[2].toFloatOrNull() ?: return@mapNotNull null
            pkg to Pair(x, y)
        }.toMap()
    } catch (_: Exception) {
        emptyMap()
    }
}

private fun clearDesktopAppsState(context: Context) {
    try {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_DESKTOP_INITIALIZED, true)
            .putString(KEY_DESKTOP_PKGS, "")
            .putString(KEY_DESKTOP_POSITIONS_PORTRAIT, "")
            .putString(KEY_DESKTOP_POSITIONS_LANDSCAPE, "")
            .remove(KEY_WIDGET_POS_PORTRAIT)
            .remove(KEY_WIDGET_POS_LANDSCAPE)
            .apply()
    } catch (_: Exception) {
    }
}

private fun saveDesktopPackages(context: Context, packages: List<String>) {
    try {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean(KEY_DESKTOP_INITIALIZED, true)
            .putString(KEY_DESKTOP_PKGS, packages.take(MAX_DESKTOP_APPS).joinToString(","))
            .apply()
    } catch (_: Exception) {
    }
}

private fun savePositions(context: Context, isLandscape: Boolean, positions: Map<String, Pair<Float, Float>>) {
    try {
        val key = if (isLandscape) KEY_DESKTOP_POSITIONS_LANDSCAPE else KEY_DESKTOP_POSITIONS_PORTRAIT
        val serialized = positions.entries.joinToString(";") { (pkg, xy) ->
            "$pkg|${xy.first}|${xy.second}"
        }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(key, serialized).apply()
    } catch (_: Exception) {
    }
}
