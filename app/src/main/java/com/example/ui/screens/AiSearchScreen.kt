package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.SavedAiAnswer
import com.example.ui.components.AiAnswerCard
import com.example.ui.components.MathRenderer
import com.example.ui.viewmodel.StatsViewModel
import kotlinx.coroutines.launch

enum class ChatSender { USER, ASSISTANT }

data class ChatMessage(
    val sender: ChatSender,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isError: Boolean = false
)

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AiSearchScreen(viewModel: StatsViewModel) {
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val savedAnswers by viewModel.savedAiAnswers.collectAsStateWithLifecycle()
    val homeSearchQuery by viewModel.homeSearchQuery.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var queryInput by remember { mutableStateOf("") }
    var historyDropdownExpanded by remember { mutableStateOf(false) }

    // Chat History State
    val chatHistory = remember {
        mutableStateListOf(
            ChatMessage(
                sender = ChatSender.ASSISTANT,
                text = "Hello! I am your research assistant. Ask me anything about statistics, hypothesis tests, distributions, mathematical derivations, or R code strategies."
            )
        )
    }

    // Sync search queries entered from the Home screen
    LaunchedEffect(homeSearchQuery) {
        if (homeSearchQuery.isNotBlank()) {
            queryInput = homeSearchQuery
            chatHistory.add(ChatMessage(sender = ChatSender.USER, text = homeSearchQuery))
            viewModel.clearHomeSearch()
            coroutineScope.launch {
                listState.animateScrollToItem(chatHistory.size - 1)
            }
        }
    }

    // Handle AI state transformations and stream answers to chatbot timeline
    LaunchedEffect(aiState) {
        when (aiState) {
            is StatsViewModel.AiState.Success -> {
                val ans = (aiState as StatsViewModel.AiState.Success).answer
                // Only add if not duplicates
                if (chatHistory.none { it.text == ans }) {
                    chatHistory.add(ChatMessage(sender = ChatSender.ASSISTANT, text = ans))
                }
                coroutineScope.launch {
                    listState.animateScrollToItem(chatHistory.size - 1)
                }
            }
            is StatsViewModel.AiState.Error -> {
                val errMsg = (aiState as StatsViewModel.AiState.Error).message
                if (chatHistory.none { it.text == errMsg }) {
                    chatHistory.add(ChatMessage(sender = ChatSender.ASSISTANT, text = errMsg, isError = true))
                }
                coroutineScope.launch {
                    listState.animateScrollToItem(chatHistory.size - 1)
                }
            }
            else -> {}
        }
    }

    val sampleSuggestions = listOf(
        "ANOVA assumptions & equations",
        "Derive raw Sample Variance formula",
        "R simple linear regression simulation",
        "Explain p-value statistical criteria"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Elite Header with History Session Loader
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChatBubble,
                            contentDescription = "StatMaster AI",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "StatMaster AI",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Claude-Style Analytical Workspace",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                }

                // History Dropdown triggers
                Box {
                    IconButton(onClick = { historyDropdownExpanded = true }) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "Saved Chat Notebooks",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    DropdownMenu(
                        expanded = historyDropdownExpanded,
                        onDismissRequest = { historyDropdownExpanded = false }
                    ) {
                        Text(
                            text = "LOCAL AI NOTEBOOK",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                        if (savedAnswers.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("Notebook is empty (no saved sheets)", fontSize = 12.sp) },
                                onClick = { historyDropdownExpanded = false }
                            )
                        } else {
                            savedAnswers.forEach { answer ->
                                DropdownMenuItem(
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Bookmark,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    text = {
                                        Text(
                                            text = if (answer.query.length > 25) answer.query.take(25) + "..." else answer.query,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    },
                                    onClick = {
                                        historyDropdownExpanded = false
                                        chatHistory.add(ChatMessage(sender = ChatSender.USER, text = answer.query))
                                        chatHistory.add(ChatMessage(sender = ChatSender.ASSISTANT, text = answer.markdownAnswer))
                                        coroutineScope.launch {
                                            listState.animateScrollToItem(chatHistory.size - 1)
                                        }
                                    },
                                    trailingIcon = {
                                        IconButton(
                                            onClick = { viewModel.deleteAiAnswer(answer.id) },
                                            modifier = Modifier.size(20.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Delete",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Message Thread Frame
        Box(modifier = Modifier.weight(1f)) {
            if (chatHistory.size == 1 && chatHistory.first().sender == ChatSender.ASSISTANT && aiState is StatsViewModel.AiState.Idle) {
                // Empty state landing design
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.ChatBubble,
                        contentDescription = "Assistant logo",
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Expert Academic Statistics Assistant",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "StatMaster AI compiles LaTeX mathematical proofs, explains distributions, list assumptions, and generates sandboxed R scripts.",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "SUGGESTED DISCOVERIES",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        sampleSuggestions.forEach { prompt ->
                            Card(
                                onClick = {
                                    queryInput = ""
                                    chatHistory.add(ChatMessage(sender = ChatSender.USER, text = prompt))
                                    viewModel.askAiQuestion(prompt)
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ChatBubble,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = prompt,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Active chat window thread
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(chatHistory) { msg ->
                        MessageItem(
                            message = msg,
                            onSaveWorksheet = { query, answer ->
                                viewModel.askAiQuestion("") // Clear active status
                                Toast.makeText(context, "Worksheet added to local notebook!", Toast.LENGTH_SHORT).show()
                            },
                            onCopy = { text ->
                                clipboardManager.setText(AnnotatedString(text))
                                Toast.makeText(context, "Copied statement to clipboard", Toast.LENGTH_SHORT).show()
                            },
                            onOpenRWorkspace = { code ->
                                viewModel.setREditorPresetCode(code)
                                viewModel.navigateToSubScreen("r_workspace")
                            }
                        )
                    }

                    // Typing anim bubble during model requests
                    if (aiState is StatsViewModel.AiState.Loading) {
                        item {
                            TypingBubble()
                        }
                    }
                }
            }
        }

        // Suggestion Chips strip above input bar when active
        if (chatHistory.size > 1 && aiState !is StatsViewModel.AiState.Loading) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.background(MaterialTheme.colorScheme.background)
            ) {
                items(sampleSuggestions) { prompt ->
                    SuggestionChip(
                        onClick = {
                            chatHistory.add(ChatMessage(sender = ChatSender.USER, text = prompt))
                            viewModel.askAiQuestion(prompt)
                        },
                        label = { Text(prompt, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            labelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }

        // Input Console Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .navigationBarsPadding()
                    .imePadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = queryInput,
                    onValueChange = { queryInput = it },
                    placeholder = { Text("Ask statistics problem (e.g. explain p-value)", fontSize = 13.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp)),
                    textStyle = TextStyle(fontSize = 14.sp),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                    ),
                    maxLines = 4,
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                if (queryInput.isNotBlank()) {
                                    val q = queryInput
                                    queryInput = ""
                                    chatHistory.add(ChatMessage(sender = ChatSender.USER, text = q))
                                    viewModel.askAiQuestion(q)
                                    coroutineScope.launch {
                                        listState.animateScrollToItem(chatHistory.size - 1)
                                    }
                                }
                            },
                            enabled = queryInput.isNotBlank() && aiState !is StatsViewModel.AiState.Loading
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Query Agent",
                                tint = if (queryInput.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                )
            }
        }
    }
}

// Bouncing Typing loading indicator element
@Composable
fun TypingBubble() {
    Row(
        modifier = Modifier
            .requiredWidth(120.dp)
            .height(54.dp)
            .clip(RoundedCornerShape(16.dp, 16.dp, 16.dp, 2.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val infiniteTransition = rememberInfiniteTransition()
        listOf(0, 150, 300).forEach { delay ->
            val dY by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = -8f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 400, delayMillis = delay, easing = LinearOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .offset(y = dY.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.8f), CircleShape)
            )
        }
    }
}

@Composable
fun MessageItem(
    message: ChatMessage,
    onSaveWorksheet: (String, String) -> Unit,
    onCopy: (String) -> Unit,
    onOpenRWorkspace: (String) -> Unit
) {
    val isUser = message.sender == ChatSender.USER

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .padding(end = 8.dp, top = 4.dp)
                    .size(28.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Android,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f, fill = false),
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
        ) {
            val cardShape = if (isUser) {
                RoundedCornerShape(18.dp, 18.dp, 2.dp, 18.dp)
            } else {
                RoundedCornerShape(18.dp, 18.dp, 18.dp, 2.dp)
            }

            val containerColor = if (isUser) {
                MaterialTheme.colorScheme.primary
            } else if (message.isError) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            }

            val contentColor = if (isUser) {
                Color.White
            } else if (message.isError) {
                MaterialTheme.colorScheme.onErrorContainer
            } else {
                MaterialTheme.colorScheme.onSurface
            }

            Card(
                shape = cardShape,
                colors = CardDefaults.cardColors(
                    containerColor = containerColor,
                    contentColor = contentColor
                ),
                border = if (isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                modifier = Modifier.widthIn(max = 310.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    if (isUser) {
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 20.sp
                        )
                    } else if (message.text.trim().startsWith("{")) {
                        // Structured analysis layout
                        AiAnswerCard(
                            rawText = message.text,
                            onReset = {}
                        )
                    } else {
                        // Check for embedded R code segments manually
                        val parsedBlocks = remember(message.text) { parseMessageText(message.text) }

                        parsedBlocks.forEach { block ->
                            when (block) {
                                is MessageBlock.Text -> {
                                    MathRenderer(
                                        text = block.content,
                                        isDark = isSystemInDarkTheme(),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                is MessageBlock.RCode -> {
                                    RCodeTerminalCard(
                                        code = block.content,
                                        onCopy = { onCopy(block.content) },
                                        onEvaluate = { onOpenRWorkspace(block.content) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Msg Actions toolbar for AI responses
            if (!isUser && !message.isError) {
                Row(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { onCopy(message.text) },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy Response",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    IconButton(
                        onClick = { onSaveWorksheet("Statistical Query", message.text) },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkBorder,
                            contentDescription = "Save to Local Notebook",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

// Custom R Terminal code blocks
@Composable
fun RCodeTerminalCard(
    code: String,
    onCopy: () -> Unit,
    onEvaluate: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E24))
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2E2E38))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Color(0xFF10B981), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "R CONSOLE SNIPPET",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE2E8F0)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = onCopy, modifier = Modifier.size(20.dp)) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy code",
                            tint = Color(0xFFA0AEC0),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                // Syntax Highlight Simulation
                Text(
                    text = code.trim(),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = Color(0xFF38BDF8), // Cyan code lines
                    lineHeight = 16.sp,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onEvaluate,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Code,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Run in R Workspace", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// Simple text splitter parsing out ```R ... ``` blocks
sealed class MessageBlock {
    data class Text(val content: String) : MessageBlock()
    data class RCode(val content: String) : MessageBlock()
}

fun parseMessageText(text: String): List<MessageBlock> {
    val blocks = mutableListOf<MessageBlock>()
    val codeRegex = Regex("(?s)```(?:r|R)?([\\s\\S]*?)```")
    var lastIdx = 0

    codeRegex.findAll(text).forEach { match ->
        val textSegment = text.substring(lastIdx, match.range.first)
        if (textSegment.isNotBlank()) {
            blocks.add(MessageBlock.Text(textSegment))
        }

        val codeSegment = match.groups[1]?.value ?: ""
        if (codeSegment.isNotBlank()) {
            blocks.add(MessageBlock.RCode(codeSegment))
        }

        lastIdx = match.range.last + 1
    }

    if (lastIdx < text.length) {
        val finalSegment = text.substring(lastIdx)
        if (finalSegment.isNotBlank()) {
            blocks.add(MessageBlock.Text(finalSegment))
        }
    }

    if (blocks.isEmpty()) {
        blocks.add(MessageBlock.Text(text))
    }

    return blocks
}
