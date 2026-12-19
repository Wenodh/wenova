package com.wenodh.wenova

import android.app.Activity
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.Intent
import android.view.ViewGroup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

private const val WENOVA_WIDGET_HOST_ID = 0x57454E
private const val WIDGET_PREFERENCES = "wenova_widget_host"
private const val WIDGET_IDS_KEY = "widget_ids"

@Composable
fun WidgetsDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val manager = remember(context) { AppWidgetManager.getInstance(context) }
    val host = remember(context) { AppWidgetHost(context, WENOVA_WIDGET_HOST_ID) }
    var widgetIds by remember { mutableStateOf(readWidgetIds(context)) }
    var showProviderPicker by remember { mutableStateOf(false) }
    var pendingWidgetId by remember { mutableIntStateOf(AppWidgetManager.INVALID_APPWIDGET_ID) }
    val providers = remember(manager) {
        manager.installedProviders.sortedBy {
            it.loadLabel(context.packageManager).toString().lowercase()
        }
    }

    fun saveWidget(id: Int) {
        val updated = (widgetIds + id).distinct()
        context.getSharedPreferences(WIDGET_PREFERENCES, Context.MODE_PRIVATE)
            .edit().putString(WIDGET_IDS_KEY, updated.joinToString(",")).apply()
        widgetIds = updated
    }

    fun discardWidget(id: Int) {
        if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
            runCatching { host.deleteAppWidgetId(id) }
        }
        val updated = widgetIds.filterNot { it == id }
        context.getSharedPreferences(WIDGET_PREFERENCES, Context.MODE_PRIVATE)
            .edit().putString(WIDGET_IDS_KEY, updated.joinToString(",")).apply()
        widgetIds = updated
    }

    DisposableEffect(host, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> runCatching { host.startListening() }
                Lifecycle.Event.ON_STOP -> runCatching { host.stopListening() }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            runCatching { host.startListening() }
        }
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            runCatching { host.stopListening() }
        }
    }

    val configurationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val id = pendingWidgetId
        pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
        if (result.resultCode == Activity.RESULT_OK) saveWidget(id) else discardWidget(id)
    }

    val bindingLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val id = pendingWidgetId
        if (result.resultCode == Activity.RESULT_OK) {
            val info = manager.getAppWidgetInfo(id)
            if (info?.configure != null) {
                configurationLauncher.launch(
                    Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE)
                        .setComponent(info.configure)
                        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                )
            } else {
                pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                saveWidget(id)
            }
        } else {
            pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
            discardWidget(id)
        }
    }

    fun addProvider(info: AppWidgetProviderInfo) {
        val id = host.allocateAppWidgetId()
        pendingWidgetId = id
        if (manager.bindAppWidgetIdIfAllowed(id, info.provider)) {
            if (info.configure != null) {
                configurationLauncher.launch(
                    Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE)
                        .setComponent(info.configure)
                        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                )
            } else {
                pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                saveWidget(id)
            }
        } else {
            bindingLauncher.launch(
                Intent(AppWidgetManager.ACTION_APPWIDGET_BIND)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.provider)
            )
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Your widgets") },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 620.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Add widgets published by apps on your phone. They run through Android's native widget system and stay on this device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = { showProviderPicker = !showProviderPicker }) {
                    Text(if (showProviderPicker) "CLOSE WIDGET PICKER" else "ADD A WIDGET")
                }
                if (showProviderPicker) {
                    if (providers.isEmpty()) {
                        Text("No compatible widgets are installed.")
                    } else {
                        providers.forEach { provider ->
                            TextButton(
                                onClick = {
                                    showProviderPicker = false
                                    addProvider(provider)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.fillMaxWidth()) {
                                    Text(
                                        provider.loadLabel(context.packageManager).toString(),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        provider.provider.packageName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
                if (widgetIds.isEmpty()) {
                    Text(
                        "No widgets added yet. Choose Add a widget to browse the widgets available from your installed apps.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    widgetIds.forEach { id ->
                        val info = manager.getAppWidgetInfo(id)
                        Card(shape = RoundedCornerShape(20.dp)) {
                            Column(
                                Modifier.fillMaxWidth().padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        info?.loadLabel(context.packageManager)?.toString() ?: "Unavailable widget",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    TextButton(onClick = { discardWidget(id) }) { Text("REMOVE") }
                                }
                                if (info == null) {
                                    Text(
                                        "This widget is no longer available. Remove it and add another.",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                } else {
                                    AndroidView(
                                        factory = { viewContext ->
                                            host.createView(viewContext, id, info).apply {
                                                setAppWidget(id, info)
                                                layoutParams = ViewGroup.LayoutParams(
                                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                                    ViewGroup.LayoutParams.WRAP_CONTENT
                                                )
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp, max = 500.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("DONE") } }
    )
}

private fun readWidgetIds(context: Context): List<Int> =
    context.getSharedPreferences(WIDGET_PREFERENCES, Context.MODE_PRIVATE)
        .getString(WIDGET_IDS_KEY, "")
        .orEmpty()
        .split(",")
        .mapNotNull { it.toIntOrNull() }
        .distinct()
