package com.example.ui

import android.app.Application
import android.net.Uri
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppPrefs
import com.example.core.AudioTrackItem
import com.example.core.I18n
import com.example.core.PlayerState
import com.example.core.UchqunAudioPlayer
import com.example.core.UchqunPrefs
import com.example.core.VoiceRecorder
import com.example.data.AdEventRequest
import com.example.data.AdItem
import com.example.data.BusinessResponse
import com.example.data.ChatSearchHit
import com.example.data.CodeRequest
import com.example.data.ContactItem
import com.example.data.DeleteMessageRequest
import com.example.data.DevicesResponse
import com.example.data.DialogItem
import com.example.data.EditMessageRequest
import com.example.data.EditProfileRequest
import com.example.data.ForwardRequest
import com.example.data.GiftsResponse
import com.example.data.HashRequest
import com.example.data.LoginLogEntry
import com.example.data.MeInfo
import com.example.data.MembersResponse
import com.example.data.MessageItem
import com.example.data.MusicGetRequest
import com.example.data.MusicResult
import com.example.data.MusicSaveRequest
import com.example.data.MuteRequest
import com.example.data.PasswordRequest
import com.example.data.PeerActionRequest
import com.example.data.PinRequest
import com.example.data.PinnedMessage
import com.example.data.PrivacyResponse
import com.example.data.ProfileInfo
import com.example.data.ReactInfoResponse
import com.example.data.ReactRequest
import com.example.data.SaveMsgRequest
import com.example.data.ScheduledActionRequest
import com.example.data.ScheduledItem
import com.example.data.SendCodeRequest
import com.example.data.SendMessageRequest
import com.example.data.SendStickerRequest
import com.example.data.SetPrivacyRequest
import com.example.data.SharedItem
import com.example.data.StickerItem
import com.example.data.StickersResponse
import com.example.data.StoryGroup
import com.example.data.StoryReadRequest
import com.example.data.StoryUploadRequest
import com.example.data.StoryViewsResponse
import com.example.data.ThreadResponse
import com.example.data.UchqunApiException
import com.example.data.UchqunRepository
import com.example.data.UploadFilePayload
import com.example.data.UploadPhotosRequest
import com.example.data.UploadSingleRequest
import com.example.data.UploadState
import com.example.data.UsernameCheckResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

sealed class AuthState {
    data object Checking : AuthState()
    data object LoginPhone : AuthState()
    data class LoginCode(val phone: String) : AuthState()
    data object LoginPassword : AuthState()
    data class Ready(val me: MeInfo) : AuthState()
}

enum class HomeTab { CHATS, CONTACTS, SETTINGS }

data class MainUiState(
    val auth: AuthState = AuthState.Checking,
    val authBusy: Boolean = false,
    val authError: String? = null,
    val connectionStatus: String = "connecting", // live, connecting, updating, offline
    val tab: HomeTab = HomeTab.CHATS,
    val dialogs: List<DialogItem> = emptyList(),
    val archivedDialogs: List<DialogItem> = emptyList(),
    val showArchived: Boolean = false,
    val showHiddenVault: Boolean = false,
    val contacts: List<ContactItem> = emptyList(),
    val searchQuery: String = "",
    val globalResults: List<DialogItem> = emptyList(),
    val isSearchingGlobal: Boolean = false,
    val stories: List<StoryGroup> = emptyList(),
    val ads: List<AdItem> = emptyList(),
    val dismissedAdIds: Set<String> = emptySet(),
    val isAdmin: Boolean = false,
    val ghostOn: Boolean = false,
    val ghostSeenMap: Map<String, Long> = emptyMap(),

    // Active chat
    val activeChat: DialogItem? = null,
    val messages: List<MessageItem> = emptyList(),
    val messagesLoading: Boolean = false,
    val pinnedList: List<PinnedMessage> = emptyList(),
    val scheduledList: List<ScheduledItem> = emptyList(),
    val replyTo: MessageItem? = null,
    val editingMsg: MessageItem? = null,
    val transcriptions: Map<Long, String> = emptyMap(),
    val transcribingIds: Set<Long> = emptySet(),
    val highlightMsgId: Long? = null,
    val uploadState: UploadState? = null,

    // Stickers
    val stickers: StickersResponse = StickersResponse(),
    val stickerPackItems: Map<String, List<StickerItem>> = emptyMap(),

    // Modals / secondary screens
    val editorUris: List<Uri> = emptyList(),
    val profilePeerId: String? = null,
    val profileData: ProfileInfo? = null,
    val profileLoading: Boolean = false,
    val activeStoryGroup: StoryGroup? = null,
    val activeThread: Pair<Long, ThreadResponse>? = null,
    val threadLoading: Boolean = false,
    val forwardMsg: MessageItem? = null,
    val toast: String? = null,

    // Pin lock
    val appLocked: Boolean = false,
    val pinPromptMode: String? = null // null, "vault", "setup"
)

class UchqunViewModel(
    application: Application,
    val prefs: UchqunPrefs,
    val repo: UchqunRepository,
    val audioPlayer: UchqunAudioPlayer,
    val voiceRecorder: VoiceRecorder
) : AndroidViewModel(application) {

    private val _prefsState = MutableStateFlow(AppPrefs())
    val prefsState: StateFlow<AppPrefs> = _prefsState.asStateFlow()

    private val _ui = MutableStateFlow(MainUiState())
    val ui: StateFlow<MainUiState> = _ui.asStateFlow()

    val playerState: StateFlow<PlayerState> = audioPlayer.state

    var onIncomingBackgroundMessage: ((title: String, body: String, chatId: String) -> Unit)? = null
    var isAppInForeground: Boolean = true
    private var backgroundedAtMs: Long = 0L

    private var sseJob: Job? = null
    private var toastJob: Job? = null
    private var searchJob: Job? = null
    private var uploadCancelled = false
    private val shownAdIds = mutableSetOf<String>()

    init {
        viewModelScope.launch {
            prefs.prefsFlow.collect { p ->
                val urlChanged = _prefsState.value.serverUrl != p.serverUrl && _ui.value.auth !is AuthState.Checking
                _prefsState.value = p
                repo.updateBaseUrl(p.serverUrl)
                if (p.ghostSeenRaw.isNotBlank() && _ui.value.ghostSeenMap.isEmpty()) {
                    _ui.update { it.copy(ghostSeenMap = parseGhostSeen(p.ghostSeenRaw)) }
                }
                if (urlChanged) bootstrap()
            }
        }
        viewModelScope.launch {
            val snap = prefs.snapshot()
            _prefsState.value = snap
            repo.updateBaseUrl(snap.serverUrl)
            if (snap.hasPin) _ui.update { it.copy(appLocked = true) }
            bootstrap()
        }
    }

    private fun parseGhostSeen(raw: String): Map<String, Long> =
        raw.split(';').mapNotNull { entry ->
            val parts = entry.split(':')
            if (parts.size == 2) parts[0] to (parts[1].toLongOrNull() ?: 0L) else null
        }.toMap()

    private suspend fun persistGhostSeen(map: Map<String, Long>) {
        prefs.saveGhostSeen(map.entries.joinToString(";") { "${it.key}:${it.value}" })
    }

    fun showToast(msg: String) {
        toastJob?.cancel()
        _ui.update { it.copy(toast = msg) }
        toastJob = viewModelScope.launch {
            delay(2800)
            _ui.update { it.copy(toast = null) }
        }
    }

    fun dismissToast() {
        toastJob?.cancel()
        _ui.update { it.copy(toast = null) }
    }

    fun onAppForegrounded() {
        isAppInForeground = true
        if (backgroundedAtMs > 0L && _prefsState.value.hasPin) {
            if (System.currentTimeMillis() - backgroundedAtMs > 60_000L) {
                _ui.update { it.copy(appLocked = true) }
            }
        }
        backgroundedAtMs = 0L
    }

    fun onAppBackgrounded() {
        isAppInForeground = false
        backgroundedAtMs = System.currentTimeMillis()
    }

    fun unlockApp() = _ui.update { it.copy(appLocked = false) }
    fun setPinPrompt(mode: String?) = _ui.update { it.copy(pinPromptMode = mode) }

    fun bootstrap() {
        viewModelScope.launch {
            _ui.update { it.copy(auth = AuthState.Checking, authError = null, connectionStatus = "connecting") }
            try {
                val me = repo.call { getMe() }
                onAuthenticated(me)
            } catch (_: Exception) {
                _ui.update { it.copy(auth = AuthState.LoginPhone, connectionStatus = "offline") }
            }
        }
    }

    private fun onAuthenticated(me: MeInfo) {
        _ui.update { it.copy(auth = AuthState.Ready(me), authBusy = false, authError = null, connectionStatus = "updating") }
        viewModelScope.launch { runCatching { repo.call { hello() } } }
        viewModelScope.launch {
            runCatching { repo.call { getGhost() } }.onSuccess { g ->
                _ui.update { it.copy(ghostOn = g.on) }
            }
        }
        viewModelScope.launch {
            runCatching { repo.call { adminCheck() } }.onSuccess { r ->
                _ui.update { it.copy(isAdmin = r.ok) }
            }
        }
        refreshDialogs()
        refreshStories()
        refreshAds()
        refreshContacts()
        startSse()
    }

    private fun startSse() {
        sseJob?.cancel()
        sseJob = viewModelScope.launch {
            repo.eventStream().collect { ev ->
                when (ev) {
                    is com.example.data.SseEvent.Connected ->
                        _ui.update { it.copy(connectionStatus = "live") }
                    is com.example.data.SseEvent.Disconnected ->
                        _ui.update { it.copy(connectionStatus = "offline") }
                    is com.example.data.SseEvent.Incoming -> {
                        val chat = _ui.value.dialogs.firstOrNull { it.id == ev.chatId }
                        val isOpen = _ui.value.activeChat?.id == ev.chatId
                        if (isAppInForeground) {
                            if (_prefsState.value.features.soundChime && chat?.muted != true && !isOpen) {
                                audioPlayer.playChime()
                            }
                        } else if (chat?.muted != true && ev.chatId !in _prefsState.value.hiddenChatIds) {
                            val title = chat?.name ?: "Uchqun"
                            val body = if (_prefsState.value.features.notifPreview) ev.preview else "Yangi xabar"
                            onIncomingBackgroundMessage?.invoke(title, body, ev.chatId)
                        }
                        refreshDialogs()
                        if (isOpen) refreshMessages(ev.chatId, silent = true)
                    }
                    is com.example.data.SseEvent.ChatChanged -> {
                        refreshDialogs()
                        if (_ui.value.activeChat?.id == ev.chatId) {
                            refreshMessages(ev.chatId, silent = true)
                        }
                    }
                }
            }
        }
    }

    // --- Auth ---
    fun sendPhoneCode(phone: String) {
        val clean = phone.trim()
        if (clean.length < 7) {
            _ui.update { it.copy(authError = I18n.errorMessage("PHONE_NUMBER_INVALID", _prefsState.value.language)) }
            return
        }
        viewModelScope.launch {
            _ui.update { it.copy(authBusy = true, authError = null) }
            try {
                repo.call { sendCode(SendCodeRequest(clean)) }
                _ui.update { it.copy(auth = AuthState.LoginCode(clean), authBusy = false) }
            } catch (e: UchqunApiException) {
                _ui.update { it.copy(authBusy = false, authError = I18n.errorMessage(e.code, _prefsState.value.language)) }
            }
        }
    }

    fun submitLoginCode(code: String) {
        viewModelScope.launch {
            _ui.update { it.copy(authBusy = true, authError = null) }
            try {
                val res = repo.call { submitCode(CodeRequest(code.trim())) }
                if (res.password) {
                    _ui.update { it.copy(auth = AuthState.LoginPassword, authBusy = false) }
                } else {
                    val me = repo.call { getMe() }
                    onAuthenticated(me)
                }
            } catch (e: UchqunApiException) {
                _ui.update { it.copy(authBusy = false, authError = I18n.errorMessage(e.code, _prefsState.value.language)) }
            }
        }
    }

    fun submit2faPassword(password: String) {
        viewModelScope.launch {
            _ui.update { it.copy(authBusy = true, authError = null) }
            try {
                repo.call { submitPassword(PasswordRequest(password)) }
                val me = repo.call { getMe() }
                onAuthenticated(me)
            } catch (e: UchqunApiException) {
                _ui.update { it.copy(authBusy = false, authError = I18n.errorMessage(e.code, _prefsState.value.language)) }
            }
        }
    }

    fun backToPhone() = _ui.update { it.copy(auth = AuthState.LoginPhone, authError = null) }

    fun logout() {
        viewModelScope.launch {
            runCatching { repo.call { logout() } }
            sseJob?.cancel()
            audioPlayer.stop()
            repo.cookieJar.clearAll()
            _ui.update { MainUiState(auth = AuthState.LoginPhone, connectionStatus = "offline") }
        }
    }

    fun updateServerUrl(newUrl: String) {
        viewModelScope.launch {
            prefs.setServerUrl(newUrl)
            repo.updateBaseUrl(newUrl)
            showToast("Server yangilandi")
        }
    }

    // --- Navigation & Home ---
    fun setTab(tab: HomeTab) = _ui.update { it.copy(tab = tab) }
    fun setShowArchived(show: Boolean) {
        _ui.update { it.copy(showArchived = show) }
        if (show) refreshArchived()
    }
    fun setShowHiddenVault(show: Boolean) = _ui.update { it.copy(showHiddenVault = show) }

    fun refreshDialogs() {
        viewModelScope.launch {
            try {
                val list = repo.call { getDialogs() }
                _ui.update { it.copy(dialogs = list, connectionStatus = if (it.connectionStatus == "updating") "live" else it.connectionStatus) }
                if (_ui.value.showArchived) refreshArchived()
            } catch (e: UchqunApiException) {
                if (e.code == "LOGIN_REQUIRED") {
                    _ui.update { it.copy(auth = AuthState.LoginPhone) }
                }
            }
        }
    }

    fun refreshArchived() {
        viewModelScope.launch {
            runCatching { repo.call { getArchived() } }.onSuccess { list ->
                _ui.update { it.copy(archivedDialogs = list) }
            }
        }
    }

    fun refreshContacts() {
        viewModelScope.launch {
            runCatching { repo.call { getContacts() } }.onSuccess { list ->
                _ui.update { it.copy(contacts = list) }
            }
        }
    }

    fun refreshStories() {
        viewModelScope.launch {
            runCatching { repo.call { getStories() } }.onSuccess { list ->
                _ui.update { it.copy(stories = list) }
            }
        }
    }

    fun refreshAds() {
        viewModelScope.launch {
            runCatching { repo.call { getAds() } }.onSuccess { list ->
                _ui.update { it.copy(ads = list) }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _ui.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        if (query.trim().length < 2) {
            _ui.update { it.copy(globalResults = emptyList(), isSearchingGlobal = false) }
            return
        }
        searchJob = viewModelScope.launch {
            delay(350)
            _ui.update { it.copy(isSearchingGlobal = true) }
            runCatching { repo.call { globalSearch(query.trim()) } }
                .onSuccess { res -> _ui.update { it.copy(globalResults = res, isSearchingGlobal = false) } }
                .onFailure { _ui.update { it.copy(isSearchingGlobal = false) } }
        }
    }

    fun toggleGhostMode() {
        viewModelScope.launch {
            val target = !_ui.value.ghostOn
            try {
                val res = repo.call { setGhost(com.example.data.GhostState(target)) }
                _ui.update { it.copy(ghostOn = res.on) }
                showToast(I18n.tr(if (res.on) "ghost_on" else "ghost_off", _prefsState.value.language))
            } catch (e: UchqunApiException) {
                showToast(I18n.errorMessage(e.code, _prefsState.value.language))
            }
        }
    }

    fun toggleMute(dialog: DialogItem) {
        viewModelScope.launch {
            val next = !dialog.muted
            runCatching { repo.call { muteChat(dialog.id, MuteRequest(next)) } }.onSuccess {
                _ui.update { st ->
                    st.copy(
                        dialogs = st.dialogs.map { if (it.id == dialog.id) it.copy(muted = next) else it },
                        activeChat = st.activeChat?.let { if (it.id == dialog.id) it.copy(muted = next) else it }
                    )
                }
                showToast(I18n.tr(if (next) "mute" else "unmute", _prefsState.value.language))
            }
        }
    }

    fun toggleArchive(dialog: DialogItem) {
        viewModelScope.launch {
            val next = !dialog.archived
            runCatching { repo.call { archiveChat(dialog.id, MuteRequest(next)) } }.onSuccess {
                refreshDialogs()
                refreshArchived()
                showToast(I18n.tr(if (next) "archive" else "unarchive", _prefsState.value.language))
            }
        }
    }

    fun deleteDialog(dialog: DialogItem) {
        viewModelScope.launch {
            runCatching { repo.call { deleteDialog(dialog.id) } }.onSuccess {
                refreshDialogs()
                if (_ui.value.activeChat?.id == dialog.id) closeChat()
            }
        }
    }

    fun toggleHiddenChat(chatId: String) {
        viewModelScope.launch {
            prefs.toggleHiddenChat(chatId)
            val nowHidden = chatId !in _prefsState.value.hiddenChatIds
            showToast(if (nowHidden) "Yashirin chatlarga ko‘chirildi" else "Asosiy ro‘yxatga qaytarildi")
        }
    }

    fun openSavedMessages() {
        val saved = _ui.value.dialogs.firstOrNull { it.kind == "saved" }
            ?: DialogItem(id = "me", name = I18n.tr("saved_messages", _prefsState.value.language), kind = "saved")
        openChat(saved)
    }

    // --- Chat ---
    fun openChat(dialog: DialogItem) {
        _ui.update {
            it.copy(
                activeChat = dialog,
                messages = emptyList(),
                messagesLoading = true,
                pinnedList = emptyList(),
                scheduledList = emptyList(),
                replyTo = null,
                editingMsg = null,
                highlightMsgId = null
            )
        }
        refreshMessages(dialog.id, silent = false)
        refreshPinned(dialog.id)
        refreshScheduled(dialog.id)
        if (!_ui.value.ghostOn && dialog.unread > 0) {
            viewModelScope.launch {
                runCatching { repo.call { markRead(dialog.id) } }
                _ui.update { st ->
                    st.copy(dialogs = st.dialogs.map { if (it.id == dialog.id) it.copy(unread = 0) else it })
                }
            }
        }
    }

    fun closeChat() {
        _ui.update {
            it.copy(
                activeChat = null,
                messages = emptyList(),
                replyTo = null,
                editingMsg = null,
                activeThread = null
            )
        }
        refreshDialogs()
    }

    fun refreshMessages(chatId: String, silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent) _ui.update { it.copy(messagesLoading = true) }
            runCatching { repo.call { getMessages(chatId) } }
                .onSuccess { list ->
                    if (_ui.value.activeChat?.id == chatId) {
                        _ui.update { it.copy(messages = list, messagesLoading = false) }
                    }
                }
                .onFailure {
                    _ui.update { it.copy(messagesLoading = false) }
                }
        }
    }

    fun refreshPinned(chatId: String) {
        viewModelScope.launch {
            runCatching { repo.call { getPinned(chatId) } }.onSuccess { list ->
                if (_ui.value.activeChat?.id == chatId) _ui.update { it.copy(pinnedList = list) }
            }
        }
    }

    fun refreshScheduled(chatId: String) {
        viewModelScope.launch {
            runCatching { repo.call { getScheduled(chatId) } }.onSuccess { list ->
                if (_ui.value.activeChat?.id == chatId) _ui.update { it.copy(scheduledList = list) }
            }
        }
    }

    fun sendText(text: String, scheduleAtSec: Long? = null) {
        val chat = _ui.value.activeChat ?: return
        val clean = text.trim()
        if (clean.isEmpty()) return
        val editing = _ui.value.editingMsg
        val reply = _ui.value.replyTo

        _ui.update { it.copy(replyTo = null, editingMsg = null) }

        viewModelScope.launch {
            try {
                if (editing != null) {
                    repo.call { editMessage(chat.id, EditMessageRequest(editing.id, clean, reply?.id ?: 0L)) }
                } else {
                    if (scheduleAtSec == null) {
                        val temp = MessageItem(
                            id = -System.currentTimeMillis(),
                            out = true,
                            date = System.currentTimeMillis() / 1000L,
                            text = clean,
                            reply = reply?.id ?: 0L
                        )
                        _ui.update { it.copy(messages = it.messages + temp) }
                    }
                    repo.call { sendMessage(chat.id, SendMessageRequest(clean, reply?.id ?: 0L, scheduleAtSec)) }
                    if (scheduleAtSec != null) {
                        showToast(I18n.tr("scheduled_msgs", _prefsState.value.language))
                        refreshScheduled(chat.id)
                    }
                }
                refreshMessages(chat.id, silent = true)
            } catch (e: UchqunApiException) {
                showToast(I18n.errorMessage(e.code, _prefsState.value.language))
                refreshMessages(chat.id, silent = true)
            }
        }
    }

    fun setReply(msg: MessageItem?) = _ui.update { it.copy(replyTo = msg, editingMsg = null) }
    fun setEditing(msg: MessageItem?) = _ui.update { it.copy(editingMsg = msg, replyTo = null) }

    fun markChatReadExplicit(chatId: String, topMsgId: Long) {
        viewModelScope.launch {
            runCatching { repo.call { markRead(chatId) } }.onSuccess {
                val updated = _ui.value.ghostSeenMap + (chatId to topMsgId)
                _ui.update { st ->
                    st.copy(
                        ghostSeenMap = updated,
                        dialogs = st.dialogs.map { if (it.id == chatId) it.copy(unread = 0) else it }
                    )
                }
                persistGhostSeen(updated)
                showToast(I18n.tr("mark_read", _prefsState.value.language))
            }
        }
    }

    fun deleteMessage(msg: MessageItem, forAll: Boolean) {
        val chat = _ui.value.activeChat ?: return
        viewModelScope.launch {
            try {
                repo.call { deleteMessage(chat.id, DeleteMessageRequest(msg.id, forAll)) }
                refreshMessages(chat.id, silent = true)
            } catch (e: UchqunApiException) {
                showToast(I18n.errorMessage(e.code, _prefsState.value.language))
            }
        }
    }

    fun reactToMessage(msg: MessageItem, emoji: String) {
        val chat = _ui.value.activeChat ?: return
        viewModelScope.launch {
            try {
                repo.call { react(chat.id, ReactRequest(msg.id, emoji)) }
                refreshMessages(chat.id, silent = true)
            } catch (e: UchqunApiException) {
                showToast(I18n.errorMessage(e.code, _prefsState.value.language))
            }
        }
    }

    fun pinMessage(msg: MessageItem, pin: Boolean) {
        val chat = _ui.value.activeChat ?: return
        viewModelScope.launch {
            try {
                repo.call { pinMessage(chat.id, PinRequest(msg.id, pin)) }
                refreshPinned(chat.id)
                refreshMessages(chat.id, silent = true)
                showToast(I18n.tr(if (pin) "pinned" else "unpin", _prefsState.value.language))
            } catch (e: UchqunApiException) {
                showToast(I18n.errorMessage(e.code, _prefsState.value.language))
            }
        }
    }

    fun saveMessageToSaved(msg: MessageItem) {
        val chat = _ui.value.activeChat ?: return
        viewModelScope.launch {
            runCatching { repo.call { saveMessage(chat.id, SaveMsgRequest(msg.id)) } }
                .onSuccess { showToast(I18n.tr("saved_messages", _prefsState.value.language)) }
                .onFailure { showToast("Saqlab bo‘lmadi") }
        }
    }

    fun openForwardPicker(msg: MessageItem?) = _ui.update { it.copy(forwardMsg = msg) }

    fun forwardMessageTo(targetChatId: String, anon: Boolean = false) {
        val fromChat = _ui.value.activeChat ?: return
        val msg = _ui.value.forwardMsg ?: return
        _ui.update { it.copy(forwardMsg = null) }
        viewModelScope.launch {
            try {
                repo.call { forwardMessage(fromChat.id, ForwardRequest(msg.id, targetChatId, anon)) }
                showToast("Yuborildi")
            } catch (e: UchqunApiException) {
                showToast(I18n.errorMessage(e.code, _prefsState.value.language))
            }
        }
    }

    fun transcribeVoice(msg: MessageItem) {
        val chat = _ui.value.activeChat ?: return
        if (msg.id in _ui.value.transcribingIds) return
        viewModelScope.launch {
            _ui.update { it.copy(transcribingIds = it.transcribingIds + msg.id) }
            try {
                var res = repo.call { transcribe(chat.id, msg.id) }
                var tries = 0
                while (res.pending && res.tid.isNotEmpty() && tries < 20) {
                    delay(1200)
                    res = repo.call { pollTranscription(res.tid) }
                    tries++
                }
                if (res.text.isNotBlank()) {
                    _ui.update { it.copy(transcriptions = it.transcriptions + (msg.id to res.text)) }
                } else {
                    showToast("Ovozni aniqlab bo‘lmadi")
                }
            } catch (e: UchqunApiException) {
                showToast(I18n.errorMessage(e.code, _prefsState.value.language))
            } finally {
                _ui.update { it.copy(transcribingIds = it.transcribingIds - msg.id) }
            }
        }
    }

    suspend fun loadReactInfo(msgId: Long): ReactInfoResponse? {
        val chat = _ui.value.activeChat ?: return null
        return runCatching { repo.call { reactInfo(chat.id, msgId) } }.getOrNull()
    }

    suspend fun searchChat(q: String): List<ChatSearchHit> {
        val chat = _ui.value.activeChat ?: return emptyList()
        return runCatching { repo.call { searchInChat(chat.id, q).items } }.getOrDefault(emptyList())
    }

    suspend fun loadAround(msgId: Long? = null, dateSec: Long? = null): Pair<Long, List<MessageItem>>? {
        val chat = _ui.value.activeChat ?: return null
        return runCatching {
            val r = repo.call { around(chat.id, msgId, dateSec) }
            r.target to r.list
        }.getOrNull()
    }

    fun scheduledAction(item: ScheduledItem, sendNow: Boolean) {
        val chat = _ui.value.activeChat ?: return
        viewModelScope.launch {
            runCatching { repo.call { scheduledAction(chat.id, ScheduledActionRequest(item.id, sendNow)) } }
                .onSuccess {
                    refreshScheduled(chat.id)
                    if (sendNow) refreshMessages(chat.id, silent = true)
                }
        }
    }

    fun openComments(msg: MessageItem) {
        val chat = _ui.value.activeChat ?: return
        _ui.update { it.copy(threadLoading = true, activeThread = msg.id to ThreadResponse()) }
        viewModelScope.launch {
            runCatching { repo.call { getThread(chat.id, msg.id, msg.alt.ifBlank { null }) } }
                .onSuccess { res -> _ui.update { it.copy(activeThread = msg.id to res, threadLoading = false) } }
                .onFailure {
                    _ui.update { it.copy(activeThread = null, threadLoading = false) }
                    showToast("Izohlar mavjud emas")
                }
        }
    }

    fun closeComments() = _ui.update { it.copy(activeThread = null) }

    fun sendComment(msgId: Long, text: String) {
        val chat = _ui.value.activeChat ?: return
        val msg = _ui.value.messages.firstOrNull { it.id == msgId }
        viewModelScope.launch {
            try {
                repo.call { postComment(chat.id, msgId, mapOf("text" to text), msg?.alt?.ifBlank { null }) }
                val res = repo.call { getThread(chat.id, msgId, msg?.alt?.ifBlank { null }) }
                _ui.update { it.copy(activeThread = msgId to res) }
            } catch (e: UchqunApiException) {
                showToast(I18n.errorMessage(e.code, _prefsState.value.language))
            }
        }
    }

    fun highlightMessage(msgId: Long) {
        _ui.update { it.copy(highlightMsgId = msgId) }
        viewModelScope.launch {
            delay(1800)
            _ui.update { if (it.highlightMsgId == msgId) it.copy(highlightMsgId = null) else it }
        }
    }

    // --- Stickers ---
    fun loadStickers() {
        if (_ui.value.stickers.recent.isNotEmpty() || _ui.value.stickers.sets.isNotEmpty()) return
        viewModelScope.launch {
            runCatching { repo.call { getStickers() } }.onSuccess { res ->
                _ui.update { it.copy(stickers = res) }
            }
        }
    }

    fun loadStickerPack(setId: String) {
        if (_ui.value.stickerPackItems.containsKey(setId)) return
        viewModelScope.launch {
            runCatching { repo.call { getStickerSet(setId) } }.onSuccess { list ->
                _ui.update { it.copy(stickerPackItems = it.stickerPackItems + (setId to list)) }
            }
        }
    }

    fun sendSticker(docId: String) {
        val chat = _ui.value.activeChat ?: return
        viewModelScope.launch {
            runCatching { repo.call { sendSticker(chat.id, SendStickerRequest(docId)) } }
                .onSuccess { refreshMessages(chat.id, silent = true) }
        }
    }

    // --- Media / Uploads ---
    fun openPhotoEditor(uris: List<Uri>) {
        if (uris.isNotEmpty()) _ui.update { it.copy(editorUris = uris.take(10)) }
    }

    fun closePhotoEditor() = _ui.update { it.copy(editorUris = emptyList()) }

    fun sendEditedPhotos(payloads: List<Pair<String, ByteArray>>, caption: String, asFile: Boolean) {
        val chat = _ui.value.activeChat ?: return
        closePhotoEditor()
        viewModelScope.launch {
            _ui.update { it.copy(uploadState = UploadState("${payloads.size} rasm", 35, true)) }
            try {
                val files = withContext(Dispatchers.IO) {
                    payloads.map { (name, bytes) ->
                        UploadFilePayload(name, "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP))
                    }
                }
                repo.call { uploadPhotos(chat.id, UploadPhotosRequest(files, caption, asFile)) }
                refreshMessages(chat.id, silent = true)
            } catch (e: UchqunApiException) {
                showToast(I18n.errorMessage(e.code, _prefsState.value.language))
            } finally {
                _ui.update { it.copy(uploadState = null) }
            }
        }
    }

    fun uploadFileUri(uri: Uri, displayName: String, mime: String) {
        val chat = _ui.value.activeChat ?: return
        uploadCancelled = false
        viewModelScope.launch {
            try {
                val tmp = repo.copyUriToTempFile(uri, displayName)
                if (tmp.length() > 3_500_000L) {
                    repo.uploadBigFile(
                        chatId = chat.id,
                        file = tmp,
                        displayName = displayName,
                        mime = mime,
                        onProgress = { st -> _ui.update { it.copy(uploadState = st) } },
                        isCancelled = { uploadCancelled }
                    )
                } else {
                    _ui.update { it.copy(uploadState = UploadState(displayName, 50, true)) }
                    val b64 = withContext(Dispatchers.IO) {
                        val prefix = if (mime.isNotBlank()) "data:$mime;base64," else "data:application/octet-stream;base64,"
                        prefix + Base64.encodeToString(tmp.readBytes(), Base64.NO_WRAP)
                    }
                    repo.call { uploadSingle(chat.id, UploadSingleRequest(displayName, b64)) }
                }
                tmp.delete()
                refreshMessages(chat.id, silent = true)
            } catch (e: UchqunApiException) {
                showToast(I18n.errorMessage(e.code, _prefsState.value.language))
            } finally {
                _ui.update { it.copy(uploadState = null) }
            }
        }
    }

    fun cancelUpload() {
        uploadCancelled = true
        _ui.update { it.copy(uploadState = null) }
    }

    fun sendVoiceFile(file: File, durationSec: Int) {
        val chat = _ui.value.activeChat ?: return
        viewModelScope.launch {
            try {
                val b64 = withContext(Dispatchers.IO) {
                    "data:audio/mp4;base64," + Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)
                }
                repo.call { uploadSingle(chat.id, UploadSingleRequest("voice.m4a", b64, voice = durationSec)) }
                refreshMessages(chat.id, silent = true)
            } catch (e: UchqunApiException) {
                showToast(I18n.errorMessage(e.code, _prefsState.value.language))
            } finally {
                file.delete()
            }
        }
    }

    // --- Stories & Ads ---
    fun openStory(group: StoryGroup?) = _ui.update { it.copy(activeStoryGroup = group) }

    fun markStoryRead(peerId: String, storyId: Long) {
        viewModelScope.launch {
            runCatching { repo.call { readStory(peerId, StoryReadRequest(storyId)) } }
            refreshStories()
        }
    }

    suspend fun loadStoryViews(storyId: Long): StoryViewsResponse? =
        runCatching { repo.call { getStoryViews(storyId) } }.getOrNull()

    fun uploadStoryUri(uri: Uri) {
        viewModelScope.launch {
            try {
                val tmp = repo.copyUriToTempFile(uri, "story.jpg")
                val b64 = withContext(Dispatchers.IO) {
                    "data:image/jpeg;base64," + Base64.encodeToString(tmp.readBytes(), Base64.NO_WRAP)
                }
                tmp.delete()
                repo.call { uploadStory(StoryUploadRequest(b64)) }
                showToast("Hikoya joylandi")
                refreshStories()
            } catch (e: UchqunApiException) {
                showToast(I18n.errorMessage(e.code, _prefsState.value.language))
            }
        }
    }

    fun recordAdView(adId: String) {
        if (adId in shownAdIds) return
        shownAdIds.add(adId)
        viewModelScope.launch { runCatching { repo.call { adEvent(AdEventRequest(adId, "view")) } } }
    }

    fun recordAdClick(adId: String) {
        viewModelScope.launch { runCatching { repo.call { adEvent(AdEventRequest(adId, "click")) } } }
    }

    fun dismissAd(adId: String) {
        _ui.update { it.copy(dismissedAdIds = it.dismissedAdIds + adId) }
    }

    // --- Audio Queue ---
    fun playChatAudio(msg: MessageItem) {
        val chat = _ui.value.activeChat ?: return
        if (msg.media == "voice") {
            audioPlayer.playSingle(
                AudioTrackItem(
                    url = repo.mediaUrl(chat.id, msg.id),
                    title = msg.who.ifBlank { I18n.tr("voice_msg", _prefsState.value.language) },
                    artist = chat.name,
                    durationSec = msg.dur,
                    isVoice = true
                )
            )
            return
        }
        val audioMsgs = _ui.value.messages.filter { it.media == "audio" }
        val idx = audioMsgs.indexOfFirst { it.id == msg.id }.coerceAtLeast(0)
        val tracks = audioMsgs.map {
            AudioTrackItem(
                url = repo.mediaUrl(chat.id, it.id),
                title = it.title.ifBlank { it.file.ifBlank { "Audio" } },
                artist = it.artist.ifBlank { chat.name },
                durationSec = it.dur
            )
        }
        audioPlayer.playQueue(tracks, idx)
    }

    fun playMusicResult(item: MusicResult) {
        if (item.chat != null && item.msg != null) {
            audioPlayer.playSingle(
                AudioTrackItem(
                    url = repo.mediaUrl(item.chat, item.msg),
                    title = item.title,
                    durationSec = item.dur
                )
            )
        } else if (item.key != null) {
            viewModelScope.launch {
                try {
                    val res = repo.call { getMusicFromBot(MusicGetRequest(item.key)) }
                    audioPlayer.playSingle(
                        AudioTrackItem(
                            url = repo.mediaUrl(res.chat, res.msg),
                            title = item.title,
                            durationSec = item.dur
                        )
                    )
                } catch (e: UchqunApiException) {
                    showToast(I18n.errorMessage(e.code, _prefsState.value.language))
                }
            }
        }
    }

    // --- Profile, Settings, Admin helpers ---
    fun openProfile(peerId: String) {
        _ui.update { it.copy(profilePeerId = peerId, profileData = null, profileLoading = true) }
        viewModelScope.launch {
            runCatching { repo.call { getProfile(peerId) } }
                .onSuccess { info -> _ui.update { it.copy(profileData = info, profileLoading = false) } }
                .onFailure {
                    _ui.update { it.copy(profileLoading = false) }
                    showToast("Profil ochilmadi")
                }
        }
    }

    fun closeProfile() = _ui.update { it.copy(profilePeerId = null, profileData = null) }

    suspend fun loadMembers(id: String): MembersResponse? =
        runCatching { repo.call { getMembers(id) } }.getOrNull()

    suspend fun loadSharedCounts(id: String): Map<String, Int> =
        runCatching { repo.call { getSharedCounts(id) } }.getOrDefault(emptyMap())

    suspend fun loadSharedItems(id: String, kind: String): List<SharedItem> =
        runCatching { repo.call { getSharedItems(id, kind) } }.getOrDefault(emptyList())

    suspend fun loadCommonGroups(id: String): List<DialogItem> =
        runCatching { repo.call { getCommonGroups(id) } }.getOrDefault(emptyList())

    suspend fun loadGifts(id: String): GiftsResponse? =
        runCatching { repo.call { getGifts(id) } }.getOrNull()

    suspend fun peerAction(id: String, action: String, both: Boolean = false, first: String? = null, last: String? = null): Boolean =
        runCatching { repo.call { peerAction(id, PeerActionRequest(action, both, first, last)) } }.isSuccess

    suspend fun saveProfileEdit(id: String, req: EditProfileRequest): String? = try {
        repo.call { editProfile(id, req) }
        openProfile(id)
        null
    } catch (e: UchqunApiException) {
        I18n.errorMessage(e.code, _prefsState.value.language)
    }

    suspend fun checkUsername(id: String, u: String): UsernameCheckResponse? =
        runCatching { repo.call { checkUsername(id, u) } }.getOrNull()

    fun updateProfilePhoto(id: String, uri: Uri) {
        viewModelScope.launch {
            try {
                val tmp = repo.copyUriToTempFile(uri, "avatar.jpg")
                val b64 = withContext(Dispatchers.IO) {
                    "data:image/jpeg;base64," + Base64.encodeToString(tmp.readBytes(), Base64.NO_WRAP)
                }
                tmp.delete()
                repo.call { manage(id, mapOf("do" to "photo", "data" to b64)) }
                showToast("Rasm yangilandi")
                openProfile(id)
            } catch (e: UchqunApiException) {
                showToast(I18n.errorMessage(e.code, _prefsState.value.language))
            }
        }
    }

    // Settings APIs
    suspend fun loadPrivacy(): PrivacyResponse? = runCatching { repo.call { getPrivacy() } }.getOrNull()
    suspend fun updatePrivacy(k: String, level: String) = runCatching { repo.call { setPrivacy(SetPrivacyRequest(k, level)) } }.isSuccess
    suspend fun loadBlocked(): List<ContactItem> = runCatching { repo.call { getBlocked() } }.getOrDefault(emptyList())
    suspend fun unblockUser(id: String) = runCatching { repo.call { unblock(id) } }.isSuccess
    suspend fun loadDevices(): DevicesResponse? = runCatching { repo.call { getDevices() } }.getOrNull()
    suspend fun endDevice(hash: String) = runCatching { repo.call { endDevice(HashRequest(hash)) } }.isSuccess
    suspend fun endAllDevices() = runCatching { repo.call { endAllDevices() } }.isSuccess
    suspend fun loadBusiness(): BusinessResponse? = runCatching { repo.call { getBusiness() } }.getOrNull()
    suspend fun searchMusic(q: String): List<MusicResult> = runCatching { repo.call { searchMusic(q) } }.getOrDefault(emptyList())
    suspend fun searchMusicBots(q: String): List<MusicResult> = runCatching { repo.call { searchMusicBots(q) } }.getOrDefault(emptyList())
    suspend fun loadSavedMusic(): List<MusicResult> = runCatching { repo.call { getSavedMusic() } }.getOrDefault(emptyList())
    suspend fun saveMusicItem(item: MusicResult): Boolean =
        runCatching { repo.call { saveMusic(MusicSaveRequest(item.key, item.chat, item.msg)) } }.isSuccess

    // Admin APIs
    suspend fun loadAdminAds(): List<AdItem> = runCatching { repo.call { adminAds() } }.getOrDefault(emptyList())
    suspend fun adminAdsAction(body: Map<String, Any>): List<AdItem> =
        runCatching { repo.call { adminAdsAction(body) } }.getOrDefault(emptyList())
    suspend fun loadLoginLogs(): List<LoginLogEntry> = runCatching { repo.call { adminLogins() } }.getOrDefault(emptyList())

    override fun onCleared() {
        super.onCleared()
        sseJob?.cancel()
        audioPlayer.release()
        voiceRecorder.cancel()
    }
}
