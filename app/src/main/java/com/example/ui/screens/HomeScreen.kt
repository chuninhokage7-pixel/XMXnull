package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.ViewSidebar
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.DeviceTelemetry
import com.example.data.model.HeroSlot
import com.example.data.model.HubGameItem
import com.example.data.model.formatPlaytime
import com.example.data.model.formatRelativeTime
import com.example.ui.components.AppIconThumbnail
import com.example.ui.components.GameCoverArt
import com.example.ui.components.NexusBrandMark
import com.example.ui.components.ProfileBadgeChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.thermalAccentColor
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CardElevated
import com.example.ui.theme.CardGraphite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.VoidBlack
import java.util.Locale

@Composable
fun HomeScreen(
    heroSlots: List<HeroSlot>,
    recentGames: List<HubGameItem>,
    hubGames: List<HubGameItem>,
    totalPlaytimeMs: Long,
    telemetry: DeviceTelemetry,
    showTelemetryStrip: Boolean,
    showSidePanelButton: Boolean,
    onOpenSidePanel: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenAddApps: () -> Unit,
    onAssignHeroSlot: (Int) -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenBooster: () -> Unit,
    onLaunchGame: (HubGameItem) -> Unit,
    onOpenGameDetail: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleDnd: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    val pagerState = rememberPagerState(pageCount = { heroSlots.size.coerceAtLeast(1) })

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack),
        contentPadding = PaddingValues(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // Top Header Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NexusBrandMark(modifier = Modifier.size(30.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "NEXUS HUB",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                letterSpacing = 1.6.sp,
                                fontSize = 20.sp
                            ),
                            color = TextPrimary
                        )
                        Text(
                            text = if (totalPlaytimeMs > 0L) {
                                "Total: ${formatPlaytime(totalPlaytimeMs)}"
                            } else {
                                "${hubGames.size} en biblioteca"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Compact live battery pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(CardGraphite)
                            .border(1.dp, BorderHairline, RoundedCornerShape(999.dp))
                            .clickable(onClick = onOpenBooster)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (telemetry.isCharging) {
                                Icons.Rounded.BatteryChargingFull
                            } else {
                                Icons.Rounded.BatteryStd
                            },
                            contentDescription = "Batería",
                            tint = if (telemetry.isCharging) AccentEmerald else accent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${telemetry.batteryPercent}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary
                        )
                    }

                    IconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier.testTag("home_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Buscar juegos",
                            tint = TextPrimary
                        )
                    }

                    if (showSidePanelButton) {
                        IconButton(
                            onClick = onOpenSidePanel,
                            modifier = Modifier.testTag("home_open_panel_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ViewSidebar,
                                contentDescription = "Abrir panel lateral",
                                tint = accent
                            )
                        }
                    }
                }
            }
        }

        // Epic Games Store–Style Hero Banner Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    pageSpacing = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    val slot = heroSlots.getOrNull(page) ?: return@HorizontalPager
                    HeroBannerCard(
                        slot = slot,
                        onPrimaryAction = {
                            if (slot.boundGame != null) {
                                onLaunchGame(slot.boundGame)
                            } else {
                                onAssignHeroSlot(slot.slotIndex)
                            }
                        },
                        onSecondaryAction = {
                            if (slot.boundGame != null) {
                                onToggleFavorite(slot.boundGame.packageName)
                            } else {
                                onAssignHeroSlot(slot.slotIndex)
                            }
                        },
                        onCardClick = {
                            if (slot.boundGame != null) {
                                onOpenGameDetail(slot.boundGame.packageName)
                            } else {
                                onAssignHeroSlot(slot.slotIndex)
                            }
                        }
                    )
                }

                // Epic-style crisp horizontal progress bar indicator
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    repeat(heroSlots.size) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(if (active) accent else Color.White.copy(alpha = 0.14f))
                        )
                    }
                }
            }
        }

        // Live Device Telemetry Strip (Samsung Gaming Hub spirit)
        if (showTelemetryStrip) {
            item {
                HomeTelemetryStrip(
                    telemetry = telemetry,
                    onOpenBooster = onOpenBooster,
                    onOpenSidePanel = onOpenSidePanel,
                    onToggleDnd = onToggleDnd,
                    onToggleMute = onToggleMute,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Recent Games Horizontal Dock (Samsung Gaming Hub shelf)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "CONTINUAR JUGANDO",
                    actionLabel = "VER TODO",
                    onActionClick = onOpenLibrary,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                if (recentGames.isEmpty()) {
                    EmptyHubPromptCard(
                        onAddApps = onOpenAddApps,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(recentGames.take(8), key = { it.packageName }) { game ->
                            RecentGameDockCard(
                                game = game,
                                onLaunch = { onLaunchGame(game) },
                                onOpenDetail = { onOpenGameDetail(game.packageName) }
                            )
                        }
                    }
                }
            }
        }

        // Featured Library Vertical Poster Grid (Epic Games Store 3:4 key art cards)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "TU BIBLIOTECA",
                    actionLabel = "AÑADIR",
                    onActionClick = onOpenAddApps,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(hubGames.take(10), key = { "poster_${it.packageName}" }) { game ->
                        EpicPosterCard(
                            game = game,
                            onClick = { onOpenGameDetail(game.packageName) },
                            onLaunch = { onLaunchGame(game) },
                            modifier = Modifier.width(152.dp)
                        )
                    }
                    item(key = "add_more_poster") {
                        AddGamePosterTile(
                            onClick = onOpenAddApps,
                            modifier = Modifier.width(152.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    slot: HeroSlot,
    onPrimaryAction: () -> Unit,
    onSecondaryAction: () -> Unit,
    onCardClick: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val bound = slot.boundGame

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(258.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(CardGraphite)
            .border(1.dp, BorderHairline, RoundedCornerShape(14.dp))
            .clickable(onClick = onCardClick)
            .testTag("hero_banner_card_${slot.slotIndex}")
    ) {
        // Key art image layer
        when {
            bound != null && !bound.customCoverUri.isNullOrBlank() -> {
                AsyncImage(
                    model = bound.customCoverUri,
                    contentDescription = slot.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            bound != null && bound.coverTheme.drawableRes != null -> {
                Image(
                    painter = painterResource(id = bound.coverTheme.drawableRes),
                    contentDescription = slot.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            else -> {
                Image(
                    painter = painterResource(id = slot.fallbackArtworkRes),
                    contentDescription = slot.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }

        // Dramatic Epic-style gradient scrim for sharp legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.25f),
                        0.45f to Color.Black.copy(alpha = 0.40f),
                        1.0f to Color(0xFF0A0A0F).copy(alpha = 0.96f)
                    )
                )
        )

        // Top badges
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.Black.copy(alpha = 0.65f))
                    .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = slot.badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
            }

            if (bound != null) {
                AppIconThumbnail(
                    icon = bound.icon,
                    contentDescription = bound.title,
                    size = 36.dp,
                    cornerRadius = 9.dp
                )
            }
        }

        // Bottom content & CTAs
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomStart)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = slot.title.uppercase(),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 26.sp,
                    lineHeight = 28.sp
                ),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = slot.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onPrimaryAction,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = Color(0xFF050A10)
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("hero_primary_cta_${slot.slotIndex}")
                ) {
                    Icon(
                        imageVector = if (bound != null) Icons.Rounded.PlayArrow else Icons.Rounded.PushPin,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (bound != null) "JUGAR" else "ASIGNAR APP",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(8.dp))
                        .clickable(onClick = onSecondaryAction)
                        .testTag("hero_secondary_cta_${slot.slotIndex}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when {
                            bound?.isFavorite == true -> Icons.Rounded.Favorite
                            bound != null -> Icons.Rounded.FavoriteBorder
                            else -> Icons.Rounded.Add
                        },
                        contentDescription = if (bound != null) "Favorito" else "Asignar app",
                        tint = if (bound?.isFavorite == true) AccentCoral else TextPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeTelemetryStrip(
    telemetry: DeviceTelemetry,
    onOpenBooster: () -> Unit,
    onOpenSidePanel: () -> Unit,
    onToggleDnd: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardGraphite)
            .border(1.dp, BorderHairline, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenBooster),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InlineTelemetryMetric(
                    icon = Icons.Rounded.Memory,
                    label = "RAM",
                    value = "${(telemetry.ramUsedFraction * 100).toInt()}%",
                    color = accent
                )
                InlineTelemetryMetric(
                    icon = Icons.Rounded.Thermostat,
                    label = "TEMP",
                    value = if (telemetry.batteryTempCelsius > 0f) {
                        String.format(Locale.getDefault(), "%.0f°C", telemetry.batteryTempCelsius)
                    } else "OK",
                    color = thermalAccentColor(telemetry.batteryTempCelsius)
                )
                InlineTelemetryMetric(
                    icon = Icons.Rounded.Speed,
                    label = "HZ",
                    value = "${telemetry.refreshRateHz}",
                    color = AccentEmerald
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onToggleDnd) {
                    Icon(
                        imageVector = Icons.Rounded.DoNotDisturbOn,
                        contentDescription = "No molestar",
                        tint = if (telemetry.isDndEnabled) AccentCoral else TextTertiary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onToggleMute) {
                    Icon(
                        imageVector = if (telemetry.isMediaMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                        contentDescription = "Silenciar audio",
                        tint = if (telemetry.isMediaMuted) AccentAmber else TextTertiary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onOpenSidePanel) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = "Panel rápido",
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun InlineTelemetryMetric(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = color,
            modifier = Modifier.size(16.dp)
        )
        Column {
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = TextTertiary
            )
        }
    }
}

@Composable
private fun RecentGameDockCard(
    game: HubGameItem,
    onLaunch: () -> Unit,
    onOpenDetail: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    Column(
        modifier = Modifier
            .width(126.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(CardGraphite)
            .border(1.dp, BorderHairline, RoundedCornerShape(12.dp))
            .clickable(onClick = onOpenDetail)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            AppIconThumbnail(
                icon = game.icon,
                contentDescription = game.title,
                size = 48.dp,
                cornerRadius = 12.dp
            )
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.2f))
                    .clickable(onClick = onLaunch),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Jugar ${game.title}",
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = game.title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (game.lastPlayedAtMs > 0L) {
                    formatRelativeTime(game.lastPlayedAtMs)
                } else {
                    game.profile.label
                },
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EpicPosterCard(
    game: HubGameItem,
    onClick: () -> Unit,
    onLaunch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag("poster_card_${game.packageName}"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, BorderHairline, RoundedCornerShape(10.dp))
        ) {
            GameCoverArt(
                game = game,
                modifier = Modifier.fillMaxSize(),
                showOverlayIconWhenThemed = true
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.55f to Color.Transparent,
                            1.0f to Color.Black.copy(alpha = 0.85f)
                        )
                    )
            )

            ProfileBadgeChip(
                profile = game.profile,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (game.totalPlaytimeMs > 0L) formatPlaytime(game.totalPlaytimeMs) else game.category.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(accent)
                        .clickable(onClick = onLaunch),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Jugar ${game.title}",
                        tint = Color(0xFF050A10),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = game.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (game.isFavorite) "Favorito · ${game.category.label}" else game.category.label,
                style = MaterialTheme.typography.bodySmall,
                color = if (game.isFavorite) accent else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AddGamePosterTile(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag("home_add_game_tile"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
                .clip(RoundedCornerShape(10.dp))
                .background(CardGraphite)
                .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Añadir app",
                        tint = accent,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Text(
                    text = "AÑADIR AL HUB",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent
                )
            }
        }
        Text(
            text = "Explorar apps",
            style = MaterialTheme.typography.titleSmall,
            color = TextSecondary
        )
    }
}

@Composable
private fun EmptyHubPromptCard(
    onAddApps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardGraphite)
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .clickable(onClick = onAddApps)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(CardElevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.DashboardCustomize,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Personaliza tu Gaming Hub",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Text(
                text = "Selecciona tus juegos o apps instaladas para añadirlos al lanzador.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = "Añadir",
            tint = accent,
            modifier = Modifier.size(24.dp)
        )
    }
}
