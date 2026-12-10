/**
 * MUZY AURA v2.0.0 — Redesigned Explore Screen
 * Designed by Suhail Butt | Licensed under GPL-3.0
 */

package com.metrolist.music.ui.aura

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
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.metrolist.innertube.models.AlbumItem
import com.metrolist.innertube.models.PlaylistItem
import com.metrolist.innertube.models.SongItem
import com.metrolist.innertube.models.WatchEndpoint
import com.metrolist.music.LocalNavController
import com.metrolist.music.LocalPlayerConnection
import com.metrolist.music.R
import com.metrolist.music.models.toMediaMetadata
import com.metrolist.music.playback.queues.YouTubeQueue
import com.metrolist.music.utils.SearchRoutes
import com.metrolist.music.viewmodels.HomeViewModel

data class AuraMoodTile(
    val title: String,
    val query: String,
    val colorStart: Long,
    val colorEnd: Long,
)

val AuraMoodCollections = listOf(
    AuraMoodTile("Late Night", "late night chill R&B ambient", 0xFF281B4D, 0xFF121024),
    AuraMoodTile("Romance", "romantic acoustic love songs", 0xFF4C1D35, 0xFF1F0D18),
    AuraMoodTile("Heartbreak", "sad emotional ballads", 0xFF1E293B, 0xFF0F172A),
    AuraMoodTile("Focus", "deep focus lo-fi instrumental", 0xFF0F353A, 0xFF081B1F),
    AuraMoodTile("Energy", "upbeat electronic dance hits", 0xFF422006, 0xFF1E1004),
    AuraMoodTile("Relax", "acoustic calm relaxing songs", 0xFF13382C, 0xFF091D16),
    AuraMoodTile("Travel", "road trip driving playlist", 0xFF172554, 0xFF0B1330),
    AuraMoodTile("Workout", "high energy gym workout mix", 0xFF450A0A, 0xFF1F0606),
    AuraMoodTile("Sleep", "ambient sleep meditation soundscapes", 0xFF1E1B4B, 0xFF0B0A1F),
    AuraMoodTile("Nostalgia", "classic retro golden hits", 0xFF3F2305, 0xFF1C1003),
)

private val AuraRegionalLanguages = listOf(
    "Hindi" to "Hindi top songs",
    "Punjabi" to "Punjabi hit songs",
    "Urdu" to "Urdu ghazals & songs",
    "Bollywood" to "Bollywood latest hits",
    "English" to "English pop & hits",
    "Regional" to "Regional indie music",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuraExploreScreen(
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val aura = LocalAuraTokens.current
    val navController = LocalNavController.current
    val playerConnection = LocalPlayerConnection.current
    val explorePage by viewModel.explorePage.collectAsStateWithLifecycle()
    val homePage by viewModel.homePage.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadHomeData()
    }

    val topBarInsets = WindowInsets.systemBars.asPaddingValues()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(aura.background),
        contentPadding = PaddingValues(
            top = topBarInsets.calculateTopPadding() + 12.dp,
            bottom = topBarInsets.calculateBottomPadding() + 152.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(AuraSpacing.lg),
    ) {
        item(key = "explore_header") {
            Column(
                modifier = Modifier.padding(horizontal = AuraSpacing.md),
                verticalArrangement = Arrangement.spacedBy(AuraSpacing.sm),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Explore",
                        style = MaterialTheme.typography.displaySmall,
                        color = aura.textPrimary,
                    )
                    AuraIconButton(
                        iconRes = R.drawable.graphic_eq,
                        contentDescription = "Recognize Music",
                        onClick = { navController.navigate("recognition") },
                    )
                }

                // Global search shortcut pill
                Surface(
                    onClick = { navController.navigate("search_input") },
                    shape = RoundedCornerShape(AuraRadius.pill),
                    color = aura.surfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.search),
                            contentDescription = null,
                            tint = aura.primary,
                            modifier = Modifier.height(20.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Search songs, artists, albums, lyrics…",
                            style = MaterialTheme.typography.bodyLarge,
                            color = aura.textSecondary,
                        )
                    }
                }
            }
        }

        // Quick Action Destinations (Charts, New Releases, Mood & Genres)
        item(key = "explore_quick_routes") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AuraSpacing.md),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AuraCard(
                    onClick = { navController.navigate("charts_screen") },
                    modifier = Modifier.weight(1f),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(painterResource(R.drawable.trending_up), null, tint = aura.accent)
                        Spacer(Modifier.height(6.dp))
                        Text("Charts", style = MaterialTheme.typography.titleSmall, color = aura.textPrimary)
                    }
                }
                AuraCard(
                    onClick = { navController.navigate("new_release") },
                    modifier = Modifier.weight(1f),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(painterResource(R.drawable.album), null, tint = aura.primary)
                        Spacer(Modifier.height(6.dp))
                        Text("New Releases", style = MaterialTheme.typography.titleSmall, color = aura.textPrimary)
                    }
                }
                AuraCard(
                    onClick = { navController.navigate("mood_and_genres") },
                    modifier = Modifier.weight(1f),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(painterResource(R.drawable.explore_outlined), null, tint = aura.secondary)
                        Spacer(Modifier.height(6.dp))
                        Text("Genres", style = MaterialTheme.typography.titleSmall, color = aura.textPrimary)
                    }
                }
            }
        }

        // Languages & Regional
        item(key = "explore_languages") {
            Column(
                modifier = Modifier.padding(horizontal = AuraSpacing.md),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Languages & Culture", style = MaterialTheme.typography.titleMedium, color = aura.textPrimary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AuraRegionalLanguages.forEach { (label, query) ->
                        FilterChip(
                            selected = false,
                            onClick = { navController.navigate(SearchRoutes.resultRoute(query)) },
                            label = { Text(label) },
                        )
                    }
                }
            }
        }

        // 10 Visual Mood Collections
        item(key = "explore_moods") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Made for Your Mood",
                    style = MaterialTheme.typography.titleMedium,
                    color = aura.textPrimary,
                    modifier = Modifier.padding(horizontal = AuraSpacing.md),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = AuraSpacing.md),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(AuraMoodCollections) { mood ->
                        Box(
                            modifier = Modifier
                                .width(154.dp)
                                .height(92.dp)
                                .clip(RoundedCornerShape(AuraRadius.lg))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(mood.colorStart.toInt()), Color(mood.colorEnd.toInt())),
                                    ),
                                )
                                .clickable {
                                    navController.navigate(SearchRoutes.resultRoute(mood.query))
                                }
                                .padding(14.dp),
                            contentAlignment = Alignment.BottomStart,
                        ) {
                            Text(
                                text = mood.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        // Real New Release Albums from ExplorePage
        val albums = explorePage?.newReleaseAlbums.orEmpty()
        if (albums.isNotEmpty()) {
            item(key = "explore_new_releases") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Fresh Releases",
                        style = MaterialTheme.typography.titleMedium,
                        color = aura.textPrimary,
                        modifier = Modifier.padding(horizontal = AuraSpacing.md),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = AuraSpacing.md),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(albums, key = { it.id }) { album ->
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

        // Real Mood & Genres from YouTube Music ExplorePage
        val ytMoods = explorePage?.moodAndGenres.orEmpty()
        if (ytMoods.isNotEmpty()) {
            item(key = "explore_yt_moods") {
                Column(
                    modifier = Modifier.padding(horizontal = AuraSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("Browse Moods & Genres", style = MaterialTheme.typography.titleMedium, color = aura.textPrimary)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ytMoods.take(18).forEach { mg ->
                            Surface(
                                onClick = { navController.navigate("browse/${mg.endpoint.browseId}") },
                                shape = RoundedCornerShape(AuraRadius.md),
                                color = aura.surfaceElevated,
                            ) {
                                Text(
                                    text = mg.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = aura.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Real HomePage Recommendations
        val sections = homePage?.sections.orEmpty()
        if (sections.isNotEmpty()) {
            val firstRecs = sections.firstOrNull()?.items.orEmpty()
            if (firstRecs.isNotEmpty()) {
                item(key = "explore_trending_recs") {
                    Column(
                        modifier = Modifier.padding(horizontal = AuraSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = sections.firstOrNull()?.title ?: "Discover",
                            style = MaterialTheme.typography.titleMedium,
                            color = aura.textPrimary,
                        )
                        firstRecs.take(8).forEach { item ->
                            when (item) {
                                is SongItem -> AuraTrackRow(
                                    title = item.title,
                                    subtitle = item.artists.joinToString { it.name },
                                    thumbnailUrl = item.thumbnail,
                                    onClick = {
                                        playerConnection?.playQueue(
                                            YouTubeQueue(
                                                item.endpoint ?: WatchEndpoint(videoId = item.id),
                                                item.toMediaMetadata(),
                                            ),
                                        )
                                    },
                                )
                                is AlbumItem -> AuraTrackRow(
                                    title = item.title,
                                    subtitle = item.artists?.joinToString { it.name }.orEmpty(),
                                    thumbnailUrl = item.thumbnail,
                                    onClick = { navController.navigate("album/${item.id}") },
                                )
                                is PlaylistItem -> AuraTrackRow(
                                    title = item.title,
                                    subtitle = item.author?.name ?: "Playlist",
                                    thumbnailUrl = item.thumbnail,
                                    onClick = { navController.navigate("online_playlist/${item.id}") },
                                )
                                else -> Unit
                            }
                        }
                    }
                }
            }
        } else if (isLoading) {
            item(key = "explore_skeleton") {
                Column(
                    modifier = Modifier.padding(horizontal = AuraSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    repeat(4) {
                        AuraSkeleton(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp),
                        )
                    }
                }
            }
        }
    }
}
