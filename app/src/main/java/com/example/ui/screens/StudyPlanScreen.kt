package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.*
import com.example.ui.components.GradientButton
import com.example.ui.theme.*
import com.example.viewmodel.YouLearnUiState

@Composable
fun StudyPlanScreen(
    state: YouLearnUiState,
    onSelectTask: (Int) -> Unit,
    onOpenStation: (Int?) -> Unit,
    onCompleteStation1: (Int) -> Unit,
    onCompleteStation2: (Int, Int, Int) -> Unit,
    onCompleteStation3: (Int) -> Unit,
    onCompleteStation4: (Int, Int, Int) -> Unit,
    onAdvanceNextLesson: () -> Unit,
    onShowSetupWizard: (Boolean) -> Unit,
    onSaveSetup: (StudyPlanConfig) -> Unit,
    onToast: (String) -> Unit
) {
    val lang = state.lang
    val activeTask = state.activeStudyTask

    // Fullscreen Station Page
    if (state.openStationNumber != null && activeTask != null) {
        BackHandler { onOpenStation(null) }
        StationFullscreenView(
            station = state.openStationNumber,
            task = activeTask,
            lang = lang,
            onClose = { onOpenStation(null) },
            onComplete1 = {
                onCompleteStation1(activeTask.id)
                onOpenStation(2)
            },
            onComplete2 = { score, max ->
                onCompleteStation2(activeTask.id, score, max)
            },
            onComplete3 = {
                onCompleteStation3(activeTask.id)
                onOpenStation(4)
            },
            onComplete4 = { score, max ->
                onCompleteStation4(activeTask.id, score, max)
            },
            onNextStation = { next -> onOpenStation(next) }
        )
        return
    }

    // Setup Wizard Modal
    if (state.showStudySetupWizard) {
        BackHandler { onShowSetupWizard(false) }
        StudySetupWizardDialog(
            grades = state.studyGrades,
            current = state.studyConfig,
            lang = lang,
            onDismiss = { onShowSetupWizard(false) },
            onSave = onSaveSetup
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(lang, "خطة الدراسة الذكية", "Smart Study Plan"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${state.studyConfig.gradeName} · ${state.studyConfig.dailyMinutes} ${tr(lang, "دقيقة/يوم", "min/day")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { onShowSetupWizard(true) },
                        modifier = Modifier.testTag("study_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = tr(lang, "تعديل الخطة", "Edit Plan"),
                            tint = MaterialTheme.colorScheme.primary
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
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Progress Summary Banner
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 12.dp),
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .background(Brush.linearGradient(listOf(DarkBackground, RoyalBlue)))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = tr(
                                    lang,
                                    "إنجازك الكلي: ${state.overallStudyProgressPct}%",
                                    "Overall Progress: ${state.overallStudyProgressPct}%"
                                ),
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = tr(
                                    lang,
                                    "أكملت ${state.completedStudyTasksCount} من ${state.studyTasks.size} دروس · 🔥 ${state.streakDays} أيام",
                                    "${state.completedStudyTasksCount}/${state.studyTasks.size} lessons done · 🔥 ${state.streakDays} days"
                                ),
                                color = Color.White.copy(alpha = 0.8f),
                                style = MaterialTheme.typography.bodySmall
                            )
                            LinearProgressIndicator(
                                progress = { state.overallStudyProgressPct / 100f },
                                color = AmberGold,
                                trackColor = Color.White.copy(0.2f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(NabghaGold.copy(alpha = 0.2f))
                                .border(2.dp, AmberGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${state.overallStudyProgressPct}%",
                                color = AmberGold,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            // Horizontal Lesson Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.studyTasks.forEach { task ->
                    val selected = task.id == activeTask?.id
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            when {
                                task.isCompleted -> EmeraldSuccess
                                selected -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.outline
                            }
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onSelectTask(task.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (task.isCompleted) {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = if (selected) Color.White else EmeraldSuccess,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = task.subjectName,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${task.scheduledDay} · ${task.completedStationsCount}/4",
                                    color = if (selected) Color.White.copy(0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }

            // Active Lesson Roadmap Canvas with Meadow Background
            if (activeTask != null) {
                val s1Done = activeTask.videoWatched
                val s2Done = activeTask.quizCompleted
                val s3Done = activeTask.reviewedSummary
                val s4Done = activeTask.consolidationCompleted

                val s2Unlocked = s1Done || s2Done
                val s3Unlocked = (s1Done && s2Done) || s3Done
                val s4Unlocked = (s1Done && s2Done && s3Done) || s4Done

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(26.dp))
                ) {
                    Image(
                        painter = painterResource(R.drawable.study_map_meadow_bg),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFF0A1628).copy(alpha = 0.55f),
                                        Color(0xFF0A1628).copy(alpha = 0.35f),
                                        Color(0xFF0A1628).copy(alpha = 0.65f)
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Active Lesson Header
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White.copy(alpha = 0.94f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${activeTask.subjectName} · ${activeTask.unitTitle}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RoyalBlue,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = activeTask.lessonTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DarkBackground,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = activeTask.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LightTextSecondary
                                )
                            }
                        }

                        // Winding S-Curve Decorative Path & 4 Sequential Station Cards
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(500.dp)
                            ) {
                                val w = size.width
                                val h = size.height
                                val path = Path().apply {
                                    moveTo(w * 0.5f, h * 0.06f)
                                    cubicTo(w * 0.12f, h * 0.22f, w * 0.12f, h * 0.32f, w * 0.5f, h * 0.38f)
                                    cubicTo(w * 0.88f, h * 0.44f, w * 0.88f, h * 0.58f, w * 0.5f, h * 0.65f)
                                    cubicTo(w * 0.14f, h * 0.72f, w * 0.14f, h * 0.86f, w * 0.5f, h * 0.94f)
                                }
                                drawPath(
                                    path = path,
                                    color = Color.White.copy(alpha = 0.7f),
                                    style = Stroke(
                                        width = 16f,
                                        cap = StrokeCap.Round,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(24f, 18f))
                                    )
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                RoadmapStationCard(
                                    number = 1,
                                    title = tr(lang, "تذكّر الدرس", "Learn Lesson"),
                                    subtitle = if (s1Done) tr(lang, "تمت المشاهدة والمذاكرة ✓", "Watched & completed ✓")
                                    else "${activeTask.estimatedMinutes} ${tr(lang, "دقيقة · شرح وملخص", "min · Explanation")}",
                                    imageRes = R.drawable.station_lesson_remember,
                                    accentColor = Station1Color,
                                    done = s1Done,
                                    unlocked = true,
                                    onClick = { onOpenStation(1) }
                                )
                                RoadmapStationCard(
                                    number = 2,
                                    title = tr(lang, "اختبار تفاعلي", "Interactive Quiz"),
                                    subtitle = when {
                                        s2Done -> tr(lang, "النتيجة: ${activeTask.quizPercentage}% (${activeTask.quizScore}/${activeTask.quizMaxScore})", "Score: ${activeTask.quizPercentage}%")
                                        s2Unlocked -> tr(lang, "${activeTask.primaryQuiz.size} أسئلة اختيار من متعدد", "${activeTask.primaryQuiz.size} questions ready")
                                        else -> tr(lang, "أكمل المحطة الأولى لفتحها", "Complete Station 1 to unlock")
                                    },
                                    imageRes = R.drawable.station_quiz_interactive,
                                    accentColor = Station2Color,
                                    done = s2Done,
                                    unlocked = s2Unlocked,
                                    onClick = {
                                        if (s2Unlocked) onOpenStation(2)
                                        else onToast(tr(lang, "أكمل محطة (تذكّر الدرس) أولاً!", "Complete Station 1 first!"))
                                    }
                                )
                                RoadmapStationCard(
                                    number = 3,
                                    title = tr(lang, "مراجعة سريعة", "Quick Review"),
                                    subtitle = when {
                                        s3Done -> tr(lang, "تمت مراجعة الخريطة الذهنية ✓", "Mind map reviewed ✓")
                                        s3Unlocked -> tr(lang, "خريطة ذهنية · أفكار · أمثلة", "Mind map · Key points")
                                        else -> tr(lang, "أكمل الاختبار التفاعلي لفتحها", "Complete Station 2 to unlock")
                                    },
                                    imageRes = R.drawable.station_review_flash,
                                    accentColor = Station3Color,
                                    done = s3Done,
                                    unlocked = s3Unlocked,
                                    onClick = {
                                        if (s3Unlocked) onOpenStation(3)
                                        else onToast(tr(lang, "أكمل محطة (اختبار تفاعلي) أولاً!", "Complete Station 2 first!"))
                                    }
                                )
                                RoadmapStationCard(
                                    number = 4,
                                    title = tr(lang, "تحدي الإنجاز", "Mastery Challenge"),
                                    subtitle = when {
                                        s4Done -> "${activeTask.consolidationPercentage}% · ${activeTask.badgeEarned}"
                                        s4Unlocked -> tr(lang, "الاختبار النهائي والأوسمة", "Final quiz & rewards")
                                        else -> tr(lang, "أكمل المراجعة السريعة لفتحها", "Complete Station 3 to unlock")
                                    },
                                    imageRes = R.drawable.station_challenge_target,
                                    accentColor = Station4Color,
                                    done = s4Done,
                                    unlocked = s4Unlocked,
                                    onClick = {
                                        if (s4Unlocked) onOpenStation(4)
                                        else onToast(tr(lang, "أكمل محطة (مراجعة سريعة) أولاً!", "Complete Station 3 first!"))
                                    }
                                )
                            }
                        }

                        // Next Action CTA
                        if (activeTask.isCompleted) {
                            GradientButton(
                                text = tr(lang, "الانتقال إلى الدرس التالي 🚀", "Next Lesson 🚀"),
                                brush = Brush.horizontalGradient(listOf(EmeraldDark, EmeraldSuccess)),
                                onClick = onAdvanceNextLesson,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            val nextStation = when {
                                !s1Done -> 1
                                !s2Done -> 2
                                !s3Done -> 3
                                else -> 4
                            }
                            GradientButton(
                                text = tr(lang, "متابعة الرحلة (المحطة $nextStation)", "Continue Journey (Station $nextStation)"),
                                icon = Icons.Filled.PlayArrow,
                                onClick = { onOpenStation(nextStation) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun RoadmapStationCard(
    number: Int,
    title: String,
    subtitle: String,
    imageRes: Int,
    accentColor: Color,
    done: Boolean,
    unlocked: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("station_card_$number"),
        shape = RoundedCornerShape(20.dp),
        color = if (unlocked) Color.White.copy(alpha = 0.96f) else Color.White.copy(alpha = 0.82f),
        border = BorderStroke(
            width = if (done) 2.dp else 1.5.dp,
            color = when {
                done -> EmeraldSuccess
                unlocked -> accentColor
                else -> Color.Gray.copy(0.4f)
            }
        ),
        shadowElevation = if (unlocked) 6.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                Image(
                    painter = painterResource(imageRes),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    alpha = if (unlocked) 1f else 0.45f
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (done) EmeraldSuccess else if (unlocked) accentColor else Color.DarkGray),
                    contentAlignment = Alignment.Center
                ) {
                    if (done) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    } else if (!unlocked) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                    } else {
                        Text(number.toString(), color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (unlocked) DarkBackground else Color.Gray,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (done) EmeraldDark else LightTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = if (done) Icons.Filled.CheckCircle else if (unlocked) Icons.Filled.ChevronRight else Icons.Filled.Lock,
                contentDescription = null,
                tint = if (done) EmeraldSuccess else if (unlocked) accentColor else Color.Gray
            )
        }
    }
}

@Composable
private fun StationFullscreenView(
    station: Int,
    task: StudyTask,
    lang: AppLang,
    onClose: () -> Unit,
    onComplete1: () -> Unit,
    onComplete2: (Int, Int) -> Unit,
    onComplete3: () -> Unit,
    onComplete4: (Int, Int) -> Unit,
    onNextStation: (Int) -> Unit
) {
    val (title, accent, heroImg) = when (station) {
        1 -> Triple(tr(lang, "المحطة 1: تذكّر الدرس", "Station 1: Learn Lesson"), Station1Color, R.drawable.station_lesson_remember)
        2 -> Triple(tr(lang, "المحطة 2: اختبار تفاعلي", "Station 2: Interactive Quiz"), Station2Color, R.drawable.station_quiz_interactive)
        3 -> Triple(tr(lang, "المحطة 3: مراجعة سريعة", "Station 3: Quick Review"), Station3Color, R.drawable.station_review_flash)
        else -> Triple(tr(lang, "المحطة 4: تحدي الإنجاز", "Station 4: Mastery Challenge"), Station4Color, R.drawable.station_challenge_target)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = accent) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = tr(lang, "رجوع", "Back"), tint = Color.White)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        Text(task.lessonTitle, color = Color.White.copy(0.85f), style = MaterialTheme.typography.labelSmall, maxLines = 1)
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
            Image(
                painter = painterResource(heroImg),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(22.dp))
            )

            when (station) {
                1 -> {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(accent.copy(0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.PlayCircle, contentDescription = null, tint = accent, modifier = Modifier.size(28.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(task.teacherName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "${tr(lang, "شرح الدرس", "Video lesson")} · ${task.videoDurationLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(tr(lang, "الشرح المركز للدرس", "Lesson Summary"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(task.summaryText, style = MaterialTheme.typography.bodyLarge)
                        }
                    }

                    GradientButton(
                        text = tr(lang, "أتممت المذاكرة — انتقل للاختبار ✓", "Done Learning — Start Quiz ✓"),
                        icon = Icons.Filled.CheckCircle,
                        onClick = onComplete1,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                2 -> StationQuizRunner(
                    questions = task.primaryQuiz,
                    accent = accent,
                    lang = lang,
                    onFinished = { score, max -> onComplete2(score, max) },
                    nextButtonLabel = tr(lang, "الانتقال إلى المراجعة السريعة", "Go to Quick Review"),
                    onNext = { onNextStation(3) }
                )

                3 -> {
                    // Mind map card
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, Station3Color.copy(0.4f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("🧠 ${task.mindMap.root}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Station3Color)
                            task.mindMap.branches.forEach { branch ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Station3Color.copy(alpha = 0.08f)
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(branch.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Station3Color)
                                        branch.points.forEach { pt ->
                                            Text("• $pt", style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Key Points
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(tr(lang, "أهم نقاط الحفظ السريع", "Quick Takeaways"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            task.reviewPoints.forEachIndexed { idx, pt ->
                                Text("${idx + 1}. $pt", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    // Worked Examples
                    if (task.reviewExamples.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(tr(lang, "أمثلة تطبيقية محلولة", "Worked Examples"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                task.reviewExamples.forEach { ex ->
                                    Text("${ex.title}: ${ex.example}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(ex.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    GradientButton(
                        text = tr(lang, "أتممت المراجعة — افتح تحدي الإنجاز 🏆", "Done — Open Challenge 🏆"),
                        brush = Brush.horizontalGradient(listOf(Station3Color, EmeraldSuccess)),
                        onClick = onComplete3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                4 -> StationQuizRunner(
                    questions = task.consolidationQuiz,
                    accent = accent,
                    lang = lang,
                    onFinished = { score, max -> onComplete4(score, max) },
                    nextButtonLabel = tr(lang, "العودة لخريطة الدراسة", "Back to Study Map"),
                    onNext = onClose
                )
            }
        }
    }
}

@Composable
private fun StationQuizRunner(
    questions: List<QuizQuestion>,
    accent: Color,
    lang: AppLang,
    onFinished: (Int, Int) -> Unit,
    nextButtonLabel: String,
    onNext: () -> Unit
) {
    var answers by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var submitted by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        questions.forEachIndexed { idx, q ->
            val picked = answers[q.id]
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${idx + 1}. ${q.prompt}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    q.options.forEachIndexed { optIdx, opt ->
                        val isSelected = picked == optIdx
                        val isCorrect = optIdx == q.correctIndex
                        val bg = when {
                            submitted && isCorrect -> EmeraldSuccess.copy(alpha = 0.16f)
                            submitted && isSelected && !isCorrect -> RoseError.copy(alpha = 0.16f)
                            isSelected -> accent.copy(alpha = 0.16f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = bg,
                            border = if (isSelected || (submitted && isCorrect)) BorderStroke(1.5.dp, if (submitted && isCorrect) EmeraldSuccess else if (submitted) RoseError else accent) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !submitted) {
                                    answers = answers + (q.id to optIdx)
                                }
                        ) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                            )
                        }
                    }
                    if (submitted) {
                        Text(
                            text = "💡 ${q.explanation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (picked == q.correctIndex) EmeraldDark else RoseError
                        )
                    }
                }
            }
        }

        if (!submitted) {
            GradientButton(
                text = tr(lang, "تصحيح الإجابات", "Submit & Grade"),
                brush = Brush.horizontalGradient(listOf(accent, accent.copy(alpha = 0.8f))),
                enabled = answers.size == questions.size,
                onClick = {
                    val score = questions.count { answers[it.id] == it.correctIndex }
                    submitted = true
                    onFinished(score, questions.size)
                },
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            val score = questions.count { answers[it.id] == it.correctIndex }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = EmeraldSuccess.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, EmeraldSuccess)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = tr(lang, "النتيجة: $score من ${questions.size} 🎉", "Score: $score / ${questions.size} 🎉"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldDark
                    )
                }
            }
            GradientButton(text = nextButtonLabel, onClick = onNext, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun StudySetupWizardDialog(
    grades: List<StudyGradeItem>,
    current: StudyPlanConfig,
    lang: AppLang,
    onDismiss: () -> Unit,
    onSave: (StudyPlanConfig) -> Unit
) {
    var gradeSlug by remember { mutableStateOf(current.gradeSlug) }
    var dailyMinutes by remember { mutableStateOf(current.dailyMinutes) }
    var selectedDays by remember { mutableStateOf(current.availableDays.toSet()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(lang, "تخصيص جدول الدراسة الذكي", "Customize Study Plan")) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(tr(lang, "اختر الصف الدراسي", "Select Grade"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    grades.forEach { g ->
                        FilterChip(
                            selected = gradeSlug == g.slug,
                            onClick = { gradeSlug = g.slug },
                            label = { Text(g.nameAr) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Text(tr(lang, "وقت المذاكرة اليومي", "Daily Study Time"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    listOf(45, 60, 90, 120, 180).forEach { m ->
                        FilterChip(
                            selected = dailyMinutes == m,
                            onClick = { dailyMinutes = m },
                            label = { Text("$m ${tr(lang, "د", "m")}") }
                        )
                    }
                }
                Text(tr(lang, "الأيام المتاحة", "Available Days"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    StudyDayKey.entries.forEach { d ->
                        val active = d in selectedDays
                        FilterChip(
                            selected = active,
                            onClick = {
                                selectedDays = if (active && selectedDays.size > 1) selectedDays - d else selectedDays + d
                            },
                            label = { Text(tr(lang, d.labelAr, d.labelEn)) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val g = grades.find { it.slug == gradeSlug } ?: grades.first()
                onSave(current.copy(gradeSlug = g.slug, gradeName = g.nameAr, dailyMinutes = dailyMinutes, availableDays = selectedDays.toList()))
            }) {
                Text(tr(lang, "حفظ الخطة", "Save Plan"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr(lang, "إلغاء", "Cancel")) }
        }
    )
}
