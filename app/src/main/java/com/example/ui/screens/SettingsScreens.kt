package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.Formatters
import com.example.core.I18n
import com.example.data.AdItem
import com.example.data.ContactItem
import com.example.data.DevicesResponse
import com.example.data.LoginLogEntry
import com.example.data.MusicResult
import com.example.data.PrivacyResponse
import com.example.ui.AuthState
import com.example.ui.MainUiState
import com.example.ui.UchqunViewModel
import com.example.ui.components.AuroraBackground
import com.example.ui.components.GlassSurface
import com.example.ui.components.UchqunAvatar
import com.example.ui.theme.LocalAppPrefs
import com.example.ui.theme.LocalUchqunColors
import com.example.ui.theme.UchqunPalette
import kotlinx.coroutines.launch

@Composable
fun SettingsHomeContent(
    vm: UchqunViewModel,
    state: MainUiState,
    onOpenSub: (String) -> Unit
) {
    val uc = LocalUchqunColors.current
    val prefs = LocalAppPrefs.current
    val lang = prefs.language
    val me = (state.auth as? AuthState.Ready)?.me
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var showServerDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Personal card (supports blurPersonalCard privacy toggle)
        item {
            GlassSurface(
                strong = true,
                shape = RoundedCornerShape(24.dp),
                onClick = { vm.openProfile("me") },
                modifier = Modifier.fillMaxWidth().testTag("settings_me_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UchqunAvatar(
                        name = me?.name.orEmpty().ifBlank { "Uchqun" },
                        photoUrl = vm.repo.photoUrl("me"),
                        imageLoader = vm.repo.imageLoader,
                        size = 58.dp,
                        seed = me?.username.orEmpty()
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f).then(if (prefs.features.blurPersonalCard) Modifier.blur(8.dp) else Modifier)) {
                        Text(me?.name.orEmpty(), style = MaterialTheme.typography.titleLarge, color = uc.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (!me?.phone.isNullOrBlank()) Text(me?.phone.orEmpty(), style = MaterialTheme.typography.bodySmall, color = uc.textMuted)
                        if (!me?.username.isNullOrBlank()) Text("@${me?.username}", style = MaterialTheme.typography.labelMedium, color = uc.accent)
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = uc.textMuted)
                }
            }
        }

        // Core Uchqun features
        item {
            GlassSurface(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column {
                    SettingsRow(Icons.Rounded.AutoAwesome, I18n.tr("uchqun_settings", lang), uc.accent) { onOpenSub("uchqun") }
                    SettingsRow(Icons.Rounded.Palette, I18n.tr("appearance", lang), Color(0xFF8B5CF6)) { onOpenSub("appearance") }
                    SettingsRow(Icons.Rounded.Language, I18n.tr("language", lang), Color(0xFF0EA5E9), trailing = lang.uppercase()) { onOpenSub("language") }
                    SettingsRow(Icons.Rounded.Lock, I18n.tr("app_pin", lang), Color(0xFF16A34A), trailing = if (prefs.hasPin) "ON" else "OFF") { onOpenSub("pin") }
                }
            }
        }

        // Telegram suite
        item {
            GlassSurface(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column {
                    SettingsRow(Icons.Rounded.Bookmark, I18n.tr("saved_messages", lang), uc.accent) { vm.openSavedMessages() }
                    SettingsRow(Icons.Rounded.Archive, I18n.tr("archived_chats", lang), Color(0xFFF59E0B)) { vm.setTab(com.example.ui.HomeTab.CHATS); vm.setShowArchived(true) }
                    SettingsRow(Icons.Rounded.MusicNote, I18n.tr("music_bot", lang), Color(0xFFEC4899)) { onOpenSub("music") }
                    SettingsRow(Icons.Rounded.Security, I18n.tr("privacy", lang), Color(0xFF10B981)) { onOpenSub("privacy") }
                    SettingsRow(Icons.Rounded.Block, I18n.tr("blocked", lang), Color(0xFFEF4444)) { onOpenSub("blocked") }
                    SettingsRow(Icons.Rounded.Devices, I18n.tr("devices", lang), Color(0xFF6366F1)) { onOpenSub("devices") }
                    SettingsRow(Icons.Rounded.BusinessCenter, I18n.tr("business", lang), Color(0xFFEA580C)) { onOpenSub("business") }
                }
            }
        }

        // Owner Admin section
        if (state.isAdmin) {
            item {
                GlassSurface(shape = RoundedCornerShape(22.dp), borderColor = uc.accent.copy(alpha = 0.35f), modifier = Modifier.fillMaxWidth()) {
                    Column {
                        SettingsRow(Icons.Rounded.Campaign, I18n.tr("ads_manage", lang), uc.accent) { onOpenSub("admin_ads") }
                        SettingsRow(Icons.Rounded.AdminPanelSettings, I18n.tr("login_log", lang), Color(0xFF8B5CF6)) { onOpenSub("admin_log") }
                    }
                }
            }
        }

        // Server & About & Logout
        item {
            GlassSurface(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column {
                    SettingsRow(Icons.Rounded.Dns, I18n.tr("server_url", lang), uc.textMuted) { showServerDialog = true }
                    SettingsRow(Icons.Rounded.Info, I18n.tr("about", lang), uc.accent) { onOpenSub("about") }
                    SettingsRow(Icons.AutoMirrored.Rounded.Logout, I18n.tr("logout", lang), uc.danger) { showLogoutConfirm = true }
                }
            }
        }
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text(I18n.tr("logout", lang)) },
            text = { Text(I18n.tr("logout_confirm", lang)) },
            confirmButton = {
                TextButton(onClick = { showLogoutConfirm = false; vm.logout() }) {
                    Text(I18n.tr("logout", lang), color = uc.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) { Text(I18n.tr("cancel", lang)) }
            }
        )
    }

    if (showServerDialog) {
        var draft by remember { mutableStateOf(prefs.serverUrl) }
        AlertDialog(
            onDismissRequest = { showServerDialog = false },
            title = { Text(I18n.tr("server_url", lang)) },
            text = { OutlinedTextField(value = draft, onValueChange = { draft = it }, singleLine = true) },
            confirmButton = { TextButton(onClick = { vm.updateServerUrl(draft); showServerDialog = false }) { Text(I18n.tr("save", lang)) } },
            dismissButton = { TextButton(onClick = { showServerDialog = false }) { Text(I18n.tr("cancel", lang)) } }
        )
    }
}

@Composable
fun SettingsSubScreen(
    route: String,
    vm: UchqunViewModel,
    onClose: () -> Unit
) {
    val uc = LocalUchqunColors.current
    val prefs = LocalAppPrefs.current
    val lang = prefs.language
    val scope = rememberCoroutineScope()

    BackHandler { onClose() }

    val wallpaperPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch { vm.prefs.setWallpaperUri(uri.toString()) }
    }

    AuroraBackground {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("settings_sub_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = I18n.tr("back", lang), tint = uc.textPrimary)
                }
                Text(
                    text = when (route) {
                        "uchqun" -> I18n.tr("uchqun_settings", lang)
                        "appearance" -> I18n.tr("appearance", lang)
                        "language" -> I18n.tr("language", lang)
                        "pin" -> I18n.tr("app_pin", lang)
                        "music" -> I18n.tr("music_bot", lang)
                        "privacy" -> I18n.tr("privacy", lang)
                        "blocked" -> I18n.tr("blocked", lang)
                        "devices" -> I18n.tr("devices", lang)
                        "business" -> I18n.tr("business", lang)
                        "admin_ads" -> I18n.tr("ads_manage", lang)
                        "admin_log" -> I18n.tr("login_log", lang)
                        else -> I18n.tr("about", lang)
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = uc.textPrimary
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (route) {
                    "uchqun" -> {
                        val f = prefs.features
                        val toggles = listOf(
                            Triple("edited", "Tahrirlangan belgisi", f.editedBadge),
                            Triple("deleted", "O‘chirilgan xabar belgisi", f.deletedBadge),
                            Triple("pinbar", "Qadalgan xabar paneli", f.pinBar),
                            Triple("musicbar", "Mini musiqa pleyer", f.musicBar),
                            Triple("sound", "Xabar ovozi", f.soundChime),
                            Triple("preview", "Bildirishnomada matn", f.notifPreview),
                            Triple("compact", "Ixcham chatlar ro‘yxati", f.compactMode),
                            Triple("calm", "Sokin animatsiya", f.calmMotion),
                            Triple("saver", "Trafik tejash", f.dataSaver),
                            Triple("hidemine", "Profil kartasini xiralashtirish", f.blurPersonalCard)
                        )
                        items(toggles) { (k, label, value) ->
                            GlassSurface(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(label, style = MaterialTheme.typography.bodyLarge, color = uc.textPrimary, modifier = Modifier.weight(1f))
                                    Switch(checked = value, onCheckedChange = { scope.launch { vm.prefs.setFeature(k, it) } })
                                }
                            }
                        }
                    }

                    "appearance" -> {
                        item {
                            GlassSurface(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(I18n.tr("theme", lang), style = MaterialTheme.typography.titleSmall, color = uc.accent)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("system" to I18n.tr("theme_system", lang), "light" to I18n.tr("theme_light", lang), "dark" to I18n.tr("theme_dark", lang)).forEach { (k, label) ->
                                            val active = prefs.themeMode == k
                                            GlassSurface(
                                                shape = RoundedCornerShape(999.dp),
                                                strong = active,
                                                borderColor = if (active) uc.accent else uc.glassRim,
                                                onClick = { scope.launch { vm.prefs.setThemeMode(k) } }
                                            ) {
                                                Text(label, color = if (active) uc.accent else uc.textPrimary, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(I18n.tr("accent_color", lang), style = MaterialTheme.typography.titleSmall, color = uc.accent)
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        UchqunPalette.Accents.forEach { preset ->
                                            val active = prefs.accentHex.equals(preset.hex, ignoreCase = true)
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .background(preset.color)
                                                    .border(if (active) 3.dp else 0.dp, uc.textPrimary, CircleShape)
                                                    .clickable { scope.launch { vm.prefs.setAccentHex(preset.hex) } }
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(I18n.tr("font", lang), style = MaterialTheme.typography.titleSmall, color = uc.accent)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("jakarta" to "Jakarta", "outfit" to "Outfit", "mono" to "Mono", "serif" to "Serif").forEach { (k, label) ->
                                            val active = prefs.fontKey == k
                                            GlassSurface(
                                                shape = RoundedCornerShape(999.dp),
                                                strong = active,
                                                borderColor = if (active) uc.accent else uc.glassRim,
                                                onClick = { scope.launch { vm.prefs.setFontKey(k) } }
                                            ) {
                                                Text(label, color = if (active) uc.accent else uc.textPrimary, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text("${I18n.tr("text_size", lang)}: ${prefs.fontSizeSp}sp", style = MaterialTheme.typography.titleSmall, color = uc.accent)
                                    Slider(
                                        value = prefs.fontSizeSp.toFloat(),
                                        onValueChange = { scope.launch { vm.prefs.setFontSize(it.toInt()) } },
                                        valueRange = 13f..21f
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(I18n.tr("chat_bg", lang), style = MaterialTheme.typography.titleSmall, color = uc.accent)
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(onClick = { wallpaperPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, colors = ButtonDefaults.buttonColors(containerColor = uc.accent)) {
                                            Text(I18n.tr("upload_bg", lang), color = Color.White)
                                        }
                                        if (prefs.wallpaperUri.isNotBlank()) {
                                            TextButton(onClick = { scope.launch { vm.prefs.setWallpaperUri("") } }) {
                                                Text(I18n.tr("remove_bg", lang), color = uc.danger)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "language" -> {
                        items(I18n.languages) { (code, name) ->
                            GlassSurface(
                                shape = RoundedCornerShape(16.dp),
                                borderColor = if (lang == code) uc.accent else uc.glassRim,
                                onClick = { scope.launch { vm.prefs.setLanguage(code) } },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(name, style = MaterialTheme.typography.titleMedium, color = uc.textPrimary, modifier = Modifier.weight(1f))
                                    if (lang == code) Text("✓", color = uc.accent, style = MaterialTheme.typography.titleLarge)
                                }
                            }
                        }
                    }

                    "pin" -> {
                        item {
                            GlassSurface(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(if (prefs.hasPin) "Ilova va yashirin chatlar PIN kodi bilan himoyalangan." else "Ilova va yashirin chatlar uchun 4 raqamli PIN kod o‘rnating.", style = MaterialTheme.typography.bodyMedium, color = uc.textPrimary)
                                    Button(onClick = { vm.setPinPrompt("setup") }, colors = ButtonDefaults.buttonColors(containerColor = uc.accent), modifier = Modifier.fillMaxWidth()) {
                                        Text(if (prefs.hasPin) "PIN kodni almashtirish" else "PIN kod o‘rnatish", color = Color.White)
                                    }
                                    if (prefs.hasPin) {
                                        TextButton(onClick = { scope.launch { vm.prefs.clearPin(); vm.showToast(I18n.tr("pin_removed", lang)) } }, modifier = Modifier.fillMaxWidth()) {
                                            Text("PIN kodni o‘chirish", color = uc.danger)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "music" -> {
                        item {
                            MusicHubSection(vm = vm)
                        }
                    }

                    "privacy" -> {
                        item {
                            PrivacySection(vm = vm)
                        }
                    }

                    "blocked" -> {
                        item { BlockedSection(vm = vm) }
                    }

                    "devices" -> {
                        item { DevicesSection(vm = vm) }
                    }

                    "business" -> {
                        item {
                            GlassSurface(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = uc.accent)
                                    Text("Telegram Business", style = MaterialTheme.typography.titleMedium, color = uc.textPrimary)
                                    Text("Ish vaqti, salomlashish xabarlari va tezkor havolalarni Telegram Premium Business orqali boshqaring.", style = MaterialTheme.typography.bodySmall, color = uc.textMuted)
                                }
                            }
                        }
                    }

                    "admin_ads" -> {
                        item { AdminAdsSection(vm = vm) }
                    }

                    "admin_log" -> {
                        item { AdminLogSection(vm = vm) }
                    }

                    else -> {
                        item {
                            GlassSurface(strong = true, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Uchqun v1.5.9 (Android)", style = MaterialTheme.typography.headlineMedium, color = uc.textPrimary)
                                    Text("Aurora Liquid Glass dizayni, Sharpa rejimi, ovozni matnga aylantirish (Aa), rasm muharriri, 2 GB gacha fayl yuborish va yashirin chatlar seyfini o‘z ichiga olgan zamonaviy Telegram mijozi.", style = MaterialTheme.typography.bodyMedium, color = uc.textMuted)
                                    Text("Muallif: @nodirbekofficcial", style = MaterialTheme.typography.labelLarge, color = uc.accent)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    iconTint: Color,
    trailing: String? = null,
    onClick: () -> Unit
) {
    val uc = LocalUchqunColors.current
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(iconTint.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, color = uc.textPrimary, modifier = Modifier.weight(1f))
        if (!trailing.isNullOrBlank()) {
            Text(trailing, style = MaterialTheme.typography.labelSmall, color = uc.accent, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 4.dp))
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = uc.textMuted, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun MusicHubSection(vm: UchqunViewModel) {
    val uc = LocalUchqunColors.current
    var q by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<MusicResult>>(emptyList()) }
    var saved by remember { mutableStateOf<List<MusicResult>>(emptyList()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { saved = vm.loadSavedMusic() }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = q, onValueChange = { q = it }, placeholder = { Text("Qo‘shiq yoki ijrochi…") }, singleLine = true, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = {
                scope.launch {
                    val local = vm.searchMusic(q)
                    results = if (local.isNotEmpty()) local else vm.searchMusicBots(q)
                }
            }) { Icon(Icons.Rounded.Search, contentDescription = "Search", tint = uc.accent) }
        }
        val list = if (results.isNotEmpty()) results else saved
        list.forEach { m ->
            GlassSurface(shape = RoundedCornerShape(14.dp), onClick = { vm.playMusicResult(m) }, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = uc.accent)
                    Spacer(Modifier.width(8.dp))
                    Text(m.title, style = MaterialTheme.typography.bodyMedium, color = uc.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Text(Formatters.duration(m.dur), style = MaterialTheme.typography.labelSmall, color = uc.textMuted)
                }
            }
        }
    }
}

@Composable
private fun PrivacySection(vm: UchqunViewModel) {
    val uc = LocalUchqunColors.current
    var data by remember { mutableStateOf<PrivacyResponse?>(null) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { data = vm.loadPrivacy() }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        data?.items.orEmpty().forEach { opt ->
            GlassSurface(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(opt.label, style = MaterialTheme.typography.titleSmall, color = uc.textPrimary)
                    Text(opt.now, style = MaterialTheme.typography.bodySmall, color = uc.accent)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
                        opt.opts.forEach { pair ->
                            if (pair.size >= 2) {
                                TextButton(onClick = { scope.launch { vm.updatePrivacy(opt.k, pair[0]); data = vm.loadPrivacy() } }) {
                                    Text(pair[1], style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BlockedSection(vm: UchqunViewModel) {
    val uc = LocalUchqunColors.current
    var list by remember { mutableStateOf<List<ContactItem>>(emptyList()) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { list = vm.loadBlocked() }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (list.isEmpty()) Text("Bloklanganlar yo‘q", color = uc.textMuted)
        list.forEach { c ->
            GlassSurface(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(c.name, color = uc.textPrimary, modifier = Modifier.weight(1f))
                    TextButton(onClick = { scope.launch { vm.unblockUser(c.id); list = vm.loadBlocked() } }) { Text("Blokdan chiqarish") }
                }
            }
        }
    }
}

@Composable
private fun DevicesSection(vm: UchqunViewModel) {
    val uc = LocalUchqunColors.current
    var data by remember { mutableStateOf<DevicesResponse?>(null) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { data = vm.loadDevices() }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        data?.list.orEmpty().forEach { d ->
            GlassSurface(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${d.device} • ${d.app}", style = MaterialTheme.typography.titleSmall, color = uc.textPrimary)
                        Text("${d.system} • ${d.place}", style = MaterialTheme.typography.bodySmall, color = uc.textMuted)
                    }
                    if (!d.current) {
                        IconButton(onClick = { scope.launch { vm.endDevice(d.hash); data = vm.loadDevices() } }) {
                            Icon(Icons.Rounded.Delete, contentDescription = null, tint = uc.danger)
                        }
                    } else {
                        Text("Joriy", style = MaterialTheme.typography.labelSmall, color = uc.success, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminAdsSection(vm: UchqunViewModel) {
    val uc = LocalUchqunColors.current
    var ads by remember { mutableStateOf<List<AdItem>>(emptyList()) }
    var title by remember { mutableStateOf("") }
    var text by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { ads = vm.loadAdminAds() }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GlassSurface(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Sarlavha") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Matn") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("Havola (URL)") }, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    scope.launch {
                        ads = vm.adminAdsAction(mapOf("do" to "add", "type" to "ad", "title" to title, "text" to text, "url" to url, "button" to "Ko‘rish"))
                        title = ""; text = ""; url = ""
                    }
                }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = uc.accent)) {
                    Text("Reklama qo‘shish", color = Color.White)
                }
            }
        }
        ads.forEach { a ->
            GlassSurface(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(a.title, style = MaterialTheme.typography.titleSmall, color = uc.textPrimary)
                        Text("👁 ${a.views}  •  🖱 ${a.clicks}", style = MaterialTheme.typography.labelSmall, color = uc.textMuted)
                    }
                    IconButton(onClick = { scope.launch { ads = vm.adminAdsAction(mapOf("do" to "del", "id" to a.id)) } }) {
                        Icon(Icons.Rounded.Delete, contentDescription = null, tint = uc.danger)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminLogSection(vm: UchqunViewModel) {
    val uc = LocalUchqunColors.current
    var logs by remember { mutableStateOf<List<LoginLogEntry>>(emptyList()) }
    LaunchedEffect(Unit) { logs = vm.loadLoginLogs() }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        logs.forEach { l ->
            GlassSurface(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("${l.name} (${l.username})", style = MaterialTheme.typography.titleSmall, color = uc.textPrimary)
                    Text("${l.phone} • ${l.place} • ${l.logins}x", style = MaterialTheme.typography.bodySmall, color = uc.textMuted)
                }
            }
        }
    }
}
