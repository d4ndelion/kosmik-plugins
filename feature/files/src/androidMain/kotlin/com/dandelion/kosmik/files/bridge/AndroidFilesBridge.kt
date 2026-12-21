package com.dandelion.kosmik.files.bridge

import android.app.Activity
import com.dandelion.kosmik.files.di.createAndroidFilesPlugin
import com.dandelion.kosmik.files.importer.*

/** Stable JNI entry points used by Unity's AndroidJavaClass. */
object AndroidFilesBridge {
    private val session = BridgeSession()

    @JvmStatic
    fun start(activity: Activity, destination: String, extensions: String): Boolean =
        session.start(destination, extensions) {
            val plugin = createAndroidFilesPlugin(activity)
            object : FileImporter {
                override fun importFile(request: ImportRequest, callback: ImportCallback) {
                    try {
                        plugin.importer.importFile(request) { result ->
                            try { plugin.close() } finally { callback.onResult(result) }
                        }
                    } catch (error: Exception) {
                        plugin.close()
                        throw error
                    }
                }
            }
        }

    @JvmStatic
    fun takeResult(): String? = session.takeResult()
}
