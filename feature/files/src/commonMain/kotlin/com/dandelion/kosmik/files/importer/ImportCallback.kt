package com.dandelion.kosmik.files.importer

fun interface ImportCallback {
    fun onResult(result: ImportResult)
}
