package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.SkyVoiceController
import com.example.model.ChatMessage
import com.example.model.SkyLanguage
import com.example.model.SkyMood
import com.example.model.StudentProfile
import com.example.ui.components.SkyAvatarView
import com.example.ui.components.SkyMiniVisor
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MidnightNavy
import com.example.viewmodel.AiTaskState

@Composable
fun SkyMentorScreen(
    profile: StudentProfile?,
    messages: List<ChatMessage>,
    aiState: AiTaskState,
    voiceAutoSpeak: Boolean,
    onSendMessage: (String, ((String, SkyLanguage) -> Unit)?) -> Unit,
    onLanguageSelected: (SkyLanguage) -> Unit,
    onClearError: () -> Unit
) {
    val context = LocalContext.current
    val voiceController = remember(context) { SkyVoiceController(context) }
    DisposableEffect(voiceController) {
        onDispose { voiceController.release() }
    }

    val isSpeaking by voiceController.isSpeaking.collectAsStateWithLifecycle()
    val isListening by voiceController.isListening.collectAsStateWithLifecycle()
    val voiceError by voiceController.voiceError.collectAsStateWithLifecycle()

    val activeLanguage = profile?.resolvedLanguage() ?: SkyLanguage.ENGLISH
    var inputText by rememberSaveable { mutableStateOf("") }
    var micPermissionNote by rememberSaveable { mutableStateOf<String?>(null) }

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            micPermissionNote = null
            voiceController.startListening(activeLanguage) { transcript ->
                inputText = transcript
            }
        } else {
            micPermissionNote = "Microphone access denied. Type your question below to chat with SKY."
        }
    }

    val quickPrompts = remember(activeLanguage) {
        when (activeLanguage) {
            SkyLanguage.SPANISH -> listOf(
                "Explícame StateFlow en Kotlin",
                "Dame un reto rápido de algoritmos",
                "¿Qué debo estudiar hoy?"
            )
            SkyLanguage.FRENCH -> listOf(
                "Explique-moi les coroutines Kotlin",
                "Donne-moi un mini défi de code",
                "Quel est mon prochain objectif ?"
            )
            SkyLanguage.HINDI -> listOf(
                "Kotlin StateFlow सरल भाषा में समझाएं",
                "मुझे एक छोटा कोडिंग चैलेंज दें",
                "आज मुझे क्या सीखना चाहिए?"
            )
            SkyLanguage.JAPANESE -> listOf(
                "KotlinのCoroutinesを簡単に教えて",
                "今日のミニ問題を出して",
                "次の学習ステップを提案して"
            )
            SkyLanguage.GERMAN -> listOf(
                "Erkläre Kotlin StateFlow einfach",
                "Gib mir eine kurze Coding-Aufgabe",
                "Was soll ich heute üben?"
            )
            else -> listOf(
                "Explain StateFlow simply",
                "Quiz me on Graph BFS",
                "Coach me on my focus track"
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("sky_mentor_screen")
    ) {
        // SKY Companion Interactive Header
        Surface(
            color = MidnightNavy,
            shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SkyAvatarView(
                        mood = profile?.resolvedMood() ?: SkyMood.CURIOUS,
                        isSpeaking = isSpeaking,
                        isListening = isListening,
                        size = 64.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SKY • Multilingual Mentor",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = when {
                                isListening -> "Listening in ${activeLanguage.displayName}..."
                                isSpeaking -> "Speaking in ${activeLanguage.displayName}..."
                                aiState == AiTaskState.Loading -> "Thinking with Gemini..."
                                else -> "Ready in ${activeLanguage.displayName}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CyanAccent
                        )
                    }
                    if (isSpeaking) {
                        IconButton(onClick = { voiceController.stopSpeaking() }) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = "Stop speaking",
                                tint = CyanAccent
                            )
                        }
                    }
                }

                // Language Selector Row
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = "Voice language",
                            tint = CyanAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    items(SkyLanguage.entries, key = { it.code }) { lang ->
                        FilterChip(
                            selected = lang == activeLanguage,
                            onClick = { onLanguageSelected(lang) },
                            label = { Text(lang.displayName) },
                            modifier = Modifier.testTag("lang_chip_${lang.code}")
                        )
                    }
                }
            }
        }

        // Chat Transcript
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatBubble(
                    message = msg,
                    mood = profile?.resolvedMood() ?: SkyMood.CURIOUS,
                    onReadAloud = {
                        voiceController.speak(msg.text, activeLanguage)
                    }
                )
            }

            if (aiState is AiTaskState.Error) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = aiState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = onClearError) {
                                Icon(
                                    imageVector = Icons.Rounded.Stop,
                                    contentDescription = "Dismiss error",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }

        // Voice / Permission feedback banner if needed
        val note = micPermissionNote ?: voiceError
        if (note != null) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        // Quick Prompt Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickPrompts) { prompt ->
                FilterChip(
                    selected = false,
                    onClick = {
                        onSendMessage(prompt) { reply, lang ->
                            if (voiceAutoSpeak) voiceController.speak(reply, lang)
                        }
                    },
                    label = { Text(prompt) }
                )
            }
        }

        // Bottom Input Composer
        Surface(
            tonalElevation = 3.dp,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = {
                        voiceController.clearError()
                        if (isListening) {
                            voiceController.stopListening()
                        } else {
                            val hasMic = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasMic) {
                                voiceController.startListening(activeLanguage) { transcript ->
                                    inputText = transcript
                                }
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    modifier = Modifier.testTag("sky_voice_mic_button")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isListening) MaterialTheme.colorScheme.tertiary
                        else MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Rounded.GraphicEq else Icons.Rounded.Mic,
                            contentDescription = if (isListening) "Stop listening" else "Speak to SKY",
                            tint = if (isListening) MaterialTheme.colorScheme.onTertiary
                            else MaterialTheme.colorScheme.secondary,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(22.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Ask SKY anything...") },
                    singleLine = false,
                    maxLines = 3,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sky_chat_input")
                )

                IconButton(
                    onClick = {
                        val toSend = inputText
                        inputText = ""
                        onSendMessage(toSend) { reply, lang ->
                            if (voiceAutoSpeak) voiceController.speak(reply, lang)
                        }
                    },
                    enabled = inputText.isNotBlank() && aiState != AiTaskState.Loading,
                    modifier = Modifier.testTag("sky_send_button")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (inputText.isNotBlank()) ElectricBlue else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send message",
                            tint = if (inputText.isNotBlank()) MaterialTheme.colorScheme.onSecondary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessage,
    mood: SkyMood,
    onReadAloud: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!message.isUser) {
            SkyMiniVisor(
                mood = mood,
                isSpeaking = message.isStreaming,
                modifier = Modifier.size(34.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        Card(
            shape = RoundedCornerShape(
                topStart = if (message.isUser) 18.dp else 6.dp,
                topEnd = if (message.isUser) 6.dp else 18.dp,
                bottomStart = 18.dp,
                bottomEnd = 18.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (message.isUser) ElectricBlue else MaterialTheme.colorScheme.surface
            ),
            border = if (message.isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(
                    text = if (message.text.isBlank() && message.isStreaming) "Thinking..." else message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (message.isUser) MaterialTheme.colorScheme.onSecondary
                    else MaterialTheme.colorScheme.onSurface
                )
                if (!message.isUser && !message.isStreaming && message.text.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(onClick = onReadAloud) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Read aloud",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
