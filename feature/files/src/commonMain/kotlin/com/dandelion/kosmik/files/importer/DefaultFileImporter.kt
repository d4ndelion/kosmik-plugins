package com.dandelion.kosmik.files.importer

import com.dandelion.kosmik.files.picker.FilePicker
import com.dandelion.kosmik.files.storage.ContentFileWriter

/** Adapters must complete on the dispatcher thread (UI thread). */
internal class DefaultFileImporter<Source>(
    private val picker: FilePicker<Source>,
    private val writer: ContentFileWriter<Source>,
    private val dispatch: (() -> Unit) -> Unit
) : FileImporter {
    private var importing = false
    override fun importFile(request: ImportRequest, callback: ImportCallback) {
        dispatch {
            if (importing) {
                callback.onResult(ImportResult.Error("A file import is already in progress"))
            } else {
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
                                if (source == null) finish(ImportResult.Cancelled)
                                else try {
                                    writer.write(source, request, ImportCallback(::finish))
                                } catch (error: Throwable) {
                                    finish(ImportResult.Error(error.message ?: "Cannot import file"))
                                }
                            },
                            onFailure = { finish(ImportResult.Error(it.message ?: "Cannot select file")) }
                        )
                    }
                } catch (error: Throwable) {
                    finish(ImportResult.Error(error.message ?: "Cannot open file picker"))
                }
            }
        }
    }
}
