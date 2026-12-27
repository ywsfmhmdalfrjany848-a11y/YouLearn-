package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GradientButton
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.*
import com.example.viewmodel.YouLearnUiState

@Composable
fun QuizzesScreen(
    state: YouLearnUiState,
    onOpenQuiz: (Int?) -> Unit,
    onFinishQuiz: (Int, Int, Int) -> Unit,
    onCreateQuiz: (String, String, String, String, List<QuizQuestion>) -> Unit,
    onSubmitContest: (Int, Int) -> Unit
) {
    val lang = state.lang
    var section by remember { mutableStateOf("explore") } // explore | mine | contests
    var showBuilder by remember { mutableStateOf(false) }

    val activeQuiz = state.quizzes.find { it.id == state.activeQuizId }
    if (activeQuiz != null) {
        BackHandler { onOpenQuiz(null) }
        QuizPlayerFullscreen(
            quiz = activeQuiz,
            lang = lang,
            onClose = { onOpenQuiz(null) },
            onFinish = { score, total -> onFinishQuiz(activeQuiz.id, score, total) }
        )
        return
    }

    if (showBuilder) {
        QuizBuilderDialog(
            lang = lang,
            onDismiss = { showBuilder = false },
            onCreate = { title, subj, stage, diff, qs ->
                onCreateQuiz(title, subj, stage, diff, qs)
                showBuilder = false
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tr(lang, "الاختبارات والتحديات", "Quizzes & Contests"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                        FilledTonalButton(onClick = { showBuilder = true }) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(tr(lang, "إنشاء", "Create"))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "explore" to tr(lang, "استكشاف", "Explore"),
                            "mine" to tr(lang, "اختباراتي", "My Quizzes"),
                            "contests" to tr(lang, "المسابقات والشرف", "Contests")
                        ).forEach { (id, lbl) ->
                            FilterChip(
                                selected = section == id,
                                onClick = { section = id },
                                label = { Text(lbl) }
                            )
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (section) {
                "explore", "mine" -> {
                    val list = if (section == "mine") state.quizzes.filter { it.isMine } else state.quizzes
                    if (list.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Outlined.Quiz,
                                title = tr(lang, "لا توجد اختبارات هنا بعد", "No quizzes yet"),
                                subtitle = tr(lang, "أنشئ أول اختبار تفاعلي وشاركه مع زملائك واكسب +20 نقطة.", "Create your first quiz and earn +20 pts."),
                                actionText = tr(lang, "إنشاء اختبار", "Create Quiz"),
                                onAction = { showBuilder = true }
                            )
                        }
                    } else {
                        items(list, key = { it.id }) { quiz ->
                            val diffColor = when (quiz.difficulty) {
                                "easy" -> EmeraldDark
                                "hard" -> RoseError
                                else -> AmberGold
                            }
                            val diffLabel = when (quiz.difficulty) {
                                "easy" -> tr(lang, "سهل", "Easy")
                                "hard" -> tr(lang, "متقدم", "Hard")
                                else -> tr(lang, "متوسط", "Medium")
                            }
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.clickable { onOpenQuiz(quiz.id) }
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = MaterialTheme.colorScheme.primary.copy(0.12f)
                                            ) {
                                                Text(
                                                    quiz.subject,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = diffColor.copy(0.14f)
                                            ) {
                                                Text(
                                                    diffLabel,
                                                    color = diffColor,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        if (quiz.bestPercentage != null) {
                                            Text(
                                                text = "${tr(lang, "أفضل نتيجة", "Best")}: ${quiz.bestPercentage}%",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = EmeraldDark
                                            )
                                        }
                                    }

                                    Text(quiz.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                                    Text(quiz.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${quiz.questions.size} ${tr(lang, "أسئلة", "Qs")} · ${quiz.durationMin} ${tr(lang, "دقائق", "min")} · ${quiz.participantsCount} ${tr(lang, "مشارك", "taken")}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Button(
                                            onClick = { onOpenQuiz(quiz.id) },
                                            shape = RoundedCornerShape(12.dp),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                            modifier = Modifier.testTag("start_quiz_${quiz.id}")
                                        ) {
                                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(tr(lang, "ابدأ", "Start"), style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "contests" -> {
                    items(state.contests, key = { "c_${it.id}" }) { contest ->
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.5.dp, AmberGold.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(contest.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                                    Surface(shape = RoundedCornerShape(999.dp), color = AmberGold.copy(0.2f)) {
                                        Text(
                                            "+${contest.pointsReward} ${tr(lang, "نقطة", "pts")}",
                                            color = Color(0xFFB45309),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Text(contest.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(contest.questionPrompt, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                contest.options.forEachIndexed { idx, opt ->
                                    val picked = contest.userSelectedIndex == idx
                                    val isCorrect = idx == contest.correctIndex
                                    val bg = when {
                                        contest.userSubmitted && isCorrect -> EmeraldSuccess.copy(0.18f)
                                        contest.userSubmitted && picked && !isCorrect -> RoseError.copy(0.16f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(0.6f)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = bg,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = !contest.userSubmitted) { onSubmitContest(contest.id, idx) }
                                    ) {
                                        Text(opt, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                                    }
                                }
                                Text(
                                    "${contest.endsInLabel} · ${contest.participantsCount} ${tr(lang, "مشارك", "participants")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Leaderboard
                    item {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = tr(lang, "🏆 لوحة الشرف الأسبوعية", "🏆 Weekly Leaderboard"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    items(state.leaderboard, key = { "lb_${it.rank}" }) { entry ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (entry.rank) {
                                                1 -> AmberGold
                                                2 -> Color(0xFF94A3B8)
                                                3 -> Color(0xFFCD7F32)
                                                else -> MaterialTheme.colorScheme.surfaceVariant
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        entry.rank.toString(),
                                        color = if (entry.rank <= 3) Color.White else MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                UserAvatar(name = entry.name, colorHex = entry.colorHex, size = 38.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(entry.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        if (entry.isVerified) VerifiedBadge(size = 14.dp)
                                    }
                                    Text(entry.role, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    "${entry.points} ${tr(lang, "نقطة", "pts")}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = RoyalBlue
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizPlayerFullscreen(
    quiz: QuizItem,
    lang: AppLang,
    onClose: () -> Unit,
    onFinish: (Int, Int) -> Unit
) {
    var currentIndex by remember { mutableStateOf(0) }
    var answers by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var finished by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Filled.Close, contentDescription = tr(lang, "إغلاق", "Close"))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(quiz.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "${currentIndex + 1} / ${quiz.questions.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!finished) {
                val q = quiz.questions[currentIndex]
                LinearProgressIndicator(
                    progress = { (currentIndex + 1).toFloat() / quiz.questions.size },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(q.prompt, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        q.options.forEachIndexed { idx, opt ->
                            val selected = answers[q.id] == idx
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary.copy(0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(0.55f),
                                border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { answers = answers + (q.id to idx) }
                            ) {
                                Text(opt, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(14.dp))
                            }
                        }
                    }
                }
                GradientButton(
                    text = if (currentIndex < quiz.questions.lastIndex) tr(lang, "السؤال التالي", "Next Question")
                    else tr(lang, "إنهاء وعرض النتيجة", "Finish & See Score"),
                    enabled = answers.containsKey(q.id),
                    onClick = {
                        if (currentIndex < quiz.questions.lastIndex) {
                            currentIndex++
                        } else {
                            val score = quiz.questions.count { answers[it.id] == it.correctIndex }
                            finished = true
                            onFinish(score, quiz.questions.size)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                val score = quiz.questions.count { answers[it.id] == it.correctIndex }
                val pct = (score * 100) / quiz.questions.size
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Transparent
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(RoyalBlue, SkyBlue)))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("🎉", style = MaterialTheme.typography.displayLarge)
                            Text(
                                text = "$pct%",
                                color = Color.White,
                                style = MaterialTheme.typography.displayLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = tr(lang, "أجبت بشكل صحيح على $score من ${quiz.questions.size}", "You got $score out of ${quiz.questions.size} right!"),
                                color = Color.White.copy(0.9f),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }

                quiz.questions.forEachIndexed { idx, q ->
                    val ok = answers[q.id] == q.correctIndex
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (ok) EmeraldSuccess.copy(0.1f) else RoseError.copy(0.1f),
                        border = BorderStroke(1.dp, if (ok) EmeraldSuccess else RoseError)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${idx + 1}. ${q.prompt}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "${tr(lang, "الإجابة الصحيحة", "Correct")}: ${q.options[q.correctIndex]}",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldDark,
                                fontWeight = FontWeight.Bold
                            )
                            Text(q.explanation, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                GradientButton(
                    text = tr(lang, "العودة لقائمة الاختبارات", "Back to Quizzes"),
                    onClick = onClose,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun QuizBuilderDialog(
    lang: AppLang,
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String, List<QuizQuestion>) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("العلوم") }
    var qPrompt by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(lang, "إنشاء اختبار جديد", "Create New Quiz")) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(tr(lang, "عنوان الاختبار", "Quiz Title")) }, singleLine = true)
                OutlinedTextField(value = qPrompt, onValueChange = { qPrompt = it }, label = { Text(tr(lang, "السؤال الأول", "Question 1")) })
                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text(tr(lang, "الإجابة الصحيحة", "Correct Option")) }, singleLine = true)
                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text(tr(lang, "خيار آخر", "Second Option")) }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    listOf("العلوم", "الرياضيات", "اللغات", "البرمجة").forEach { s ->
                        FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank() && qPrompt.isNotBlank() && optA.isNotBlank() && optB.isNotBlank(),
                onClick = {
                    val qs = listOf(
                        QuizQuestion("custom_1", qPrompt, listOf(optA, optB), 0, "تم تحديد هذه الإجابة كإجابة صحيحة.")
                    )
                    onCreate(title, subject, "عام", "medium", qs)
                }
            ) {
                Text(tr(lang, "نشر الاختبار", "Publish"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr(lang, "إلغاء", "Cancel")) }
        }
    )
}
