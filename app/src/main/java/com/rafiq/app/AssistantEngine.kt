package com.rafiq.app

data class AssistantReply(val text: String, val provider: String, val live: Boolean)
interface AssistantEngine { suspend fun reply(prompt: String): AssistantReply }
class NotConfiguredEngine : AssistantEngine {
    override suspend fun reply(prompt: String) = AssistantReply(
        "محرك الذكاء الاصطناعي غير متصل بعد. تقدر حاليًا تحفظ ملاحظاتك محليًا وتسجل العمليات.",
        "not-configured", false
    )
}
