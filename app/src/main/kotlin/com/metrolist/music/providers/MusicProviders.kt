/**
 * MUZY Project (C) 2026 Suhail Butt
 * Based on Meld / Metrolist | Licensed under GPL-3.0
 */

package com.metrolist.music.providers

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.metrolist.innertube.YouTube
import com.metrolist.music.constants.InnerTubeCookieKey
import com.metrolist.music.constants.SpotifyAccessTokenKey
import com.metrolist.music.utils.dataStore
import com.metrolist.music.utils.get
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

enum class ProviderCapability {
    SEARCH,
    TRACK_INFO,
    ALBUMS,
    ARTISTS,
    PLAYLISTS,
    ARTWORK,
    AUTHENTICATION,
    NATIVE_PLAYBACK,
    OFFLINE_DOWNLOAD,
    OPEN_CATALOG,
}

enum class ProviderHealth {
    HEALTHY,
    DEGRADED,
    UNCONFIGURED,
    UNAVAILABLE,
}

data class MusicProviderDescriptor(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val health: ProviderHealth,
    val statusDetail: String,
    val capabilities: Set<ProviderCapability>,
    val supportsNativePlayback: Boolean,
    val supportsDownloads: Boolean,
    val externalUrl: String? = null,
)

interface MusicSourceProvider {
    val id: String
    val displayName: String
    fun describe(context: Context): MusicProviderDescriptor
    suspend fun checkHealth(context: Context): ProviderHealth
}

@Serializable
data class JamendoTrack(
    val id: String,
    val name: String,
    val artist_name: String = "",
    val album_name: String = "",
    val duration: Int = 0,
    val audio: String = "",
    val audiodownload: String = "",
    val audiodownload_allowed: Boolean = false,
    val image: String = "",
    val license_ccurl: String = "",
)

@Serializable
private data class JamendoTracksResponse(
    val results: List<JamendoTrack> = emptyList(),
)

/**
 * Open-licensed Creative Commons catalog integration via Jamendo public API v3.
 * Requires a developer/user Jamendo client_id; remains unconfigured without inventing endpoints.
 */
object JamendoOpenCatalogClient {
    private const val BASE_URL = "https://api.jamendo.com/v3.0/tracks/"
    private val client = HttpClient()
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    suspend fun searchTracks(
        clientId: String,
        query: String,
        limit: Int = 20,
    ): Result<List<JamendoTrack>> = withContext(Dispatchers.IO) {
        runCatching {
            require(clientId.isNotBlank()) { "Jamendo client_id is not configured" }
            val body = client.get(BASE_URL) {
                parameter("client_id", clientId.trim())
                parameter("format", "json")
                parameter("limit", limit.coerceIn(1, 50))
                parameter("namesearch", query)
                parameter("audioformat", "mp32")
            }.bodyAsText()
            json.decodeFromString<JamendoTracksResponse>(body).results
        }
    }
}

object MusicProvidersRegistry {
    const val ID_YOUTUBE_MUSIC = "youtube_music"
    const val ID_SPOTIFY = "spotify"
    const val ID_LOCAL_AUDIO = "local_audio"
    const val ID_JAMENDO = "jamendo"
    const val ID_JIOSAAVN = "jiosaavn"
    const val ID_GAANA = "gaana"

    fun getAllDescriptors(
        context: Context,
        jamendoClientId: String = "",
    ): List<MusicProviderDescriptor> {
        val hasYtCookie = context.dataStore.get(InnerTubeCookieKey, "").isNotBlank()
        val hasSpotifyToken = context.dataStore.get(SpotifyAccessTokenKey, "").isNotBlank()
        val audioPerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        val hasLocalPerm =
            ContextCompat.checkSelfPermission(context, audioPerm) == PackageManager.PERMISSION_GRANTED

        return listOf(
            MusicProviderDescriptor(
                id = ID_YOUTUBE_MUSIC,
                displayName = "YouTube & YouTube Music",
                subtitle = "Primary streaming catalog, radio, charts & sync",
                health = if (YouTube.visitorData != null || hasYtCookie) ProviderHealth.HEALTHY else ProviderHealth.DEGRADED,
                statusDetail = if (hasYtCookie) "Signed in • Native ExoPlayer active" else "Anonymous browse • Native ExoPlayer active",
                capabilities = setOf(
                    ProviderCapability.SEARCH,
                    ProviderCapability.TRACK_INFO,
                    ProviderCapability.ALBUMS,
                    ProviderCapability.ARTISTS,
                    ProviderCapability.PLAYLISTS,
                    ProviderCapability.ARTWORK,
                    ProviderCapability.AUTHENTICATION,
                    ProviderCapability.NATIVE_PLAYBACK,
                ),
                supportsNativePlayback = true,
                supportsDownloads = false,
                externalUrl = "https://music.youtube.com",
            ),
            MusicProviderDescriptor(
                id = ID_SPOTIFY,
                displayName = "Spotify",
                subtitle = "Library sync, playlists, liked songs & mapped playback",
                health = if (hasSpotifyToken) ProviderHealth.HEALTHY else ProviderHealth.UNCONFIGURED,
                statusDetail = if (hasSpotifyToken) "Connected • Authorized web session" else "Connect account in Integrations to sync library",
                capabilities = setOf(
                    ProviderCapability.SEARCH,
                    ProviderCapability.TRACK_INFO,
                    ProviderCapability.ALBUMS,
                    ProviderCapability.ARTISTS,
                    ProviderCapability.PLAYLISTS,
                    ProviderCapability.ARTWORK,
                    ProviderCapability.AUTHENTICATION,
                ),
                supportsNativePlayback = false,
                supportsDownloads = false,
                externalUrl = "https://open.spotify.com",
            ),
            MusicProviderDescriptor(
                id = ID_LOCAL_AUDIO,
                displayName = "Local Device Music",
                subtitle = "Offline MediaStore & folder playback (MP3, FLAC, WAV, AAC, OGG, M4A)",
                health = if (hasLocalPerm) ProviderHealth.HEALTHY else ProviderHealth.UNCONFIGURED,
                statusDetail = if (hasLocalPerm) "Storage permission granted • Offline ready" else "Grant audio permission to scan local music",
                capabilities = setOf(
                    ProviderCapability.SEARCH,
                    ProviderCapability.TRACK_INFO,
                    ProviderCapability.ALBUMS,
                    ProviderCapability.ARTISTS,
                    ProviderCapability.PLAYLISTS,
                    ProviderCapability.ARTWORK,
                    ProviderCapability.NATIVE_PLAYBACK,
                    ProviderCapability.OFFLINE_DOWNLOAD,
                ),
                supportsNativePlayback = true,
                supportsDownloads = true,
            ),
            MusicProviderDescriptor(
                id = ID_JAMENDO,
                displayName = "Jamendo Open Catalog",
                subtitle = "Creative Commons & openly licensed independent music",
                health = if (jamendoClientId.isNotBlank()) ProviderHealth.HEALTHY else ProviderHealth.UNCONFIGURED,
                statusDetail = if (jamendoClientId.isNotBlank()) "Client ID configured • CC streaming enabled" else "Optional Client ID required in provider settings",
                capabilities = setOf(
                    ProviderCapability.SEARCH,
                    ProviderCapability.TRACK_INFO,
                    ProviderCapability.ALBUMS,
                    ProviderCapability.ARTISTS,
                    ProviderCapability.ARTWORK,
                    ProviderCapability.NATIVE_PLAYBACK,
                    ProviderCapability.OFFLINE_DOWNLOAD,
                    ProviderCapability.OPEN_CATALOG,
                ),
                supportsNativePlayback = true,
                supportsDownloads = true,
                externalUrl = "https://www.jamendo.com",
            ),
            MusicProviderDescriptor(
                id = ID_JIOSAAVN,
                displayName = "JioSaavn / JioMusic",
                subtitle = "Official external playback & link handoff",
                health = ProviderHealth.UNAVAILABLE,
                statusDetail = "Direct audio extraction disabled; official partner API key not bundled. Opens official JioSaavn links externally.",
                capabilities = emptySet(),
                supportsNativePlayback = false,
                supportsDownloads = false,
                externalUrl = "https://www.jiosaavn.com",
            ),
            MusicProviderDescriptor(
                id = ID_GAANA,
                displayName = "Gaana",
                subtitle = "Official external playback & link handoff",
                health = ProviderHealth.UNAVAILABLE,
                statusDetail = "No public unauthenticated streaming API available. Opens official Gaana links externally.",
                capabilities = emptySet(),
                supportsNativePlayback = false,
                supportsDownloads = false,
                externalUrl = "https://gaana.com",
            ),
        )
    }
}
