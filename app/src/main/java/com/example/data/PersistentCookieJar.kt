package com.example.data

import android.content.Context
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl

/**
 * Persists Uchqun's HttpOnly `sid` and `tok` cookies across app restarts so users stay logged in.
 */
class PersistentCookieJar(context: Context) : CookieJar {
    private val prefs = context.getSharedPreferences("uchqun_cookies", Context.MODE_PRIVATE)
    private val lock = Any()

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        synchronized(lock) {
            val host = url.host
            val existing = loadForHost(host).associateBy { it.name }.toMutableMap()
            for (c in cookies) {
                if (c.expiresAt <= System.currentTimeMillis()) {
                    existing.remove(c.name)
                } else {
                    existing[c.name] = c
                }
            }
            val encoded = existing.values.joinToString("\n") {
                "${it.name}\t${it.value}\t${it.expiresAt}\t${it.domain}\t${it.path}\t${it.secure}\t${it.httpOnly}"
            }
            prefs.edit().putString(host, encoded).apply()
        }
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        synchronized(lock) {
            val now = System.currentTimeMillis()
            val list = loadForHost(url.host)
            val valid = list.filter { it.expiresAt > now }
            if (valid.size != list.size) {
                val encoded = valid.joinToString("\n") {
                    "${it.name}\t${it.value}\t${it.expiresAt}\t${it.domain}\t${it.path}\t${it.secure}\t${it.httpOnly}"
                }
                prefs.edit().putString(url.host, encoded).apply()
            }
            return valid
        }
    }

    fun clearAll() {
        synchronized(lock) {
            prefs.edit().clear().apply()
        }
    }

    private fun loadForHost(host: String): List<Cookie> {
        val raw = prefs.getString(host, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.lineSequence().mapNotNull { line ->
            val parts = line.split('\t')
            if (parts.size < 7) return@mapNotNull null
            try {
                Cookie.Builder()
                    .name(parts[0])
                    .value(parts[1])
                    .expiresAt(parts[2].toLong())
                    .domain(parts[3])
                    .path(parts[4])
                    .apply {
                        if (parts[5].toBoolean()) secure()
                        if (parts[6].toBoolean()) httpOnly()
                    }
                    .build()
            } catch (_: Exception) {
                null
            }
        }.toList()
    }
}
