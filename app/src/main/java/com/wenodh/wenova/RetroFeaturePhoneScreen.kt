package com.wenodh.wenova

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import android.widget.Toast
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.SoundEffectConstants
import android.view.KeyEvent as AndroidKeyEvent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wenodh.wenova.data.InstalledApp
import com.wenodh.wenova.data.LauncherMode
import com.wenodh.wenova.data.T9Engine
import com.wenodh.wenova.data.rankAppSearch
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private enum class RetroPage { HOME, MENU, ALL_APPS, FAVOURITES, RECENTS, SEARCH, DIALER, SETTINGS, NOW_PLAYING }

private val RetroDark = Color(0xFF101714)
private val RetroDarkSurface = Color(0xFF1C2921)
private val RetroDarkKey = Color(0xFF26362B)
private val RetroDarkFocus = Color(0xFF344A39)
private val RetroDarkAccent = Color(0xFFB9E8C0)
private val RetroDarkText = Color(0xFFE5F5E7)
private val RetroDarkMuted = Color(0xFFA7C9AE)
private val RetroLight = Color(0xFFF1F5F0)
private val RetroLightKey = Color(0xFFE1E9E0)
private val RetroLightFocus = Color(0xFFCBDCCB)
private val RetroLightAccent = Color(0xFF245533)
private val RetroLightText = Color(0xFF17231A)
private val RetroLightMuted = Color(0xFF526455)

// Crisp, low-radius geometry gives Retro a pixel-era identity without sacrificing touch targets.
private val RetroPixelShape = RoundedCornerShape(4.dp)
private val RetroPixelKeyShape = RoundedCornerShape(3.dp)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RetroFeaturePhoneScreen(
    apps: List<InstalledApp>,
    favoriteApps: List<InstalledApp>,
    loading: Boolean,
    onLaunch: (InstalledApp) -> Unit,
    onToggleFavorite: (InstalledApp) -> Unit,
    homeStyle: LauncherMode = LauncherMode.RETRO,
    focusDelayEnabled: Boolean = false,
    focusDelaySeconds: Int = 5,
    focusDelayAppCount: Int = 0,
    focusDelayAllowImmediateBypass: Boolean = true,
    retroKeySoundsEnabled: Boolean = false,
    retroKeyHapticsEnabled: Boolean = true,
    hapticIntensity: Int = 255,
    onHomeStyleChange: (LauncherMode) -> Unit = {},
    onFocusDelayEnabledChange: (Boolean) -> Unit = {},
    onFocusDelaySecondsChange: (Int) -> Unit = {},
    onOpenFocusDelayApps: () -> Unit = {},
    onFocusDelayBypassChange: (Boolean) -> Unit = {},
    onKeySoundsChange: (Boolean) -> Unit = {},
    onKeyHapticsChange: (Boolean) -> Unit = {},
    onHapticIntensityChange: (Int) -> Unit = {},
    onOpenAndroidHomeSettings: () -> Unit = {},
    onOpenAppearanceSettings: () -> Unit = {},
    onOpenProfiles: () -> Unit = {},
    onOpenWidgets: () -> Unit = {},
    onOpenMediaControls: () -> Unit = {},
    numberShortcuts: Map<String, String> = emptyMap(),
    keySoundsEnabled: Boolean = false,
    keyHapticsEnabled: Boolean = false,
    hapticIntensity: Int = 255,
    onAssignNumberShortcut: (InstalledApp, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    fun performKeyFeedback() {
        if (keyHapticsEnabled) {
            val systemHapticsEnabled = runCatching {
                Settings.System.getInt(
                    context.contentResolver,
                    Settings.System.HAPTIC_FEEDBACK_ENABLED,
                    1
                ) != 0
            }.getOrDefault(true)
            if (systemHapticsEnabled) {
                val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    context.getSystemService(VibratorManager::class.java)?.defaultVibrator
                } else {
                    context.getSystemService(Vibrator::class.java)
                }
                if (vibrator?.hasVibrator() == true) {
                    val pulse = if (vibrator.hasAmplitudeControl()) {
                        VibrationEffect.createOneShot(35L, hapticIntensity.coerceIn(120, 255))
                    } else {
                        VibrationEffect.createOneShot(30L, VibrationEffect.DEFAULT_AMPLITUDE)
                    }
                    vibrator.vibrate(pulse)
                } else {
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                }
            }
        }
        if (keySoundsEnabled) view.playSoundEffect(SoundEffectConstants.CLICK)
    }
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val compactHeight = LocalConfiguration.current.screenHeightDp < 760
    val background = if (isLight) RetroLight else RetroDark
    val keyColor = if (isLight) RetroLightKey else RetroDarkKey
    val focusedColor = if (isLight) RetroLightFocus else RetroDarkFocus
    val accent = if (isLight) RetroLightAccent else RetroDarkAccent
    val primaryText = if (isLight) RetroLightText else RetroDarkText
    val mutedText = if (isLight) RetroLightMuted else RetroDarkMuted
    var pageName by rememberSaveable { mutableStateOf(RetroPage.HOME.name) }
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    var query by rememberSaveable { mutableStateOf("") }
    var dialerNumber by rememberSaveable { mutableStateOf("") }
    var numericMode by rememberSaveable { mutableStateOf(false) }
    var keypadVisible by rememberSaveable { mutableStateOf(true) }
    var recentPackages by rememberSaveable { mutableStateOf(listOf<String>()) }
    var contextualApp by remember { mutableStateOf<InstalledApp?>(null) }
    var clock by remember { mutableStateOf(LocalDateTime.now()) }
    val keypadFocusRequester = remember { FocusRequester() }
    val page = runCatching { RetroPage.valueOf(pageName) }.getOrDefault(RetroPage.HOME)
    val contactPicker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val contactUri = result.data?.data
            if (contactUri != null) runCatching {
                context.contentResolver.query(contactUri, arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) dialerNumber = cursor.getString(0).orEmpty()
                        .filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
                }
            }
        }
    }
    fun openSystemDialer() {
        if (dialerNumber.isBlank()) {
            Toast.makeText(context, "Enter a phone number first", Toast.LENGTH_SHORT).show()
            return
        }
        runCatching {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", dialerNumber, null)))
        }.onFailure {
            Toast.makeText(context, "No phone dialler is available", Toast.LENGTH_SHORT).show()
        }
    }
    fun openContacts() {
        runCatching {
            contactPicker.launch(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI))
        }.onFailure {
            Toast.makeText(context, "No contacts app is available", Toast.LENGTH_SHORT).show()
        }
    }
    LaunchedEffect(Unit) {
        keypadFocusRequester.requestFocus()
        while (true) {
            clock = LocalDateTime.now()
            delay(30_000)
        }
    }

    val orderedApps = remember(apps) { apps.sortedBy { it.label.lowercase() } }
    val searchResults = remember(apps, query, numericMode) {
        if (query.isBlank()) emptyList()
        else if (numericMode) rankAppSearch(apps, query) else T9Engine.filter(apps, query)
    }
    val recents = remember(apps, recentPackages) {
        val byPackage = apps.associateBy(InstalledApp::packageName)
        recentPackages.mapNotNull(byPackage::get)
    }
    val pageItems = when (page) {
        RetroPage.MENU -> listOf("Now Playing", "All Apps", "Favourites", "Recent Apps", "Find", "Dialler", "Settings")
        RetroPage.ALL_APPS -> orderedApps.map(InstalledApp::label)
        RetroPage.FAVOURITES -> favoriteApps.map(InstalledApp::label)
        RetroPage.RECENTS -> recents.map(InstalledApp::label)
        RetroPage.SEARCH -> searchResults.map(InstalledApp::label)
        RetroPage.DIALER -> emptyList()
        RetroPage.SETTINGS -> emptyList()
        RetroPage.HOME, RetroPage.NOW_PLAYING -> emptyList()
    }
    val selectedApp = when (page) {
        RetroPage.ALL_APPS -> orderedApps.getOrNull(selectedIndex)
        RetroPage.FAVOURITES -> favoriteApps.getOrNull(selectedIndex)
        RetroPage.RECENTS -> recents.getOrNull(selectedIndex)
        RetroPage.SEARCH -> searchResults.getOrNull(selectedIndex)
        RetroPage.HOME -> favoriteApps.getOrNull(selectedIndex)
        else -> null
    }

    fun go(next: RetroPage) {
        pageName = next.name
        keypadVisible = next != RetroPage.ALL_APPS && next != RetroPage.NOW_PLAYING
        selectedIndex = 0
        if (next != RetroPage.SEARCH) {
            query = ""
            numericMode = false
        }
    }
    fun back() {
        when (page) {
            RetroPage.HOME -> Unit
            RetroPage.NOW_PLAYING -> go(RetroPage.MENU)
            RetroPage.MENU -> go(RetroPage.HOME)
            RetroPage.SEARCH -> if (query.isNotEmpty()) { query = ""; selectedIndex = 0 } else go(RetroPage.HOME)
            RetroPage.DIALER -> go(RetroPage.HOME)
            else -> go(RetroPage.MENU)
        }
    }
    BackHandler(enabled = contextualApp != null || page != RetroPage.HOME) {
        if (contextualApp != null) contextualApp = null else back()
    }
    contextualApp?.let { app ->
        AlertDialog(
            onDismissRequest = { contextualApp = null },
            title = { Text(app.label, maxLines = 1) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { contextualApp = null; onLaunch(app) }) { Text("Open app") }
                    TextButton(onClick = { contextualApp = null; onToggleFavorite(app) }) { Text("Toggle favourite") }
                    Text("Assign long-press shortcut")
                    Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                        (1..9).forEach { digit ->
                            TextButton(onClick = { onAssignNumberShortcut(app, digit.toString()); contextualApp = null }) { Text(digit.toString()) }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { contextualApp = null }) { Text("Close") } }
        )
    }

    fun enterSearch(digit: String) {
        if (page != RetroPage.SEARCH) {
            pageName = RetroPage.SEARCH.name
            keypadVisible = true
            query = ""
            numericMode = false
            selectedIndex = 0
        }
        if (query.length < 24) query += digit
        selectedIndex = 0
    }
    fun launchSelected(app: InstalledApp?) {
        if (app != null) {
            recentPackages = (listOf(app.packageName) + recentPackages.filterNot { it == app.packageName }).take(12)
            onLaunch(app)
        }
    }
    fun activate() {
        when (page) {
            RetroPage.HOME -> launchSelected(selectedApp)
            RetroPage.MENU -> when (selectedIndex) {
                0 -> go(RetroPage.NOW_PLAYING)
                1 -> go(RetroPage.ALL_APPS)
                2 -> go(RetroPage.FAVOURITES)
                3 -> go(RetroPage.RECENTS)
                4 -> go(RetroPage.SEARCH)
                5 -> go(RetroPage.DIALER)
                6 -> go(RetroPage.SETTINGS)
            }
            RetroPage.DIALER -> openSystemDialer()
            RetroPage.SETTINGS -> Unit
            RetroPage.SEARCH, RetroPage.ALL_APPS, RetroPage.FAVOURITES, RetroPage.RECENTS -> launchSelected(selectedApp)
            RetroPage.NOW_PLAYING -> Unit
        }
    }
    fun moveSelection(delta: Int) {
        val count = when (page) {
            RetroPage.MENU -> 7
            RetroPage.SETTINGS -> 0
            RetroPage.DIALER -> 0
            RetroPage.ALL_APPS -> orderedApps.size
            RetroPage.FAVOURITES -> favoriteApps.size
            RetroPage.RECENTS -> recents.size
            RetroPage.SEARCH -> searchResults.size
            RetroPage.HOME -> favoriteApps.size
            RetroPage.NOW_PLAYING -> 0
        }
        if (count > 0) selectedIndex = (selectedIndex + delta).coerceIn(0, count - 1)
    }

    Column(
        modifier = modifier.fillMaxSize().background(background)
            .focusRequester(keypadFocusRequester).focusable()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) false else when (event.nativeKeyEvent.keyCode) {
                    in AndroidKeyEvent.KEYCODE_0..AndroidKeyEvent.KEYCODE_9 -> { val digit = (event.nativeKeyEvent.keyCode - AndroidKeyEvent.KEYCODE_0).toString(); if (page == RetroPage.DIALER) dialerNumber = (dialerNumber + digit).take(24) else enterSearch(digit); true }
                    in AndroidKeyEvent.KEYCODE_NUMPAD_0..AndroidKeyEvent.KEYCODE_NUMPAD_9 -> { val digit = (event.nativeKeyEvent.keyCode - AndroidKeyEvent.KEYCODE_NUMPAD_0).toString(); if (page == RetroPage.DIALER) dialerNumber = (dialerNumber + digit).take(24) else enterSearch(digit); true }
                    AndroidKeyEvent.KEYCODE_DEL -> { if (page == RetroPage.DIALER) dialerNumber = dialerNumber.dropLast(1) else if (query.isNotEmpty()) query = query.dropLast(1); true }
                    AndroidKeyEvent.KEYCODE_STAR -> { if (page == RetroPage.DIALER && dialerNumber.length < 24) dialerNumber += "*" else if (page == RetroPage.SEARCH && query.isNotEmpty()) query = query.dropLast(1); true }
                    AndroidKeyEvent.KEYCODE_FORWARD_DEL -> { if (page == RetroPage.DIALER) dialerNumber = "" else query = ""; true }
                    AndroidKeyEvent.KEYCODE_POUND -> {
                        if (page == RetroPage.DIALER) { if (dialerNumber.length < 24) dialerNumber += "#" }
                        else {
                            if (page != RetroPage.SEARCH) { pageName = RetroPage.SEARCH.name; keypadVisible = true; query = ""; numericMode = true }
                            else numericMode = !numericMode
                            selectedIndex = 0
                        }
                        true
                    }
                    AndroidKeyEvent.KEYCODE_ESCAPE -> { back(); true }
                    AndroidKeyEvent.KEYCODE_DPAD_UP -> { moveSelection(-1); true }
                    AndroidKeyEvent.KEYCODE_DPAD_DOWN -> { moveSelection(1); true }
                    AndroidKeyEvent.KEYCODE_ENTER, AndroidKeyEvent.KEYCODE_NUMPAD_ENTER -> { activate(); true }
                    else -> false
                }
            },
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth()
                .background(if (isLight) Color.White else RetroDarkSurface, RetroPixelShape)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("WENOVA", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp, color = accent, modifier = Modifier.weight(1f))
                Text(clock.format(DateTimeFormatter.ofPattern("EEE, d MMM")),
                    fontSize = 11.sp, color = mutedText, fontFamily = FontFamily.Monospace)
                TextButton(
                    onClick = { performKeyFeedback(); keypadVisible = !keypadVisible },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                ) {
                    Text(if (keypadVisible) "HIDE" else "KEYPAD", fontSize = 9.sp,
                        color = accent, fontWeight = FontWeight.Bold,
                        modifier = Modifier.semantics {
                            contentDescription = if (keypadVisible) "Hide numeric keypad" else "Show numeric keypad"
                        })
                }
            }
            Spacer(Modifier.height(8.dp))
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                when (page) {
                    RetroPage.NOW_PLAYING -> {
                        RetroNowPlayingPanel(
                            accent = accent, primaryText = primaryText, mutedText = mutedText,
                            surfaceColor = if (isLight) RetroLightKey else RetroDark,
                            keyColor = keyColor
                        )
                    }
                    RetroPage.DIALER -> {
                        Text("PHONE", fontSize = 17.sp, fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace, color = primaryText)
                        Text(dialerNumber.ifBlank { "Enter number" }, fontSize = 25.sp,
                            letterSpacing = 1.sp, fontFamily = FontFamily.Monospace,
                            color = if (dialerNumber.isBlank()) mutedText else accent,
                            maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text("CALL OPENS THE SYSTEM DIALER", fontSize = 9.sp,
                            color = mutedText, fontFamily = FontFamily.Monospace)
                    }
                    RetroPage.HOME -> {
                        Text(clock.format(DateTimeFormatter.ofPattern("HH:mm")),
                            fontSize = 42.sp, lineHeight = 46.sp, fontWeight = FontWeight.Light,
                            fontFamily = FontFamily.Monospace, color = primaryText)
                        Text("READY", fontSize = 10.sp, letterSpacing = 2.sp,
                            color = mutedText, fontFamily = FontFamily.Monospace)
                        Text("FAVOURITES", fontSize = 10.sp, letterSpacing = 1.5.sp,
                            color = accent, fontWeight = FontWeight.Bold)
                        if (favoriteApps.isEmpty()) Text("Your favourite apps will appear here.",
                            fontSize = 13.sp, color = mutedText)
                        else favoriteApps.take(4).forEachIndexed { index, app ->
                            RetroListRow(app.label, selectedIndex == index, "APP",
                                onClick = { launchSelected(app) }, onLongClick = { contextualApp = app },
                                accent = accent, primaryText = primaryText, mutedText = mutedText,
                                focusedColor = focusedColor, onFeedback = ::performKeyFeedback)
                        }
                    }
                    RetroPage.MENU -> {
                        Text("MAIN MENU", fontSize = 19.sp, fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace, color = primaryText)
                        pageItems.forEachIndexed { index, label ->
                            RetroListRow(label, selectedIndex == index, "›",
                                onClick = { selectedIndex = index; activate() }, accent = accent,
                                primaryText = primaryText, mutedText = mutedText, focusedColor = focusedColor, onFeedback = ::performKeyFeedback)
                        }
                    }
                    RetroPage.SETTINGS -> {
                        RetroSettingsContent(
                            accent = accent, primaryText = primaryText, mutedText = mutedText,
                            keyColor = keyColor, focusedColor = focusedColor,
                            homeStyle = homeStyle,
                            focusDelayEnabled = focusDelayEnabled,
                            focusDelaySeconds = focusDelaySeconds,
                            focusDelayAppCount = focusDelayAppCount,
                            focusDelayAllowImmediateBypass = focusDelayAllowImmediateBypass,
                            keySoundsEnabled = retroKeySoundsEnabled,
                            keyHapticsEnabled = retroKeyHapticsEnabled,
                            hapticIntensity = hapticIntensity,
                            onHomeStyleChange = onHomeStyleChange,
                            onFocusDelayEnabledChange = onFocusDelayEnabledChange,
                            onFocusDelaySecondsChange = onFocusDelaySecondsChange,
                            onOpenFocusDelayApps = onOpenFocusDelayApps,
                            onFocusDelayBypassChange = onFocusDelayBypassChange,
                            onKeySoundsChange = onKeySoundsChange,
                            onKeyHapticsChange = onKeyHapticsChange,
                            onHapticIntensityChange = onHapticIntensityChange,
                            onOpenAndroidHomeSettings = onOpenAndroidHomeSettings,
                            onOpenAppearanceSettings = onOpenAppearanceSettings,
                            onOpenProfiles = onOpenProfiles,
                            onOpenWidgets = onOpenWidgets,
                            onOpenMediaControls = onOpenMediaControls
                        )
                    }
                    RetroPage.ALL_APPS, RetroPage.FAVOURITES, RetroPage.RECENTS, RetroPage.SEARCH -> {
                        Text(when (page) {
                            RetroPage.ALL_APPS -> "ALL APPS"
                            RetroPage.FAVOURITES -> "FAVOURITES"
                            RetroPage.RECENTS -> "RECENT APPS"
                            else -> if (numericMode) "NUMBER FIND" else "FIND APPS"
                        }, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace, color = primaryText)
                        if (page == RetroPage.SEARCH) {
                            Text(query.ifBlank { "········" }, fontSize = 24.sp,
                                letterSpacing = 3.sp, fontFamily = FontFamily.Monospace, color = accent)
                            Text(if (query.isBlank()) "TYPE TO FIND AN APP" else "${pageItems.size} MATCHES",
                                fontSize = 10.sp, color = mutedText, fontFamily = FontFamily.Monospace)
                        }
                        if (loading && page == RetroPage.ALL_APPS) Text("Loading apps…", color = mutedText)
                        else if (pageItems.isEmpty()) {
                            Text(when (page) {
                                RetroPage.FAVOURITES -> "No favourites yet. Add apps from All Apps."
                                RetroPage.RECENTS -> "Apps you open here will appear in Recent Apps."
                                RetroPage.SEARCH -> "No apps found. Edit or clear the search."
                                else -> "No apps available."
                            }, color = mutedText, fontSize = 12.sp)
                        } else pageItems.forEachIndexed { index, label ->
                            val app = when (page) {
                                RetroPage.ALL_APPS -> orderedApps.getOrNull(index)
                                RetroPage.FAVOURITES -> favoriteApps.getOrNull(index)
                                RetroPage.RECENTS -> recents.getOrNull(index)
                                RetroPage.SEARCH -> searchResults.getOrNull(index)
                                else -> null
                            }
                            RetroListRow(label, selectedIndex == index,
                                if (favoriteApps.any { it.packageName == app?.packageName }) "★" else "APP",
                                onClick = { selectedIndex = index; launchSelected(app) },
                                onLongClick = { app?.let { contextualApp = it } },
                                accent = accent, primaryText = primaryText, mutedText = mutedText,
                                focusedColor = focusedColor)
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(if (page == RetroPage.DIALER) "CONTACTS" else "MENU", color = mutedText, fontSize = 10.sp, fontFamily = FontFamily.Monospace,
                    modifier = Modifier.weight(1f).clickable(role = Role.Button) {
                        performKeyFeedback()
                        if (page == RetroPage.DIALER) openContacts() else go(RetroPage.MENU)
                    }
                        .semantics { contentDescription = if (page == RetroPage.DIALER) "Choose a contact" else "Open menu" })
                Text(when (page) {
                    RetroPage.DIALER -> "CALL"
                    RetroPage.NOW_PLAYING -> "DONE"
                    RetroPage.SEARCH -> if (selectedApp != null) "OPEN" else "OK"
                    RetroPage.HOME -> "OPEN"
                    else -> "SELECT"
                }, color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.weight(1f).clickable(role = Role.Button) { performKeyFeedback(); when (page) { RetroPage.DIALER -> openSystemDialer(); RetroPage.NOW_PLAYING -> back(); else -> activate() } },
                    textAlign = TextAlign.Center)
                Text("BACK", color = mutedText, fontSize = 10.sp, fontFamily = FontFamily.Monospace,
                    modifier = Modifier.weight(1f).clickable(role = Role.Button) { performKeyFeedback(); back() }
                        .semantics { contentDescription = "Go back" }, textAlign = TextAlign.End)
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Keep the complete navigation cluster on one line with equal-sized hit targets.
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                RetroDirectionKey("↑", "Move up", keyColor, focusedColor, primaryText,
                    modifier = Modifier.weight(1f), onFeedback = ::performKeyFeedback) { moveSelection(-1) }
                RetroDirectionKey("←", "Move left", keyColor, focusedColor, primaryText,
                    modifier = Modifier.weight(1f), onFeedback = ::performKeyFeedback) { moveSelection(-1) }
                RetroDirectionKey("OK", "Select", keyColor, focusedColor, accent,
                    modifier = Modifier.weight(1f), onClick = ::activate, emphasized = true, onFeedback = ::performKeyFeedback)
                RetroDirectionKey("→", "Move right", keyColor, focusedColor, primaryText,
                    modifier = Modifier.weight(1f), onFeedback = ::performKeyFeedback) { moveSelection(1) }
                RetroDirectionKey("↓", "Move down", keyColor, focusedColor, primaryText,
                    modifier = Modifier.weight(1f), onFeedback = ::performKeyFeedback) { moveSelection(1) }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RetroDeckAction("CALL", keyColor, accent, Modifier.weight(1f), onFeedback = ::performKeyFeedback) {
                    if (page == RetroPage.DIALER) openSystemDialer() else go(RetroPage.DIALER)
                }
                RetroDeckAction("END", focusedColor, primaryText, Modifier.weight(1f), onFeedback = ::performKeyFeedback) {
                    // END exits the current Retro flow; Android controls active-call termination.
                    query = ""
                    dialerNumber = ""
                    numericMode = false
                    go(RetroPage.HOME)
                }
            }
            AnimatedVisibility(
                visible = keypadVisible,
                enter = expandVertically(
                    animationSpec = tween(durationMillis = 180),
                    expandFrom = Alignment.Top
                ) + fadeIn(animationSpec = tween(durationMillis = 120)),
                exit = shrinkVertically(
                    animationSpec = tween(durationMillis = 150),
                    shrinkTowards = Alignment.Top
                ) + fadeOut(animationSpec = tween(durationMillis = 100))
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val keypadRows = listOf(
                    listOf("1" to "", "2" to "ABC", "3" to "DEF"),
                    listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
                    listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ"),
                    listOf("*" to "DELETE", "0" to if (page == RetroPage.DIALER) "+" else "SPACE", "#" to if (numericMode) "T9" else "123")
                )
                keypadRows.forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { (digit, letters) ->
                            RetroNumericKey(digit, letters, keyColor, focusedColor, primaryText,
                                modifier = Modifier.weight(1f),
                                keyHeight = if (compactHeight) 48.dp else 56.dp,
                                onFeedback = ::performKeyFeedback,
                                onClick = {
                                    when (digit) {
                                        "*" -> {
                                            if (page == RetroPage.DIALER) dialerNumber = dialerNumber.dropLast(1)
                                            else {
                                                if (page != RetroPage.SEARCH) go(RetroPage.SEARCH)
                                                if (query.isNotEmpty()) query = query.dropLast(1)
                                            }
                                        }
                                        "0" -> when (page) {
                                            RetroPage.DIALER -> if (dialerNumber.length < 24) dialerNumber += "0"
                                            RetroPage.SEARCH -> if (!numericMode && query.length < 24) query += "0"
                                            else -> Unit
                                        }
                                        "#" -> {
                                            if (page == RetroPage.DIALER) {
                                                if (dialerNumber.length < 24) dialerNumber += "#"
                                            } else if (page != RetroPage.SEARCH) {
                                                pageName = RetroPage.SEARCH.name
                                                keypadVisible = true
                                                query = ""
                                                numericMode = true
                                            } else numericMode = !numericMode
                                            selectedIndex = 0
                                        }
                                        else -> if (page == RetroPage.DIALER) {
                                            if (dialerNumber.length < 24) dialerNumber += digit
                                        } else enterSearch(digit)
                                    }
                                },
                                onLongClick = {
                                    if (page == RetroPage.DIALER && digit == "0") {
                                        if (dialerNumber.length < 24) dialerNumber += "+"
                                    } else if (page == RetroPage.DIALER) Unit
                                    else if (digit == "*") {
                                        query = ""
                                        go(RetroPage.SEARCH)
                                    } else numberShortcuts[digit]?.let { packageName ->
                                        apps.firstOrNull { it.packageName == packageName }?.let(::launchSelected)
                                    }
                                })
                        }
                    }
                }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RetroListRow(
    label: String,
    selected: Boolean,
    detail: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    accent: Color,
    primaryText: Color,
    mutedText: Color,
    focusedColor: Color,
    onFeedback: () -> Unit = {}
) {
    val rowColor by animateColorAsState(
        targetValue = if (selected) focusedColor else Color.Transparent,
        animationSpec = tween(durationMillis = 110),
        label = "retro-row-selection"
    )
    Surface(
        modifier = Modifier.fillMaxWidth().combinedClickable(role = Role.Button,
            onClick = { onFeedback(); onClick() }, onLongClick = { onFeedback(); onLongClick() }),
        shape = RetroPixelShape,
        color = rowColor,
        border = if (selected) androidx.compose.foundation.BorderStroke(1.dp, accent) else null
    ) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                fontSize = 13.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) accent else primaryText)
            Text(detail, fontSize = 9.sp, color = mutedText, fontFamily = FontFamily.Monospace)
        }
    }
}

@Composable
private fun RetroDirectionKey(
    label: String, description: String, keyColor: Color, focusedColor: Color,
    textColor: Color, modifier: Modifier = Modifier, emphasized: Boolean = false,
    onFeedback: () -> Unit = {}, onClick: () -> Unit
) {
    Surface(modifier.fillMaxWidth().height(48.dp).clickable(role = Role.Button) { onFeedback(); onClick() }
        .semantics { contentDescription = description },
        shape = RetroPixelKeyShape, color = if (emphasized) focusedColor else keyColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (emphasized) textColor else textColor.copy(alpha = 0.18f))) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, color = textColor, fontSize = if (emphasized) 12.sp else 16.sp,
                fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RetroNumericKey(
    digit: String, letters: String, keyColor: Color, focusedColor: Color,
    primaryText: Color, modifier: Modifier = Modifier, keyHeight: Dp = 56.dp,
    onFeedback: () -> Unit = {}, onClick: () -> Unit, onLongClick: () -> Unit
) {
    Surface(Modifier.then(modifier).height(keyHeight).combinedClickable(
        role = Role.Button, onClick = { onFeedback(); onClick() }, onLongClick = { onFeedback(); onLongClick() }
    ).semantics { contentDescription = if (letters.isBlank()) digit else "$digit, $letters" },
        shape = RetroPixelKeyShape, color = if (digit == "5") focusedColor else keyColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, primaryText.copy(alpha = if (digit == "5") 0.72f else 0.2f))) {
        Column(Modifier.fillMaxWidth().fillMaxHeight().padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(digit, fontSize = 19.sp, color = primaryText, fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace)
            if (letters.isNotBlank()) Text(letters, fontSize = 8.sp, color = primaryText.copy(alpha = 0.72f),
                letterSpacing = 1.sp, fontFamily = FontFamily.Monospace)
        }
    }
}


@Composable
private fun RetroDeckAction(
    label: String, keyColor: Color, textColor: Color, modifier: Modifier = Modifier,
    onFeedback: () -> Unit = {}, onClick: () -> Unit
) {
    Surface(
        modifier = modifier.height(42.dp).clickable(role = Role.Button) { onFeedback(); onClick() }
            .semantics {
                contentDescription = if (label == "CALL") "Open Retro dialler or continue to Android phone dialler" else
                    "End Retro session and return home; does not end an active phone call"
            },
        shape = RetroPixelKeyShape,
        border = androidx.compose.foundation.BorderStroke(1.dp, textColor.copy(alpha = 0.22f)),
        color = keyColor,
        contentColor = textColor
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp, fontFamily = FontFamily.Monospace)
        }
    }
}


@Composable
private fun RetroSettingsContent(
    accent: Color,
    primaryText: Color,
    mutedText: Color,
    keyColor: Color,
    focusedColor: Color,
    homeStyle: LauncherMode,
    focusDelayEnabled: Boolean,
    focusDelaySeconds: Int,
    focusDelayAppCount: Int,
    focusDelayAllowImmediateBypass: Boolean,
    keySoundsEnabled: Boolean,
    keyHapticsEnabled: Boolean,
    hapticIntensity: Int,
    onHomeStyleChange: (LauncherMode) -> Unit,
    onFocusDelayEnabledChange: (Boolean) -> Unit,
    onFocusDelaySecondsChange: (Int) -> Unit,
    onOpenFocusDelayApps: () -> Unit,
    onFocusDelayBypassChange: (Boolean) -> Unit,
    onKeySoundsChange: (Boolean) -> Unit,
    onKeyHapticsChange: (Boolean) -> Unit,
    onHapticIntensityChange: (Int) -> Unit,
    onOpenAndroidHomeSettings: () -> Unit,
    onOpenAppearanceSettings: () -> Unit,
    onOpenProfiles: () -> Unit,
    onOpenWidgets: () -> Unit,
    onOpenMediaControls: () -> Unit
) {
    var search by rememberSaveable { mutableStateOf("") }
    val query = search.trim().lowercase()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("SETTINGS", fontSize = 19.sp, fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace, color = primaryText)
        OutlinedTextField(
            value = search, onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true, label = { Text("Find a setting") },
            placeholder = { Text("Search settings") }
        )
        if ("appearance theme style home".contains(query).not() && query.isNotEmpty()) {
            Text("Matching settings update as you type.", fontSize = 10.sp, color = mutedText)
        }
        if (query.isEmpty() || listOf("home style", "mode", "minimal", "retro", "smart").any { it.contains(query) || query.contains(it) }) {
            RetroSettingsSection("HOME STYLE", mutedText)
            Text("Choose the WENOVA home experience.", fontSize = 11.sp, color = mutedText)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                LauncherMode.values().forEach { option ->
                    TextButton(onClick = { onHomeStyleChange(option) }, modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 4.dp)) {
                        Text(if (homeStyle == option) "✓ " + option.name.lowercase().replaceFirstChar { it.uppercase() }
                            else option.name.lowercase().replaceFirstChar { it.uppercase() },
                            fontSize = 10.sp, maxLines = 1)
                    }
                }
            }
        }
        if (query.isEmpty() || listOf("focus", "delay", "pause", "apps", "countdown").any { it.contains(query) || query.contains(it) }) {
            RetroSettingsSection("DIGITAL WELLBEING", mutedText)
            RetroSettingsSwitch("Pause before selected apps", "Add a short pause before opening chosen apps.",
                focusDelayEnabled, keyColor, primaryText, mutedText, onFocusDelayEnabledChange)
            if (focusDelayEnabled) {
                Text("DELAY DURATION", fontSize = 10.sp, color = mutedText)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    listOf(3, 5, 10, 15).forEach { seconds ->
                        TextButton(onClick = { onFocusDelaySecondsChange(seconds) }, modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp)) {
                            Text(if (focusDelaySeconds == seconds) "✓ ${seconds}s" else "${seconds}s", fontSize = 11.sp)
                        }
                    }
                }
                RetroSettingsAction("Choose apps", "$focusDelayAppCount selected", accent, primaryText, mutedText, onOpenFocusDelayApps)
                RetroSettingsSwitch("Allow Open now", "Let me bypass the countdown immediately.",
                    focusDelayAllowImmediateBypass, keyColor, primaryText, mutedText, onFocusDelayBypassChange)
                Text("Only launches started inside WENOVA are delayed.", fontSize = 10.sp, color = mutedText)
            }
        }
        if (query.isEmpty() || listOf("sound", "haptic", "vibration", "keypress", "feedback", "intensity").any { it.contains(query) || query.contains(it) }) {
            RetroSettingsSection("SOUND & HAPTICS", mutedText)
            RetroSettingsSwitch("Key sounds", "Use Android system click effects.",
                keySoundsEnabled, keyColor, primaryText, mutedText, onKeySoundsChange)
            RetroSettingsSwitch("Key vibration", "Tactile feedback for Retro controls.",
                keyHapticsEnabled, keyColor, primaryText, mutedText, onKeyHapticsChange)
            Text("VIBRATION INTENSITY", fontSize = 10.sp, color = mutedText)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(120 to "Light", 190 to "Medium", 255 to "Strong").forEach { (value, label) ->
                    TextButton(onClick = { onHapticIntensityChange(value) }, enabled = keyHapticsEnabled,
                        modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp)) {
                        Text(if (hapticIntensity == value) "✓ $label" else label, fontSize = 10.sp)
                    }
                }
            }
            Text("Your phone may limit the maximum vibration strength.", fontSize = 10.sp, color = mutedText)
        }
        if (query.isEmpty() || listOf("launcher", "default", "android", "home app").any { it.contains(query) || query.contains(it) }) {
            RetroSettingsSection("ANDROID", mutedText)
            RetroSettingsAction("Default launcher options", "Choose WENOVA as your Home app", accent, primaryText, mutedText, onOpenAndroidHomeSettings)
        }
        if (query.isEmpty() || listOf("appearance", "backup", "restore", "theme", "color").any { it.contains(query) || query.contains(it) }) {
            RetroSettingsSection("PERSONALISATION", mutedText)
            RetroSettingsAction("Appearance & backup", "Themes, backup and restore", accent, primaryText, mutedText, onOpenAppearanceSettings)
        }
        if (query.isEmpty() || listOf("profile", "profiles", "saved").any { it.contains(query) || query.contains(it) }) {
            RetroSettingsAction("Profiles", "Save and apply launcher setups", accent, primaryText, mutedText, onOpenProfiles)
        }
        if (query.isEmpty() || listOf("widget", "widgets").any { it.contains(query) || query.contains(it) }) {
            RetroSettingsAction("Widgets", "Manage Android widgets", accent, primaryText, mutedText, onOpenWidgets)
        }
        if (query.isEmpty() || listOf("media", "music", "player").any { it.contains(query) || query.contains(it) }) {
            RetroSettingsAction("Media controls", "Configure music controls", accent, primaryText, mutedText, onOpenMediaControls)
        }
        if (query.isNotEmpty() && !listOf("home style","mode","minimal","retro","smart","focus","delay","pause","apps","countdown","sound","haptic","vibration","keypress","feedback","intensity","launcher","default","android","home app","appearance","backup","restore","theme","color","profile","profiles","saved","widget","widgets","media","music","player").any { it.contains(query) || query.contains(it) }) {
            Text("No matching settings.", color = mutedText, fontSize = 12.sp)
        }
    }
}

@Composable
private fun RetroSettingsSection(title: String, mutedText: Color) {
    Spacer(Modifier.height(4.dp))
    Text(title, fontSize = 10.sp, fontWeight = FontWeight.Bold,
        letterSpacing = 1.4.sp, color = mutedText, fontFamily = FontFamily.Monospace)
}

@Composable
private fun RetroSettingsSwitch(
    title: String, description: String, checked: Boolean, keyColor: Color,
    primaryText: Color, mutedText: Color, onCheckedChange: (Boolean) -> Unit
) {
    Row(Modifier.fillMaxWidth().background(keyColor, RetroPixelShape).padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = primaryText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(description, color = mutedText, fontSize = 10.sp)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun RetroSettingsAction(
    title: String, description: String, accent: Color, primaryText: Color,
    mutedText: Color, onClick: () -> Unit
) {
    Row(Modifier.fillMaxWidth().background(Color.Transparent, RetroPixelShape)
        .clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = primaryText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(description, color = mutedText, fontSize = 10.sp)
        }
        Text("›", color = accent, fontSize = 20.sp)
    }
}

