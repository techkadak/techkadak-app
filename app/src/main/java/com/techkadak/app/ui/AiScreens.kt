package com.techkadak.app.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.techkadak.app.automation.TkAccessibilityService
import com.techkadak.app.data.ai.AiConversation
import com.techkadak.app.data.ai.AiEngine
import com.techkadak.app.data.ai.AiMessage
import com.techkadak.app.data.ai.AiPrefs
import com.techkadak.app.data.ai.AiProvider
import com.techkadak.app.data.ai.AiTestResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

private enum class AiTab(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    CHAT("Chat", Icons.Rounded.Forum),
    VOICE("Voice", Icons.Rounded.Mic),
    AUTOMATION("Automation", Icons.Rounded.SmartToy),
    CODING("Coding", Icons.Rounded.Code),
    AGENTS("Agents", Icons.Rounded.Groups),
    HISTORY("History", Icons.Rounded.History),
    PROVIDERS("Providers", Icons.Rounded.Key)
}

@Composable
fun AiScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf(AiTab.CHAT) }

    var providers by remember { mutableStateOf<List<AiProvider>>(emptyList()) }
    var defaultId by remember { mutableStateOf("") }
    var convos by remember { mutableStateOf<List<AiConversation>>(emptyList()) }
    var activeId by remember { mutableStateOf("") }
    var rate by remember { mutableIntStateOf(100) }
    var pitch by remember { mutableIntStateOf(100) }
    var lang by remember { mutableStateOf("en-IN") }
    var ttsOn by remember { mutableStateOf(true) }
    var wakeOn by remember { mutableStateOf(false) }
    var memoryOn by remember { mutableStateOf(true) }
    var agentsOn by remember { mutableStateOf<Set<String>>(emptySet()) }

    LaunchedEffect(Unit) {
        AiPrefs.providers(context).collect { providers = it }
        AiPrefs.defaultProviderId(context).collect { defaultId = it }
        AiPrefs.conversations(context).collect { convos = it }
        AiPrefs.activeConversationId(context).collect { activeId = it }
        AiPrefs.voiceRate(context).collect { rate = it }
        AiPrefs.voicePitch(context).collect { pitch = it }
        AiPrefs.voiceLang(context).collect { lang = it }
        AiPrefs.ttsEnabled(context).collect { ttsOn = it }
        AiPrefs.wakeEnabled(context).collect { wakeOn = it }
        AiPrefs.memoryEnabled(context).collect { memoryOn = it }
        AiPrefs.activeAgents(context).collect { agentsOn = it }
    }

    val active = convos.firstOrNull { it.id == activeId }
    val defaultProvider = providers.firstOrNull { it.id == defaultId }

    fun saveVoice(r: Int, p: Int, l: String, t: Boolean) {
        scope.launch { AiPrefs.saveVoicePrefs(context, r, p, l, t) }
    }
    fun setAgents(ids: Set<String>) {
        agentsOn = ids
        scope.launch { AiPrefs.setActiveAgents(context, ids) }
    }
    fun setMemory(v: Boolean) {
        memoryOn = v
        scope.launch { AiPrefs.setMemoryEnabled(context, v) }
    }

    Column(Modifier.fillMaxSize().background(Color(0xFF191B25))) {
        // Header
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("TECH KADAK AI", color = Color(0xFF00CBA5), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
            Spacer(Modifier.weight(1f))
            if (defaultProvider != null) {
                Surface(color = Color(0xFF20232E), shape = RoundedCornerShape(999.dp)) {
                    Text(
                        defaultProvider.name + " • " + defaultProvider.model.ifBlank { "no model" },
                        color = Color(0xFFA4AAB8), style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Liquid-glass capsule sub-nav
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AiTab.entries.forEach { t ->
                val sel = tab == t
                Surface(
                    color = if (sel) Color(0xFF00CBA5) else Color(0x22FFFFFF),
                    contentColor = if (sel) Color.White else Color(0xFFA4AAB8),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.clickable { tab = t }
                ) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(t.icon, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(t.label, style = MaterialTheme.typography.labelMedium, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium)
                    }
                }
            }
        }

        when (tab) {
            AiTab.CHAT -> ChatUI(context, scope, providers, defaultProvider, convos, activeId, { setConvos(it) })
            AiTab.VOICE -> VoiceUI(context, scope, providers, defaultProvider, convos, activeId, { setConvos(it) }, rate, pitch, lang, ttsOn, { r, p, l, t -> saveVoice(r, p, l, t) })
            AiTab.AUTOMATION -> AutomationUI(context)
            AiTab.CODING -> CodingUI(context, scope, providers, defaultProvider)
            AiTab.AGENTS -> AgentsUI(context, agentsOn, { setAgents(it) })
            AiTab.HISTORY -> HistoryUI(context, convos, activeId, { setConvos(it) }, { id -> scope.launch { AiPrefs.setActiveConversation(context, id) } }, memoryOn, { v -> setMemory(v) })
            AiTab.PROVIDERS -> ProvidersUI(context, scope, providers, defaultId, { list, def -> providers = list; defaultId = def })
        }
    }
}

private fun bubbleColor(role: String) = if (role == "user") Color(0xFF00CBA5) else Color(0xFF20232E)
private fun bubbleText(role: String) = if (role == "user") Color.White else Color(0xFFF5F6FA)

@Composable
private fun ChatUI(
    context: android.content.Context,
    scope: kotlinx.coroutines.CoroutineScope,
    providers: List<AiProvider>,
    defaultProvider: AiProvider?,
    convos: List<AiConversation>,
    activeId: String,
    setConvos: (List<AiConversation>) -> Unit
) {
    var input by remember { mutableStateOf("") }
    var streaming by remember { mutableStateOf(false) }
    val active = convos.firstOrNull { it.id == activeId }

    fun persist(list: List<AiConversation>) {
        setConvos(list)
        scope.launch { AiPrefs.saveConversations(context, list) }
    }

    fun send(text: String) {
        val provider = defaultProvider
        val trimmed = text.trim()
        if (trimmed.isEmpty() || streaming) return
        if (provider == null) {
            val fake = AiConversation(
                title = trimmed.take(30), providerId = "",
                messages = listOf(AiMessage(role = "user", content = trimmed), AiMessage(role = "assistant", content = "Koi AI provider configure nahi hai. Settings → AI Providers mein API key + provider add karo. (OpenAI-compatible / Gemini / OpenRouter)")
            )
            val next = listOf(fake) + convos
            persist(next)
            scope.launch { AiPrefs.setActiveConversation(context, fake.id) }
            return
        }
        val userMsg = AiMessage(role = "user", content = trimmed)
        val conv = active ?: AiConversation(title = trimmed.take(30), providerId = provider.id, model = provider.model)
        val updated = conv.copy(messages = conv.messages + userMsg, updatedAt = System.currentTimeMillis())
        val list = if (active == null) listOf(updated) + convos else convos.map { if (it.id == updated.id) updated else it }
        persist(list)
        scope.launch { AiPrefs.setActiveConversation(context, updated.id) }
        input = ""
        streaming = true

        scope.launch {
            var acc = ""
            try {
                val answer = AiEngine.completeStreaming(provider, updated.messages) { chunk -> acc += chunk }
                if (answer.isBlank()) throw Exception("Empty response")
                val assistantMsg = AiMessage(role = "assistant", content = answer)
                val withAnswer = updated.copy(messages = updated.messages + assistantMsg, updatedAt = System.currentTimeMillis())
                persist(convos.map { if (it.id == withAnswer.id) withAnswer else it })
            } catch (e: Exception) {
                val errMsg = AiMessage(role = "assistant", content = "⚠️ ${e.message ?: "AI error"} — provider/config check karo.")
                val withErr = updated.copy(messages = updated.messages + errMsg)
                persist(convos.map { if (it.id == withErr.id) withErr else it })
            }
            streaming = false
        }
    }

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        // Sessions row
        Row(Modifier.fillMaxWidth().height(40.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LazyColumn(Modifier.weight(1f).fillMaxHeight()) {
                items(convos.take(8), key = { it.id }) { c ->
                    Surface(
                        color = if (c.id == activeId) Color(0xFF00CBA5).copy(alpha = 0.18f) else Color.Transparent,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.padding(end = 6.dp).clickable {
                            scope.launch { AiPrefs.setActiveConversation(context, c.id) }
                        }
                    ) {
                        Text(c.title, color = if (c.id == activeId) Color(0xFF00CBA5) else Color(0xFFA4AAB8),
                            style = MaterialTheme.typography.labelSmall, maxLines = 1,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
            }
            IconButton(onClick = {
                val fresh = AiConversation()
                persist(listOf(fresh) + convos)
                scope.launch { AiPrefs.setActiveConversation(context, fresh.id) }
            }) {
                Icon(Icons.Rounded.AddComment, contentDescription = "New chat", tint = Color(0xFF00CBA5))
            }
        }

        // Messages
        LazyColumn(Modifier.weight(1f).padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (active == null) {
                item {
                    Column(Modifier.fillMaxWidth().padding(top = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Sawal poochho", color = Color(0xFFA4AAB8), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Jaise: \"Kotlin mein calculator app ka code likho\" ya \"Best privacy apps batao\"", color = Color(0xFF707888), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                    }
                }
            } else {
                items(active.messages, key = { it.id }) { m ->
                    Surface(
                        color = bubbleColor(m.role),
                        shape = RoundedCornerShape(14.dp).copy(bottomStart = if (m.role == "user") RoundedCornerShape(4.dp) else RoundedCornerShape(14.dp), bottomEnd = if (m.role == "user") RoundedCornerShape(14.dp) else RoundedCornerShape(4.dp)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(m.content, color = bubbleText(m.role), style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp))
                    }
                }
            }
            if (streaming) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("AI soch raha hai…", color = Color(0xFF707888), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Input
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = input, onValueChange = { input = it },
                modifier = Modifier.weight(1f), placeholder = { Text("Message AI…") },
                maxLines = 4, shape = RoundedCornerShape(16.dp)
            )
            Button(onClick = { send(input) }, enabled = !streaming && input.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00CBA5)),
                shape = RoundedCornerShape(14.dp), modifier = Modifier.height(52.dp)) {
                Icon(Icons.Rounded.Send, contentDescription = "Send")
            }
        }
    }
}

@Composable
private fun VoiceUI(
    context: android.content.Context,
    scope: kotlinx.coroutines.CoroutineScope,
    providers: List<AiProvider>,
    defaultProvider: AiProvider?,
    convos: List<AiConversation>,
    activeId: String,
    setConvos: (List<AiConversation>) -> Unit,
    rate: Int, pitch: Int, lang: String, ttsOn: Boolean,
    saveVoice: (Int, Int, String, Boolean) -> Unit
) {
    var listening by remember { mutableStateOf(false) }
    var recognized by remember { mutableStateOf("") }
    var spoken by remember { mutableStateOf("") }
    val tts = remember { TextToSpeech(context) { status -> if (status == TextToSpeech.SUCCESS) tts.language = Locale.forLanguageTag(lang) } }

    DisposableEffect(Unit) {
        onDispose { tts.stop(); tts.shutdown() }
    }

    fun speak(text: String) {
        if (!ttsOn) return
        spoken = text
        runCatching {
            tts.setSpeechRate(rate / 100f)
            tts.setPitch(pitch / 100f)
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "tk")
        }
    }

    val recognizer = remember { SpeechRecognizer.createSpeechRecognizer(context) }
    val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() { listening = false }
        override fun onError(error: Int) { listening = false; recognized = "Voice input error ($error)" }
        override fun onResults(results: Bundle?) {
            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val text = matches?.firstOrNull() ?: ""
            recognized = text
            listening = false
            if (text.isNotBlank()) {
                // send through chat pipeline
                scope.launch {
                    AiPrefs.conversations(context).collect { c ->
                        // reuse ChatUI send via a shared helper is complex; here we run direct completion
                        val provider = defaultProvider
                        if (provider == null) { speak("Pehle AI provider configure karo"); return@collect }
                        val active = c.firstOrNull { it.id == activeId }
                        val userMsg = AiMessage(role = "user", content = text)
                        val conv = active ?: AiConversation(title = text.take(30), providerId = provider.id, model = provider.model)
                        val updated = conv.copy(messages = conv.messages + userMsg)
                        val next = if (active == null) listOf(updated) + c else c.map { if (it.id == updated.id) updated else it }
                        setConvos(next); AiPrefs.saveConversations(context, next); AiPrefs.setActiveConversation(context, updated.id)
                        try {
                            val answer = AiEngine.complete(provider, updated.messages)
                            val withAnswer = updated.copy(messages = updated.messages + AiMessage(role = "assistant", content = answer))
                            val next2 = next.map { if (it.id == withAnswer.id) withAnswer else it }
                            setConvos(next2); AiPrefs.saveConversations(context, next2)
                            speak(answer.take(300))
                        } catch (e: Exception) {
                            speak("AI error: ${e.message?.take(80)}")
                        }
                    }
                }
            }
        }
        override fun onPartialResults(partialResults: Bundle?) {}
        override fun onEvent(eventType: Int, params: Bundle?) {}
    }

    fun startListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        listening = true
        recognizer.setRecognitionListener(listener)
        recognizer.startListening(intent)
    }

    DisposableEffect(Unit) { onDispose { recognizer.destroy() } }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(20.dp))
        Surface(
            color = if (listening) Color(0xFF00CBA5).copy(alpha = 0.25f) else Color(0xFF20232E),
            shape = RoundedCornerShape(60.dp),
            modifier = Modifier.size(120.dp).clickable { if (listening) recognizer.cancel() else startListening() }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    if (listening) Icons.Rounded.GraphicEq else Icons.Rounded.Mic,
                    contentDescription = "Voice", tint = Color(0xFF00CBA5), modifier = Modifier.size(48.dp)
                )
            }
        }
        Text(if (listening) "Sun raha hoon…" else "Tap karke bolo", color = Color(0xFFA4AAB8), style = MaterialTheme.typography.titleMedium)
        if (recognized.isNotBlank()) {
            Surface(color = Color(0xFF20232E), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Text(recognized, color = Color(0xFFF5F6FA), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
            }
        }
        if (spoken.isNotBlank()) {
            Surface(color = Color(0xFF101A1D), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("Assistant bol raha hai:", color = Color(0xFF707888), style = MaterialTheme.typography.labelSmall)
                    Text(spoken, color = Color(0xFFA4AAB8), style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF20232E)), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Voice settings", color = Color(0xFFF5F6FA), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                var rateS by remember { mutableIntStateOf(rate) }
                var pitchS by remember { mutableIntStateOf(pitch) }
                var langS by remember { mutableStateOf(lang) }
                var ttsS by remember { mutableStateOf(ttsOn) }
                Text("Speech rate: $rateS", color = Color(0xFFA4AAB8), style = MaterialTheme.typography.labelSmall)
                Slider(value = rateS.toFloat(), onValueChange = { rateS = it.toInt() }, valueRange = 50f..200f)
                Text("Pitch: $pitchS", color = Color(0xFFA4AAB8), style = MaterialTheme.typography.labelSmall)
                Slider(value = pitchS.toFloat(), onValueChange = { pitchS = it.toInt() }, valueRange = 50f..200f)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Language", color = Color(0xFFA4AAB8), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    listOf("en-IN" to "English", "hi-IN" to "हिन्दी", "en-IN" to "Hinglish").distinctBy { it.first }.forEach { (code, label) ->
                        FilterChip(selected = langS == code, onClick = { langS = code }, label = { Text(label) })
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Text-to-speech replies", color = Color(0xFFA4AAB8), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    Switch(checked = ttsS, onCheckedChange = { ttsS = it })
                }
                Button(onClick = { saveVoice(rateS, pitchS, langS, ttsS) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00CBA5)), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("Save voice settings")
                }
            }
        }
    }
}

@Composable
private fun AutomationUI(context: android.content.Context) {
    val running = TkAccessibilityService.isRunning()
    var outcome by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    fun runAction(action: String, arg: String = "") {
        outcome = "Executing: $action…"
        scope.launch {
            outcome = withContext(Dispatchers.IO) {
                val svc = TkAccessibilityService.instance
                if (svc == null) "Accessibility service off hai — neeche 'Enable' dabao."
                else svc.executeAction(action, arg)
            }
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF20232E))) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Automation Engine", color = Color(0xFFF5F6FA), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                    Surface(color = if (running) Color(0xFF00CBA5) else Color(0xFFFF5B65), shape = RoundedCornerShape(999.dp)) {
                        Text(if (running) "ACTIVE" else "OFF", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                }
                Text(
                    "Koi bhi action user-visible hota hai. Sensitive cheezein (finance, login) kabhi automate nahi hote. 'Stop' se turant sab rukta hai.",
                    color = Color(0xFFA4AAB8), style = MaterialTheme.typography.bodySmall
                )
                Button(onClick = { TkAccessibilityService.openSettings(context) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00CBA5)), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(if (running) "Accessibility enabled ✓" else "Enable Accessibility (system settings)")
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF20232E)), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Quick actions", color = Color(0xFFF5F6FA), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                listOf(
                    "Open Settings" to { runAction("home") },
                    "Home" to { runAction("home") },
                    "Back" to { runAction("back") },
                    "Notifications" to { runAction("notifications") },
                    "Scroll down" to { runAction("scroll_down") },
                    "Scroll up" to { runAction("scroll_up") },
                    "Open Settings app" to { context.startActivity(Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                ).forEach { (label, fn) ->
                    OutlinedButton(onClick = fn, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(label, color = Color(0xFF00CBA5))
                    }
                }
                OutlinedTextField(
                    value = "open", onValueChange = {},
                    label = { Text("Example command") }, enabled = false,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Natural-language parsing (\"open Chrome\", \"type …\", \"tap …\") next release me — abhi safe manual actions ready hain.",
                    color = Color(0xFF707888), style = MaterialTheme.typography.labelSmall
                )
                if (outcome.isNotBlank()) {
                    Surface(color = Color(0xFF101A1D), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(outcome, color = Color(0xFFA4AAB8), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun CodingUI(
    context: android.content.Context,
    scope: kotlinx.coroutines.CoroutineScope,
    providers: List<AiProvider>,
    defaultProvider: AiProvider?
) {
    var dir by remember { mutableStateOf(File(context.filesDir, "code_workspace")) }
    var files by remember { mutableStateOf<List<File>>(emptyList()) }
    var current by remember { mutableStateOf<File?>(null) }
    var content by remember { mutableStateOf("") }
    var aiOut by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val name = context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                    if (c.moveToFirst()) c.getString(c.getColumnIndexOrThrow(android.provider.OpenableColumns.DISPLAY_NAME)) else "imported.txt"
                } ?: "imported.txt"
                val dest = File(dir, name)
                context.contentResolver.openInputStream(uri)?.use { input -> dest.outputStream().use { out -> input.copyTo(out) } }
                current = dest
                content = dest.readText()
                refresh()
            }.onFailure { aiOut = "Import failed: ${it.message}" }
        }
    }

    fun refresh() {
        files = runCatching { dir.listFiles()?.filter { it.isFile }?.sortedBy { it.name } ?: emptyList() }.getOrDefault(emptyList())
    }

    LaunchedEffect(Unit) {
        dir.mkdirs()
        refresh()
    }

    fun askAi(prompt: String) {
        val provider = defaultProvider ?: run { aiOut = "Pehle AI provider configure karo"; return }
        busy = true
        aiOut = "AI soch raha hai…"
        scope.launch {
            try {
                aiOut = AiEngine.complete(provider, listOf(AiMessage(role = "user", content = prompt)))
            } catch (e: Exception) {
                aiOut = "⚠️ ${e.message}"
            }
            busy = false
        }
    }

    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Coding Workspace", color = Color(0xFFF5F6FA), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
            TextButton(onClick = { importer.launch(arrayOf("*/*")) }) { Text("Import", color = Color(0xFF00CBA5)) }
            TextButton(onClick = {
                val n = File(dir, "new_file.txt")
                if (!n.exists()) { n.writeText(""); current = n; content = ""; refresh() }
            }) { Text("New", color = Color(0xFF00CBA5)) }
        }

        Row(Modifier.fillMaxWidth().height(120.dp)) {
            // File list
            LazyColumn(Modifier.weight(1f).fillMaxHeight().background(Color(0xFF20232E), RoundedCornerShape(10.dp)), contentPadding = PaddingValues(6.dp)) {
                items(files, key = { it.absolutePath }) { f ->
                    Text(
                        f.name, color = if (f == current) Color(0xFF00CBA5) else Color(0xFFA4AAB8),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth().clickable { current = f; content = runCatching { f.readText() }.getOrDefault("") }.padding(8.dp)
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            // Editor
            OutlinedTextField(
                value = content, onValueChange = { content = it; current?.let { f -> scope.launch { runCatching { f.writeText(content) } } } },
                modifier = Modifier.weight(2f).fillMaxHeight(),
                placeholder = { Text("Select/import file edit karo…") },
                textStyle = MaterialTheme.typography.bodySmall
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { current?.let { f -> scope.launch { runCatching { f.writeText(content) }; aiOut = "Saved ${f.name}" } } }, shape = RoundedCornerShape(10.dp)) {
                Text("Save", color = Color(0xFF00CBA5))
            }
            OutlinedButton(onClick = { current?.let { f -> f.delete(); current = null; content = ""; refresh() } }, shape = RoundedCornerShape(10.dp)) {
                Text("Delete", color = Color(0xFFFF5B65))
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF20232E)), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("AI Coding Assistant", color = Color(0xFFF5F6FA), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "Explain" to { askAi("Explain this code:\n${content.take(2000)}") },
                        "Find bugs" to { askAi("Find bugs & suggest fixes:\n${content.take(2000)}") },
                        "Refactor" to { askAi("Refactor this code for Android best practices:\n${content.take(2000)}") },
                        "Write test" to { askAi("Write unit tests for:\n${content.take(2000)}") }
                    ).forEach { (label, fn) ->
                        FilterChip(onClick = fn, selected = false, label = { Text(label) })
                    }
                }
                if (busy) Row(verticalAlignment = Alignment.CenterVertically) { CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp); Spacer(Modifier.width(6.dp)); Text("working…", color = Color(0xFF707888), style = MaterialTheme.typography.labelSmall) }
                if (aiOut.isNotBlank()) {
                    Surface(color = Color(0xFF101A1D), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(aiOut, color = Color(0xFFA4AAB8), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun AgentsUI(
    context: android.content.Context,
    on: Set<String>,
    setOn: (Set<String>) -> Unit
) {
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Specialized Agents", color = Color(0xFFF5F6FA), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
        Text(
            "Main Agent user ka kaam samajhkar specialized agents ko delegate karta hai. Har agent ka apna role hai; approval rules Main Agent ke paas hain.",
            color = Color(0xFFA4AAB8), style = MaterialTheme.typography.bodySmall
        )
        AiPrefs.agentIds.forEach { (id, label) ->
            val enabled = id in on
            Surface(color = Color(0xFF20232E), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (enabled) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked, contentDescription = null,
                        tint = if (enabled) Color(0xFF00CBA5) else Color(0xFF707888))
                    Spacer(Modifier.width(10.dp))
                    Text(label, color = Color(0xFFF5F6FA), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Switch(checked = enabled, onCheckedChange = { v ->
                        val next = if (v) on + id else on - id
                        setOn(next)
                        scope.launch { AiPrefs.setActiveAgents(context, next) }
                    })
                }
            }
        }
        Text(
            "Note: abhi agents prompt-routing architecture ke saath setup hain; actual task delegation chat engine ke through hoti hai.",
            color = Color(0xFF707888), style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
private fun HistoryUI(
    context: android.content.Context,
    convos: List<AiConversation>,
    activeId: String,
    setConvos: (List<AiConversation>) -> Unit,
    setActive: (String) -> Unit,
    memoryOn: Boolean,
    setMemory: (Boolean) -> Unit
) {
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("History & Memory", color = Color(0xFFF5F6FA), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
            Switch(checked = memoryOn, onCheckedChange = { v -> setMemory(v); scope.launch { AiPrefs.setMemoryEnabled(context, v) } })
            Text("Memory", color = Color(0xFFA4AAB8), style = MaterialTheme.typography.labelSmall)
        }
        OutlinedTextField(query, { query = it }, placeholder = { Text("Search conversations…") }, singleLine = true, modifier = Modifier.fillMaxWidth())

        val filtered = convos.filter { query.isBlank() || it.title.contains(query, true) || it.messages.any { m -> m.content.contains(query, true) } }

        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(filtered, key = { it.id }) { c ->
                Surface(color = if (c.id == activeId) Color(0xFF00CBA5).copy(alpha = 0.12f) else Color(0xFF20232E), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).clickable { setActive(c.id) }) {
                            Text(c.title, color = Color(0xFFF5F6FA), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            Text("${c.messages.size} messages • ${java.text.SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(c.updatedAt)}", color = Color(0xFF707888), style = MaterialTheme.typography.labelSmall)
                        }
                        IconButton(onClick = {
                            setConvos(convos.filterNot { it.id == c.id })
                            scope.launch { AiPrefs.saveConversations(context, convos.filterNot { it.id == c.id }) }
                        }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = Color(0xFFFF5B65), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            item {
                OutlinedButton(onClick = {
                    setConvos(emptyList())
                    scope.launch { AiPrefs.saveConversations(context, emptyList()) }
                }, shape = RoundedCornerShape(10.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF5B65)), modifier = Modifier.fillMaxWidth()) {
                    Text("Clear all conversations")
                }
            }
        }
    }
}

@Composable
private fun ProvidersUI(
    context: android.content.Context,
    scope: kotlinx.coroutines.CoroutineScope,
    providers: List<AiProvider>,
    defaultId: String,
    onChanged: (List<AiProvider>, String) -> Unit
) {
    var editing by remember { mutableStateOf<AiProvider?>(null) }
    var adding by remember { mutableStateOf(false) }
    var testResult by remember { mutableStateOf<AiTestResult?>(null) }
    var modelsList by remember { mutableStateOf<List<String>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }

    fun persist(list: List<AiProvider>, def: String) {
        onChanged(list, def)
        scope.launch {
            AiPrefs.saveProviders(context, list)
            AiPrefs.setDefaultProvider(context, def)
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("AI Providers", color = Color(0xFFF5F6FA), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
        Text(
            "API keys Android Keystore mein encrypted hokar save hote hain. Kabhi logs mein nahi aate. Provider request format alag hota hai — adapter har type ke hisaab se bhejta hai.",
            color = Color(0xFFA4AAB8), style = MaterialTheme.typography.bodySmall
        )

        if (providers.isEmpty()) {
            Surface(color = Color(0xFF20232E), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Koi provider nahi. 'Add Provider' dabao aur OpenAI-compatible / Gemini / OpenRouter endpoint daalo.",
                    color = Color(0xFF707888), style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        providers.forEach { p ->
            val isDefault = p.id == defaultId
            Surface(color = if (isDefault) Color(0xFF00CBA5).copy(alpha = 0.10f) else Color(0xFF20232E), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(p.name, color = Color(0xFFF5F6FA), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text("${p.type} • ${p.model.ifBlank { "model not set" }}", color = Color(0xFFA4AAB8), style = MaterialTheme.typography.labelSmall)
                        }
                        if (isDefault) {
                            Surface(color = Color(0xFF00CBA5), shape = RoundedCornerShape(999.dp)) {
                                Text("DEFAULT", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                            }
                        }
                        IconButton(onClick = { editing = p }) { Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = Color(0xFF00CBA5), modifier = Modifier.size(18.dp)) }
                        IconButton(onClick = { persist(providers.filterNot { it.id == p.id }, if (defaultId == p.id) "" else defaultId) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = Color(0xFFFF5B65), modifier = Modifier.size(18.dp))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            busy = true; testResult = null
                            scope.launch {
                                testResult = AiEngine.testConnection(p)
                                busy = false
                            }
                        }, shape = RoundedCornerShape(10.dp), enabled = !busy) {
                            Text("Test", color = Color(0xFF00CBA5))
                        }
                        OutlinedButton(onClick = {
                            busy = true; modelsList = emptyList()
                            scope.launch {
                                modelsList = AiEngine.fetchModels(p)
                                busy = false
                            }
                        }, shape = RoundedCornerShape(10.dp), enabled = !busy) {
                            Text("Fetch models", color = Color(0xFF00CBA5))
                        }
                        if (!isDefault) {
                            TextButton(onClick = { persist(providers, p.id) }) { Text("Set default", color = Color(0xFF00CBA5)) }
                        }
                    }
                    if (modelsList.isNotEmpty()) {
                        Text("Models: ${modelsList.take(8).joinToString(", ")}", color = Color(0xFFA4AAB8), style = MaterialTheme.typography.labelSmall)
                    }
                    testResult?.let { r ->
                        Text(
                            if (r.ok) "✔ ${r.message}" else "✘ ${r.message}",
                            color = if (r.ok) Color(0xFF00CBA5) else Color(0xFFFF5B65),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        Button(onClick = { adding = true }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00CBA5)), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Add Provider")
        }
    }

    if (adding) ProviderFormDialog(null, { cfg, key ->
        val enc = key.takeIf { it.isNotBlank() }?.let { AiKeystore.encrypt(it) } ?: ""
        val p = cfg.copy(apiKeyEnc = enc)
        persist(providers + p, if (defaultId.isBlank()) p.id else defaultId)
        adding = false
    }, { adding = false })

    editing?.let { existing ->
        ProviderFormDialog(existing, { cfg, key ->
            val enc = key.takeIf { it.isNotBlank() }?.let { AiKeystore.encrypt(it) } ?: existing.apiKeyEnc
            val p = cfg.copy(apiKeyEnc = enc)
            persist(providers.map { if (it.id == p.id) p else it }, defaultId)
            editing = null
        }, { editing = null })
    }
}

@Composable
private fun ProviderFormDialog(
    initial: AiProvider?,
    onSubmit: (AiProvider, String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var type by remember { mutableStateOf(initial?.type ?: "openai") }
    var baseUrl by remember { mutableStateOf(initial?.baseUrl ?: "") }
    var model by remember { mutableStateOf(initial?.model ?: "") }
    var apiKey by remember { mutableStateOf("") }
    var temp by remember { mutableFloatStateOf(initial?.temperature?.toFloat() ?: 0.7f) }
    var maxT by remember { mutableStateOf((initial?.maxTokens ?: 1024).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF20232E),
        title = { Text(if (initial == null) "Add AI Provider" else "Edit Provider", color = Color(0xFFF5F6FA), fontWeight = FontWeight.Black) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("openai" to "OpenAI", "gemini" to "Gemini", "openrouter" to "OpenRouter").forEach { (id, l) ->
                        FilterChip(selected = type == id, onClick = { type = id }, label = { Text(l) })
                    }
                }
                OutlinedTextField(baseUrl, { baseUrl = it }, label = { Text("Base URL (e.g. https://api.openai.com/v1)") }, singleLine = true)
                OutlinedTextField(model, { model = it }, label = { Text("Model") }, singleLine = true)
                OutlinedTextField(apiKey, { apiKey = it }, label = { Text(if (initial == null) "API Key" else "New API key (blank = rahegi)") }, singleLine = true)
                Text("Temperature: ${"%.2f".format(temp)}", color = Color(0xFFA4AAB8), style = MaterialTheme.typography.labelMedium)
                Slider(value = temp, onValueChange = { temp = it }, valueRange = 0f..1.5f)
                OutlinedTextField(maxT, { maxT = it }, label = { Text("Max tokens") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = {
                onSubmit(
                    AiProvider(
                        id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                        name = name.trim(), type = type, baseUrl = baseUrl.trim().trimEnd('/'),
                        model = model.trim(), temperature = temp.toDouble(),
                        maxTokens = maxT.toIntOrNull() ?: 1024, enabled = true
                    ),
                    apiKey
                )
            }, enabled = name.isNotBlank() && baseUrl.isNotBlank(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00CBA5)), shape = RoundedCornerShape(10.dp)) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Color(0xFFA4AAB8)) } }
    )
}
