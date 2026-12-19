package com.wenodh.wenova

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.service.notification.NotificationListenerService
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

class WenovaNotificationListener : NotificationListenerService()

@Composable
fun MediaControlsDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val sessionManager = remember(context) {
        context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
    }
    val listenerComponent = remember(context) {
        ComponentName(context, WenovaNotificationListener::class.java)
    }
    var sessions by remember { mutableStateOf<List<MediaController>>(emptyList()) }
    var hasAccess by remember { mutableStateOf(false) }
    var refreshToken by remember { mutableIntStateOf(0) }

    DisposableEffect(sessionManager, listenerComponent, lifecycleOwner) {
        var listenerRegistered = false
        val listener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            sessions = controllers.orEmpty()
            hasAccess = true
        }

        fun unregisterSessionListener() {
            if (!listenerRegistered) return
            runCatching { sessionManager.removeOnActiveSessionsChangedListener(listener) }
            listenerRegistered = false
        }

        fun refreshSessions() {
            try {
                sessions = sessionManager.getActiveSessions(listenerComponent)
                hasAccess = true
            } catch (_: SecurityException) {
                sessions = emptyList()
                hasAccess = false
                unregisterSessionListener()
            } catch (_: RuntimeException) {
                sessions = emptyList()
            }
        }

        fun registerSessionListener() {
            if (listenerRegistered) return
            try {
                sessionManager.addOnActiveSessionsChangedListener(
                    listener,
                    listenerComponent,
                    Handler(Looper.getMainLooper())
                )
                listenerRegistered = true
                refreshSessions()
            } catch (_: SecurityException) {
                sessions = emptyList()
                hasAccess = false
            } catch (_: RuntimeException) {
                sessions = emptyList()
            }
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> registerSessionListener()
                Lifecycle.Event.ON_PAUSE -> {
                    unregisterSessionListener()
                    sessions = emptyList()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            registerSessionListener()
        }

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            unregisterSessionListener()
        }
    }

    val activeController = sessions.firstOrNull {
        it.playbackState?.state == PlaybackState.STATE_PLAYING ||
            it.playbackState?.state == PlaybackState.STATE_BUFFERING
    } ?: sessions.firstOrNull()

    DisposableEffect(activeController) {
        val controller = activeController
        if (controller == null) {
            onDispose { }
        } else {
            val callback = object : MediaController.Callback() {
                override fun onMetadataChanged(metadata: MediaMetadata?) {
                    refreshToken++
                }

                override fun onPlaybackStateChanged(state: PlaybackState?) {
                    refreshToken++
                }

                override fun onSessionDestroyed() {
                    refreshToken++
                }
            }
            controller.registerCallback(callback, Handler(Looper.getMainLooper()))
            onDispose { runCatching { controller.unregisterCallback(callback) } }
        }
    }

    val metadata = remember(activeController, refreshToken) { activeController?.metadata }
    val playbackState = remember(activeController, refreshToken) { activeController?.playbackState }
    val isPlaying = playbackState?.state == PlaybackState.STATE_PLAYING ||
        playbackState?.state == PlaybackState.STATE_BUFFERING
    val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE).orEmpty().ifBlank {
        metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE).orEmpty()
    }
    val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST).orEmpty().ifBlank {
        metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST).orEmpty()
    }
    val appName = activeController?.packageName?.let { packageName ->
        runCatching {
            context.packageManager.getApplicationLabel(
                context.packageManager.getApplicationInfo(packageName, 0)
            ).toString()
        }.getOrNull()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Media controls") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (!hasAccess) {
                    Text(
                        "To find active music and podcast sessions, Android requires you to enable WENOVA in Notification access. WENOVA uses this access only to discover media sessions and send playback controls; it does not read notification content.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                            }
                        }
                    ) { Text("OPEN NOTIFICATION ACCESS") }
                } else if (activeController == null) {
                    Text(
                        "Nothing is playing right now. Start music or a podcast in any supported app and its controls will appear here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Card(shape = RoundedCornerShape(20.dp)) {
                        Column(
                            Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                title.ifBlank { "Unknown track" },
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                artist.ifBlank { appName ?: activeController.packageName },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!appName.isNullOrBlank()) {
                                Text(
                                    appName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { activeController.transportControls.skipToPrevious() },
                                    enabled = playbackState?.actions?.and(PlaybackState.ACTION_SKIP_TO_PREVIOUS)?.let { it != 0L } == true
                                ) {
                                    Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous track")
                                }
                                IconButton(
                                    onClick = {
                                        if (isPlaying) activeController.transportControls.pause()
                                        else activeController.transportControls.play()
                                    },
                                    enabled = if (isPlaying) {
                                        playbackState?.actions?.and(PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_PLAY_PAUSE)?.let { it != 0L } == true
                                    } else {
                                        playbackState?.actions?.and(PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PLAY_PAUSE)?.let { it != 0L } == true
                                    }
                                ) {
                                    Icon(
                                        if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = if (isPlaying) "Pause" else "Play"
                                    )
                                }
                                IconButton(
                                    onClick = { activeController.transportControls.skipToNext() },
                                    enabled = playbackState?.actions?.and(PlaybackState.ACTION_SKIP_TO_NEXT)?.let { it != 0L } == true
                                ) {
                                    Icon(Icons.Filled.SkipNext, contentDescription = "Next track")
                                }
                            }
                            Text(
                                when (playbackState?.state) {
                                    PlaybackState.STATE_PLAYING -> "Playing"
                                    PlaybackState.STATE_PAUSED -> "Paused"
                                    PlaybackState.STATE_BUFFERING -> "Buffering"
                                    PlaybackState.STATE_CONNECTING -> "Connecting"
                                    else -> "Playback state unavailable"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("DONE") } }
    )
}


/** Feature-phone Now Playing destination; Android remains responsible for media playback. */
@Composable
fun RetroNowPlayingPanel(
    accent: Color,
    primaryText: Color,
    mutedText: Color,
    surfaceColor: Color,
    keyColor: Color
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val sessionManager = remember(context) {
        context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
    }
    val listenerComponent = remember(context) {
        ComponentName(context, WenovaNotificationListener::class.java)
    }
    var sessions by remember { mutableStateOf<List<MediaController>>(emptyList()) }
    var hasAccess by remember { mutableStateOf(false) }
    var refreshToken by remember { mutableIntStateOf(0) }

    DisposableEffect(sessionManager, listenerComponent, lifecycleOwner) {
        var registered = false
        val listener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            sessions = controllers.orEmpty()
            hasAccess = true
        }
        fun unregister() {
            if (!registered) return
            runCatching { sessionManager.removeOnActiveSessionsChangedListener(listener) }
            registered = false
        }
        fun refresh() {
            try {
                sessions = sessionManager.getActiveSessions(listenerComponent)
                hasAccess = true
            } catch (_: SecurityException) {
                sessions = emptyList()
                hasAccess = false
                unregister()
            } catch (_: RuntimeException) {
                sessions = emptyList()
            }
        }
        fun register() {
            if (registered) return
            try {
                sessionManager.addOnActiveSessionsChangedListener(
                    listener, listenerComponent, Handler(Looper.getMainLooper())
                )
                registered = true
                refresh()
            } catch (_: SecurityException) {
                sessions = emptyList()
                hasAccess = false
            } catch (_: RuntimeException) {
                sessions = emptyList()
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> register()
                Lifecycle.Event.ON_PAUSE -> {
                    unregister()
                    sessions = emptyList()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) register()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            unregister()
        }
    }

    val controller = sessions.firstOrNull {
        it.playbackState?.state == PlaybackState.STATE_PLAYING ||
            it.playbackState?.state == PlaybackState.STATE_BUFFERING
    } ?: sessions.firstOrNull()
    DisposableEffect(controller) {
        if (controller == null) onDispose { }
        else {
            val callback = object : MediaController.Callback() {
                override fun onMetadataChanged(metadata: MediaMetadata?) { refreshToken++ }
                override fun onPlaybackStateChanged(state: PlaybackState?) { refreshToken++ }
                override fun onSessionDestroyed() { refreshToken++ }
            }
            runCatching { controller.registerCallback(callback, Handler(Looper.getMainLooper())) }
            onDispose { runCatching { controller.unregisterCallback(callback) } }
        }
    }
    val metadata = remember(controller, refreshToken) { controller?.metadata }
    val playback = remember(controller, refreshToken) { controller?.playbackState }
    val playing = playback?.state == PlaybackState.STATE_PLAYING ||
        playback?.state == PlaybackState.STATE_BUFFERING
    val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE).orEmpty()
    val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
        ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST).orEmpty()
    val album = metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM).orEmpty()
    val artwork = remember(metadata, refreshToken) {
        runCatching {
            metadata?.getBitmap(MediaMetadata.METADATA_KEY_ART)
                ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
        }.getOrNull()
    }
    val sourceName = remember(controller?.packageName) {
        controller?.packageName?.let { pkg ->
            runCatching {
                context.packageManager.getApplicationLabel(
                    context.packageManager.getApplicationInfo(pkg, 0)
                ).toString()
            }.getOrNull()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().background(surfaceColor, RoundedCornerShape(4.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("NOW PLAYING", color = accent, style = MaterialTheme.typography.labelSmall)
        if (!hasAccess) {
            Icon(Icons.Filled.MusicNote, contentDescription = null, tint = mutedText,
                modifier = Modifier.size(42.dp))
            Text("Allow WENOVA to access media sessions to show music controls.",
                color = primaryText, style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = {
                runCatching {
                    context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                }
            }) { Text("ENABLE MEDIA ACCESS", color = accent) }
        } else if (controller == null) {
            Icon(Icons.Filled.MusicNote, contentDescription = null, tint = mutedText,
                modifier = Modifier.size(42.dp))
            Text("Nothing is playing", color = primaryText, style = MaterialTheme.typography.titleSmall)
            Text("Start music or a podcast in any supported app.", color = mutedText,
                style = MaterialTheme.typography.bodySmall)
        } else {
            if (artwork != null) {
                Image(artwork.asImageBitmap(), contentDescription = "Album artwork",
                    modifier = Modifier.size(124.dp), contentScale = ContentScale.Crop)
            } else {
                Surface(modifier = Modifier.size(124.dp), color = keyColor,
                    shape = RoundedCornerShape(4.dp)) {
                    androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.MusicNote, contentDescription = null,
                            tint = accent, modifier = Modifier.size(46.dp))
                    }
                }
            }
            Text(title.ifBlank { "Unknown track" }, color = primaryText,
                style = MaterialTheme.typography.titleMedium, maxLines = 2)
            Text(artist.ifBlank { album.ifBlank { sourceName ?: controller.packageName } },
                color = mutedText, style = MaterialTheme.typography.bodySmall, maxLines = 1)
            if (!sourceName.isNullOrBlank()) {
                Text(sourceName, color = mutedText, style = MaterialTheme.typography.labelSmall)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { runCatching { controller.transportControls.skipToPrevious() } },
                    enabled = playback?.actions?.and(PlaybackState.ACTION_SKIP_TO_PREVIOUS)?.let { it != 0L } == true
                ) { Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous track", tint = accent) }
                IconButton(
                    onClick = {
                        runCatching {
                            if (playing) controller.transportControls.pause()
                            else controller.transportControls.play()
                        }
                    },
                    enabled = if (playing) playback?.actions?.and(
                        PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_PLAY_PAUSE
                    )?.let { it != 0L } == true else playback?.actions?.and(
                        PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PLAY_PAUSE
                    )?.let { it != 0L } == true
                ) {
                    Icon(if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (playing) "Pause" else "Play", tint = accent,
                        modifier = Modifier.size(34.dp))
                }
                IconButton(
                    onClick = { runCatching { controller.transportControls.skipToNext() } },
                    enabled = playback?.actions?.and(PlaybackState.ACTION_SKIP_TO_NEXT)?.let { it != 0L } == true
                ) { Icon(Icons.Filled.SkipNext, contentDescription = "Next track", tint = accent) }
            }
            Text(
                when (playback?.state) {
                    PlaybackState.STATE_PLAYING -> "PLAYING"
                    PlaybackState.STATE_PAUSED -> "PAUSED"
                    PlaybackState.STATE_BUFFERING -> "BUFFERING"
                    PlaybackState.STATE_CONNECTING -> "CONNECTING"
                    else -> "PLAYBACK STATUS UNAVAILABLE"
                },
                color = mutedText, style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
