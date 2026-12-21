package com.dandelion.kosmik.files.bridge

import com.dandelion.kosmik.files.importer.ImportResult

internal object BridgeResult {
    fun encode(result: ImportResult): String = when (result) {
        is ImportResult.Success ->
            """{"status":0,"fileName":${quote(result.fileName)},"size":${result.size}}"""
        ImportResult.Cancelled -> """{"status":1}"""
        is ImportResult.Error -> """{"status":2,"message":${quote(result.message)}}"""
    }

    private fun quote(value: String): String = buildString {
        append('"')
        value.forEach { char ->
            when (char) {
                '"' -> append("\\\"")
                '\\' -> append("\\\\")
                '\b' -> append("\\b")
                '\u000c' -> append("\\f")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> if (char.code < 32) {
                    append("\\u")
                    append(char.code.toString(16).padStart(4, '0'))
                } else append(char)
            }
        }
        append('"')
    }
}
