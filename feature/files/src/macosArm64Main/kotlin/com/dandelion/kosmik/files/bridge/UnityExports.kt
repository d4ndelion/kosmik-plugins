package com.dandelion.kosmik.files.bridge

import com.dandelion.kosmik.files.di.createMacOSFilesPlugin
import kotlinx.cinterop.*
import kotlin.experimental.ExperimentalNativeApi
import kotlin.native.CName

private val plugin by lazy { createMacOSFilesPlugin() }

@OptIn(ExperimentalNativeApi::class, ExperimentalForeignApi::class)
@CName("kosmik_files_import")
fun importAppleFile(destination: CPointer<ByteVar>?, extensions: CPointer<ByteVar>?): Int {
    val path = destination?.toKString() ?: return 0
    return if (appleSession.start(path, extensions?.toKString().orEmpty()) { plugin.importer }) 1 else 0
}
