package com.dandelion.kosmik.files.storage

import com.dandelion.kosmik.files.importer.ImportCallback
import com.dandelion.kosmik.files.importer.ImportRequest

internal interface ContentFileWriter<Source> {
    fun write(source: Source, request: ImportRequest, callback: ImportCallback)
}
