package com.example.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateFormatterUtil {
    private val arabicLocale = Locale("ar")

    private val isoPatterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss",
        "yyyy-MM-dd",
    )

    fun formatArabicDateTime(rawIso: String?): String {
        val value = rawIso?.trim().orEmpty()
        if (value.isBlank()) return ""
        val parsed = parseIsoDate(value) ?: return value
        val hasTime = value.contains('T')
        val outPattern = if (hasTime) "EEEE d MMMM • h:mm a" else "EEEE d MMMM yyyy"
        return SimpleDateFormat(outPattern, arabicLocale).format(parsed)
    }

    private fun parseIsoDate(value: String): Date? {
        val normalized = if (value.endsWith("Z")) {
            value.removeSuffix("Z") + "+00:00"
        } else {
            value
        }
        for (pattern in isoPatterns) {
            val parser = SimpleDateFormat(pattern, Locale.US).apply {
                if (!pattern.contains("XXX")) {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
            }
            val parsed = runCatching { parser.parse(normalized) }.getOrNull()
            if (parsed != null) return parsed
        }
        return null
    }
}
