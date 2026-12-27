package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLang
import com.example.data.TabId
import com.example.data.tr
import com.example.ui.theme.*

@Composable
fun YouLearnBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(
                Brush.linearGradient(listOf(RoyalBlue, SkyBlue))
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.School,
            contentDescription = "YouLearn",
            tint = Color.White,
            modifier = Modifier.size(size * 0.6f)
        )
    }
}

@Composable
fun YouLearnCircularLogo(
    modifier: Modifier = Modifier,
    size: Dp = 34.dp
) {
    Image(
        painter = painterResource(id = R.drawable.youlearn_icon_fg_1798376816453),
        contentDescription = "YouLearn",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
    )
}

@Composable
fun UserAvatar(
    name: String,
    colorHex: Long,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    avatarUrl: String = "",
    hasGoldFrame: Boolean = false,
    isOnline: Boolean = false
) {
    val initials = name.trim().split(" ")
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.take(1) }
        .ifEmpty { "Y" }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (hasGoldFrame) {
                        Modifier.border(
                            width = 2.5.dp,
                            brush = Brush.linearGradient(listOf(NabghaGold, AmberGold, NabghaGold)),
                            shape = CircleShape
                        ).padding(2.dp)
                    } else Modifier
                )
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(Color(colorHex), Color(colorHex).copy(alpha = 0.78f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (size.value * 0.36f).sp,
                maxLines = 1
            )
            if (avatarUrl.isNotBlank()) {
                coil.compose.AsyncImage(
                    model = avatarUrl,
                    contentDescription = name,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        if (isOnline) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(size * 0.28f)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(1.5.dp)
                    .clip(CircleShape)
                    .background(EmeraldSuccess)
            )
        }
    }
}

@Composable
fun VerifiedBadge(
    modifier: Modifier = Modifier,
    size: Dp = 16.dp
) {
    Icon(
        imageVector = Icons.Filled.Verified,
        contentDescription = "Verified",
        tint = SkyBlue,
        modifier = modifier.size(size)
    )
}

@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    brush: Brush = Brush.horizontalGradient(listOf(RoyalBlue, SkyBlue))
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (enabled) brush else Brush.horizontalGradient(listOf(Color.Gray.copy(0.4f), Color.Gray.copy(0.4f))))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = text,
                color = Color.White,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun CategoryChipRow(
    categories: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        categories.forEach { cat ->
            val active = cat == selected
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                border = if (!active) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { onSelect(cat) }
            ) {
                Text(
                    text = cat,
                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (actionText != null && onAction != null) {
                Spacer(Modifier.height(4.dp))
                GradientButton(text = actionText, onClick = onAction)
            }
        }
    }
}

@Composable
fun YouLearnBottomBar(
    activeTab: TabId,
    lang: AppLang,
    onSelect: (TabId) -> Unit,
    onOpenCreateMenu: () -> Unit = {}
) {
    val activeBlue = Color(0xFF0284C7)
    val activePillBg = Color(0xFFE0F2FE)
    val inactiveGray = Color(0xFF64748B)
    val barSurface = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .height(74.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Floating pill background bar
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(22.dp),
                    ambientColor = Color.Black.copy(alpha = 0.08f),
                    spotColor = Color.Black.copy(alpha = 0.12f)
                ),
            shape = RoundedCornerShape(22.dp),
            color = barSurface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
        ) {
            // RTL order (Start = Right, End = Left): الرئيسية | الفيديوهات | (+) spacer | المجتمعات | الملف الشخصي
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BottomNavSlot(
                    label = tr(lang, "الرئيسية", "Home"),
                    icon = if (activeTab == TabId.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                    selected = activeTab == TabId.HOME,
                    activeColor = activeBlue,
                    activePillBg = activePillBg,
                    inactiveColor = inactiveGray,
                    testTag = "nav_home",
                    onClick = { onSelect(TabId.HOME) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavSlot(
                    label = tr(lang, "الفيديوهات", "Videos"),
                    icon = if (activeTab == TabId.REELS) Icons.Filled.Movie else Icons.Outlined.Movie,
                    selected = activeTab == TabId.REELS,
                    activeColor = activeBlue,
                    activePillBg = activePillBg,
                    inactiveColor = inactiveGray,
                    testTag = "nav_reels",
                    onClick = { onSelect(TabId.REELS) },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(64.dp))
                BottomNavSlot(
                    label = tr(lang, "المجتمعات", "Groups"),
                    icon = if (activeTab == TabId.COMMUNITIES) Icons.Filled.Groups else Icons.Outlined.Groups,
                    selected = activeTab == TabId.COMMUNITIES,
                    activeColor = activeBlue,
                    activePillBg = activePillBg,
                    inactiveColor = inactiveGray,
                    testTag = "nav_communities",
                    onClick = { onSelect(TabId.COMMUNITIES) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavSlot(
                    label = tr(lang, "الملف الشخصي", "Profile"),
                    icon = if (activeTab == TabId.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                    selected = activeTab == TabId.PROFILE,
                    activeColor = activeBlue,
                    activePillBg = activePillBg,
                    inactiveColor = inactiveGray,
                    testTag = "nav_profile",
                    onClick = { onSelect(TabId.PROFILE) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Raised center circular blue "+" button
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(56.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = SkyBlue.copy(alpha = 0.45f),
                    spotColor = SkyBlue.copy(alpha = 0.5f)
                )
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF0EA5E9), Color(0xFF0284C7))
                    )
                )
                .border(3.dp, Color.White, CircleShape)
                .testTag("nav_create_plus")
                .clickable(onClick = onOpenCreateMenu),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = tr(lang, "إنشاء جديد", "Create new"),
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun BottomNavSlot(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    activeColor: Color,
    activePillBg: Color,
    inactiveColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .fillMaxHeight()
            .padding(vertical = 5.dp, horizontal = 2.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) activePillBg else Color.Transparent)
            .testTag(testTag)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) activeColor else inactiveColor,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                color = if (selected) activeColor else inactiveColor,
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

fun formatCompactCount(count: Int): String {
    return when {
        count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000f)
        count >= 1_000 -> String.format("%.1fK", count / 1_000f)
        else -> count.toString()
    }
}

fun formatDuration(sec: Int): String {
    val m = sec / 60
    val s = sec % 60
    return "%d:%02d".format(m, s)
}
