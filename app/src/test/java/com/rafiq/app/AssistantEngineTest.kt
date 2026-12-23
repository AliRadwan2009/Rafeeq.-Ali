package com.rafiq.app

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AssistantEngineTest {
    @Test fun unconfiguredEngineClearlyReportsOfflineState() = runBlocking {
        val reply = NotConfiguredEngine().reply("اختبار")
        assertFalse(reply.live)
        assertTrue(reply.text.contains("غير متصل"))
        assertTrue(reply.provider == "not-configured")
    }
}
