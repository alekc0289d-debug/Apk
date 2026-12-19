package com.example.core

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.media.MediaRecorder
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

data class AudioTrackItem(
    val url: String,
    val title: String,
    val artist: String = "",
    val durationSec: Int = 0,
    val isVoice: Boolean = false
)

data class PlayerState(
    val queue: List<AudioTrackItem> = emptyList(),
    val index: Int = 0,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val error: String? = null
) {
    val current: AudioTrackItem? get() = queue.getOrNull(index)
}

/**
 * Global audio/music/voice player fetching authenticated streams through OkHttp CookieJar
 * to a private cache file so MediaPlayer always plays smoothly with full seeking support.
 */
class UchqunAudioPlayer(
    private val context: Context,
    private val okHttpClientProvider: () -> OkHttpClient
) {
    private val scope = CoroutineScope(Dispatchers.Main)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var fetchJob: Job? = null

    private val _state = MutableStateFlow(PlayerState())
    val state: StateFlow<PlayerState> = _state.asStateFlow()

    fun playQueue(items: List<AudioTrackItem>, startIndex: Int) {
        if (items.isEmpty()) return
        val safeIdx = startIndex.coerceIn(0, items.lastIndex)
        _state.value = PlayerState(
            queue = items,
            index = safeIdx,
            isPlaying = false,
            isBuffering = true
        )
        loadAndStart(items[safeIdx])
    }

    fun playSingle(item: AudioTrackItem) {
        val current = _state.value.current
        if (current?.url == item.url) {
            toggle()
            return
        }
        playQueue(listOf(item), 0)
    }

    private fun loadAndStart(item: AudioTrackItem) {
        fetchJob?.cancel()
        progressJob?.cancel()
        releasePlayer()

        fetchJob = scope.launch(Dispatchers.IO) {
            try {
                val safeName = "audio_" + item.url.hashCode().toUInt().toString(16) + ".tmp"
                val cacheFile = File(context.cacheDir, safeName)
                if (!cacheFile.exists() || cacheFile.length() == 0L) {
                    val req = Request.Builder().url(item.url).build()
                    okHttpClientProvider().newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                        resp.body?.byteStream()?.use { input ->
                            FileOutputStream(cacheFile).use { out -> input.copyTo(out) }
                        } ?: throw IllegalStateException("Empty body")
                    }
                }
                launch(Dispatchers.Main) {
                    try {
                        val mp = MediaPlayer().apply {
                            setAudioAttributes(
                                AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_MEDIA)
                                    .setContentType(if (item.isVoice) AudioAttributes.CONTENT_TYPE_SPEECH else AudioAttributes.CONTENT_TYPE_MUSIC)
                                    .build()
                            )
                            setDataSource(cacheFile.absolutePath)
                            setOnPreparedListener { player ->
                                player.start()
                                _state.value = _state.value.copy(
                                    isBuffering = false,
                                    isPlaying = true,
                                    durationMs = player.duration.toLong().coerceAtLeast(item.durationSec * 1000L),
                                    error = null
                                )
                                startTicker()
                            }
                            setOnCompletionListener {
                                val st = _state.value
                                if (st.index < st.queue.lastIndex && !item.isVoice) {
                                    next()
                                } else {
                                    _state.value = st.copy(isPlaying = false, positionMs = 0L)
                                    seekTo(0)
                                }
                            }
                            setOnErrorListener { _, _, _ ->
                                _state.value = _state.value.copy(isBuffering = false, isPlaying = false, error = "Audio ochilmadi")
                                true
                            }
                            prepareAsync()
                        }
                        mediaPlayer = mp
                    } catch (e: Exception) {
                        _state.value = _state.value.copy(isBuffering = false, isPlaying = false, error = e.message)
                    }
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    _state.value = _state.value.copy(isBuffering = false, isPlaying = false, error = e.message ?: "Yuklanmadi")
                }
            }
        }
    }

    fun toggle() {
        val mp = mediaPlayer ?: run {
            _state.value.current?.let { loadAndStart(it) }
            return
        }
        try {
            if (mp.isPlaying) {
                mp.pause()
                _state.value = _state.value.copy(isPlaying = false)
            } else {
                mp.start()
                _state.value = _state.value.copy(isPlaying = true)
                startTicker()
            }
        } catch (_: Exception) {}
    }

    fun seekTo(ms: Long) {
        try {
            val clamped = ms.coerceIn(0L, (_state.value.durationMs).coerceAtLeast(0L))
            mediaPlayer?.seekTo(clamped.toInt())
            _state.value = _state.value.copy(positionMs = clamped)
        } catch (_: Exception) {}
    }

    fun skipBy(deltaMs: Long) {
        seekTo(_state.value.positionMs + deltaMs)
    }

    fun next() {
        val st = _state.value
        if (st.queue.isEmpty()) return
        val idx = (st.index + 1) % st.queue.size
        _state.value = st.copy(index = idx, positionMs = 0L, isBuffering = true)
        loadAndStart(st.queue[idx])
    }

    fun prev() {
        val st = _state.value
        if (st.queue.isEmpty()) return
        val idx = (st.index - 1 + st.queue.size) % st.queue.size
        _state.value = st.copy(index = idx, positionMs = 0L, isBuffering = true)
        loadAndStart(st.queue[idx])
    }

    fun stop() {
        fetchJob?.cancel()
        progressJob?.cancel()
        releasePlayer()
        _state.value = PlayerState()
    }

    private fun startTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null) {
                    try {
                        if (mp.isPlaying) {
                            _state.value = _state.value.copy(positionMs = mp.currentPosition.toLong())
                        }
                    } catch (_: Exception) {}
                }
                delay(200)
            }
        }
    }

    private fun releasePlayer() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {}
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {}
        mediaPlayer = null
    }

    fun playChime() {
        try {
            val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 40)
            tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 120)
        } catch (_: Exception) {}
    }

    fun release() {
        stop()
    }
}

/**
 * Native MediaRecorder wrapper for Telegram-style hold-to-record voice notes.
 */
class VoiceRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startTimeMs: Long = 0L

    fun start(): Boolean {
        return try {
            val f = File(context.cacheDir, "voice_${System.currentTimeMillis()}.m4a")
            outputFile = f
            val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            r.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(64000)
                setAudioSamplingRate(44100)
                setOutputFile(f.absolutePath)
                prepare()
                start()
            }
            recorder = r
            startTimeMs = System.currentTimeMillis()
            true
        } catch (_: Exception) {
            cancel()
            false
        }
    }

    fun amplitude(): Float {
        return try {
            val max = recorder?.maxAmplitude ?: 0
            (max / 32767f).coerceIn(0f, 1f)
        } catch (_: Exception) {
            0f
        }
    }

    fun stop(): Pair<File, Int>? {
        val f = outputFile ?: return null
        val durationSec = ((System.currentTimeMillis() - startTimeMs) / 1000L).toInt()
        try {
            recorder?.stop()
        } catch (_: Exception) {
            f.delete()
            return null
        } finally {
            try { recorder?.release() } catch (_: Exception) {}
            recorder = null
            outputFile = null
        }
        return if (f.exists() && f.length() > 100 && (System.currentTimeMillis() - startTimeMs) >= 650) {
            f to durationSec.coerceAtLeast(1)
        } else {
            f.delete()
            null
        }
    }

    fun cancel() {
        try { recorder?.stop() } catch (_: Exception) {}
        try { recorder?.release() } catch (_: Exception) {}
        recorder = null
        outputFile?.delete()
        outputFile = null
    }
}
