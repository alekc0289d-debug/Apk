package com.example.ui.screens

import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.ImageLoader
import coil.compose.AsyncImage
import com.example.core.Formatters
import com.example.core.I18n
import com.example.core.PlayerState
import com.example.core.UchqunAudioPlayer
import com.example.data.ChatSearchHit
import com.example.data.DialogItem
import com.example.data.PinnedMessage
import com.example.data.ScheduledItem
import com.example.data.StoryGroup
import com.example.data.StoryViewsResponse
import com.example.data.ThreadResponse
import com.example.ui.UchqunViewModel
import com.example.ui.components.UchqunAvatar
import com.example.ui.theme.LocalUchqunColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

@Composable
fun PhotoLightboxDialog(
    url: String,
    caption: String,
    imageLoader: ImageLoader,
    onDismiss: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            AsyncImage(
                model = url,
                imageLoader = imageLoader,
                contentDescription = caption,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(scaleX = scale, scaleY = scale)
                    .pointerInput(Unit) {
                        detectTransformGestures { _, _, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1f, 4f)
                        }
                    }
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(12.dp)
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
            }
            if (caption.isNotBlank()) {
                Text(
                    text = caption,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color(0x99000000)).padding(16.dp)
                )
            }
        }
    }
}

@Composable
fun VideoPlayerDialog(
    url: String,
    title: String,
    okHttpClient: OkHttpClient,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var localPath by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(url) {
        withContext(Dispatchers.IO) {
            try {
                val f = File(context.cacheDir, "vid_${url.hashCode().toUInt().toString(16)}.mp4")
                if (!f.exists() || f.length() == 0L) {
                    val req = Request.Builder().url(url).build()
                    okHttpClient.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                        resp.body?.byteStream()?.use { inp -> FileOutputStream(f).use { inp.copyTo(it) } }
                    }
                }
                localPath = f.absolutePath
            } catch (e: Exception) {
                error = e.message ?: "Video ochilmadi"
            }
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            when {
                error != null -> Text(error.orEmpty(), color = Color.White, modifier = Modifier.align(Alignment.Center))
                localPath == null -> CircularProgressIndicator(color = Color.White, modifier = Modifier.align(Alignment.Center))
                else -> {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                setMediaController(MediaController(ctx).also { it.setAnchorView(this) })
                                setVideoPath(localPath)
                                setOnPreparedListener { start() }
                            }
                        },
                        modifier = Modifier.fillMaxSize().align(Alignment.Center)
                    )
                }
            }
            Row(
                modifier = Modifier.align(Alignment.TopStart).fillMaxWidth().statusBarsPadding().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoryViewerDialog(
    group: StoryGroup,
    vm: UchqunViewModel,
    lang: String,
    onDismiss: () -> Unit
) {
    val uc = LocalUchqunColors.current
    var idx by remember(group.id) { mutableIntStateOf(0) }
    var progress by remember { mutableFloatStateOf(0f) }
    var showViews by remember { mutableStateOf(false) }
    var viewsData by remember { mutableStateOf<StoryViewsResponse?>(null) }
    val item = group.items.getOrNull(idx) ?: return

    LaunchedEffect(idx, group.id, showViews) {
        if (!group.own) vm.markStoryRead(group.id, item.id)
        if (!showViews) {
            progress = 0f
            while (progress < 1f) {
                delay(100)
                progress += 0.02f
            }
            if (idx < group.items.lastIndex) idx++ else onDismiss()
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            AsyncImage(
                model = vm.repo.storyUrl(group.id, item.id),
                imageLoader = vm.repo.imageLoader,
                contentDescription = group.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
            Column(modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                    group.items.forEachIndexed { i, _ ->
                        LinearProgressIndicator(
                            progress = { when { i < idx -> 1f; i == idx -> progress; else -> 0f } },
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.35f),
                            modifier = Modifier.weight(1f).height(3.dp).clip(CircleShape)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    UchqunAvatar(name = group.name, photoUrl = vm.repo.photoUrl(group.id), imageLoader = vm.repo.imageLoader, size = 36.dp, seed = group.id)
                    Spacer(Modifier.width(10.dp))
                    Text(group.name, color = Color.White, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White) }
                }
            }
            // Left/Right tap navigation
            Row(modifier = Modifier.fillMaxSize().padding(top = 100.dp, bottom = 90.dp)) {
                Box(modifier = Modifier.weight(1f).fillMaxSize().clickable { if (idx > 0) idx-- })
                Box(modifier = Modifier.weight(1f).fillMaxSize().clickable { if (idx < group.items.lastIndex) idx++ else onDismiss() })
            }
            if (group.own) {
                val scope = rememberCoroutineScope()
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(24.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0x99000000))
                        .clickable {
                            showViews = true
                            scope.launch { viewsData = vm.loadStoryViews(item.id) }
                        }
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(I18n.tr("viewers", lang), color = Color.White, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }

    if (showViews) {
        ModalBottomSheet(onDismissRequest = { showViews = false }) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Text("${I18n.tr("viewers", lang)} (${viewsData?.count ?: 0}) • ❤️ ${viewsData?.likes ?: 0}", style = MaterialTheme.typography.titleMedium, color = uc.textPrimary)
                Spacer(Modifier.height(10.dp))
                viewsData?.views.orEmpty().forEach { v ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(v.name, style = MaterialTheme.typography.bodyMedium, color = uc.textPrimary, modifier = Modifier.weight(1f))
                        if (v.like.isNotBlank()) Text(v.like, modifier = Modifier.padding(end = 8.dp))
                        Text(Formatters.dateTimeFull(v.date), style = MaterialTheme.typography.labelSmall, color = uc.textMuted)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InChatSearchSheet(
    vm: UchqunViewModel,
    lang: String,
    onDismiss: () -> Unit,
    onJump: (Long) -> Unit
) {
    val uc = LocalUchqunColors.current
    var q by remember { mutableStateOf("") }
    var hits by remember { mutableStateOf<List<ChatSearchHit>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = q,
                    onValueChange = { q = it },
                    placeholder = { Text(I18n.tr("search", lang)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = {
                    if (q.isNotBlank()) {
                        searching = true
                        scope.launch {
                            hits = vm.searchChat(q)
                            searching = false
                        }
                    }
                }) { Icon(Icons.Rounded.Search, contentDescription = I18n.tr("search", lang), tint = uc.accent) }
            }
            Spacer(Modifier.height(10.dp))
            if (searching) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally), color = uc.accent)
            } else if (hits.isEmpty()) {
                Text(I18n.tr("nothing_found", lang), style = MaterialTheme.typography.bodySmall, color = uc.textMuted, modifier = Modifier.padding(vertical = 12.dp))
            } else {
                LazyColumn(modifier = Modifier.height(300.dp)) {
                    items(hits) { h ->
                        Column(
                            modifier = Modifier.fillMaxWidth().clickable { onJump(h.id) }.padding(vertical = 8.dp)
                        ) {
                            Row {
                                Text(h.who, style = MaterialTheme.typography.labelMedium, color = uc.accent, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text(Formatters.dateTimeFull(h.date), style = MaterialTheme.typography.labelSmall, color = uc.textMuted)
                            }
                            Text(h.text, style = MaterialTheme.typography.bodyMedium, color = uc.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PinnedListSheet(pinned: List<PinnedMessage>, lang: String, onDismiss: () -> Unit, onJump: (Long) -> Unit) {
    val uc = LocalUchqunColors.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(I18n.tr("pinned_msgs", lang), style = MaterialTheme.typography.titleMedium, color = uc.textPrimary)
            Spacer(Modifier.height(10.dp))
            LazyColumn(modifier = Modifier.height(280.dp)) {
                items(pinned, key = { it.id }) { p ->
                    Column(modifier = Modifier.fillMaxWidth().clickable { onJump(p.id) }.padding(vertical = 8.dp)) {
                        Text(p.text.ifBlank { p.info }, style = MaterialTheme.typography.bodyMedium, color = uc.textPrimary, maxLines = 2)
                        Text(Formatters.dateTimeFull(p.date), style = MaterialTheme.typography.labelSmall, color = uc.textMuted)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduledListSheet(items: List<ScheduledItem>, lang: String, onDismiss: () -> Unit, onSendNow: (ScheduledItem) -> Unit, onDelete: (ScheduledItem) -> Unit) {
    val uc = LocalUchqunColors.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(I18n.tr("scheduled_msgs", lang), style = MaterialTheme.typography.titleMedium, color = uc.textPrimary)
            Spacer(Modifier.height(10.dp))
            items.forEach { s ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.text, style = MaterialTheme.typography.bodyMedium, color = uc.textPrimary, maxLines = 2)
                        Text(Formatters.dateTimeFull(s.date), style = MaterialTheme.typography.labelSmall, color = uc.accent)
                    }
                    TextButton(onClick = { onSendNow(s) }) { Text(I18n.tr("send_now", lang)) }
                    IconButton(onClick = { onDelete(s) }) { Icon(Icons.Rounded.Delete, contentDescription = null, tint = uc.danger) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsSheet(thread: ThreadResponse, loading: Boolean, lang: String, onSend: (String) -> Unit, onDismiss: () -> Unit) {
    val uc = LocalUchqunColors.current
    var draft by remember { mutableStateOf("") }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 20.dp)) {
            Text(thread.name.ifBlank { I18n.tr("comments", lang) }, style = MaterialTheme.typography.titleMedium, color = uc.textPrimary)
            Spacer(Modifier.height(8.dp))
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally), color = uc.accent)
            } else {
                LazyColumn(modifier = Modifier.height(260.dp)) {
                    items(thread.list) { c ->
                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                            Row {
                                Text(c.who, style = MaterialTheme.typography.labelMedium, color = uc.accent, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text(Formatters.dateTimeFull(c.date), style = MaterialTheme.typography.labelSmall, color = uc.textMuted)
                            }
                            Text(c.text, style = MaterialTheme.typography.bodyMedium, color = uc.textPrimary)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = draft, onValueChange = { draft = it }, placeholder = { Text(I18n.tr("write_comment", lang)) }, singleLine = true, modifier = Modifier.weight(1f))
                IconButton(onClick = { if (draft.isNotBlank()) { onSend(draft.trim()); draft = "" } }) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = I18n.tr("send", lang), tint = uc.accent)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForwardPickerSheet(dialogs: List<DialogItem>, lang: String, vm: UchqunViewModel, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    val uc = LocalUchqunColors.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 20.dp)) {
            Text(I18n.tr("forward_to", lang), style = MaterialTheme.typography.titleMedium, color = uc.textPrimary)
            Spacer(Modifier.height(8.dp))
            LazyColumn(modifier = Modifier.height(340.dp)) {
                items(dialogs, key = { it.id }) { d ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onSelect(d.id) }.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UchqunAvatar(name = d.name, photoUrl = vm.repo.photoUrl(d.id), imageLoader = vm.repo.imageLoader, size = 40.dp, seed = d.id, isSaved = d.kind == "saved")
                        Spacer(Modifier.width(12.dp))
                        Text(d.name, style = MaterialTheme.typography.bodyLarge, color = uc.textPrimary)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullPlayerSheet(playerState: PlayerState, audioPlayer: UchqunAudioPlayer, onDismiss: () -> Unit) {
    val uc = LocalUchqunColors.current
    val cur = playerState.current ?: return
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(92.dp).clip(RoundedCornerShape(24.dp)).background(uc.accentSoft), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = uc.accent, modifier = Modifier.size(44.dp))
            }
            Spacer(Modifier.height(14.dp))
            Text(cur.title, style = MaterialTheme.typography.titleLarge, color = uc.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (cur.artist.isNotBlank()) Text(cur.artist, style = MaterialTheme.typography.bodyMedium, color = uc.textMuted)
            Spacer(Modifier.height(16.dp))
            Slider(
                value = if (playerState.durationMs > 0) playerState.positionMs.toFloat() / playerState.durationMs else 0f,
                onValueChange = { audioPlayer.seekTo((it * playerState.durationMs).toLong()) }
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(Formatters.durationMs(playerState.positionMs), style = MaterialTheme.typography.labelSmall, color = uc.textMuted)
                Text(Formatters.durationMs(playerState.durationMs), style = MaterialTheme.typography.labelSmall, color = uc.textMuted)
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { audioPlayer.prev() }) { Icon(Icons.Rounded.SkipPrevious, contentDescription = "Prev", tint = uc.textPrimary, modifier = Modifier.size(34.dp)) }
                Box(
                    modifier = Modifier.size(64.dp).clip(CircleShape).background(uc.accent).clickable { audioPlayer.toggle() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play/Pause", tint = Color.White, modifier = Modifier.size(34.dp))
                }
                IconButton(onClick = { audioPlayer.next() }) { Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = uc.textPrimary, modifier = Modifier.size(34.dp)) }
            }
        }
    }
}
