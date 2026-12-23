package com.rafiq.app

import com.rafiq.app.ai.*
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test

class GeminiFormatTest {
    @Test fun requestUsesUserAndModelRoles() {
        val body = JSONObject(buildGeminiRequest(listOf(ChatTurn("س", true), ChatTurn("ج", false))))
        val contents = body.getJSONArray("contents")
        assertEquals("user", contents.getJSONObject(0).getString("role"))
        assertEquals("model", contents.getJSONObject(1).getString("role"))
    }

    @Test fun replyJoinsTextAndSkipsThoughts() {
        val json = """{"candidates":[{"content":{"parts":[{"text":"x","thought":true},{"text":"تمام"}]}}]}"""
        assertEquals("تمام", parseGeminiReply(json))
    }

    @Test fun emptyReplyIsAnError() {
        assertThrows(AiException::class.java) { parseGeminiReply("{}") }
    }

    @Test fun modelNameCannotChangeTheUrlPath() {
        assertFalse(isValidModelName("../files?x="))
    }
}
