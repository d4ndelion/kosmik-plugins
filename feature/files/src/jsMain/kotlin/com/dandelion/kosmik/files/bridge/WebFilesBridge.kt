package com.dandelion.kosmik.files.bridge

import com.dandelion.kosmik.files.di.createWebFilesPlugin
import com.dandelion.kosmik.files.importer.*

/** The webpack bundle registers a small JavaScript API before Unity loads. */
fun main() {
    val session = BridgeSession()
    val bridge: dynamic = js("({})")
    bridge.start = { destination: String, extensions: String, fs: dynamic ->
        session.start(destination, extensions) {
            val plugin = createWebFilesPlugin(fs)
            object : FileImporter {
                override fun importFile(request: ImportRequest, callback: ImportCallback) {
                    try {
                        plugin.importer.importFile(request) { result ->
                            try { plugin.close() } finally { callback.onResult(result) }
                        }
                    } catch (error: Throwable) {
                        plugin.close()
                        throw error
                    }
                }
            }
        }
    }
    bridge.takeResult = { session.takeResult() }
    val global: dynamic = js("globalThis")
    global.KosmikFilesBridge = bridge
}
