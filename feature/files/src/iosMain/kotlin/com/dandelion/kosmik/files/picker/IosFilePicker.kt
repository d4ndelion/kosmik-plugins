package com.dandelion.kosmik.files.picker

import com.dandelion.kosmik.files.storage.FileNamePolicy
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSURL
import platform.UIKit.*
import platform.UniformTypeIdentifiers.UTType
import platform.UniformTypeIdentifiers.UTTypeItem
import platform.darwin.NSObject

@OptIn(ExperimentalForeignApi::class)
internal class IosFilePicker : FilePicker<NSURL> {
    private var delegate: PickerDelegate? = null

    override fun pick(allowedExtensions: List<String>, callback: (Result<NSURL?>) -> Unit) {
        val window = UIApplication.sharedApplication.windows
            .filterIsInstance<UIWindow>().firstOrNull { it.isKeyWindow() }
            ?: error("No active iOS window")
        var presenter = window.rootViewController ?: error("No root view controller")
        while (presenter.presentedViewController != null) presenter = presenter.presentedViewController!!

        val types = if (allowedExtensions.isEmpty()) listOf(UTTypeItem)
            else FileNamePolicy.normalizeExtensions(allowedExtensions)
                .mapNotNull { UTType.typeWithFilenameExtension(it) }
        require(types.isNotEmpty()) { "No supported file extensions" }

        val picker = UIDocumentPickerViewController(forOpeningContentTypes = types, asCopy = true)
        picker.allowsMultipleSelection = false
        val current = PickerDelegate { result ->
            delegate = null
            callback(result)
        }
        delegate = current
        picker.delegate = current
        presenter.presentViewController(picker, animated = true, completion = null)
    }

    private class PickerDelegate(
        private val finish: (Result<NSURL?>) -> Unit
    ) : NSObject(), UIDocumentPickerDelegateProtocol {
        override fun documentPicker(
            controller: UIDocumentPickerViewController,
            didPickDocumentsAtURLs: List<*>
        ) {
            val url = didPickDocumentsAtURLs.singleOrNull() as? NSURL
            finish(if (url == null) Result.failure(IllegalStateException("No file selected"))
                else Result.success(url))
        }

        override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
            finish(Result.success(null))
        }
    }
}
