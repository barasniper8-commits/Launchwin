package com.example.launchwin

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.drawable.AnimatedImageDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import android.view.MotionEvent
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private const val MAX_DESKTOP_APPS = 8
private const val PREFS_NAME = "launchwin_win11_prefs"
private const val KEY_DESKTOP_PKGS = "desktop_packages"
private const val KEY_DESKTOP_POSITIONS = "desktop_positions"
private const val KEY_FIRST_LOGIN_DONE = "first_login_done"
private const val KEY_USER_NAME = "user_name"
private const val KEY_USER_PIN = "user_pin"

data class InstalledAppItem(
    val label: String,
    val packageName: String,
    val icon: Drawable
)

data class StorageInfo(
    val usedBytes: Long,
    val totalBytes: Long
) {
    val ratio: Float
        get() = if (totalBytes > 0L) (usedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f

    val formattedSummary: String
        get() = "${formatGb(usedBytes)} / ${formatGb(totalBytes)} GB"

    private fun formatGb(bytes: Long): String {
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
    val rootView = LocalView.current
    val allApps = remember { loadInstalledApps(context.packageManager, context.packageName) }

    var isLoggedIn by remember { mutableStateOf(isFirstLoginCompleted(context)) }
    var savedUserName by remember { mutableStateOf(loadSavedUserName(context)) }

    if (!isLoggedIn) {
        FirstTimeLoginScreen(
            initialName = savedUserName,
            onLoginSuccess = { name, pin ->
                saveFirstLogin(context, name, pin)
                savedUserName = name
                isLoggedIn = true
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

    var draggedPackage by remember { mutableStateOf<String?>(null) }
    var isStartOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    // State kursor layar
    var isCursorVisible by remember { mutableStateOf(true) }
    var cursorOffset by remember { mutableStateOf(Offset(320f, 520f)) }

    var currentTime by remember { mutableStateOf(formatNow("HH:mm")) }
    var currentDate by remember { mutableStateOf(formatNow("dd/MM/yyyy")) }
    var batteryLevel by remember { mutableStateOf(readBatteryPercent(context)) }
    var storageInfo by remember { mutableStateOf(readStorageInfo()) }

    val wallpaperDrawable = remember(context) {
        loadWallpaperDrawable(context, "desktop_bg")
    }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = formatNow("HH:mm")
            currentDate = formatNow("dd/MM/yyyy")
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF091326),
                        Color(0xFF102A54),
                        Color(0xFF1D4ED8),
                        Color(0xFF0E7490)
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
                    .background(Color(0x38050811))
            )
        }

        // Area Desktop (maksimal 8 ikon yang dapat digeser satu per satu)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 12.dp, end = 12.dp, top = 20.dp, bottom = 70.dp)
                .clickable(enabled = isStartOpen) {
                    isStartOpen = false
                }
        ) {
            if (statusMessage != null) {
                Text(
                    text = statusMessage.orEmpty(),
                    color = Color(0xFFFDE047),
                    fontSize = 11.sp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x88090D16))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .zIndex(20f)
                )
            }

            desktopApps.forEachIndexed { index, app ->
                val defaultX = (index % 4) * 215f
                val defaultY = (index / 4) * 255f + 24f
                val currentPos = iconOffsets[app.packageName] ?: Pair(defaultX, defaultY)
                val isDraggingThis = draggedPackage == app.packageName

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(84.dp)
                        .zIndex(if (isDraggingThis) 15f else 1f)
                        .offset {
                            IntOffset(
                                x = currentPos.first.roundToInt(),
                                y = currentPos.second.roundToInt()
                            )
                        }
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isDraggingThis) Color(0x661E3A8A) else Color(0x44090D16))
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
                                launchApp(context, app.packageName)
                            },
                            onLongClick = {
                                desktopPackages.remove(app.packageName)
                                iconOffsets.remove(app.packageName)
                                saveDesktopPackages(context, desktopPackages)
                                savePositions(context, iconOffsets)
                                statusMessage = "Dihapus dari desktop: ${app.label}"
                            }
                        )
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                ) {
                    AppIconImage(drawable = app.icon, sizeDp = 46)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = app.label,
                        color = Color.White,
                        fontSize = 11.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Start Menu Windows 11 Style
        if (isStartOpen) {
            Surface(
                color = Color(0xF2141923),
                shape = RoundedCornerShape(18.dp),
                shadowElevation = 16.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 12.dp, end = 12.dp, bottom = 68.dp)
                    .fillMaxWidth()
                    .fillMaxHeight(0.72f)
                    .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(18.dp))
                    .zIndex(30f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(
                                text = "Start • $savedUserName",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Desktop ${desktopPackages.size}/$MAX_DESKTOP_APPS",
                                color = Color(0xFF93C5FD),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF374151))
                                .clickable {
                                    resetFirstLogin(context)
                                    isStartOpen = false
                                    isLoggedIn = false
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Logout",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1E2636))
                            .padding(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Penyimpanan Perangkat",
                                color = Color(0xFFE2E8F0),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = storageInfo.formattedSummary,
                                color = Color(0xFF38BDF8),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { storageInfo.ratio },
                            color = Color(0xFF38BDF8),
                            trackColor = Color(0xFF334155),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = "Ketik untuk mencari aplikasi...",
                                color = Color(0xFF94A3B8),
                                fontSize = 13.sp
                            )
                        },
                        leadingIcon = {
                            Text(
                                text = "🔍",
                                fontSize = 15.sp,
                                color = Color(0xFF94A3B8)
                            )
                        },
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

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Semua Aplikasi (${filteredApps.size}) • Seret ikon desktop bebas",
                        color = Color(0xFFCBD5E1),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredApps, key = { it.packageName }) { app ->
                            val isPinned = desktopPackages.contains(app.packageName)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF1B2230))
                                    .clickable {
                                        launchApp(context, app.packageName)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    AppIconImage(drawable = app.icon, sizeDp = 34)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = app.label,
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isPinned) Color(0xFF0F766E) else Color(0xFF2563EB)
                                        )
                                        .clickable {
                                            if (isPinned) {
                                                desktopPackages.remove(app.packageName)
                                                iconOffsets.remove(app.packageName)
                                                saveDesktopPackages(context, desktopPackages)
                                                savePositions(context, iconOffsets)
                                                statusMessage = "Dihapus dari desktop: ${app.label}"
                                            } else if (desktopPackages.size >= MAX_DESKTOP_APPS) {
                                                statusMessage = "Maksimal $MAX_DESKTOP_APPS ikon di desktop. Tahan lama ikon desktop untuk melepas."
                                            } else {
                                                val idx = desktopPackages.size
                                                desktopPackages.add(app.packageName)
                                                if (!iconOffsets.containsKey(app.packageName)) {
                                                    iconOffsets[app.packageName] = Pair(
                                                        (idx % 4) * 215f,
                                                        (idx / 4) * 255f + 24f
                                                    )
                                                }
                                                saveDesktopPackages(context, desktopPackages)
                                                savePositions(context, iconOffsets)
                                                statusMessage = "Ditambahkan ke desktop: ${app.label}"
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = if (isPinned) "Di Desktop" else "+ Desktop",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Kursor Panah Windows di atas layar
        if (isCursorVisible) {
            WindowsCursorPointer(
                modifier = Modifier
                    .zIndex(50f)
                    .offset {
                        IntOffset(
                            x = cursorOffset.x.roundToInt(),
                            y = cursorOffset.y.roundToInt()
                        )
                    }
            )
        }

        // Taskbar Windows 11 Style + Kontrol Kursor
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(56.dp)
                .background(Color(0xE60B101B))
                .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .padding(horizontal = 8.dp)
                .zIndex(40f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isStartOpen) Color(0xFF2563EB) else Color(0xFF172554))
                    .clickable { isStartOpen = !isStartOpen }
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Box(modifier = Modifier.size(6.dp).background(Color(0xFF38BDF8), RoundedCornerShape(1.5.dp)))
                        Box(modifier = Modifier.size(6.dp).background(Color(0xFF60A5FA), RoundedCornerShape(1.5.dp)))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Box(modifier = Modifier.size(6.dp).background(Color(0xFF60A5FA), RoundedCornerShape(1.5.dp)))
                        Box(modifier = Modifier.size(6.dp).background(Color(0xFF38BDF8), RoundedCornerShape(1.5.dp)))
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "START",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Trackpad geser kursor + tombol Klik + toggle kursor
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .width(86.dp)
                        .height(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1E293B))
                        .border(1.dp, Color(0x3338BDF8), RoundedCornerShape(8.dp))
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                isCursorVisible = true
                                val maxX = (size.width * 4f).coerceAtLeast(300f)
                                val maxY = (size.height * 18f).coerceAtLeast(600f)
                                cursorOffset = Offset(
                                    x = (cursorOffset.x + dragAmount.x * 1.4f).coerceIn(0f, maxX),
                                    y = (cursorOffset.y + dragAmount.y * 1.4f).coerceIn(0f, maxY)
                                )
                            }
                        }
                ) {
                    Text(
                        text = "🖱️ Geser",
                        color = Color(0xFFBAE6FD),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF2563EB))
                        .clickable {
                            isCursorVisible = true
                            dispatchVirtualTap(rootView, cursorOffset.x, cursorOffset.y)
                        }
                        .padding(horizontal = 10.dp)
                ) {
                    Text(
                        text = "Klik",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isCursorVisible) Color(0xFF0F766E) else Color(0xFF334155))
                        .clickable { isCursorVisible = !isCursorVisible }
                        .padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = if (isCursorVisible) "➤" else "✕",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // System Tray: Baterai, Jam & Tanggal
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "${batteryLevel}%",
                    color = Color(0xFFE2E8F0),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = currentTime,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = currentDate,
                        color = Color(0xFFCBD5E1),
                        fontSize = 9.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun WindowsCursorPointer(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(28.dp)) {
        val path = Path().apply {
            moveTo(2f, 2f)
            lineTo(22f, 15f)
            lineTo(13f, 16.5f)
            lineTo(18f, 25.5f)
            lineTo(13.5f, 27.5f)
            lineTo(8.5f, 18.5f)
            lineTo(2f, 23f)
            close()
        }
        drawPath(path = path, color = Color.White)
        drawPath(path = path, color = Color.Black, style = Stroke(width = 2.2f))
    }
}

private fun dispatchVirtualTap(targetView: android.view.View, x: Float, y: Float) {
    try {
        val now = SystemClock.uptimeMillis()
        val downEvent = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, x, y, 0)
        val upEvent = MotionEvent.obtain(now, now + 45L, MotionEvent.ACTION_UP, x, y, 0)
        targetView.dispatchTouchEvent(downEvent)
        targetView.dispatchTouchEvent(upEvent)
        downEvent.recycle()
        upEvent.recycle()
    } catch (_: Exception) {
    }
}

@Composable
private fun FirstTimeLoginScreen(
    initialName: String,
    onLoginSuccess: (String, String) -> Unit
) {
    var nameInput by remember { mutableStateOf(initialName) }
    var pinInput by remember { mutableStateOf("") }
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
                        text = "W11",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Login Pertama Kali",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Siapkan profil pengguna untuk memulai Launchwin",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = {
                        nameInput = it
                        errorMessage = null
                    },
                    label = { Text("Nama Pengguna", color = Color(0xFF94A3B8)) },
                    placeholder = { Text("Contoh: Admin", color = Color(0xFF64748B)) },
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

                OutlinedTextField(
                    value = pinInput,
                    onValueChange = {
                        pinInput = it
                        errorMessage = null
                    },
                    label = { Text("PIN / Sandi (Opsional)", color = Color(0xFF94A3B8)) },
                    placeholder = { Text("Masukkan PIN jika diperlukan", color = Color(0xFF64748B)) },
                    singleLine = true,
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

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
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
                        val cleanName = nameInput.trim()
                        if (cleanName.isEmpty()) {
                            errorMessage = "Nama pengguna wajib diisi untuk login pertama kali."
                        } else {
                            onLoginSuccess(cleanName, pinInput.trim())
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
                        text = "Masuk ke Launchwin",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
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
private fun AppIconImage(drawable: Drawable, sizeDp: Int) {
    val bitmap = remember(drawable) {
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

private fun isFirstLoginCompleted(context: Context): Boolean {
    return try {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_FIRST_LOGIN_DONE, false)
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

private fun saveFirstLogin(context: Context, name: String, pin: String) {
    try {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_USER_NAME, name)
            .putString(KEY_USER_PIN, pin)
            .putBoolean(KEY_FIRST_LOGIN_DONE, true)
            .apply()
    } catch (_: Exception) {
    }
}

private fun resetFirstLogin(context: Context) {
    try {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_FIRST_LOGIN_DONE, false)
            .apply()
    } catch (_: Exception) {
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
