package com.dandelion.kosmik.files.bridge

import com.dandelion.kosmik.files.importer.*
import kotlin.test.*

class BridgeSessionTest {
    @Test
    fun pendingRequestRejectsAnotherStartAndResultIsConsumedOnce() {
        val session = BridgeSession()
        lateinit var callback: ImportCallback
        val importer = object : FileImporter {
            override fun importFile(request: ImportRequest, result: ImportCallback) {
                assertEquals(listOf("png", "jpg"), request.allowedExtensions)
                callback = result
            }
        }
        assertTrue(session.start("/content", "png\njpg") { importer })
        assertNull(session.takeResult())
        assertFalse(session.start("/content", "") { error("Must not start") })
        callback.onResult(ImportResult.Success("file.png", 123))
        assertEquals("""{"status":0,"fileName":"file.png","size":123}""", session.takeResult())
        assertNull(session.takeResult())
        assertTrue(session.start("/content", "png\njpg") { importer })
        callback.onResult(ImportResult.Cancelled)
        assertEquals("""{"status":1}""", session.takeResult())
    }

    @Test
    fun errorPayloadEscapesJson() {
        assertEquals(
            """{"status":2,"message":"a\\b\"c\n"}""",
            BridgeResult.encode(ImportResult.Error("a\\b\"c\n"))
        )
    }

    @Test
    fun failureToCreateImporterIsReturned() {
        val session = BridgeSession()
        assertTrue(session.start("/content", "") { error("missing adapter") })
        assertEquals("""{"status":2,"message":"missing adapter"}""", session.takeResult())
    }
}
