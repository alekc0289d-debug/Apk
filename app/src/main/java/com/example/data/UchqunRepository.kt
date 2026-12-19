package com.example.data

import android.content.Context
import android.net.Uri
import coil.ImageLoader
import com.example.core.AppPrefs
import com.example.core.UchqunPrefs
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit

class UchqunApiException(val code: String, val httpCode: Int = 400) : Exception(code)

sealed class SseEvent {
    data object Connected : SseEvent()
    data class Disconnected(val reason: String) : SseEvent()
    data class Incoming(val chatId: String, val preview: String) : SseEvent()
    data class ChatChanged(val chatId: String) : SseEvent()
}

class UchqunRepository(private val context: Context) {
    val cookieJar = PersistentCookieJar(context)
    val moshi: Moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val errorAdapter = moshi.adapter(ErrorResponse::class.java)
    private val incomingAdapter = moshi.adapter(IncomingEvent::class.java)

    @Volatile
    var baseUrl: String = AppPrefs.DEFAULT_SERVER_URL
        private set

    val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .cookieJar(cookieJar)
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val sseClient: OkHttpClient = okHttpClient.newBuilder()
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()

    val imageLoader: ImageLoader = ImageLoader.Builder(context)
        .okHttpClient(okHttpClient)
        .crossfade(true)
        .build()

    @Volatile
    private var apiInstance: UchqunApi = buildApi(baseUrl)

    val api: UchqunApi get() = apiInstance

    fun updateBaseUrl(newUrl: String) {
        val normalized = UchqunPrefs.normalizeUrl(newUrl)
        if (normalized != baseUrl) {
            baseUrl = normalized
            apiInstance = buildApi(normalized)
        }
    }

    private fun buildApi(url: String): UchqunApi {
        val retrofit = Retrofit.Builder()
            .baseUrl("$url/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
        return retrofit.create(UchqunApi::class.java)
    }

    fun photoUrl(id: String, big: Boolean = false): String =
        "$baseUrl/api/photo/$id" + if (big) "?big=1" else ""

    fun thumbUrl(chatId: String, msgId: Long): String =
        "$baseUrl/api/thumb/$chatId/$msgId"

    fun mediaUrl(chatId: String, msgId: Long): String =
        "$baseUrl/api/media/$chatId/$msgId"

    fun fileUrl(chatId: String, msgId: Long): String =
        "$baseUrl/api/file/$chatId/$msgId"

    fun stickerUrl(docId: String): String =
        "$baseUrl/api/sticker/$docId"

    fun storyUrl(peerId: String, storyId: Long): String =
        "$baseUrl/api/story/$peerId/$storyId"

    suspend fun <T> call(block: suspend UchqunApi.() -> T): T {
        return try {
            withContext(Dispatchers.IO) { apiInstance.block() }
        } catch (e: HttpException) {
            val body = e.response()?.errorBody()?.string().orEmpty()
            val code = try {
                errorAdapter.fromJson(body)?.error
            } catch (_: Exception) {
                null
            } ?: if (e.code() == 401) "LOGIN_REQUIRED" else "HTTP_${e.code()}"
            throw UchqunApiException(code, e.code())
        } catch (e: Exception) {
            throw UchqunApiException(e.message ?: "NETWORK_ERROR", 0)
        }
    }

    /**
     * Streams real-time Server-Sent Events from /api/events with auto-reconnect.
     */
    fun eventStream(): Flow<SseEvent> = flow {
        var backoff = 1500L
        while (true) {
            val req = Request.Builder()
                .url("$baseUrl/api/events")
                .header("Accept", "text/event-stream")
                .build()
            try {
                sseClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        emit(SseEvent.Disconnected("HTTP ${resp.code}"))
                    } else {
                        backoff = 1500L
                        emit(SseEvent.Connected)
                        val reader = BufferedReader(InputStreamReader(resp.body!!.byteStream()))
                        var eventType = ""
                        while (true) {
                            val line = reader.readLine() ?: break
                            when {
                                line.startsWith("event:") -> eventType = line.removePrefix("event:").trim()
                                line.startsWith("data:") -> {
                                    val data = line.removePrefix("data:").trim()
                                    if (eventType == "in") {
                                        val parsed = try { incomingAdapter.fromJson(data) } catch (_: Exception) { null }
                                        if (parsed != null) emit(SseEvent.Incoming(parsed.id, parsed.text))
                                    } else if (data.isNotEmpty()) {
                                        emit(SseEvent.ChatChanged(data))
                                    }
                                    eventType = ""
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                emit(SseEvent.Disconnected(e.message ?: "offline"))
            }
            delay(backoff)
            backoff = (backoff * 2).coerceAtMost(15000L)
        }
    }.flowOn(Dispatchers.IO)

    /**
     * Chunked upload up to 2 GB matching server.js `/api/up/` endpoints.
     */
    suspend fun uploadBigFile(
        chatId: String,
        file: File,
        displayName: String,
        mime: String = "",
        voiceSec: Int? = null,
        force: Boolean = false,
        caption: String = "",
        onProgress: (UploadState) -> Unit,
        isCancelled: () -> Boolean
    ) = withContext(Dispatchers.IO) {
        val size = file.length()
        val start = call {
            chunkStart(chatId, ChunkStartRequest(displayName, size, mime, voiceSec, force, caption))
        }
        val uid = start.uid
        val chunkSize = start.chunk
        val totalParts = ((size + chunkSize - 1) / chunkSize).toInt()
        try {
            file.inputStream().use { input ->
                val buffer = ByteArray(chunkSize)
                for (part in 0 until totalParts) {
                    if (isCancelled()) {
                        runCatching { call { chunkCancel(uid) } }
                        return@withContext
                    }
                    var read = 0
                    while (read < chunkSize) {
                        val n = input.read(buffer, read, chunkSize - read)
                        if (n <= 0) break
                        read += n
                    }
                    val payload = buffer.copyOf(read).toRequestBody("application/octet-stream".toMediaType())
                    call { chunkPut(uid, part, payload) }
                    val pct = (((part + 1).toFloat() / totalParts) * 50f).toInt()
                    onProgress(UploadState(displayName, pct, false, uid))
                }
            }
            call { chunkDone(uid) }
            while (true) {
                if (isCancelled()) {
                    runCatching { call { chunkCancel(uid) } }
                    return@withContext
                }
                delay(1200)
                val st = call { chunkStatus(uid) }
                onProgress(UploadState(displayName, st.pct.coerceAtLeast(50), true, uid))
                if (st.state == "done") break
                if (st.state == "error") throw UchqunApiException(st.error.ifBlank { "UPLOAD_FAILED" })
            }
        } catch (e: Exception) {
            runCatching { call { chunkCancel(uid) } }
            throw e
        }
    }

    suspend fun copyUriToTempFile(uri: Uri, fallbackName: String): File = withContext(Dispatchers.IO) {
        val file = File(context.cacheDir, "up_${System.currentTimeMillis()}_$fallbackName")
        context.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { out -> input.copyTo(out) }
        }
        file
    }

    suspend fun downloadFileBytes(url: String): Pair<ByteArray, String> = withContext(Dispatchers.IO) {
        val req = Request.Builder().url(url).build()
        okHttpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) throw UchqunApiException("HTTP_${resp.code}", resp.code)
            val bytes = resp.body?.bytes() ?: ByteArray(0)
            val ct = resp.header("Content-Type") ?: "application/octet-stream"
            bytes to ct
        }
    }
}
