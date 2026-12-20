package com.dandelion.kosmik.files.di

import com.dandelion.kosmik.files.importer.FileImporter
import com.dandelion.kosmik.files.importer.MacOSFileImporter
import com.dandelion.kosmik.files.picker.FilePicker
import com.dandelion.kosmik.files.picker.MacOSFilePicker
import com.dandelion.kosmik.files.storage.ContentFileWriter
import com.dandelion.kosmik.files.storage.MacOSContentFileWriter
import org.koin.dsl.module
import platform.Foundation.NSURL

internal val macOSFilesModule = module {
    single<FilePicker<NSURL>> { MacOSFilePicker() }
    single<ContentFileWriter<NSURL>> { MacOSContentFileWriter() }
    single<FileImporter> { MacOSFileImporter(get(), get()) }
}

internal fun createMacOSFilesPlugin(): FilesPlugin = FilesPlugin(macOSFilesModule)
