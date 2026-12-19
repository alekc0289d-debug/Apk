package com.example

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.I18n
import com.example.core.UchqunAudioPlayer
import com.example.core.UchqunPrefs
import com.example.core.VoiceRecorder
import com.example.data.UchqunRepository
import com.example.ui.AuthState
import com.example.ui.UchqunViewModel
import com.example.ui.components.PinLockOverlay
import com.example.ui.components.PinMode
import com.example.ui.components.ToastBanner
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.PhotoEditorScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsSubScreen
import com.example.ui.screens.StoryViewerDialog
import com.example.ui.theme.UchqunTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var vm: UchqunViewModel
    private val notifPerm = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        createNotificationChannel()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        val prefs = UchqunPrefs(applicationContext)
        val repo = UchqunRepository(applicationContext)
        val audioPlayer = UchqunAudioPlayer(applicationContext) { repo.okHttpClient }
        val voiceRecorder = VoiceRecorder(applicationContext)

        vm = ViewModelProvider(
            this,
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return UchqunViewModel(application, prefs, repo, audioPlayer, voiceRecorder) as T
                }
            }
        )[UchqunViewModel::class.java]

        vm.onIncomingBackgroundMessage = { title, body, chatId ->
            showIncomingNotification(title, body, chatId)
        }

        setContent {
            val prefsState by vm.prefsState.collectAsStateWithLifecycle()
            val uiState by vm.ui.collectAsStateWithLifecycle()
            val playerState by vm.playerState.collectAsStateWithLifecycle()
            val scope = rememberCoroutineScope()
            var settingsSub by remember { mutableStateOf<String?>(null) }

            UchqunTheme(prefs = prefsState) {
                Box(modifier = Modifier.fillMaxSize()) {
                    when {
                        uiState.auth !is AuthState.Ready -> {
                            LoginScreen(
                                auth = uiState.auth,
                                busy = uiState.authBusy,
                                error = uiState.authError,
                                onSendCode = { vm.sendPhoneCode(it) },
                                onSubmitCode = { vm.submitLoginCode(it) },
                                onSubmitPassword = { vm.submit2faPassword(it) },
                                onBackToPhone = { vm.backToPhone() },
                                onLanguageChange = { scope.launch { vm.prefs.setLanguage(it) } },
                                onServerUrlSave = { vm.updateServerUrl(it) }
                            )
                        }
                        uiState.editorUris.isNotEmpty() -> {
                            PhotoEditorScreen(
                                uris = uiState.editorUris,
                                onCancel = { vm.closePhotoEditor() },
                                onSend = { payloads, cap, asFile -> vm.sendEditedPhotos(payloads, cap, asFile) }
                            )
                        }
                        uiState.profilePeerId != null -> {
                            ProfileScreen(
                                peerId = uiState.profilePeerId!!,
                                info = uiState.profileData,
                                loading = uiState.profileLoading,
                                vm = vm,
                                onClose = { vm.closeProfile() }
                            )
                        }
                        settingsSub != null -> {
                            SettingsSubScreen(
                                route = settingsSub!!,
                                vm = vm,
                                onClose = { settingsSub = null }
                            )
                        }
                        else -> {
                            Crossfade(targetState = uiState.activeChat != null, label = "rootNav") { inChat ->
                                if (inChat) {
                                    ChatScreen(vm = vm, state = uiState, playerState = playerState)
                                } else {
                                    HomeScreen(vm = vm, state = uiState, onOpenSettingsSub = { settingsSub = it })
                                }
                            }
                        }
                    }

                    // Story viewer overlay
                    uiState.activeStoryGroup?.let { group ->
                        StoryViewerDialog(
                            group = group,
                            vm = vm,
                            lang = prefsState.language,
                            onDismiss = { vm.openStory(null) }
                        )
                    }

                    // PIN lock overlays
                    if (uiState.appLocked && prefsState.hasPin) {
                        PinLockOverlay(
                            mode = PinMode.UNLOCK,
                            lang = prefsState.language,
                            onVerify = { vm.prefs.verifyPin(it) },
                            onSavePin = {},
                            onSuccess = { vm.unlockApp() }
                        )
                    } else if (uiState.pinPromptMode != null) {
                        val isSetup = uiState.pinPromptMode == "setup"
                        PinLockOverlay(
                            mode = if (isSetup) PinMode.SETUP else PinMode.VAULT,
                            lang = prefsState.language,
                            onVerify = { vm.prefs.verifyPin(it) },
                            onSavePin = { vm.prefs.setPin(it) },
                            onSuccess = {
                                if (isSetup) vm.showToast(I18n.tr("pin_set", prefsState.language))
                                else vm.setShowHiddenVault(true)
                                vm.setPinPrompt(null)
                            },
                            onCancel = { vm.setPinPrompt(null) }
                        )
                    }

                    // Floating Toast Banner
                    ToastBanner(
                        message = uiState.toast,
                        onDismiss = { vm.dismissToast() },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(top = 12.dp)
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (::vm.isInitialized) vm.onAppForegrounded()
    }

    override fun onStop() {
        super.onStop()
        if (::vm.isInitialized) vm.onAppBackgrounded()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                CHANNEL_MESSAGES,
                getString(R.string.notification_channel_messages),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = getString(R.string.notification_channel_desc)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }

    private fun showIncomingNotification(title: String, body: String, chatId: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("chatId", chatId)
        }
        val pi = PendingIntent.getActivity(this, chatId.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notif = NotificationCompat.Builder(this, CHANNEL_MESSAGES)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()
        NotificationManagerCompat.from(this).notify(chatId.hashCode(), notif)
    }

    companion object {
        const val CHANNEL_MESSAGES = "uchqun_messages"
    }
}
