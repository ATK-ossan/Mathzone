package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.MatchResultSummary
import com.example.data.model.RankTier
import com.example.ui.components.BundledArtwork
import com.example.ui.components.RankTierBadge
import com.example.ui.components.StatTile
import com.example.ui.components.SunlitMathBackdrop
import com.example.ui.components.formatDurationVi
import com.example.ui.theme.AzureBright
import com.example.ui.theme.AzurePrimary
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralError
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GrapeAccent
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.OnVividAccent
import com.example.ui.theme.SkyCanvas
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldDark

@Composable
fun MatchResultScreen(
    summary: MatchResultSummary,
    onPlayAgain: () -> Unit,
    onBackHome: () -> Unit,
) {
    BackHandler { onBackHome() }

    val accuracyPercent = if (summary.totalQuestions == 0) 0 else {
        (summary.correctCount * 100) / summary.totalQuestions
    }
    val lpProgress by animateFloatAsState(
        targetValue = RankTier.progressInTier(summary.lpAfter),
        animationSpec = tween(700),
        label = "result_lp_progress",
    )
    val deltaColor = if (summary.lpDelta >= 0) MintSuccess else CoralError
    val deltaBg = if (summary.lpDelta >= 0) MintContainer else CoralContainer
    val deltaPrefix = if (summary.lpDelta >= 0) "+" else ""

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SkyCanvas)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter,
    ) {
        SunlitMathBackdrop(
            accentColor = if (summary.victory) SunnyGold else AzureBright,
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .align(Alignment.TopCenter),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (summary.promoted) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(GoldContainer)
                        .border(1.5.dp, SunnyGold, RoundedCornerShape(50))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowUpward,
                        contentDescription = null,
                        tint = SunnyGoldDark,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "LÊN HẠNG ${summary.tierAfter.displayNameVi.uppercase()}!",
                        style = MaterialTheme.typography.labelLarge,
                        color = SunnyGoldDark,
                    )
                }
                Spacer(Modifier.height(14.dp))
            }

            // Jewel-framed trophy badge
            Box(
                modifier = Modifier
                    .size(156.dp)
                    .clip(RoundedCornerShape(34.dp))
                    .background(
                        Brush.linearGradient(
                            colors = if (summary.victory) listOf(SunnyGold, AzureBright)
                            else listOf(CoralError.copy(alpha = 0.7f), AzureBright.copy(alpha = 0.7f))
                        )
                    )
                    .padding(4.dp),
                contentAlignment = Alignment.Center,
            ) {
                BundledArtwork(
                    resId = R.drawable.img_victory_trophy,
                    contentDescription = "Cúp kết quả trận đấu",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(30.dp)),
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = if (summary.victory) "QUÁ ĐỈNH! CHIẾN THẮNG" else "HƠI XUI! LÀM LẠI NHÉ",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (summary.victory) SunnyGoldDark else CoralError,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${summary.mode.titleVi} • ${summary.topic.titleVi}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(18.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(CrispWhite)
                    .border(1.5.dp, summary.tierAfter.accentColor.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                    .padding(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        RankTierBadge(tier = summary.tierAfter, size = 60.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = summary.tierAfter.displayNameVi,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = summary.tierAfter.accentColor,
                            )
                            Text(
                                text = "${summary.lpAfter} LP",
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }

                    Text(
                        text = "$deltaPrefix${summary.lpDelta} LP",
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = deltaColor,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(deltaBg)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }

                Spacer(Modifier.height(14.dp))
                LinearProgressIndicator(
                    progress = { lpProgress },
                    color = summary.tierAfter.accentColor,
                    trackColor = Color(0xFFDCEAFE),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(50)),
                )
                Spacer(Modifier.height(8.dp))
                val nextTier = RankTier.nextTier(summary.tierAfter)
                Text(
                    text = if (nextTier != null) {
                        "Còn ${RankTier.lpToNextTier(summary.lpAfter)} LP để lên \"${nextTier.displayNameVi}\""
                    } else {
                        "Đỉnh cao Trùm Cuối Gauss!"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatTile(
                    label = "Số câu đúng",
                    value = "${summary.correctCount}/${summary.totalQuestions}",
                    accentColor = MintSuccess,
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    label = "Chính xác",
                    value = "$accuracyPercent%",
                    accentColor = AzurePrimary,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatTile(
                    label = "Combo cao nhất",
                    value = "x${summary.bestCombo}",
                    accentColor = SunnyGoldDark,
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    label = "Thời gian",
                    value = formatDurationVi(summary.durationSeconds),
                    accentColor = GrapeAccent,
                    modifier = Modifier.weight(1f),
                )
            }

            if (!summary.savedRemotely) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Chưa đồng bộ được lên đám mây: ${summary.saveError ?: "kiểm tra kết nối mạng."}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(Modifier.height(22.dp))

            Button(
                onClick = onPlayAgain,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AzurePrimary,
                    contentColor = OnVividAccent,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("result_play_again_button"),
            ) {
                Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Đấu tiếp trận mới",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(Modifier.height(10.dp))

            OutlinedButton(
                onClick = onBackHome,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("result_back_home_button"),
            ) {
                Icon(Icons.Filled.Home, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Về Đấu trường",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
