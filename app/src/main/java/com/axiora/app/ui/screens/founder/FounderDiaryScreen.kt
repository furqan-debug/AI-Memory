package com.axiora.app.ui.screens.founder

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FounderDiaryScreen(
    viewModel: FounderDiaryViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var inputText by remember { mutableStateOf("") }
    
    val context = LocalContext.current
    var isRecording by remember { mutableStateOf(false) }
    var hasRecordAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasRecordAudioPermission = isGranted
    }

    val speechRecognizer = remember { SpeechRecognizer.createSpeechRecognizer(context) }
    
    DisposableEffect(Unit) {
        val listener = object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                isRecording = false
            }
            override fun onError(error: Int) {
                isRecording = false
            }
            override fun onResults(results: Bundle?) {
                isRecording = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    val recognizedText = matches[0]
                    viewModel.executeCommand(recognizedText)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        }
        speechRecognizer.setRecognitionListener(listener)
        
        onDispose {
            speechRecognizer.destroy()
        }
    }

    fun startListening() {
        if (!hasRecordAudioPermission) {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        }
        speechRecognizer.startListening(intent)
        isRecording = true
    }

    fun stopListening() {
        speechRecognizer.stopListening()
        isRecording = false
    }

    val pulseAnim = rememberInfiniteTransition()
    val pulseScale by pulseAnim.animateFloat(
        initialValue = 1f,
        targetValue = if (isRecording) 1.2f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Axiora Executive Assistant") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        Color(0xFF0D0D16)
                    )
                ))
        ) {
            // Dogfooding Dashboard
            if (state.commandsExecuted > 0) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Dogfooding Impact", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            Text("Frustration: ${state.frustrationScore}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            DashboardMetric("Cmds", "${state.commandsExecuted}")
                            DashboardMetric("Saved", "${state.timeSavedMinutes}m")
                            DashboardMetric("Clarify", "${state.clarificationsTriggered}")
                            DashboardMetric("Correct", "${state.correctionsRequired}")
                            DashboardMetric("Fail", "${state.intentFailures + state.entityFailures + state.executionFailures}")
                        }
                        if (state.topFailureReason != "None") {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Top Failure: ${state.topFailureReason}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        }
                    }
                }
            }

            // Timeline
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                itemsIndexed(state.entries) { index, entry ->
                    DiaryEntryItem(
                        entry = entry,
                        onFeedback = { feedback -> viewModel.submitFeedback(index, feedback) }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            // Input Area
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(28.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Speak or type...", color = Color.Gray) },
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        cursorColor = MaterialTheme.colorScheme.primary
                    )
                )
                
                if (inputText.isNotBlank()) {
                    IconButton(
                        onClick = {
                            viewModel.executeCommand(inputText)
                            inputText = ""
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .background(MaterialTheme.colorScheme.primary, shape = CircleShape)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                    }
                } else {
                    IconButton(
                        onClick = {
                            if (isRecording) stopListening() else startListening()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .scale(pulseScale)
                            .background(
                                if (isRecording) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary, 
                                shape = CircleShape
                            )
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Mic", tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
    }
}

@Composable
fun DiaryEntryItem(entry: DogfoodingEntry, onFeedback: (FeedbackType) -> Unit) {
    val trace = entry.trace
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    val timeStr = sdf.format(Date())

    val isClarification = trace.requiresClarification
    val isFailed = !trace.isSuccess && !isClarification

    val containerColor = when {
        isClarification -> Color(0xFF3E2723).copy(alpha = 0.4f) // Dark Orange-ish
        isFailed -> MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
    }
    
    val statusColor = when {
        isClarification -> Color(0xFFFFB74D) // Amber
        isFailed -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.secondary
    }

    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(timeStr, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Spacer(modifier = Modifier.width(8.dp))
                val statusText = when {
                    isClarification -> "CLARIFICATION REQUIRED"
                    isFailed -> "FAILED"
                    else -> trace.intentResult?.intent ?: "EXECUTED"
                }
                Text(statusText, style = MaterialTheme.typography.labelSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = statusColor)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            Text("\"${trace.rawInput}\"", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            
            if (isClarification) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Axiora: ${trace.failureReason}", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFFFB74D))
            } else if (trace.canonicalCommand?.normalizedText != trace.rawInput) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Resolved as: \"${trace.canonicalCommand?.normalizedText}\"", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2E).copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("PIPELINE TRACE DEBUGGER", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Transcript: ${trace.rawInput}", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                        Text("Language: ${trace.canonicalCommand?.language ?: "Unknown"}", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                        Text("Intent: ${trace.intentResult?.intent ?: "Unknown"} (Conf: ${trace.intentResult?.confidence ?: 0f})", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                        Text("Entities: ${trace.intentResult?.entities ?: "{}"}", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                        Text("Nodes: ${trace.executionGraph?.nodes?.map { it.skillId } ?: "[]"}", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                        if (trace.failureReason != null) {
                            Text("Failure: ${trace.failureReason}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }
                        Text("Latency: ${trace.totalTime}ms", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Feedback Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                FeedbackButton(
                    icon = Icons.Default.Done,
                    label = "Helpful",
                    isSelected = entry.feedback == FeedbackType.HELPFUL,
                    selectedColor = Color(0xFF4CAF50),
                    onClick = { onFeedback(FeedbackType.HELPFUL) }
                )
                FeedbackButton(
                    icon = Icons.Default.Face,
                    label = "Neutral",
                    isSelected = entry.feedback == FeedbackType.NEUTRAL,
                    selectedColor = Color(0xFFFFC107),
                    onClick = { onFeedback(FeedbackType.NEUTRAL) }
                )
                FeedbackButton(
                    icon = Icons.Default.Close,
                    label = "Frustrating",
                    isSelected = entry.feedback == FeedbackType.FRUSTRATING,
                    selectedColor = Color(0xFFF44336),
                    onClick = { onFeedback(FeedbackType.FRUSTRATING) }
                )
            }
        }
    }
}

@Composable
fun FeedbackButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit
) {
    val contentColor = if (isSelected) selectedColor else Color.Gray
    val bgColor = if (isSelected) selectedColor.copy(alpha = 0.15f) else Color.Transparent

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Icon(icon, contentDescription = label, tint = contentColor, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = contentColor)
    }
}
