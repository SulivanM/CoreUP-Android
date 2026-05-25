package com.coreup.app.ui.screens.ai

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coreup.app.BuildConfig
import com.coreup.app.data.api.RetrofitClient
import com.coreup.app.data.models.AnthropicMessage
import com.coreup.app.data.models.AnthropicRequest
import com.coreup.app.data.models.ChatMessage
import com.coreup.app.ui.components.CoreTopBar
import com.coreup.app.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val SYSTEM_PROMPT = """Tu es CoreAI, l'assistant fitness IA de l'app CoreUP.
Tu es expert en musculation, nutrition sportive et récupération.
Tu réponds en français, de façon concise et actionnable.
Tu peux suggérer des exercices, corriger des programmes, donner des conseils nutrition.
Tu utilises des emojis avec modération pour rendre les réponses plus lisibles.
Tes réponses sont précises, basées sur la science du sport."""

@HiltViewModel
class AiViewModel @Inject constructor() : ViewModel() {
    private val _messages = MutableStateFlow<List<ChatMessage>>(listOf(
        ChatMessage("assistant", "Bonjour ! 💪 Je suis **CoreAI**, ton coach fitness IA.\n\nComment puis-je t'aider aujourd'hui ? Je peux :\n• Analyser ton programme\n• Te suggérer des exercices\n• Donner des conseils nutrition\n• Répondre à tes questions fitness")
    ))
    val messages: StateFlow<List<ChatMessage>> = _messages

    private val _input   = MutableStateFlow("")
    val input: StateFlow<String> = _input

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error   = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun onInput(v: String) { _input.value = v }

    fun send() {
        val msg = _input.value.trim()
        if (msg.isBlank() || _loading.value) return
        _input.value = ""
        _error.value = null

        val userMsg = ChatMessage("user", msg)
        _messages.value = _messages.value + userMsg

        viewModelScope.launch {
            _loading.value = true
            try {
                val history = _messages.value
                    .filter { it.role != "system" }
                    .map { AnthropicMessage(it.role, it.content) }

                val req = AnthropicRequest(
                    system   = SYSTEM_PROMPT,
                    messages = history
                )
                val res = RetrofitClient.anthropicApi.sendMessage(
                    apiKey  = BuildConfig.ANTHROPIC_API_KEY,
                    version = "2023-06-01",
                    request = req
                )
                if (res.isSuccessful) {
                    val text = res.body()?.content?.firstOrNull()?.text ?: "…"
                    _messages.value = _messages.value + ChatMessage("assistant", text)
                } else {
                    _error.value = "Erreur API (${res.code()})"
                    _messages.value = _messages.value.dropLast(1)
                }
            } catch (e: Exception) {
                _error.value = "Connexion impossible"
                _messages.value = _messages.value.dropLast(1)
            }
            _loading.value = false
        }
    }

    fun clearHistory() {
        _messages.value = listOf(
            ChatMessage("assistant", "Historique effacé. 🧹 Comment puis-je t'aider ?")
        )
    }
}

@Composable
fun AiScreen(onBack: () -> Unit, vm: AiViewModel = hiltViewModel()) {
    val messages by vm.messages.collectAsState()
    val input    by vm.input.collectAsState()
    val loading  by vm.loading.collectAsState()
    val error    by vm.error.collectAsState()
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Black)
            .systemBarsPadding()
    ) {
        CoreTopBar(
            title  = "CORE AI",
            onBack = onBack,
            actions = {
                IconButton(onClick = vm::clearHistory) {
                    Icon(Icons.Default.Refresh, null, tint = WhiteMuted)
                }
            }
        )

        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(BlackCard)
                .border(1.dp, BlackBorder, RoundedCornerShape(8.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val inf = rememberInfiniteTransition(label = "ai_pulse")
            val a by inf.animateFloat(
                initialValue = 0.4f, targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(1200, easing = EaseInOut), RepeatMode.Reverse),
                label = "ai_a"
            )
            Box(
                modifier = Modifier.size(8.dp).clip(RoundedCornerShape(50))
                    .background(White.copy(alpha = a))
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "Propulsé par Claude (Anthropic)",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp)
            )
        }

        LazyColumn(
            state  = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.hashCode() }) { msg ->
                MessageBubble(msg)
            }
            if (loading) item { TypingIndicator() }
        }

        AnimatedVisibility(visible = error != null) {
            Text(
                error ?: "",
                color    = Error,
                style    = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BlackSurface)
                .border(1.dp, BlackBorder, RoundedCornerShape(0.dp))
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .imePadding(),
            verticalAlignment = Alignment.Bottom
        ) {
            OutlinedTextField(
                value         = input,
                onValueChange = vm::onInput,
                placeholder   = { Text("Pose ta question...", color = WhiteFaint) },
                modifier      = Modifier.weight(1f),
                colors        = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = White,
                    unfocusedBorderColor = BlackBorder,
                    focusedTextColor     = White,
                    unfocusedTextColor   = WhiteDim,
                    cursorColor          = White
                ),
                shape    = RoundedCornerShape(8.dp),
                maxLines = 4
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick  = vm::send,
                enabled  = input.isNotBlank() && !loading,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (input.isNotBlank() && !loading) White else BlackElevated)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Envoyer",
                    tint = if (input.isNotBlank() && !loading) Black else WhiteFaint
                )
            }
        }
    }
}

@Composable
private fun MessageBubble(msg: ChatMessage) {
    val isUser = msg.role == "user"

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    AnimatedVisibility(
        visible = visible,
        enter   = fadeIn(tween(200)) + if (isUser) slideInHorizontally(tween(200)) { it / 2 }
                  else slideInHorizontally(tween(200)) { -it / 2 }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
        ) {
            if (!isUser) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(50))
                        .background(BlackElevated)
                        .border(1.dp, BlackBorder, RoundedCornerShape(50)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("AI", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp))
                }
                Spacer(Modifier.width(8.dp))
            }

            Box(
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart    = if (isUser) 16.dp else 4.dp,
                            topEnd      = if (isUser) 4.dp else 16.dp,
                            bottomStart = 16.dp,
                            bottomEnd   = 16.dp
                        )
                    )
                    .background(if (isUser) White else BlackCard)
                    .border(
                        1.dp,
                        if (isUser) White.copy(0.3f) else BlackBorder,
                        RoundedCornerShape(
                            topStart    = if (isUser) 16.dp else 4.dp,
                            topEnd      = if (isUser) 4.dp else 16.dp,
                            bottomStart = 16.dp,
                            bottomEnd   = 16.dp
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text  = msg.content,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = if (isUser) Black else WhiteDim,
                        lineHeight = 20.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun TypingIndicator() {
    val inf = rememberInfiniteTransition(label = "typing")
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp))
            .background(BlackCard)
            .border(1.dp, BlackBorder, RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { i ->
            val alpha by inf.animateFloat(
                initialValue = 0.2f,
                targetValue  = 1f,
                animationSpec = infiniteRepeatable(
                    animation  = tween(600, delayMillis = i * 200, easing = EaseInOut),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot_$i"
            )
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(RoundedCornerShape(50))
                    .alpha(alpha)
                    .background(WhiteMuted)
            )
        }
    }
}
