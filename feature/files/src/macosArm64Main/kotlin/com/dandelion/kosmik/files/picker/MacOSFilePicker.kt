package com.dandelion.kosmik.files.picker

import com.dandelion.kosmik.files.storage.FileNamePolicy
import platform.AppKit.NSModalResponseCancel
import platform.AppKit.NSModalResponseOK
import platform.AppKit.NSOpenPanel
import platform.Foundation.NSURL
import platform.UniformTypeIdentifiers.UTType

/** Called on the AppKit main thread. */
internal class MacOSFilePicker : FilePicker<NSURL> {
    override fun pick(
        allowedExtensions: List<String>,
        callback: (Result<NSURL?>) -> Unit
    ) {
        val panel = NSOpenPanel.openPanel()
        panel.canChooseFiles = true
        panel.canChooseDirectories = false
        panel.allowsMultipleSelection = false
        panel.resolvesAliases = true

        val extensions = FileNamePolicy.normalizeExtensions(allowedExtensions)
        if (allowedExtensions.isNotEmpty()) {
            val types = extensions.mapNotNull { UTType.typeWithFilenameExtension(it) }
            if (types.isEmpty()) {
                callback(Result.failure(IllegalArgumentException("No supported file extensions")))
                return
            }
            panel.allowedContentTypes = types
        }

        panel.beginWithCompletionHandler { response ->
            val result = when (response) {
                NSModalResponseOK -> {
                    val url = panel.URLs.singleOrNull() as? NSURL
                    if (url == null) Result.failure(IllegalStateException("No file selected"))
                    else Result.success(url)
                }
                NSModalResponseCancel -> Result.success(null)
                else -> Result.failure(IllegalStateException("Unexpected picker response: $response"))
            }
            callback(result)
        }
    }
}
