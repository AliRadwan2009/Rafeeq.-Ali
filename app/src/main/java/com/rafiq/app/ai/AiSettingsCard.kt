package com.rafiq.app.ai

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafiq.app.ChatTurn
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun AiSettingsCard() {
    val context = LocalContext.current
    val settings = remember(context) { AiSettings(context) }
    val scope = rememberCoroutineScope()
    var keyInput by remember { mutableStateOf("") }
    var model by remember { mutableStateOf(settings.model) }
    var hasKey by remember { mutableStateOf(settings.hasKey()) }
    var testing by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf(if (hasKey) "المفتاح محفوظ. اضغط اختبار للتأكد من الاتصال." else "مش متصل بأي مزود.") }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("الذكاء الاصطناعي: Google Gemini")
            Text(
                "لما تحفظ مفتاح، رسالتك وآخر رسائل المحادثة بتتبعت لسيرفرات Google. " +
                    "في الخطة المجانية Google ممكن تستخدمها لتحسين منتجاتها، فمتكتبش أسرار. " +
                    "الذاكرة مش بتتبعت.",
                fontSize = 12.sp
            )
            OutlinedTextField(
                value = keyInput, onValueChange = { keyInput = it }, modifier = Modifier.fillMaxWidth(),
                label = { Text(if (hasKey) "مفتاح جديد (اختياري)" else "مفتاح API") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false)
            )
            OutlinedTextField(
                value = model, onValueChange = { model = it }, modifier = Modifier.fillMaxWidth(),
                label = { Text("اسم النموذج") }, singleLine = true
            )
            Button(
                enabled = !testing && isValidModelName(model.trim()) && (hasKey || keyInput.isNotBlank()),
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    testing = true
                    status = "بختبر الاتصال..."
                    scope.launch {
                        try {
                            settings.model = model.trim()
                            if (keyInput.isNotBlank()) settings.saveKey(keyInput.trim())
                            keyInput = ""
                            hasKey = settings.hasKey()
                            val key = settings.readKey() ?: throw AiException("مقدرتش أقرأ المفتاح.")
                            GeminiEngine(key, settings.model).reply(listOf(ChatTurn("قول: تمام", true)))
                            status = "الاتصال شغال ✓ (${settings.model})"
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            status = (e as? AiException)?.message ?: "تعذر حفظ المفتاح أو اختباره."
                        } finally {
                            testing = false
                        }
                    }
                }
            ) { Text("احفظ واختبر الاتصال") }
            if (hasKey) OutlinedButton(
                enabled = !testing, modifier = Modifier.fillMaxWidth(),
                onClick = { ChatSender.cancel(); settings.deleteKey(); hasKey = false; status = "اتمسح المفتاح. مش متصل." }
            ) { Text("امسح المفتاح") }
            Text(status, fontSize = 12.sp)
        }
    }
}
