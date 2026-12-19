package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.Formatters
import com.example.core.I18n
import com.example.data.ContactItem
import com.example.data.DialogItem
import com.example.data.StoryGroup
import com.example.ui.HomeTab
import com.example.ui.MainUiState
import com.example.ui.UchqunViewModel
import com.example.ui.components.AuroraBackground
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GlassSurface
import com.example.ui.components.ReadTicks
import com.example.ui.components.UchqunAvatar
import com.example.ui.components.UnreadBadge
import com.example.ui.theme.LocalAppPrefs
import com.example.ui.theme.LocalUchqunColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    vm: UchqunViewModel,
    state: MainUiState,
    onOpenSettingsSub: (String) -> Unit
) {
    val uc = LocalUchqunColors.current
    val prefs = LocalAppPrefs.current
    val lang = prefs.language
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    var contextDialog by remember { mutableStateOf<DialogItem?>(null) }
    var filterChip by remember { mutableStateOf("all") } // all, user, group, channel

    val storyPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.uploadStoryUri(uri)
    }

    if (state.showArchived) BackHandler { vm.setShowArchived(false) }
    if (state.showHiddenVault) BackHandler { vm.setShowHiddenVault(false) }

    val unreadTotal = remember(state.dialogs, prefs.hiddenChatIds) {
        state.dialogs.count { !it.muted && !it.archived && it.id !in prefs.hiddenChatIds && it.unread > 0 }
    }

    val headerTitle = when {
        state.showHiddenVault -> I18n.tr("hidden_chats", lang)
        state.showArchived -> I18n.tr("archived_chats", lang)
        state.connectionStatus == "connecting" -> I18n.tr("connecting", lang)
        state.connectionStatus == "updating" -> I18n.tr("updating", lang)
        state.connectionStatus == "offline" -> I18n.tr("waiting_network", lang)
        state.tab == HomeTab.CONTACTS -> I18n.tr("contacts", lang)
        state.tab == HomeTab.SETTINGS -> I18n.tr("settings", lang)
        else -> "Uchqun"
    }

    AuroraBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (state.showArchived || state.showHiddenVault) {
                        IconButton(
                            onClick = {
                                if (state.showHiddenVault) vm.setShowHiddenVault(false)
                                else vm.setShowArchived(false)
                            },
                            modifier = Modifier.testTag("home_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = I18n.tr("back", lang), tint = uc.textPrimary)
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(Brush.linearGradient(listOf(uc.accent, uc.accentSecondary))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Bolt, contentDescription = "Uchqun", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                    }

                    Text(
                        text = headerTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = uc.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    if (state.tab == HomeTab.CHATS) {
                        // Ghost mode toggle
                        val ghostTint by animateColorAsState(
                            if (state.ghostOn) uc.ghostGlow else uc.textMuted,
                            label = "ghostTint"
                        )
                        IconButton(
                            onClick = { vm.toggleGhostMode() },
                            modifier = Modifier.testTag("ghost_toggle_button")
                        ) {
                            Box(
                                modifier = if (state.ghostOn) {
                                    Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(uc.ghostGlow.copy(alpha = 0.2f))
                                } else Modifier,
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VisibilityOff,
                                    contentDescription = I18n.tr("ghost_title", lang),
                                    tint = ghostTint
                                )
                            }
                        }

                        // Hidden Vault
                        if (prefs.hiddenChatIds.isNotEmpty() || state.showHiddenVault) {
                            IconButton(
                                onClick = {
                                    if (state.showHiddenVault) {
                                        vm.setShowHiddenVault(false)
                                    } else if (prefs.hasPin) {
                                        vm.setPinPrompt("vault")
                                    } else {
                                        vm.setShowHiddenVault(true)
                                    }
                                },
                                modifier = Modifier.testTag("vault_button")
                            ) {
                                Icon(
                                    imageVector = if (state.showHiddenVault) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                    contentDescription = I18n.tr("hidden_chats", lang),
                                    tint = if (state.showHiddenVault) uc.accent else uc.textMuted
                                )
                            }
                        }
                    }
                }

                when (state.tab) {
                    HomeTab.CHATS -> {
                        val notice = state.ads.firstOrNull { it.type == "notice" && it.on && it.id !in state.dismissedAdIds }
                        val listSource = when {
                            state.showHiddenVault -> state.dialogs.filter { it.id in prefs.hiddenChatIds }
                            state.showArchived -> state.archivedDialogs
                            else -> state.dialogs.filter { !it.archived && it.id !in prefs.hiddenChatIds }
                        }
                        val filtered = remember(listSource, state.searchQuery, filterChip) {
                            val q = state.searchQuery.trim().lowercase()
                            listSource.filter { d ->
                                val matchesChip = when (filterChip) {
                                    "user" -> d.kind == "user" || d.kind == "saved"
                                    "group" -> d.kind == "group"
                                    "channel" -> d.kind == "channel"
                                    else -> true
                                }
                                val matchesQuery = q.isEmpty() ||
                                    d.name.lowercase().contains(q) ||
                                    d.username.lowercase().contains(q) ||
                                    d.last.lowercase().contains(q)
                                matchesChip && matchesQuery
                            }
                        }

                        var refreshing by remember { mutableStateOf(false) }
                        PullToRefreshBox(
                            isRefreshing = refreshing,
                            onRefresh = {
                                refreshing = true
                                vm.refreshDialogs()
                                vm.refreshStories()
                                vm.refreshAds()
                                refreshing = false
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 112.dp)
                            ) {
                                // Stories strip
                                if (!state.showArchived && !state.showHiddenVault) {
                                    item(key = "stories") {
                                        StoriesStrip(
                                            stories = state.stories,
                                            lang = lang,
                                            vm = vm,
                                            onAddStory = {
                                                storyPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                            },
                                            onOpenStory = { vm.openStory(it) }
                                        )
                                    }
                                }

                                // Notice marquee
                                if (notice != null && !state.showArchived && !state.showHiddenVault) {
                                    item(key = "notice_${notice.id}") {
                                        GlassSurface(
                                            shape = RoundedCornerShape(14.dp),
                                            borderColor = uc.accent.copy(alpha = 0.25f),
                                            onClick = {
                                                if (notice.url.startsWith("http")) {
                                                    vm.recordAdClick(notice.id)
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(notice.url)))
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 4.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Rounded.Campaign, contentDescription = null, tint = uc.accent, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    text = listOf(notice.title, notice.text).filter { it.isNotBlank() }.joinToString(" • "),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = uc.textPrimary,
                                                    maxLines = 1,
                                                    modifier = Modifier.weight(1f).basicMarquee()
                                                )
                                                IconButton(
                                                    onClick = { vm.dismissAd(notice.id) },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Icon(Icons.Rounded.Close, contentDescription = I18n.tr("close", lang), tint = uc.textMuted, modifier = Modifier.size(14.dp))
                                                }
                                            }
                                        }
                                    }
                                }

                                // Search bar
                                item(key = "search") {
                                    SearchGlassBar(
                                        query = state.searchQuery,
                                        placeholder = I18n.tr("search", lang),
                                        onQueryChange = { vm.onSearchQueryChanged(it) },
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }

                                // Folder chips
                                if (!state.showArchived && !state.showHiddenVault) {
                                    item(key = "folders") {
                                        LazyRow(
                                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            val chips = listOf(
                                                "all" to I18n.tr("chats", lang),
                                                "user" to "Shaxsiy",
                                                "group" to "Guruhlar",
                                                "channel" to "Kanallar"
                                            )
                                            items(chips) { (key, label) ->
                                                val active = filterChip == key
                                                GlassSurface(
                                                    shape = RoundedCornerShape(999.dp),
                                                    strong = active,
                                                    borderColor = if (active) uc.accent else uc.glassRim,
                                                    onClick = { filterChip = key },
                                                    modifier = Modifier.testTag("folder_chip_$key")
                                                ) {
                                                    Text(
                                                        text = label,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = if (active) uc.accent else uc.textMuted,
                                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Archived chats row
                                if (!state.showArchived && !state.showHiddenVault && state.searchQuery.isBlank()) {
                                    item(key = "archive_row") {
                                        GlassSurface(
                                            shape = RoundedCornerShape(18.dp),
                                            onClick = { vm.setShowArchived(true) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                                .testTag("archive_row_button")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier.size(38.dp).clip(CircleShape).background(uc.accentSoft),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Rounded.Archive, contentDescription = null, tint = uc.accent, modifier = Modifier.size(20.dp))
                                                }
                                                Spacer(Modifier.width(12.dp))
                                                Text(
                                                    text = I18n.tr("archived_chats", lang),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = uc.textPrimary,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (state.archivedDialogs.isNotEmpty()) {
                                                    Text(
                                                        text = state.archivedDialogs.size.toString(),
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = uc.textMuted
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Dialog list
                                if (filtered.isEmpty() && state.globalResults.isEmpty()) {
                                    item(key = "empty") {
                                        EmptyStateView(
                                            icon = { Icon(Icons.Rounded.ChatBubble, contentDescription = null, tint = uc.accent, modifier = Modifier.size(30.dp)) },
                                            title = I18n.tr("no_chats", lang)
                                        )
                                    }
                                } else {
                                    items(filtered, key = { it.id }) { dialog ->
                                        SwipeableDialogRow(
                                            dialog = dialog,
                                            compact = prefs.features.compactMode,
                                            vm = vm,
                                            onClick = { vm.openChat(dialog) },
                                            onLongClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                contextDialog = dialog
                                            },
                                            onToggleMute = { vm.toggleMute(dialog) },
                                            onToggleArchive = { vm.toggleArchive(dialog) },
                                            onDelete = { vm.deleteDialog(dialog) }
                                        )
                                    }
                                }

                                // Global Search results
                                if (state.searchQuery.trim().length >= 2) {
                                    item(key = "global_header") {
                                        Text(
                                            text = I18n.tr("global_search", lang),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = uc.accent,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                                        )
                                    }
                                    items(state.globalResults, key = { "g_${it.id}" }) { g ->
                                        DialogRowContent(
                                            dialog = g,
                                            compact = prefs.features.compactMode,
                                            vm = vm,
                                            onClick = { vm.openChat(g) },
                                            onLongClick = {}
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HomeTab.CONTACTS -> {
                        ContactsListView(
                            contacts = state.contacts,
                            query = state.searchQuery,
                            lang = lang,
                            vm = vm,
                            onQueryChange = { vm.onSearchQueryChanged(it) }
                        )
                    }

                    HomeTab.SETTINGS -> {
                        SettingsHomeContent(
                            vm = vm,
                            state = state,
                            onOpenSub = onOpenSettingsSub
                        )
                    }
                }
            }

            // Floating Liquid-Glass Bottom Capsule Navigation Bar
            FloatingBottomNav(
                current = state.tab,
                unreadCount = unreadTotal,
                lang = lang,
                onSelect = {
                    vm.setShowArchived(false)
                    vm.setShowHiddenVault(false)
                    vm.setTab(it)
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 14.dp, start = 20.dp, end = 20.dp)
            )
        }
    }

    // Long-press dialog context actions
    val dlg = contextDialog
    if (dlg != null) {
        val isHidden = dlg.id in prefs.hiddenChatIds
        AlertDialog(
            onDismissRequest = { contextDialog = null },
            title = { Text(dlg.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { vm.toggleMute(dlg); contextDialog = null }, modifier = Modifier.fillMaxWidth()) {
                        Icon(if (dlg.muted) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff, contentDescription = null)
                        Spacer(Modifier.width(10.dp))
                        Text(I18n.tr(if (dlg.muted) "unmute" else "mute", lang), modifier = Modifier.weight(1f))
                    }
                    TextButton(onClick = { vm.toggleArchive(dlg); contextDialog = null }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.Archive, contentDescription = null)
                        Spacer(Modifier.width(10.dp))
                        Text(I18n.tr(if (dlg.archived) "unarchive" else "archive", lang), modifier = Modifier.weight(1f))
                    }
                    TextButton(onClick = { vm.toggleHiddenChat(dlg.id); contextDialog = null }, modifier = Modifier.fillMaxWidth()) {
                        Icon(if (isHidden) Icons.Rounded.LockOpen else Icons.Rounded.Lock, contentDescription = null)
                        Spacer(Modifier.width(10.dp))
                        Text(if (isHidden) "Yashirindan chiqarish" else "Yashirin chatlarga qo‘yish", modifier = Modifier.weight(1f))
                    }
                    TextButton(onClick = { vm.deleteDialog(dlg); contextDialog = null }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.Delete, contentDescription = null, tint = uc.danger)
                        Spacer(Modifier.width(10.dp))
                        Text(I18n.tr("delete", lang), color = uc.danger, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = { TextButton(onClick = { contextDialog = null }) { Text(I18n.tr("close", lang)) } }
        )
    }
}

@Composable
private fun StoriesStrip(
    stories: List<StoryGroup>,
    lang: String,
    vm: UchqunViewModel,
    onAddStory: () -> Unit,
    onOpenStory: (StoryGroup) -> Unit
) {
    val uc = LocalUchqunColors.current
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "add_story") {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(64.dp).clickable(onClick = onAddStory).testTag("add_story_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(uc.accentSoft, uc.accentSecondary.copy(alpha = 0.2f)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = I18n.tr("story_add", lang), tint = uc.accent, modifier = Modifier.size(28.dp))
                }
                Spacer(Modifier.height(4.dp))
                Text(I18n.tr("story_add", lang), style = MaterialTheme.typography.labelSmall, color = uc.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        items(stories, key = { it.id }) { g ->
            val allSeen = g.items.isNotEmpty() && g.items.all { it.seen }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(64.dp).clickable { onOpenStory(g) }.testTag("story_item_${g.id}")
            ) {
                UchqunAvatar(
                    name = g.name,
                    photoUrl = vm.repo.photoUrl(g.id),
                    imageLoader = vm.repo.imageLoader,
                    size = 50.dp,
                    seed = g.id,
                    storyRing = true,
                    storySeen = allSeen
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (g.own) "Sizniki" else g.name.split(" ").firstOrNull().orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = uc.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SearchGlassBar(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uc = LocalUchqunColors.current
    GlassSurface(
        shape = RoundedCornerShape(999.dp),
        modifier = modifier.fillMaxWidth().height(48.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Search, contentDescription = placeholder, tint = uc.textMuted, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = uc.textMuted)
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = uc.textPrimary),
                    cursorBrush = SolidColor(uc.accent),
                    modifier = Modifier.fillMaxWidth().testTag("search_input")
                )
            }
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = uc.textMuted, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableDialogRow(
    dialog: DialogItem,
    compact: Boolean,
    vm: UchqunViewModel,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleArchive: () -> Unit,
    onDelete: () -> Unit
) {
    val uc = LocalUchqunColors.current
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    onToggleMute()
                    false
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    onToggleArchive()
                    false
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            val isStart = dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd
            val bg = if (isStart) uc.accent.copy(alpha = 0.22f) else uc.warning.copy(alpha = 0.24f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 3.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(bg)
                    .padding(horizontal = 20.dp),
                contentAlignment = if (isStart) Alignment.CenterStart else Alignment.CenterEnd
            ) {
                if (isStart) {
                    Icon(
                        if (dialog.muted) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                        contentDescription = null,
                        tint = uc.accent
                    )
                } else {
                    Icon(Icons.Rounded.Archive, contentDescription = null, tint = uc.warning)
                }
            }
        },
        content = {
            DialogRowContent(dialog, compact, vm, onClick, onLongClick)
        }
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DialogRowContent(
    dialog: DialogItem,
    compact: Boolean,
    vm: UchqunViewModel,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val uc = LocalUchqunColors.current
    val isSaved = dialog.kind == "saved"
    val vPad = if (compact) 7.dp else 10.dp
    val avatarSize = if (compact) 44.dp else 52.dp

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(20.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 8.dp, vertical = vPad)
            .testTag("dialog_row_${dialog.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        UchqunAvatar(
            name = dialog.name,
            photoUrl = if (isSaved) null else vm.repo.photoUrl(dialog.id),
            imageLoader = vm.repo.imageLoader,
            size = avatarSize,
            seed = dialog.id,
            isSaved = isSaved
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (dialog.kind == "channel") {
                    Icon(Icons.Rounded.Campaign, contentDescription = null, tint = uc.accent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                } else if (dialog.kind == "group") {
                    Icon(Icons.Rounded.Groups, contentDescription = null, tint = uc.textMuted, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    text = dialog.name.ifBlank { dialog.username.ifBlank { "Chat" } },
                    style = MaterialTheme.typography.titleMedium,
                    color = uc.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (dialog.muted) {
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Rounded.VolumeOff, contentDescription = "Muted", tint = uc.textMuted, modifier = Modifier.size(14.dp))
                }
                Spacer(Modifier.width(6.dp))
                if (dialog.out && dialog.top > 0L) {
                    ReadTicks(read = dialog.read, size = 15.dp)
                    Spacer(Modifier.width(3.dp))
                }
                Text(
                    text = Formatters.dialogTime(dialog.date),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (dialog.unread > 0 && !dialog.muted) uc.accent else uc.textMuted
                )
            }
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = dialog.last.ifBlank { if (dialog.username.isNotBlank()) "@${dialog.username}" else "" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = uc.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                if (dialog.unread > 0) {
                    UnreadBadge(count = dialog.unread, muted = dialog.muted)
                } else if (dialog.pinned) {
                    Icon(Icons.Rounded.PushPin, contentDescription = "Pinned", tint = uc.textMuted, modifier = Modifier.size(15.dp))
                }
            }
        }
    }
}

@Composable
private fun ContactsListView(
    contacts: List<ContactItem>,
    query: String,
    lang: String,
    vm: UchqunViewModel,
    onQueryChange: (String) -> Unit
) {
    val uc = LocalUchqunColors.current
    val filtered = remember(contacts, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) contacts else contacts.filter { it.name.lowercase().contains(q) }
    }
    Column(modifier = Modifier.fillMaxSize()) {
        SearchGlassBar(
            query = query,
            placeholder = I18n.tr("search", lang),
            onQueryChange = onQueryChange,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        if (filtered.isEmpty()) {
            EmptyStateView(
                icon = { Icon(Icons.Rounded.Contacts, contentDescription = null, tint = uc.accent, modifier = Modifier.size(30.dp)) },
                title = I18n.tr("no_contacts", lang)
            )
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 112.dp)) {
                items(filtered, key = { it.id }) { c ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                vm.openChat(DialogItem(id = c.id, name = c.name, kind = "user", readOnly = c.readOnly))
                            }
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UchqunAvatar(name = c.name, photoUrl = vm.repo.photoUrl(c.id), imageLoader = vm.repo.imageLoader, size = 46.dp, seed = c.id)
                        Spacer(Modifier.width(12.dp))
                        Text(c.name, style = MaterialTheme.typography.titleMedium, color = uc.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingBottomNav(
    current: HomeTab,
    unreadCount: Int,
    lang: String,
    onSelect: (HomeTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val uc = LocalUchqunColors.current
    GlassSurface(
        strong = true,
        shape = RoundedCornerShape(999.dp),
        borderColor = uc.glassRim,
        modifier = modifier.fillMaxWidth().widthIn(max = 420.dp).height(66.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val items = listOf(
                Triple(HomeTab.CHATS, I18n.tr("chats", lang), Icons.Rounded.ChatBubble),
                Triple(HomeTab.CONTACTS, I18n.tr("contacts", lang), Icons.Rounded.Contacts),
                Triple(HomeTab.SETTINGS, I18n.tr("settings", lang), Icons.Rounded.Settings)
            )
            items.forEach { (tab, label, icon) ->
                val active = current == tab
                val bg = if (active) uc.accentSoft else Color.Transparent
                val tint = if (active) uc.accent else uc.textMuted
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(bg)
                        .clickable { onSelect(tab) }
                        .testTag("nav_tab_${tab.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box {
                            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
                            if (tab == HomeTab.CHATS && unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(start = 10.dp)
                                        .clip(CircleShape)
                                        .background(uc.unreadBadge)
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = if (unreadCount > 99) "99+" else unreadCount.toString(),
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = tint,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
