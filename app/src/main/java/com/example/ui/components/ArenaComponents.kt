package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Polyline
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.MathAvatar
import com.example.data.model.MathTopic
import com.example.data.model.RankTier
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SunnyGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BundledArtwork(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(resId)
    } else {
        null
    }
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        modifier = modifier,
        contentScale = contentScale,
    )
}

/**
 * Bright, glossy collectible shield emblem for each of the 7 playful Rank Tiers.
 */
@Composable
fun RankTierBadge(
    tier: RankTier,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier,
) {
    val tierIndex = RankTier.entries.indexOf(tier)
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f

            // Soft sunny aura behind emblem
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tier.accentColor.copy(alpha = 0.24f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = w * 0.54f,
                ),
                radius = w * 0.54f,
                center = Offset(cx, cy),
            )

            // Outer faceted shield
            val outerShield = Path().apply {
                moveTo(cx, h * 0.08f)
                lineTo(w * 0.84f, h * 0.25f)
                lineTo(w * 0.78f, h * 0.68f)
                lineTo(cx, h * 0.92f)
                lineTo(w * 0.22f, h * 0.68f)
                lineTo(w * 0.16f, h * 0.25f)
                close()
            }

            drawPath(
                path = outerShield,
                brush = Brush.linearGradient(
                    colors = listOf(
                        tier.accentColor.copy(alpha = 0.88f),
                        tier.accentColor,
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h),
                ),
            )

            // Crisp bright inner shield face
            val innerShield = Path().apply {
                moveTo(cx, h * 0.17f)
                lineTo(w * 0.74f, h * 0.30f)
                lineTo(w * 0.69f, h * 0.64f)
                lineTo(cx, h * 0.82f)
                lineTo(w * 0.31f, h * 0.64f)
                lineTo(w * 0.26f, h * 0.30f)
                close()
            }
            drawPath(
                path = innerShield,
                brush = Brush.verticalGradient(
                    colors = listOf(CrispWhite, tier.accentColor.copy(alpha = 0.13f)),
                    startY = h * 0.17f,
                    endY = h * 0.82f,
                ),
            )
            drawPath(
                path = innerShield,
                color = CrispWhite.copy(alpha = 0.9f),
                style = Stroke(width = w * 0.028f, join = StrokeJoin.Round),
            )

            // Wing chevrons for Platinum+
            if (tierIndex >= 3) {
                val chevronCount = (tierIndex - 2).coerceAtMost(3)
                for (i in 0 until chevronCount) {
                    val yOff = h * (0.20f + i * 0.09f)
                    drawLine(
                        color = tier.accentColor,
                        start = Offset(w * 0.06f, yOff),
                        end = Offset(w * 0.15f, yOff + h * 0.05f),
                        strokeWidth = w * 0.048f,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = tier.accentColor,
                        start = Offset(w * 0.94f, yOff),
                        end = Offset(w * 0.85f, yOff + h * 0.05f),
                        strokeWidth = w * 0.048f,
                        cap = StrokeCap.Round,
                    )
                }
            }

            // Crown gems for Master / Challenger
            if (tierIndex >= 5) {
                val radius = w * 0.048f
                drawCircle(SunnyGold, radius = radius, center = Offset(cx, h * 0.07f))
                if (tierIndex >= 6) {
                    val sideAngle = -PI / 3.0
                    val sx = cx + (w * 0.16f * cos(sideAngle)).toFloat()
                    val sy = h * 0.13f + (h * 0.02f * sin(sideAngle)).toFloat()
                    drawCircle(SunnyGold, radius = radius * 0.78f, center = Offset(sx, sy))
                    drawCircle(SunnyGold, radius = radius * 0.78f, center = Offset(w - sx, sy))
                }
            }
        }

        Text(
            text = tier.shortCode,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * (if (tier.shortCode.length >= 3) 0.19f else 0.24f)).sp,
            color = tier.accentColor,
        )
    }
}

@Composable
fun MathAvatarBadge(
    avatar: MathAvatar,
    accentColor: Color,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.18f),
                        CrispWhite,
                    )
                )
            )
            .border(2.dp, accentColor.copy(alpha = 0.65f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = avatar.symbol,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.44f).sp,
            color = accentColor,
        )
    }
}

@Composable
fun StatTile(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = value,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = 21.sp,
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

fun MathTopic.iconVector(): ImageVector = when (this) {
    MathTopic.ALL -> Icons.Filled.Functions
    MathTopic.HAM_SO -> Icons.AutoMirrored.Filled.ShowChart
    MathTopic.LOG_MU -> Icons.AutoMirrored.Filled.TrendingUp
    MathTopic.TICH_PHAN -> Icons.Filled.Functions
    MathTopic.LUONG_GIAC -> Icons.Filled.Waves
    MathTopic.TO_HOP -> Icons.Filled.PieChart
    MathTopic.HINH_KG -> Icons.Filled.Polyline
    MathTopic.OXYZ -> Icons.Filled.GridOn
    MathTopic.DAY_SO -> Icons.Filled.Science
}

@Composable
fun TierPreviewPill(tier: RankTier, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(CrispWhite)
            .border(1.dp, tier.accentColor.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(tier.accentColor)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = tier.displayNameVi,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = tier.accentColor,
            maxLines = 1,
        )
    }
}

fun formatDurationVi(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return if (mins > 0) "${mins}p ${secs}s" else "${secs}s"
}

/**
 * Fresh sunlit geometric math background drawn dynamically in Compose Canvas for bright hero headers.
 */
@Composable
fun SunlitMathBackdrop(
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Soft radial sunspots
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFBAE6FD).copy(alpha = 0.65f), Color.Transparent),
                center = Offset(w * 0.14f, h * 0.18f),
                radius = w * 0.55f,
            ),
            radius = w * 0.55f,
            center = Offset(w * 0.14f, h * 0.18f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accentColor.copy(alpha = 0.18f), Color.Transparent),
                center = Offset(w * 0.88f, h * 0.72f),
                radius = w * 0.48f,
            ),
            radius = w * 0.48f,
            center = Offset(w * 0.88f, h * 0.72f),
        )
        // Subtle graph grid lines
        val step = 34.dp.toPx()
        var x = 0f
        while (x <= w) {
            drawLine(
                color = Color(0xFF0284C7).copy(alpha = 0.055f),
                start = Offset(x, 0f),
                end = Offset(x, h),
                strokeWidth = 1.dp.toPx(),
            )
            x += step
        }
        var y = 0f
        while (y <= h) {
            drawLine(
                color = Color(0xFF0284C7).copy(alpha = 0.055f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.dp.toPx(),
            )
            y += step
        }
        // Flowing sine wave curve
        val wave = Path().apply {
            moveTo(0f, h * 0.78f)
            var px = 0f
            while (px <= w) {
                val py = h * 0.76f + (sin(px / w * 2.4f * PI) * h * 0.11f).toFloat()
                lineTo(px, py)
                px += 8f
            }
        }
        drawPath(
            path = wave,
            color = accentColor.copy(alpha = 0.22f),
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}
