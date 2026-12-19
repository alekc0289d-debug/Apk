package com.example.core

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "uchqun_prefs")

data class FeatureFlags(
    val editedBadge: Boolean = true,
    val deletedBadge: Boolean = true,
    val pinBar: Boolean = true,
    val musicBar: Boolean = true,
    val soundChime: Boolean = true,
    val notifPreview: Boolean = true,
    val compactMode: Boolean = false,
    val calmMotion: Boolean = false,
    val dataSaver: Boolean = false,
    val blurPersonalCard: Boolean = false
)

data class AppPrefs(
    val serverUrl: String = DEFAULT_SERVER_URL,
    val themeMode: String = "system", // system, light, dark
    val accentHex: String = "#0C76EE",
    val fontKey: String = "jakarta", // jakarta, outfit, mono, serif
    val fontSizeSp: Int = 16,
    val language: String = "uz",
    val wallpaperUri: String = "",
    val hiddenChatIds: Set<String> = emptySet(),
    val pinHash: String = "",
    val pinSalt: String = "",
    val features: FeatureFlags = FeatureFlags(),
    val ghostSeenRaw: String = ""
) {
    val hasPin: Boolean get() = pinHash.isNotEmpty() && pinSalt.isNotEmpty()
    val hasHiddenPin: Boolean get() = hasPin

    companion object {
        const val DEFAULT_SERVER_URL = "https://uchqun-telegram.onrender.com"
    }
}

class UchqunPrefs(private val context: Context) {
    private object Keys {
        val SERVER_URL = stringPreferencesKey("server_url")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_HEX = stringPreferencesKey("accent_hex")
        val FONT_KEY = stringPreferencesKey("font_key")
        val FONT_SIZE_SP = intPreferencesKey("font_size_sp")
        val LANGUAGE = stringPreferencesKey("language")
        val WALLPAPER_URI = stringPreferencesKey("wallpaper_uri")
        val HIDDEN_CHATS = stringSetPreferencesKey("hidden_chats")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val FEAT_EDITED = booleanPreferencesKey("feat_edited")
        val FEAT_DELETED = booleanPreferencesKey("feat_deleted")
        val FEAT_PINBAR = booleanPreferencesKey("feat_pinbar")
        val FEAT_MUSICBAR = booleanPreferencesKey("feat_musicbar")
        val FEAT_SOUND = booleanPreferencesKey("feat_sound")
        val FEAT_PREVIEW = booleanPreferencesKey("feat_preview")
        val FEAT_COMPACT = booleanPreferencesKey("feat_compact")
        val FEAT_CALM = booleanPreferencesKey("feat_calm")
        val FEAT_SAVER = booleanPreferencesKey("feat_saver")
        val FEAT_BLUR_ME = booleanPreferencesKey("feat_blur_me")
        val GHOST_SEEN = stringPreferencesKey("ghost_seen")
    }

    val prefsFlow: Flow<AppPrefs> = context.dataStore.data.map { p ->
        AppPrefs(
            serverUrl = normalizeUrl(p[Keys.SERVER_URL] ?: AppPrefs.DEFAULT_SERVER_URL),
            themeMode = p[Keys.THEME_MODE] ?: "system",
            accentHex = p[Keys.ACCENT_HEX] ?: "#0C76EE",
            fontKey = p[Keys.FONT_KEY] ?: "jakarta",
            fontSizeSp = p[Keys.FONT_SIZE_SP] ?: 16,
            language = p[Keys.LANGUAGE] ?: "uz",
            wallpaperUri = p[Keys.WALLPAPER_URI] ?: "",
            hiddenChatIds = p[Keys.HIDDEN_CHATS] ?: emptySet(),
            pinHash = p[Keys.PIN_HASH] ?: "",
            pinSalt = p[Keys.PIN_SALT] ?: "",
            features = FeatureFlags(
                editedBadge = p[Keys.FEAT_EDITED] ?: true,
                deletedBadge = p[Keys.FEAT_DELETED] ?: true,
                pinBar = p[Keys.FEAT_PINBAR] ?: true,
                musicBar = p[Keys.FEAT_MUSICBAR] ?: true,
                soundChime = p[Keys.FEAT_SOUND] ?: true,
                notifPreview = p[Keys.FEAT_PREVIEW] ?: true,
                compactMode = p[Keys.FEAT_COMPACT] ?: false,
                calmMotion = p[Keys.FEAT_CALM] ?: false,
                dataSaver = p[Keys.FEAT_SAVER] ?: false,
                blurPersonalCard = p[Keys.FEAT_BLUR_ME] ?: false
            ),
            ghostSeenRaw = p[Keys.GHOST_SEEN] ?: ""
        )
    }

    suspend fun snapshot(): AppPrefs = prefsFlow.first()

    suspend fun setServerUrl(url: String) {
        val clean = normalizeUrl(url)
        context.dataStore.edit { it[Keys.SERVER_URL] = clean }
    }

    suspend fun setThemeMode(mode: String) { context.dataStore.edit { it[Keys.THEME_MODE] = mode } }
    suspend fun setAccentHex(hex: String) { context.dataStore.edit { it[Keys.ACCENT_HEX] = hex } }
    suspend fun setFontKey(key: String) { context.dataStore.edit { it[Keys.FONT_KEY] = key } }
    suspend fun setFontSize(sp: Int) { context.dataStore.edit { it[Keys.FONT_SIZE_SP] = sp.coerceIn(13, 22) } }
    suspend fun setLanguage(lang: String) { context.dataStore.edit { it[Keys.LANGUAGE] = lang } }
    suspend fun setWallpaperUri(uri: String) { context.dataStore.edit { it[Keys.WALLPAPER_URI] = uri } }

    suspend fun toggleHiddenChat(chatId: String) {
        context.dataStore.edit { p ->
            val current = p[Keys.HIDDEN_CHATS] ?: emptySet()
            p[Keys.HIDDEN_CHATS] = if (chatId in current) current - chatId else current + chatId
        }
    }

    suspend fun setFeature(key: String, value: Boolean) {
        context.dataStore.edit { p ->
            when (key) {
                "edited" -> p[Keys.FEAT_EDITED] = value
                "deleted" -> p[Keys.FEAT_DELETED] = value
                "pinbar" -> p[Keys.FEAT_PINBAR] = value
                "musicbar" -> p[Keys.FEAT_MUSICBAR] = value
                "sound" -> p[Keys.FEAT_SOUND] = value
                "preview" -> p[Keys.FEAT_PREVIEW] = value
                "compact" -> p[Keys.FEAT_COMPACT] = value
                "calm" -> p[Keys.FEAT_CALM] = value
                "saver" -> p[Keys.FEAT_SAVER] = value
                "hidemine" -> p[Keys.FEAT_BLUR_ME] = value
            }
        }
    }

    suspend fun setPin(pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hash = pbkdf2(pin, salt)
        context.dataStore.edit {
            it[Keys.PIN_SALT] = Base64.encodeToString(salt, Base64.NO_WRAP)
            it[Keys.PIN_HASH] = hash
        }
    }

    suspend fun clearPin() {
        context.dataStore.edit {
            it.remove(Keys.PIN_SALT)
            it.remove(Keys.PIN_HASH)
        }
    }

    suspend fun verifyPin(pin: String): Boolean {
        val prefs = snapshot()
        if (!prefs.hasPin) return true
        val salt = Base64.decode(prefs.pinSalt, Base64.NO_WRAP)
        return pbkdf2(pin, salt) == prefs.pinHash
    }

    suspend fun saveGhostSeen(raw: String) {
        context.dataStore.edit { it[Keys.GHOST_SEEN] = raw }
    }

    private fun pbkdf2(pin: String, salt: ByteArray): String {
        val spec = PBEKeySpec(pin.toCharArray(), salt, 60_000, 256)
        val skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return Base64.encodeToString(skf.generateSecret(spec).encoded, Base64.NO_WRAP)
    }

    companion object {
        fun normalizeUrl(input: String): String {
            var s = input.trim().trimEnd('/')
            if (s.isEmpty()) return AppPrefs.DEFAULT_SERVER_URL
            if (!s.startsWith("https://") && !s.startsWith("http://")) s = "https://$s"
            return s.trimEnd('/')
        }
    }
}
