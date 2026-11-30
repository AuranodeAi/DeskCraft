package com.example.security

import java.net.URI

/**
 * Input validation and sanitization utility to prevent injection, malformed payloads,
 * oversized inputs, and unsafe external API responses.
 */
object InputSanitizer {

    const val MAX_TITLE_LENGTH = 120
    const val MAX_NOTES_LENGTH = 500
    const val MAX_SHORT_FIELD_LENGTH = 64
    const val MAX_BACKUP_FILE_BYTES = 5 * 1024 * 1024 // 5 MB safety cap

    private val HTML_SCRIPT_REGEX = Regex("<[^>]*>", RegexOption.IGNORE_CASE)
    private val CONTROL_CHARS_REGEX = Regex("[\\p{Cntrl}&&[^\n\t]]")
    private val DATE_ISO_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")
    private val TIME_HHMM_REGEX = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")
    private val PNR_REGEX = Regex("^\\d{10}$")

    /**
     * Strips control characters, null bytes, and HTML/script tags, then trims and bounds length.
     */
    fun sanitizeText(input: String?, maxLength: Int = MAX_TITLE_LENGTH): String {
        if (input.isNullOrEmpty()) return ""
        val cleaned = input
            .replace("\u0000", "")
            .replace(CONTROL_CHARS_REGEX, "")
            .replace(HTML_SCRIPT_REGEX, "")
            .trim()
        return if (cleaned.length > maxLength) cleaned.take(maxLength) else cleaned
    }

    fun sanitizeNotes(input: String?): String = sanitizeText(input, MAX_NOTES_LENGTH)

    fun sanitizeAmount(value: Double): Double {
        if (!value.isFinite() || value < 0.0) return 0.0
        return value.coerceAtMost(1_000_000_000_000.0)
    }

    fun isValidPnr(pnr: String): Boolean = PNR_REGEX.matches(pnr.trim())

    fun sanitizeDateIso(date: String?, fallback: String): String {
        val trimmed = date?.trim().orEmpty()
        return if (DATE_ISO_REGEX.matches(trimmed)) trimmed else fallback
    }

    fun sanitizeTime(time: String?, fallback: String = "18:00"): String {
        val trimmed = time?.trim().orEmpty()
        return if (TIME_HHMM_REGEX.matches(trimmed)) trimmed else fallback
    }

    /**
     * Verifies an outbound URL strictly uses HTTPS and matches an explicit host allowlist.
     */
    fun isAllowedHttpsUrl(url: String, allowedHosts: Set<String>): Boolean {
        return try {
            val uri = URI(url)
            val scheme = uri.scheme?.lowercase() ?: return false
            val host = uri.host?.lowercase() ?: return false
            scheme == "https" && allowedHosts.any { allowed ->
                host == allowed || host.endsWith(".$allowed")
            }
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Extracts digits or converts simple spoken number words (e.g., "one two three") into digits
     * to improve voice input usability on numeric fields like PNR and amounts.
     */
    fun extractDigitsFromVoice(spoken: String): String {
        val wordToDigit = mapOf(
            "zero" to "0", "oh" to "0",
            "one" to "1", "won" to "1",
            "two" to "2", "to" to "2", "too" to "2",
            "three" to "3",
            "four" to "4", "for" to "4",
            "five" to "5",
            "six" to "6",
            "seven" to "7",
            "eight" to "8", "ate" to "8",
            "nine" to "9"
        )
        val tokens = spoken.lowercase().split(Regex("[\\s,-]+"))
        val sb = StringBuilder()
        for (token in tokens) {
            val mapped = wordToDigit[token]
            if (mapped != null) {
                sb.append(mapped)
            } else {
                token.filter { it.isDigit() || it == '.' }.forEach { sb.append(it) }
            }
        }
        return sb.toString()
    }
}
