package com.example.core

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object Formatters {
    fun timeShort(unixSec: Long): String {
        if (unixSec <= 0L) return ""
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        return sdf.format(Date(unixSec * 1000L))
    }

    fun dialogTime(unixSec: Long): String {
        if (unixSec <= 0L) return ""
        val msgCal = Calendar.getInstance().apply { timeInMillis = unixSec * 1000L }
        val now = Calendar.getInstance()
        return when {
            msgCal.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                msgCal.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR) ->
                SimpleDateFormat("HH:mm", Locale.getDefault()).format(msgCal.time)
            now.timeInMillis - msgCal.timeInMillis < 6L * 86_400_000L ->
                SimpleDateFormat("EEE", Locale.getDefault()).format(msgCal.time)
            msgCal.get(Calendar.YEAR) == now.get(Calendar.YEAR) ->
                SimpleDateFormat("d MMM", Locale.getDefault()).format(msgCal.time)
            else ->
                SimpleDateFormat("dd.MM.yy", Locale.getDefault()).format(msgCal.time)
        }
    }

    fun dateDivider(unixSec: Long, lang: String = "uz"): String {
        if (unixSec <= 0L) return ""
        val msgCal = Calendar.getInstance().apply { timeInMillis = unixSec * 1000L }
        val now = Calendar.getInstance()
        val sameDay = msgCal.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
            msgCal.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)
        if (sameDay) return when (lang) {
            "ru" -> "Сегодня"
            "en" -> "Today"
            else -> "Bugun"
        }
        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val isYesterday = msgCal.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) &&
            msgCal.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR)
        if (isYesterday) return when (lang) {
            "ru" -> "Вчера"
            "en" -> "Yesterday"
            else -> "Kecha"
        }
        val pattern = if (msgCal.get(Calendar.YEAR) == now.get(Calendar.YEAR)) "d MMMM" else "d MMMM yyyy"
        return SimpleDateFormat(pattern, Locale.getDefault()).format(msgCal.time)
    }

    fun dateTimeFull(unixSec: Long): String {
        if (unixSec <= 0L) return ""
        return SimpleDateFormat("d MMM HH:mm", Locale.getDefault()).format(Date(unixSec * 1000L))
    }

    fun duration(sec: Int): String {
        val safe = sec.coerceAtLeast(0)
        val m = safe / 60
        val s = safe % 60
        return String.format(Locale.US, "%d:%02d", m, s)
    }

    fun durationMs(ms: Long): String = duration((ms / 1000L).toInt())

    fun fileSize(bytes: Long): String {
        if (bytes <= 0L) return ""
        val kb = 1024.0
        val mb = kb * 1024.0
        val gb = mb * 1024.0
        return when {
            bytes >= gb -> String.format(Locale.US, "%.1f GB", bytes / gb)
            bytes >= mb -> String.format(Locale.US, "%.1f MB", bytes / mb)
            bytes >= kb -> String.format(Locale.US, "%.0f KB", bytes / kb)
            else -> "$bytes B"
        }
    }

    fun compactCount(n: Int): String = when {
        n >= 1_000_000 -> String.format(Locale.US, "%.1fM", n / 1_000_000.0)
        n >= 10_000 -> String.format(Locale.US, "%.1fK", n / 1_000.0)
        n >= 1_000 -> String.format(Locale.US, "%.1fK", n / 1_000.0).replace(".0K", "K")
        else -> n.toString()
    }

    fun initials(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return when {
            parts.isEmpty() -> "U"
            parts.size == 1 -> parts[0].take(2).uppercase(Locale.getDefault())
            else -> (parts[0].take(1) + parts[1].take(1)).uppercase(Locale.getDefault())
        }
    }

    fun dayKey(unixSec: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = unixSec * 1000L }
        return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
    }

    fun colorIndex(seed: String, size: Int): Int {
        if (size <= 0) return 0
        return abs(seed.hashCode()) % size
    }
}
