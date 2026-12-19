package com.wenodh.wenova

import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.wenodh.wenova.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val preferences = remember(context) { LauncherPreferences(context) }
    val favorites by preferences.favorites.collectAsState(initial = emptySet())
    val mode by preferences.mode.collectAsState(initial = LauncherMode.FLOW)
    val scope = rememberCoroutineScope()
    var apps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
    var query by rememberSaveable { mutableStateOf("") }
    var showAllApps by rememberSaveable { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }

    suspend fun refreshApps() {
        loading = true
        apps = withContext(Dispatchers.IO) { AppCatalog(context.packageManager).load() }
        loading = false
    }
    LaunchedEffect(Unit) { refreshApps() }

    val filteredApps = remember(apps, query) { apps.filter { it.matches(query) } }
    val favoriteApps = remember(apps, favorites) { apps.filter { it.packageName in favorites } }
    val visibleApps = when {
        query.isNotBlank() -> filteredApps
        mode == LauncherMode.FLOW || showAllApps -> filteredApps
        else -> favoriteApps
    }

    fun launchApp(app: InstalledApp) {
        try {
            val intent = context.packageManager.getLaunchIntentForPackage(app.packageName)
            if (intent != null) context.startActivity(intent)
            else Toast.makeText(context, "This app cannot be opened directly", Toast.LENGTH_SHORT).show()
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "App is no longer available", Toast.LENGTH_SHORT).show()
            scope.launch { refreshApps() }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(28.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("WENOVA", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(
                    if (mode == LauncherMode.FLOW) "Find it. Open it. Move on." else "Your space. Your pace.",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                )
            }
            TextButton(onClick = {
                scope.launch {
                    preferences.setMode(if (mode == LauncherMode.FLOW) LauncherMode.MINIMAL else LauncherMode.FLOW)
                }
                showAllApps = false
            }) { Text(if (mode == LauncherMode.FLOW) "MINIMAL" else "FLOW") }
        }
        Spacer(Modifier.height(20.dp))
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            shape = RoundedCornerShape(18.dp), placeholder = { Text("Search apps") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search apps") }
        )

        if (mode == LauncherMode.MINIMAL && query.isBlank()) {
            Spacer(Modifier.height(24.dp))
            Text("FAVOURITES", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(10.dp))
            if (favoriteApps.isEmpty()) {
                Text("Your favourites will appear here. Tap the star beside an app below.",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(favoriteApps, key = InstalledApp::packageName) { app ->
                        FavoriteChip(app) { launchApp(app) }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            TextButton(onClick = { showAllApps = !showAllApps }) {
                Text(if (showAllApps) "Hide app list" else "All apps")
            }
        } else {
            Spacer(Modifier.height(20.dp))
            Text(if (query.isBlank()) "ALL APPS" else "SEARCH RESULTS",
                style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }

        if (loading) {
            Text("Loading apps…", Modifier.padding(top = 20.dp))
        } else if (mode == LauncherMode.MINIMAL && query.isBlank() && !showAllApps) {
            Spacer(Modifier.height(4.dp))
            Text("Pin apps with the star, or open All apps to browse.")
        } else if (visibleApps.isEmpty()) {
            Text(if (query.isNotBlank()) "No apps match “$query”." else "No launchable apps found.",
                Modifier.padding(top = 20.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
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
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Button(onClick = {
            runCatching { context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) }
                .onFailure {
                    Toast.makeText(context, "Open Android Settings to choose the default Home app", Toast.LENGTH_LONG).show()
                }
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Set as default launcher")
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun AppRow(app: InstalledApp, isFavorite: Boolean, onClick: () -> Unit, onFavoriteClick: () -> Unit) {
    val context = LocalContext.current
    val icon = remember(app.packageName) {
        runCatching {
            context.packageManager.getApplicationIcon(app.packageName).toBitmap(96, 96).asImageBitmap()
        }.getOrNull()
    }
    Card(
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
                .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) Image(icon, contentDescription = null,
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)))
            else Surface(Modifier.size(40.dp), shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)) {}
            Text(app.label, Modifier.weight(1f).padding(horizontal = 14.dp),
                style = MaterialTheme.typography.bodyLarge)
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = if (isFavorite) "Remove ${app.label} from favourites" else "Add ${app.label} to favourites",
                    tint = if (isFavorite) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                )
            }
        }
    }
}

@Composable
private fun FavoriteChip(app: InstalledApp, onClick: () -> Unit) {
    val context = LocalContext.current
    val icon = remember(app.packageName) {
        runCatching {
            context.packageManager.getApplicationIcon(app.packageName).toBitmap(96, 96).asImageBitmap()
        }.getOrNull()
    }
    Card(modifier = Modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            if (icon != null) Image(icon, contentDescription = null, Modifier.size(42.dp))
            Text(app.label, Modifier.padding(top = 6.dp), style = MaterialTheme.typography.labelMedium)
        }
    }
}
