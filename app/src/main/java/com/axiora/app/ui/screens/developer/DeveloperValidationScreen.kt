package com.axiora.app.ui.screens.developer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.axiora.app.domain.models.PipelineTrace

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperValidationScreen(
    viewModel: DeveloperValidationViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var inputText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Axiora Validation Dashboard") },
                actions = {
                    Button(
                        onClick = { viewModel.executeGoldenDataset() },
                        enabled = !state.isRunningBatch
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Run Dataset")
                        Spacer(Modifier.width(4.dp))
                        Text(if (state.isRunningBatch) "Running..." else "Run Golden Dataset")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Input Area
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Simulate Voice Command...") }
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            viewModel.executeSingleCommand(inputText)
                            inputText = ""
                        }
                    },
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(12.dp))
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                }
            }

            // Metrics Dashboard Area
            if (state.totalRuns > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MetricBox("Task Success", String.format("%.1f%%", state.taskSuccessRate))
                    MetricBox("Intent Acc.", String.format("%.1f%%", state.intentAccuracy))
                    MetricBox("LLM Rate", String.format("%.1f%%", state.llmInvocationRate))
                    MetricBox("Clarify Rate", String.format("%.1f%%", state.clarificationRate))
                    MetricBox("Avg Latency", "${state.averageLatency}ms")
                }
            }

            // Two Pane Layout for Tablet/Desktop style validation
            Row(modifier = Modifier.fillMaxSize()) {
                // History List
                LazyColumn(
                    modifier = Modifier
                        .weight(0.35f)
                        .fillMaxHeight()
                        .padding(start = 16.dp, end = 8.dp)
                ) {
                    items(state.traces) { trace ->
                        TraceHistoryItem(
                            trace = trace,
                            isSelected = state.selectedTrace?.commandId == trace.commandId,
                            onClick = { viewModel.selectTrace(trace) }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                // Inspector Pane
                Box(
                    modifier = Modifier
                        .weight(0.65f)
                        .fillMaxHeight()
                        .padding(start = 8.dp, end = 16.dp, bottom = 16.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    state.selectedTrace?.let {
                        TraceInspector(it)
                    } ?: run {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Select a trace to inspect", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TraceHistoryItem(trace: PipelineTrace, isSelected: Boolean, onClick: () -> Unit) {
    val containerColor = when {
        isSelected -> MaterialTheme.colorScheme.primaryContainer
        trace.requiresClarification -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.surface
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(trace.rawInput, style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val color = when {
                    trace.requiresClarification -> Color(0xFFFF9800) // Orange
                    trace.isSuccess -> Color(0xFF4CAF50)
                    else -> Color(0xFFF44336)
                }
                Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(4.dp)).background(color))
                Spacer(modifier = Modifier.width(4.dp))
                Text("${trace.totalTime} ms", style = MaterialTheme.typography.labelSmall)
                Spacer(modifier = Modifier.weight(1f))
                val label = if (trace.requiresClarification) "CLARIFY" else trace.intentResult?.intent ?: "UNKNOWN"
                Text(label, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
fun TraceInspector(trace: PipelineTrace) {
    LazyColumn(modifier = Modifier.padding(16.dp)) {
        item {
            Text("Pipeline Timing Metrics", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MetricBox("Language", "${trace.languageEngineTime} ms")
                MetricBox("Intent", "${trace.intentEngineTime} ms")
                MetricBox("Planner", "${trace.plannerTime} ms")
                MetricBox("Execution", "${trace.executionTime} ms")
            }
            Spacer(modifier = Modifier.height(16.dp))
            Divider()
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            Text("1. Language Normalization", style = MaterialTheme.typography.titleMedium)
            JsonBlock("""
                {
                  "normalized": "${trace.canonicalCommand?.normalizedText}",
                  "language": "${trace.canonicalCommand?.language}"
                }
            """.trimIndent())
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            Text("2. Intent Recognition", style = MaterialTheme.typography.titleMedium)
            JsonBlock("""
                {
                  "intent": "${trace.intentResult?.intent}",
                  "confidence": ${trace.intentResult?.confidence},
                  "source": "${trace.intentResult?.source}",
                  "entities": ${trace.intentResult?.entities?.map { "\"${it.key}\": \"${it.value}\"" }}
                }
            """.trimIndent())
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            Text("3. ExecutionGraph", style = MaterialTheme.typography.titleMedium)
            JsonBlock("""
                {
                  "riskLevel": "${trace.executionGraph?.riskLevel}",
                  "nodes": [
                    ${trace.executionGraph?.nodes?.joinToString(",\n") { "{\"nodeId\": \"${it.nodeId}\", \"skillId\": \"${it.skillId}\", \"dependsOn\": ${it.dependsOn}}" }}
                  ]
                }
            """.trimIndent())
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            Text("4. Skill & Connector Execution", style = MaterialTheme.typography.titleMedium)
            JsonBlock("""
                [
                  ${trace.skillResults.joinToString(",\n") { "{\"success\": ${it.success}, \"message\": \"${it.message}\"}" }}
                ]
            """.trimIndent())
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (trace.failureReason != null) {
            item {
                Text("5. Pipeline Interruption", style = MaterialTheme.typography.titleMedium, color = Color(0xFFF44336))
                JsonBlock("""
                    {
                      "reason": "${trace.failureReason}"
                    }
                """.trimIndent())
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun MetricBox(label: String, value: String) {
    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun JsonBlock(jsonString: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1E1E1E), RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text(
            text = jsonString,
            color = Color(0xFFD4D4D4),
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodySmall
        )
    }
}
