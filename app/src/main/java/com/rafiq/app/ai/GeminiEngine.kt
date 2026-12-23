package com.rafiq.app.ai

import com.rafiq.app.AssistantEngine
import com.rafiq.app.AssistantReply
import com.rafiq.app.ChatTurn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

const val DEFAULT_GEMINI_MODEL = "gemini-3.8-flash"

private const val SYSTEM_PROMPT =
    "إنت «رفيق»، مساعد شخصي بيرد بالعربي المصري بوضوح واختصار. " +
    "إنت متقدرش تنفذ أي حاجة على الموبايل ولا تفتح تطبيقات ولا تظبط منبه، فمتقولش إنك عملت كده."

/** Carries a message that is safe to show: it never includes the API key. */
class AiException(message: String) : Exception(message)

fun isValidModelName(model: String) = model.matches(Regex("[A-Za-z0-9._-]{1,80}"))

fun buildGeminiRequest(history: List<ChatTurn>): String {
    val contents = JSONArray()
    history.forEach {
        contents.put(
            JSONObject()
                .put("role", if (it.fromUser) "user" else "model")
                .put("parts", JSONArray().put(JSONObject().put("text", it.text)))
        )
    }
    val system = JSONObject().put("parts", JSONArray().put(JSONObject().put("text", SYSTEM_PROMPT)))
    return JSONObject().put("systemInstruction", system).put("contents", contents).toString()
}

fun parseGeminiReply(body: String): String {
    val parts = JSONObject(body).optJSONArray("candidates")?.optJSONObject(0)
        ?.optJSONObject("content")?.optJSONArray("parts")
    val text = StringBuilder()
    if (parts != null) for (i in 0 until parts.length()) {
        val part = parts.getJSONObject(i)
        if (!part.optBoolean("thought")) text.append(part.optString("text"))
    }
    if (text.isBlank()) throw AiException("Gemini رجّع رد فاضي أو حجب الإجابة.")
    return text.toString().trim()
}

fun geminiErrorMessage(code: Int): String = when (code) {
    400 -> "الطلب مرفوض (400). اتأكد إن المفتاح صحيح."
    401, 403 -> "المفتاح مرفوض أو ملوش صلاحية ($code)."
    404 -> "اسم النموذج مش موجود (404). غيّره من الإعدادات."
    429 -> "وصلت لحد الاستخدام (429). استنى شوية وجرّب تاني."
    in 500..599 -> "خدمة Gemini مش متاحة دلوقتي ($code)."
    else -> "فشل الطلب ($code)."
}

class GeminiEngine(private val apiKey: String, private val model: String) : AssistantEngine {
    override suspend fun reply(history: List<ChatTurn>): AssistantReply = withContext(Dispatchers.IO) {
        if (!isValidModelName(model)) throw AiException("اسم النموذج غير صالح.")
        val body = buildGeminiRequest(history)
        var (code, response) = send(body)
        if (code == 500 || code == 503) { // one retry for temporary server errors
            delay(1500)
            send(body).let { code = it.first; response = it.second }
        }
        if (code != 200) throw AiException(geminiErrorMessage(code))
        AssistantReply(parseGeminiReply(response), "Gemini · $model", true)
    }

    private fun send(body: String): Pair<Int, String> {
        var connection: HttpURLConnection? = null
        try {
            val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 60_000
                doOutput = true
                instanceFollowRedirects = false
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("x-goog-api-key", apiKey)
            }
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val text = if (code == 200) connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() } else ""
            return code to text
        } catch (e: IOException) {
            throw AiException("مفيش اتصال بالإنترنت أو الخدمة اتأخرت في الرد.")
        } catch (e: IllegalArgumentException) {
            throw AiException("المفتاح فيه حروف غير صالحة.")
        } finally {
            connection?.disconnect()
        }
    }
}
