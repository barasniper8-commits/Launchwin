package com.example.launchwin

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.AnimatedImageDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.webkit.MimeTypeMap
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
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
import java.net.URLEncoder
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private const val MAX_DESKTOP_APPS = 8
private const val PREFS_NAME = "launchwin_win11_prefs_v11"
private const val KEY_DESKTOP_CLEARED = "desktop_cleared"
private const val KEY_DESKTOP_PKGS = "desktop_packages"
private const val KEY_DESKTOP_POSITIONS = "desktop_positions"
private const val KEY_WIDGET_VISIBLE = "widget_visible"
private const val KEY_WIDGET_POS = "widget_pos"
private const val KEY_LOCK_CREATED = "lock_number_created"
private const val KEY_LOCK_NUMBER_HASH = "lock_number_hash"
private const val KEY_USER_NAME = "user_name"

private const val INTERNAL_PKG_FILES = "internal://files"
private const val INTERNAL_PKG_SETTINGS = "internal://settings"
private const val INTERNAL_PKG_CHROME = "internal://chrome"
private const val DESKTOP_CHROME_USER_AGENT =
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
private const val DEFAULT_CHROME_HOME_URL = "https://www.google.com"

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
    val lifecycleOwner = LocalLifecycleOwner.current
    val focusManager = LocalFocusManager.current
    val searchFocusRequester = remember { FocusRequester() }
    val allApps = remember { loadInstalledApps(context.packageManager, context.packageName) }
    val wallpaperDrawable = remember(context) {
        loadWallpaperDrawable(context, "desktop_bg")
    }

    var showIntroLoading by remember { mutableStateOf(true) }
    var isLockCreated by remember { mutableStateOf(isLockNumberCreated(context)) }
    var isUnlocked by remember { mutableStateOf(false) }
    var savedUserName by remember { mutableStateOf(loadSavedUserName(context)) }

    if (showIntroLoading) {
        FirstEntryLoadingScreen(
            hasExistingLock = isLockCreated,
            wallpaperDrawable = wallpaperDrawable,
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
            wallpaperDrawable = wallpaperDrawable,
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

    val iconOffsets = remember {
        mutableStateMapOf<String, Pair<Float, Float>>().apply {
            clearDesktopAppsState(context)
            put(INTERNAL_PKG_CHROME, Pair(260f, 18f))
            savePositions(context, this)
        }
    }

    val desktopPackages = remember {
        mutableStateListOf<String>().apply {
            add(INTERNAL_PKG_CHROME)
            saveDesktopPackages(context, this)
        }
    }

    val openApps = remember { mutableStateListOf<InstalledAppItem>() }

    var isWidgetVisible by remember { mutableStateOf(loadWidgetVisible(context)) }
    var widgetOffset by remember { mutableStateOf(loadWidgetPosition(context)) }

    var isExplorerOpen by remember { mutableStateOf(false) }
    var explorerOffset by remember { mutableStateOf(Pair(8f, 24f)) }
    var currentDir by remember { mutableStateOf(resolveInitialExplorerDir(context)) }
    var selectedFileName by remember { mutableStateOf<String?>(null) }
    var refreshTick by remember { mutableIntStateOf(0) }

    var isSettingsOpen by remember { mutableStateOf(false) }
    var settingsOffset by remember { mutableStateOf(Pair(8f, 22f)) }
    var selectedSettingCategory by remember { mutableStateOf("System") }
    var settingSearchQuery by remember { mutableStateOf("") }

    var isChromeOpen by remember { mutableStateOf(false) }
    var chromeOffset by remember { mutableStateOf(Pair(6f, 18f)) }
    var chromeUrlInput by remember { mutableStateOf(DEFAULT_CHROME_HOME_URL) }
    var chromeActiveUrl by remember { mutableStateOf(DEFAULT_CHROME_HOME_URL) }
    var chromePageTitle by remember { mutableStateOf("Chrome Desktop") }
    var chromeProgress by remember { mutableIntStateOf(0) }
    var chromeReloadTick by remember { mutableIntStateOf(0) }

    var draggedPackage by remember { mutableStateOf<String?>(null) }
    var isStartOpen by remember { mutableStateOf(false) }
    var compactStartList by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchFocused by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    var currentTime by remember { mutableStateOf(formatNow("HH:mm")) }
    var currentDate by remember { mutableStateOf(formatNow("dd/MM/yyyy")) }
    var currentFullDate by remember { mutableStateOf(formatNow("EEEE, dd/MM/yyyy")) }
    var batteryLevel by remember { mutableStateOf(readBatteryPercent(context)) }
    var storageInfo by remember { mutableStateOf(readStorageInfo()) }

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
        if (pkg == INTERNAL_PKG_CHROME) isChromeOpen = false
    }

    val openChromeDesktopWindow: (String?) -> Unit = { targetUrl ->
        if (!targetUrl.isNullOrBlank()) {
            val normalized = normalizeBrowserUrl(targetUrl)
            chromeUrlInput = normalized
            chromeActiveUrl = normalized
            chromeReloadTick++
        }
        isStartOpen = false
        isSettingsOpen = false
        isExplorerOpen = false
        isChromeOpen = true
        focusManager.clearFocus()
        markAppAsOpened(
            InstalledAppItem(
                label = "Chrome Desktop",
                packageName = INTERNAL_PKG_CHROME,
                icon = null
            )
        )
    }

    val openFilesWindow: (File?) -> Unit = { targetDir ->
        if (targetDir != null && targetDir.exists() && targetDir.canRead()) {
            currentDir = targetDir
        }
        isStartOpen = false
        isSettingsOpen = false
        isChromeOpen = false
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
        isChromeOpen = false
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
        desktopPackages.mapNotNull { pkg ->
            if (pkg == INTERNAL_PKG_CHROME) {
                InstalledAppItem(
                    label = "Chrome Desktop",
                    packageName = INTERNAL_PKG_CHROME,
                    icon = null
                )
            } else {
                mapByPkg[pkg]
            }
        }.take(MAX_DESKTOP_APPS)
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
        if (wallpaperDrawable != null) {
            AnimatedWallpaperView(
                drawable = wallpaperDrawable,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x1E050811))
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawCircle(
                    color = Color(0x3338BDF8),
                    radius = w * 0.52f,
                    center = Offset(w * 0.65f, h * 0.44f)
                )
                drawCircle(
                    color = Color(0x441D4ED8),
                    radius = w * 0.42f,
                    center = Offset(w * 0.56f, h * 0.50f)
                )
            }
        }

        // Area Desktop (Chrome Desktop di layar + Widget Glass Blur Transparan)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 10.dp, end = 10.dp, top = 14.dp, bottom = 54.dp)
                .clickable(enabled = isStartOpen || isSearchFocused) {
                    isStartOpen = false
                    focusManager.clearFocus()
                }
        ) {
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
                        .width(225.dp)
                        .zIndex(12f)
                        .offset {
                            IntOffset(
                                x = widgetOffset.first.roundToInt(),
                                y = widgetOffset.second.roundToInt()
                            )
                        }
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x66111827))
                        .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(16.dp))
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragEnd = {
                                    saveWidgetPosition(context, widgetOffset)
                                },
                                onDragCancel = {
                                    saveWidgetPosition(context, widgetOffset)
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    widgetOffset = Pair(
                                        widgetOffset.first + dragAmount.x,
                                        widgetOffset.second + dragAmount.y
                                    )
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

            desktopApps.forEachIndexed { index, app ->
                val defaultX = if (app.packageName == INTERNAL_PKG_CHROME) 260f else (index % 4) * 205f
                val defaultY = if (app.packageName == INTERNAL_PKG_CHROME) 18f else (index / 4) * 245f + 335f
                val currentPos = iconOffsets[app.packageName] ?: Pair(defaultX, defaultY)
                val isDraggingThis = draggedPackage == app.packageName

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(78.dp)
                        .zIndex(if (isDraggingThis) 15f else 1f)
                        .offset {
                            IntOffset(
                                x = currentPos.first.roundToInt(),
                                y = currentPos.second.roundToInt()
                            )
                        }
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isDraggingThis) Color(0x661E3A8A) else Color.Transparent)
                        .pointerInput(app.packageName) {
                            detectDragGestures(
                                onDragStart = {
                                    draggedPackage = app.packageName
                                },
                                onDragEnd = {
                                    draggedPackage = null
                                    savePositions(context, iconOffsets)
                                },
                                onDragCancel = {
                                    draggedPackage = null
                                    savePositions(context, iconOffsets)
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val latest = iconOffsets[app.packageName] ?: currentPos
                                    iconOffsets[app.packageName] = Pair(
                                        latest.first + dragAmount.x,
                                        latest.second + dragAmount.y
                                    )
                                }
                            )
                        }
                        .combinedClickable(
                            onClick = {
                                if (app.packageName == INTERNAL_PKG_CHROME) {
                                    openChromeDesktopWindow(null)
                                } else {
                                    launchExternalApp(app)
                                }
                            },
                            onLongClick = {
                                desktopPackages.remove(app.packageName)
                                iconOffsets.remove(app.packageName)
                                saveDesktopPackages(context, desktopPackages)
                                savePositions(context, iconOffsets)
                                statusMessage = "Dilepas dari desktop: ${app.label}"
                            }
                        )
                        .padding(vertical = 6.dp, horizontal = 2.dp)
                ) {
                    if (app.packageName == INTERNAL_PKG_CHROME) {
                        ChromeDesktopBadge(sizeDp = 40)
                    } else {
                        AppIconImage(drawable = app.icon, sizeDp = 40)
                    }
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

        // Jendela Chrome Desktop Internal (Bukan Aplikasi Chrome APK)
        if (isChromeOpen) {
            ChromeDesktopWindow(
                title = chromePageTitle,
                urlInput = chromeUrlInput,
                activeUrl = chromeActiveUrl,
                progress = chromeProgress,
                reloadTick = chromeReloadTick,
                offset = chromeOffset,
                onOffsetChange = { chromeOffset = it },
                onUrlInputChange = { chromeUrlInput = it },
                onNavigate = { rawQuery ->
                    val normalized = normalizeBrowserUrl(rawQuery)
                    chromeUrlInput = normalized
                    chromeActiveUrl = normalized
                    chromeReloadTick++
                },
                onPageLoaded = { title, currentLoadedUrl ->
                    if (!title.isNullOrBlank()) chromePageTitle = title
                    if (!currentLoadedUrl.isNullOrBlank()) {
                        chromeActiveUrl = currentLoadedUrl
                        chromeUrlInput = currentLoadedUrl
                    }
                },
                onProgressChange = { chromeProgress = it },
                onClose = {
                    isChromeOpen = false
                    removeAppFromOpened(INTERNAL_PKG_CHROME)
                }
            )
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

                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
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
                                                iconOffsets.clear()
                                                desktopPackages.add(INTERNAL_PKG_CHROME)
                                                iconOffsets[INTERNAL_PKG_CHROME] = Pair(260f, 18f)
                                                widgetOffset = Pair(14f, 10f)
                                                saveDesktopPackages(context, desktopPackages)
                                                savePositions(context, iconOffsets)
                                                saveWidgetPosition(context, widgetOffset)
                                                statusMessage = "Desktop direset dengan Chrome Desktop."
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
                                                text = "Sisakan Chrome Desktop saja",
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

        // Start Menu Tata Letak Mirip Gambar Referensi (Left Rail + Middle App List + Right Live Tiles)
        if (isStartOpen) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 44.dp)
                    .fillMaxWidth(0.95f)
                    .fillMaxHeight(0.76f)
                    .background(Color(0xF51D2229))
                    .border(width = 1.dp, color = Color(0xFF343B46))
                    .zIndex(30f)
            ) {
                // 1. Rail Ikon Vertikal di Kiri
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
                                .clickable { openChromeDesktopWindow(DEFAULT_CHROME_HOME_URL) }
                        ) {
                            Text(
                                text = "🌐",
                                color = Color(0xFFE5E7EB),
                                fontSize = 14.sp
                            )
                        }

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
                                    isChromeOpen = false
                                    focusManager.clearFocus()
                                    isUnlocked = false
                                }
                        ) {
                            Text(
                                text = "⏻",
                                color = Color(0xFFF87171),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // 2. Kolom Daftar Aplikasi Tengah (Recently added + Huruf/Kelompok)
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
                                                    val idx = desktopPackages.size
                                                    desktopPackages.add(app.packageName)
                                                    if (!iconOffsets.containsKey(app.packageName)) {
                                                        iconOffsets[app.packageName] = Pair(
                                                            (idx % 4) * 205f,
                                                            (idx / 4) * 245f + 335f
                                                        )
                                                    }
                                                    saveDesktopPackages(context, desktopPackages)
                                                    savePositions(context, iconOffsets)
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

                // 3. Panel Kanan Live Tiles (Productivity & Explore)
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

        // Taskbar Bawah Mirip Referensi + Kolom Pencarian Aktif + Aplikasi Terbuka + Tray Kanan Bawah
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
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
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState())
            ) {
                // Tombol Start
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isStartOpen) Color(0xFFDBEAFE) else Color.Transparent)
                        .clickable { isStartOpen = !isStartOpen }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Box(modifier = Modifier.size(6.dp).background(Color(0xFF1D4ED8), RoundedCornerShape(1.dp)))
                            Box(modifier = Modifier.size(6.dp).background(Color(0xFF2563EB), RoundedCornerShape(1.dp)))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Box(modifier = Modifier.size(6.dp).background(Color(0xFF2563EB), RoundedCornerShape(1.dp)))
                            Box(modifier = Modifier.size(6.dp).background(Color(0xFF1D4ED8), RoundedCornerShape(1.dp)))
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Kolom "Type here to search" Aktif (Bisa Diklik & Diketik)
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
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Normal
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
                                .width(136.dp)
                                .height(32.dp)
                                .background(Color.White)
                                .border(
                                    width = if (isSearchFocused) 1.2.dp else 0.5.dp,
                                    color = if (isSearchFocused) Color(0xFF2563EB) else Color(0xFFD1D5DB)
                                )
                                .padding(horizontal = 6.dp)
                        ) {
                            Text(
                                text = "🔍",
                                fontSize = 11.sp,
                                color = Color(0xFF374151)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Box(
                                contentAlignment = Alignment.CenterStart,
                                modifier = Modifier.weight(1f)
                            ) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Type here to search",
                                        color = Color(0xFF4B5563),
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                innerTextField()
                            }
                            if (searchQuery.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "✕",
                                    color = Color(0xFF6B7280),
                                    fontSize = 10.sp,
                                    modifier = Modifier.clickable { searchQuery = "" }
                                )
                            }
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
                        .clickable {
                            isStartOpen = true
                            searchFocusRequester.requestFocus()
                        }
                )

                // Aplikasi yang sedang dibuka (kosong jika belum ada yang dibuka)
                if (openApps.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        openApps.forEach { opened ->
                            val isActiveWindow = (opened.packageName == INTERNAL_PKG_FILES && isExplorerOpen) ||
                                (opened.packageName == INTERNAL_PKG_SETTINGS && isSettingsOpen) ||
                                (opened.packageName == INTERNAL_PKG_CHROME && isChromeOpen)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (isActiveWindow) Color(0xFFDBEAFE) else Color(0xFFE6E0DA)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isActiveWindow) Color(0xFF2563EB) else Color(0xFFD1C9C2),
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .combinedClickable(
                                        onClick = {
                                            when (opened.packageName) {
                                                INTERNAL_PKG_FILES -> openFilesWindow(null)
                                                INTERNAL_PKG_SETTINGS -> openSettingsWindow(selectedSettingCategory)
                                                INTERNAL_PKG_CHROME -> openChromeDesktopWindow(null)
                                                else -> launchApp(context, opened.packageName)
                                            }
                                        },
                                        onLongClick = {
                                            removeAppFromOpened(opened.packageName)
                                            statusMessage = "Ditutup dari daftar terbuka: ${opened.label}"
                                        }
                                    )
                                    .padding(horizontal = 5.dp, vertical = 3.dp)
                            ) {
                                when (opened.packageName) {
                                    INTERNAL_PKG_CHROME -> ChromeDesktopBadge(sizeDp = 16)
                                    INTERNAL_PKG_FILES -> Text(text = "📁", fontSize = 12.sp)
                                    INTERNAL_PKG_SETTINGS -> Text(text = "⚙️", fontSize = 12.sp)
                                    else -> AppIconImage(drawable = opened.icon, sizeDp = 16)
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = opened.label,
                                    color = Color(0xFF111827),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.width(56.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Tray Pojok Kanan Bawah
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { openSettingsWindow("System") }
                    .padding(horizontal = 2.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "⌃",
                    color = Color(0xFF1F2937),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Canvas(modifier = Modifier.size(14.dp)) {
                    val arrowPath = Path().apply {
                        moveTo(size.width * 0.22f, size.height * 0.52f)
                        lineTo(size.width * 0.84f, size.height * 0.18f)
                        lineTo(size.width * 0.54f, size.height * 0.84f)
                        lineTo(size.width * 0.44f, size.height * 0.58f)
                        close()
                    }
                    drawPath(
                        path = arrowPath,
                        color = Color(0xFF2563EB),
                        style = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Round)
                    )
                }

                Text(
                    text = "ENG",
                    color = Color(0xFF111827),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )

                Canvas(modifier = Modifier.size(width = 20.dp, height = 15.dp)) {
                    val strokeW = 1.3.dp.toPx()
                    val monW = size.width * 0.64f
                    val monH = size.height * 0.66f
                    val monTop = size.height * 0.10f

                    drawRoundRect(
                        color = Color(0xFF1F2937),
                        topLeft = Offset(0f, monTop),
                        size = Size(monW, monH),
                        cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
                        style = Stroke(width = strokeW)
                    )
                    drawLine(
                        color = Color(0xFF1F2937),
                        start = Offset(monW * 0.25f, monTop + monH + 2.dp.toPx()),
                        end = Offset(monW * 0.75f, monTop + monH + 2.dp.toPx()),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )
                    val plugLeft = monW - 1.dp.toPx()
                    val plugTop = monTop + 1.dp.toPx()
                    drawRect(
                        color = Color(0xFF1F2937),
                        topLeft = Offset(plugLeft, plugTop),
                        size = Size(size.width - plugLeft, monH * 0.68f),
                        style = Stroke(width = strokeW)
                    )
                }

                Canvas(modifier = Modifier.size(width = 17.dp, height = 15.dp)) {
                    val strokeW = 1.3.dp.toPx()
                    val speakerPath = Path().apply {
                        moveTo(2.dp.toPx(), size.height * 0.38f)
                        lineTo(5.dp.toPx(), size.height * 0.38f)
                        lineTo(9.5.dp.toPx(), size.height * 0.16f)
                        lineTo(9.5.dp.toPx(), size.height * 0.84f)
                        lineTo(5.dp.toPx(), size.height * 0.62f)
                        lineTo(2.dp.toPx(), size.height * 0.62f)
                        close()
                    }
                    drawPath(
                        path = speakerPath,
                        color = Color(0xFF1F2937),
                        style = Stroke(width = strokeW, join = StrokeJoin.Round)
                    )
                    drawArc(
                        color = Color(0xFF1F2937),
                        startAngle = -50f,
                        sweepAngle = 100f,
                        useCenter = false,
                        topLeft = Offset(8.5.dp.toPx(), size.height * 0.25f),
                        size = Size(5.dp.toPx(), size.height * 0.50f),
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = currentTime,
                        color = Color(0xFF111827),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Normal,
                        lineHeight = 11.sp
                    )
                    Text(
                        text = currentDate,
                        color = Color(0xFF111827),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Normal,
                        lineHeight = 11.sp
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

@Composable
private fun ChromeDesktopBadge(
    sizeDp: Int,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(Color.White)
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2f
        drawCircle(color = Color(0xFFEA4335), radius = radius, center = center)
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 30f,
            sweepAngle = 120f,
            useCenter = true,
            topLeft = Offset.Zero,
            size = size
        )
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 150f,
            sweepAngle = 120f,
            useCenter = true,
            topLeft = Offset.Zero,
            size = size
        )
        drawCircle(color = Color.White, radius = radius * 0.44f, center = center)
        drawCircle(color = Color(0xFF4285F4), radius = radius * 0.34f, center = center)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun ChromeDesktopWindow(
    title: String,
    urlInput: String,
    activeUrl: String,
    progress: Int,
    reloadTick: Int,
    offset: Pair<Float, Float>,
    onOffsetChange: (Pair<Float, Float>) -> Unit,
    onUrlInputChange: (String) -> Unit,
    onNavigate: (String) -> Unit,
    onPageLoaded: (String?, String?) -> Unit,
    onProgressChange: (Int) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    Surface(
        color = Color(0xFF202124),
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 24.dp,
        modifier = Modifier
            .zIndex(36f)
            .offset {
                IntOffset(
                    x = offset.first.roundToInt(),
                    y = offset.second.roundToInt()
                )
            }
            .fillMaxWidth(0.97f)
            .fillMaxHeight(0.86f)
            .border(1.dp, Color(0xFF3C4043), RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Title bar bergaya Chrome Desktop
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF292A2D))
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            onOffsetChange(
                                Pair(offset.first + dragAmount.x, offset.second + dragAmount.y)
                            )
                        }
                    }
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    ChromeDesktopBadge(sizeDp = 16)
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = "$title • Desktop",
                        color = Color(0xFFE8EAED),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color(0xFF3C4043))
                            .clickable { onOffsetChange(Pair(6f, 18f)) }
                    ) {
                        Text(text = "□", color = Color(0xFFE8EAED), fontSize = 10.sp)
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color(0xFF5F2120))
                            .clickable(onClick = onClose)
                    ) {
                        Text(text = "✕", color = Color(0xFFF28B82), fontSize = 11.sp)
                    }
                }
            }

            // Navigation & Address Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF323639))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF3C4043))
                        .clickable {
                            webViewRef?.let { if (it.canGoBack()) it.goBack() }
                        }
                ) {
                    Text(text = "←", color = Color(0xFFE8EAED), fontSize = 12.sp)
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF3C4043))
                        .clickable {
                            webViewRef?.let { if (it.canGoForward()) it.goForward() }
                        }
                ) {
                    Text(text = "→", color = Color(0xFFE8EAED), fontSize = 12.sp)
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF3C4043))
                        .clickable { webViewRef?.reload() }
                ) {
                    Text(text = "↻", color = Color(0xFFE8EAED), fontSize = 12.sp)
                }

                BasicTextField(
                    value = urlInput,
                    onValueChange = onUrlInputChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = Color(0xFFE8EAED),
                        fontSize = 11.sp
                    ),
                    cursorBrush = SolidColor(Color(0xFF8AB4F8)),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(
                        onGo = { onNavigate(urlInput) }
                    ),
                    decorationBox = { innerTextField ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(30.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(Color(0xFF202124))
                                .border(1.dp, Color(0xFF5F6368), RoundedCornerShape(15.dp))
                                .padding(horizontal = 10.dp)
                        ) {
                            Text(text = "🖥️", fontSize = 10.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                contentAlignment = Alignment.CenterStart,
                                modifier = Modifier.weight(1f)
                            ) {
                                if (urlInput.isEmpty()) {
                                    Text(
                                        text = "Search or type desktop URL",
                                        color = Color(0xFF9AA0A6),
                                        fontSize = 11.sp,
                                        maxLines = 1
                                    )
                                }
                                innerTextField()
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF8AB4F8))
                        .clickable { onNavigate(urlInput) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Go",
                        color = Color(0xFF202124),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (progress in 1..99) {
                LinearProgressIndicator(
                    progress = { progress / 100f },
                    color = Color(0xFF8AB4F8),
                    trackColor = Color(0xFF3C4043),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                )
            }

            AndroidView(
                factory = {
                    WebView(context).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false
                        settings.setSupportZoom(true)
                        settings.cacheMode = WebSettings.LOAD_DEFAULT
                        settings.javaScriptCanOpenWindowsAutomatically = true
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                        }
                        settings.userAgentString = DESKTOP_CHROME_USER_AGENT
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean = false

                            override fun onPageStarted(
                                view: WebView?,
                                url: String?,
                                favicon: Bitmap?
                            ) {
                                onPageLoaded(view?.title, url)
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                onPageLoaded(view?.title, url)
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                if (request?.isForMainFrame == true) {
                                    val desc = error?.description?.toString().orEmpty()
                                    val failingUrl = request.url?.toString().orEmpty()
                                    onPageLoaded("Koneksi gagal", failingUrl)
                                    view?.loadDataWithBaseURL(
                                        null,
                                        """
                                        <html><body style="font-family:sans-serif;background:#202124;color:#e8eaed;padding:24px;">
                                        <h3>Halaman tidak dapat dimuat</h3>
                                        <p style="color:#9aa0a6;font-size:13px;">URL: $failingUrl</p>
                                        <p style="color:#f28b82;font-size:13px;">Detail: $desc</p>
                                        <p style="color:#9aa0a6;font-size:12px;">Pastikan HP terhubung internet &amp; izin INTERNET aktif di AndroidManifest.xml.</p>
                                        </body></html>
                                        """.trimIndent(),
                                        "text/html",
                                        "UTF-8",
                                        null
                                    )
                                }
                            }
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                onProgressChange(newProgress)
                            }

                            override fun onReceivedTitle(view: WebView?, title: String?) {
                                onPageLoaded(title, view?.url)
                            }
                        }
                        loadUrl(activeUrl)
                        webViewRef = this
                    }
                },
                update = { view ->
                    webViewRef = view
                    val currentTag = view.tag as? String
                    val targetKey = "$activeUrl#$reloadTick"
                    if (currentTag != targetKey) {
                        view.tag = targetKey
                        view.settings.cacheMode = WebSettings.LOAD_DEFAULT
                        view.settings.userAgentString = DESKTOP_CHROME_USER_AGENT
                        view.loadUrl(activeUrl)
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
        }
    }
}

private fun normalizeBrowserUrl(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return DEFAULT_CHROME_HOME_URL
    if (trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true)
    ) {
        return trimmed
    }
    val hasDotWithoutSpace = trimmed.contains(".") && !trimmed.contains(" ")
    return if (hasDotWithoutSpace) {
        "https://$trimmed"
    } else {
        val encoded = URLEncoder.encode(trimmed, "UTF-8")
        "https://www.google.com/search?q=$encoded"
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
    wallpaperDrawable: Drawable?,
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
        if (wallpaperDrawable != null) {
            AnimatedWallpaperView(
                drawable = wallpaperDrawable,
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
    wallpaperDrawable: Drawable?,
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
        if (wallpaperDrawable != null) {
            AnimatedWallpaperView(
                drawable = wallpaperDrawable,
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
                .clip(RoundedCornerShape(4.dp))
                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(4.dp))
        ) {
            Column(
                modifier = Modifier
                    .weight(1.25f)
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
                    .weight(0.95f)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xCC22B8CF),
                                Color(0xCC1C7ED6)
                            )
                        )
                    )
                    .padding(horizontal = 10.dp, vertical = 18.dp)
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
                    color = Color(0xF0FFFFFF),
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .background(Color(0xE6262B35), RoundedCornerShape(2.dp))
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

private fun loadWidgetPosition(context: Context): Pair<Float, Float> {
    return try {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_WIDGET_POS, "14|10")
            .orEmpty()
        val parts = raw.split("|")
        val x = parts.getOrNull(0)?.toFloatOrNull() ?: 14f
        val y = parts.getOrNull(1)?.toFloatOrNull() ?: 10f
        Pair(x, y)
    } catch (_: Exception) {
        Pair(14f, 10f)
    }
}

private fun saveWidgetPosition(context: Context, pos: Pair<Float, Float>) {
    try {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_WIDGET_POS, "${pos.first}|${pos.second}")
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

private fun clearDesktopAppsState(context: Context) {
    try {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_DESKTOP_CLEARED, true)
            .putString(KEY_DESKTOP_PKGS, "")
            .putString(KEY_DESKTOP_POSITIONS, "")
            .apply()
    } catch (_: Exception) {
    }
}

private fun saveDesktopPackages(context: Context, packages: List<String>) {
    try {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean(KEY_DESKTOP_CLEARED, packages.isEmpty())
            .putString(KEY_DESKTOP_PKGS, packages.take(MAX_DESKTOP_APPS).joinToString(","))
            .apply()
    } catch (_: Exception) {
    }
}

private fun savePositions(context: Context, positions: Map<String, Pair<Float, Float>>) {
    try {
        val serialized = positions.entries.joinToString(";") { (pkg, xy) ->
            "$pkg|${xy.first}|${xy.second}"
        }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_DESKTOP_POSITIONS, serialized).apply()
    } catch (_: Exception) {
    }
}
