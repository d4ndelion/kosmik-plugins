package com.dandelion.kosmik.files.bridge

import com.dandelion.kosmik.files.importer.*
import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi

/** One operation at a time. Unity polls the result instead of passing native callbacks. */
@OptIn(ExperimentalAtomicApi::class)
internal class BridgeSession {
    private val state = AtomicReference<String?>(null)

    fun start(destination: String, extensions: String, importer: () -> FileImporter): Boolean {
        if (!state.compareAndSet(null, PENDING)) return false
        fun finish(result: ImportResult) {
            if (!state.compareAndSet(PENDING, BridgeResult.encode(result))) return
        }
        try {
            val request = ImportRequest(destination, extensions.split('\n').filter { it.isNotEmpty() })
            importer().importFile(request, ImportCallback(::finish))
        } catch (error: Throwable) {
            finish(ImportResult.Error(error.message ?: "Cannot start file import"))
        }
        return true
    }

    fun takeResult(): String? {
        val result = state.load() ?: return null
        if (result == PENDING) return null
        return if (state.compareAndSet(result, null)) result else null
    }

    private companion object {
        const val PENDING = "pending"
    }
}
