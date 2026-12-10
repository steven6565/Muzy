/**
 * MUZY AURA v2.0.0 — Redesigned Home Experience
 * Designed by Suhail Butt | Licensed under GPL-3.0
 */

package com.metrolist.music.ui.aura

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.metrolist.innertube.models.AlbumItem
import com.metrolist.innertube.models.ArtistItem
import com.metrolist.innertube.models.PlaylistItem
import com.metrolist.innertube.models.SongItem
import com.metrolist.innertube.models.WatchEndpoint
import com.metrolist.music.LocalDatabase
import com.metrolist.music.LocalNavController
import com.metrolist.music.LocalPlayerConnection
import com.metrolist.music.R
import com.metrolist.music.constants.HiddenHomeSectionsKey
import com.metrolist.music.constants.HomeSectionOrderKey
import com.metrolist.music.db.entities.Album
import com.metrolist.music.db.entities.Artist
import com.metrolist.music.db.entities.Song
import com.metrolist.music.extensions.toMediaItem
import com.metrolist.music.models.toMediaMetadata
import com.metrolist.music.playback.queues.ListQueue
import com.metrolist.music.playback.queues.YouTubeQueue
import com.metrolist.music.utils.SearchRoutes
import com.metrolist.music.utils.rememberPreference
import com.metrolist.music.viewmodels.HomeViewModel
import java.util.Calendar

private enum class AuraHomeSectionId(val id: String, val label: String) {
    CONTINUE_LISTENING("continue_listening", "Continue listening"),
    DAILY_AURA("daily_aura", "Your daily aura"),
    RECENTLY_PLAYED("recently_played", "Recently played"),
    ON_REPEAT("on_repeat", "On repeat"),
    DISCOVER_NEW("discover_new", "Discover something new"),
    FAVORITE_ARTISTS("favorite_artists", "Your favorite artists"),
    NEW_RELEASES("new_releases", "New releases"),
    MADE_FOR_MOOD("made_for_mood", "Made for your mood"),
    FORGOTTEN_FAVORITES("forgotten_favorites", "Forgotten favorites"),
    DOWNLOADED_MUSIC("downloaded_music", "Downloaded music"),
    PERSONALIZED_MIXES("personalized_mixes", "Personalized mixes"),
    RECENTLY_ADDED("recently_added", "Recently added"),
}

private val DefaultSectionOrder = AuraHomeSectionId.entries.map { it.id }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AuraHomeScreen(
    snackbarHostState: SnackbarHostState,
    onOpenAccount: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val aura = LocalAuraTokens.current
    val navController = LocalNavController.current
    val database = LocalDatabase.current
    val playerConnection = LocalPlayerConnection.current

    val accountName by viewModel.accountName.collectAsStateWithLifecycle()
    val accountImageUrl by viewModel.accountImageUrl.collectAsStateWithLifecycle()
    val quickPicks by viewModel.quickPicks.collectAsStateWithLifecycle()
    val recentlyPlayed by viewModel.recentlyPlayed.collectAsStateWithLifecycle()
    val dailyDiscover by viewModel.dailyDiscover.collectAsStateWithLifecycle()
    val forgottenFavorites by viewModel.forgottenFavorites.collectAsStateWithLifecycle()
    val keepListening by viewModel.keepListening.collectAsStateWithLifecycle()
    val accountPlaylists by viewModel.accountPlaylists.collectAsStateWithLifecycle()
    val homePage by viewModel.homePage.collectAsStateWithLifecycle()
    val explorePage by viewModel.explorePage.collectAsStateWithLifecycle()
    val communityPlaylists by viewModel.communityPlaylists.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    val mediaMetadata = playerConnection?.mediaMetadata?.collectAsStateWithLifecycle()?.value
    val isPlaying = playerConnection?.isEffectivelyPlaying?.collectAsStateWithLifecycle()?.value == true

    val downloadedSongs by database.downloadedSongsByCreateDateAsc()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val recentAddedSongs by database.songsByCreateDateAsc()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val topArtists by database.allArtistsByPlayTime()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val mostPlayedSongs by database.songsByPlayTimeAsc()
        .collectAsStateWithLifecycle(initialValue = emptyList())

    var orderCsv by rememberPreference(HomeSectionOrderKey, DefaultSectionOrder.joinToString(","))
    var hiddenCsv by rememberPreference(HiddenHomeSectionsKey, "")
    var showCustomizeSheet by remember { mutableStateOf(false) }

    val orderedSections = remember(orderCsv) {
        val saved = orderCsv.split(",").mapNotNull { id ->
            AuraHomeSectionId.entries.find { it.id == id }
        }
        (saved + AuraHomeSectionId.entries).distinct()
    }
    val hiddenIds = remember(hiddenCsv) {
        hiddenCsv.split(",").filter { it.isNotBlank() }.toSet()
    }

    LaunchedEffect(Unit) {
        viewModel.loadHomeData()
    }

    if (showCustomizeSheet) {
        AuraBottomSheet(onDismissRequest = { showCustomizeSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = AuraSpacing.md, vertical = AuraSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Customize Home Sections", style = MaterialTheme.typography.titleLarge, color = aura.textPrimary)
                Text("Toggle visibility or reorder sections", style = MaterialTheme.typography.bodySmall, color = aura.textSecondary)
                Spacer(Modifier.height(4.dp))
                orderedSections.forEachIndexed { idx, sec ->
                    val visible = sec.id !in hiddenIds
                    AuraCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = sec.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = aura.textPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            if (idx > 0) {
                                AuraIconButton(
                                    iconRes = R.drawable.arrow_upward,
                                    contentDescription = "Move up",
                                    size = 32.dp,
                                    onClick = {
                                        val mutable = orderedSections.map { it.id }.toMutableList()
                                        val tmp = mutable[idx - 1]
                                        mutable[idx - 1] = mutable[idx]
                                        mutable[idx] = tmp
                                        orderCsv = mutable.joinToString(",")
                                    },
                                )
                                Spacer(Modifier.width(4.dp))
                            }
                            if (idx < orderedSections.lastIndex) {
                                AuraIconButton(
                                    iconRes = R.drawable.arrow_downward,
                                    contentDescription = "Move down",
                                    size = 32.dp,
                                    onClick = {
                                        val mutable = orderedSections.map { it.id }.toMutableList()
                                        val tmp = mutable[idx + 1]
                                        mutable[idx + 1] = mutable[idx]
                                        mutable[idx] = tmp
                                        orderCsv = mutable.joinToString(",")
                                    },
                                )
                                Spacer(Modifier.width(6.dp))
                            }
                            Switch(
                                checked = visible,
                                onCheckedChange = { checked ->
                                    val next = if (checked) hiddenIds - sec.id else hiddenIds + sec.id
                                    hiddenCsv = next.joinToString(",")
                                },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    val topBarInsets = WindowInsets.systemBars.asPaddingValues()

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { viewModel.refresh() },
        modifier = Modifier
            .fillMaxSize()
            .background(aura.background),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = topBarInsets.calculateTopPadding() + 10.dp,
                bottom = topBarInsets.calculateBottomPadding() + 152.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(AuraSpacing.lg),
        ) {
            // Minimal Aura Home Header
            item(key = "aura_home_header") {
                AuraHomeHeader(
                    accountName = accountName,
                    accountImageUrl = accountImageUrl,
                    onSearchClick = { navController.navigate("search_input") },
                    onCustomizeClick = { showCustomizeSheet = true },
                    onProfileClick = onOpenAccount,
                )
            }

            if (isLoading && quickPicks == null && recentlyPlayed == null && homePage == null) {
                item(key = "home_skeletons") {
                    Column(
                        modifier = Modifier.padding(horizontal = AuraSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        AuraSkeleton(modifier = Modifier.fillMaxWidth().height(164.dp), cornerRadius = AuraRadius.xl)
                        repeat(3) {
                            AuraSkeleton(modifier = Modifier.fillMaxWidth().height(64.dp))
                        }
                    }
                }
            }

            orderedSections.filter { it.id !in hiddenIds }.forEach { section ->
                when (section) {
                    AuraHomeSectionId.DAILY_AURA -> {
                        val heroSongs = quickPicks.orEmpty().ifEmpty { recentlyPlayed.orEmpty() }
                        val heroDiscover = dailyDiscover.orEmpty()
                        if (heroSongs.isNotEmpty() || heroDiscover.isNotEmpty()) {
                            item(key = section.id) {
                                DailyAuraHeroSection(
                                    seedSongs = heroSongs,
                                    onPlayDailyAura = {
                                        if (heroSongs.isNotEmpty()) {
                                            playerConnection?.playQueue(
                                                ListQueue(
                                                    title = "Your Daily Aura",
                                                    items = heroSongs.take(20).map { it.toMediaItem() },
                                                ),
                                            )
                                        }
                                    },
                                    onSongClick = { song ->
                                        playerConnection?.playQueue(
                                            YouTubeQueue(WatchEndpoint(videoId = song.id), song.toMediaMetadata()),
                                        )
                                    },
                                )
                            }
                        }
                    }

                    AuraHomeSectionId.CONTINUE_LISTENING -> {
                        val items = keepListening.orEmpty()
                        if (items.isNotEmpty()) {
                            item(key = section.id) {
                                Column(
                                    modifier = Modifier.padding(horizontal = AuraSpacing.md),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    AuraSectionTitle("Continue listening", "Pick up right where you paused")
                                    val first = items.firstOrNull()
                                    if (first is Song) {
                                        AuraCard(
                                            onClick = {
                                                playerConnection?.playQueue(
                                                    YouTubeQueue(WatchEndpoint(videoId = first.id), first.toMediaMetadata()),
                                                )
                                            },
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(
                                                        Brush.horizontalGradient(
                                                            listOf(aura.primary.copy(alpha = 0.16f), Color.Transparent),
                                                        ),
                                                    )
                                                    .padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                AsyncImage(
                                                    model = first.thumbnailUrl,
                                                    contentDescription = first.title,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .size(66.dp)
                                                        .clip(RoundedCornerShape(AuraRadius.md)),
                                                )
                                                Spacer(Modifier.width(14.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("JUMP BACK IN", style = MaterialTheme.typography.labelSmall, color = aura.accent)
                                                    Text(first.title, style = MaterialTheme.typography.titleMedium, color = aura.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(first.artists.joinToString { it.name }, style = MaterialTheme.typography.bodySmall, color = aura.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                                AuraIconButton(
                                                    iconRes = R.drawable.play,
                                                    contentDescription = "Play",
                                                    containerColor = aura.primary,
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    onClick = {
                                                        playerConnection?.playQueue(
                                                            YouTubeQueue(WatchEndpoint(videoId = first.id), first.toMediaMetadata()),
                                                        )
                                                    },
                                                )
                                            }
                                        }
                                    }
                                    items.drop(1).take(3).forEach { local ->
                                        when (local) {
                                            is Song -> AuraTrackRow(
                                                title = local.title,
                                                subtitle = local.artists.joinToString { it.name },
                                                thumbnailUrl = local.thumbnailUrl,
                                                isActive = local.id == mediaMetadata?.id,
                                                isPlaying = isPlaying && local.id == mediaMetadata?.id,
                                                onClick = {
                                                    playerConnection?.playQueue(
                                                        YouTubeQueue(WatchEndpoint(videoId = local.id), local.toMediaMetadata()),
                                                    )
                                                },
                                            )
                                            is Album -> AuraTrackRow(
                                                title = local.title,
                                                subtitle = "Album • ${local.artists.joinToString { it.name }}",
                                                thumbnailUrl = local.thumbnailUrl,
                                                onClick = { navController.navigate("album/${local.id}") },
                                            )
                                            else -> Unit
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AuraHomeSectionId.RECENTLY_PLAYED -> {
                        val recent = recentlyPlayed.orEmpty()
                        if (recent.isNotEmpty()) {
                            item(key = section.id) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    AuraSectionTitle("Recently played", modifier = Modifier.padding(horizontal = AuraSpacing.md))
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = AuraSpacing.md),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        items(recent.take(14), key = { it.id }) { song ->
                                            AuraAlbumCard(
                                                title = song.title,
                                                subtitle = song.artists.joinToString { it.name },
                                                thumbnailUrl = song.thumbnailUrl,
                                                width = 138.dp,
                                                onClick = {
                                                    playerConnection?.playQueue(
                                                        YouTubeQueue(WatchEndpoint(videoId = song.id), song.toMediaMetadata()),
                                                    )
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AuraHomeSectionId.ON_REPEAT -> {
                        val repeatList = mostPlayedSongs.takeLast(6).reversed().ifEmpty { quickPicks.orEmpty().take(5) }
                        if (repeatList.isNotEmpty()) {
                            item(key = section.id) {
                                Column(
                                    modifier = Modifier.padding(horizontal = AuraSpacing.md),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    AuraSectionTitle("On repeat", "Your most replayed tracks")
                                    repeatList.take(5).forEach { song ->
                                        AuraTrackRow(
                                            title = song.title,
                                            subtitle = song.artists.joinToString { it.name },
                                            thumbnailUrl = song.thumbnailUrl,
                                            isActive = song.id == mediaMetadata?.id,
                                            isPlaying = isPlaying && song.id == mediaMetadata?.id,
                                            onClick = {
                                                playerConnection?.playQueue(
                                                    ListQueue(title = "On Repeat", items = repeatList.map { it.toMediaItem() }, startIndex = repeatList.indexOf(song).coerceAtLeast(0)),
                                                )
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AuraHomeSectionId.DISCOVER_NEW -> {
                        val ytSections = homePage?.sections.orEmpty()
                        if (ytSections.isNotEmpty()) {
                            val items = ytSections.first().items
                            if (items.isNotEmpty()) {
                                item(key = section.id) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        AuraSectionTitle(
                                            title = ytSections.first().title.ifBlank { "Discover something new" },
                                            modifier = Modifier.padding(horizontal = AuraSpacing.md),
                                        )
                                        LazyRow(
                                            contentPadding = PaddingValues(horizontal = AuraSpacing.md),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            items(items.take(12), key = { it.id }) { item ->
                                                when (item) {
                                                    is SongItem -> AuraAlbumCard(
                                                        title = item.title,
                                                        subtitle = item.artists.joinToString { it.name },
                                                        thumbnailUrl = item.thumbnail,
                                                        onClick = {
                                                            playerConnection?.playQueue(
                                                                YouTubeQueue(item.endpoint ?: WatchEndpoint(videoId = item.id), item.toMediaMetadata()),
                                                            )
                                                        },
                                                    )
                                                    is AlbumItem -> AuraAlbumCard(
                                                        title = item.title,
                                                        subtitle = item.artists?.joinToString { it.name }.orEmpty(),
                                                        thumbnailUrl = item.thumbnail,
                                                        onClick = { navController.navigate("album/${item.id}") },
                                                    )
                                                    is PlaylistItem -> AuraAlbumCard(
                                                        title = item.title,
                                                        subtitle = item.author?.name ?: "Playlist",
                                                        thumbnailUrl = item.thumbnail,
                                                        onClick = { navController.navigate("online_playlist/${item.id}") },
                                                    )
                                                    is ArtistItem -> AuraArtistCard(
                                                        name = item.title,
                                                        subtitle = "Artist",
                                                        thumbnailUrl = item.thumbnail,
                                                        onClick = { navController.navigate("artist/${item.id}") },
                                                    )
                                                    else -> Unit
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AuraHomeSectionId.FAVORITE_ARTISTS -> {
                        val artists = topArtists.takeLast(12).reversed()
                        if (artists.isNotEmpty()) {
                            item(key = section.id) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    AuraSectionTitle("Your favorite artists", modifier = Modifier.padding(horizontal = AuraSpacing.md))
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = AuraSpacing.md),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        items(artists, key = { it.id }) { artist: Artist ->
                                            AuraArtistCard(
                                                name = artist.title,
                                                subtitle = null,
                                                thumbnailUrl = artist.thumbnailUrl,
                                                onClick = { navController.navigate("artist/${artist.id}") },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AuraHomeSectionId.NEW_RELEASES -> {
                        val releases = explorePage?.newReleaseAlbums.orEmpty()
                        if (releases.isNotEmpty()) {
                            item(key = section.id) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    AuraSectionTitle("New releases", modifier = Modifier.padding(horizontal = AuraSpacing.md))
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = AuraSpacing.md),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        items(releases.take(12), key = { it.id }) { album ->
                                            AuraAlbumCard(
                                                title = album.title,
                                                subtitle = album.artists?.joinToString { it.name }.orEmpty(),
                                                thumbnailUrl = album.thumbnail,
                                                onClick = { navController.navigate("album/${album.id}") },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AuraHomeSectionId.MADE_FOR_MOOD -> {
                        item(key = section.id) {
                            Column(
                                modifier = Modifier.padding(horizontal = AuraSpacing.md),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                AuraSectionTitle("Made for your mood")
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    AuraMoodCollections.forEach { mood ->
                                        FilterChip(
                                            selected = false,
                                            onClick = { navController.navigate(SearchRoutes.resultRoute(mood.query)) },
                                            label = { Text(mood.title) },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AuraHomeSectionId.FORGOTTEN_FAVORITES -> {
                        val forgotten = forgottenFavorites.orEmpty()
                        if (forgotten.isNotEmpty()) {
                            item(key = section.id) {
                                Column(
                                    modifier = Modifier.padding(horizontal = AuraSpacing.md),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    AuraSectionTitle("Forgotten favorites", "Rediscover tracks you loved")
                                    forgotten.take(5).forEach { song ->
                                        AuraTrackRow(
                                            title = song.title,
                                            subtitle = song.artists.joinToString { it.name },
                                            thumbnailUrl = song.thumbnailUrl,
                                            onClick = {
                                                playerConnection?.playQueue(
                                                    YouTubeQueue(WatchEndpoint(videoId = song.id), song.toMediaMetadata()),
                                                )
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AuraHomeSectionId.DOWNLOADED_MUSIC -> {
                        if (downloadedSongs.isNotEmpty()) {
                            item(key = section.id) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    AuraSectionTitle("Downloaded music", "Ready offline", modifier = Modifier.padding(horizontal = AuraSpacing.md))
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = AuraSpacing.md),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        items(downloadedSongs.take(12), key = { it.id }) { song ->
                                            AuraAlbumCard(
                                                title = song.title,
                                                subtitle = song.artists.joinToString { it.name },
                                                thumbnailUrl = song.thumbnailUrl,
                                                width = 138.dp,
                                                onClick = {
                                                    playerConnection?.playQueue(
                                                        ListQueue(title = "Downloaded", items = downloadedSongs.map { it.toMediaItem() }, startIndex = downloadedSongs.indexOf(song).coerceAtLeast(0)),
                                                    )
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AuraHomeSectionId.PERSONALIZED_MIXES -> {
                        val mixes = accountPlaylists.orEmpty()
                        val community = communityPlaylists.orEmpty().map { it.playlist }
                        val allMixes = (mixes + community).distinctBy { it.id }
                        if (allMixes.isNotEmpty()) {
                            item(key = section.id) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    AuraSectionTitle("Personalized mixes", modifier = Modifier.padding(horizontal = AuraSpacing.md))
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = AuraSpacing.md),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        items(allMixes.take(10), key = { it.id }) { pl ->
                                            AuraAlbumCard(
                                                title = pl.title,
                                                subtitle = pl.author?.name ?: "Mix",
                                                thumbnailUrl = pl.thumbnail,
                                                onClick = { navController.navigate("online_playlist/${pl.id}") },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AuraHomeSectionId.RECENTLY_ADDED -> {
                        val added = recentAddedSongs.takeLast(5).reversed()
                        if (added.isNotEmpty()) {
                            item(key = section.id) {
                                Column(
                                    modifier = Modifier.padding(horizontal = AuraSpacing.md),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    AuraSectionTitle("Recently added")
                                    added.forEach { song ->
                                        AuraTrackRow(
                                            title = song.title,
                                            subtitle = song.artists.joinToString { it.name },
                                            thumbnailUrl = song.thumbnailUrl,
                                            onClick = {
                                                playerConnection?.playQueue(
                                                    YouTubeQueue(WatchEndpoint(videoId = song.id), song.toMediaMetadata()),
                                                )
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuraHomeHeader(
    accountName: String?,
    accountImageUrl: String?,
    onSearchClick: () -> Unit,
    onCustomizeClick: () -> Unit,
    onProfileClick: () -> Unit,
) {
    val aura = LocalAuraTokens.current
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Late night session"
        }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AuraSpacing.md),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            AuraWordmark()
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AuraIconButton(
                    iconRes = R.drawable.search,
                    contentDescription = "Search",
                    onClick = onSearchClick,
                )
                AuraIconButton(
                    iconRes = R.drawable.discover_tune,
                    contentDescription = "Customize Home",
                    onClick = onCustomizeClick,
                )
                Surface(
                    onClick = onProfileClick,
                    shape = CircleShape,
                    color = aura.surfaceElevated,
                    modifier = Modifier.size(AuraComponentSizes.iconButtonSize),
                ) {
                    if (!accountImageUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = accountImageUrl,
                            contentDescription = "Profile",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(R.drawable.account),
                                contentDescription = "Profile",
                                tint = aura.iconTint,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
        Text(
            text = if (!accountName.isNullOrBlank()) "$greeting, $accountName" else greeting,
            style = MaterialTheme.typography.headlineMedium,
            color = aura.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DailyAuraHeroSection(
    seedSongs: List<Song>,
    onPlayDailyAura: () -> Unit,
    onSongClick: (Song) -> Unit,
) {
    val aura = LocalAuraTokens.current
    val anim = rememberInfiniteTransition(label = "dailyAuraGlow")
    val drift = if (!aura.motion.reducedMotion) {
        anim.animateFloat(
            initialValue = 0.2f,
            targetValue = 0.8f,
            animationSpec = infiniteRepeatable(tween(4200), RepeatMode.Reverse),
            label = "drift",
        ).value
    } else {
        0.5f
    }

    AuraCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AuraSpacing.md),
        cornerRadius = AuraRadius.xl,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(aura.primary.copy(alpha = 0.30f), Color.Transparent),
                        center = Offset(size.width * drift, size.height * 0.25f),
                        radius = size.width * 0.7f,
                    ),
                    radius = size.width * 0.7f,
                    center = Offset(size.width * drift, size.height * 0.25f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(aura.accent.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * (1f - drift), size.height * 0.85f),
                        radius = size.width * 0.55f,
                    ),
                    radius = size.width * 0.55f,
                    center = Offset(size.width * (1f - drift), size.height * 0.85f),
                )
            }

            Column(
                modifier = Modifier.padding(AuraSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "YOUR DAILY AURA",
                            style = MaterialTheme.typography.labelMedium,
                            color = aura.accent,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Curated from your listening flow",
                            style = MaterialTheme.typography.titleLarge,
                            color = aura.textPrimary,
                        )
                    }
                    AuraButton(
                        text = "Listen",
                        iconRes = R.drawable.play,
                        onClick = onPlayDailyAura,
                    )
                }

                if (seedSongs.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        seedSongs.take(3).forEach { song ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(AuraRadius.md))
                                    .clickable { onSongClick(song) }
                                    .background(aura.surfaceElevated.copy(alpha = 0.6f))
                                    .padding(8.dp),
                            ) {
                                AsyncImage(
                                    model = song.thumbnailUrl,
                                    contentDescription = song.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(74.dp)
                                        .clip(RoundedCornerShape(AuraRadius.sm)),
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = song.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = aura.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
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
private fun AuraSectionTitle(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    val aura = LocalAuraTokens.current
    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = aura.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (!subtitle.isNullOrBlank()) {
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
