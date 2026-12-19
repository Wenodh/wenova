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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wenodh.wenova.data.InstalledApp
import com.wenodh.wenova.data.matches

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
    onSave: (Set<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var draftPackages by remember { mutableStateOf(selectedPackages) }
    var query by remember { mutableStateOf("") }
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
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Search apps") }
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    FocusSuggestion.values().forEach { suggestion ->
                        OutlinedButton(
                            onClick = { draftPackages = draftPackages + suggestedFocusPackages(context, apps, suggestion) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Add suggested " + suggestion.title, maxLines = 1)
                        }
                    }
                }
                Text(
                    draftPackages.size.toString() + " selected",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                apps.filter { it.matches(query) }.forEach { app ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = app.packageName in draftPackages,
                            onCheckedChange = { checked ->
                                draftPackages = if (checked) draftPackages + app.packageName else draftPackages - app.packageName
                            }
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
        confirmButton = { TextButton(onClick = { onSave(draftPackages); onDismiss() }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun FocusDelayCountdownDialog(
    appLabel: String,
    remainingSeconds: Int,
    allowImmediateBypass: Boolean,
    retroMode: Boolean = false,
    onCancel: () -> Unit,
    onOpenNow: () -> Unit
) {
    val countdownSeconds = remainingSeconds.coerceAtLeast(0)
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(if (retroMode) "FOCUS PAUSE" else "Before opening $appLabel", fontFamily = if (retroMode) FontFamily.Monospace else FontFamily.Default) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                if (retroMode) {
                    Text(appLabel.uppercase(), style = MaterialTheme.typography.titleMedium,
                        fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
                Text(
                    countdownSeconds.toString(),
                    modifier = Modifier.semantics {
                        contentDescription = "$countdownSeconds seconds remaining"
                    },
                    style = MaterialTheme.typography.displayLarge,
                    fontFamily = if (retroMode) FontFamily.Monospace else FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    if (retroMode) "WAIT BEFORE OPENING" else "Take a moment. This app will open automatically when the timer ends.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = if (retroMode) FontFamily.Monospace else FontFamily.Default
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
