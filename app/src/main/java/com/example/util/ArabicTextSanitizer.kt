package com.example.util

object ArabicTextSanitizer {
    /**
     * Sanitizes Arabic or HTML text for clean rendering.
     */
    fun sanitize(text: String): String {
        if (text.isEmpty()) return text
        return text
            .replace("\r\n", "\n")
            .trim()
    }
}
