package com.dandelion.kosmik.files.picker

import android.app.Activity
import android.app.Fragment
import android.content.Intent
import android.net.Uri
import android.webkit.MimeTypeMap

/** A headless fragment receives SAF results without replacing Unity's Activity. */
@Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
class FilePickerFragment : Fragment() {
    internal var result: ((Result<Uri?>) -> Unit)? = null

    internal fun launch(extensions: List<String>) {
        val mimeTypes = extensions.mapNotNull { MimeTypeMap.getSingleton().getMimeTypeFromExtension(it) }
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            // Unknown extensions must not be hidden by MIME filters.
            if (extensions.isNotEmpty() && mimeTypes.size == extensions.size) {
                putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes.distinct().toTypedArray())
            }
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivityForResult(intent, REQUEST)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST) return
        when (resultCode) {
            Activity.RESULT_OK -> {
                val uri = data?.data
                complete(if (uri == null) Result.failure(IllegalStateException("No file selected"))
                    else Result.success(uri))
            }
            Activity.RESULT_CANCELED -> complete(Result.success(null))
            else -> complete(Result.failure(IllegalStateException("Unexpected picker result")))
        }
    }

    internal fun complete(value: Result<Uri?>) {
        val callback = result
        result = null
        fragmentManager?.beginTransaction()?.remove(this)?.commitAllowingStateLoss()
        callback?.invoke(value)
    }

    override fun onDestroy() {
        val callback = result
        result = null
        callback?.invoke(Result.failure(IllegalStateException("File picker was destroyed")))
        super.onDestroy()
    }

    private companion object {
        const val REQUEST = 8031
    }
}
