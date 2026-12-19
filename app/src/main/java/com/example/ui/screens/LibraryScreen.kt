package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.ViewSidebar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.HubGameItem
import com.example.data.model.LibraryFilter
import com.example.data.model.LibrarySort
import com.example.data.model.formatPlaytime
import com.example.data.model.formatRelativeTime
import com.example.ui.components.AppIconThumbnail
import com.example.ui.components.ProfileBadgeChip
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CardGraphite
import com.example.ui.theme.PanelObsidian
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.VoidBlack

@Composable
fun LibraryScreen(
    allInstalledApps: List<HubGameItem>,
    searchQuery: String,
    filter: LibraryFilter,
    sort: LibrarySort,
    useCompactList: Boolean,
    showSidePanelButton: Boolean,
    onSearchChange: (String) -> Unit,
    onFilterChange: (LibraryFilter) -> Unit,
    onSortChange: (LibrarySort) -> Unit,
    onToggleViewMode: (Boolean) -> Unit,
    onOpenAddApps: () -> Unit,
    onOpenSidePanel: () -> Unit,
    onLaunchGame: (HubGameItem) -> Unit,
    onOpenGameDetail: (String) -> Unit,
    onRestoreHidden: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    var sortMenuExpanded by remember { mutableStateOf(false) }

    val filteredGames = remember(allInstalledApps, searchQuery, filter, sort) {
        val base = when (filter) {
            LibraryFilter.ALL -> allInstalledApps.filter { it.isAddedToHub && !it.isHidden }
            LibraryFilter.GAMES -> allInstalledApps.filter { (it.isDetectedGame || it.isAddedToHub) && !it.isHidden }
            LibraryFilter.FAVORITES -> allInstalledApps.filter { it.isFavorite && !it.isHidden }
            LibraryFilter.HIDDEN -> allInstalledApps.filter { it.isHidden }
        }
        val q = searchQuery.trim().lowercase()
        val matched = if (q.isEmpty()) base else base.filter {
            it.title.lowercase().contains(q) || it.packageName.lowercase().contains(q)
        }
        when (sort) {
            LibrarySort.RECENT -> matched.sortedWith(
                compareByDescending<HubGameItem> { it.lastPlayedAtMs }
                    .thenBy { it.title.lowercase() }
            )
            LibrarySort.NAME -> matched.sortedBy { it.title.lowercase() }
            LibrarySort.PLAYTIME -> matched.sortedWith(
                compareByDescending<HubGameItem> { it.totalPlaytimeMs }
                    .thenBy { it.title.lowercase() }
            )
            LibrarySort.INSTALLED -> matched.sortedByDescending { it.installedAtMs }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "BIBLIOTECA",
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "${filteredGames.size} título(s) · ${allInstalledApps.size} apps instaladas",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onToggleViewMode(!useCompactList) }) {
                        Icon(
                            imageVector = if (useCompactList) Icons.Rounded.GridView else Icons.AutoMirrored.Rounded.ViewList,
                            contentDescription = "Cambiar vista",
                            tint = TextPrimary
                        )
                    }
                    Box {
                        IconButton(onClick = { sortMenuExpanded = true }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Sort,
                                contentDescription = "Ordenar",
                                tint = TextPrimary
                            )
                        }
                        DropdownMenu(
                            expanded = sortMenuExpanded,
                            onDismissRequest = { sortMenuExpanded = false },
                            containerColor = PanelObsidian
                        ) {
                            LibrarySort.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = option.label,
                                            color = if (option == sort) accent else TextPrimary,
                                            fontWeight = if (option == sort) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    onClick = {
                                        onSortChange(option)
                                        sortMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    if (showSidePanelButton) {
                        IconButton(onClick = onOpenSidePanel) {
                            Icon(
                                imageVector = Icons.Rounded.ViewSidebar,
                                contentDescription = "Abrir panel lateral",
                                tint = accent
                            )
                        }
                    }
                }
            }

            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Buscar juegos o apps…", color = TextTertiary) },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = TextSecondary)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Limpiar búsqueda", tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardGraphite,
                    unfocusedContainerColor = CardGraphite,
                    focusedBorderColor = accent,
                    unfocusedBorderColor = BorderHairline,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("library_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LibraryFilter.entries.forEach { item ->
                    val selected = item == filter
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) accent.copy(alpha = 0.2f) else CardGraphite)
                            .border(
                                width = 1.dp,
                                color = if (selected) accent else BorderHairline,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { onFilterChange(item) }
                            .padding(horizontal = 16.dp)
                            .testTag("library_filter_${item.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.label.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) accent else TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (filteredGames.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = if (filter == LibraryFilter.HIDDEN) {
                                Icons.Rounded.RestoreFromTrash
                            } else {
                                Icons.Rounded.SportsEsports
                            },
                            contentDescription = null,
                            tint = TextTertiary,
                            modifier = Modifier.size(52.dp)
                        )
                        Text(
                            text = when (filter) {
                                LibraryFilter.HIDDEN -> "No tienes apps ocultas"
                                LibraryFilter.FAVORITES -> "Aún no has marcado favoritos"
                                else -> "Tu biblioteca está lista para personalizar"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Explora las apps instaladas en tu dispositivo para añadir tus juegos favoritos.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        if (filter == LibraryFilter.HIDDEN) {
                            Button(
                                onClick = onRestoreHidden,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("RESTAURAR TODAS", style = MaterialTheme.typography.labelLarge)
                            }
                        } else {
                            Button(
                                onClick = onOpenAddApps,
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accent,
                                    contentColor = Color(0xFF050A10)
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("library_empty_add_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("AÑADIR APPS", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            } else if (useCompactList) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 104.dp, top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredGames, key = { "list_${it.packageName}" }) { game ->
                        LibraryListRow(
                            game = game,
                            onOpenDetail = { onOpenGameDetail(game.packageName) },
                            onLaunch = { onLaunchGame(game) }
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 148.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 104.dp, top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(filteredGames, key = { "grid_${it.packageName}" }) { game ->
                        EpicPosterCard(
                            game = game,
                            onClick = { onOpenGameDetail(game.packageName) },
                            onLaunch = { onLaunchGame(game) }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onOpenAddApps,
            containerColor = accent,
            contentColor = Color(0xFF050A10),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 20.dp)
                .testTag("library_add_fab")
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Añadir apps al Hub"
            )
        }
    }
}

@Composable
private fun LibraryListRow(
    game: HubGameItem,
    onOpenDetail: () -> Unit,
    onLaunch: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardGraphite)
            .border(1.dp, BorderHairline, RoundedCornerShape(12.dp))
            .clickable(onClick = onOpenDetail)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIconThumbnail(
            icon = game.icon,
            contentDescription = game.title,
            size = 48.dp,
            cornerRadius = 11.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = game.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (game.isFavorite) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = "Favorito",
                        tint = AccentCoral,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProfileBadgeChip(profile = game.profile)
                Text(
                    text = if (game.totalPlaytimeMs > 0L) {
                        "${formatPlaytime(game.totalPlaytimeMs)} · ${formatRelativeTime(game.lastPlayedAtMs)}"
                    } else {
                        "${game.category.label} · v${game.versionName}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onLaunch),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Jugar ${game.title}",
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
