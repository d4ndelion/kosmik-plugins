package com.dandelion.kosmik.files.storage

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FileNamePolicyTest {
    @Test
    fun rejectsPaths() {
        assertFalse(FileNamePolicy.isSafe("../image.png"))
        assertFalse(FileNamePolicy.isSafe("folder\\image.png"))
        assertFalse(FileNamePolicy.isSafe(".."))
        assertFalse(FileNamePolicy.isSafe("a\u0000.png"))
        assertTrue(FileNamePolicy.isSafe("image.png"))
    }

    @Test
    fun checksExtensionsCaseInsensitively() {
        assertTrue(FileNamePolicy.isAllowed("image.PNG", listOf(".png")))
        assertFalse(FileNamePolicy.isAllowed("image.jpg", listOf("png")))
        assertTrue(FileNamePolicy.isAllowed("image.jpg", emptyList()))
    }
}
