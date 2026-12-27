package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.LeaderboardEntry
import com.example.ui.components.BundledArtwork
import com.example.ui.components.MathAvatarBadge
import com.example.ui.components.RankTierBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AzurePrimary
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldDark
import com.example.ui.theme.TierBronze
import com.example.ui.theme.TierSilver
import com.example.ui.viewmodel.UiState

@Composable
fun LeaderboardScreen(
    leaderboardState: UiState<List<LeaderboardEntry>>,
    selectedGrade: Int,
    currentUserId: String,
    onSelectGrade: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(12.dp))
            SectionHeader(
                title = "Bảng Xếp Hạng",
                subtitle = "Ai sẽ trở thành Trùm Cuối Gauss mùa 2026?",
            )
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(0 to "Tất cả", 10 to "Lớp 10", 11 to "Lớp 11", 12 to "Lớp 12").forEach { (grade, label) ->
                    FilterChip(
                        selected = selectedGrade == grade,
                        onClick = { onSelectGrade(grade) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = AzurePrimary,
                        ),
                        modifier = Modifier.testTag("leaderboard_filter_$grade"),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))

            when (leaderboardState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = AzurePrimary)
                    }
                }

                is UiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = leaderboardState.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                is UiState.Success -> {
                    val filtered = leaderboardState.data.filter { entry ->
                        selectedGrade == 0 || entry.gradeLevel.toInt() == selectedGrade
                    }

                    if (filtered.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(186.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp)),
                            ) {
                                BundledArtwork(
                                    resId = R.drawable.img_empty_leaderboard,
                                    contentDescription = "Bảng xếp hạng trống",
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = stringResource(R.string.empty_leaderboard_title),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.empty_leaderboard_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(bottom = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            item {
                                PodiumRow(
                                    topEntries = filtered.take(3),
                                    currentUserId = currentUserId,
                                )
                                Spacer(Modifier.height(6.dp))
                            }

                            itemsIndexed(filtered, key = { _, item -> item.userId }) { index, entry ->
                                LeaderboardRowCard(
                                    rank = index + 1,
                                    entry = entry,
                                    isCurrentUser = entry.userId == currentUserId,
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
private fun PodiumRow(
    topEntries: List<LeaderboardEntry>,
    currentUserId: String,
) {
    if (topEntries.isEmpty()) return
    val first = topEntries.getOrNull(0)
    val second = topEntries.getOrNull(1)
    val third = topEntries.getOrNull(2)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        if (second != null) {
            PodiumPedestal(
                rank = 2,
                entry = second,
                medalColor = TierSilver,
                bgColor = CrispWhite,
                heightDp = 128,
                isCurrentUser = second.userId == currentUserId,
                modifier = Modifier.weight(1f),
            )
        } else {
            Spacer(Modifier.weight(1f))
        }

        if (first != null) {
            PodiumPedestal(
                rank = 1,
                entry = first,
                medalColor = SunnyGoldDark,
                bgColor = GoldContainer,
                heightDp = 152,
                isCurrentUser = first.userId == currentUserId,
                modifier = Modifier.weight(1.15f),
            )
        }

        if (third != null) {
            PodiumPedestal(
                rank = 3,
                entry = third,
                medalColor = TierBronze,
                bgColor = CrispWhite,
                heightDp = 114,
                isCurrentUser = third.userId == currentUserId,
                modifier = Modifier.weight(1f),
            )
        } else {
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun PodiumPedestal(
    rank: Int,
    entry: LeaderboardEntry,
    medalColor: Color,
    bgColor: Color,
    heightDp: Int,
    isCurrentUser: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (rank == 1) {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = "Hạng nhất",
                tint = SunnyGold,
                modifier = Modifier.size(26.dp),
            )
            Spacer(Modifier.height(2.dp))
        }
        MathAvatarBadge(
            avatar = entry.avatar,
            accentColor = medalColor,
            size = if (rank == 1) 54.dp else 44.dp,
        )
        Spacer(Modifier.height(6.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(heightDp.dp)
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 12.dp, bottomEnd = 12.dp))
                .background(bgColor)
                .border(
                    width = if (isCurrentUser) 2.dp else 1.2.dp,
                    color = if (isCurrentUser) AzurePrimary else medalColor.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 12.dp, bottomEnd = 12.dp),
                )
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "#$rank",
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = medalColor,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = entry.displayName,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "${entry.lp} LP",
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = AzurePrimary,
            )
            Text(
                text = "Lớp ${entry.gradeLevel}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LeaderboardRowCard(
    rank: Int,
    entry: LeaderboardEntry,
    isCurrentUser: Boolean,
) {
    val tier = entry.rankTier
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (isCurrentUser) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                else CrispWhite
            )
            .border(
                width = if (isCurrentUser) 1.6.dp else 1.dp,
                color = if (isCurrentUser) AzurePrimary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(18.dp),
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "$rank",
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = when (rank) {
                1 -> SunnyGoldDark
                2 -> TierSilver
                3 -> TierBronze
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.width(28.dp),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.width(6.dp))
        RankTierBadge(tier = tier, size = 40.dp)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = entry.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (isCurrentUser) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "BẠN",
                        style = MaterialTheme.typography.labelSmall,
                        color = AzurePrimary,
                    )
                }
            }
            Text(
                text = "${tier.displayNameVi} • Lớp ${entry.gradeLevel} • ${entry.wins} thắng",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${entry.lp}",
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = tier.accentColor,
            )
            Text(
                text = "LP",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
