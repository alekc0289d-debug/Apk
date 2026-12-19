package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.I18n
import com.example.data.DialogItem
import com.example.data.EditProfileRequest
import com.example.data.GiftsResponse
import com.example.data.MembersResponse
import com.example.data.ProfileInfo
import com.example.ui.UchqunViewModel
import com.example.ui.components.AuroraBackground
import com.example.ui.components.GlassSurface
import com.example.ui.components.UchqunAvatar
import com.example.ui.theme.LocalAppPrefs
import com.example.ui.theme.LocalUchqunColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    peerId: String,
    info: ProfileInfo?,
    loading: Boolean,
    vm: UchqunViewModel,
    onClose: () -> Unit
) {
    val uc = LocalUchqunColors.current
    val lang = LocalAppPrefs.current.language
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    BackHandler { onClose() }

    var members by remember { mutableStateOf<MembersResponse?>(null) }
    var sharedCounts by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var commonGroups by remember { mutableStateOf<List<DialogItem>>(emptyList()) }
    var gifts by remember { mutableStateOf<GiftsResponse?>(null) }
    var showEditSheet by remember { mutableStateOf(false) }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.updateProfilePhoto(peerId, uri)
    }

    LaunchedEffect(peerId, info?.id) {
        if (info != null) {
            sharedCounts = vm.loadSharedCounts(peerId)
            gifts = vm.loadGifts(peerId)
            if (info.kind == "group") members = vm.loadMembers(peerId)
            if (info.kind == "user") commonGroups = vm.loadCommonGroups(peerId)
        }
    }

    AuroraBackground {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("profile_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = I18n.tr("back", lang), tint = uc.textPrimary)
                }
                Text(I18n.tr("profile", lang), style = MaterialTheme.typography.titleLarge, color = uc.textPrimary, modifier = Modifier.weight(1f))
                if (info?.canEdit == true) {
                    IconButton(onClick = { showEditSheet = true }, modifier = Modifier.testTag("profile_edit_button")) {
                        Icon(Icons.Rounded.Edit, contentDescription = I18n.tr("edit", lang), tint = uc.accent)
                    }
                }
            }

            if (loading || info == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = uc.accent)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box {
                                UchqunAvatar(
                                    name = info.name,
                                    photoUrl = vm.repo.photoUrl(info.id, big = true),
                                    imageLoader = vm.repo.imageLoader,
                                    size = 96.dp,
                                    seed = info.id
                                )
                                if (info.canEdit) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(uc.accent)
                                            .clickable { avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(info.name, style = MaterialTheme.typography.headlineMedium, color = uc.textPrimary)
                                if (info.verified) Icon(Icons.Rounded.Verified, contentDescription = "Verified", tint = uc.accent, modifier = Modifier.size(20.dp))
                            }
                            if (info.sub.isNotBlank()) {
                                Text(info.sub, style = MaterialTheme.typography.bodySmall, color = uc.textMuted)
                            }
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                QuickActionTile(Icons.Rounded.ChatBubble, I18n.tr("write_message", lang), Modifier.weight(1f)) {
                                    onClose()
                                    vm.openChat(DialogItem(id = info.id, name = info.name, kind = info.kind, username = info.username))
                                }
                                QuickActionTile(
                                    if (info.muted) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                    I18n.tr(if (info.muted) "unmute" else "mute", lang),
                                    Modifier.weight(1f)
                                ) {
                                    vm.toggleMute(DialogItem(id = info.id, name = info.name, muted = info.muted))
                                    vm.openProfile(info.id)
                                }
                                if (info.link.isNotBlank() || info.username.isNotBlank()) {
                                    QuickActionTile(Icons.Rounded.Share, I18n.tr("share", lang), Modifier.weight(1f)) {
                                        val link = info.link.ifBlank { "https://t.me/${info.username}" }
                                        val send = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, link) }
                                        context.startActivity(Intent.createChooser(send, I18n.tr("share", lang)))
                                    }
                                }
                                if (info.kind == "user") {
                                    QuickActionTile(Icons.Rounded.Block, I18n.tr(if (info.blocked) "unblock" else "block", lang), Modifier.weight(1f), tint = uc.danger) {
                                        scope.launch {
                                            vm.peerAction(info.id, if (info.blocked) "unblock" else "block")
                                            vm.openProfile(info.id)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Info card
                    item {
                        GlassSurface(strong = true, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (info.about.isNotBlank()) InfoRow(I18n.tr("bio", lang), info.about)
                                if (info.username.isNotBlank()) InfoRow(I18n.tr("username", lang), "@${info.username}")
                                if (info.phone.isNotBlank()) InfoRow(I18n.tr("phone", lang), info.phone)
                                if (info.birthday.isNotBlank()) InfoRow("Tug‘ilgan kun", info.birthday)
                                InfoRow("ID", info.id)
                            }
                        }
                    }

                    // Shared media summary
                    if (sharedCounts.values.any { it > 0 }) {
                        item {
                            GlassSurface(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(I18n.tr("shared_media", lang), style = MaterialTheme.typography.titleSmall, color = uc.accent)
                                    Spacer(Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        listOf("photo" to "Rasm", "video" to "Video", "file" to "Fayl", "music" to "Musiqa", "link" to "Havola").forEach { (k, label) ->
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text((sharedCounts[k] ?: 0).toString(), style = MaterialTheme.typography.titleMedium, color = uc.textPrimary)
                                                Text(label, style = MaterialTheme.typography.labelSmall, color = uc.textMuted)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Gifts
                    if (gifts != null && gifts!!.gifts.isNotEmpty()) {
                        item {
                            GlassSurface(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("${I18n.tr("gifts", lang)} (${gifts!!.count})", style = MaterialTheme.typography.titleSmall, color = uc.accent)
                                    Spacer(Modifier.height(8.dp))
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        items(gifts!!.gifts) { g ->
                                            Surface(color = uc.accentSoft, shape = RoundedCornerShape(14.dp)) {
                                                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text(g.alt, style = MaterialTheme.typography.headlineMedium)
                                                    if (g.stars > 0) Text("⭐ ${g.stars}", style = MaterialTheme.typography.labelSmall, color = uc.textMuted)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Group members
                    if (members != null && members!!.members.isNotEmpty()) {
                        item {
                            Text("${I18n.tr("members", lang)} (${members!!.total})", style = MaterialTheme.typography.titleSmall, color = uc.accent, modifier = Modifier.padding(horizontal = 4.dp))
                        }
                        items(members!!.members.take(40), key = { it.id }) { m ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { vm.openProfile(m.id) }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                UchqunAvatar(name = m.name, photoUrl = vm.repo.photoUrl(m.id), imageLoader = vm.repo.imageLoader, size = 40.dp, seed = m.id)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(m.name, style = MaterialTheme.typography.bodyMedium, color = uc.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(m.status, style = MaterialTheme.typography.labelSmall, color = if (m.online) uc.accent else uc.textMuted)
                                }
                                if (m.role.isNotBlank()) {
                                    Text(m.role, style = MaterialTheme.typography.labelSmall, color = uc.accent)
                                }
                            }
                        }
                    }

                    // Common groups
                    if (commonGroups.isNotEmpty()) {
                        item { Text(I18n.tr("common_groups", lang), style = MaterialTheme.typography.titleSmall, color = uc.accent) }
                        items(commonGroups, key = { it.id }) { cg ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    onClose()
                                    vm.openChat(cg)
                                }.padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                UchqunAvatar(name = cg.name, photoUrl = vm.repo.photoUrl(cg.id), imageLoader = vm.repo.imageLoader, size = 38.dp, seed = cg.id)
                                Spacer(Modifier.width(10.dp))
                                Text(cg.name, style = MaterialTheme.typography.bodyMedium, color = uc.textPrimary)
                            }
                        }
                    }

                    // Danger zone
                    item {
                        TextButton(
                            onClick = {
                                scope.launch {
                                    vm.peerAction(info.id, "clear")
                                    vm.showToast("Tarix tozalandi")
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = null, tint = uc.danger)
                            Spacer(Modifier.width(8.dp))
                            Text(I18n.tr("clear_history", lang), color = uc.danger)
                        }
                    }
                }
            }
        }
    }

    if (showEditSheet && info != null) {
        var first by remember { mutableStateOf(info.firstName.ifBlank { info.name }) }
        var last by remember { mutableStateOf(info.lastName) }
        var about by remember { mutableStateOf(info.about) }
        var username by remember { mutableStateOf(info.username) }
        var err by remember { mutableStateOf<String?>(null) }

        ModalBottomSheet(onDismissRequest = { showEditSheet = false }) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(I18n.tr("edit", lang), style = MaterialTheme.typography.titleLarge, color = uc.textPrimary)
                OutlinedTextField(value = first, onValueChange = { first = it }, label = { Text("Ism / Nom") }, modifier = Modifier.fillMaxWidth())
                if (info.kind == "user") {
                    OutlinedTextField(value = last, onValueChange = { last = it }, label = { Text("Familiya") }, modifier = Modifier.fillMaxWidth())
                }
                OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text(I18n.tr("username", lang)) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = about, onValueChange = { about = it }, label = { Text(I18n.tr("bio", lang)) }, modifier = Modifier.fillMaxWidth())
                if (err != null) Text(err.orEmpty(), color = uc.danger, style = MaterialTheme.typography.bodySmall)
                Button(
                    onClick = {
                        scope.launch {
                            val req = if (info.kind == "user") {
                                EditProfileRequest(firstName = first, lastName = last, username = username, about = about)
                            } else {
                                EditProfileRequest(title = first, username = username, about = about)
                            }
                            val resErr = vm.saveProfileEdit(info.id, req)
                            if (resErr == null) showEditSheet = false else err = resErr
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = uc.accent),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text(I18n.tr("save", lang), color = Color.White) }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    onClick: () -> Unit
) {
    val uc = LocalUchqunColors.current
    GlassSurface(shape = RoundedCornerShape(16.dp), onClick = onClick, modifier = modifier) {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = label, tint = tint ?: uc.accent, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = tint ?: uc.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val uc = LocalUchqunColors.current
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = uc.accent, fontWeight = FontWeight.SemiBold)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = uc.textPrimary)
    }
}
