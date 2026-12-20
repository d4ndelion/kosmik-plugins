package com.dandelion.kosmik.files.storage

internal object FileNamePolicy {
    fun isSafe(name: String): Boolean =
        name.isNotBlank() && name != "." && name != ".." &&
            name.none { it == '/' || it == '\\' || it == '\u0000' }

    fun normalizeExtensions(extensions: List<String>): List<String> =
        extensions.map { it.trim().removePrefix(".").lowercase() }
            .filter { it.isNotEmpty() }
            .distinct()

    fun isAllowed(name: String, extensions: List<String>): Boolean {
        if (extensions.isEmpty()) return true
        val extension = name.substringAfterLast('.', "").lowercase()
        return extension.isNotEmpty() && extension in normalizeExtensions(extensions)
    }
}
