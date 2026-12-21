package com.dandelion.kosmik.files.di

import com.dandelion.kosmik.files.bridge.dispatchAppleMain
import com.dandelion.kosmik.files.importer.DefaultFileImporter
import com.dandelion.kosmik.files.importer.FileImporter
import com.dandelion.kosmik.files.picker.FilePicker
import com.dandelion.kosmik.files.picker.IosFilePicker
import com.dandelion.kosmik.files.storage.AppleContentFileWriter
import com.dandelion.kosmik.files.storage.ContentFileWriter
import org.koin.dsl.module
import platform.Foundation.NSURL

internal fun createIosFilesPlugin() = FilesPlugin(module {
    single<FilePicker<NSURL>> { IosFilePicker() }
    single<ContentFileWriter<NSURL>> { AppleContentFileWriter() }
    single<FileImporter> { DefaultFileImporter<NSURL>(get(), get(), ::dispatchAppleMain) }
})
