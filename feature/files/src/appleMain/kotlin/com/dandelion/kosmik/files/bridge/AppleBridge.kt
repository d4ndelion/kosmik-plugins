package com.dandelion.kosmik.files.bridge

import kotlinx.cinterop.*
import kotlin.experimental.ExperimentalNativeApi
import kotlin.native.CName
import platform.posix.free
import platform.posix.strdup

internal val appleSession = BridgeSession()

@OptIn(ExperimentalNativeApi::class, ExperimentalForeignApi::class)
@CName("kosmik_files_take_result")
fun takeAppleResult(): CPointer<ByteVar>? {
    val result = appleSession.takeResult() ?: return null
    return memScoped { strdup(result.cstr.getPointer(this)) }
}

@OptIn(ExperimentalNativeApi::class, ExperimentalForeignApi::class)
@CName("kosmik_files_free")
fun freeAppleResult(pointer: CPointer<ByteVar>?) {
    free(pointer)
}
