package com.dandelion.kosmik.files.storage

import com.dandelion.kosmik.files.importer.ImportCallback
import com.dandelion.kosmik.files.importer.ImportRequest
import com.dandelion.kosmik.files.importer.ImportResult
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCObjectVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import platform.Foundation.NSError
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileSize
import platform.Foundation.NSFileType
import platform.Foundation.NSFileTypeRegular
import platform.Foundation.NSNumber
import platform.Foundation.NSURL
import platform.Foundation.NSUUID
import platform.darwin.DISPATCH_QUEUE_PRIORITY_DEFAULT
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_global_queue
import platform.darwin.dispatch_get_main_queue

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
internal class AppleContentFileWriter : ContentFileWriter<NSURL> {
    override fun write(source: NSURL, request: ImportRequest, callback: ImportCallback) {
        dispatch_async(dispatch_get_global_queue(DISPATCH_QUEUE_PRIORITY_DEFAULT.toLong(), 0u)) {
            val result = copyFile(source, request)
            dispatch_async(dispatch_get_main_queue()) {
                callback.onResult(result)
            }
        }
    }

    internal fun copyFile(source: NSURL, request: ImportRequest): ImportResult {
        val manager = NSFileManager.defaultManager
        val scopedAccess = source.startAccessingSecurityScopedResource()
        var temporaryDirectory: String? = null

        return try {
            val sourcePath = source.path ?: error("Selected file has no local path")
            val name = source.lastPathComponent ?: error("Selected file has no name")
            require(source.isFileURL()) { "Selected URL is not a local file" }
            require(FileNamePolicy.isSafe(name)) { "Invalid file name" }
            require(FileNamePolicy.isAllowed(name, request.allowedExtensions)) {
                "File extension is not allowed"
            }
            require(request.destinationDirectory.startsWith("/") &&
                '\u0000' !in request.destinationDirectory) { "Invalid destination directory" }

            val sourceAttributes = manager.attributesOfItemAtPath(sourcePath, null)
            require(sourceAttributes?.get(NSFileType) == NSFileTypeRegular) {
                "Selected item is not a regular file"
            }

            val directory = request.destinationDirectory.trimEnd('/')
            val destination = "$directory/$name"
            checked("Cannot create content directory") { error ->
                manager.createDirectoryAtPath(request.destinationDirectory, true, null, error)
            }
            require(!manager.fileExistsAtPath(destination)) { "File already exists: $name" }

            val stagingDirectory = "$directory/.kosmik-import-${NSUUID.UUID().UUIDString}"
            checked("Cannot create temporary import directory") { error ->
                manager.createDirectoryAtPath(stagingDirectory, false, null, error)
            }
            temporaryDirectory = stagingDirectory
            val temporary = "$stagingDirectory/$name"

            checked("Cannot copy selected file") { error ->
                manager.copyItemAtPath(sourcePath, temporary, error)
            }
            val attributes = manager.attributesOfItemAtPath(temporary, null)
            require(attributes?.get(NSFileType) == NSFileTypeRegular) {
                "Copied item is not a regular file"
            }
            val size = (attributes?.get(NSFileSize) as? NSNumber)?.longLongValue
                ?: error("Cannot determine imported file size")

            checked("Cannot publish imported file") { error ->
                manager.moveItemAtPath(temporary, destination, error)
            }
            ImportResult.Success(name, size)
        } catch (exception: Exception) {
            ImportResult.Error(exception.message ?: "File import failed")
        } finally {
            temporaryDirectory?.let { manager.removeItemAtPath(it, null) }
            if (scopedAccess) source.stopAccessingSecurityScopedResource()
        }
    }

    private fun checked(
        message: String,
        operation: (kotlinx.cinterop.CPointer<ObjCObjectVar<NSError?>>) -> Boolean
    ) = memScoped {
        val error = alloc<ObjCObjectVar<NSError?>>()
        error.value = null
        check(operation(error.ptr)) { error.value?.localizedDescription ?: message }
    }
}
