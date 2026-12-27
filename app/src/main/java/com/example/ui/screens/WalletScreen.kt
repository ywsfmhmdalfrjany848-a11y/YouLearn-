package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.ui.components.GradientButton
import com.example.ui.theme.*
import com.example.viewmodel.YouLearnUiState

@Composable
fun WalletScreen(
    state: YouLearnUiState,
    onBack: () -> Unit,
    onClaimDaily: () -> Unit,
    onRedeemPerk: (String, String, Int) -> Unit
) {
    val lang = state.lang
    var filter by remember { mutableStateOf("all") } // all | earn | spend

    val txs = state.transactions.filter {
        when (filter) {
            "earn" -> it.isEarn
            "spend" -> !it.isEarn
            else -> true
        }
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
                        text = tr(lang, "محفظة النقاط والمكافآت", "Points Wallet"),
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Balance Hero Card
            item {
                Surface(shape = RoundedCornerShape(24.dp), color = Color.Transparent) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(DarkBackground, RoyalBlue, SkyBlue)))
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = tr(lang, "رصيدك الحالي", "Current Balance"),
                                color = Color.White.copy(0.8f),
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "${state.currentUser.pointsBalance} ${tr(lang, "نقطة", "pts")}",
                                color = AmberGold,
                                style = MaterialTheme.typography.displayLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = tr(
                                    lang,
                                    "🔥 سلسلة التعلم: ${state.streakDays} أيام · الأطول: ${state.longestStreak}",
                                    "🔥 Streak: ${state.streakDays} days · Best: ${state.longestStreak}"
                                ),
                                color = Color.White.copy(0.9f),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            GradientButton(
                                text = if (state.checkedInToday) tr(lang, "تم تسجيل حضور اليوم ✓", "Checked In Today ✓")
                                else tr(lang, "تسجيل الحضور اليومي (+20 نقطة)", "Daily Check-In (+20 pts)"),
                                brush = Brush.horizontalGradient(
                                    if (state.checkedInToday) listOf(EmeraldDark, EmeraldSuccess) else listOf(NabghaGold, AmberGold)
                                ),
                                enabled = !state.checkedInToday,
                                onClick = onClaimDaily,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Redeem Perks
            item {
                Text(
                    text = tr(lang, "استبدال النقاط بمزايا", "Redeem Perks"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            val perks = listOf(
                Triple("post_boost", tr(lang, "تعزيز أحدث منشور ⚡", "Boost Latest Post ⚡"), 30),
                Triple("badge_star", tr(lang, "شارة نجم التفاعل ⭐", "Star Engagement Badge ⭐"), 50),
                Triple("gold_frame", tr(lang, "الإطار الذهبي للصورة 👑", "Gold Avatar Frame 👑"), 80)
            )
            items(perks, key = { it.first }) { (key, title, cost) ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "$cost ${tr(lang, "نقطة", "points")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = AmberGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val alreadyUnlocked = key == "gold_frame" && state.currentUser.hasGoldFrame
                        Button(
                            onClick = { onRedeemPerk(key, title, cost) },
                            enabled = !alreadyUnlocked && state.currentUser.pointsBalance >= cost,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (alreadyUnlocked) tr(lang, "مفعّل ✓", "Active ✓") else tr(lang, "استبدال", "Redeem"))
                        }
                    }
                }
            }

            // History Header & Filters
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr(lang, "سجل العمليات", "Transactions"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            "all" to tr(lang, "الكل", "All"),
                            "earn" to tr(lang, "مكتسبة", "Earned"),
                            "spend" to tr(lang, "مصروفة", "Spent")
                        ).forEach { (id, lbl) ->
                            FilterChip(selected = filter == id, onClick = { filter = id }, label = { Text(lbl) })
                        }
                    }
                }
            }
            items(txs, key = { it.id }) { tx ->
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
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background((if (tx.isEarn) EmeraldSuccess else RoseError).copy(0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (tx.isEarn) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
                                contentDescription = null,
                                tint = if (tx.isEarn) EmeraldDark else RoseError,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(tx.timeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = "${if (tx.isEarn) "+" else "-"}${tx.amount}",
                            color = if (tx.isEarn) EmeraldDark else RoseError,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}
