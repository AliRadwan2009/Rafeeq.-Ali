package com.rafiq.app

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class AssistantEngineTest {
    @Test fun unconfiguredEngineNeverClaimsALiveAnswer() = runBlocking {
        val reply = NotConfiguredEngine().reply(listOf(ChatTurn("اختبار", true)))
        assertFalse(reply.live)
        assertEquals("not-configured", reply.provider)
    }

    @Test fun historyDropsNoticesAndStartsWithUser() {
        val history = modelHistory(listOf(
            ChatTurn("رد قديم", false), ChatTurn("أ", true),
            ChatTurn(NOT_CONNECTED_NOTICE, false), ChatTurn("ب", true)
        ))
        assertEquals(listOf(ChatTurn("أ\nب", true)), history)
    }
}
