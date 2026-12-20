package com.dandelion.kosmik.files.importer

interface FileImporter {
    fun importFile(request: ImportRequest, callback: ImportCallback)
}
