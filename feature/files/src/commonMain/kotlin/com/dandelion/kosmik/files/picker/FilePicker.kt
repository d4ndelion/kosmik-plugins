package com.dandelion.kosmik.files.picker

internal interface FilePicker<Source> {
    fun pick(allowedExtensions: List<String>, callback: (Result<Source?>) -> Unit)
}
