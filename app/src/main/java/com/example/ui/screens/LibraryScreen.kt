package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.*
import com.example.viewmodel.YouLearnUiState

@Composable
fun LibraryScreen(
    state: YouLearnUiState,
    onBack: () -> Unit,
    onToggleSave: (Int) -> Unit,
    onDownload: (Int) -> Unit,
    onAddResource: (String, String, String, String, String) -> Unit,
    onToggleEnrollCourse: (Int) -> Unit
) {
    val lang = state.lang
    var section by remember { mutableStateOf("files") } // files | courses
    var savedOnly by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("التعليم المدرسي") }
        var itemType by remember { mutableStateOf("summary") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(tr(lang, "إضافة مادة للمكتبة", "Add Library Resource")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(tr(lang, "العنوان", "Title")) }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text(tr(lang, "الوصف المختصر", "Description")) })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        listOf("summary" to "ملخص", "notes" to "مذكرة", "book" to "كتاب", "mindmap" to "خريطة ذهنية").forEach { (id, lbl) ->
                            FilterChip(selected = itemType == id, onClick = { itemType = id }, label = { Text(lbl) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        listOf("التعليم المدرسي", "الرياضيات", "العلوم", "البرمجة", "اللغات").forEach { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank(),
                    onClick = {
                        onAddResource(title, desc, itemType, category, "عام")
                        showAddDialog = false
                    }
                ) { Text(tr(lang, "إضافة", "Add")) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text(tr(lang, "إلغاء", "Cancel")) }
            }
        )
    }

    val filteredItems = state.libraryItems.filter { item ->
        (!savedOnly || item.isSaved) &&
            (search.isBlank() || search.lowercase() in item.title.lowercase() || search.lowercase() in item.category.lowercase())
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = tr(lang, "رجوع", "Back"))
                        }
                        Text(
                            text = tr(lang, "المكتبة والدورات", "Library & Courses"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.weight(1f)
                        )
                        FilledTonalIconButton(onClick = { showAddDialog = true }) {
                            Icon(Icons.Filled.Add, contentDescription = tr(lang, "إضافة", "Add"))
                        }
                    }
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = section == "files",
                            onClick = { section = "files" },
                            label = { Text(tr(lang, "الملخصات والمراجع", "Resources")) }
                        )
                        FilterChip(
                            selected = section == "courses",
                            onClick = { section = "courses" },
                            label = { Text(tr(lang, "الدورات المنظمة", "Courses")) }
                        )
                        if (section == "files") {
                            FilterChip(
                                selected = savedOnly,
                                onClick = { savedOnly = !savedOnly },
                                label = { Text(tr(lang, "المحفوظات", "Saved")) },
                                leadingIcon = {
                                    Icon(Icons.Filled.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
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
            if (section == "files") {
                item {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text(tr(lang, "ابحث في الملخصات والكتب...", "Search summaries & books...")) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (filteredItems.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.MenuBook,
                            title = tr(lang, "لا توجد مواد مطابقة", "No resources found"),
                            subtitle = tr(lang, "جرّب إلغاء التصفية أو أضف ملخصاً جديداً.", "Try clearing filters or add a new summary.")
                        )
                    }
                } else {
                    items(filteredItems, key = { it.id }) { item ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Image(
                                        painter = painterResource(item.coverRes),
                                        contentDescription = item.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .width(92.dp)
                                            .height(92.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = MaterialTheme.colorScheme.primary.copy(0.12f)
                                        ) {
                                            Text(
                                                "${item.category} · ${item.pagesCount} ${tr(lang, "ص", "p")}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, maxLines = 2)
                                        Text(
                                            item.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${item.authorName} · ${formatCompactCount(item.downloadsCount)} ${tr(lang, "تحميل", "dl")}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row {
                                        IconButton(onClick = { onToggleSave(item.id) }) {
                                            Icon(
                                                imageVector = if (item.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                                contentDescription = tr(lang, "حفظ", "Save"),
                                                tint = if (item.isSaved) AmberGold else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { onDownload(item.id) }) {
                                            Icon(
                                                imageVector = Icons.Outlined.Download,
                                                contentDescription = tr(lang, "تحميل", "Download"),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                items(state.courses, key = { "crs_${it.id}" }) { course ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Image(
                                painter = painterResource(course.coverRes),
                                contentDescription = course.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Text(course.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                            Text(
                                "${course.instructor} · ${course.lessonsCount} ${tr(lang, "درس", "lessons")} · ${course.durationHours} ${tr(lang, "ساعة", "hrs")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (course.isEnrolled) {
                                LinearProgressIndicator(
                                    progress = { course.progressPct / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    if (course.isEnrolled) "${course.progressPct}% ${tr(lang, "مكتمل", "complete")}" else course.level,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (course.isEnrolled) EmeraldDark else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                                Button(
                                    onClick = { onToggleEnrollCourse(course.id) },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        if (course.isEnrolled) tr(lang, "متابعة الدورة", "Continue") else tr(lang, "التسجيل مجاناً", "Enroll")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
