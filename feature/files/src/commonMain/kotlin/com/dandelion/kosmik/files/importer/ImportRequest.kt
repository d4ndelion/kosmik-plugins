package com.dandelion.kosmik.files.importer

data class ImportRequest(
    val destinationDirectory: String,
    val allowedExtensions: List<String> = emptyList()
)
