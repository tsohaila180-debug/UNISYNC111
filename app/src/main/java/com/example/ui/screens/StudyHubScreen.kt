package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BookSectionEntity
import com.example.localization.AppStrings
import com.example.model.AiStudyUiState
import com.example.model.ChatMessage
import com.example.model.PomodoroPhase
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyHubScreen(
    strings: AppStrings,
    bookSections: List<BookSectionEntity>,
    selectedBookId: Long?,
    chatMessages: List<ChatMessage>,
    aiUiState: AiStudyUiState,
    pomodoroPhase: PomodoroPhase,
    pomodoroSecondsLeft: Int,
    isPomodoroRunning: Boolean,
    completedPomodoros: Int,
    onSelectBook: (Long) -> Unit,
    onAddBookSection: (String, String, String) -> Unit,
    onAskQuestion: (String) -> Unit,
    onSelectPomodoroPhase: (PomodoroPhase) -> Unit,
    onTogglePomodoro: () -> Unit,
    onResetPomodoro: () -> Unit
) {
    var questionText by remember { mutableStateOf("") }
    var showAddBookDialog by remember { mutableStateOf(false) }

    val activeBook = remember(bookSections, selectedBookId) {
        bookSections.firstOrNull { it.id == selectedBookId } ?: bookSections.firstOrNull()
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Visual Study Hub Banner
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_study_hub_banner),
                            contentDescription = strings.studyHubTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Black.copy(0.2f), Color.Black.copy(0.76f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Text(
                                text = strings.studyHubTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = strings.bookOnlyBadge,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
            }

            // Pomodoro Focus Timer Card
            item {
                PomodoroCard(
                    strings = strings,
                    phase = pomodoroPhase,
                    secondsLeft = pomodoroSecondsLeft,
                    isRunning = isPomodoroRunning,
                    completedSessions = completedPomodoros,
                    onSelectPhase = onSelectPomodoroPhase,
                    onToggle = onTogglePomodoro,
                    onReset = onResetPomodoro
                )
            }

            // Book-Only AI Study Assistant Section
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = strings.bookOnlyAiTitle,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = strings.bookOnlyAiTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            TextButton(
                                onClick = { showAddBookDialog = true },
                                modifier = Modifier.testTag("add_book_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = strings.addBookNotes, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.addBookNotes)
                            }
                        }

                        // Book Material Selector
                        Text(
                            text = strings.selectBookLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            bookSections.forEach { section ->
                                FilterChip(
                                    selected = section.id == activeBook?.id,
                                    onClick = { onSelectBook(section.id) },
                                    label = { Text("${section.courseCode}: ${section.title}") },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.MenuBook,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )
                            }
                        }

                        if (activeBook != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = activeBook.content.take(260) + if (activeBook.content.length > 260) "..." else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        // Question Input Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = questionText,
                                onValueChange = { questionText = it },
                                placeholder = { Text(strings.askBookPlaceholder) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("book_ai_input"),
                                maxLines = 3
                            )
                            Button(
                                onClick = {
                                    if (questionText.isNotBlank()) {
                                        onAskQuestion(questionText)
                                        questionText = ""
                                    }
                                },
                                enabled = aiUiState !is AiStudyUiState.Loading && aiUiState !is AiStudyUiState.Streaming,
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("book_ai_send_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = strings.send)
                            }
                        }

                        when (aiUiState) {
                            is AiStudyUiState.Loading -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    Text("Reading book excerpt...", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            is AiStudyUiState.Streaming -> {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = aiUiState.partialText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            is AiStudyUiState.Error -> {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = aiUiState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            else -> Unit
                        }
                    }
                }
            }

            // Chat Message History
            items(chatMessages, key = { it.id }) { msg ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (msg.isUser) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        msg.citedBookTitle?.let { bookTitle ->
                            Text(
                                text = bookTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (msg.isUser) {
                                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                        }
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (msg.isUser) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showAddBookDialog) {
        var title by remember { mutableStateOf("") }
        var code by remember { mutableStateOf("") }
        var content by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddBookDialog = false },
            title = { Text(strings.addBookNotes) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(strings.bookTitleHint) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it },
                        label = { Text("Course Code (e.g., CS201)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text(strings.bookContentHint) },
                        minLines = 4,
                        maxLines = 7,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddBookSection(title, code, content)
                        showAddBookDialog = false
                    }
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddBookDialog = false }) {
                    Text(strings.close)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PomodoroCard(
    strings: AppStrings,
    phase: PomodoroPhase,
    secondsLeft: Int,
    isRunning: Boolean,
    completedSessions: Int,
    onSelectPhase: (PomodoroPhase) -> Unit,
    onToggle: () -> Unit,
    onReset: () -> Unit
) {
    val total = phase.defaultSeconds.coerceAtLeast(1)
    val progress = (secondsLeft.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    val mins = secondsLeft / 60
    val secs = secondsLeft % 60
    val formatted = String.format(Locale.US, "%02d:%02d", mins, secs)
    val primary = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.primaryContainer

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Timer, contentDescription = strings.pomodoroTitle, tint = primary)
                    Text(
                        text = strings.pomodoroTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = track
                ) {
                    Text(
                        text = "$completedSessions ${strings.sessionsCompleted}",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = phase == PomodoroPhase.FOCUS,
                    onClick = { onSelectPhase(PomodoroPhase.FOCUS) },
                    label = { Text(strings.focusPhase) }
                )
                FilterChip(
                    selected = phase == PomodoroPhase.SHORT_BREAK,
                    onClick = { onSelectPhase(PomodoroPhase.SHORT_BREAK) },
                    label = { Text(strings.shortBreakPhase) }
                )
                FilterChip(
                    selected = phase == PomodoroPhase.LONG_BREAK,
                    onClick = { onSelectPhase(PomodoroPhase.LONG_BREAK) },
                    label = { Text(strings.longBreakPhase) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Box(
                    modifier = Modifier.size(110.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 10.dp.toPx()
                        drawArc(
                            color = track,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = primary,
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = formatted,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onToggle,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .testTag("pomodoro_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isRunning) strings.pause else strings.start
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isRunning) strings.pause else strings.start)
                    }
                    OutlinedButton(
                        onClick = onReset,
                        modifier = Modifier.testTag("pomodoro_reset_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = strings.reset, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.reset)
                    }
                }
            }
        }
    }
}
