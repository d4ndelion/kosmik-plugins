package com.dandelion.kosmik.files.picker

import android.app.Activity
import android.net.Uri
import com.dandelion.kosmik.files.storage.FileNamePolicy

@Suppress("DEPRECATION")
internal class AndroidFilePicker(private val activity: Activity) : FilePicker<Uri> {
    override fun pick(allowedExtensions: List<String>, callback: (Result<Uri?>) -> Unit) {
        check(!activity.isFinishing && !activity.isDestroyed) { "Android activity is unavailable" }
        val manager = activity.fragmentManager
        check(manager.findFragmentByTag(TAG) == null) { "File picker is already open" }
        val fragment = FilePickerFragment()
        fragment.result = callback
        manager.beginTransaction().add(fragment, TAG).commitNow()
        try {
            fragment.launch(FileNamePolicy.normalizeExtensions(allowedExtensions))
        } catch (error: Exception) {
            fragment.complete(Result.failure(error))
        }
    }

    private companion object {
        const val TAG = "com.dandelion.kosmik.files.picker"
    }
}
