package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddAlarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Filter2
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.GameMode
import com.example.ui.components.MathText
import com.example.ui.theme.AzurePrimary
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralError
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.OnVividAccent
import com.example.ui.theme.SkyCanvas
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldDark
import com.example.ui.viewmodel.MatchUiState

@Composable
fun MatchPlayScreen(
    state: MatchUiState,
    onSelectAnswer: (Int) -> Unit,
    onUseFiftyFifty: () -> Unit,
    onUseExtraTime: () -> Unit,
    onUseSkip: () -> Unit,
    onNextOrFinish: () -> Unit,
    onAbandon: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    var showExitConfirm by remember { mutableStateOf(false) }

    BackHandler {
        showExitConfirm = true
    }

    val question = state.currentQuestion
    if (question == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SkyCanvas),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = AzurePrimary)
        }
        return
    }

    val timerFraction by animateFloatAsState(
        targetValue = (state.remainingSeconds.toFloat() / state.maxSecondsForQuestion.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(280),
        label = "timer_fraction",
    )
    val timerColor by animateColorAsState(
        targetValue = when {
            state.remainingSeconds <= 8 -> CoralError
            state.remainingSeconds <= 18 -> SunnyGoldDark
            else -> AzurePrimary
        },
        label = "timer_color",
    )
    val optionLabels = listOf("A", "B", "C", "D")
    val isCorrectSelection = state.answered && state.selectedOptionIndex == question.correctIndex
    val outOfLives = state.mode != GameMode.TOPIC && state.livesRemaining <= 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SkyCanvas)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            // Top HUD bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = { showExitConfirm = true },
                    modifier = Modifier.testTag("match_exit_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Thoát trận đấu",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${state.mode.titleVi.uppercase()} • ${state.currentIndex + 1}/${state.questions.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AzurePrimary,
                    )
                    Spacer(Modifier.height(5.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        repeat(state.questions.size) { idx ->
                            Box(
                                modifier = Modifier
                                    .width(if (idx == state.currentIndex) 18.dp else 8.dp)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        when {
                                            idx < state.currentIndex -> MintSuccess
                                            idx == state.currentIndex -> AzurePrimary
                                            else -> MaterialTheme.colorScheme.surfaceContainerHighest
                                        }
                                    )
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(CrispWhite)
                        .border(1.5.dp, timerColor.copy(alpha = 0.65f), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Timer,
                        contentDescription = "Thời gian còn lại",
                        tint = timerColor,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${state.remainingSeconds}s",
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = timerColor,
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { timerFraction },
                color = timerColor,
                trackColor = Color(0xFFDCEAFE),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50)),
            )

            Spacer(Modifier.height(10.dp))

            // Lives + Combo row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (state.mode != GameMode.TOPIC) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(state.maxLives) { idx ->
                            val alive = idx < state.livesRemaining
                            Icon(
                                imageVector = if (alive) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = if (alive) "Mạng còn lại" else "Đã mất mạng",
                                tint = if (alive) CoralError else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Luyện tập (không mất mạng)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (state.currentCombo >= 2) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(GoldContainer)
                            .border(1.dp, SunnyGold, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = "Combo",
                            tint = SunnyGoldDark,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "COMBO x${state.currentCombo}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SunnyGoldDark,
                        )
                    }
                } else {
                    Text(
                        text = "Đúng: ${state.correctCount}/${state.currentIndex + if (state.answered) 1 else 0}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Bright Question Card with proper stacked MathText
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(CrispWhite)
                        .border(1.2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
                        .padding(18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = question.topic.shortTitle,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = AzurePrimary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .padding(horizontal = 9.dp, vertical = 4.dp),
                            )
                            Text(
                                text = "Lớp ${question.grade}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .padding(horizontal = 9.dp, vertical = 4.dp),
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            repeat(3) { starIdx ->
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = if (starIdx < question.difficulty) SunnyGold
                                    else Color(0xFFDCEAFE),
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    MathText(
                        text = question.prompt,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                // 4 Crisp Answer Cards with textbook MathText
                question.options.forEachIndexed { idx, optionText ->
                    val isEliminated = idx in state.eliminatedOptions
                    val isSelected = state.selectedOptionIndex == idx
                    val isCorrectOption = idx == question.correctIndex

                    val targetBg = when {
                        state.answered && isCorrectOption -> MintContainer
                        state.answered && isSelected && !isCorrectOption -> CoralContainer
                        isSelected -> MaterialTheme.colorScheme.primaryContainer
                        else -> CrispWhite
                    }
                    val targetBorder = when {
                        state.answered && isCorrectOption -> MintSuccess
                        state.answered && isSelected && !isCorrectOption -> CoralError
                        isSelected -> AzurePrimary
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }
                    val bgColor by animateColorAsState(targetValue = targetBg, label = "opt_bg_$idx")
                    val borderColor by animateColorAsState(targetValue = targetBorder, label = "opt_bd_$idx")

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 58.dp)
                            .alpha(if (isEliminated) 0.28f else 1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(bgColor)
                            .border(1.5.dp, borderColor, RoundedCornerShape(18.dp))
                            .clickable(enabled = !state.answered && !isEliminated) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSelectAnswer(idx)
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("option_${idx}"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (state.answered && isCorrectOption) MintSuccess
                                    else if (state.answered && isSelected) CoralError
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = optionLabels.getOrElse(idx) { "?" },
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (state.answered && (isCorrectOption || isSelected)) CrispWhite
                                else AzurePrimary,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        MathText(
                            text = optionText,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f),
                        )
                        if (state.answered && isCorrectOption) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Đáp án đúng",
                                tint = MintSuccess,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }

                // Explanation Card with textbook MathText + bonus badge
                AnimatedVisibility(
                    visible = state.answered,
                    enter = fadeIn(tween(220)) + expandVertically(tween(260)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (isCorrectSelection) MintContainer.copy(alpha = 0.72f)
                                else GoldContainer
                            )
                            .border(
                                1.2.dp,
                                if (isCorrectSelection) MintSuccess.copy(alpha = 0.55f)
                                else SunnyGold.copy(alpha = 0.65f),
                                RoundedCornerShape(20.dp),
                            )
                            .padding(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Lightbulb,
                                    contentDescription = null,
                                    tint = if (isCorrectSelection) MintSuccess else SunnyGoldDark,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = when {
                                        isCorrectSelection -> "Chuẩn không cần chỉnh!"
                                        state.timedOut -> "Hết giờ mất rồi!"
                                        else -> "Suýt đúng! Xem giải nhé"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCorrectSelection) MintSuccess else SunnyGoldDark,
                                )
                            }
                            if (isCorrectSelection && state.lastAnswerBonus > 0) {
                                Text(
                                    text = "+${state.lastAnswerBonus} LP thưởng",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SunnyGoldDark,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(GoldContainer)
                                        .border(1.dp, SunnyGold, RoundedCornerShape(50))
                                        .padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        MathText(
                            text = question.solution,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 14.sp,
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
            }

            if (!state.answered) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    LifelineButton(
                        icon = Icons.Filled.Filter2,
                        label = stringResource(R.string.lifeline_5050),
                        used = state.usedFiftyFifty,
                        onClick = onUseFiftyFifty,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("lifeline_5050"),
                    )
                    LifelineButton(
                        icon = Icons.Filled.AddAlarm,
                        label = stringResource(R.string.lifeline_plus_time),
                        used = state.usedExtraTime,
                        onClick = onUseExtraTime,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("lifeline_time"),
                    )
                    LifelineButton(
                        icon = Icons.Filled.SwapHoriz,
                        label = stringResource(R.string.lifeline_skip),
                        used = state.usedSkip,
                        onClick = onUseSkip,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("lifeline_skip"),
                    )
                }
            } else {
                Button(
                    onClick = onNextOrFinish,
                    enabled = !state.finishing,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.isLastQuestion || outOfLives) SunnyGold else AzurePrimary,
                        contentColor = if (state.isLastQuestion || outOfLives) MaterialTheme.colorScheme.onBackground else OnVividAccent,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .height(54.dp)
                        .testTag("next_question_button"),
                ) {
                    if (state.finishing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = OnVividAccent,
                            strokeWidth = 2.5.dp,
                        )
                    } else {
                        Text(
                            text = if (state.isLastQuestion || outOfLives) {
                                stringResource(R.string.finish_match)
                            } else {
                                stringResource(R.string.next_question)
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = CrispWhite,
            title = { Text("Rời khỏi trận đấu?") },
            text = { Text("Tiến độ trận hiện tại sẽ không được lưu và bạn sẽ quay về Đấu trường.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitConfirm = false
                        onAbandon()
                    },
                    modifier = Modifier.testTag("confirm_abandon_match"),
                ) {
                    Text("Thoát trận", color = CoralError)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) {
                    Text("Chơi tiếp", color = AzurePrimary)
                }
            },
        )
    }
}

@Composable
private fun LifelineButton(
    icon: ImageVector,
    label: String,
    used: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentTint: Color = if (used) {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
    } else {
        AzurePrimary
    }
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (used) Color(0xFFEAF3FF).copy(alpha = 0.5f) else CrispWhite)
            .border(
                1.dp,
                if (used) MaterialTheme.colorScheme.outlineVariant else AzurePrimary.copy(alpha = 0.45f),
                RoundedCornerShape(14.dp),
            )
            .clickable(enabled = !used, onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentTint,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = contentTint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
