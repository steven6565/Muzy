/**
 * MUZY AURA v2.0.0 — Redesigned Library Experience
 * Designed by Suhail Butt | Licensed under GPL-3.0
 */

package com.metrolist.music.ui.aura

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.metrolist.music.LocalDatabase
import com.metrolist.music.LocalNavController
import com.metrolist.music.LocalPlayerConnection
import com.metrolist.music.R
import com.metrolist.music.constants.AlbumSortType
import com.metrolist.music.constants.AuraLibraryViewMode
import com.metrolist.music.constants.AuraLibraryViewModeKey
import com.metrolist.music.constants.PlaylistSortType
import com.metrolist.music.constants.SongSortType
import com.metrolist.music.db.entities.Album
import com.metrolist.music.db.entities.Artist
import com.metrolist.music.db.entities.Playlist
import com.metrolist.music.db.entities.Song
import com.metrolist.music.extensions.toMediaItem
import com.metrolist.music.playback.queues.ListQueue
import com.metrolist.music.ui.screens.library.local.LocalFilesScreen
import com.metrolist.music.utils.rememberEnumPreference

private enum class AuraLibraryTab(val label: String) {
    ALL("All"),
    LIKED("Liked"),
    PLAYLISTS("Playlists"),
    ALBUMS("Albums"),
    ARTISTS("Artists"),
    DOWNLOADED("Downloaded"),
    LOCAL_FILES("Local Files"),
    MOST_PLAYED("Most Played"),
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AuraLibraryScreen() {
    val aura = LocalAuraTokens.current
    val navController = LocalNavController.current
    val database = LocalDatabase.current
    val playerConnection = LocalPlayerConnection.current

    var selectedTab by remember { mutableStateOf(AuraLibraryTab.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var viewMode by rememberEnumPreference(AuraLibraryViewModeKey, AuraLibraryViewMode.COMFORTABLE_LIST)

    val likedSongs by database.likedSongs(SongSortType.CREATE_DATE, true)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val downloadedSongs by database.downloadedSongs(SongSortType.CREATE_DATE, true)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val playlists by database.playlists(PlaylistSortType.CREATE_DATE, true)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val albums by database.albums(AlbumSortType.CREATE_DATE, true)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val artists by database.allArtistsByPlayTime()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val mostPlayedAsc by database.songsByPlayTimeAsc()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val mostPlayed = remember(mostPlayedAsc) { mostPlayedAsc.asReversed().take(50) }

    val mediaMetadata = playerConnection?.mediaMetadata?.collectAsStateWithLifecycle()?.value
    val isPlaying = playerConnection?.isEffectivelyPlaying?.collectAsStateWithLifecycle()?.value == true

    val query = searchQuery.trim().lowercase()
    val filteredLiked = remember(likedSongs, query) {
        if (query.isEmpty()) likedSongs else likedSongs.filter {
            it.song.title.lowercase().contains(query) ||
                it.artists.any { a -> a.name.lowercase().contains(query) }
        }
    }
    val filteredDownloaded = remember(downloadedSongs, query) {
        if (query.isEmpty()) downloadedSongs else downloadedSongs.filter {
            it.song.title.lowercase().contains(query) ||
                it.artists.any { a -> a.name.lowercase().contains(query) }
        }
    }
    val filteredPlaylists = remember(playlists, query) {
        if (query.isEmpty()) playlists else playlists.filter {
            it.playlist.name.lowercase().contains(query)
        }
    }
    val filteredAlbums = remember(albums, query) {
        if (query.isEmpty()) albums else albums.filter {
            it.album.title.lowercase().contains(query) ||
                it.artists.any { a -> a.name.lowercase().contains(query) }
        }
    }
    val filteredArtists = remember(artists, query) {
        if (query.isEmpty()) artists else artists.filter {
            it.artist.name.lowercase().contains(query)
        }
    }
    val filteredMostPlayed = remember(mostPlayed, query) {
        if (query.isEmpty()) mostPlayed else mostPlayed.filter {
            it.song.title.lowercase().contains(query) ||
                it.artists.any { a -> a.name.lowercase().contains(query) }
        }
    }

    val sysPadding = WindowInsets.systemBars.asPaddingValues()

    if (selectedTab == AuraLibraryTab.LOCAL_FILES) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(aura.background)
                .padding(top = sysPadding.calculateTopPadding() + 8.dp),
        ) {
            LibraryFilterChipStrip(
                selectedTab = selectedTab,
                onSelectTab = { selectedTab = it },
            )
            Box(modifier = Modifier.weight(1f)) {
                LocalFilesScreen(
                    navController = navController,
                    filterContent = {},
                )
            }
        }
        return
    }

    val headerBlock: @Composable () -> Unit = {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AuraSpacing.sm),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AuraSpacing.md),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Your Library",
                        style = MaterialTheme.typography.displaySmall,
                        color = aura.textPrimary,
                    )
                    Text(
                        text = "${likedSongs.size} liked · ${playlists.size} playlists · ${albums.size} albums",
                        style = MaterialTheme.typography.bodySmall,
                        color = aura.textSecondary,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AuraIconButton(
                        iconRes = R.drawable.history,
                        contentDescription = "Listening History",
                        onClick = { navController.navigate("history") },
                    )
                    AuraIconButton(
                        iconRes = if (viewMode == AuraLibraryViewMode.ARTWORK_GRID) R.drawable.list else R.drawable.grid_view,
                        contentDescription = "Cycle View Mode (${viewMode.label})",
                        onClick = {
                            val entries = AuraLibraryViewMode.entries
                            viewMode = entries[(entries.indexOf(viewMode) + 1) % entries.size]
                        },
                    )
                }
            }

            AuraSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                onSearch = { searchQuery = it },
                placeholder = "Filter songs, playlists, albums...",
                modifier = Modifier.padding(horizontal = AuraSpacing.md),
            )

            LibraryFilterChipStrip(
                selectedTab = selectedTab,
                onSelectTab = { selectedTab = it },
            )

            // View mode indicator pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AuraSpacing.md),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "View: ${viewMode.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = aura.textSecondary,
                )
                Text(
                    text = "Stats →",
                    style = MaterialTheme.typography.labelLarge,
                    color = aura.primary,
                    modifier = Modifier.clickable { navController.navigate("stats") },
                )
            }
        }
    }

    if (viewMode == AuraLibraryViewMode.ARTWORK_GRID) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(148.dp),
            modifier = Modifier
                .fillMaxSize()
                .background(aura.background),
            contentPadding = PaddingValues(
                start = AuraSpacing.md,
                end = AuraSpacing.md,
                top = sysPadding.calculateTopPadding() + 12.dp,
                bottom = sysPadding.calculateBottomPadding() + 152.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "grid_header") {
                Box(modifier = Modifier.padding(bottom = 4.dp)) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Your Library", style = MaterialTheme.typography.displaySmall, color = aura.textPrimary)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AuraIconButton(
                                    iconRes = R.drawable.history,
                                    contentDescription = "History",
                                    onClick = { navController.navigate("history") },
                                )
                                AuraIconButton(
                                    iconRes = R.drawable.list,
                                    contentDescription = "Cycle View",
                                    onClick = {
                                        val entries = AuraLibraryViewMode.entries
                                        viewMode = entries[(entries.indexOf(viewMode) + 1) % entries.size]
                                    },
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        AuraSearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            onSearch = { searchQuery = it },
                            placeholder = "Filter library...",
                        )
                        Spacer(Modifier.height(8.dp))
                        LibraryFilterChipStrip(
                            selectedTab = selectedTab,
                            onSelectTab = { selectedTab = it },
                            contentPadding = PaddingValues(0.dp),
                        )
                    }
                }
            }

            if (selectedTab == AuraLibraryTab.ALL || selectedTab == AuraLibraryTab.PLAYLISTS) {
                items(filteredPlaylists, key = { "g_pl_${it.id}" }) { pl ->
                    AuraGridTile(
                        title = pl.playlist.name,
                        subtitle = "${pl.songCount} tracks",
                        thumbnailUrl = pl.thumbnails.firstOrNull(),
                        onClick = { navController.navigate("local_playlist/${pl.id}") },
                    )
                }
            }
            if (selectedTab == AuraLibraryTab.ALL || selectedTab == AuraLibraryTab.ALBUMS) {
                items(filteredAlbums, key = { "g_al_${it.id}" }) { album ->
                    AuraGridTile(
                        title = album.album.title,
                        subtitle = album.artists.joinToString { it.name }.ifBlank { "Album" },
                        thumbnailUrl = album.album.thumbnailUrl,
                        onClick = { navController.navigate("album/${album.id}") },
                    )
                }
            }
            if (selectedTab == AuraLibraryTab.ARTISTS) {
                items(filteredArtists, key = { "g_ar_${it.id}" }) { artist ->
                    AuraGridTile(
                        title = artist.artist.name,
                        subtitle = "${artist.songCount} songs",
                        thumbnailUrl = artist.artist.thumbnailUrl,
                        isCircle = true,
                        onClick = { navController.navigate("artist/${artist.id}") },
                    )
                }
            }
            val gridSongs = when (selectedTab) {
                AuraLibraryTab.LIKED -> filteredLiked
                AuraLibraryTab.DOWNLOADED -> filteredDownloaded
                AuraLibraryTab.MOST_PLAYED -> filteredMostPlayed
                AuraLibraryTab.ALL -> filteredLiked.take(12)
                else -> emptyList()
            }
            items(gridSongs, key = { "g_sg_${it.id}" }) { song ->
                AuraGridTile(
                    title = song.song.title,
                    subtitle = song.artists.joinToString { it.name },
                    thumbnailUrl = song.song.thumbnailUrl,
                    onClick = {
                        playerConnection?.playQueue(
                            ListQueue(
                                title = selectedTab.label,
                                items = gridSongs.map { it.toMediaItem() },
                                startIndex = gridSongs.indexOf(song).coerceAtLeast(0),
                            ),
                        )
                    },
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(aura.background),
        contentPadding = PaddingValues(
            top = sysPadding.calculateTopPadding() + 12.dp,
            bottom = sysPadding.calculateBottomPadding() + 152.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(AuraSpacing.md),
    ) {
        item(key = "library_header") {
            headerBlock()
        }

        if (selectedTab == AuraLibraryTab.ALL) {
            item(key = "quick_collections") {
                QuickCollectionsGrid(
                    likedCount = likedSongs.size,
                    downloadedCount = downloadedSongs.size,
                    onLiked = { navController.navigate("auto_playlist/liked") },
                    onDownloaded = { navController.navigate("auto_playlist/downloaded") },
                    onHistory = { navController.navigate("history") },
                    onStats = { navController.navigate("stats") },
                )
            }
        }

        if ((selectedTab == AuraLibraryTab.ALL || selectedTab == AuraLibraryTab.PLAYLISTS) &&
            filteredPlaylists.isNotEmpty()
        ) {
            item(key = "pl_header") {
                SectionLabel("Playlists", "${filteredPlaylists.size} saved")
            }
            if (viewMode == AuraLibraryViewMode.COLLECTION_VIEW) {
                item(key = "pl_row") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = AuraSpacing.md),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(filteredPlaylists, key = { it.id }) { pl ->
                            AuraAlbumCard(
                                title = pl.playlist.name,
                                subtitle = "${pl.songCount} songs",
                                thumbnailUrl = pl.thumbnails.firstOrNull(),
                                onClick = { navController.navigate("local_playlist/${pl.id}") },
                            )
                        }
                    }
                }
            } else {
                items(filteredPlaylists, key = { "pl_${it.id}" }) { pl ->
                    LibraryItemRow(
                        title = pl.playlist.name,
                        subtitle = "${pl.songCount} tracks",
                        thumbnailUrl = pl.thumbnails.firstOrNull(),
                        compact = viewMode == AuraLibraryViewMode.COMPACT_LIST,
                        onClick = { navController.navigate("local_playlist/${pl.id}") },
                    )
                }
            }
        }

        if ((selectedTab == AuraLibraryTab.ALL || selectedTab == AuraLibraryTab.ALBUMS) &&
            filteredAlbums.isNotEmpty()
        ) {
            item(key = "al_header") {
                SectionLabel("Albums", "${filteredAlbums.size} in library")
            }
            if (viewMode == AuraLibraryViewMode.COLLECTION_VIEW) {
                item(key = "al_row") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = AuraSpacing.md),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(filteredAlbums, key = { it.id }) { al ->
                            AuraAlbumCard(
                                title = al.album.title,
                                subtitle = al.artists.joinToString { it.name }.ifBlank { "Album" },
                                thumbnailUrl = al.album.thumbnailUrl,
                                onClick = { navController.navigate("album/${al.id}") },
                            )
                        }
                    }
                }
            } else {
                items(filteredAlbums, key = { "al_${it.id}" }) { al ->
                    LibraryItemRow(
                        title = al.album.title,
                        subtitle = al.artists.joinToString { it.name }.ifBlank { "Album" },
                        thumbnailUrl = al.album.thumbnailUrl,
                        compact = viewMode == AuraLibraryViewMode.COMPACT_LIST,
                        onClick = { navController.navigate("album/${al.id}") },
                    )
                }
            }
        }

        if ((selectedTab == AuraLibraryTab.ALL || selectedTab == AuraLibraryTab.ARTISTS) &&
            filteredArtists.isNotEmpty()
        ) {
            item(key = "ar_header") {
                SectionLabel("Artists", "${filteredArtists.size} followed")
            }
            item(key = "ar_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = AuraSpacing.md),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(filteredArtists, key = { it.id }) { artist ->
                        AuraArtistCard(
                            name = artist.artist.name,
                            subtitle = "${artist.songCount} songs",
                            thumbnailUrl = artist.artist.thumbnailUrl,
                            onClick = { navController.navigate("artist/${artist.id}") },
                        )
                    }
                }
            }
        }

        val activeSongs: List<Song> = when (selectedTab) {
            AuraLibraryTab.LIKED -> filteredLiked
            AuraLibraryTab.DOWNLOADED -> filteredDownloaded
            AuraLibraryTab.MOST_PLAYED -> filteredMostPlayed
            AuraLibraryTab.ALL -> filteredLiked.take(25)
            else -> emptyList()
        }

        if (activeSongs.isNotEmpty()) {
            item(key = "songs_header") {
                val heading = when (selectedTab) {
                    AuraLibraryTab.DOWNLOADED -> "Downloaded Tracks"
                    AuraLibraryTab.MOST_PLAYED -> "Most Played"
                    else -> "Liked Songs"
                }
                SectionLabel(heading, "${activeSongs.size} songs")
            }
            itemsIndexed(activeSongs, key = { _, s -> "song_${selectedTab.name}_${s.id}" }) { idx, song ->
                val active = mediaMetadata?.id == song.id
                LibraryItemRow(
                    title = song.song.title,
                    subtitle = song.artists.joinToString { it.name }.ifBlank { "Unknown Artist" },
                    thumbnailUrl = song.song.thumbnailUrl,
                    compact = viewMode == AuraLibraryViewMode.COMPACT_LIST,
                    isActive = active,
                    isPlaying = active && isPlaying,
                    onClick = {
                        playerConnection?.playQueue(
                            ListQueue(
                                title = selectedTab.label,
                                items = activeSongs.map { it.toMediaItem() },
                                startIndex = idx,
                            ),
                        )
                    },
                )
            }
        } else if (selectedTab != AuraLibraryTab.ALL ||
            (filteredPlaylists.isEmpty() && filteredAlbums.isEmpty() && filteredArtists.isEmpty())
        ) {
            item(key = "library_empty") {
                AuraEmptyState(
                    title = "Nothing here yet",
                    subtitle = if (query.isNotEmpty()) {
                        "No items match \"$searchQuery\"."
                    } else {
                        "Save songs, albums, and playlists while exploring MUZY."
                    },
                    actionLabel = if (query.isNotEmpty()) "Clear filter" else null,
                    onAction = if (query.isNotEmpty()) ({ searchQuery = "" }) else null,
                )
            }
        }
    }
}

@Composable
private fun LibraryFilterChipStrip(
    selectedTab: AuraLibraryTab,
    onSelectTab: (AuraLibraryTab) -> Unit,
    contentPadding: PaddingValues = PaddingValues(horizontal = AuraSpacing.md),
) {
    LazyRow(
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(AuraLibraryTab.entries) { tab ->
            FilterChip(
                selected = tab == selectedTab,
                onClick = { onSelectTab(tab) },
                label = { Text(tab.label, maxLines = 1) },
            )
        }
    }
}

@Composable
private fun QuickCollectionsGrid(
    likedCount: Int,
    downloadedCount: Int,
    onLiked: () -> Unit,
    onDownloaded: () -> Unit,
    onHistory: () -> Unit,
    onStats: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AuraSpacing.md),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            QuickTile(
                title = "Liked Songs",
                subtitle = "$likedCount tracks",
                iconRes = R.drawable.favorite,
                onClick = onLiked,
                modifier = Modifier.weight(1f),
            )
            QuickTile(
                title = "Downloaded",
                subtitle = "$downloadedCount offline",
                iconRes = R.drawable.download,
                onClick = onDownloaded,
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            QuickTile(
                title = "History",
                subtitle = "Recent spins",
                iconRes = R.drawable.history,
                onClick = onHistory,
                modifier = Modifier.weight(1f),
            )
            QuickTile(
                title = "Listening Stats",
                subtitle = "Insights & wrap",
                iconRes = R.drawable.trending_up,
                onClick = onStats,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun QuickTile(
    title: String,
    subtitle: String,
    iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val aura = LocalAuraTokens.current
    AuraCard(
        onClick = onClick,
        containerColor = aura.surfaceElevated,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(AuraRadius.sm))
                    .background(
                        Brush.linearGradient(listOf(aura.primary.copy(alpha = 0.25f), aura.accent.copy(alpha = 0.16f))),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = title,
                    tint = aura.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = aura.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = aura.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(
    title: String,
    caption: String,
) {
    val aura = LocalAuraTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AuraSpacing.md),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = aura.textPrimary,
        )
        Text(
            text = caption,
            style = MaterialTheme.typography.labelMedium,
            color = aura.textSecondary,
        )
    }
}

@Composable
private fun LibraryItemRow(
    title: String,
    subtitle: String,
    thumbnailUrl: String?,
    compact: Boolean,
    isActive: Boolean = false,
    isPlaying: Boolean = false,
    onClick: () -> Unit,
) {
    val aura = LocalAuraTokens.current
    if (!compact) {
        AuraTrackRow(
            title = title,
            subtitle = subtitle,
            thumbnailUrl = thumbnailUrl,
            isActive = isActive,
            isPlaying = isPlaying,
            onClick = onClick,
            modifier = Modifier.padding(horizontal = AuraSpacing.sm),
        )
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AuraSpacing.md)
                .clip(RoundedCornerShape(AuraRadius.sm))
                .background(if (isActive) aura.primary.copy(alpha = 0.14f) else aura.surface.copy(alpha = 0.45f))
                .clickable(onClick = onClick)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = thumbnailUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(AuraRadius.xs))
                    .background(aura.surfaceElevated),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                color = if (isActive) aura.primary else aura.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = aura.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(96.dp),
            )
        }
    }
}

@Composable
private fun AuraGridTile(
    title: String,
    subtitle: String,
    thumbnailUrl: String?,
    isCircle: Boolean = false,
    onClick: () -> Unit,
) {
    val aura = LocalAuraTokens.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(AuraRadius.lg),
        color = aura.surfaceElevated.copy(alpha = 0.85f),
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            AsyncImage(
                model = thumbnailUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clip(if (isCircle) CircleShape else RoundedCornerShape(AuraRadius.md))
                    .background(aura.surface),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = aura.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = aura.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
