package com.dandelion.kosmik.files.storage

import com.dandelion.kosmik.files.importer.ImportRequest
import com.dandelion.kosmik.files.importer.ImportResult
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSUUID
import platform.posix.EOF
import platform.posix.fclose
import platform.posix.fgetc
import platform.posix.fopen
import platform.posix.fputs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalForeignApi::class)
class MacOSContentFileWriterTest {
    private val writer = MacOSContentFileWriter()
    private val manager = NSFileManager.defaultManager

    @Test
    fun copiesSelectedFile() = withDirectory { root ->
        val source = "$root/texture.png"
        val directory = "$root/content"
        write(source, "sample texture")

        val result = writer.copyFile(NSURL.fileURLWithPath(source), ImportRequest(directory, listOf("png")))

        assertEquals(ImportResult.Success("texture.png", 14), result)
        assertEquals("sample texture", read("$directory/texture.png"))
        assertEquals("sample texture", read(source))
    }

    @Test
    fun doesNotOverwriteExistingContent() = withDirectory { root ->
        val source = "$root/texture.png"
        val directory = "$root/content"
        assertTrue(manager.createDirectoryAtPath(directory, true, null, null))
        write(source, "new")
        write("$directory/texture.png", "original")

        val result = writer.copyFile(NSURL.fileURLWithPath(source), ImportRequest(directory))

        assertIs<ImportResult.Error>(result)
        assertEquals("original", read("$directory/texture.png"))
    }

    @Test
    fun rejectsDisallowedExtension() = withDirectory { root ->
        val source = "$root/texture.jpg"
        val directory = "$root/content"
        write(source, "sample")

        val result = writer.copyFile(NSURL.fileURLWithPath(source), ImportRequest(directory, listOf("png")))

        assertIs<ImportResult.Error>(result)
        assertFalse(manager.fileExistsAtPath("$directory/texture.jpg"))
    }

    private fun withDirectory(block: (String) -> Unit) {
        val root = "${NSTemporaryDirectory().trimEnd('/')}/kosmik-test-${NSUUID.UUID().UUIDString}"
        assertTrue(manager.createDirectoryAtPath(root, false, null, null))
        try {
            block(root)
        } finally {
            manager.removeItemAtPath(root, null)
        }
    }

    private fun write(path: String, text: String) {
        val file = checkNotNull(fopen(path, "wb"))
        try {
            check(fputs(text, file) >= 0)
        } finally {
            fclose(file)
        }
    }

    private fun read(path: String): String {
        val file = checkNotNull(fopen(path, "rb"))
        return try {
            buildString {
                while (true) {
                    val byte = fgetc(file)
                    if (byte == EOF) break
                    append(byte.toChar())
                }
            }
        } finally {
            fclose(file)
        }
    }
}
