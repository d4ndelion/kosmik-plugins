package com.dandelion.kosmik.files.bridge

import kotlinx.cinterop.ExperimentalForeignApi
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

@OptIn(ExperimentalForeignApi::class)
internal fun dispatchAppleMain(block: () -> Unit) {
    dispatch_async(dispatch_get_main_queue()) { block() }
}
