package com.wenodh.wenova

import android.Manifest
import android.content.pm.PackageManager
import android.content.pm.LauncherApps
import android.content.pm.ShortcutInfo
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Process
import android.text.format.DateFormat
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusable
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.graphics.drawable.toBitmap
import com.wenodh.wenova.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class PendingFocusLaunch(
    val id: Int,
    val appLabel: String,
    val seconds: Int,
    val launch: () -> Unit
)

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val horizontalContentPadding = responsiveContentPadding(screenWidthDp).dp
    val hapticFeedback = LocalHapticFeedback.current
    val preferences = remember(context) { LauncherPreferences(context) }
    val favorites by preferences.favorites.collectAsState(initial = emptySet())
    val favoriteOrder by preferences.favoriteOrder.collectAsState(initial = emptyList())
    val mode by preferences.mode.collectAsState(initial = LauncherMode.MINIMAL)
    val themeMode by preferences.themeMode.collectAsState(initial = ThemeMode.SYSTEM)
    val themeStyle by preferences.themeStyle.collectAsState(initial = ThemeStyle.CLASSIC)
    val activity = remember(context) {
        var current: Context? = context
        while (current != null && current !is android.app.Activity && current is ContextWrapper) {
            current = current.baseContext
        }
        current as? android.app.Activity
    }
    val isLightAppearance = MaterialTheme.colorScheme.background.luminance() > 0.5f

    DisposableEffect(activity, mode) {
        val window = activity?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        val originalStatusBarColor = window?.statusBarColor
        val originalNavigationBarColor = window?.navigationBarColor
        val originalLightNavigation = controller?.isAppearanceLightNavigationBars
        if (window != null && controller != null) {
            if (mode == LauncherMode.RETRO) {
                WindowCompat.setDecorFitsSystemWindows(window, false)
                window.statusBarColor = android.graphics.Color.TRANSPARENT
                window.navigationBarColor = android.graphics.Color.TRANSPARENT
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.statusBars())
                controller.show(WindowInsetsCompat.Type.navigationBars())
            } else {
                controller.show(WindowInsetsCompat.Type.statusBars())
                controller.show(WindowInsetsCompat.Type.navigationBars())
            }
        }
        onDispose {
            if (window != null && controller != null) {
                controller.show(WindowInsetsCompat.Type.statusBars())
                controller.show(WindowInsetsCompat.Type.navigationBars())
                controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_DEFAULT
                originalStatusBarColor?.let { window.statusBarColor = it }
                originalNavigationBarColor?.let { window.navigationBarColor = it }
                originalLightNavigation?.let { controller.isAppearanceLightNavigationBars = it }
                WindowCompat.setDecorFitsSystemWindows(window, true)
            }
        }
    }
    SideEffect {
        if (mode == LauncherMode.RETRO) {
            activity?.window?.let { window ->
                window.navigationBarColor = if (isLightAppearance) android.graphics.Color.rgb(241, 245, 240)
                    else android.graphics.Color.rgb(16, 23, 20)
                WindowCompat.getInsetsController(window, window.decorView)
                    .isAppearanceLightNavigationBars = isLightAppearance
            }
        }
    }
    val onboardingCompleted by preferences.onboardingCompleted.collectAsState(initial = null)
    val gridView by preferences.gridView.collectAsState(initial = true)
    val appSortMode by preferences.appSortMode.collectAsState(initial = AppSortMode.NAME_ASC)
    val appOrder by preferences.appOrder.collectAsState(initial = emptyList())
    val dashboardCards by preferences.dashboardCards.collectAsState(initial = DEFAULT_DASHBOARD_CARDS)
    val reminders by preferences.reminders.collectAsState(initial = emptyList())
    val focusSession by preferences.focusSession.collectAsState(initial = FocusSession())
    val weatherCity by preferences.weatherCity.collectAsState(initial = "")
    val minimalIconSize by preferences.minimalIconSize.collectAsState(initial = 56)
    val minimalCompact by preferences.minimalCompact.collectAsState(initial = false)
    val swipeUpToApps by preferences.swipeUpToApps.collectAsState(initial = true)
    val swipeDownToSearch by preferences.swipeDownToSearch.collectAsState(initial = true)
    val retroNumberShortcuts by preferences.retroNumberShortcuts.collectAsState(initial = emptyMap())
    val retroKeySoundsEnabled by preferences.retroKeySoundsEnabled.collectAsState(initial = false)
    val retroKeyHapticsEnabled by preferences.retroKeyHapticsEnabled.collectAsState(initial = true)
    val retroHapticIntensity by preferences.retroHapticIntensity.collectAsState(initial = 255)
    val focusDelayEnabled by preferences.focusDelayEnabled.collectAsState(initial = false)
    val focusDelaySeconds by preferences.focusDelaySeconds.collectAsState(initial = 5)
    val focusDelayPackages by preferences.focusDelayPackages.collectAsState(initial = emptySet())
    val focusDelayAllowImmediateBypass by preferences.focusDelayAllowImmediateBypass.collectAsState(initial = true)
    val savedProfiles by preferences.profiles.collectAsState(initial = emptyList())
    val activeProfileId by preferences.activeProfileId.collectAsState(initial = null)
    val searchFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()
    var clockTick by remember { mutableStateOf(System.currentTimeMillis()) }
    val minimalDate = remember(clockTick, context) {
        DateFormat.getLongDateFormat(context).format(java.util.Date(clockTick))
            .uppercase(java.util.Locale.getDefault())
    }
    val minimalTime = remember(clockTick, context) {
        DateFormat.getTimeFormat(context).format(java.util.Date(clockTick))
    }
    var apps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
    LaunchedEffect(apps, retroNumberShortcuts) {
        val installedPackages = apps.mapTo(mutableSetOf()) { it.packageName }
        retroNumberShortcuts.filterValues { it !in installedPackages }.keys.forEach { digit ->
            preferences.setRetroNumberShortcut(digit, null)
        }
    }
    var query by rememberSaveable { mutableStateOf("") }
    var t9Query by rememberSaveable { mutableStateOf("") }
    var showAllApps by rememberSaveable { mutableStateOf(false) }
    var showFavoriteManager by rememberSaveable { mutableStateOf(false) }
    var showMinimalSettings by rememberSaveable { mutableStateOf(false) }
    var showAppearanceSettings by rememberSaveable { mutableStateOf(false) }
    var showLauncherSettings by rememberSaveable { mutableStateOf(false) }
    var showFocusDelayApps by rememberSaveable { mutableStateOf(false) }
    var pendingFocusLaunch by remember { mutableStateOf<PendingFocusLaunch?>(null) }
    var focusLaunchSequence by remember { mutableStateOf(0) }
    var remainingFocusSeconds by remember { mutableStateOf(5) }
    var showWidgets by rememberSaveable { mutableStateOf(false) }
    var showMediaControls by rememberSaveable { mutableStateOf(false) }
    var showProfiles by rememberSaveable { mutableStateOf(false) }
    var showFirstRunSetup by rememberSaveable { mutableStateOf(false) }
    var firstRunMode by rememberSaveable { mutableStateOf(LauncherMode.MINIMAL.name) }
    var showAppSortDialog by rememberSaveable { mutableStateOf(false) }
    var showAppOrderManager by rememberSaveable { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(apps, focusDelayPackages, loading) {
        if (!loading && apps.isNotEmpty()) {
            val installedPackages = apps.mapTo(mutableSetOf()) { it.packageName }
            val remaining = focusDelayPackages.intersect(installedPackages)
            if (remaining != focusDelayPackages) preferences.setFocusDelayPackages(remaining)
        }
    }
    var pendingBackupRestore by remember { mutableStateOf<String?>(null) }
    val backupExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) scope.launch {
            runCatching {
                val backup = preferences.createBackup()
                withContext(Dispatchers.IO) {
                    val output = context.contentResolver.openOutputStream(uri)
                        ?: error("Could not create the backup file.")
                    output.bufferedWriter(Charsets.UTF_8).use { it.write(backup) }
                }
            }.onSuccess {
                Toast.makeText(context, "WENOVA backup saved", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(context, it.message ?: "Backup could not be saved", Toast.LENGTH_LONG).show()
            }
        }
    }
    val backupImportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    val input = context.contentResolver.openInputStream(uri)
                        ?: error("Could not open the selected backup.")
                    input.bufferedReader(Charsets.UTF_8).use { it.readText() }
                }
            }.onSuccess { pendingBackupRestore = it }
                .onFailure { Toast.makeText(context, it.message ?: "Backup could not be opened", Toast.LENGTH_LONG).show() }
        }
    }

    suspend fun refreshApps() {
        apps = withContext(Dispatchers.IO) { AppCatalog(context.packageManager).load() }
        loading = false
    }
    LaunchedEffect(Unit) {
        preferences.migrateLegacyFlowMode()
        refreshApps()
    }
    LaunchedEffect(mode) {
        if (mode == LauncherMode.MINIMAL) {
            while (true) {
                delay(30_000L)
                clockTick = System.currentTimeMillis()
            }
        }
    }
    LaunchedEffect(onboardingCompleted, mode) {
        if (onboardingCompleted == false) {
            firstRunMode = mode.name
            showFirstRunSetup = true
        }
    }

    DisposableEffect(context) {
        val filter = android.content.IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context?, intent: Intent?) {
                if (intent?.action == Intent.ACTION_PACKAGE_REMOVED &&
                    intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)
                ) return
                scope.launch { refreshApps() }
            }
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }

    val orderedApps = remember(apps, appSortMode, appOrder) { sortInstalledApps(apps, appSortMode, appOrder) }
    val filteredApps = remember(orderedApps, query) { rankAppSearch(orderedApps, query) }
    val t9Apps = remember(apps, t9Query) { T9Engine.filter(apps, t9Query) }
    val favoriteApps = remember(apps, favorites, favoriteOrder) {
        val orderedPackages = orderedFavoritePackages(favorites, favoriteOrder, apps.map { it.packageName })
        val appsByPackage = apps.associateBy { it.packageName }
        orderedPackages.mapNotNull(appsByPackage::get)
    }
    val visibleApps = when {
        mode == LauncherMode.RETRO -> t9Apps
        query.isNotBlank() -> filteredApps
        showAllApps -> filteredApps
        else -> favoriteApps
    }
    // Minimal is list-first; invert the stored preference so the default remains a list.
    val displayGridView = !gridView

    // WENOVA is the Android Home task. Handle Back consistently instead of allowing
    // the root Home activity to finish and be recreated by the system launcher resolver.
    // Nested destinations (for example Retro pages) install their own, more specific
    // BackHandlers; at the home root Back is intentionally a no-op.
    BackHandler(enabled = true) {
        if (mode == LauncherMode.MINIMAL && (showAllApps || query.isNotBlank())) {
            keyboardController?.hide()
            query = ""
            if (showAllApps) showAllApps = false
        }
    }
    val letters = remember(visibleApps, query) {
        if (visibleApps.size < 2) emptyList()
        else visibleApps.mapNotNull { it.label.firstOrNull()?.uppercaseChar() }
            .filter { it in 'A'..'Z' }.distinct().sorted()
    }
    val gridState = rememberLazyGridState()
    val listState = rememberLazyListState()

    // New Minimal searches and destination changes should always show the first result.
    LaunchedEffect(mode, query, showAllApps, displayGridView) {
        if (mode == LauncherMode.MINIMAL) {
            if (displayGridView) gridState.scrollToItem(0) else listState.scrollToItem(0)
        }
    }

    fun requestFocusLaunch(appLabel: String, packageName: String, launch: () -> Unit) {
        if (shouldDelayAppLaunch(focusDelayEnabled, focusDelayPackages, packageName)) {
            focusLaunchSequence += 1
            pendingFocusLaunch = PendingFocusLaunch(focusLaunchSequence, appLabel, focusDelaySeconds, launch)
            remainingFocusSeconds = focusDelaySeconds
        } else {
            launch()
        }
    }

    LaunchedEffect(pendingFocusLaunch?.id) {
        val pending = pendingFocusLaunch ?: return@LaunchedEffect
        remainingFocusSeconds = pending.seconds
        while (remainingFocusSeconds > 0 && pendingFocusLaunch?.id == pending.id) {
            delay(1_000)
            remainingFocusSeconds = (remainingFocusSeconds - 1).coerceAtLeast(0)
        }
        if (pendingFocusLaunch?.id == pending.id) {
            pendingFocusLaunch = null
            pending.launch()
        }
    }

    fun launchApp(app: InstalledApp) {
        requestFocusLaunch(app.label, app.packageName) {
            try {
                val intent = context.packageManager.getLaunchIntentForPackage(app.packageName)
                if (intent != null) context.startActivity(intent)
                else Toast.makeText(context, "This app cannot be opened directly", Toast.LENGTH_SHORT).show()
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(context, "App is no longer available", Toast.LENGTH_SHORT).show()
                scope.launch { refreshApps() }
            }
        }
    }

    fun openAppInfo(app: InstalledApp) {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", app.packageName, null))
            )
        }.onFailure {
            Toast.makeText(context, "App details are unavailable", Toast.LENGTH_SHORT).show()
        }
    }

    fun requestUninstall(app: InstalledApp) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_DELETE, Uri.parse("package:" + app.packageName)))
        }.onFailure {
            Toast.makeText(context, "Uninstall is unavailable for this app", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchShortcut(shortcut: ShortcutInfo) {
        requestFocusLaunch(shortcut.shortLabel?.toString()?.takeIf(String::isNotBlank) ?: "app", shortcut.`package`) {
            runCatching {
                val launcherApps = context.getSystemService(LauncherApps::class.java)
                    ?: throw IllegalStateException("Launcher shortcuts are unavailable")
                launcherApps.startShortcut(shortcut, null, null)
            }.onFailure {
                Toast.makeText(context, "This shortcut is unavailable", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .animateContentSize()
            .then(if (mode == LauncherMode.RETRO) Modifier else
                Modifier.wrapContentWidth(Alignment.CenterHorizontally).widthIn(max = 840.dp))
            .windowInsetsPadding(if (mode == LauncherMode.RETRO) WindowInsets.navigationBars else WindowInsets.safeDrawing)
            .then(if (mode == LauncherMode.RETRO) Modifier else Modifier.padding(horizontal = horizontalContentPadding))
            .pointerInput(mode, showAllApps, swipeUpToApps, swipeDownToSearch) {
                if (mode == LauncherMode.MINIMAL && !showAllApps) {
                    var totalDrag = 0f
                    detectVerticalDragGestures(
                        onVerticalDrag = { _, amount -> totalDrag += amount },
                        onDragEnd = {
                            when {
                                totalDrag < -72f && swipeUpToApps -> { query = ""; showAllApps = true }
                                totalDrag > 72f && swipeDownToSearch -> {
                                    query = ""
                                    searchFocusRequester.requestFocus()
                                    keyboardController?.show()
                                }
                            }
                            totalDrag = 0f
                        },
                        onDragCancel = { totalDrag = 0f }
                    )
                }
            }
    ) {
        if (mode == LauncherMode.RETRO) {
            RetroFeaturePhoneScreen(
                apps = apps,
                favoriteApps = favoriteApps,
                loading = loading,
                onLaunch = ::launchApp,
                onToggleFavorite = { app ->
                    scope.launch { preferences.toggleFavorite(app.packageName, favorites) }
                },
                homeStyle = mode,
                focusDelayEnabled = focusDelayEnabled,
                focusDelaySeconds = focusDelaySeconds,
                focusDelayAppCount = focusDelayPackages.size,
                focusDelayAllowImmediateBypass = focusDelayAllowImmediateBypass,
                onHomeStyleChange = { option ->
                    scope.launch { preferences.setMode(option) }
                    showAllApps = false
                    query = ""
                    t9Query = ""
                },
                onFocusDelayEnabledChange = { enabled -> scope.launch { preferences.setFocusDelayEnabled(enabled) } },
                onFocusDelaySecondsChange = { seconds -> scope.launch { preferences.setFocusDelaySeconds(seconds) } },
                onOpenFocusDelayApps = { showFocusDelayApps = true },
                onFocusDelayBypassChange = { enabled -> scope.launch { preferences.setFocusDelayAllowImmediateBypass(enabled) } },
                onKeySoundsChange = { enabled -> scope.launch { preferences.setRetroKeySoundsEnabled(enabled) } },
                onKeyHapticsChange = { enabled -> scope.launch { preferences.setRetroKeyHapticsEnabled(enabled) } },
                onHapticIntensityChange = { value -> scope.launch { preferences.setRetroHapticIntensity(value) } },
                onOpenAndroidHomeSettings = {
                    runCatching { context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) }.onFailure {
                        runCatching { context.startActivity(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)) }
                            .onFailure { Toast.makeText(context, "Open Android Settings > Default apps > Home app to choose WENOVA", Toast.LENGTH_LONG).show() }
                    }
                },
                onOpenAppearanceSettings = { showAppearanceSettings = true },
                onOpenProfiles = { showProfiles = true },
                onOpenWidgets = { showWidgets = true },
                onOpenMediaControls = { showMediaControls = true },
                numberShortcuts = retroNumberShortcuts,
                keySoundsEnabled = retroKeySoundsEnabled,
                keyHapticsEnabled = retroKeyHapticsEnabled,
                hapticIntensity = retroHapticIntensity,
                onAssignNumberShortcut = { app, digit -> scope.launch { preferences.setRetroNumberShortcut(digit, app.packageName) } },
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
        } else {
        if (mode == LauncherMode.MINIMAL) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 22.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    minimalDate,
                    style = MaterialTheme.typography.labelMedium,
                    letterSpacing = 1.15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    minimalTime,
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = minimalClockFontSize(
                            screenWidthDp,
                            LocalConfiguration.current.fontScale
                        ).sp
                    ),
                    fontWeight = FontWeight.Light,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false
                )
            }
        } else {
            Spacer(Modifier.height(22.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "WENOVA",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(onClick = { showLauncherSettings = true }) {
                    Icon(Icons.Filled.Settings, contentDescription = "Launcher settings")
                }
            }
            Spacer(Modifier.height(if (mode == LauncherMode.RETRO) 4.dp else 12.dp))
        }
        if (mode == LauncherMode.MINIMAL) {
            Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Search,
                        contentDescription = "Search apps",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(14.dp))
                    Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text("Search apps", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            modifier = Modifier.fillMaxWidth().focusRequester(searchFocusRequester)
                                .semantics { contentDescription = "Search installed apps" },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                query = ""
                                searchFocusRequester.requestFocus()
                                keyboardController?.show()
                            }
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
            }
        }

        if (mode == LauncherMode.RETRO) {
            Spacer(Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = Color(0xFF17251C),
                contentColor = Color(0xFFE2F2C5)
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("T9 SEARCH", style = MaterialTheme.typography.titleMedium,
                                fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp, color = Color(0xFFE2F2C5))
                        }
                        Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFF2B4432)) {
                            Text("OFFLINE", Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace, color = Color(0xFFB8D69B))
                        }
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFB7C99A)
                    ) {
                        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("ENTER APP CODE", style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace, letterSpacing = 1.4.sp,
                                color = Color(0xFF40553A))
                            Text(t9Query.ifEmpty { "········" },
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontFamily = FontFamily.Monospace, letterSpacing = 5.sp
                                ), color = Color(0xFF1D2D1D))
                            Text(
                                if (t9Query.isEmpty()) "TYPE A NAME WITH THE KEYPAD"
                                else "${t9Apps.size} MATCHES  /  TAP OPEN TO LAUNCH",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF40553A)
                            )
                        }
                    }
                    T9Keypad(
                        onDigit = { digit -> if (t9Query.length < 16) t9Query += digit },
                        onBackspace = { if (t9Query.isNotEmpty()) t9Query = t9Query.dropLast(1) },
                        onClear = { t9Query = "" }
                    )
                    Button(
                        onClick = { t9Apps.firstOrNull()?.let(::launchApp) },
                        enabled = t9Apps.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB7C99A),
                            contentColor = Color(0xFF1D2D1D),
                            disabledContainerColor = Color(0xFF354638),
                            disabledContentColor = Color(0xFF9AB58A)
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            t9Apps.firstOrNull()?.let { "OPEN ${it.label.uppercase()}" } ?: "TYPE TO FIND AN APP",
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (mode == LauncherMode.SMART) {
            SmartDashboard(favoriteApps = favoriteApps, cards = dashboardCards, onCardsChanged = { cards -> scope.launch { preferences.setDashboardCards(cards) } }, reminders = reminders, onRemindersChanged = { items -> scope.launch { preferences.setReminders(items) } }, focusSession = focusSession, onFocusSessionChanged = { session -> scope.launch { preferences.setFocusSession(session) } }, weatherCity = weatherCity, onWeatherCityChanged = { city -> scope.launch { preferences.setWeatherCity(city) } }, onLaunch = ::launchApp, modifier = Modifier.weight(1f))
        } else {
        if (mode == LauncherMode.MINIMAL && query.isBlank() && !showAllApps) {
            Spacer(Modifier.height(22.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "FAVOURITES",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelMedium,
                    letterSpacing = 1.35.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(
                    onClick = { showFavoriteManager = true },
                    enabled = favoriteApps.isNotEmpty()
                ) { Text("EDIT") }
            }
            if (favoriteApps.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Your favourites will appear here.", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "Open All apps and add the apps you use most.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = { showAllApps = true }) { Text("Browse apps") }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(favoriteApps, key = InstalledApp::packageName) { app ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .heightIn(min = 58.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "Open " + app.label
                                    role = Role.Button
                                }
                                .clickable { launchApp(app) }
                                .padding(horizontal = 4.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                app.label,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "›",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { showAllApps = true }) { Text("ALL APPS  ↑") }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { showLauncherSettings = true }) { Text("SETTINGS") }
            }
        }

        if (loading) {
            Text("Loading apps…", Modifier.padding(top = 20.dp))
        } else if (mode == LauncherMode.MINIMAL && query.isBlank() && !showAllApps) {
            Spacer(Modifier.weight(1f))
        } else if (visibleApps.isEmpty()) {
            if (mode == LauncherMode.MINIMAL) {
                Column(
                    modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        if (query.isNotBlank()) "No apps match “" + query + "”." else "No launchable apps found.",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (query.isNotBlank()) {
                        Text(
                            "Check the spelling or clear your search to see all apps again.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = {
                                query = ""
                                searchFocusRequester.requestFocus()
                                keyboardController?.show()
                            }
                        ) { Text("CLEAR SEARCH") }
                    } else if (showAllApps) {
                        TextButton(onClick = { showAllApps = false }) { Text("BACK TO HOME") }
                    }
                    Spacer(Modifier.weight(1f))
                }
            } else {
                Text(
                    if (mode == LauncherMode.RETRO && t9Query.isNotEmpty()) "No apps match this T9 sequence." else if (query.isNotBlank()) "No apps match “" + query + "”." else "No launchable apps found.",
                    Modifier.padding(top = 20.dp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                )
                Spacer(Modifier.weight(1f))
            }
        } else {
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        when {
                            mode == LauncherMode.RETRO -> "MATCHING APPS  ·  ${visibleApps.size}"
                            query.isNotBlank() -> "SEARCH RESULTS  ·  ${visibleApps.size}"
                            else -> "ALL APPS  ·  ${visibleApps.size}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (mode == LauncherMode.MINIMAL && showAllApps) {
                    TextButton(onClick = { showAllApps = false }) { Text("HOME") }
                }
                if (mode == LauncherMode.MINIMAL && showAllApps) {
                    TextButton(onClick = { showAppSortDialog = true }) { Text("SORT") }
                }
                if (mode == LauncherMode.MINIMAL) {
                    IconButton(onClick = { showLauncherSettings = true }) {
                        Icon(Icons.Filled.Settings, contentDescription = "Launcher settings")
                    }
                }
                TextButton(onClick = { scope.launch { preferences.setGridView(!gridView) } }) {
                    Text(if (displayGridView) "LIST VIEW" else "GRID VIEW")
                }
            }
            if (displayGridView) {
                Row(Modifier.weight(1f).fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = appGridCellWidth(screenWidthDp, minimalCompact).dp),
                        state = gridState,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(appGridSpacing(screenWidthDp, mode == LauncherMode.MINIMAL && minimalCompact).dp),
                        verticalArrangement = Arrangement.spacedBy(appGridSpacing(screenWidthDp, mode == LauncherMode.MINIMAL && minimalCompact).dp)
                    ) {
                        items(visibleApps, key = InstalledApp::packageName) { app ->
                            AppGridItem(
                                app = app,
                                isFavorite = app.packageName in favorites,
                                onClick = { launchApp(app) },
                                onFavoriteClick = {
                                    scope.launch { preferences.toggleFavorite(app.packageName, favorites) }
                                },
                                onAppInfo = { openAppInfo(app) },
                                onUninstall = { requestUninstall(app) },
                                onShortcut = ::launchShortcut,
                                iconSize = minimalIconSize.dp,
                                showLabel = true,
                                compact = minimalCompact,
                            )
                        }
                    }
                    if (letters.isNotEmpty()) {
                        AlphabetRail(letters) { letter ->
                            scope.launch {
                                val index = visibleApps.indexOfFirst {
                                    it.label.firstOrNull()?.uppercaseChar() == letter
                                }
                                if (index >= 0) gridState.animateScrollToItem(index)
                            }
                        }
                    }
                }
            } else {
                Row(Modifier.weight(1f).fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(visibleApps, key = InstalledApp::packageName) { app ->
                            AppRow(
                                app = app,
                                isFavorite = app.packageName in favorites,
                                onClick = { launchApp(app) },
                                onFavoriteClick = {
                                    scope.launch { preferences.toggleFavorite(app.packageName, favorites) }
                                },
                                onAppInfo = { openAppInfo(app) },
                                onUninstall = { requestUninstall(app) },
                                onShortcut = ::launchShortcut,
                                iconSize = minimalIconSize.dp,
                                showLabel = true,
                                textOnly = true
                            )
                        }
                    }
                    if (letters.isNotEmpty()) {
                        AlphabetRail(letters) { letter ->
                            scope.launch {
                                val index = visibleApps.indexOfFirst {
                                    it.label.firstOrNull()?.uppercaseChar() == letter
                                }
                                if (index >= 0) listState.animateScrollToItem(index)
                            }
                        }
                    }
                }
            }
        }
        }

        Spacer(Modifier.height(12.dp))
        }
    }
    if (showFirstRunSetup) {
        FirstRunSetupDialog(
            selectedMode = firstRunMode,
            onModeSelected = { firstRunMode = it },
            onSetDefault = {
                runCatching { context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) }
                    .onFailure {
                        runCatching { context.startActivity(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)) }
                            .onFailure {
                                Toast.makeText(context, "Open Android Settings to choose WENOVA as your Home app", Toast.LENGTH_LONG).show()
                            }
                    }
            },
            onContinue = {
                val selected = runCatching { LauncherMode.valueOf(firstRunMode) }.getOrDefault(LauncherMode.MINIMAL)
                scope.launch {
                    preferences.setOnboardingCompleted(true)
                    preferences.setMode(selected)
                }
                showFirstRunSetup = false
            },
            onDismiss = {
                scope.launch { preferences.setOnboardingCompleted(true) }
                showFirstRunSetup = false
            }
        )
    }
    if (showLauncherSettings) {
        AlertDialog(
            onDismissRequest = { showLauncherSettings = false },
            title = { Text("Settings") },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text("HOME STYLE", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary)
                    LauncherMode.values().forEach { option ->
                        TextButton(
                            onClick = {
                                scope.launch { preferences.setMode(option) }
                                showAllApps = false
                                query = ""
                                t9Query = ""
                                showLauncherSettings = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                if (option == mode) "✓  ${option.name.lowercase().replaceFirstChar { it.uppercase() }}"
                                else option.name.lowercase().replaceFirstChar { it.uppercase() },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    HorizontalDivider()
                    Text("FOCUS DELAY", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary)
                    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Pause before selected apps")
                            Text("Adds a short moment before opening chosen apps", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = focusDelayEnabled,
                            onCheckedChange = { scope.launch { preferences.setFocusDelayEnabled(it) } })
                    }
                    if (focusDelayEnabled) {
                        Text("DELAY DURATION", modifier = Modifier.padding(start = 8.dp, top = 4.dp),
                            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            FOCUS_DELAY_OPTIONS_SECONDS.forEach { seconds ->
                                TextButton(
                                    onClick = { scope.launch { preferences.setFocusDelaySeconds(seconds) } },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(if (focusDelaySeconds == seconds) "✓ ${seconds}s" else "${seconds}s")
                                }
                            }
                        }
                        TextButton(onClick = { showLauncherSettings = false; showFocusDelayApps = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Choose apps (${focusDelayPackages.size} selected)", modifier = Modifier.fillMaxWidth())
                        }
                        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Allow Open now")
                                Text("Let me bypass the countdown immediately", style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = focusDelayAllowImmediateBypass,
                                onCheckedChange = { scope.launch { preferences.setFocusDelayAllowImmediateBypass(it) } })
                        }
                        Text("Only launches started inside WENOVA are delayed.", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (mode == LauncherMode.RETRO) {
                        HorizontalDivider()
                        Text("RETRO KEY FEEDBACK", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) { Text("Key sounds"); Text("Use Android system click effects", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                            Switch(checked = retroKeySoundsEnabled, onCheckedChange = { scope.launch { preferences.setRetroKeySoundsEnabled(it) } })
                        }
                        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) { Text("Key vibration"); Text("Use tactile feedback for Retro controls", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                            Switch(checked = retroKeyHapticsEnabled, onCheckedChange = { scope.launch { preferences.setRetroKeyHapticsEnabled(it) } })
                        }
                        Text("VIBRATION INTENSITY", modifier = Modifier.padding(start = 8.dp, top = 4.dp),
                            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(120 to "Light", 190 to "Medium", 255 to "Strong").forEach { (value, label) ->
                                TextButton(onClick = { scope.launch { preferences.setRetroHapticIntensity(value) } },
                                    modifier = Modifier.weight(1f), enabled = retroKeyHapticsEnabled) {
                                    Text(if (retroHapticIntensity == value) "✓ $label" else label)
                                }
                            }
                        }
                        Text("Stronger settings use the maximum vibration amplitude supported by your phone.",
                            modifier = Modifier.padding(horizontal = 8.dp),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(onClick = {
                            runCatching { context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) }.onFailure {
                                runCatching { context.startActivity(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)) }
                                    .onFailure { Toast.makeText(context, "Open Android Settings > Default apps > Home app to choose WENOVA", Toast.LENGTH_LONG).show() }
                            }
                        }, modifier = Modifier.fillMaxWidth()) {
                            Text("Default launcher options", modifier = Modifier.fillMaxWidth())
                        }
                    }
                    HorizontalDivider()
                    TextButton(onClick = { showLauncherSettings = false; showAppearanceSettings = true },
                        modifier = Modifier.fillMaxWidth()) { Text("Appearance & backup", modifier = Modifier.fillMaxWidth()) }
                    if (mode == LauncherMode.MINIMAL) {
                        TextButton(onClick = { showLauncherSettings = false; showMinimalSettings = true },
                            modifier = Modifier.fillMaxWidth()) { Text("Minimal layout", modifier = Modifier.fillMaxWidth()) }
                    }
                    TextButton(onClick = { showLauncherSettings = false; showProfiles = true },
                        modifier = Modifier.fillMaxWidth()) { Text("Profiles", modifier = Modifier.fillMaxWidth()) }
                    TextButton(onClick = { showLauncherSettings = false; showWidgets = true },
                        modifier = Modifier.fillMaxWidth()) { Text("Widgets", modifier = Modifier.fillMaxWidth()) }
                    TextButton(onClick = { showLauncherSettings = false; showMediaControls = true },
                        modifier = Modifier.fillMaxWidth()) { Text("Media controls", modifier = Modifier.fillMaxWidth()) }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLauncherSettings = false }) { Text("Done") }
            }
        )
    }
    if (showFocusDelayApps) {
        FocusDelayAppsDialog(
            apps = apps,
            selectedPackages = focusDelayPackages,
            onSave = { selected -> scope.launch { preferences.setFocusDelayPackages(selected) } },
            onDismiss = { showFocusDelayApps = false }
        )
    }
    pendingFocusLaunch?.let { pending ->
        FocusDelayCountdownDialog(
            appLabel = pending.appLabel,
            remainingSeconds = remainingFocusSeconds,
            allowImmediateBypass = focusDelayAllowImmediateBypass,
            retroMode = mode == LauncherMode.RETRO,
            onCancel = { pendingFocusLaunch = null },
            onOpenNow = {
                pendingFocusLaunch = null
                pending.launch()
            }
        )
    }
    if (showAppearanceSettings) {
        ThemeSettingsDialog(
            selected = themeMode,
            selectedStyle = themeStyle,
            onSelect = { selected -> scope.launch { preferences.setThemeMode(selected) } },
            onStyleSelect = { selected -> scope.launch { preferences.setThemeStyle(selected) } },
            onExportBackup = {
                val stamp = java.text.SimpleDateFormat("yyyyMMdd-HHmm", java.util.Locale.US).format(java.util.Date())
                backupExportLauncher.launch("wenova-backup-$stamp.json")
            },
            onImportBackup = { backupImportLauncher.launch(arrayOf("application/json", "text/json", "text/plain")) },
            onDismiss = { showAppearanceSettings = false }
        )
    }
    if (showProfiles) {
        LauncherProfilesDialog(
            profiles = savedProfiles,
            activeProfileId = activeProfileId,
            onSave = { name -> scope.launch { runCatching { preferences.saveProfile(name) }.onFailure { Toast.makeText(context, it.message ?: "Profile could not be saved", Toast.LENGTH_LONG).show() } } },
            onApply = { id -> scope.launch { runCatching { preferences.applyProfile(id) }.onSuccess { showAllApps = false; query = ""; t9Query = ""; Toast.makeText(context, "Profile applied", Toast.LENGTH_SHORT).show() }.onFailure { Toast.makeText(context, it.message ?: "Profile could not be applied", Toast.LENGTH_LONG).show() } } },
            onRename = { id, name -> scope.launch { runCatching { preferences.renameProfile(id, name) }.onFailure { Toast.makeText(context, it.message ?: "Profile could not be renamed", Toast.LENGTH_LONG).show() } } },
            onDelete = { id -> scope.launch { preferences.deleteProfile(id) } },
            onDismiss = { showProfiles = false }
        )
    }
    if (showWidgets) {
        WidgetsDialog(onDismiss = { showWidgets = false })
    }
    if (showMediaControls) {
        MediaControlsDialog(onDismiss = { showMediaControls = false })
    }
    if (pendingBackupRestore != null) {
        AlertDialog(
            onDismissRequest = { pendingBackupRestore = null },
            title = { Text("Restore WENOVA settings?") },
            text = {
                Text("This replaces the current WENOVA preferences with the selected backup, including favourites, mode, appearance, dashboard layout and reminders. Installed apps are not changed.")
            },
            confirmButton = {
                TextButton(onClick = {
                    val backup = pendingBackupRestore
                    pendingBackupRestore = null
                    if (backup != null) scope.launch {
                        runCatching { preferences.restoreBackup(backup) }
                            .onSuccess { Toast.makeText(context, "WENOVA settings restored", Toast.LENGTH_LONG).show() }
                            .onFailure { Toast.makeText(context, it.message ?: "Backup could not be restored", Toast.LENGTH_LONG).show() }
                    }
                }) { Text("Restore settings") }
            },
            dismissButton = { TextButton(onClick = { pendingBackupRestore = null }) { Text("Cancel") } }
        )
    }
    if (showMinimalSettings) {
        MinimalCustomizationDialog(
            iconSize = minimalIconSize, compact = minimalCompact,
            swipeUpToApps = swipeUpToApps, swipeDownToSearch = swipeDownToSearch,
            onIconSizeChanged = { scope.launch { preferences.setMinimalIconSize(it) } },
            onCompactChanged = { scope.launch { preferences.setMinimalCompact(it) } },
            onSwipeUpChanged = { scope.launch { preferences.setSwipeUpToApps(it) } },
            onSwipeDownChanged = { scope.launch { preferences.setSwipeDownToSearch(it) } },
            onDismiss = { showMinimalSettings = false }
        )
    }
    if (showAppSortDialog) {
        AppSortDialog(
            selected = appSortMode,
            onSelect = { selected -> scope.launch { preferences.setAppSortMode(selected) } },
            onManageCustomOrder = { showAppSortDialog = false; showAppOrderManager = true },
            onDismiss = { showAppSortDialog = false }
        )
    }
    if (showAppOrderManager) {
        AppOrderManagerDialog(
            apps = orderedApps,
            onMove = { index, offset ->
                val updated = moveItem(orderedApps.map { it.packageName }, index, offset)
                scope.launch { preferences.setAppOrder(updated) }
            },
            onDismiss = { showAppOrderManager = false }
        )
    }
    if (showFavoriteManager) {
        FavoriteManagerDialog(
            apps = favoriteApps,
            onMove = { index, offset ->
                val updated = moveItem(favoriteApps.map { it.packageName }, index, offset)
                scope.launch { preferences.setFavoriteOrder(updated) }
            },
            onRemove = { app -> scope.launch { preferences.toggleFavorite(app.packageName, favorites) } },
            onDismiss = { showFavoriteManager = false }
        )
    }
}



@Composable
private fun FirstRunSetupDialog(
    selectedMode: String,
    onModeSelected: (String) -> Unit,
    onSetDefault: () -> Unit,
    onContinue: () -> Unit,
    onDismiss: () -> Unit
) {
    val modes = listOf(
        Triple(LauncherMode.MINIMAL, "Minimal", "Keep your home screen calm with favourites."),
        Triple(LauncherMode.RETRO, "Retro", "Find apps with a tactile keypad and T9 search."),
        Triple(LauncherMode.SMART, "Smart", "See useful daily information at a glance.")
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Welcome to WENOVA")
                Text(
                    "One launcher. Three ways to use your phone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Choose your starting experience", style = MaterialTheme.typography.labelLarge)
                modes.forEach { (mode, label, description) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onModeSelected(mode.name) }.padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedMode == mode.name,
                            onClick = { onModeSelected(mode.name) }
                        )
                        Column(Modifier.weight(1f)) {
                            Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            Text(
                                description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f)
                            )
                        }
                    }
                }
                HorizontalDivider()
                Text(
                    "To use WENOVA whenever you press Home, choose it as your default launcher in Android settings. You can also do this later.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                )
            }
        },
        confirmButton = {
            Column(horizontalAlignment = Alignment.End) {
                Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
                    Text("Start using WENOVA")
                }
                TextButton(onClick = onSetDefault) {
                    Text("Set as default launcher")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Not now") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LauncherProfilesDialog(
    profiles: List<LauncherProfile>,
    activeProfileId: String?,
    onSave: (String) -> Unit,
    onApply: (String) -> Unit,
    onRename: (String, String) -> Unit,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var newName by rememberSaveable { mutableStateOf("") }
    var renameId by rememberSaveable { mutableStateOf<String?>(null) }
    var renameName by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Launcher profiles") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Save this setup or switch between saved layouts. Profiles include mode, appearance, app ordering, favourites presentation and Smart dashboard layout. Your installed apps and actual favourite membership are not changed.")
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it.take(32) },
                    label = { Text("New profile name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { onSave(newName); newName = "" },
                    enabled = newName.isNotBlank() && profiles.size < 12,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (profiles.size >= 12) "PROFILE LIMIT REACHED" else "SAVE CURRENT SETUP") }
                if (profiles.isEmpty()) {
                    Text("No saved profiles yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                profiles.forEach { profile ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(profile.name, fontWeight = FontWeight.SemiBold)
                                    Text("${profile.mode.name.lowercase().replaceFirstChar { it.uppercase() }} · ${profile.themeMode.name.lowercase()} · ${profile.themeStyle.name.lowercase().replace("_", " ")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (activeProfileId == profile.id) {
                                    Text("LAST APPLIED", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            if (renameId == profile.id) {
                                OutlinedTextField(
                                    value = renameName,
                                    onValueChange = { renameName = it.take(32) },
                                    label = { Text("Rename profile") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                    TextButton(onClick = { renameId = null }) { Text("Cancel") }
                                    TextButton(onClick = { onRename(profile.id, renameName); renameId = null }) { Text("Save name") }
                                }
                            } else {
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    TextButton(onClick = { onApply(profile.id) }) { Text("APPLY") }
                                    TextButton(onClick = { renameId = profile.id; renameName = profile.name }) { Text("RENAME") }
                                    TextButton(onClick = { onDelete(profile.id) }) { Text("DELETE") }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } }
    )
}

@Composable
private fun ThemeSettingsDialog(
    selected: ThemeMode,
    selectedStyle: ThemeStyle,
    onSelect: (ThemeMode) -> Unit,
    onStyleSelect: (ThemeStyle) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onDismiss: () -> Unit
) {
    val styles = listOf(
        Triple(ThemeStyle.CLASSIC, "Classic", "WENOVA's familiar clean look. Uses Android wallpaper colours in Follow device mode."),
        Triple(ThemeStyle.LIQUID_GLASS, "Liquid Glass", "Translucent, layered surfaces with cool highlights and soft contrast."),
        Triple(ThemeStyle.AMOLED, "AMOLED", "Deep black backgrounds designed for OLED screens."),
        Triple(ThemeStyle.CLASSIC_PIXEL, "Classic Pixel", "A crisp, playful palette inspired by classic pixel interfaces."),
        Triple(ThemeStyle.SOFT, "Soft", "Warm, muted colours with a gentler visual tone.")
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Appearance") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("COLOUR MODE", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary)
                listOf(
                    Triple(ThemeMode.SYSTEM, "Follow device", "Follow Android light/dark mode and use wallpaper colours with Classic."),
                    Triple(ThemeMode.LIGHT, "Light", "Use the selected theme's light palette."),
                    Triple(ThemeMode.DARK, "Dark", "Use the selected theme's dark palette.")
                ).forEach { (theme, label, description) ->
                    Row(Modifier.fillMaxWidth().clickable { onSelect(theme) }, verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = selected == theme, onClick = { onSelect(theme) })
                        Column(Modifier.weight(1f)) {
                            Text(label, style = MaterialTheme.typography.bodyLarge)
                            Text(description, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                HorizontalDivider()
                Text("THEME STYLE", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary)
                styles.forEach { (style, label, description) ->
                    Row(Modifier.fillMaxWidth().clickable { onStyleSelect(style) },
                        verticalAlignment = Alignment.CenterVertically) {
                        ThemeStylePreview(style)
                        RadioButton(selected = selectedStyle == style, onClick = { onStyleSelect(style) })
                        Column(Modifier.weight(1f)) {
                            Text(label, style = MaterialTheme.typography.bodyLarge)
                            Text(description, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (selectedStyle == ThemeStyle.LIQUID_GLASS) {
                    Text("Liquid Glass uses translucent colour layers and subtle outlines. Blur strength depends on Android rendering and is intentionally kept lightweight.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                HorizontalDivider()
                Text("BACKUP & RESTORE", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary)
                Text("Your colour mode and theme style are included in WENOVA backups.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedButton(onClick = onExportBackup, modifier = Modifier.fillMaxWidth()) {
                    Text("EXPORT SETTINGS")
                }
                OutlinedButton(onClick = onImportBackup, modifier = Modifier.fillMaxWidth()) {
                    Text("RESTORE FROM BACKUP")
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } }
    )
}

@Composable
private fun ThemeStylePreview(style: ThemeStyle) {
    val (background, primary, surface) = when (style) {
        ThemeStyle.CLASSIC -> Triple(Color(0xFF263128), Color(0xFFA8EE65), Color(0xFFE7EEE4))
        ThemeStyle.LIQUID_GLASS -> Triple(Color(0xFF17283B), Color(0xFFB9D9FF), Color(0xBFFFFFFF))
        ThemeStyle.AMOLED -> Triple(Color.Black, Color(0xFFB6F28B), Color(0xFF171C17))
        ThemeStyle.CLASSIC_PIXEL -> Triple(Color(0xFF252A48), Color(0xFFB8C5FF), Color(0xFFE6E5F7))
        ThemeStyle.SOFT -> Triple(Color(0xFF352D36), Color(0xFFE8B9C9), Color(0xFFF0E5EB))
    }
    Box(
        Modifier.padding(end = 8.dp).size(width = 52.dp, height = 36.dp)
            .clip(RoundedCornerShape(9.dp)).background(background)
            .padding(5.dp)
    ) {
        Box(Modifier.fillMaxWidth(0.68f).fillMaxHeight(0.48f)
            .clip(RoundedCornerShape(4.dp)).background(primary))
        Box(Modifier.align(Alignment.BottomEnd).size(width = 17.dp, height = 11.dp)
            .clip(RoundedCornerShape(4.dp)).background(surface))
    }
}

@Composable
private fun AppSortDialog(
    selected: AppSortMode,
    onSelect: (AppSortMode) -> Unit,
    onManageCustomOrder: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sort apps") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    AppSortMode.NAME_ASC to "Name · A to Z",
                    AppSortMode.NAME_DESC to "Name · Z to A",
                    AppSortMode.CUSTOM to "Custom order"
                ).forEach { (mode, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = selected == mode, onClick = { onSelect(mode) })
                        Text(label, Modifier.weight(1f))
                    }
                }
                if (selected == AppSortMode.CUSTOM) {
                    TextButton(onClick = onManageCustomOrder) { Text("MANAGE CUSTOM ORDER") }
                    Text("Use Move up and Move down to arrange apps. New apps are added alphabetically at the end.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } }
    )
}

@Composable
private fun AppOrderManagerDialog(
    apps: List<InstalledApp>,
    onMove: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Custom app order") },
        text = {
            if (apps.isEmpty()) Text("No launchable apps found.")
            else LazyColumn(Modifier.heightIn(max = 440.dp)) {
                items(apps, key = InstalledApp::packageName) { app ->
                    val index = apps.indexOfFirst { it.packageName == app.packageName }
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(app.label, Modifier.weight(1f), maxLines = 2, style = MaterialTheme.typography.bodyMedium)
                        TextButton(enabled = index > 0, onClick = { onMove(index, -1) }) { Text("↑") }
                        TextButton(enabled = index < apps.lastIndex, onClick = { onMove(index, 1) }) { Text("↓") }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } }
    )
}

@Composable
private fun MinimalCustomizationDialog(
    iconSize: Int, compact: Boolean,
    swipeUpToApps: Boolean, swipeDownToSearch: Boolean,
    onIconSizeChanged: (Int) -> Unit, onCompactChanged: (Boolean) -> Unit,
    onSwipeUpChanged: (Boolean) -> Unit,
    onSwipeDownChanged: (Boolean) -> Unit, onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Customize Minimal") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("These options apply to the optional Grid view. The text list always shows app names.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Grid app icon size", style = MaterialTheme.typography.labelLarge)
                listOf(44 to "Small", 56 to "Medium", 68 to "Large").forEach { (size, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = iconSize == size, onClick = { onIconSizeChanged(size) })
                        Text(label, Modifier.weight(1f))
                    }
                }
                HorizontalDivider()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = compact, onCheckedChange = onCompactChanged); Text("Compact grid spacing")
                }
                HorizontalDivider()
                Text("Home gestures", style = MaterialTheme.typography.labelLarge)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = swipeUpToApps, onCheckedChange = onSwipeUpChanged); Text("Swipe up to open All apps")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = swipeDownToSearch, onCheckedChange = onSwipeDownChanged); Text("Swipe down to focus search")
                }
                Text("Gestures are active on the collapsed Minimal home surface only, so app-list scrolling is not intercepted.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } }
    )
}

@Composable
private fun FavoriteManagerDialog(
    apps: List<InstalledApp>,
    onMove: (Int, Int) -> Unit,
    onRemove: (InstalledApp) -> Unit,
    onDismiss: () -> Unit
) {
    val listState = rememberLazyListState()
    var dragOffset by remember { mutableStateOf(0f) }
    val latestApps by rememberUpdatedState(apps)
    val latestOnMove by rememberUpdatedState(onMove)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Manage favourites") },
        text = {
            if (apps.isEmpty()) {
                Text("No favourites yet. Add apps from All apps.")
            } else {
                Column(Modifier.heightIn(max = 420.dp)) {
                    Text("Drag the handle to reorder, or use the accessible move buttons. Changes save automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                    LazyColumn(state = listState) {
                        items(apps, key = InstalledApp::packageName) { app ->
                            val index = apps.indexOfFirst { it.packageName == app.packageName }
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(app.label, modifier = Modifier.weight(1f), maxLines = 2,
                                        style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        "⠿",
                                        modifier = Modifier
                                            .semantics { contentDescription = "Drag to reorder ${app.label}" }
                                            .pointerInput(app.packageName) {
                                                detectDragGestures(
                                                    onDragStart = { dragOffset = 0f },
                                                    onDragEnd = { dragOffset = 0f },
                                                    onDragCancel = { dragOffset = 0f },
                                                    onDrag = { change, amount ->
                                                        change.consume()
                                                        dragOffset += amount.y
                                                        val draggedInfo = listState.layoutInfo.visibleItemsInfo
                                                            .firstOrNull { it.key == app.packageName }
                                                        if (draggedInfo != null) {
                                                            val center = draggedInfo.offset + draggedInfo.size / 2f + dragOffset
                                                            val targetInfo = listState.layoutInfo.visibleItemsInfo.firstOrNull { item ->
                                                                item.key != app.packageName &&
                                                                    center >= item.offset && center <= item.offset + item.size
                                                            }
                                                            val targetPackage = targetInfo?.key as? String
                                                            val from = latestApps.indexOfFirst { it.packageName == app.packageName }
                                                            val to = latestApps.indexOfFirst { it.packageName == targetPackage }
                                                            if (from >= 0 && to >= 0 && from != to) {
                                                                latestOnMove(from, to - from)
                                                                dragOffset = 0f
                                                            }
                                                        }
                                                    }
                                                )
                                            }
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(enabled = index > 0, onClick = { onMove(index, -1) }) { Text("Move up") }
                                    TextButton(enabled = index < apps.lastIndex, onClick = { onMove(index, 1) }) { Text("Move down") }
                                    TextButton(onClick = { onRemove(app) }) { Text("Remove") }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } }
    )
}

@Composable
private fun T9Keypad(
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit
) {
    val hapticFeedback = LocalHapticFeedback.current
    val compactHeight = LocalConfiguration.current.screenHeightDp < 760
    val keyHeight = if (compactHeight) 64.dp else 72.dp
    val rowSpacing = if (compactHeight) 6.dp else 8.dp
    val keys = listOf(
        listOf("1" to "", "2" to "ABC", "3" to "DEF"),
        listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
        listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ"),
        listOf("*" to "CLEAR", "0" to "+", "⌫" to "DELETE")
    )
    Column(verticalArrangement = Arrangement.spacedBy(rowSpacing)) {
        keys.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(rowSpacing)) {
                row.forEach { (digit, letters) ->
                    Surface(
                        modifier = Modifier.weight(1f).height(keyHeight)
                            .semantics(mergeDescendants = true) {
                                contentDescription = when (digit) {
                                    "*" -> "Clear T9 search"
                                    "⌫" -> "Delete last T9 digit"
                                    else -> if (letters.isBlank()) digit else "$digit, $letters"
                                }
                                role = Role.Button
                            }.clickable {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            when (digit) {
                                "*" -> onClear()
                                "⌫" -> onBackspace()
                                else -> onDigit(digit)
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = if (digit == "*" || digit == "⌫") Color(0xFF3A563B) else Color(0xFF1D3025),
                        contentColor = Color(0xFFE2F2C5),
                        shadowElevation = 2.dp
                    ) {
                        Column(Modifier.fillMaxWidth().padding(vertical = 7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center) {
                            Text(digit, style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = FontFamily.Monospace), fontWeight = FontWeight.Bold)
                            if (letters.isNotEmpty()) Text(letters,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace, letterSpacing = 1.sp),
                                color = Color(0xFF9AB58A))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmartDashboard(
    favoriteApps: List<InstalledApp>,
    cards: List<String>,
    onCardsChanged: (List<String>) -> Unit,
    reminders: List<LocalReminder>,
    onRemindersChanged: (List<LocalReminder>) -> Unit,
    focusSession: FocusSession,
    onFocusSessionChanged: (FocusSession) -> Unit,
    weatherCity: String,
    onWeatherCityChanged: (String) -> Unit,
    onLaunch: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var now by remember { mutableStateOf(java.time.LocalDateTime.now()) }
    var focusNowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var weatherSnapshot by remember { mutableStateOf<WeatherSnapshot?>(null) }
    var weatherLoading by remember { mutableStateOf(false) }
    var weatherError by remember { mutableStateOf<String?>(null) }
    var weatherRefresh by remember { mutableIntStateOf(0) }
    var batteryPercent by remember { mutableStateOf<Int?>(null) }
    var charging by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }
    var reminderTitle by remember { mutableStateOf("") }
    var reminderDelayMinutes by remember { mutableIntStateOf(60) }
    var pendingReminder by remember { mutableStateOf<LocalReminder?>(null) }
    var editingReminder by remember { mutableStateOf<LocalReminder?>(null) }
    var notificationsAllowed by remember { mutableStateOf(Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notificationsAllowed = granted
        pendingReminder?.let { reminder ->
            val updated = if (editingReminder == null) reminders + reminder else reminders.map { if (it.id == editingReminder?.id) reminder else it }
            onRemindersChanged(updated.sortedBy(LocalReminder::dueAtMillis))
            ReminderNotifications.cancel(context, reminder.id)
            if (granted) ReminderNotifications.schedule(context, reminder)
            pendingReminder = null
            editingReminder = null
        }
    }
    var calendarPermissionGranted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED)
    }
    var calendarEvents by remember { mutableStateOf<List<CalendarEvent>>(emptyList()) }
    val calendarPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        calendarPermissionGranted = granted
        if (granted) onCardsChanged((cards + "calendar").distinct())
    }
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                calendarPermissionGranted = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.READ_CALENDAR
                ) == PackageManager.PERMISSION_GRANTED
                notificationsAllowed = Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(
                    context, Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(reminders, notificationsAllowed) {
        if (notificationsAllowed) reminders.filterNot(LocalReminder::completed)
            .filter { it.dueAtMillis > System.currentTimeMillis() }
            .forEach { ReminderNotifications.schedule(context, it) }
    }
    LaunchedEffect(focusSession.endsAtMillis) {
        if (focusSession.endsAtMillis != null) {
            while (true) {
                focusNowMillis = System.currentTimeMillis()
                val remaining = remainingFocusMillis(focusSession, focusNowMillis)
                if (remaining <= 0L) {
                    onFocusSessionChanged(focusSession.copy(endsAtMillis = null, remainingMillis = 0L))
                    break
                }
                delay(minOf(1_000L, remaining))
            }
        }
    }
    LaunchedEffect("weather" in cards, weatherCity, weatherRefresh) {
        if ("weather" in cards && weatherCity.isNotBlank()) {
            lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                weatherSnapshot = null
                while (true) {
                    weatherLoading = true
                    weatherError = null
                    try {
                        weatherSnapshot = withContext(Dispatchers.IO) { WeatherService.fetch(weatherCity) }
                    } catch (error: Exception) {
                        weatherError = error.message ?: "Weather is unavailable right now."
                    } finally {
                        weatherLoading = false
                    }
                    delay(30 * 60 * 1000L)
                }
            }
        } else {
            weatherSnapshot = null
            weatherError = null
            weatherLoading = false
        }
    }
    LaunchedEffect("calendar" in cards, calendarPermissionGranted) {
        if ("calendar" in cards && calendarPermissionGranted) {
            while (true) {
                calendarEvents = withContext(Dispatchers.IO) { CalendarEvents.loadUpcoming(context) }
                delay(5 * 60 * 1000L)
            }
        } else {
            calendarEvents = emptyList()
        }
    }
    LaunchedEffect(Unit) {
        while (true) { now = java.time.LocalDateTime.now(); delay(30_000) }
    }
    DisposableEffect(context) {
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        fun updateBattery(intent: Intent?) {
            if (intent == null) return
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            batteryPercent = if (level >= 0 && scale > 0) level * 100 / scale else null
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        }
        updateBattery(context.registerReceiver(null, filter))
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context?, intent: Intent?) { updateBattery(intent) }
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }
    val timeText = remember(now) { now.format(java.time.format.DateTimeFormatter.ofPattern("h:mm")) }
    val dateText = remember(now) { now.format(java.time.format.DateTimeFormatter.ofPattern("EEEE, d MMMM")) }

    Column(modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState()).animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    when (now.hour) { in 5..11 -> "GOOD MORNING"; in 12..16 -> "GOOD AFTERNOON"; in 17..21 -> "GOOD EVENING"; else -> "WINDING DOWN" },
                    style = MaterialTheme.typography.labelMedium, letterSpacing = 1.6.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text("Your day, at a glance.", style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold)
                Text(dateText, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            FilledTonalButton(onClick = { showSettings = true }, shape = RoundedCornerShape(50)) {
                Text("EDIT")
            }
        }
        if (cards.isEmpty()) Card(Modifier.fillMaxWidth().animateContentSize()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("A clear start.", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Add only the information that makes your day easier.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = { showSettings = true }) { Text("ADD DASHBOARD CARDS") }
            }
        }
        cards.forEach { card ->
            when (card) {
                "day" -> Card(Modifier.fillMaxWidth().animateContentSize().wenovaGlassSurface(RoundedCornerShape(28.dp)), shape = RoundedCornerShape(28.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("THE TIME IS YOURS", modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.labelMedium, letterSpacing = 1.4.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f))
                            Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.10f)) {
                                Text("TODAY", Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                        Text(timeText, style = MaterialTheme.typography.displayLarge,
                            fontWeight = FontWeight.Light, letterSpacing = (-2).sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(dateText, style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text("Make room for what matters.", style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.76f))
                    }
                }
                "battery" -> Card(Modifier.fillMaxWidth().animateContentSize().wenovaGlassSurface(RoundedCornerShape(22.dp)), shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("DEVICE POWER", style = MaterialTheme.typography.labelMedium,
                                letterSpacing = 1.2.sp, color = MaterialTheme.colorScheme.primary)
                            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(batteryPercent?.let { "$it%" } ?: "—",
                                    style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.SemiBold)
                                Text(if (charging) "Charging" else if (batteryPercent == null) "Status unavailable" else "Remaining",
                                    Modifier.padding(bottom = 5.dp), style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (batteryPercent != null) {
                                Box(Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)) {
                                    Box(Modifier.fillMaxWidth(batteryPercent!!.coerceIn(0, 100) / 100f)
                                        .fillMaxHeight().clip(RoundedCornerShape(50))
                                        .background(MaterialTheme.colorScheme.primary))
                                }
                            }
                        }
                        Spacer(Modifier.width(16.dp))
                        Text(if (charging) "⚡" else "▰", style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.primary)
                    }
                }
                "weather" -> WeatherDashboardCard(city = weatherCity, weather = weatherSnapshot, loading = weatherLoading, error = weatherError, onRefresh = { weatherRefresh++ }, onCityChanged = onWeatherCityChanged)
                "calendar" -> Card(Modifier.fillMaxWidth().animateContentSize().wenovaGlassSurface(RoundedCornerShape(22.dp)), shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("UPCOMING", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        when {
                            !calendarPermissionGranted -> {
                                Text("Allow calendar access to see your next events. WENOVA only reads events on this device.")
                                TextButton(onClick = { calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR) }) {
                                    Text("GRANT ACCESS")
                                }
                            }
                            calendarEvents.isEmpty() -> Text("No upcoming events in the next 7 days.",
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f))
                            else -> calendarEvents.take(5).forEach { event ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(event.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text(event.displayTime(), style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                    if (event.location.isNotBlank()) Text(event.location, style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                }
                            }
                        }
                    }
                }
                "focus" -> FocusSessionCard(
                    session = focusSession,
                    nowMillis = focusNowMillis,
                    onDurationSelected = { minutes -> onFocusSessionChanged(FocusSession(durationMinutes = minutes)) },
                    onStart = {
                        val remaining = remainingFocusMillis(focusSession, System.currentTimeMillis()).takeIf { it > 0L }
                            ?: focusSession.durationMinutes * 60_000L
                        onFocusSessionChanged(focusSession.copy(endsAtMillis = System.currentTimeMillis() + remaining, remainingMillis = remaining))
                    },
                    onPause = {
                        val remaining = remainingFocusMillis(focusSession, System.currentTimeMillis())
                        onFocusSessionChanged(focusSession.copy(endsAtMillis = null, remainingMillis = remaining))
                    },
                    onReset = { onFocusSessionChanged(FocusSession(durationMinutes = focusSession.durationMinutes)) }
                )
                "reminders" -> ReminderDashboardCard(
                    reminders = reminders,
                    onAdd = { editingReminder = null; reminderTitle = ""; reminderDelayMinutes = 60; showReminderDialog = true },
                    onEdit = { reminder ->
                        editingReminder = reminder
                        reminderTitle = reminder.title
                        val remainingMinutes = ((reminder.dueAtMillis - System.currentTimeMillis()) / 60_000L).toInt()
                        reminderDelayMinutes = listOf(15, 60, 1440).minBy { kotlin.math.abs(it - remainingMinutes) }
                        showReminderDialog = true
                    },
                    onComplete = { reminder ->
                        ReminderNotifications.cancel(context, reminder.id)
                        onRemindersChanged(reminders.map { if (it.id == reminder.id) it.copy(completed = !it.completed) else it })
                    },
                    onDelete = { reminder -> ReminderNotifications.cancel(context, reminder.id); onRemindersChanged(reminders.filterNot { it.id == reminder.id }) }
                )
                "favorites" -> Column(Modifier.animateContentSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("QUICK LAUNCH", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    if (favoriteApps.isEmpty()) Card(Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Text("Your favourite apps will appear here. Open All apps, long-press an app and add it to favourites.",
                            Modifier.padding(18.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                    } else LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(favoriteApps, key = InstalledApp::packageName) { app -> FavoriteChip(app) { onLaunch(app) } }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
    if (showSettings) AlertDialog(
        onDismissRequest = { showSettings = false },
        title = { Text("Customize dashboard") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Choose cards and change their order.")
                listOf("day" to "Date & time", "battery" to "Battery", "favorites" to "Favourite apps", "calendar" to "Calendar (optional)", "reminders" to "Reminders (local)", "focus" to "Focus session (offline)", "weather" to "Weather (online · manual city)").forEach { (id, label) ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = id in cards, onCheckedChange = { checked ->
                                if (id == "calendar" && checked && !calendarPermissionGranted) {
                                    calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
                                } else {
                                    onCardsChanged(if (checked) cards + id else cards - id)
                                }
                            })
                            Text(label, Modifier.weight(1f))
                        }
                        if (id in cards) {
                            Row(
                                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    enabled = cards.indexOf(id) > 0,
                                    onClick = {
                                        val i = cards.indexOf(id)
                                        onCardsChanged(cards.toMutableList().also { it.add(i - 1, it.removeAt(i)) })
                                    }
                                ) { Text("Move up") }
                                TextButton(
                                    enabled = cards.indexOf(id) < cards.lastIndex,
                                    onClick = {
                                        val i = cards.indexOf(id)
                                        onCardsChanged(cards.toMutableList().also { it.add(i + 1, it.removeAt(i)) })
                                    }
                                ) { Text("Move down") }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { showSettings = false }) { Text("Done") } },
        dismissButton = { TextButton(onClick = { onCardsChanged(DEFAULT_DASHBOARD_CARDS) }) { Text("Reset") } }
    )
    if (showReminderDialog) AlertDialog(
        onDismissRequest = { showReminderDialog = false },
        title = { Text(if (editingReminder == null) "New reminder" else "Edit reminder") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(value = reminderTitle, onValueChange = { reminderTitle = it },
                    label = { Text("What do you need to remember?") }, singleLine = true)
                Text("Remind me", style = MaterialTheme.typography.labelLarge)
                listOf(15 to "In 15 minutes", 60 to "In 1 hour", 1440 to "Tomorrow (same time)").forEach { (minutes, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = reminderDelayMinutes == minutes, onClick = { reminderDelayMinutes = minutes })
                        Text(label)
                    }
                }
                Text("Notifications are optional. The reminder stays saved on this device if permission is denied.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
            }
        },
        confirmButton = {
            TextButton(enabled = reminderTitle.isNotBlank(), onClick = {
                val reminder = editingReminder?.copy(title = reminderTitle.trim(), dueAtMillis = System.currentTimeMillis() + reminderDelayMinutes * 60_000L)
                    ?: LocalReminder(title = reminderTitle.trim(), dueAtMillis = System.currentTimeMillis() + reminderDelayMinutes * 60_000L)
                showReminderDialog = false
                reminderTitle = ""
                if (Build.VERSION.SDK_INT >= 33 && !notificationsAllowed) {
                    pendingReminder = reminder
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    val updated = if (editingReminder == null) reminders + reminder
                        else reminders.map { if (it.id == editingReminder?.id) reminder else it }
                    onRemindersChanged(updated.sortedBy(LocalReminder::dueAtMillis))
                    ReminderNotifications.cancel(context, reminder.id)
                    ReminderNotifications.schedule(context, reminder)
                    editingReminder = null
                }
            }) { Text("Save reminder") }
        },
        dismissButton = { TextButton(onClick = { showReminderDialog = false }) { Text("Cancel") } }
    )
}

@Composable
private fun ReminderDashboardCard(
    reminders: List<LocalReminder>,
    onAdd: () -> Unit,
    onEdit: (LocalReminder) -> Unit,
    onComplete: (LocalReminder) -> Unit,
    onDelete: (LocalReminder) -> Unit
) {
    val formatter = remember { java.time.format.DateTimeFormatter.ofPattern("EEE, d MMM · h:mm a") }
    Card(Modifier.fillMaxWidth().wenovaGlassSurface(RoundedCornerShape(22.dp)), shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("REMINDERS", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                TextButton(onClick = onAdd) { Text("+ ADD") }
            }
            val active = reminders.filterNot(LocalReminder::completed).sortedBy(LocalReminder::dueAtMillis)
            if (active.isEmpty()) Text("Nothing pending. Add a reminder to keep something on your radar.",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f))
            active.take(5).forEach { reminder ->
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = false, onCheckedChange = { onComplete(reminder) })
                        Column(Modifier.weight(1f)) {
                            Text(reminder.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(java.time.Instant.ofEpochMilli(reminder.dueAtMillis).atZone(java.time.ZoneId.systemDefault()).format(formatter),
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { onEdit(reminder) }) { Text("Edit") }
                        TextButton(onClick = { onDelete(reminder) }) { Text("Delete") }
                    }
                }
            }
            val completed = reminders.count(LocalReminder::completed)
            if (completed > 0) Text("$completed completed", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
        }
    }
}

@Composable
private fun WeatherDashboardCard(
    city: String,
    weather: WeatherSnapshot?,
    loading: Boolean,
    error: String?,
    onRefresh: () -> Unit,
    onCityChanged: (String) -> Unit
) {
    var editing by remember { mutableStateOf(false) }
    var cityDraft by remember(city) { mutableStateOf(city) }
    Card(Modifier.fillMaxWidth().wenovaGlassSurface(RoundedCornerShape(22.dp)), shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("WEATHER", Modifier.weight(1f), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                TextButton(onClick = { editing = true }) { Text(if (city.isBlank()) "SET CITY" else "CHANGE CITY") }
                if (city.isNotBlank()) TextButton(onClick = onRefresh, enabled = !loading) { Text("REFRESH") }
            }
            when {
                city.isBlank() -> Text("Choose a city to see current weather. WENOVA does not access your location.")
                loading && weather == null -> Text("Loading weather…")
                weather != null -> {
                    Text(weather.city, style = MaterialTheme.typography.titleSmall)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${weather.temperatureC}°", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Light)
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(weather.description, style = MaterialTheme.typography.titleMedium)
                            Text("Feels like ${weather.feelsLikeC}°C", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                        }
                    }
                    Text("Humidity ${weather.humidityPercent}%  ·  Wind ${weather.windKph} km/h",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                    Text("Updated ${java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault()).format(java.util.Date(weather.fetchedAtMillis))}",
                        style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
                }
            }
            if (error != null) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            Text("Weather by Open-Meteo · refreshes every 30 minutes · city only, no GPS",
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
        }
    }
    if (editing) AlertDialog(
        onDismissRequest = { editing = false },
        title = { Text("Weather location") },
        text = { OutlinedTextField(value = cityDraft, onValueChange = { cityDraft = it },
            label = { Text("City (e.g. Hyderabad)") }, singleLine = true) },
        confirmButton = { TextButton(enabled = cityDraft.isNotBlank(), onClick = {
            onCityChanged(cityDraft.trim()); editing = false; onRefresh()
        }) { Text("Save") } },
        dismissButton = { TextButton(onClick = { editing = false }) { Text("Cancel") } }
    )
}

@Composable
private fun FocusSessionCard(
    session: FocusSession,
    nowMillis: Long,
    onDurationSelected: (Int) -> Unit,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit
) {
    val remaining = remainingFocusMillis(session, nowMillis)
    val total = session.durationMinutes * 60_000L
    val minutes = remaining / 60_000L
    val seconds = (remaining / 1_000L) % 60L
    val isRunning = session.endsAtMillis != null
    val isComplete = !isRunning && remaining == 0L
    Card(
        Modifier.fillMaxWidth().wenovaGlassSurface(RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("FOCUS SESSION", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary)
                Text(if (isRunning) "IN PROGRESS" else if (isComplete) "COMPLETE" else "READY",
                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            }
            Text(
                "%02d:%02d".format(minutes, seconds),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Light,
                fontFamily = FontFamily.Monospace
            )
            Text(
                when {
                    isRunning -> "Stay with one task. Your timer keeps its place if you leave WENOVA."
                    isComplete -> "Session complete. Take a short break."
                    remaining < total -> "Paused · pick up where you left off."
                    else -> "A quiet block of time, just for you."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f)
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(15, 25, 45, 60).forEach { minutesPreset ->
                    TextButton(
                        enabled = !isRunning,
                        onClick = { onDurationSelected(minutesPreset) },
                        contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text("${minutesPreset}m",
                            color = if (session.durationMinutes == minutesPreset) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = if (isRunning) onPause else onStart) {
                    Text(if (isRunning) "Pause" else if (isComplete) "Start again" else if (remaining < total) "Resume" else "Start")
                }
                OutlinedButton(onClick = onReset) { Text("Reset") }
            }
            Text("Runs locally · no account, network or notification permission",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
        }
    }
}

@Composable
private fun AlphabetRail(letters: List<Char>, onLetterClick: (Char) -> Unit) {
    Column(
        modifier = Modifier.width(32.dp).heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        letters.forEach { letter ->
            Box(
                modifier = Modifier.fillMaxWidth().heightIn(min = 32.dp)
                    .clickable(onClickLabel = "Jump to ${letter} apps") { onLetterClick(letter) }
                    .semantics { contentDescription = "Jump to ${letter} apps" },
                contentAlignment = Alignment.Center
            ) {
                Text(letter.toString(), style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun AppRow(
    app: InstalledApp,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    onShortcut: (ShortcutInfo) -> Unit,
    iconSize: androidx.compose.ui.unit.Dp = 40.dp,
    showLabel: Boolean = true,
    textOnly: Boolean = false
) {
    val context = LocalContext.current
    val icon = remember(app.packageName) {
        runCatching { context.packageManager.getApplicationIcon(app.packageName).toBitmap(96, 96).asImageBitmap() }.getOrNull()
    }
    var menuExpanded by remember { mutableStateOf(false) }
    Box {
        Card(
            modifier = Modifier.fillMaxWidth().then(
                if (textOnly) Modifier else Modifier.wenovaGlassSurface(RoundedCornerShape(16.dp))
            ),
            shape = if (textOnly) RoundedCornerShape(0.dp) else RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (textOnly) Color.Transparent else MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Open ${app.label}"
                        stateDescription = if (isFavorite) "Favourite" else "Not a favourite"
                        role = Role.Button
                    }
                    .combinedClickable(onClick = onClick, onLongClick = { menuExpanded = true })
                    .padding(
                        start = if (textOnly) 4.dp else 14.dp,
                        end = 6.dp,
                        top = if (textOnly) 12.dp else 10.dp,
                        bottom = if (textOnly) 12.dp else 10.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!textOnly) AppIcon(icon, app.label, Modifier.size(iconSize))
                if (showLabel) Text(
                    app.label,
                    Modifier.weight(1f).padding(horizontal = if (textOnly) 4.dp else 14.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(onClick = onFavoriteClick) {
                    FavoriteIcon(isFavorite, app.label)
                }
            }
        }
        AppActionsMenu(
            app = app, isFavorite = isFavorite, expanded = menuExpanded,
            onDismiss = { menuExpanded = false },
            onFavorite = { menuExpanded = false; onFavoriteClick() },
            onInfo = { menuExpanded = false; onAppInfo() },
            onUninstall = { menuExpanded = false; onUninstall() },
            onShortcut = { shortcut -> menuExpanded = false; onShortcut(shortcut) }
        )
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun AppGridItem(
    app: InstalledApp,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    onShortcut: (ShortcutInfo) -> Unit,
    iconSize: androidx.compose.ui.unit.Dp = 52.dp,
    showLabel: Boolean = true,
    compact: Boolean = false,
) {
    val context = LocalContext.current
    val icon = remember(app.packageName) {
        runCatching { context.packageManager.getApplicationIcon(app.packageName).toBitmap(96, 96).asImageBitmap() }.getOrNull()
    }
    var menuExpanded by remember { mutableStateOf(false) }
    Box {
        Column(
            modifier = Modifier.fillMaxWidth()
                .semantics(mergeDescendants = true) {
                    contentDescription = "Open ${app.label}"
                    stateDescription = if (isFavorite) "Favourite" else "Not a favourite"
                    role = Role.Button
                }
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Color.Transparent
                )
                .combinedClickable(onClick = onClick, onLongClick = { menuExpanded = true })
                .padding(
                    horizontal = if (compact) 2.dp else 4.dp,
                    vertical = if (compact) 6.dp else 10.dp
                )
                .animateContentSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(if (compact) iconSize + 10.dp else iconSize + 18.dp)
                    .clip(RoundedCornerShape(if (compact) 18.dp else 22.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.62f)),
                contentAlignment = Alignment.Center
            ) {
                AppIcon(icon, app.label, Modifier.size(iconSize))
                if (isFavorite) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = "Favourite",
                        modifier = Modifier.align(Alignment.TopEnd).padding(5.dp).size(14.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            if (showLabel) Text(
                app.label, modifier = Modifier.padding(top = 6.dp).widthIn(max = 120.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        AppActionsMenu(
            app = app, isFavorite = isFavorite, expanded = menuExpanded,
            onDismiss = { menuExpanded = false },
            onFavorite = { menuExpanded = false; onFavoriteClick() },
            onInfo = { menuExpanded = false; onAppInfo() },
            onUninstall = { menuExpanded = false; onUninstall() },
            onShortcut = { shortcut -> menuExpanded = false; onShortcut(shortcut) }
        )
    }
}

@Composable
private fun AppActionsMenu(
    app: InstalledApp,
    isFavorite: Boolean,
    expanded: Boolean,
    onDismiss: () -> Unit,
    onFavorite: () -> Unit,
    onInfo: () -> Unit,
    onUninstall: () -> Unit,
    onShortcut: (ShortcutInfo) -> Unit
) {
    val context = LocalContext.current
    var shortcuts by remember(app.packageName) { mutableStateOf<List<ShortcutInfo>>(emptyList()) }
    LaunchedEffect(expanded, app.packageName) {
        if (!expanded || Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) {
            shortcuts = emptyList()
        } else {
            shortcuts = withContext(Dispatchers.IO) {
                runCatching {
                    val launcherApps = context.getSystemService(LauncherApps::class.java)
                    val query = LauncherApps.ShortcutQuery()
                        .setPackage(app.packageName)
                        .setQueryFlags(
                            LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                                LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                                LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED
                        )
                    launcherApps?.getShortcuts(query, Process.myUserHandle())
                        .orEmpty()
                        .filter { it.isEnabled && !it.shortLabel.isNullOrBlank() }
                        .distinctBy { it.id }
                        .take(4)
                }.getOrDefault(emptyList())
            }
        }
    }
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        if (shortcuts.isNotEmpty()) {
            Text(
                "SHORTCUTS",
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            shortcuts.forEach { shortcut ->
                DropdownMenuItem(
                    text = { Text(shortcut.shortLabel.toString(), maxLines = 1) },
                    onClick = { onShortcut(shortcut) }
                )
            }
            HorizontalDivider()
        }
        DropdownMenuItem(
            text = { Text(if (isFavorite) "Remove from favourites" else "Add to favourites") },
            onClick = onFavorite,
            leadingIcon = { Icon(Icons.Filled.Star, contentDescription = null) }
        )
        DropdownMenuItem(text = { Text("App info") }, onClick = onInfo)
        DropdownMenuItem(text = { Text("Uninstall") }, onClick = onUninstall)
    }
}

@Composable
private fun AppIcon(icon: androidx.compose.ui.graphics.ImageBitmap?, label: String, modifier: Modifier = Modifier) {
    if (icon != null) {
        Image(icon, contentDescription = label, modifier = modifier.clip(RoundedCornerShape(12.dp)))
    } else {
        Surface(modifier = modifier, shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)) {}
    }
}

@Composable
private fun FavoriteIcon(isFavorite: Boolean, label: String) {
    Icon(
        if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
        contentDescription = if (isFavorite) "Remove " + label + " from favourites" else "Add " + label + " to favourites",
        tint = if (isFavorite) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
    )
}

@Composable
private fun MinimalFavoriteTile(
    app: InstalledApp,
    iconSize: androidx.compose.ui.unit.Dp,
    showLabel: Boolean,
    compact: Boolean,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val icon = remember(app.packageName) {
        runCatching { context.packageManager.getApplicationIcon(app.packageName).toBitmap(96, 96).asImageBitmap() }.getOrNull()
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = "Open ${app.label}"
                role = Role.Button
            }
            .clickable(onClick = onClick)
            .animateContentSize(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.62f),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = if (compact) 12.dp else 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            AppIcon(icon, app.label, Modifier.size(iconSize.coerceAtMost(60.dp)))
            if (showLabel) {
                Text(app.label, style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface, maxLines = 2,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
    }
}

@Composable
private fun FavoriteChip(
    app: InstalledApp,
    iconSize: androidx.compose.ui.unit.Dp = 42.dp,
    showLabel: Boolean = true,
    compact: Boolean = false,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val icon = remember(app.packageName) {
        runCatching { context.packageManager.getApplicationIcon(app.packageName).toBitmap(96, 96).asImageBitmap() }.getOrNull()
    }
    Card(
        modifier = Modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            Modifier.padding(horizontal = if (compact) 10.dp else 16.dp, vertical = if (compact) 8.dp else 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppIcon(icon, app.label, Modifier.size(iconSize))
            if (showLabel) Text(app.label, Modifier.padding(top = 6.dp), style = MaterialTheme.typography.labelMedium)
        }
    }
}


internal fun minimalClockFontSize(screenWidthDp: Int, fontScale: Float): Float {
    val safeWidth = screenWidthDp.coerceAtLeast(240)
    val safeFontScale = fontScale.coerceAtLeast(1f)
    return minOf(68f, (safeWidth * 0.18f) / safeFontScale).coerceAtLeast(28f)
}
