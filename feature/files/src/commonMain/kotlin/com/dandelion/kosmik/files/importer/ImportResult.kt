package com.dandelion.kosmik.files.importer

sealed interface ImportResult {
    data class Success(
        val fileName: String,
        val size: Long
    ) : ImportResult

    data object Cancelled : ImportResult

    data class Error(
        val message: String
    ) : ImportResult
}
