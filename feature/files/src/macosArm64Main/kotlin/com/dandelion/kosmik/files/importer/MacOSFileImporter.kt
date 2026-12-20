package com.dandelion.kosmik.files.importer

import com.dandelion.kosmik.files.picker.FilePicker
import com.dandelion.kosmik.files.storage.ContentFileWriter
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSURL
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

@OptIn(ExperimentalForeignApi::class)
internal class MacOSFileImporter(
    private val picker: FilePicker<NSURL>,
    private val writer: ContentFileWriter<NSURL>
) : FileImporter {
    private var importing = false

    override fun importFile(request: ImportRequest, callback: ImportCallback) {
        dispatch_async(dispatch_get_main_queue()) {
            if (importing) {
                callback.onResult(ImportResult.Error("A file import is already in progress"))
                return@dispatch_async
            }

            importing = true
            var completed = false
            fun finish(result: ImportResult) {
                if (completed) return
                completed = true
                importing = false
                callback.onResult(result)
            }

            try {
                picker.pick(request.allowedExtensions) { result ->
                    result.fold(
                        onSuccess = { source ->
                            if (source == null) {
                                finish(ImportResult.Cancelled)
                            } else {
                                try {
                                    writer.write(source, request, ImportCallback(::finish))
                                } catch (exception: Exception) {
                                    finish(ImportResult.Error(exception.message ?: "Cannot import file"))
                                }
                            }
                        },
                        onFailure = { error ->
                            finish(ImportResult.Error(error.message ?: "Cannot select file"))
                        }
                    )
                }
            } catch (exception: Exception) {
                finish(ImportResult.Error(exception.message ?: "Cannot open file picker"))
            }
        }
    }
}
