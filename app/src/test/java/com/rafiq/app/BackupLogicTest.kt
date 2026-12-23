package com.rafiq.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BackupLogicTest {
    @Test fun readsArabicTextWithinLimit() {
        assertEquals("رفيق", readUtf8Limited("رفيق".toByteArray().inputStream(), 100))
    }

    @Test fun rejectsInputOverLimit() {
        assertThrows(IllegalArgumentException::class.java) {
            readUtf8Limited(ByteArray(101).inputStream(), 100)
        }
    }

    @Test fun skipsExistingAndRepeatedItems() {
        assertEquals(listOf("b"), onlyNew(listOf("a"), listOf("a", "b", "b")) { it })
    }
}
