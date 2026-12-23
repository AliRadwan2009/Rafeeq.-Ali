package com.rafiq.app.ai

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.rafiq.app.ChatTurn
import com.rafiq.app.NotConfiguredEngine
import com.rafiq.app.data.ChatMessage
import com.rafiq.app.data.LogEntry
import com.rafiq.app.data.RafiqDao
import com.rafiq.app.modelHistory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Lives outside the screens so switching tabs does not drop a pending reply. */
object ChatSender {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var job: Job? = null

    var sending by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun send(context: Context, dao: RafiqDao, text: String) {
        if (sending) return
        sending = true
        error = null
        val settings = AiSettings(context)
        job = scope.launch {
            try {
                dao.addMessage(ChatMessage(body = text, fromUser = true))
                val key = settings.readKey()
                if (key == null && settings.hasKey()) throw AiException("مقدرتش أقرأ المفتاح المحفوظ. احفظه من تاني.")
                val engine = if (key == null) NotConfiguredEngine() else GeminiEngine(key, settings.model)
                val history = modelHistory(dao.allMessages().map { ChatTurn(it.body, it.fromUser) })
                val reply = engine.reply(history)
                dao.addMessage(ChatMessage(body = reply.text, fromUser = false))
                val detail = if (reply.live) "رد من ${reply.provider}" else "حفظ رسالة محليًا"
                dao.addLog(LogEntry(action = "chat_request", detail = detail))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val message = (e as? AiException)?.message ?: "حصل خطأ غير متوقع."
                error = message
                dao.addLog(LogEntry(action = "chat_failed", detail = message))
            } finally {
                sending = false
            }
        }
    }

    fun cancel() {
        job?.cancel()
        sending = false
        error = null
    }
}
