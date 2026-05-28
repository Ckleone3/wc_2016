package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker
import com.example.data.model.ChatMessage
import com.example.ui.theme.*
import com.example.ui.viewmodel.PredictorViewModel
import com.example.util.SpeechRecognizerHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ChatScreen(
    viewModel: PredictorViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val chatHistory by viewModel.chatHistory.collectAsState()
    val isChatLoading = viewModel.isChatLoading
    val speechState by viewModel.speechState.collectAsState()
    val listState = rememberLazyListState()

    var showSourcesDialogText by remember { mutableStateOf<String?>(null) }
    var speechRecognizerHelper by remember { mutableStateOf<SpeechRecognizerHelper?>(null) }

    // Init speech-to-text helper
    DisposableEffect(Unit) {
        val helper = SpeechRecognizerHelper(
            context = context,
            onStateChanged = { state -> viewModel.updateSpeechState(state) },
            onResult = { text -> viewModel.handleSpeechResult(text) }
        )
        speechRecognizerHelper = helper
        onDispose {
            helper.destroy()
        }
    }

    // Scroll to bottom on updates
    LaunchedEffect(chatHistory.size, isChatLoading) {
        if (chatHistory.isNotEmpty()) {
            listState.animateScrollToItem(chatHistory.size - 1)
        }
    }

    // Speech Audio Recording Permissions Launcher
    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            speechRecognizerHelper?.startListening()
        } else {
            Toast.makeText(context, "Microphone permission is required to speak to the app.", Toast.LENGTH_LONG).show()
        }
    }

    fun handleMicClick() {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PermissionChecker.PERMISSION_GRANTED

        if (hasPermission) {
            speechRecognizerHelper?.startListening()
        } else {
            recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Chat Header Grounding Tag
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .background(BentoSubtleBg, RoundedCornerShape(24.dp))
                .border(1.dp, MatchBorder, RoundedCornerShape(24.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color.Green)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Google Search Grounding Engine Active",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = SportGreen
                )
                Text(
                    text = "Gemini will run live searches to answer questions with accuracy.",
                    fontSize = 10.sp,
                    color = BentoSlateText
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(
                onClick = { viewModel.clearChat() },
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteSweep,
                    contentDescription = "Clear History",
                    tint = BentoSlateText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Messages Box
        if (chatHistory.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = "Globe",
                        tint = SportGreen.copy(alpha = 0.4f),
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Ask WC Predictor AI",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Speak to the app or type questions! Ask about late May injuries, upcoming friendlies, squad rosters, or match calculations.",
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Dynamic Suggestions Cards
                    val suggestions = listOf(
                        "Who are Mexico's forwards for the opening match?",
                        "What is USA's historical head-to-head vs England?",
                        "Which team is predicted to win World Cup 2026?"
                    )

                    suggestions.forEach { suggestion ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { viewModel.sendChatMessage(suggestion) }
                                .border(0.5.dp, MatchBorder.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = suggestion,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(10.dp),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(
                    items = chatHistory,
                    key = { it.id }
                ) { chat ->
                    ChatBubble(
                        chat = chat,
                        onShowSources = { showSourcesDialogText = it }
                    )
                }

                if (isChatLoading) {
                    item {
                        TypingBubble()
                    }
                }
            }
        }

        // Send & Speak Dashboard Panel (Styled after Bento Vocal Box)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp, top = 8.dp),
            color = BentoDeepPurple,
            shape = RoundedCornerShape(28.dp),
            border = borderStroke(Color.Transparent)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Large Voice mic button
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(SportGreen)
                        .clickable { handleMicClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Speak Input",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Text Panel Input with white text colors
                TextField(
                    value = viewModel.chatTextInput,
                    onValueChange = { viewModel.chatTextInput = it },
                    placeholder = { Text("Ask about World Cup 2026...", fontSize = 13.sp, color = Color.White.copy(alpha = 0.6f)) },
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.weight(1f),
                    maxLines = 3
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Standard send button
                IconButton(
                    onClick = {
                        if (viewModel.chatTextInput.isNotBlank()) {
                            viewModel.sendChatMessage(viewModel.chatTextInput)
                        }
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (viewModel.chatTextInput.isNotBlank()) BentoHighlightBg else Color.White.copy(alpha = 0.1f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send",
                        tint = if (viewModel.chatTextInput.isNotBlank()) BentoDeepPurple else Color.White.copy(alpha = 0.4f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }

    // Voice overlay logic
    if (speechState != SpeechRecognizerHelper.SpeechState.Idle) {
        VoiceDialogOverlay(
            speechState = speechState,
            onCancel = { speechRecognizerHelper?.stopListening() }
        )
    }

    // Grounding Sources Dialog
    if (showSourcesDialogText != null) {
        AlertDialog(
            onDismissRequest = { showSourcesDialogText = null },
            confirmButton = {
                TextButton(onClick = { showSourcesDialogText = null }) {
                    Text("Close")
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Public, contentDescription = "Web", tint = SportGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Grounded Search Citations")
                }
            },
            text = {
                Text(
                    text = showSourcesDialogText ?: "",
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        )
    }
}

@Composable
fun borderStroke(color: Color) = androidx.compose.foundation.BorderStroke(1.dp, color)

@Composable
fun ChatBubble(
    chat: ChatMessage,
    onShowSources: (String) -> Unit
) {
    val alignEnd = chat.isUser
    val bubbleColor = if (alignEnd) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    }

    val bubbleShape = if (alignEnd) {
        RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp)
    } else {
        RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = bubbleColor,
            shape = bubbleShape,
            border = borderStroke(
                if (alignEnd) SportGreen.copy(alpha = 0.4f) else MatchBorder.copy(alpha = 0.2f)
            ),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = chat.text,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    style = MaterialTheme.typography.bodyMedium
                )

                if (chat.isVoice && alignEnd) {
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Voice Input",
                            tint = SportGreen,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Sent via voice", fontSize = 9.sp, color = SportGreen)
                    }
                }
            }
        }

        // If Grounding Sources exist, render source capsule
        if (!chat.isUser && !chat.sources.isNullOrEmpty()) {
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(SportGreen.copy(alpha = 0.1f))
                    .clickable { onShowSources(chat.sources) }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.FactCheck,
                    contentDescription = "Verified Sources",
                    tint = SportGreen,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Grounded via Google Search",
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = SportGreen
                )
            }
        }
    }
}

@Composable
fun TypingBubble() {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        shape = RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp),
        border = borderStroke(MatchBorder.copy(alpha = 0.15f)),
        modifier = Modifier
            .padding(vertical = 4.dp)
            .widthIn(max = 80.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val infiniteTransition = rememberInfiniteTransition()
            val scale1 by infiniteTransition.animateFloat(
                initialValue = 0.4f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(400, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
            val scale2 by infiniteTransition.animateFloat(
                initialValue = 0.4f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(400, delayMillis = 130, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
            val scale3 by infiniteTransition.animateFloat(
                initialValue = 0.4f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(400, delayMillis = 260, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )

            Box(modifier = Modifier.size(6.dp).scale(scale1).clip(CircleShape).background(SportGreen))
            Box(modifier = Modifier.size(6.dp).scale(scale2).clip(CircleShape).background(SportGreen))
            Box(modifier = Modifier.size(6.dp).scale(scale3).clip(CircleShape).background(SportGreen))
        }
    }
}

@Composable
fun VoiceDialogOverlay(
    speechState: SpeechRecognizerHelper.SpeechState,
    onCancel: () -> Unit
) {
    Dialog(onDismissRequest = onCancel) {
        Card(
            modifier = Modifier
                .width(280.dp)
                .border(1.dp, MatchBorder.copy(alpha = 0.4f), RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = DarkCard),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Header status
                val headerText = when (speechState) {
                    is SpeechRecognizerHelper.SpeechState.Listening -> "Listening..."
                    is SpeechRecognizerHelper.SpeechState.Recording -> "Speak Now"
                    is SpeechRecognizerHelper.SpeechState.Processing -> "Analyzing Speech..."
                    is SpeechRecognizerHelper.SpeechState.Error -> "Speech Error"
                    else -> "Voice Sync"
                }

                Text(
                    text = headerText,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Interactive Audio waves depending on state
                Box(
                    modifier = Modifier.size(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val infiniteTransition = rememberInfiniteTransition()
                    
                    if (speechState is SpeechRecognizerHelper.SpeechState.Recording) {
                        val rmsIntensity = speechState.rmsDb.coerceIn(0f, 15f)
                        val extraScale = 1.0f + (rmsIntensity / 15f)

                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .scale(extraScale)
                                .clip(CircleShape)
                                .background(SportGreen.copy(alpha = 0.25f))
                        )
                    } else if (speechState is SpeechRecognizerHelper.SpeechState.Listening) {
                        val pulseScale by infiniteTransition.animateFloat(
                            initialValue = 0.8f,
                            targetValue = 1.4f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1000, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            )
                        )
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .background(SportGreen.copy(alpha = 0.2f))
                        )
                    }

                    // Static micro capsule
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(SportGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (speechState is SpeechRecognizerHelper.SpeechState.Processing) Icons.Default.Downloading else Icons.Default.Mic,
                            contentDescription = "Voice Overlay",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Detail message
                val msg = when (speechState) {
                    is SpeechRecognizerHelper.SpeechState.Listening -> "Ready for voice input..."
                    is SpeechRecognizerHelper.SpeechState.Recording -> "Transcribing live: RMSDb db (${String.format("%.1f", speechState.rmsDb)})"
                    is SpeechRecognizerHelper.SpeechState.Processing -> "Interpreting dialect predictions..."
                    is SpeechRecognizerHelper.SpeechState.Error -> speechState.message
                    else -> "Talk freely about matches!"
                }

                Text(
                    text = msg,
                    fontSize = 12.sp,
                    color = if (speechState is SpeechRecognizerHelper.SpeechState.Error) Color.Red else Color.White.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Button(
                        onClick = onCancel,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.15f),
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

val DarkCard = Color(0xFF041C0F) // Premium pitch dark green
