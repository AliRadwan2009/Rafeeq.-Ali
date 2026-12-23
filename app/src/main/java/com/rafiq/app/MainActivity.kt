package com.rafiq.app

import android.os.Bundle
import android.Manifest
import android.content.Intent
import android.content.Context
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.RecognitionListener
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafiq.app.ai.AiSettings
import com.rafiq.app.ai.AiSettingsCard
import com.rafiq.app.ai.ChatSender
import com.rafiq.app.data.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject

private val Ink = Color(0xFF101923)
private val Panel = Color(0xFF192631)
private val Panel2 = Color(0xFF202F3B)
private val Mint = Color(0xFF65D6C3)
private val Muted = Color(0xFF9AABB8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = RafiqDb.get(this).dao()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                RafiqTheme { RafiqApp(dao) }
            }
        }
    }
}

@Composable private fun RafiqTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Mint, onPrimary = Ink, background = Ink, onBackground = Color(0xFFF3F7F8),
            surface = Panel, onSurface = Color(0xFFF3F7F8), surfaceVariant = Panel2,
            onSurfaceVariant = Muted, secondary = Color(0xFF8DB9FF)
        ), content = content
    )
}

@Composable private fun RafiqApp(dao: RafiqDao) {
    var tab by remember { mutableIntStateOf(0) }
    val memories by dao.memories().collectAsState(initial = emptyList())
    val logs by dao.logs().collectAsState(initial = emptyList())
    Scaffold(
        containerColor = Ink,
        bottomBar = {
            NavigationBar(containerColor = Panel, contentColor = Muted) {
                val items = listOf("الرئيسية", "المساعد", "الذاكرة", "السجل", "الإعدادات")
                val icons = listOf(Icons.Rounded.Home, Icons.Rounded.AutoAwesome, Icons.Rounded.Bookmark, Icons.Rounded.History, Icons.Rounded.Settings)
                items.forEachIndexed { index, label ->
                    NavigationBarItem(selected = tab == index, onClick = { tab = index },
                        icon = { Icon(icons[index], contentDescription = label) },
                        label = { Text(label, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Mint, selectedTextColor = Mint,
                            indicatorColor = Color(0xFF29443F), unselectedIconColor = Muted, unselectedTextColor = Muted))
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            when (tab) {
                0 -> HomeScreen(memories.size, logs.size) { tab = 1 }
                1 -> AssistantScreen(dao)
                2 -> MemoryScreen(dao, memories)
                3 -> ActivityScreen(logs)
                else -> SettingsScreen(dao)
            }
        }
    }
}

@Composable private fun PageHeader(eyebrow: String, title: String, trailing: @Composable (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(eyebrow, color = Mint, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(title, fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        trailing?.invoke()
    }
}

@Composable private fun HomeScreen(memoryCount: Int, logCount: Int, openAssistant: () -> Unit) {
    PageHeader("مساحتك الذكية", "أهلًا بيك في رفيق")
    LazyColumn(contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(26.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF29443F)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.AutoAwesome, null, tint = Mint, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("رفيق معاك", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("المساحة الشخصية", color = Muted, fontSize = 12.sp)
                        }
                        Surface(color = Color(0xFF473B2B), shape = RoundedCornerShape(50)) {
                            Text("تأسيسي", color = Color(0xFFFFD18A), fontSize = 11.sp, modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp))
                        }
                    }
                    Text("كل حاجة مهمة في مكان واحد. ابدأ بطلب أو احفظ فكرة ترجع لها وقت ما تحب.", color = Muted, lineHeight = 22.sp)
                    Button(onClick = openAssistant, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Ink)) {
                        Icon(Icons.Rounded.Chat, null); Spacer(Modifier.width(8.dp)); Text("ابدأ محادثة", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item { Text("نظرة سريعة", fontWeight = FontWeight.Bold, fontSize = 18.sp) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("الذاكرة", memoryCount.toString(), Icons.Rounded.Bookmark, Modifier.weight(1f))
                MetricCard("سجل النشاط", logCount.toString(), Icons.Rounded.History, Modifier.weight(1f))
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Rounded.Info, null, tint = Mint); Spacer(Modifier.width(8.dp)); Text("شفافية الحالة", fontWeight = FontWeight.Bold) }
                    StatusLine("التخزين المحلي", "يعمل", true)
                    val context = LocalContext.current
                    val hasKey = remember { AiSettings(context).hasKey() }
                    StatusLine("الذكاء الاصطناعي", if (hasKey) "مفتاح Gemini محفوظ" else "غير متصل", hasKey)
                    StatusLine("التحكم في الهاتف", "غير مفعّل", false)
                    Text("لن ينفّذ رفيق إجراءً على جهازك أو يرسل بياناتك لخدمة خارجية دون إعداد وموافقة واضحين. ربط المفتاح معناه إن رسائل المحادثة بتروح لـ Google.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
        }
    }
}

@Composable private fun MetricCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, null, tint = Mint)
            Text(value, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable private fun StatusLine(label: String, value: String, good: Boolean) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(if (good) Mint else Color(0xFFFFC36B)))
        Spacer(Modifier.width(9.dp)); Text(label, Modifier.weight(1f), color = Muted, fontSize = 13.sp)
        Text(value, color = if (good) Mint else Color(0xFFFFC36B), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable private fun ColumnScope.AssistantScreen(dao: RafiqDao) {
    var prompt by remember { mutableStateOf("") }
    var voiceStatus by remember { mutableStateOf("الإملاء الصوتي: اضغط الميكروفون واسمح باستخدامه") }
    val context = LocalContext.current
    val messages by dao.messages().collectAsState(initial = emptyList())
    val aiSettings = remember(context) { AiSettings(context) }
    val connected = aiSettings.hasKey()
    val modelName = aiSettings.model
    val scope = rememberCoroutineScope()
    val speechRecognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) SpeechRecognizer.createSpeechRecognizer(context) else null
    }
    DisposableEffect(speechRecognizer) { onDispose { speechRecognizer?.destroy() } }
    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startRafiqSpeechRecognition(context, speechRecognizer, { prompt = it; voiceStatus = "تم تحويل الصوت إلى نص" }, { voiceStatus = it })
        else voiceStatus = "إذن الميكروفون مرفوض؛ يمكنك الكتابة بدلًا منه"
    }
    var confirmClear by remember { mutableStateOf(false) }
    if (confirmClear) ConfirmDelete("مسح المحادثة كلها؟", onDismiss = { confirmClear = false }) {
        confirmClear = false
        ChatSender.cancel()
        scope.launch { dao.clearMessages(); dao.addLog(LogEntry(action = "chat_clear", detail = "مسح سجل المحادثة")) }
    }
    PageHeader("مساحة الحوار", "المساعد", trailing = {
        IconButton(onClick = { confirmClear = true }) {
            Icon(Icons.Rounded.DeleteOutline, "مسح المحادثة", tint = Muted)
        }
    })
    LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (messages.isEmpty()) {
            item {
                Surface(color = Panel, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth(.92f)) {
                    Text("أهلًا بيك. أنا رفيق. اكتب رسالتك.", Modifier.padding(15.dp), color = Color.White, lineHeight = 22.sp)
                }
            }
        }
        items(messages, key = { it.id }) { message ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start) {
                Surface(color = if (message.fromUser) Color(0xFF29443F) else Panel,
                    shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth(.92f)) {
                    Text(message.body, Modifier.padding(15.dp), color = Color.White, lineHeight = 22.sp)
                }
            }
        }
        item {
            Text(when {
                ChatSender.sending -> "رفيق بيكتب..."
                ChatSender.error != null -> ChatSender.error.orEmpty()
                connected -> "Gemini · $modelName — الرسائل بتتبعت لـ Google. ردود الذكاء الاصطناعي ممكن تغلط."
                else -> "مفيش مزود ذكاء اصطناعي. رسائلك محفوظة على الجهاز فقط. اربطه من الإعدادات."
            }, color = Muted, fontSize = 11.sp, lineHeight = 17.sp)
        }
    }
    Surface(color = Panel, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(voiceStatus, color = Muted, fontSize = 10.sp, modifier = Modifier.padding(start = 4.dp, bottom = 5.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = prompt, onValueChange = { prompt = it }, modifier = Modifier.weight(1f), placeholder = { Text("اكتب طلبك هنا...") }, shape = RoundedCornerShape(16.dp), maxLines = 4, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Mint, unfocusedBorderColor = Panel2))
                IconButton(onClick = {
                    if (speechRecognizer == null) voiceStatus = "خدمة التعرف على الكلام غير متاحة على هذا الجهاز"
                    else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                        startRafiqSpeechRecognition(context, speechRecognizer, { prompt = it; voiceStatus = "تم تحويل الصوت إلى نص" }, { voiceStatus = it })
                    } else micPermission.launch(Manifest.permission.RECORD_AUDIO)
                }) { Icon(Icons.Rounded.Mic, "إملاء صوتي", tint = Mint) }
                IconButton(onClick = {
                    val value = prompt.trim()
                    if (value.isNotEmpty() && !ChatSender.sending) {
                        ChatSender.send(context, dao, value)
                        prompt = ""
                    }
                }, modifier = Modifier.size(50.dp).clip(CircleShape).background(Mint)) { Icon(Icons.Rounded.Send, "إرسال", tint = Ink) }
            }
        }
    }
}


private fun startRafiqSpeechRecognition(
    context: Context,
    recognizer: SpeechRecognizer?,
    onResult: (String) -> Unit,
    onStatus: (String) -> Unit
) {
    if (recognizer == null) { onStatus("خدمة التعرف على الكلام غير متاحة"); return }
    recognizer.setRecognitionListener(object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) { onStatus("اتكلم دلوقتي...") }
        override fun onBeginningOfSpeech() { onStatus("بسمعك...") }
        override fun onRmsChanged(rmsdB: Float) = Unit
        override fun onBufferReceived(buffer: ByteArray?) = Unit
        override fun onEndOfSpeech() { onStatus("جاري تحويل الكلام إلى نص...") }
        override fun onError(error: Int) { onStatus("ماقدرتش أتعرف على الكلام. جرّب تاني أو اكتب طلبك.") }
        override fun onResults(results: Bundle?) {
            val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
            if (!spoken.isNullOrBlank()) onResult(spoken) else onStatus("الصوت لم ينتج نصًا واضحًا")
        }
        override fun onPartialResults(partialResults: Bundle?) = Unit
        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    })
    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-EG")
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ar-EG")
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
    }
    runCatching { recognizer.startListening(intent) }
        .onFailure { onStatus("تعذر بدء الاستماع. تأكد من توفر خدمة التعرف على الكلام.") }
}

@Composable private fun MemoryScreen(dao: RafiqDao, memories: List<Memory>) {
    var text by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val visibleMemories = remember(memories, search) {
        val query = search.trim()
        if (query.isEmpty()) memories else memories.filter { it.text.contains(query, ignoreCase = true) }
    }
    var pendingDelete by remember { mutableStateOf<Memory?>(null) }
    pendingDelete?.let { target ->
        ConfirmDelete("حذف الملاحظة دي؟", onDismiss = { pendingDelete = null }) {
            pendingDelete = null
            scope.launch { dao.deleteMemory(target.id); dao.addLog(LogEntry(action = "memory_delete", detail = "حذف ملاحظة من الذاكرة")) }
        }
    }
    PageHeader("ذاكرتك بإيدك", "الذاكرة")
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Text("ملاحظات محلية تقدر تضيفها أو تحذفها في أي وقت.", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(search, { search = it }, Modifier.fillMaxWidth(), label = { Text("ابحث في الذاكرة") }, singleLine = true, shape = RoundedCornerShape(15.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Mint))
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(text, { text = it }, Modifier.fillMaxWidth(), label = { Text("اكتب معلومة لحفظها") }, shape = RoundedCornerShape(15.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Mint))
        Spacer(Modifier.height(8.dp))
        Button(onClick = { val value = text.trim(); if (value.isNotEmpty()) { scope.launch { dao.addMemory(Memory(text = value)); dao.addLog(LogEntry(action = "memory_add", detail = "إضافة ملاحظة للذاكرة")) }; text = "" } }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Ink)) { Text("حفظ في الذاكرة") }
        Spacer(Modifier.height(16.dp))
        if (memories.isEmpty()) EmptyState("لسه مفيش ملاحظات", "أي معلومة تحفظها هتظهر هنا.", Icons.Rounded.BookmarkBorder)
        else if (visibleMemories.isEmpty()) EmptyState("مفيش نتائج", "جرّب كلمة بحث مختلفة.", Icons.Rounded.SearchOff)
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            items(visibleMemories, key = { it.id }) { item ->
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                    Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(item.text, Modifier.weight(1f), lineHeight = 20.sp)
                        IconButton(onClick = { pendingDelete = item }) { Icon(Icons.Rounded.DeleteOutline, "حذف", tint = Color(0xFFFF9A9A)) }
                    }
                }
            }
        }
    }
}

@Composable private fun ConfirmDelete(title: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text("الحذف نهائي ومش هينفع ترجعه.") },
        confirmButton = { TextButton(onClick = onConfirm) { Text("احذف") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable private fun ActivityScreen(logs: List<LogEntry>) {
    PageHeader("كل خطوة واضحة", "سجل النشاط")
    if (logs.isEmpty()) EmptyState("السجل لسه فاضي", "أي نشاط محلي يتم تسجيله هيظهر هنا.", Icons.Rounded.History)
    else LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        items(logs, key = { it.id }) { log ->
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(15.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(log.action.replace('_', ' '), color = Mint, fontWeight = FontWeight.SemiBold)
                    Text(log.detail, color = Color.White, fontSize = 13.sp)
                    Text(SimpleDateFormat("yyyy/MM/dd  HH:mm", Locale("ar", "EG")).format(Date(log.createdAt)), color = Muted, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable private fun SettingsScreen(dao: RafiqDao) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var backupStatus by remember { mutableStateOf("بياناتك تظل على الجهاز ما لم تصدّرها بنفسك.") }
    val exportBackup = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val root = JSONObject().put("format", "rafiq-backup-v1")
                        .put("exportedAt", System.currentTimeMillis())
                    val memories = JSONArray()
                    dao.allMemories().forEach { memories.put(JSONObject().put("text", it.text).put("createdAt", it.createdAt)) }
                    val messages = JSONArray()
                    dao.allMessages().forEach { messages.put(JSONObject().put("body", it.body).put("fromUser", it.fromUser).put("createdAt", it.createdAt)) }
                    val logs = JSONArray()
                    dao.allLogs().forEach { logs.put(JSONObject().put("action", it.action).put("detail", it.detail).put("createdAt", it.createdAt)) }
                    root.put("memories", memories).put("messages", messages).put("activityLog", logs)
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(root.toString(2)) }
                        ?: error("تعذر فتح ملف النسخة الاحتياطية")
                }.onSuccess { backupStatus = "تم تصدير نسخة احتياطية من الذاكرة والمحادثات والسجل." }
                 .onFailure { backupStatus = "فشل التصدير: ${it.localizedMessage ?: "خطأ غير معروف"}" }
            }
        } else backupStatus = "تم إلغاء التصدير. لم يتم إنشاء ملف."
    }
    val importBackup = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val raw = context.contentResolver.openInputStream(uri)?.use { readUtf8Limited(it, MAX_BACKUP_BYTES) }
                        ?: error("تعذر قراءة الملف")
                    val root = JSONObject(raw)
                    require(root.optString("format") == "rafiq-backup-v1") { "صيغة النسخة غير مدعومة." }
                    val memoriesArray = root.optJSONArray("memories") ?: JSONArray()
                    val messagesArray = root.optJSONArray("messages") ?: JSONArray()
                    val logsArray = root.optJSONArray("activityLog") ?: JSONArray()
                    require(memoriesArray.length() + messagesArray.length() + logsArray.length() <= 10000) { "النسخة تحتوي على سجلات كثيرة جدًا." }
                    val memoriesToAdd = (0 until memoriesArray.length()).map { i ->
                        val item = memoriesArray.getJSONObject(i)
                        Memory(text = item.getString("text").take(20000), createdAt = item.optLong("createdAt", System.currentTimeMillis()))
                    }
                    val messagesToAdd = (0 until messagesArray.length()).map { i ->
                        val item = messagesArray.getJSONObject(i)
                        ChatMessage(body = item.getString("body").take(20000), fromUser = item.optBoolean("fromUser"), createdAt = item.optLong("createdAt", System.currentTimeMillis()))
                    }
                    val logsToAdd = (0 until logsArray.length()).map { i ->
                        val item = logsArray.getJSONObject(i)
                        LogEntry(action = item.getString("action").take(200), detail = item.getString("detail").take(20000), createdAt = item.optLong("createdAt", System.currentTimeMillis()))
                    }
                    val imported = dao.importBackup(memoriesToAdd, messagesToAdd, logsToAdd)
                    "تم دمج ${imported.memories} ملاحظة و${imported.messages} رسالة و${imported.logs} عملية جديدة. تم تجاهل السجلات المكررة."
                }.onSuccess { backupStatus = it }
                 .onFailure { backupStatus = "تعذر استيراد النسخة: ${it.localizedMessage ?: "ملف غير صالح"}" }
            }
        } else backupStatus = "تم إلغاء الاستيراد. لم تتغير بياناتك."
    }
    PageHeader("الخصوصية والتحكم", "الإعدادات")
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SettingCard(Icons.Rounded.Security, "الأمان", "لا توجد صلاحيات حساسة مفعّلة في هذه النسخة.") }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(17.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Backup, null, tint = Mint, modifier = Modifier.size(23.dp))
                        Spacer(Modifier.width(13.dp)); Text("نسخة احتياطية", fontWeight = FontWeight.Bold)
                    }
                    Text("صدّر الذاكرة والمحادثات وسجل النشاط إلى ملف JSON تختار مكان حفظه. التصدير لا يرسل بياناتك إلى الإنترنت.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                    Text(backupStatus, color = Muted, fontSize = 11.sp)
                    Button(onClick = { exportBackup.launch("rafiq-backup-${System.currentTimeMillis()}.json") }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Ink)) {
                        Icon(Icons.Rounded.FileDownload, null); Spacer(Modifier.width(8.dp)); Text("تصدير نسخة احتياطية")
                    }
                    OutlinedButton(onClick = { importBackup.launch(arrayOf("application/json", "text/*")) }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.FileUpload, null); Spacer(Modifier.width(8.dp)); Text("استيراد ودمج نسخة احتياطية")
                    }
                }
            }
        }
        item { SettingCard(Icons.Rounded.Storage, "البيانات", "الملاحظات والمحادثات وسجل النشاط محفوظة محليًا باستخدام Room.") }
        item { AiSettingsCard() }
        item { SettingCard(Icons.Rounded.Tune, "التحكم في الجهاز", "ميزات التحكم والأتمتة تحتاج تصميم صلاحيات واختبارات منفصلة قبل تفعيلها.") }
        item { SettingCard(Icons.Rounded.Info, "عن رفيق", "الإصدار 0.5.0 — التخزين والبحث والتصدير والاستيراد محلية. المحادثة تقدر تتصل بـ Gemini بمفتاحك.") }
    }
}

@Composable private fun SettingCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, body: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(17.dp)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(icon, null, tint = Mint, modifier = Modifier.size(23.dp)); Spacer(Modifier.width(13.dp))
            Column { Text(title, fontWeight = FontWeight.Bold); Spacer(Modifier.height(4.dp)); Text(body, color = Muted, fontSize = 12.sp, lineHeight = 18.sp) }
        }
    }
}

@Composable private fun EmptyState(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(Modifier.fillMaxWidth().padding(30.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Icon(icon, null, tint = Mint, modifier = Modifier.size(38.dp))
        Text(title, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(subtitle, color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}
