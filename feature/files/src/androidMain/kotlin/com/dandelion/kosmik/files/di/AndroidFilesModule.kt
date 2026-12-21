package com.dandelion.kosmik.files.di

import android.app.Activity
import android.net.Uri
import com.dandelion.kosmik.files.importer.*
import com.dandelion.kosmik.files.picker.*
import com.dandelion.kosmik.files.storage.*
import org.koin.dsl.module

internal fun createAndroidFilesPlugin(activity: Activity) = FilesPlugin(module {
    single<FilePicker<Uri>> { AndroidFilePicker(activity) }
    single<ContentFileWriter<Uri>> { AndroidContentFileWriter(activity.applicationContext.contentResolver) }
    single<FileImporter> {
        DefaultFileImporter<Uri>(get(), get()) { block -> activity.runOnUiThread { block() } }
    }
})
