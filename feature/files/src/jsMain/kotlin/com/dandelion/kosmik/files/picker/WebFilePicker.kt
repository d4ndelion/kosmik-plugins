package com.dandelion.kosmik.files.picker

import com.dandelion.kosmik.files.storage.FileNamePolicy

/** The browser must open the chooser during a user gesture. */
internal class WebFilePicker : FilePicker<BrowserFile> {
    override fun pick(allowedExtensions: List<String>, callback: (Result<BrowserFile?>) -> Unit) {
        val document: dynamic = js("document")
        val input = document.createElement("input")
        input.type = "file"
        input.multiple = false
        input.accept = FileNamePolicy.normalizeExtensions(allowedExtensions).joinToString(",") { ".$it" }
        input.style.display = "none"
        val panel = document.createElement("div")
        var finished = false
        fun finish(result: Result<BrowserFile?>) {
            if (finished) return
            finished = true
            input.remove()
            panel.remove()
            callback(result)
        }
        input.onchange = {
            val file = input.files.item(0)
            finish(Result.success(if (file == null) null else BrowserFile(file)))
        }
        input.oncancel = { finish(Result.success(null)) }
        document.body.appendChild(input)

        fun open() {
            try { input.click() }
            catch (error: Throwable) { finish(Result.failure(error)) }
        }

        val active: dynamic = js("navigator.userActivation")
        if (active != null && active.isActive == true) {
            open()
        } else {
            // Unity's frame loop may run after the original click's activation expired.
            // A real DOM button provides a fresh trusted gesture.
            panel.style.cssText = "position:fixed;z-index:2147483647;top:50%;left:50%;transform:translate(-50%,-50%);padding:16px;background:white;color:black;border:1px solid #666;"
            val choose = document.createElement("button")
            choose.textContent = "Choose file"
            val cancel = document.createElement("button")
            cancel.textContent = "Cancel"
            choose.onclick = { open() }
            cancel.onclick = { finish(Result.success(null)) }
            panel.appendChild(choose)
            panel.appendChild(cancel)
            document.body.appendChild(panel)
        }
    }
}
