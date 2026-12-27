package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComposerBottomSheet(
    lang: AppLang,
    onDismiss: () -> Unit,
    onPublish: (content: String, category: String, postType: String, hashtags: String, pollOpts: List<String>, attachBanner: Boolean) -> Unit
) {
    var content by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("التعليم المدرسي") }
    var postType by remember { mutableStateOf("educational") }
    var hashtags by remember { mutableStateOf("") }
    var pollOpt1 by remember { mutableStateOf("") }
    var pollOpt2 by remember { mutableStateOf("") }
    var attachBanner by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = tr(lang, "إنشاء منشور جديد", "Create New Post"),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Type selector
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                listOf(
                    "educational" to tr(lang, "درس/شرح", "Lesson"),
                    "text" to tr(lang, "منشور", "Post"),
                    "question" to tr(lang, "سؤال", "Question"),
                    "poll" to tr(lang, "استطلاع", "Poll")
                ).forEach { (id, lbl) ->
                    FilterChip(
                        selected = postType == id,
                        onClick = { postType = id },
                        label = { Text(lbl) }
                    )
                }
            }

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text(tr(lang, "بماذا تريد أن تفيد المجتمع اليوم؟", "Share something useful...")) },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("composer_content_input")
            )

            if (postType == "poll") {
                OutlinedTextField(
                    value = pollOpt1,
                    onValueChange = { pollOpt1 = it },
                    label = { Text(tr(lang, "الخيار الأول", "Option 1")) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pollOpt2,
                    onValueChange = { pollOpt2 = it },
                    label = { Text(tr(lang, "الخيار الثاني", "Option 2")) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Category picker
            Text(
                text = tr(lang, "التصنيف", "Category"),
                style = MaterialTheme.typography.labelLarge
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                NUVYRA_CATEGORIES.filter { it != "الكل" }.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }

            OutlinedTextField(
                value = hashtags,
                onValueChange = { hashtags = it },
                label = { Text(tr(lang, "وسوم (مثال: رياضيات فيزياء)", "Hashtags (e.g. math physics)")) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = tr(lang, "إرفاق صورة تعليمية مميزة", "Attach featured visual banner"),
                    style = MaterialTheme.typography.bodyMedium
                )
                Switch(checked = attachBanner, onCheckedChange = { attachBanner = it })
            }

            GradientButton(
                text = tr(lang, "نشر الآن (+15 نقطة)", "Publish Now (+15 pts)"),
                icon = Icons.Filled.Send,
                enabled = content.isNotBlank(),
                onClick = {
                    onPublish(
                        content,
                        category,
                        postType,
                        hashtags,
                        listOf(pollOpt1, pollOpt2),
                        attachBanner
                    )
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("composer_publish_button")
            )
        }
    }
}

@Composable
fun StoryViewerDialog(
    story: StoryItem,
    lang: AppLang,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(story.bgColorHex))
        ) {
            if (story.mediaRes != null) {
                Image(
                    painter = painterResource(story.mediaRes),
                    contentDescription = story.caption,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.65f),
                                    Color.Black.copy(alpha = 0.25f),
                                    Color.Black.copy(alpha = 0.85f)
                                )
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UserAvatar(
                        name = story.authorName,
                        colorHex = story.authorColorHex,
                        size = 40.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(story.authorName, color = Color.White, fontWeight = FontWeight.Bold)
                            if (story.authorVerified) VerifiedBadge(size = 15.dp)
                        }
                        Text(story.createdAgo, color = Color.White.copy(0.75f), style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = tr(lang, "إغلاق", "Close"),
                            tint = Color.White
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = NabghaGold.copy(alpha = 0.9f)
                    ) {
                        Text(
                            text = story.sticker,
                            color = DarkBackground,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                    Text(
                        text = story.caption,
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun CreateStoryDialog(
    lang: AppLang,
    onDismiss: () -> Unit,
    onPublish: (caption: String, sticker: String) -> Unit
) {
    var caption by remember { mutableStateOf("") }
    var sticker by remember { mutableStateOf("📚 ملخص سريع") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(lang, "إضافة قصة جديدة", "Add New Story")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = { Text(tr(lang, "اكتب فكرة أو معلومة سريعة...", "Share a quick tip or note...")) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    listOf("📚 ملخص سريع", "🔥 تحدي", "💡 فكرة", "🎯 إنجاز").forEach { s ->
                        FilterChip(
                            selected = sticker == s,
                            onClick = { sticker = s },
                            label = { Text(s) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onPublish(caption, sticker)
                    onDismiss()
                },
                enabled = caption.isNotBlank()
            ) {
                Text(tr(lang, "نشر القصة", "Publish"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr(lang, "إلغاء", "Cancel"))
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreMenuSheet(
    lang: AppLang,
    unreadNotifications: Int,
    unreadMessages: Int,
    pointsBalance: Int,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onToggleLanguage: () -> Unit,
    onNavigate: (TabId) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    YouLearnBrandMark(size = 36.dp)
                    Column {
                        Text(
                            text = "YouLearn",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = tr(lang, "مجتمع المعرفة والإبداع", "Knowledge & Creativity"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row {
                    IconButton(onClick = onToggleDarkMode) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = tr(lang, "تبديل المظهر", "Toggle Theme")
                        )
                    }
                    TextButton(onClick = onToggleLanguage) {
                        Text(if (lang == AppLang.AR) "EN" else "عربي", fontWeight = FontWeight.Bold)
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            val entries = listOf(
                MenuEntry(TabId.AI, tr(lang, "مساعد YouLearn الذكي", "YouLearn AI Helper"), Icons.Filled.AutoAwesome, VioletPurple),
                MenuEntry(TabId.LIBRARY, tr(lang, "المكتبة والدورات", "Library & Courses"), Icons.Filled.MenuBook, RoyalBlue),
                MenuEntry(TabId.COMMUNITIES, tr(lang, "المجتمعات الدراسية", "Study Communities"), Icons.Filled.Groups, EmeraldDark),
                MenuEntry(TabId.MESSAGES, tr(lang, "الرسائل", "Messages"), Icons.Filled.Chat, SkyBlue, badge = unreadMessages),
                MenuEntry(TabId.NOTIFICATIONS, tr(lang, "الإشعارات", "Notifications"), Icons.Filled.Notifications, OrangeChallenge, badge = unreadNotifications),
                MenuEntry(TabId.WALLET, tr(lang, "محفظة النقاط ($pointsBalance)", "Points Wallet ($pointsBalance)"), Icons.Filled.Stars, AmberGold),
                MenuEntry(TabId.PROFILE, tr(lang, "الملف الشخصي", "Profile"), Icons.Filled.Person, PrimaryBlue),
                MenuEntry(TabId.SETTINGS, tr(lang, "الإعدادات والخصوصية", "Settings & Privacy"), Icons.Filled.Settings, LightTextSecondary)
            )

            entries.forEach { entry ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(entry.tab) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(entry.color.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = entry.icon,
                                contentDescription = entry.title,
                                tint = entry.color,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = entry.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (entry.badge > 0) {
                            Badge(containerColor = RoseError) {
                                Text(entry.badge.toString(), color = Color.White)
                            }
                        }
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private data class MenuEntry(
    val tab: TabId,
    val title: String,
    val icon: ImageVector,
    val color: Color,
    val badge: Int = 0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthBottomSheet(
    lang: AppLang,
    isBusy: Boolean = false,
    authError: String? = null,
    onDismiss: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onRegisterManual: (fullName: String, username: String, accountType: String) -> Unit,
    onContinueGuest: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var accountType by remember { mutableStateOf("student") }
    var showManualForm by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                YouLearnBrandMark(size = 42.dp)
                Column {
                    Text("تسجيل الدخول إلى YouLearn", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    Text(
                        "نفس حسابك ومتابعاتك وتقدمك من الموقع",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!authError.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RoseError.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, RoseError.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = authError,
                        color = RoseError,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // 1. Real Google Sign-In button matching web Firebase Auth account
            Button(
                onClick = onGoogleSignIn,
                enabled = !isBusy,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryBlue,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("auth_google_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                } else {
                    Icon(Icons.Filled.AccountCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text("تسجيل الدخول بحساب Google", fontWeight = FontWeight.Bold)
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 2. Toggle manual registration (same /api/auth/phone/register-manual as web)
            OutlinedButton(
                onClick = { showManualForm = !showManualForm },
                enabled = !isBusy,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("auth_toggle_manual_button")
            ) {
                Icon(Icons.Outlined.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("إنشاء حساب جديد بالاسم واسم المستخدم")
            }

            if (showManualForm) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("الاسم الكامل") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_fullname_input")
                )
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it.filter { ch -> ch.isLetterOrDigit() || ch == '_' || ch == '.' } },
                    label = { Text("اسم المستخدم (حروف إنجليزية أو أرقام)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_username_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "student" to "طالب",
                        "teacher" to "معلم",
                        "creator" to "صانع محتوى"
                    ).forEach { (id, lbl) ->
                        FilterChip(
                            selected = accountType == id,
                            onClick = { accountType = id },
                            label = { Text(lbl) }
                        )
                    }
                }

                Text(
                    text = "ملاحظة: السيرفر الحالي يدعم إنشاء حساب يدوي وحفظ الجلسة على التليفون بدون كلمة سر (تسجيل الدخول بكلمة سر غير مفعّل بعد على السيرفر).",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                GradientButton(
                    text = "إنشاء الحساب وحفظ الجلسة",
                    icon = Icons.Filled.CheckCircle,
                    enabled = !isBusy && fullName.trim().length >= 2 && username.trim().length >= 3,
                    onClick = { onRegisterManual(fullName, username, accountType) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_register_manual_submit")
                )
            }

            TextButton(
                onClick = onContinueGuest,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text("المتابعة وتصفح المحتوى العام كزائر")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublishMenuSheet(
    lang: AppLang,
    onDismiss: () -> Unit,
    onSelectPost: () -> Unit,
    onSelectStory: () -> Unit,
    onSelectReels: () -> Unit,
    onNotify: (String) -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = tr(lang, "ماذا تريد أن تشارك اليوم؟", "What would you like to share?"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            val items = listOf(
                Triple("منشور جديد", "شارك فكرة أو شرحًا مكتوبًا مع المجتمع", Icons.Outlined.EditNote to Color(0xFF0EA5E9)) to {
                    onDismiss()
                    onSelectPost()
                },
                Triple("صورة أو فيديو", "أضف ملخصًا مصورًا أو درسًا تعليميًا", Icons.Outlined.PermMedia to Color(0xFF16A34A)) to {
                    onDismiss()
                    onSelectPost()
                },
                Triple("فيديو قصير (شورتس)", "انشر مقطعًا تعليميًا سريعًا", Icons.Outlined.Movie to Color(0xFF7C3AED)) to {
                    onDismiss()
                    onSelectReels()
                },
                Triple("بث مباشر / حصة مراجعة", "جدولة حصة مباشرة لإشعار الطلاب", Icons.Outlined.Podcasts to Color(0xFFE11D48)) to {
                    onDismiss()
                    onNotify("جدولة البث المباشر ستُفعّل من حساب المعلم.")
                },
                Triple("سؤال أو ملخص (قصة)", "شارك لحظة أو سؤالًا سريعًا لمدة 24 ساعة", Icons.Outlined.AutoAwesome to Color(0xFFF59E0B)) to {
                    onDismiss()
                    onSelectStory()
                }
            )

            items.forEach { (meta, action) ->
                val (title, subtitle, visual) = meta
                val (icon, tint) = visual
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clickable(onClick = action)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(tint.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(22.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

