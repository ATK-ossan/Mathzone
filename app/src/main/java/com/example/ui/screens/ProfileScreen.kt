package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.MatchRecord
import com.example.data.model.MathAvatar
import com.example.data.model.PlayerProfile
import com.example.data.model.RankTier
import com.example.ui.components.MathAvatarBadge
import com.example.ui.components.RankTierBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatTile
import com.example.ui.components.formatDurationVi
import com.example.ui.theme.AzurePrimary
import com.example.ui.theme.CoralError
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.GrapeAccent
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.OnVividAccent
import com.example.ui.theme.SunnyGoldDark
import com.example.ui.viewmodel.UiState

@Composable
fun ProfileScreen(
    profileState: UiState<PlayerProfile>,
    historyState: UiState<List<MatchRecord>>,
    isSaving: Boolean,
    onSavePreferences: (displayName: String, gradeLevel: Int, avatarKey: String, showOnBoard: Boolean) -> Unit,
    onDeleteMatch: (String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (profileState) {
        is UiState.Loading -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AzurePrimary)
            }
        }

        is UiState.Error -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = profileState.message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }

        is UiState.Success -> {
            val profile = profileState.data
            var nameInput by remember(profile.userId) { mutableStateOf(profile.displayName) }
            var selectedGrade by remember(profile.userId) { mutableIntStateOf(profile.gradeLevel.toInt()) }
            var selectedAvatar by remember(profile.userId) { mutableStateOf(profile.avatarKey) }
            var showOnBoard by remember(profile.userId) { mutableStateOf(profile.showOnBoard) }
            var isDirty by remember(profile.userId) { mutableStateOf(false) }

            // Only sync remote snapshot fields when the user is not mid-edit
            LaunchedEffect(profile.displayName, profile.gradeLevel, profile.avatarKey, profile.showOnBoard, isDirty) {
                if (!isDirty) {
                    nameInput = profile.displayName
                    selectedGrade = profile.gradeLevel.toInt()
                    selectedAvatar = profile.avatarKey
                    showOnBoard = profile.showOnBoard
                }
            }

            val nameIsBlank = nameInput.trim().isEmpty()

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
                    item {
                        SectionHeader(
                            title = "Hồ sơ thí sinh",
                            subtitle = "Tùy chỉnh thông tin, avatar và xem lộ trình tấu hài",
                        )
                    }

                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(CrispWhite)
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    MathAvatarBadge(
                                        avatar = MathAvatar.fromKey(selectedAvatar),
                                        accentColor = profile.rankTier.accentColor,
                                        size = 56.dp,
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = profile.rankTier.displayNameVi,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = profile.rankTier.accentColor,
                                        )
                                        Text(
                                            text = "${profile.lp} LP • ${profile.wins} thắng / ${profile.losses} thua",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                RankTierBadge(tier = profile.rankTier, size = 48.dp)
                            }

                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = {
                                    if (it.length <= 50) {
                                        nameInput = it
                                        isDirty = true
                                    }
                                },
                                label = { Text("Tên hiển thị") },
                                singleLine = true,
                                isError = nameIsBlank,
                                supportingText = {
                                    Text(
                                        if (nameIsBlank) "Tên hiển thị không được để trống"
                                        else "${nameInput.length}/50 ký tự"
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_name_input"),
                            )

                            Column {
                                Text(
                                    text = "Khối lớp",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(10, 11, 12).forEach { grade ->
                                        FilterChip(
                                            selected = selectedGrade == grade,
                                            onClick = {
                                                selectedGrade = grade
                                                isDirty = true
                                            },
                                            label = { Text("Lớp $grade") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                selectedLabelColor = AzurePrimary,
                                            ),
                                            modifier = Modifier.testTag("profile_grade_$grade"),
                                        )
                                    }
                                }
                            }

                            Column {
                                Text(
                                    text = "Biểu tượng toán học",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    MathAvatar.entries.forEach { av ->
                                        val active = selectedAvatar == av.key
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (active) MaterialTheme.colorScheme.primaryContainer
                                                    else MaterialTheme.colorScheme.surfaceVariant
                                                )
                                                .border(
                                                    width = if (active) 2.dp else 1.dp,
                                                    color = if (active) AzurePrimary else MaterialTheme.colorScheme.outlineVariant,
                                                    shape = CircleShape,
                                                )
                                                .clickable {
                                                    selectedAvatar = av.key
                                                    isDirty = true
                                                }
                                                .testTag("avatar_${av.key}"),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = av.symbol,
                                                fontFamily = JetBrainsMono,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp,
                                                color = if (active) AzurePrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Hiển thị trên Bảng xếp hạng",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Chỉ hiển thị tên, khối lớp và LP (không lộ email).",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Switch(
                                    checked = showOnBoard,
                                    onCheckedChange = {
                                        showOnBoard = it
                                        isDirty = true
                                    },
                                    colors = SwitchDefaults.colors(checkedTrackColor = AzurePrimary),
                                    modifier = Modifier.testTag("profile_leaderboard_toggle"),
                                )
                            }

                            Button(
                                onClick = {
                                    if (!nameIsBlank) {
                                        isDirty = false
                                        onSavePreferences(nameInput, selectedGrade, selectedAvatar, showOnBoard)
                                    }
                                },
                                enabled = !isSaving && !nameIsBlank,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AzurePrimary,
                                    contentColor = OnVividAccent,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("save_profile_button"),
                            ) {
                                if (isSaving) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = OnVividAccent,
                                        strokeWidth = 2.dp,
                                    )
                                } else {
                                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.save_profile),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }

                    // Season stats 2x2 grid
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                StatTile(
                                    label = "LP cao nhất",
                                    value = "${profile.peakLp}",
                                    accentColor = SunnyGoldDark,
                                    modifier = Modifier.weight(1f),
                                )
                                StatTile(
                                    label = "Tỉ lệ thắng",
                                    value = "${profile.winRatePercent}%",
                                    accentColor = MintSuccess,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                StatTile(
                                    label = "Chuỗi thắng kỷ lục",
                                    value = "${profile.bestStreak}",
                                    accentColor = AzurePrimary,
                                    modifier = Modifier.weight(1f),
                                )
                                StatTile(
                                    label = "Độ chính xác",
                                    value = "${profile.accuracyPercent}%",
                                    accentColor = GrapeAccent,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }

                    // Rank ladder roadmap with witty taglines
                    item {
                        SectionHeader(title = stringResource(R.string.section_rank_ladder))
                        Spacer(Modifier.height(10.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(CrispWhite)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            RankTier.entries.forEach { tier ->
                                val unlocked = profile.peakLp >= tier.minLp
                                val isCurrent = profile.rankTier == tier
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (isCurrent) tier.accentColor.copy(alpha = 0.12f)
                                            else MaterialTheme.colorScheme.surfaceContainerLow
                                        )
                                        .border(
                                            width = if (isCurrent) 1.2.dp else 0.dp,
                                            color = if (isCurrent) tier.accentColor.copy(alpha = 0.55f) else androidx.compose.ui.graphics.Color.Transparent,
                                            shape = RoundedCornerShape(14.dp),
                                        )
                                        .padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        RankTierBadge(tier = tier, size = 38.dp)
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = tier.displayNameVi,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                                                color = if (unlocked) tier.accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Text(
                                                text = tier.taglineVi,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (tier == RankTier.CHALLENGER) "${tier.minLp}+"
                                        else "${tier.minLp}–${tier.maxLpExclusive - 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isCurrent) tier.accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    item {
                        SectionHeader(title = stringResource(R.string.section_history))
                    }

                    when (historyState) {
                        is UiState.Loading -> {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CircularProgressIndicator(color = AzurePrimary)
                                }
                            }
                        }

                        is UiState.Error -> {
                            item {
                                Text(
                                    text = historyState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                        }

                        is UiState.Success -> {
                            if (historyState.data.isEmpty()) {
                                item {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(CrispWhite)
                                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                                            .padding(20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.History,
                                            contentDescription = null,
                                            tint = AzurePrimary,
                                            modifier = Modifier.size(32.dp),
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = stringResource(R.string.empty_history_title),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = stringResource(R.string.empty_history_subtitle),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            } else {
                                items(historyState.data, key = { it.id }) { match ->
                                    MatchHistoryRow(
                                        match = match,
                                        onDelete = { onDeleteMatch(match.id) },
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("sign_out_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = null,
                                tint = CoralError,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.sign_out),
                                style = MaterialTheme.typography.labelLarge,
                                color = CoralError,
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchHistoryRow(
    match: MatchRecord,
    onDelete: () -> Unit,
) {
    val lpDelta = match.lpDelta.toInt()
    val positive = lpDelta >= 0
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CrispWhite)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (match.victory) "THẮNG" else "THUA",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (match.victory) MintSuccess else CoralError,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${match.gameMode.titleVi} • ${match.mathTopic.shortTitle}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Đúng ${match.correctCount}/${match.totalQuestions} • Combo x${match.bestCombo} • ${formatDurationVi(match.durationSeconds.toInt())}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = "${if (positive) "+" else ""}$lpDelta LP",
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = if (positive) MintSuccess else CoralError,
        )
        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = "Xóa trận đấu",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
