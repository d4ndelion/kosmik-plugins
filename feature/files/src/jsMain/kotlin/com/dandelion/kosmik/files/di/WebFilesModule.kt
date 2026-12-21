package com.dandelion.kosmik.files.di

import com.dandelion.kosmik.files.importer.*
import com.dandelion.kosmik.files.picker.*
import com.dandelion.kosmik.files.storage.*
import org.koin.dsl.module

internal fun createWebFilesPlugin(fs: dynamic) = FilesPlugin(module {
    single<FilePicker<BrowserFile>> { WebFilePicker() }
    single<ContentFileWriter<BrowserFile>> { WebContentFileWriter(fs) }
    single<FileImporter> { DefaultFileImporter<BrowserFile>(get(), get()) { it() } }
})
