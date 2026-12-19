package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.InsertDriveFile
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Forward
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.core.Formatters
import com.example.core.I18n
import com.example.core.PlayerState
import com.example.data.MessageItem
import com.example.data.ReactInfoResponse
import com.example.ui.MainUiState
import com.example.ui.UchqunViewModel
import com.example.ui.components.AuroraBackground
import com.example.ui.components.GlassSurface
import com.example.ui.components.UchqunAvatar
import com.example.ui.theme.LocalAppPrefs
import com.example.ui.theme.LocalUchqunColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    vm: UchqunViewModel,
    state: MainUiState,
    playerState: PlayerState
) {
    val chat = state.activeChat ?: return
    val uc = LocalUchqunColors.current
    val prefs = LocalAppPrefs.current
    val lang = prefs.language
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    BackHandler { vm.closeChat() }

    var draft by remember { mutableStateOf("") }
    var showStickers by remember { mutableStateOf(false) }
    var showAttachMenu by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }
    var showSearchSheet by remember { mutableStateOf(false) }
    var showPinnedSheet by remember { mutableStateOf(false) }
    var showScheduledSheet by remember { mutableStateOf(false) }
    var showPlayerSheet by remember { mutableStateOf(false) }
    var menuMsg by remember { mutableStateOf<MessageItem?>(null) }
    var menuReactInfo by remember { mutableStateOf<ReactInfoResponse?>(null) }
    var lightboxMedia by remember { mutableStateOf<Pair<String, String>?>(null) }
    var videoMedia by remember { mutableStateOf<Pair<String, String>?>(null) }

    // Voice recording state
    var recording by remember { mutableStateOf(false) }
    var recordSec by remember { mutableIntStateOf(0) }

    val micPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            if (vm.voiceRecorder.start()) {
                recording = true
                recordSec = 0
            }
        } else {
            vm.showToast("Mikrofon ruxsati berilmadi")
        }
    }

    LaunchedEffect(recording) {
        while (recording) {
            delay(1000)
            recordSec++
        }
    }

    // Load edit text when editing a message
    LaunchedEffect(state.editingMsg?.id) {
        state.editingMsg?.let { draft = it.text }
    }

    // Pickers
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(10)) { uris ->
        if (uris.isNotEmpty()) vm.openPhotoEditor(uris)
    }
    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            val name = queryFileName(context, uri) ?: "file_${System.currentTimeMillis()}"
            val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
            vm.uploadFileUri(uri, name, mime)
        }
    }

    // Build display items (date headers, grouped photo albums, channel ad card)
    val displayItems = remember(state.messages, state.ads, state.dismissedAdIds, chat.kind) {
        val out = mutableListOf<ChatDisplayItem>()
        var lastDay = ""
        val byGrp = state.messages.filter { it.grp.isNotBlank() && it.media == "photo" }.groupBy { it.grp }
        val emittedGrp = mutableSetOf<String>()
        val channelAd = if (chat.kind == "channel") {
            state.ads.firstOrNull { it.type != "notice" && it.on && it.id !in state.dismissedAdIds }
        } else null
        var insertedAd = false

        state.messages.forEachIndexed { idx, msg ->
            val day = Formatters.dayKey(msg.date)
            if (day != lastDay && msg.date > 0L) {
                out += ChatDisplayItem.DateHeader(Formatters.dateDivider(msg.date, lang), "day_${day}_$idx")
                lastDay = day
            }
            if (msg.grp.isNotBlank() && msg.media == "photo") {
                val grp = byGrp[msg.grp].orEmpty()
                if (grp.size > 1) {
                    if (emittedGrp.add(msg.grp)) {
                        out += ChatDisplayItem.Album(msg.grp, grp)
                    }
                    return@forEachIndexed
                }
            }
            out += ChatDisplayItem.Single(msg)
            if (channelAd != null && !insertedAd && idx == (state.messages.size / 2).coerceAtLeast(1)) {
                out += ChatDisplayItem.AdCard(channelAd)
                insertedAd = true
            }
        }
        out
    }

    val listState = rememberLazyListState()
    LaunchedEffect(displayItems.size) {
        if (displayItems.isNotEmpty() && state.highlightMsgId == null) {
            listState.scrollToItem(displayItems.lastIndex)
        }
    }

    val msgById = remember(state.messages) { state.messages.associateBy { it.id } }

    AuroraBackground(wallpaperUri = prefs.wallpaperUri, imageLoader = vm.repo.imageLoader) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Top Header
            GlassSurface(
                strong = true,
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { vm.closeChat() }, modifier = Modifier.testTag("chat_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = I18n.tr("back", lang), tint = uc.textPrimary)
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { if (chat.kind != "saved") vm.openProfile(chat.id) }
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UchqunAvatar(
                            name = chat.name,
                            photoUrl = if (chat.kind == "saved") null else vm.repo.photoUrl(chat.id),
                            imageLoader = vm.repo.imageLoader,
                            size = 40.dp,
                            seed = chat.id,
                            isSaved = chat.kind == "saved"
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = chat.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = uc.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when {
                                    state.ghostOn -> I18n.tr("ghost_title", lang)
                                    chat.kind == "channel" -> "Kanal"
                                    chat.kind == "group" -> "Guruh"
                                    chat.username.isNotBlank() -> "@${chat.username}"
                                    else -> "online"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (state.ghostOn) uc.ghostGlow else uc.accent,
                                maxLines = 1
                            )
                        }
                    }
                    if (state.scheduledList.isNotEmpty()) {
                        IconButton(onClick = { showScheduledSheet = true }, modifier = Modifier.testTag("chat_scheduled_button")) {
                            Icon(Icons.Rounded.Schedule, contentDescription = I18n.tr("scheduled_msgs", lang), tint = uc.accent)
                        }
                    }
                    IconButton(onClick = { showSearchSheet = true }, modifier = Modifier.testTag("chat_search_button")) {
                        Icon(Icons.Rounded.Search, contentDescription = I18n.tr("search", lang), tint = uc.textPrimary)
                    }
                }
            }

            // Floating Mini Music + Pinned Message Bar
            val showMusicBar = prefs.features.musicBar && playerState.current != null
            val showPinBar = prefs.features.pinBar && state.pinnedList.isNotEmpty()
            AnimatedVisibility(visible = showMusicBar || showPinBar) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (showMusicBar && playerState.current != null) {
                        val trk = playerState.current!!
                        GlassSurface(
                            strong = true,
                            shape = RoundedCornerShape(14.dp),
                            onClick = { showPlayerSheet = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { vm.audioPlayer.toggle() }, modifier = Modifier.size(36.dp)) {
                                    Icon(
                                        if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = uc.accent
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(trk.title, style = MaterialTheme.typography.labelMedium, color = uc.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    if (trk.artist.isNotBlank()) {
                                        Text(trk.artist, style = MaterialTheme.typography.labelSmall, color = uc.textMuted, maxLines = 1)
                                    }
                                }
                                IconButton(onClick = { vm.audioPlayer.next() }, modifier = Modifier.size(36.dp)) {
                                    Icon(Icons.Rounded.SkipNext, contentDescription = null, tint = uc.textPrimary)
                                }
                                IconButton(onClick = { vm.audioPlayer.stop() }, modifier = Modifier.size(36.dp)) {
                                    Icon(Icons.Rounded.Close, contentDescription = null, tint = uc.textMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                    if (showPinBar) {
                        val topPin = state.pinnedList.first()
                        GlassSurface(
                            strong = true,
                            shape = RoundedCornerShape(14.dp),
                            onClick = {
                                vm.highlightMessage(topPin.id)
                                val idx = displayItems.indexOfFirst { it is ChatDisplayItem.Single && it.msg.id == topPin.id }
                                if (idx >= 0) scope.launch { listState.animateScrollToItem(idx) }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.PushPin, contentDescription = null, tint = uc.accent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(I18n.tr("pinned_msg", lang), style = MaterialTheme.typography.labelSmall, color = uc.accent, fontWeight = FontWeight.Bold)
                                    Text(topPin.text.ifBlank { topPin.info }, style = MaterialTheme.typography.bodySmall, color = uc.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                TextButton(onClick = { showPinnedSheet = true }) {
                                    Text(state.pinnedList.size.toString(), color = uc.accent)
                                }
                            }
                        }
                    }
                }
            }

            // Messages List
            Box(modifier = Modifier.weight(1f)) {
                if (state.messagesLoading && state.messages.isEmpty()) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = uc.accent)
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(displayItems, key = {
                            when (it) {
                                is ChatDisplayItem.DateHeader -> it.key
                                is ChatDisplayItem.Single -> "m_${it.msg.id}"
                                is ChatDisplayItem.Album -> "a_${it.groupKey}"
                                is ChatDisplayItem.AdCard -> "ad_${it.ad.id}"
                            }
                        }) { item ->
                            when (item) {
                                is ChatDisplayItem.DateHeader -> {
                                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                        GlassSurface(shape = RoundedCornerShape(999.dp)) {
                                            Text(item.label, style = MaterialTheme.typography.labelSmall, color = uc.textMuted, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                                        }
                                    }
                                }
                                is ChatDisplayItem.AdCard -> {
                                    ChannelAdCard(
                                        ad = item.ad,
                                        lang = lang,
                                        onView = { vm.recordAdView(item.ad.id) },
                                        onClick = {
                                            vm.recordAdClick(item.ad.id)
                                            if (item.ad.url.startsWith("http")) {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.ad.url)))
                                            }
                                        },
                                        onDismiss = { vm.dismissAd(item.ad.id) }
                                    )
                                }
                                is ChatDisplayItem.Album -> {
                                    val first = item.messages.first()
                                    val captioned = item.messages.firstOrNull { it.text.isNotBlank() } ?: first
                                    MessageBubbleRow(
                                        chat = chat,
                                        msg = captioned,
                                        albumItems = item.messages,
                                        replyTarget = msgById[first.reply],
                                        highlighted = state.highlightMsgId == captioned.id,
                                        transcription = state.transcriptions[captioned.id],
                                        isTranscribing = captioned.id in state.transcribingIds,
                                        playerState = playerState,
                                        vm = vm,
                                        onReply = { vm.setReply(it) },
                                        onLongPress = { m ->
                                            menuMsg = m
                                            menuReactInfo = null
                                            scope.launch { menuReactInfo = vm.loadReactInfo(m.id) }
                                        },
                                        onOpenPhoto = { u, cap -> lightboxMedia = u to cap },
                                        onOpenVideo = { u, t -> videoMedia = u to t },
                                        onOpenComments = { vm.openComments(it) },
                                        onJumpToMsg = { id ->
                                            vm.highlightMessage(id)
                                            val idx = displayItems.indexOfFirst { it is ChatDisplayItem.Single && it.msg.id == id }
                                            if (idx >= 0) scope.launch { listState.animateScrollToItem(idx) }
                                        },
                                        onReactChipClick = { m, e -> vm.reactToMessage(m, e) }
                                    )
                                }
                                is ChatDisplayItem.Single -> {
                                    val m = item.msg
                                    MessageBubbleRow(
                                        chat = chat,
                                        msg = m,
                                        replyTarget = msgById[m.reply],
                                        highlighted = state.highlightMsgId == m.id,
                                        transcription = state.transcriptions[m.id],
                                        isTranscribing = m.id in state.transcribingIds,
                                        playerState = playerState,
                                        vm = vm,
                                        onReply = { vm.setReply(it) },
                                        onLongPress = { selected ->
                                            menuMsg = selected
                                            menuReactInfo = null
                                            scope.launch { menuReactInfo = vm.loadReactInfo(selected.id) }
                                        },
                                        onOpenPhoto = { u, cap -> lightboxMedia = u to cap },
                                        onOpenVideo = { u, t -> videoMedia = u to t },
                                        onOpenComments = { vm.openComments(it) },
                                        onJumpToMsg = { id ->
                                            vm.highlightMessage(id)
                                            val idx = displayItems.indexOfFirst { it is ChatDisplayItem.Single && it.msg.id == id }
                                            if (idx >= 0) scope.launch { listState.animateScrollToItem(idx) }
                                        },
                                        onReactChipClick = { msg, e -> vm.reactToMessage(msg, e) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Upload progress banner
            state.uploadState?.let { up ->
                GlassSurface(strong = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (up.isSendingToTelegram) "Telegramga yuborilmoqda… ${up.progress}%" else "${up.fileName} (${up.progress}%)",
                                style = MaterialTheme.typography.labelSmall,
                                color = uc.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(progress = { up.progress / 100f }, modifier = Modifier.fillMaxWidth(), color = uc.accent)
                        }
                        IconButton(onClick = { vm.cancelUpload() }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = I18n.tr("cancel", lang), tint = uc.danger)
                        }
                    }
                }
            }

            // Sticker drawer
            AnimatedVisibility(visible = showStickers) {
                LaunchedEffect(Unit) { vm.loadStickers() }
                GlassSurface(strong = true, shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp), modifier = Modifier.fillMaxWidth().height(230.dp)) {
                    Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                        var selectedPack by remember { mutableStateOf("recent") }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(bottom = 6.dp)) {
                            item {
                                Surface(
                                    color = if (selectedPack == "recent") uc.accentSoft else Color.Transparent,
                                    shape = RoundedCornerShape(999.dp),
                                    modifier = Modifier.clickable { selectedPack = "recent" }
                                ) {
                                    Text("Yaqinda", style = MaterialTheme.typography.labelSmall, color = uc.textPrimary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            }
                            items(state.stickers.sets) { pack ->
                                Surface(
                                    color = if (selectedPack == pack.id) uc.accentSoft else Color.Transparent,
                                    shape = RoundedCornerShape(999.dp),
                                    modifier = Modifier.clickable {
                                        selectedPack = pack.id
                                        vm.loadStickerPack(pack.id)
                                    }
                                ) {
                                    Text(pack.title, style = MaterialTheme.typography.labelSmall, color = uc.textPrimary, maxLines = 1, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            }
                        }
                        val items = if (selectedPack == "recent") state.stickers.recent else state.stickerPackItems[selectedPack].orEmpty()
                        LazyVerticalGrid(columns = GridCells.Fixed(4), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(items, key = { it.id }) { st ->
                                AsyncImage(
                                    model = vm.repo.stickerUrl(st.id),
                                    imageLoader = vm.repo.imageLoader,
                                    contentDescription = st.alt,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            vm.sendSticker(st.id)
                                            showStickers = false
                                        }
                                )
                            }
                        }
                    }
                }
            }

            // Reply / Edit Banner
            val bannerReply = state.replyTo
            val bannerEdit = state.editingMsg
            if (bannerReply != null || bannerEdit != null) {
                GlassSurface(strong = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (bannerEdit != null) Icons.Rounded.Edit else Icons.AutoMirrored.Rounded.Reply, contentDescription = null, tint = uc.accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (bannerEdit != null) I18n.tr("edit_hint", lang) else bannerReply?.who.orEmpty().ifBlank { I18n.tr("reply", lang) },
                                style = MaterialTheme.typography.labelSmall,
                                color = uc.accent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = (bannerEdit ?: bannerReply)?.text.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = uc.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { vm.setReply(null); vm.setEditing(null); if (bannerEdit != null) draft = "" }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = I18n.tr("cancel", lang), tint = uc.textMuted)
                        }
                    }
                }
            }

            // Composer OR Read-only Channel Mute bar
            if (chat.readOnly) {
                GlassSurface(
                    strong = true,
                    shape = RoundedCornerShape(999.dp),
                    onClick = { vm.toggleMute(chat) },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp).height(50.dp).testTag("channel_mute_bar")
                ) {
                    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (chat.muted) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff, contentDescription = null, tint = uc.accent)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = I18n.tr(if (chat.muted) "unmute" else "mute", lang).uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = uc.accent
                        )
                    }
                }
            } else if (recording) {
                GlassSurface(strong = true, shape = RoundedCornerShape(999.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp).height(54.dp)) {
                    Row(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(uc.danger))
                        Spacer(Modifier.width(10.dp))
                        Text(Formatters.duration(recordSec), style = MaterialTheme.typography.titleMedium, color = uc.textPrimary, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = {
                            vm.voiceRecorder.cancel()
                            recording = false
                        }) { Text(I18n.tr("cancel", lang), color = uc.danger) }
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(uc.accent)
                                .clickable {
                                    recording = false
                                    val pair = vm.voiceRecorder.stop()
                                    if (pair != null) vm.sendVoiceFile(pair.first, pair.second)
                                    else vm.showToast(I18n.tr("too_short", lang))
                                }
                                .testTag("voice_send_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = I18n.tr("send", lang), tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Attach button with dropdown
                    Box {
                        GlassSurface(strong = true, shape = CircleShape, modifier = Modifier.size(48.dp)) {
                            IconButton(onClick = { showAttachMenu = true }, modifier = Modifier.fillMaxSize().testTag("attach_button")) {
                                Icon(Icons.Rounded.AttachFile, contentDescription = "Attach", tint = uc.textPrimary)
                            }
                        }
                        DropdownMenu(expanded = showAttachMenu, onDismissRequest = { showAttachMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("Galereya (Rasm muharriri)") },
                                leadingIcon = { Icon(Icons.Rounded.PhotoLibrary, contentDescription = null) },
                                onClick = {
                                    showAttachMenu = false
                                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Fayl / Video (2 GB gacha)") },
                                leadingIcon = { Icon(Icons.AutoMirrored.Rounded.InsertDriveFile, contentDescription = null) },
                                onClick = {
                                    showAttachMenu = false
                                    filePicker.launch(arrayOf("*/*"))
                                }
                            )
                        }
                    }

                    // Pill input
                    GlassSurface(
                        strong = true,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                if (draft.isEmpty()) {
                                    Text(
                                        text = if (state.editingMsg != null) I18n.tr("edit_hint", lang) else I18n.tr("message_hint", lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = uc.textMuted
                                    )
                                }
                                BasicTextField(
                                    value = draft,
                                    onValueChange = { draft = it },
                                    maxLines = 4,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = uc.textPrimary),
                                    cursorBrush = SolidColor(uc.accent),
                                    modifier = Modifier.fillMaxWidth().testTag("composer_input")
                                )
                            }
                            IconButton(onClick = { showStickers = !showStickers }, modifier = Modifier.size(36.dp).testTag("stickers_button")) {
                                Icon(Icons.Rounded.SentimentSatisfiedAlt, contentDescription = I18n.tr("stickers", lang), tint = if (showStickers) uc.accent else uc.textMuted)
                            }
                        }
                    }

                    // Send (long press to schedule) OR Mic button
                    val hasText = draft.trim().isNotEmpty()
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(uc.accent)
                            .pointerInput(hasText) {
                                detectTapGestures(
                                    onTap = {
                                        if (hasText) {
                                            vm.sendText(draft)
                                            draft = ""
                                        } else {
                                            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                            if (granted) {
                                                if (vm.voiceRecorder.start()) {
                                                    recording = true
                                                    recordSec = 0
                                                }
                                            } else {
                                                micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            }
                                        }
                                    },
                                    onLongPress = {
                                        if (hasText) {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            showScheduleDialog = true
                                        }
                                    }
                                )
                            }
                            .testTag(if (hasText) "send_button" else "mic_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (hasText) Icons.AutoMirrored.Rounded.Send else Icons.Rounded.Mic,
                            contentDescription = if (hasText) I18n.tr("send", lang) else I18n.tr("voice_msg", lang),
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }

    // Message Long-Press Context Sheet
    val target = menuMsg
    if (target != null) {
        ModalBottomSheet(onDismissRequest = { menuMsg = null }) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
                // Quick reactions strip
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    listOf("👍", "❤️", "🔥", "😂", "👏", "😮", "😢").forEach { emoji ->
                        Text(
                            text = emoji,
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    vm.reactToMessage(target, emoji)
                                    menuMsg = null
                                }
                                .padding(6.dp)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                menuReactInfo?.let { info ->
                    val stats = buildList {
                        info.views?.let { add("👁 $it") }
                        if (info.reacted.isNotEmpty()) add("Reaksiyalar: ${info.reacted.size}")
                        info.readers?.let { add("O‘qiganlar: ${it.size}") }
                        if (info.readAt > 0L) add("O‘qildi: ${Formatters.dateTimeFull(info.readAt)}")
                    }.joinToString("  •  ")
                    if (stats.isNotBlank()) {
                        Text(stats, style = MaterialTheme.typography.labelSmall, color = uc.textMuted, modifier = Modifier.padding(bottom = 8.dp))
                    }
                }
                ContextSheetRow(Icons.AutoMirrored.Rounded.Reply, I18n.tr("reply", lang)) { vm.setReply(target); menuMsg = null }
                if (target.text.isNotBlank()) {
                    ContextSheetRow(Icons.Rounded.ContentCopy, I18n.tr("copy", lang)) {
                        clipboard.setText(AnnotatedString(target.text))
                        vm.showToast(I18n.tr("copied", lang))
                        menuMsg = null
                    }
                }
                if (target.out && target.text.isNotBlank()) {
                    ContextSheetRow(Icons.Rounded.Edit, I18n.tr("edit", lang)) { vm.setEditing(target); menuMsg = null }
                }
                ContextSheetRow(Icons.Rounded.PushPin, I18n.tr(if (target.pinned) "unpin" else "pin", lang)) {
                    vm.pinMessage(target, !target.pinned)
                    menuMsg = null
                }
                ContextSheetRow(Icons.Rounded.Forward, I18n.tr("forward", lang)) {
                    vm.openForwardPicker(target)
                    menuMsg = null
                }
                ContextSheetRow(Icons.Rounded.Delete, I18n.tr("delete_me", lang), uc.danger) {
                    vm.deleteMessage(target, forAll = false)
                    menuMsg = null
                }
                if (target.out || chat.kind == "channel") {
                    ContextSheetRow(Icons.Rounded.Delete, I18n.tr("delete_all", lang), uc.danger) {
                        vm.deleteMessage(target, forAll = true)
                        menuMsg = null
                    }
                }
            }
        }
    }

    // Schedule dialog
    if (showScheduleDialog) {
        val nowSec = System.currentTimeMillis() / 1000L
        AlertDialog(
            onDismissRequest = { showScheduleDialog = false },
            title = { Text(I18n.tr("schedule_title", lang)) },
            text = {
                Column {
                    TextButton(onClick = { vm.sendText(draft, nowSec + 3600); draft = ""; showScheduleDialog = false }) { Text(I18n.tr("in_1_hour", lang)) }
                    TextButton(onClick = {
                        val cal = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 20); set(Calendar.MINUTE, 0) }
                        if (cal.timeInMillis < System.currentTimeMillis()) cal.add(Calendar.DAY_OF_YEAR, 1)
                        vm.sendText(draft, cal.timeInMillis / 1000L); draft = ""; showScheduleDialog = false
                    }) { Text(I18n.tr("today_20", lang)) }
                    TextButton(onClick = {
                        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1); set(Calendar.HOUR_OF_DAY, 9); set(Calendar.MINUTE, 0) }
                        vm.sendText(draft, cal.timeInMillis / 1000L); draft = ""; showScheduleDialog = false
                    }) { Text(I18n.tr("tomorrow_9", lang)) }
                }
            },
            confirmButton = { TextButton(onClick = { showScheduleDialog = false }) { Text(I18n.tr("cancel", lang)) } }
        )
    }

    // Sub-sheets
    lightboxMedia?.let { (url, caption) ->
        PhotoLightboxDialog(url = url, caption = caption, imageLoader = vm.repo.imageLoader, onDismiss = { lightboxMedia = null })
    }
    videoMedia?.let { (url, title) ->
        VideoPlayerDialog(url = url, title = title, okHttpClient = vm.repo.okHttpClient, onDismiss = { videoMedia = null })
    }
    if (showSearchSheet) {
        InChatSearchSheet(vm = vm, lang = lang, onDismiss = { showSearchSheet = false }, onJump = { id ->
            showSearchSheet = false
            vm.highlightMessage(id)
            val idx = displayItems.indexOfFirst { it is ChatDisplayItem.Single && it.msg.id == id }
            if (idx >= 0) scope.launch { listState.animateScrollToItem(idx) }
        })
    }
    if (showPinnedSheet) {
        PinnedListSheet(pinned = state.pinnedList, lang = lang, onDismiss = { showPinnedSheet = false }, onJump = { id ->
            showPinnedSheet = false
            vm.highlightMessage(id)
            val idx = displayItems.indexOfFirst { it is ChatDisplayItem.Single && it.msg.id == id }
            if (idx >= 0) scope.launch { listState.animateScrollToItem(idx) }
        })
    }
    if (showScheduledSheet) {
        ScheduledListSheet(items = state.scheduledList, lang = lang, onDismiss = { showScheduledSheet = false }, onSendNow = { vm.scheduledAction(it, true) }, onDelete = { vm.scheduledAction(it, false) })
    }
    if (showPlayerSheet) {
        FullPlayerSheet(playerState = playerState, audioPlayer = vm.audioPlayer, onDismiss = { showPlayerSheet = false })
    }
    state.activeThread?.let { (msgId, thread) ->
        CommentsSheet(
            thread = thread,
            loading = state.threadLoading,
            lang = lang,
            onSend = { vm.sendComment(msgId, it) },
            onDismiss = { vm.closeComments() }
        )
    }
    if (state.forwardMsg != null) {
        ForwardPickerSheet(dialogs = state.dialogs, lang = lang, vm = vm, onSelect = { vm.forwardMessageTo(it) }, onDismiss = { vm.openForwardPicker(null) })
    }
}

@Composable
private fun ContextSheetRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color? = null,
    onClick: () -> Unit
) {
    val uc = LocalUchqunColors.current
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint ?: uc.textPrimary, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = tint ?: uc.textPrimary)
    }
}

private fun queryFileName(context: android.content.Context, uri: Uri): String? {
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (idx >= 0 && cursor.moveToFirst()) return cursor.getString(idx)
    }
    return null
}
