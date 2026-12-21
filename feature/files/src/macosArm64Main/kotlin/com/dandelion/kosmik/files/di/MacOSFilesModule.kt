package com.dandelion.kosmik.files.di

import com.dandelion.kosmik.files.importer.FileImporter
import com.dandelion.kosmik.files.importer.DefaultFileImporter
import com.dandelion.kosmik.files.picker.FilePicker
import com.dandelion.kosmik.files.picker.MacOSFilePicker
import com.dandelion.kosmik.files.storage.ContentFileWriter
import com.dandelion.kosmik.files.storage.AppleContentFileWriter
import org.koin.dsl.module
import platform.Foundation.NSURL
import com.dandelion.kosmik.files.bridge.dispatchAppleMain

internal val macOSFilesModule = module {
    single<FilePicker<NSURL>> { MacOSFilePicker() }
    single<ContentFileWriter<NSURL>> { AppleContentFileWriter() }
    single<FileImporter> { DefaultFileImporter<NSURL>(get(), get(), ::dispatchAppleMain) }
}

internal fun createMacOSFilesPlugin(): FilesPlugin = FilesPlugin(macOSFilesModule)
