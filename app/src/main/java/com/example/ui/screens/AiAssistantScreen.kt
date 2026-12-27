package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.theme.*
import com.example.viewmodel.YouLearnUiState

@Composable
fun AiAssistantScreen(
    state: YouLearnUiState,
    onBack: () -> Unit,
    onSelectTool: (String) -> Unit,
    onSelectPersonality: (AiPersonalityId) -> Unit,
    onSendPrompt: (String) -> Unit,
    onClearChat: () -> Unit
) {
    val lang = state.lang
    var promptDraft by remember { mutableStateOf("") }
    val selectedTool = state.aiTools.find { it.id == state.selectedAiToolId } ?: state.aiTools.first()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = tr(lang, "رجوع", "Back"))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(lang, "مساعد YouLearn التعليمي", "YouLearn Study Helper"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "${selectedTool.title} · ${state.selectedAiPersonality.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = VioletPurple
                            )
                        }
                        IconButton(onClick = onClearChat) {
                            Icon(Icons.Filled.Refresh, contentDescription = tr(lang, "محادثة جديدة", "New Chat"))
                        }
                    }

                    // Tools strip
                    Row(
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.aiTools.forEach { tool ->
                            val active = tool.id == state.selectedAiToolId
                            FilterChip(
                                selected = active,
                                onClick = { onSelectTool(tool.id) },
                                label = { Text(tool.title) }
                            )
                        }
                    }

                    // Personalities strip
                    Row(
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AiPersonalityId.entries.forEach { p ->
                            AssistChip(
                                onClick = { onSelectPersonality(p) },
                                label = { Text(p.label, style = MaterialTheme.typography.labelSmall) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = if (state.selectedAiPersonality == p) VioletPurple.copy(0.16f) else Color.Transparent
                                )
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                modifier = Modifier.navigationBarsPadding()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            tr(lang, "اشرح همزة القطع وألف الوصل", "Explain study strategy"),
                            tr(lang, "ملخص معادلات الحركة في الفيزياء", "Physics motion formulas"),
                            tr(lang, "نظّم لي جدول مذاكرة يومي", "Build a daily study plan"),
                            tr(lang, "قارن بين Stack و Queue", "Compare Stack vs Queue")
                        ).forEach { q ->
                            AssistChip(onClick = { onSendPrompt(q) }, label = { Text(q) })
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = promptDraft,
                            onValueChange = { promptDraft = it },
                            placeholder = {
                                Text(tr(lang, selectedTool.placeholderAr, selectedTool.placeholderEn), maxLines = 1)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.weight(1f)
                        )
                        FilledIconButton(
                            onClick = {
                                if (promptDraft.isNotBlank()) {
                                    onSendPrompt(promptDraft)
                                    promptDraft = ""
                                }
                            }
                        ) {
                            Icon(Icons.Filled.Send, contentDescription = tr(lang, "إرسال", "Send"))
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = VioletPurple.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, VioletPurple.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = VioletPurple, modifier = Modifier.size(18.dp))
                        Text(
                            text = tr(
                                lang,
                                "مساعد تعليمي محلي سريع يجاوب من بنك المناهج ويوجهك لخطة الدراسة. يمكنك ربط Gemini API لاحقاً للإجابات الحية.",
                                "Fast built-in study helper powered by curriculum notes. Connect a live cloud AI endpoint later for open-ended queries."
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            items(state.aiMessages, key = { it.id }) { msg ->
                val isUser = msg.role == "user"
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isUser) Color.Transparent else MaterialTheme.colorScheme.surface,
                        border = if (!isUser) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
                        modifier = Modifier.widthIn(max = 310.dp)
                    ) {
                        Box(
                            modifier = if (isUser) {
                                Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Brush.horizontalGradient(listOf(RoyalBlue, VioletPurple)))
                                    .padding(12.dp)
                            } else {
                                Modifier.padding(12.dp)
                            }
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (!isUser) {
                                    Text(
                                        text = "${msg.toolId.uppercase()} · ${msg.personality.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VioletPurple,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = msg.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
