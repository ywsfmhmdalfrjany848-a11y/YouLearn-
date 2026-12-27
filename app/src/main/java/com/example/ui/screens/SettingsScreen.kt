package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.theme.*
import com.example.viewmodel.YouLearnUiState

@Composable
fun SettingsScreen(
    state: YouLearnUiState,
    onBack: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSelectPersonality: (PersonalityMode) -> Unit,
    onUpdateToggles: (autoPlay: Boolean?, notif: Boolean?, stories: Boolean?, studyMini: Boolean?, eduShowcase: Boolean?) -> Unit,
    onOpenAuth: () -> Unit,
    onSignOut: () -> Unit,
    onResetDemoData: () -> Unit
) {
    val lang = state.lang
    var showPrivacyDialog by remember { mutableStateOf(false) }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text(tr(lang, "سياسة الخصوصية", "Privacy Policy")) },
            text = {
                Text(
                    tr(
                        lang,
                        "تحترم منصة YouLearn خصوصية الطلاب والمدرسين. تُحفظ تفضيلاتك وتقدمك الدراسي محلياً على جهازك، ولا تتم مشاركة بياناتك مع أي جهة خارجية دون موافقتك.",
                        "YouLearn respects student and teacher privacy. Your study progress and preferences are stored locally on your device without sharing data with third parties."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) { Text(tr(lang, "حسناً", "OK")) }
            }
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
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = tr(lang, "رجوع", "Back"))
                    }
                    Text(
                        text = tr(lang, "الإعدادات والخصوصية", "Settings & Privacy"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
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
            item {
                SettingGroupCard(title = tr(lang, "المظهر واللغة", "Appearance & Language")) {
                    SettingSwitchRow(
                        title = tr(lang, "الوضع الداكن", "Dark Mode"),
                        subtitle = tr(lang, "تبديل مريح للقراءة الليلية", "Comfortable night reading theme"),
                        checked = state.isDarkMode,
                        onToggle = { onToggleDarkMode() }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onToggleLanguage)
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(tr(lang, "لغة التطبيق", "App Language"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(if (lang == AppLang.AR) "العربية (RTL)" else "English (LTR)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton(onClick = onToggleLanguage) {
                            Text(if (lang == AppLang.AR) "English" else "العربية", fontWeight = FontWeight.Bold)
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(tr(lang, "نمط المنصة", "Platform Mode"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
                        PersonalityMode.entries.forEach { mode ->
                            FilterChip(
                                selected = state.personalityMode == mode,
                                onClick = { onSelectPersonality(mode) },
                                label = { Text(tr(lang, mode.labelAr, mode.labelEn), style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }

            item {
                SettingGroupCard(title = tr(lang, "تخصيص الرئيسية والإشعارات", "Feed & Notifications")) {
                    SettingSwitchRow(tr(lang, "شريط القصص", "Stories Bar"), tr(lang, "إظهار القصص أعلى الرئيسية", "Show stories at the top"), state.showStoriesBar) {
                        onUpdateToggles(null, null, it, null, null)
                    }
                    SettingSwitchRow(tr(lang, "بطاقة رحلة الدراسة", "Study Journey Card"), tr(lang, "متابعة تقدم خطة الدراسة", "Track daily study progress"), state.showStudyMiniCard) {
                        onUpdateToggles(null, null, null, it, null)
                    }
                    SettingSwitchRow(tr(lang, "المناهج والمدرسون", "Curricula & Teachers"), tr(lang, "عرض بطاقة المراحل الدراسية", "Show stages showcase"), state.showEduShowcase) {
                        onUpdateToggles(null, null, null, null, it)
                    }
                    SettingSwitchRow(tr(lang, "تشغيل الفيديو تلقائياً", "Auto-play Videos"), tr(lang, "في الشورتس والمنشورات", "In feed and reels"), state.autoPlayVideos) {
                        onUpdateToggles(it, null, null, null, null)
                    }
                    SettingSwitchRow(tr(lang, "الإشعارات", "Notifications"), tr(lang, "التنبيه عند الاختبارات والرسائل", "Alerts for quizzes & chats"), state.notificationsEnabled) {
                        onUpdateToggles(null, it, null, null, null)
                    }
                }
            }

            item {
                SettingGroupCard(title = tr(lang, "الحساب والخصوصية", "Account & Privacy")) {
                    TextButton(onClick = { showPrivacyDialog = true }, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(tr(lang, "سياسة الخصوصية", "Privacy Policy"))
                            Icon(Icons.Filled.ChevronRight, contentDescription = null)
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    if (state.isSignedIn) {
                        TextButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
                            Text(tr(lang, "تسجيل الخروج", "Sign Out"), color = RoseError, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(onClick = onOpenAuth, modifier = Modifier.fillMaxWidth()) {
                            Text(tr(lang, "تسجيل الدخول", "Sign In"))
                        }
                    }
                    TextButton(onClick = onResetDemoData, modifier = Modifier.fillMaxWidth()) {
                        Text(tr(lang, "إعادة ضبط البيانات الافتراضية", "Reset App Data"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingGroupCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(4.dp))
            content()
        }
    }
}

@Composable
private fun SettingSwitchRow(title: String, subtitle: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(!checked) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onToggle)
    }
}
