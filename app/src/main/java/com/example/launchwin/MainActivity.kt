package com.example.launchwin

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.drawable.AnimatedImageDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private const val MAX_DESKTOP_APPS = 8
private const val PREFS_NAME = "launchwin_win11_prefs_v7"
private const val KEY_DESKTOP_PKGS = "desktop_packages"
private const val KEY_DESKTOP_POSITIONS = "desktop_positions"
private const val KEY_WIDGET_VISIBLE = "widget_visible"
private const val KEY_WIDGET_POS = "widget_pos"
private const val KEY_LOCK_CREATED = "lock_number_created"
private const val KEY_LOCK_NUMBER_HASH = "lock_number_hash"
private const val KEY_USER_NAME = "user_name"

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

data class InstalledAppItem(
    val label: String,
    val packageName: String,
    val icon: Drawable?
)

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
    val allApps = remember { loadInstalledApps(context.packageManager, context.packageName) }

    var showIntroLoading by remember { mutableStateOf(true) }
    var isLockCreated by remember { mutableStateOf(isLockNumberCreated(context)) }
    var isUnlocked by remember { mutableStateOf(false) }
    var savedUserName by remember { mutableStateOf(loadSavedUserName(context)) }

    if (showIntroLoading) {
        FirstEntryLoadingScreen(
            hasExistingLock = isLockCreated,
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
            val saved = loadSavedDesktopPackages(context)
            if (saved.isNotEmpty()) {
                addAll(saved.take(MAX_DESKTOP_APPS))
            } else {
                addAll(allApps.take(4).map { it.packageName })
                saveDesktopPackages(context, this)
            }
        }
    }

    val iconOffsets = remember {
        mutableStateMapOf<String, Pair<Float, Float>>().apply {
            putAll(loadSavedPositions(context))
        }
    }

    // Daftar aplikasi yang benar-benar sedang dibuka (kosong saat belum ada yang dibuka)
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

    var draggedPackage by remember { mutableStateOf<String?>(null) }
    var isStartOpen by remember { mutableStateOf(false) }
    var showAllAppsInStart by remember { mutableStateOf(false) }
    var showMoreRecommended by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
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
    }

    val openFilesWindow: () -> Unit = {
        isStartOpen = false
        isSettingsOpen = false
        isExplorerOpen = true
        markAppAsOpened(
            InstalledAppItem(
                label = "Files",
                packageName = INTERNAL_PKG_FILES,
                icon = null
            )
        )
    }

    val openSettingsWindow: () -> Unit = {
        isStartOpen = false
        isExplorerOpen = false
        isSettingsOpen = true
        markAppAsOpened(
            InstalledAppItem(
                label = "Settings",
                packageName = INTERNAL_PKG_SETTINGS,
                icon = null
            )
        )
    }

    val launchExternalApp: (InstalledAppItem) -> Unit = { app ->
        markAppAsOpened(app)
        launchApp(context, app.packageName)
    }

    val wallpaperDrawable = remember(context) {
        loadWallpaperDrawable(context, "desktop_bg")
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

    val filteredApps = remember(allApps, searchQuery) {
        if (searchQuery.isBlank()) {
            allApps
        } else {
            allApps.filter { it.label.contains(searchQuery.trim(), ignoreCase = true) }
        }
    }

    val pinnedAppsForStart = remember(allApps, desktopPackages.toList(), searchQuery) {
        val mapByPkg = allApps.associateBy { it.packageName }
        val base = desktopPackages.mapNotNull { mapByPkg[it] }
        val list = if (base.isNotEmpty()) base else allApps.take(8)
        if (searchQuery.isBlank()) list else list.filter { it.label.contains(searchQuery.trim(), ignoreCase = true) }
    }

    val recommendedApps = remember(allApps) {
        allApps.drop(2).take(if (showMoreRecommended) 8 else 4)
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

        // Area Desktop (maks. 8 ikon yang bisa digeser satu per satu + Widget Glass Blur Transparan)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 10.dp, end = 10.dp, top = 14.dp, bottom = 64.dp)
                .clickable(enabled = isStartOpen) {
                    isStartOpen = false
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
                GlassSurfaceBox(
                    shape = RoundedCornerShape(16.dp),
                    glassColor = Color(0x52111827),
                    borderColor = Color(0x55FFFFFF),
                    blurRadius = 20.dp,
                    modifier = Modifier
                        .width(225.dp)
                        .zIndex(12f)
                        .offset {
                            IntOffset(
                                x = widgetOffset.first.roundToInt(),
                                y = widgetOffset.second.roundToInt()
                            )
                        }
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
                val defaultX = (index % 4) * 205f
                val defaultY = (index / 4) * 245f + 335f
                val currentPos = iconOffsets[app.packageName] ?: Pair(defaultX, defaultY)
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
                                launchExternalApp(app)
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

                            OutlinedTextField(
                                value = settingSearchQuery,
                                onValueChange = { settingSearchQuery = it },
                                placeholder = {
                                    Text(
                                        text = "Find a setting",
                                        color = Color(0xFF6B7280),
                                        fontSize = 10.sp,
                                        maxLines = 1
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(7.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedTextColor = Color(0xFF111827),
                                    unfocusedTextColor = Color(0xFF111827),
                                    focusedBorderColor = Color(0xFF2563EB),
                                    unfocusedBorderColor = Color(0xFFD1D5DB),
                                    cursorColor = Color(0xFF2563EB)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp)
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
                                                iconOffsets.clear()
                                                widgetOffset = Pair(14f, 10f)
                                                savePositions(context, iconOffsets)
                                                saveWidgetPosition(context, widgetOffset)
                                                statusMessage = "Posisi ikon & widget direset."
                                            }
                                            .padding(10.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "🔄 Reset Tata Letak Desktop",
                                                color = Color(0xFF111827),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "Kembalikan posisi awal",
                                                color = Color(0xFF6B7280),
                                                fontSize = 9.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = "Reset",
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

        // Start Menu Glass Blur Transparan + Tombol Files & Settings di dalamnya
        if (isStartOpen) {
            GlassSurfaceBox(
                shape = RoundedCornerShape(16.dp),
                glassColor = Color(0x52141923),
                borderColor = Color(0x52FFFFFF),
                blurRadius = 22.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 10.dp, end = 10.dp, bottom = 60.dp)
                    .fillMaxWidth()
                    .fillMaxHeight(0.74f)
                    .zIndex(30f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = "Type here to search",
                                color = Color(0xFFCBD5E1),
                                fontSize = 13.sp
                            )
                        },
                        leadingIcon = {
                            Text(
                                text = "🔍",
                                fontSize = 14.sp,
                                color = Color(0xFFE2E8F0)
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0x55242933),
                            unfocusedContainerColor = Color(0x44242933),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF60A5FA),
                            unfocusedBorderColor = Color(0x44FFFFFF),
                            cursorColor = Color(0xFF60A5FA)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x441E293B))
                                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(10.dp))
                                .clickable { openFilesWindow() }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "📁", fontSize = 13.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Files",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = ">",
                                color = Color(0xFF93C5FD),
                                fontSize = 11.sp
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x441E293B))
                                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(10.dp))
                                .clickable { openSettingsWindow() }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "⚙️", fontSize = 13.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Settings",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = ">",
                                color = Color(0xFF93C5FD),
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (!showAllAppsInStart && searchQuery.isBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp)
                        ) {
                            Text(
                                text = "Pinned",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0x4D272C37))
                                    .clickable { showAllAppsInStart = true }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "All apps >",
                                    color = Color(0xFFE5E7EB),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            contentPadding = PaddingValues(2.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(170.dp)
                        ) {
                            items(pinnedAppsForStart, key = { "pin_${it.packageName}" }) { app ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            launchExternalApp(app)
                                        }
                                        .padding(4.dp)
                                ) {
                                    AppIconImage(drawable = app.icon, sizeDp = 36)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = app.label,
                                        color = Color(0xFFF3F4F6),
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp)
                        ) {
                            Text(
                                text = "Recommended • ${storageInfo.formattedSummary}",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0x4D272C37))
                                    .clickable { showMoreRecommended = !showMoreRecommended }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (showMoreRecommended) "Less" else "More >",
                                    color = Color(0xFFE5E7EB),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            items(recommendedApps, key = { "rec_${it.packageName}" }) { app ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            launchExternalApp(app)
                                        }
                                        .padding(horizontal = 6.dp, vertical = 6.dp)
                                ) {
                                    AppIconImage(drawable = app.icon, sizeDp = 28)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = app.label,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Recently added • Storage ${storageInfo.formattedSummary}",
                                            color = Color(0xFFCBD5E1),
                                            fontSize = 10.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "All Apps (${filteredApps.size}) • Desktop ${desktopPackages.size}/$MAX_DESKTOP_APPS",
                                color = Color(0xFFE5E7EB),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (searchQuery.isBlank()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xAA2563EB))
                                        .clickable { showAllAppsInStart = false }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "< Pinned",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            items(filteredApps, key = { "all_${it.packageName}" }) { app ->
                                val isPinned = desktopPackages.contains(app.packageName)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0x44212631))
                                        .clickable {
                                            launchExternalApp(app)
                                        }
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        AppIconImage(drawable = app.icon, sizeDp = 30)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = app.label,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isPinned) Color(0xBB0F766E) else Color(0xBB2563EB))
                                            .clickable {
                                                if (isPinned) {
                                                    desktopPackages.remove(app.packageName)
                                                    iconOffsets.remove(app.packageName)
                                                    saveDesktopPackages(context, desktopPackages)
                                                    savePositions(context, iconOffsets)
                                                    statusMessage = "Dilepas dari desktop: ${app.label}"
                                                } else if (desktopPackages.size >= MAX_DESKTOP_APPS) {
                                                    statusMessage = "Maksimal $MAX_DESKTOP_APPS ikon di desktop."
                                                } else {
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
                                                    statusMessage = "Ditambahkan ke desktop: ${app.label}"
                                                }
                                            }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = if (isPinned) "Pinned" else "+ Desktop",
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = Color(0x33FFFFFF))
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF2563EB))
                            ) {
                                Text(
                                    text = savedUserName.firstOrNull()?.uppercaseChar()?.toString() ?: "U",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = savedUserName.ifBlank { "Launchwin User" },
                                color = Color(0xFFE5E7EB),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x55272C37))
                                .clickable {
                                    isStartOpen = false
                                    isSettingsOpen = false
                                    isExplorerOpen = false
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
            }
        }

        // Taskbar: Start di kiri, Aplikasi Terbuka di samping Start (kosong jika tidak ada yang dibuka), Tray Kanan Bawah
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(48.dp)
                .background(Color(0xF6F2ECE8))
                .border(width = 0.5.dp, color = Color(0xFFD6CFC9))
                .zIndex(40f)
                .padding(horizontal = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState())
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isStartOpen) Color(0xFFDCEAFE) else Color.Transparent)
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

                if (openApps.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        openApps.forEach { opened ->
                            val isActiveWindow = (opened.packageName == INTERNAL_PKG_FILES && isExplorerOpen) ||
                                (opened.packageName == INTERNAL_PKG_SETTINGS && isSettingsOpen)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(
                                        if (isActiveWindow) Color(0xFFDBEAFE) else Color(0xFFE6E0DA)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isActiveWindow) Color(0xFF2563EB) else Color(0xFFD1C9C2),
                                        shape = RoundedCornerShape(7.dp)
                                    )
                                    .combinedClickable(
                                        onClick = {
                                            when (opened.packageName) {
                                                INTERNAL_PKG_FILES -> {
                                                    isStartOpen = false
                                                    isSettingsOpen = false
                                                    isExplorerOpen = !isExplorerOpen
                                                }
                                                INTERNAL_PKG_SETTINGS -> {
                                                    isStartOpen = false
                                                    isExplorerOpen = false
                                                    isSettingsOpen = !isSettingsOpen
                                                }
                                                else -> launchApp(context, opened.packageName)
                                            }
                                        },
                                        onLongClick = {
                                            removeAppFromOpened(opened.packageName)
                                            statusMessage = "Ditutup dari daftar terbuka: ${opened.label}"
                                        }
                                    )
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                if (opened.icon != null) {
                                    AppIconImage(drawable = opened.icon, sizeDp = 18)
                                } else {
                                    Text(
                                        text = if (opened.packageName == INTERNAL_PKG_FILES) "📁" else "⚙️",
                                        fontSize = 13.sp
                                    )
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

            Spacer(modifier = Modifier.width(6.dp))

            // Tray Pojok Kanan Bawah
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable {
                        openSettingsWindow()
                    }
                    .padding(horizontal = 3.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "⌃",
                    color = Color(0xFF1F2937),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Canvas(modifier = Modifier.size(15.dp)) {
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

                Canvas(modifier = Modifier.size(width = 22.dp, height = 16.dp)) {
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

                Canvas(modifier = Modifier.size(width = 18.dp, height = 16.dp)) {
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
                        .size(17.dp)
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
private fun FirstEntryLoadingScreen(
    hasExistingLock: Boolean,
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
            .padding(24.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color(0x2838BDF8),
                radius = size.minDimension * 0.44f,
                center = Offset(size.width * 0.5f, size.height * 0.38f)
            )
            drawCircle(
                color = Color(0x222563EB),
                radius = size.minDimension * 0.62f,
                center = Offset(size.width * 0.5f, size.height * 0.55f)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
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
    onCreateLockSuccess: (String, String) -> Unit,
    onVerifyLockNumber: (String) -> Boolean,
    onUnlockSuccess: () -> Unit
) {
    var nameInput by remember { mutableStateOf(initialName) }
    var numberInput by remember { mutableStateOf("") }
    var confirmNumberInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        contentAlignment = Alignment.Center,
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
            .padding(20.dp)
    ) {
        Surface(
            color = Color(0xF0121826),
            shape = RoundedCornerShape(20.dp),
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(20.dp))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1D4ED8))
                ) {
                    Text(
                        text = "🔐",
                        fontSize = 26.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (isLockAlreadyCreated) "Kunci Nomor Aktif" else "Buat Kunci Nomor Pertama",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (isLockAlreadyCreated) {
                        "Masukkan nomor pertama yang sudah dibuat untuk masuk ke ${initialName.ifBlank { "akun ini" }}."
                    } else {
                        "Nomor pertama yang kamu buat akan terkunci permanen. Hanya nomor ini yang bisa dipakai login."
                    },
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                if (!isLockAlreadyCreated) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = {
                            nameInput = it
                            errorMessage = null
                        },
                        label = { Text("Nama Pengguna", color = Color(0xFF94A3B8)) },
                        placeholder = { Text("Contoh: Arianto", color = Color(0xFF64748B)) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF38BDF8),
                            unfocusedBorderColor = Color(0xFF334155),
                            cursorColor = Color(0xFF38BDF8)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }

                OutlinedTextField(
                    value = numberInput,
                    onValueChange = { raw ->
                        numberInput = raw.filter { it.isDigit() }
                        errorMessage = null
                    },
                    label = {
                        Text(
                            text = if (isLockAlreadyCreated) "Nomor Kunci Pertama" else "Buat Nomor Kunci (Angka)",
                            color = Color(0xFF94A3B8)
                        )
                    },
                    placeholder = { Text("Minimal 4 digit angka", color = Color(0xFF64748B)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF38BDF8),
                        unfocusedBorderColor = Color(0xFF334155),
                        cursorColor = Color(0xFF38BDF8)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (!isLockAlreadyCreated) {
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = confirmNumberInput,
                        onValueChange = { raw ->
                            confirmNumberInput = raw.filter { it.isDigit() }
                            errorMessage = null
                        },
                        label = { Text("Ulangi Nomor Kunci", color = Color(0xFF94A3B8)) },
                        placeholder = { Text("Ketik ulang nomor yang sama", color = Color(0xFF64748B)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF38BDF8),
                            unfocusedBorderColor = Color(0xFF334155),
                            cursorColor = Color(0xFF38BDF8)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = errorMessage.orEmpty(),
                        color = Color(0xFFF87171),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (!isLockAlreadyCreated) {
                            val cleanName = nameInput.trim()
                            if (cleanName.isEmpty()) {
                                errorMessage = "Nama pengguna wajib diisi."
                                return@Button
                            }
                            if (numberInput.length < 4) {
                                errorMessage = "Kunci nomor minimal 4 digit angka."
                                return@Button
                            }
                            if (numberInput != confirmNumberInput) {
                                errorMessage = "Konfirmasi nomor tidak sama. Pastikan sama persis."
                                return@Button
                            }
                            onCreateLockSuccess(cleanName, numberInput)
                        } else {
                            if (numberInput.isBlank()) {
                                errorMessage = "Masukkan nomor kunci terlebih dahulu."
                                return@Button
                            }
                            if (onVerifyLockNumber(numberInput)) {
                                onUnlockSuccess()
                            } else {
                                errorMessage = "Nomor salah! Hanya bisa login dengan nomor pertama yang dibuat."
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2563EB),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = if (isLockAlreadyCreated) "Buka Kunci & Masuk" else "Kunci & Simpan Nomor",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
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
private fun GlassSurfaceBox(
    shape: RoundedCornerShape,
    glassColor: Color,
    borderColor: Color,
    blurRadius: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val canUseRenderEffectBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    Box(
        modifier = modifier.clip(shape)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .then(
                    if (canUseRenderEffectBlur) {
                        Modifier.blur(radius = blurRadius)
                    } else {
                        Modifier
                    }
                )
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            glassColor.copy(alpha = (glassColor.alpha * 1.15f).coerceAtMost(0.75f)),
                            glassColor.copy(alpha = (glassColor.alpha * 0.85f).coerceAtLeast(0.25f))
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .border(width = 1.dp, color = borderColor, shape = shape)
        )
        content()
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
private fun AppIconImage(drawable: Drawable?, sizeDp: Int) {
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
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(RoundedCornerShape(10.dp))
        )
    } else {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(RoundedCornerShape(10.dp))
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

private fun loadSavedDesktopPackages(context: Context): List<String> {
    return try {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_DESKTOP_PKGS, "").orEmpty()
        if (raw.isBlank()) emptyList() else raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun saveDesktopPackages(context: Context, packages: List<String>) {
    try {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_DESKTOP_PKGS, packages.take(MAX_DESKTOP_APPS).joinToString(",")).apply()
    } catch (_: Exception) {
    }
}

private fun loadSavedPositions(context: Context): Map<String, Pair<Float, Float>> {
    return try {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_DESKTOP_POSITIONS, "").orEmpty()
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
