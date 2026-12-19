package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Comment
import androidx.compose.material.icons.automirrored.rounded.InsertDriveFile
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.Formatters
import com.example.core.I18n
import com.example.core.PlayerState
import com.example.data.AdItem
import com.example.data.DialogItem
import com.example.data.MessageItem
import com.example.ui.UchqunViewModel
import com.example.ui.components.GlassSurface
import com.example.ui.components.ReadTicks
import com.example.ui.theme.LocalAppPrefs
import com.example.ui.theme.LocalUchqunColors
import kotlin.math.roundToInt

/**
 * Grouped display entry: either a single message or an album of 2..10 photos sharing `grp`.
 */
sealed class ChatDisplayItem {
    data class DateHeader(val label: String, val key: String) : ChatDisplayItem()
    data class Single(val msg: MessageItem) : ChatDisplayItem()
    data class Album(val groupKey: String, val messages: List<MessageItem>) : ChatDisplayItem()
    data class AdCard(val ad: AdItem) : ChatDisplayItem()
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun MessageBubbleRow(
    chat: DialogItem,
    msg: MessageItem,
    albumItems: List<MessageItem>? = null,
    replyTarget: MessageItem?,
    highlighted: Boolean,
    transcription: String?,
    isTranscribing: Boolean,
    playerState: PlayerState,
    vm: UchqunViewModel,
    onReply: (MessageItem) -> Unit,
    onLongPress: (MessageItem) -> Unit,
    onOpenPhoto: (String, String) -> Unit,
    onOpenVideo: (String, String) -> Unit,
    onOpenComments: (MessageItem) -> Unit,
    onJumpToMsg: (Long) -> Unit,
    onReactChipClick: (MessageItem, String) -> Unit
) {
    val uc = LocalUchqunColors.current
    val prefs = LocalAppPrefs.current
    val lang = prefs.language
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    if (msg.media == "service") {
        Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassSurface(shape = RoundedCornerShape(999.dp)) {
                Text(
                    text = msg.text,
                    style = MaterialTheme.typography.labelSmall,
                    color = uc.textMuted,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }
        return
    }

    var dragX by remember { mutableFloatStateOf(0f) }
    val mine = msg.out && chat.kind != "channel"
    val isSticker = msg.media == "sticker" && albumItems == null

    val bubbleShape = RoundedCornerShape(
        topStart = 20.dp,
        topEnd = 20.dp,
        bottomStart = if (mine) 20.dp else 6.dp,
        bottomEnd = if (mine) 6.dp else 20.dp
    )
    val baseBg = if (mine) uc.bubbleMine else uc.bubbleOther
    val bubbleBg by animateColorAsState(
        if (highlighted) uc.accent.copy(alpha = 0.35f) else baseBg,
        label = "bubbleFlash"
    )
    val fg = if (mine) uc.bubbleMineText else uc.bubbleOtherText

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 3.dp)
            .offset { IntOffset(dragX.roundToInt(), 0) }
            .pointerInput(msg.id) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (dragX < -110f) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onReply(msg)
                        }
                        dragX = 0f
                    },
                    onDragCancel = { dragX = 0f },
                    onHorizontalDrag = { _, amt ->
                        val next = (dragX + amt).coerceIn(-160f, 0f)
                        dragX = next
                    }
                )
            },
        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start
    ) {
        if (dragX < -40f) {
            Icon(
                Icons.AutoMirrored.Rounded.Reply,
                contentDescription = null,
                tint = uc.accent,
                modifier = Modifier.align(Alignment.CenterVertically).padding(end = 6.dp).size(20.dp)
            )
        }
        Column(
            modifier = Modifier
                .widthIn(min = 96.dp, max = 310.dp)
                .then(
                    if (isSticker) Modifier
                    else Modifier.clip(bubbleShape).background(bubbleBg, bubbleShape)
                )
                .combinedClickable(
                    onClick = {},
                    onLongClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongPress(msg)
                    }
                )
                .padding(if (isSticker) 2.dp else 10.dp)
        ) {
            // Sender header for groups / via bot
            if (!mine && chat.kind == "group" && msg.who.isNotBlank()) {
                Text(
                    text = msg.who,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = uc.accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable {
                        if (msg.uid.isNotBlank()) vm.openProfile(msg.uid)
                    }
                )
            }
            if (msg.via.isNotBlank()) {
                Text(
                    text = "@${msg.via} orqali",
                    style = MaterialTheme.typography.labelSmall,
                    color = uc.accent,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Reply preview bar
            if (msg.reply > 0L) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(uc.accent.copy(alpha = 0.12f))
                        .clickable { onJumpToMsg(msg.reply) }
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.width(3.dp).height(26.dp).background(uc.accent, CircleShape))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = replyTarget?.who?.ifBlank { I18n.tr("reply", lang) } ?: I18n.tr("reply", lang),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = uc.accent,
                            maxLines = 1
                        )
                        Text(
                            text = replyTarget?.text?.ifBlank { replyTarget.media } ?: "#${msg.reply}",
                            style = MaterialTheme.typography.labelSmall,
                            color = fg.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Album grid
            if (!albumItems.isNullOrEmpty() && albumItems.size > 1) {
                val rows = albumItems.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.clip(RoundedCornerShape(14.dp))) {
                    rows.forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.fillMaxWidth()) {
                            pair.forEach { item ->
                                val url = vm.repo.mediaUrl(chat.id, item.id)
                                AsyncImage(
                                    model = url,
                                    imageLoader = vm.repo.imageLoader,
                                    contentDescription = "Photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onOpenPhoto(url, item.text) }
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
            } else {
                // Single media content
                when (msg.media) {
                    "photo" -> {
                        val url = vm.repo.mediaUrl(chat.id, msg.id)
                        AsyncImage(
                            model = url,
                            imageLoader = vm.repo.imageLoader,
                            contentDescription = "Photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(if (msg.w > 0 && msg.h > 0) (msg.w.toFloat() / msg.h.toFloat()).coerceIn(0.65f, 1.8f) else 1.2f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenPhoto(url, msg.text) }
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                    "sticker" -> {
                        AsyncImage(
                            model = vm.repo.mediaUrl(chat.id, msg.id),
                            imageLoader = vm.repo.imageLoader,
                            contentDescription = msg.alt.ifBlank { "Sticker" },
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(164.dp)
                        )
                    }
                    "video" -> {
                        val thumb = vm.repo.thumbUrl(chat.id, msg.id)
                        val streamUrl = vm.repo.mediaUrl(chat.id, msg.id)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.4f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.Black)
                                .clickable { onOpenVideo(streamUrl, msg.file.ifBlank { "Video" }) }
                        ) {
                            AsyncImage(
                                model = thumb,
                                imageLoader = vm.repo.imageLoader,
                                contentDescription = "Video",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xAA000000)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(30.dp))
                            }
                            Surface(
                                color = Color(0x99000000),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
                            ) {
                                Text(
                                    text = listOf(Formatters.duration(msg.dur), Formatters.fileSize(msg.size)).filter { it.isNotBlank() }.joinToString(" • "),
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                    "voice" -> {
                        val url = vm.repo.mediaUrl(chat.id, msg.id)
                        val isThis = playerState.current?.url == url
                        val playing = isThis && playerState.isPlaying
                        val progress = if (isThis && playerState.durationMs > 0L) {
                            (playerState.positionMs.toFloat() / playerState.durationMs).coerceIn(0f, 1f)
                        } else 0f

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(uc.accent)
                                    .clickable { vm.playChatAudio(msg) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isThis && playerState.isBuffering) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(
                                        if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "Voice",
                                        tint = Color.White
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                // Stylized waveform bar
                                LinearProgressIndicator(
                                    progress = { progress },
                                    color = uc.accent,
                                    trackColor = fg.copy(alpha = 0.2f),
                                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (isThis && playerState.durationMs > 0)
                                        "${Formatters.durationMs(playerState.positionMs)} / ${Formatters.durationMs(playerState.durationMs)}"
                                    else Formatters.duration(msg.dur),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fg.copy(alpha = 0.7f)
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                color = uc.accent.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.clickable { vm.transcribeVoice(msg) }
                            ) {
                                if (isTranscribing) {
                                    CircularProgressIndicator(modifier = Modifier.padding(8.dp).size(14.dp), strokeWidth = 2.dp, color = uc.accent)
                                } else {
                                    Text(
                                        text = "Aa",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = uc.accent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                        if (!transcription.isNullOrBlank()) {
                            Surface(
                                color = fg.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                            ) {
                                Text(
                                    text = transcription,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = fg,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                    "audio" -> {
                        val url = vm.repo.mediaUrl(chat.id, msg.id)
                        val isThis = playerState.current?.url == url
                        val playing = isThis && playerState.isPlaying
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { vm.playChatAudio(msg) }
                                .padding(vertical = 3.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(44.dp).clip(CircleShape).background(uc.accent),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isThis && playerState.isBuffering) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(
                                        if (playing) Icons.Rounded.Pause else Icons.Rounded.MusicNote,
                                        contentDescription = "Music",
                                        tint = Color.White
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = msg.title.ifBlank { msg.file.ifBlank { "Audio" } },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = fg,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = listOf(msg.artist, Formatters.duration(msg.dur)).filter { it.isNotBlank() }.joinToString(" • "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fg.copy(alpha = 0.72f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (isThis && playerState.durationMs > 0L) {
                            LinearProgressIndicator(
                                progress = { (playerState.positionMs.toFloat() / playerState.durationMs).coerceIn(0f, 1f) },
                                color = uc.accent,
                                trackColor = fg.copy(alpha = 0.18f),
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp).height(3.dp).clip(CircleShape)
                            )
                        }
                    }
                    "file" -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val url = vm.repo.fileUrl(chat.id, msg.id)
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                }
                                .padding(vertical = 3.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(uc.accentSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.InsertDriveFile, contentDescription = null, tint = uc.accent)
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(msg.file.ifBlank { "File" }, style = MaterialTheme.typography.titleSmall, color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(Formatters.fileSize(msg.size), style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.65f))
                            }
                            Icon(Icons.Rounded.Download, contentDescription = "Download", tint = uc.accent, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // Text content
            if (msg.text.isNotBlank()) {
                Text(
                    text = msg.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = fg,
                    modifier = Modifier.padding(top = if (msg.media.isNotBlank() && !isSticker) 2.dp else 0.dp)
                )
            }

            // Inline buttons
            if (msg.btns.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    msg.btns.forEach { b ->
                        Surface(
                            color = uc.accent.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().clickable {
                                if (b.u.startsWith("http")) {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(b.u)))
                                }
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(b.t, style = MaterialTheme.typography.labelMedium, color = uc.accent, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (b.u.isNotBlank()) {
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = uc.accent, modifier = Modifier.size(13.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Reactions row
            if (msg.reacts.isNotEmpty()) {
                Spacer(Modifier.height(5.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    msg.reacts.forEach { r ->
                        Surface(
                            color = if (r.me) uc.accent.copy(alpha = 0.25f) else fg.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.clickable { onReactChipClick(msg, r.e) }
                        ) {
                            Text(
                                text = "${r.e} ${r.n}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (r.me) uc.accent else fg,
                                fontWeight = if (r.me) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Metadata footer (edited, deleted, pinned, views, time, ticks)
            Row(
                modifier = Modifier.align(Alignment.End).padding(top = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (msg.pinned) {
                    Icon(Icons.Rounded.PushPin, contentDescription = "Pinned", tint = fg.copy(alpha = 0.55f), modifier = Modifier.size(12.dp))
                }
                if (msg.deleted && prefs.features.deletedBadge) {
                    Text(I18n.tr("deleted", lang), style = MaterialTheme.typography.labelSmall, color = uc.danger, fontStyle = FontStyle.Italic)
                } else if (msg.edited && prefs.features.editedBadge) {
                    Text(I18n.tr("edited", lang), style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.58f), fontStyle = FontStyle.Italic)
                }
                if (msg.views != null) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, tint = fg.copy(alpha = 0.55f), modifier = Modifier.size(12.dp))
                    Text(Formatters.compactCount(msg.views), style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.58f))
                }
                Text(
                    text = Formatters.timeShort(msg.date),
                    style = MaterialTheme.typography.labelSmall,
                    color = fg.copy(alpha = 0.6f)
                )
                if (mine) {
                    ReadTicks(read = msg.read, size = 14.dp)
                }
            }

            // Channel comments button
            if (chat.kind == "channel" && msg.comments != null) {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(uc.accentSoft)
                        .clickable { onOpenComments(msg) }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Comment, contentDescription = null, tint = uc.accent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (msg.comments > 0) "${msg.comments} ${I18n.tr("comments", lang)}" else I18n.tr("comments", lang),
                        style = MaterialTheme.typography.labelMedium,
                        color = uc.accent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun ChannelAdCard(
    ad: AdItem,
    lang: String,
    onView: () -> Unit,
    onClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val uc = LocalUchqunColors.current
    onView()
    GlassSurface(
        shape = RoundedCornerShape(18.dp),
        borderColor = uc.accent.copy(alpha = 0.3f),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Campaign, contentDescription = null, tint = uc.accent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Surface(color = uc.accentSoft, shape = RoundedCornerShape(6.dp)) {
                    Text(I18n.tr("ad_badge", lang), style = MaterialTheme.typography.labelSmall, color = uc.accent, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = I18n.tr("ad_hide", lang),
                    style = MaterialTheme.typography.labelSmall,
                    color = uc.textMuted,
                    modifier = Modifier.clickable(onClick = onDismiss)
                )
            }
            Spacer(Modifier.height(6.dp))
            if (ad.title.isNotBlank()) {
                Text(ad.title, style = MaterialTheme.typography.titleSmall, color = uc.textPrimary)
            }
            if (ad.text.isNotBlank()) {
                Text(ad.text, style = MaterialTheme.typography.bodySmall, color = uc.textMuted, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
            if (ad.button.isNotBlank() && ad.url.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = uc.accent,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
                ) {
                    Text(
                        text = ad.button,
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(vertical = 8.dp).align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}
