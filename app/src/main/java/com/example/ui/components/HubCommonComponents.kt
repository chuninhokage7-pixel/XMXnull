package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.CoverTheme
import com.example.data.model.HubGameItem
import com.example.data.model.PerformanceProfile
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CardElevated
import com.example.ui.theme.CardGraphite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun profileAccentColor(profile: PerformanceProfile): Color = when (profile) {
    PerformanceProfile.ECO -> AccentEmerald
    PerformanceProfile.BALANCED -> MaterialTheme.colorScheme.primary
    PerformanceProfile.PERFORMANCE -> AccentCoral
}

@Composable
fun thermalAccentColor(tempC: Float): Color = when {
    tempC < 34f -> AccentEmerald
    tempC < 39f -> AccentAmber
    else -> AccentCoral
}

@Composable
fun NexusBrandMark(modifier: Modifier = Modifier.size(28.dp)) {
    val primary = MaterialTheme.colorScheme.primary
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val rOuter = size.minDimension * 0.46f
        val rInner = size.minDimension * 0.23f

        val hex = Path().apply {
            for (i in 0..5) {
                val angle = Math.toRadians((60 * i - 30).toDouble())
                val x = cx + rOuter * cos(angle).toFloat()
                val y = cy + rOuter * sin(angle).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        drawPath(path = hex, color = primary.copy(alpha = 0.16f))
        drawPath(path = hex, color = primary, style = Stroke(width = size.minDimension * 0.08f))

        val diamond = Path().apply {
            moveTo(cx, cy - rInner)
            lineTo(cx + rInner, cy)
            lineTo(cx, cy + rInner)
            lineTo(cx - rInner, cy)
            close()
        }
        drawPath(path = diamond, color = TextPrimary)
    }
}

@Composable
fun AppIconThumbnail(
    icon: ImageBitmap?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    cornerRadius: Dp = 10.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(CardElevated)
            .border(1.dp, BorderHairline.copy(alpha = 0.6f), RoundedCornerShape(cornerRadius)),
        contentAlignment = Alignment.Center
    ) {
        if (icon != null) {
            Image(
                bitmap = icon,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.SportsEsports,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(size * 0.55f)
            )
        }
    }
}

@Composable
fun GameCoverArt(
    game: HubGameItem,
    modifier: Modifier = Modifier,
    showOverlayIconWhenThemed: Boolean = false
) {
    val accent = profileAccentColor(game.profile)
    val seedHue = (game.packageName.hashCode().and(0x7FFFFFFF) % 360)
    val tintColor = when (seedHue % 4) {
        0 -> MaterialTheme.colorScheme.primary
        1 -> AccentAmber
        2 -> AccentEmerald
        else -> AccentCoral
    }

    Box(modifier = modifier.background(CardGraphite)) {
        when {
            !game.customCoverUri.isNullOrBlank() -> {
                AsyncImage(
                    model = game.customCoverUri,
                    contentDescription = "Portada de ${game.title}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            game.coverTheme.drawableRes != null -> {
                Image(
                    painter = painterResource(id = game.coverTheme.drawableRes),
                    contentDescription = "Portada de ${game.title}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            else -> {
                // Sleek procedural obsidian poster card centered on the real app icon
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    tintColor.copy(alpha = 0.30f),
                                    CardElevated,
                                    Color(0xFF0E0E13)
                                )
                            )
                        )
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(accent.copy(alpha = 0.28f), Color.Transparent),
                            center = Offset(size.width * 0.5f, size.height * 0.36f),
                            radius = size.maxDimension * 0.52f
                        )
                    )
                    // Subtle diagonal editorial grid lines
                    drawLine(
                        color = Color.White.copy(alpha = 0.05f),
                        start = Offset(0f, size.height * 0.72f),
                        end = Offset(size.width, size.height * 0.52f),
                        strokeWidth = 2f
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.04f),
                        start = Offset(0f, size.height * 0.80f),
                        end = Offset(size.width, size.height * 0.60f),
                        strokeWidth = 1.5f
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 26.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AppIconThumbnail(
                        icon = game.icon,
                        contentDescription = game.title,
                        size = 64.dp,
                        cornerRadius = 16.dp
                    )
                }
            }
        }

        if (showOverlayIconWhenThemed && (game.coverTheme != CoverTheme.NONE || !game.customCoverUri.isNullOrBlank())) {
            AppIconThumbnail(
                icon = game.icon,
                contentDescription = game.title,
                size = 30.dp,
                cornerRadius = 7.dp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            )
        }
    }
}

@Composable
fun ProfileBadgeChip(
    profile: PerformanceProfile,
    modifier: Modifier = Modifier
) {
    val color = profileAccentColor(profile)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = profile.shortLabel,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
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
fun TelemetryRingGauge(
    progress: Float,
    label: String,
    valueText: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    sublabel: String? = null,
    size: Dp = 92.dp
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(size),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = size.toPx() * 0.11f
                val inset = strokeWidth / 2f
                val arcSize = Size(this.size.width - strokeWidth, this.size.height - strokeWidth)
                val startAngle = 135f
                val sweepTotal = 270f

                drawArc(
                    color = Color.White.copy(alpha = 0.08f),
                    startAngle = startAngle,
                    sweepAngle = sweepTotal,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                drawArc(
                    color = accentColor,
                    startAngle = startAngle,
                    sweepAngle = sweepTotal * progress.coerceIn(0f, 1f),
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary,
                    maxLines = 1
                )
                if (sublabel != null) {
                    Text(
                        text = sublabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        maxLines = 1
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            maxLines = 1
        )
    }
}
