package com.dandelion.kosmik.files.di

import com.dandelion.kosmik.files.importer.FileImporter
import org.koin.core.module.Module
import org.koin.dsl.koinApplication

internal class FilesPlugin(platformModule: Module) {
    private val container = koinApplication {
        modules(platformModule)
    }

    val importer: FileImporter = container.koin.get()

    fun close() {
        container.close()
    }
}
