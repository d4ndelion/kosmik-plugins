package com.dandelion.kosmik.files.storage

import android.content.ContentResolver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import android.system.Os
import com.dandelion.kosmik.files.importer.*
import java.io.File

internal class AndroidContentFileWriter(private val resolver: ContentResolver) : ContentFileWriter<Uri> {
    private val main = Handler(Looper.getMainLooper())

    override fun write(source: Uri, request: ImportRequest, callback: ImportCallback) {
        Thread({
            val result = copy(source, request)
            main.post { callback.onResult(result) }
        }, "KosmikFilesImport").start()
    }

    private fun copy(uri: Uri, request: ImportRequest): ImportResult {
        var temporary: File? = null
        return try {
            val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { if (it.moveToFirst()) it.getString(0) else null }
                ?: error("Selected document has no name")
            require(FileNamePolicy.isSafe(name)) { "Invalid file name" }
            require(FileNamePolicy.isAllowed(name, request.allowedExtensions)) { "File extension is not allowed" }
            val directory = File(request.destinationDirectory)
            require(directory.isAbsolute && '\u0000' !in request.destinationDirectory) { "Invalid destination" }
            check(directory.isDirectory || directory.mkdirs()) { "Cannot create content directory" }
            val destination = File(directory, name)
            check(!destination.exists()) { "File already exists: $name" }
            val staging = File.createTempFile(".kosmik-import-", ".tmp", directory)
            temporary = staging
            val size = resolver.openInputStream(uri)?.use { input ->
                staging.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Cannot open selected document")
            // Unity persistentDataPath may be on emulated external storage (no hard links).
            // Reserve the name without overwriting existing content, then rename on the same volume.
            check(destination.createNewFile()) { "File already exists: $name" }
            try {
                Os.rename(staging.absolutePath, destination.absolutePath)
            } catch (error: Exception) {
                destination.delete()
                throw error
            }
            ImportResult.Success(name, size)
        } catch (error: Exception) {
            ImportResult.Error(error.message ?: "File import failed")
        } finally {
            temporary?.delete()
        }
    }
}
