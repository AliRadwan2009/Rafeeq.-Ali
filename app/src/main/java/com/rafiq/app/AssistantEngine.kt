package com.rafiq.app

data class ChatTurn(val text: String, val fromUser: Boolean)

/** [live] is true only when the text really came from a model. */
data class AssistantReply(val text: String, val provider: String, val live: Boolean)

interface AssistantEngine { suspend fun reply(history: List<ChatTurn>): AssistantReply }

const val NOT_CONNECTED_NOTICE =
    "تم حفظ رسالتك على الجهاز. لم يتم ربط نموذج ذكاء اصطناعي بعد، لذلك لم يتم توليد إجابة."

class NotConfiguredEngine : AssistantEngine {
    override suspend fun reply(history: List<ChatTurn>) =
        AssistantReply(NOT_CONNECTED_NOTICE, "not-configured", false)
}

/**
 * History sent to a model: local notices removed, at most [limit] recent turns,
 * consecutive turns from one side joined, and starting with a user turn.
 */
fun modelHistory(turns: List<ChatTurn>, limit: Int = 12): List<ChatTurn> {
    val recent = turns.filter { it.text != NOT_CONNECTED_NOTICE }.takeLast(limit)
    val merged = mutableListOf<ChatTurn>()
    for (turn in recent) {
        val last = merged.lastOrNull()
        if (last != null && last.fromUser == turn.fromUser) {
            merged[merged.lastIndex] = last.copy(text = last.text + "\n" + turn.text)
        } else merged.add(turn)
    }
    return merged.dropWhile { !it.fromUser }
}
