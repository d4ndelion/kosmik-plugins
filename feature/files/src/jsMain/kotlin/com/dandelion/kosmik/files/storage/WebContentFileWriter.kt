package com.dandelion.kosmik.files.storage

import com.dandelion.kosmik.files.importer.*
import com.dandelion.kosmik.files.picker.BrowserFile

/** Writes into Unity's mounted Emscripten FS (persistentDataPath), not a second IndexedDB. */
internal class WebContentFileWriter(private val fs: dynamic) : ContentFileWriter<BrowserFile> {
    override fun write(source: BrowserFile, request: ImportRequest, callback: ImportCallback) {
        val file = source.value
        val name = file.name as String
        require(FileNamePolicy.isSafe(name)) { "Invalid file name" }
        require(FileNamePolicy.isAllowed(name, request.allowedExtensions)) { "File extension is not allowed" }
        require(request.destinationDirectory.startsWith("/") && '\u0000' !in request.destinationDirectory) {
            "Invalid destination directory"
        }
        val directory = request.destinationDirectory.trimEnd('/')
        val path = "$directory/$name"
        file.arrayBuffer().then({ buffer: dynamic ->
            var created = false
            try {
                fs.mkdirTree(directory)
                check(!fs.analyzePath(path).exists as Boolean) { "File already exists: $name" }
                val bytes: dynamic = js("new Uint8Array(buffer)")
                created = true
                fs.writeFile(path, bytes)
                fs.syncfs(false, { error: dynamic ->
                    if (error == null) {
                        callback.onResult(ImportResult.Success(name, (file.size as Double).toLong()))
                    } else {
                        try { fs.unlink(path) } catch (_: Throwable) {}
                        callback.onResult(ImportResult.Error("Cannot persist imported file: $error"))
                    }
                })
            } catch (error: Throwable) {
                if (created) try { fs.unlink(path) } catch (_: Throwable) {}
                callback.onResult(ImportResult.Error(error.message ?: "Cannot write file"))
            }
            null
        }, { error: dynamic ->
            callback.onResult(ImportResult.Error("Cannot read selected file: $error"))
            null
        })
    }
}
