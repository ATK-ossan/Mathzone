package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.GameMode
import com.example.data.model.MathTopic
import com.example.data.model.PlayerProfile
import com.example.data.model.RankTier
import com.example.ui.components.MathAvatarBadge
import com.example.ui.components.RankTierBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.SunlitMathBackdrop
import com.example.ui.components.iconVector
import com.example.ui.theme.AzureBright
import com.example.ui.theme.AzurePrimary
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GrapeAccent
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.OnVividAccent
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldDark
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArenaHomeScreen(
    profileState: UiState<PlayerProfile>,
    onRetryProfile: () -> Unit,
    onStartMatch: (GameMode, MathTopic, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var topicForSheet by remember { mutableStateOf<MathTopic?>(null) }

    when (profileState) {
        is UiState.Loading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = AzurePrimary)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Đang chuẩn bị đề thi & đấu trường...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        is UiState.Error -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = profileState.message,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onRetryProfile,
                        colors = ButtonDefaults.buttonColors(containerColor = AzurePrimary),
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Thử lại")
                    }
                }
            }
        }

        is UiState.Success -> {
            val profile = profileState.data
            val tier = profile.rankTier
            val nextTier = RankTier.nextTier(tier)
            val lp = profile.lp.toInt()
            val progress by animateFloatAsState(
                targetValue = RankTier.progressInTier(lp),
                animationSpec = tween(600),
                label = "lp_progress",
            )

            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Header greeting row
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                MathAvatarBadge(
                                    avatar = profile.avatar,
                                    accentColor = tier.accentColor,
                                    size = 48.dp,
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Chào ${profile.displayName}!",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "Lớp ${profile.gradeLevel} • Mùa giải 2026",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            // Streak badge
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (profile.currentStreak > 0) GoldContainer else CrispWhite)
                                    .border(
                                        1.dp,
                                        if (profile.currentStreak > 0) SunnyGold
                                        else MaterialTheme.colorScheme.outlineVariant,
                                        RoundedCornerShape(50),
                                    )
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalFireDepartment,
                                    contentDescription = "Chuỗi thắng",
                                    tint = if (profile.currentStreak > 0) SunnyGoldDark
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${profile.currentStreak}",
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (profile.currentStreak > 0) SunnyGoldDark
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    // Bright sunlit Hero Rank Card
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(26.dp))
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(CrispWhite, Color(0xFFEAF5FF))
                                    )
                                )
                                .border(
                                    width = 1.5.dp,
                                    color = tier.accentColor.copy(alpha = 0.42f),
                                    shape = RoundedCornerShape(26.dp),
                                )
                        ) {
                            SunlitMathBackdrop(
                                accentColor = tier.accentColor,
                                modifier = Modifier.matchParentSize(),
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "DANH HIỆU HIỆN TẠI",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = tier.displayNameVi,
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = tier.accentColor,
                                            maxLines = 2,
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = tier.taglineVi,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Row(verticalAlignment = Alignment.Bottom) {
                                            Text(
                                                text = "$lp",
                                                fontFamily = JetBrainsMono,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 30.sp,
                                                color = MaterialTheme.colorScheme.onBackground,
                                            )
                                            Spacer(Modifier.width(5.dp))
                                            Text(
                                                text = "LP",
                                                fontFamily = JetBrainsMono,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = AzurePrimary,
                                                modifier = Modifier.padding(bottom = 5.dp),
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    RankTierBadge(tier = tier, size = 86.dp)
                                }

                                Spacer(Modifier.height(14.dp))

                                LinearProgressIndicator(
                                    progress = { progress },
                                    color = tier.accentColor,
                                    trackColor = Color(0xFFDCEAFE),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(50)),
                                )

                                Spacer(Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = if (nextTier != null) {
                                            "Còn ${RankTier.lpToNextTier(lp)} LP → ${nextTier.displayNameVi}"
                                        } else {
                                            "Đỉnh cao Trùm Cuối Gauss!"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Thắng ${profile.winRatePercent}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SunnyGoldDark,
                                    )
                                }

                                Spacer(Modifier.height(18.dp))

                                // Primary vivid CTA button
                                Button(
                                    onClick = { onStartMatch(GameMode.RANKED, MathTopic.ALL, 0) },
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.Transparent,
                                        contentColor = OnVividAccent,
                                    ),
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(AzureBright, AzurePrimary)
                                            )
                                        )
                                        .testTag("play_ranked_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp),
                                        tint = OnVividAccent,
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.cta_play_ranked),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp,
                                        color = OnVividAccent,
                                    )
                                }
                            }
                        }
                    }

                    // Quick Mode Row
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            QuickModeCard(
                                title = stringResource(R.string.cta_speed_run),
                                subtitle = "6 câu • 20s/câu",
                                accent = SunnyGoldDark,
                                bgTint = GoldContainer,
                                icon = Icons.Filled.Bolt,
                                onClick = { onStartMatch(GameMode.SPEED, MathTopic.ALL, 0) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("play_speed_button"),
                            )
                            QuickModeCard(
                                title = stringResource(R.string.cta_practice_topic),
                                subtitle = "Chọn chuyên đề & khối",
                                accent = GrapeAccent,
                                bgTint = MaterialTheme.colorScheme.tertiaryContainer,
                                icon = Icons.Filled.MenuBook,
                                onClick = { topicForSheet = MathTopic.ALL },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("open_practice_button"),
                            )
                        }
                    }

                    // Topic grid header
                    item {
                        SectionHeader(
                            title = stringResource(R.string.section_topics),
                            subtitle = "Luyện riêng từng mảng kiến thức với công thức chuẩn SGK",
                        )
                    }

                    // 2-column grid rows for 8 topics
                    val topicRows = MathTopic.playableTopics.chunked(2)
                    items(topicRows.size) { rowIndex ->
                        val rowTopics = topicRows[rowIndex]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            rowTopics.forEach { topic ->
                                TopicArenaCard(
                                    topic = topic,
                                    onClick = { topicForSheet = topic },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("topic_card_${topic.id.lowercase()}"),
                                )
                            }
                            if (rowTopics.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    item { Spacer(Modifier.height(12.dp)) }
                }
            }

            // Topic & Grade selector sheet
            val selectedTopic = topicForSheet
            if (selectedTopic != null) {
                var selectedGrade by remember(selectedTopic) { mutableIntStateOf(0) }
                var chosenTopic by remember(selectedTopic) { mutableStateOf(selectedTopic) }

                ModalBottomSheet(
                    onDismissRequest = { topicForSheet = null },
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                    containerColor = CrispWhite,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = if (selectedTopic == MathTopic.ALL) "Luyện theo chuyên đề" else chosenTopic.titleVi,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "6 câu hỏi • không mất mạng • cộng LP khi trả lời đúng",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "Chọn khối lớp",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(0 to "Tất cả", 10 to "Lớp 10", 11 to "Lớp 11", 12 to "Lớp 12").forEach { (gradeVal, label) ->
                                FilterChip(
                                    selected = selectedGrade == gradeVal,
                                    onClick = { selectedGrade = gradeVal },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = AzurePrimary,
                                    ),
                                    modifier = Modifier.testTag("practice_grade_$gradeVal"),
                                )
                            }
                        }

                        if (selectedTopic == MathTopic.ALL) {
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "Chuyên đề",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(8.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                MathTopic.playableTopics.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        pair.forEach { t ->
                                            FilterChip(
                                                selected = chosenTopic == t,
                                                onClick = { chosenTopic = t },
                                                label = {
                                                    Text(
                                                        text = t.shortTitle,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = GoldContainer,
                                                    selectedLabelColor = SunnyGoldDark,
                                                ),
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(20.dp))
                        Button(
                            onClick = {
                                topicForSheet = null
                                onStartMatch(GameMode.TOPIC, chosenTopic, selectedGrade)
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AzurePrimary,
                                contentColor = OnVividAccent,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("confirm_practice_start_button"),
                        ) {
                            Text(
                                text = "Bắt đầu luyện tập",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(Modifier.height(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickModeCard(
    title: String,
    subtitle: String,
    accent: Color,
    bgTint: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(CrispWhite)
            .border(1.2.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(bgTint),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(21.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TopicArenaCard(
    topic: MathTopic,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(CrispWhite)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = topic.iconVector(),
                    contentDescription = null,
                    tint = AzurePrimary,
                    modifier = Modifier.size(19.dp),
                )
            }
            Text(
                text = topic.symbol,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = SunnyGoldDark,
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = topic.shortTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = topic.gradesLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
