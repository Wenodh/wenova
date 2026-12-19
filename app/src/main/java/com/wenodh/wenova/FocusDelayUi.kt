package com.wenodh.wenova

import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.wenodh.wenova.data.InstalledApp

private enum class FocusSuggestion(val title: String) {
    SOCIAL("Social"),
    GAMES("Games"),
    ENTERTAINMENT("Entertainment")
}

private fun suggestedFocusPackages(context: Context, apps: List<InstalledApp>, suggestion: FocusSuggestion): Set<String> {
    val socialTerms = listOf("instagram", "facebook", "snapchat", "tiktok", "reddit", "twitter", "threads", "pinterest", "discord")
    val entertainmentTerms = listOf("youtube", "netflix", "prime video", "primevideo", "hotstar", "disney", "twitch", "stream")
    return apps.filter { app ->
        val searchable = (app.label + " " + app.packageName).lowercase()
        val category = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching {
                @Suppress("DEPRECATION")
                context.packageManager.getApplicationInfo(app.packageName, 0).category
            }.getOrDefault(ApplicationInfo.CATEGORY_UNDEFINED)
        } else ApplicationInfo.CATEGORY_UNDEFINED
        when (suggestion) {
            FocusSuggestion.SOCIAL -> category == ApplicationInfo.CATEGORY_SOCIAL || socialTerms.any(searchable::contains)
            FocusSuggestion.GAMES -> category == ApplicationInfo.CATEGORY_GAME ||
                searchable.contains("game") || searchable.contains("games")
            FocusSuggestion.ENTERTAINMENT -> category == ApplicationInfo.CATEGORY_VIDEO ||
                entertainmentTerms.any(searchable::contains)
        }
    }.mapTo(linkedSetOf()) { it.packageName }
}

@Composable
fun FocusDelayAppsDialog(
    apps: List<InstalledApp>,
    selectedPackages: Set<String>,
    onToggle: (String, Boolean) -> Unit,
    onAddSuggestions: (Set<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose apps") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    "Choose which apps should pause before opening. Suggestions are based on Android app categories and app names; review them before applying.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    FocusSuggestion.values().forEach { suggestion ->
                        OutlinedButton(
                            onClick = { onAddSuggestions(suggestedFocusPackages(context, apps, suggestion)) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Add suggested " + suggestion.title, maxLines = 1)
                        }
                    }
                }
                Text(
                    selectedPackages.size.toString() + " selected",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                apps.forEach { app ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = app.packageName in selectedPackages,
                            onCheckedChange = { onToggle(app.packageName, it) }
                        )
                        Column(Modifier.weight(1f)) {
                            Text(app.label, style = MaterialTheme.typography.bodyMedium)
                            Text(app.packageName, style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } }
    )
}

@Composable
fun FocusDelayCountdownDialog(
    appLabel: String,
    remainingSeconds: Int,
    allowImmediateBypass: Boolean,
    onCancel: () -> Unit,
    onOpenNow: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Before opening $appLabel") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    remainingSeconds.coerceAtLeast(0).toString(),
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Take a moment. This app will open automatically when the timer ends.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onCancel) { Text("Cancel") }
        },
        dismissButton = if (allowImmediateBypass) {
            { Button(onClick = onOpenNow) { Text("Open now") } }
        } else null
    )
}
