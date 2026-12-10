/**
 * MUZY Project (C) 2026 Suhail Butt
 * Based on Meld / Metrolist | Licensed under GPL-3.0
 */

package com.metrolist.music.utils

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.FileProvider
import com.metrolist.music.BuildConfig
import com.metrolist.music.constants.UpdateChannel
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

data class ReleaseInfo(
    val tagName: String,
    val versionName: String,
    val description: String,
    val releaseDate: String,
    val assets: List<ReleaseAsset>,
    val isPrerelease: Boolean = false,
    val sha256ByAsset: Map<String, String> = emptyMap(),
)

data class ReleaseAsset(
    val name: String,
    val downloadUrl: String,
    val size: Long,
    val architecture: String,
    val variant: String,
)

object Updater {
    private val client = HttpClient()
    var lastCheckTime = -1L
        private set

    private var cachedReleaseInfo: ReleaseInfo? = null
    private var cachedAllReleases: List<ReleaseInfo> = emptyList()

    private const val CHECK_INTERVAL_MILLIS = 2 * 60 * 60 * 1000L // 2 hours
    private const val GITHUB_API_BASE = "https://api.github.com/repos/steven6565/Muzy"

    fun compareVersions(v1: String, v2: String): Int {
        val clean1 = v1.removePrefix("v").substringBefore("-").substringBefore("+")
        val clean2 = v2.removePrefix("v").substringBefore("-").substringBefore("+")
        val v1Parts = clean1.split(".").map { it.toIntOrNull() ?: 0 }
        val v2Parts = clean2.split(".").map { it.toIntOrNull() ?: 0 }
        val maxLength = maxOf(v1Parts.size, v2Parts.size)

        for (i in 0 until maxLength) {
            val part1 = v1Parts.getOrNull(i) ?: 0
            val part2 = v2Parts.getOrNull(i) ?: 0
            when {
                part1 > part2 -> return 1
                part1 < part2 -> return -1
            }
        }
        return 0
    }

    fun isUpdateAvailable(currentVersion: String, latestVersion: String): Boolean =
        compareVersions(latestVersion, currentVersion) > 0

    private fun getCurrentAppVariant(): Pair<String, String> {
        val architecture = BuildConfig.ARCHITECTURE
        val variant = if (BuildConfig.CAST_AVAILABLE) "gms" else "foss"
        return architecture to variant
    }

    private fun parseAssets(assetsArray: JSONArray): Pair<List<ReleaseAsset>, String?> {
        val assets = mutableListOf<ReleaseAsset>()
        var checksumsUrl: String? = null

        for (i in 0 until assetsArray.length()) {
            val asset = assetsArray.getJSONObject(i)
            val name = asset.getString("name")
            val downloadUrl = asset.getString("browser_download_url")

            if (name.equals("SHA256SUMS.txt", ignoreCase = true)) {
                checksumsUrl = downloadUrl
                continue
            }

            if (!name.endsWith(".apk")) continue
            val size = asset.getLong("size")

            val (arch, variant) = when {
                name.startsWith("MUZY-") && (name.contains("-arm64-v8a") || name.contains("-arm64")) && !name.contains("debug") ->
                    "arm64-v8a" to (if (name.contains("-gms")) "gms" else "foss")
                name.startsWith("MUZY-") && name.contains("-universal") && !name.contains("debug") ->
                    "universal" to (if (name.contains("-gms")) "gms" else "foss")
                name == "Muzy.apk" || name == "Meld.apk" -> "universal" to "foss"
                name == "Muzy-with-Google-Cast.apk" || name == "Meld-with-Google-Cast.apk" -> "universal" to "gms"
                name.startsWith("app-") && name.endsWith("-release.apk") ->
                    name.removePrefix("app-").removeSuffix("-release.apk") to "foss"
                name.startsWith("app-") && name.endsWith("-with-Google-Cast.apk") ->
                    name.removePrefix("app-").removeSuffix("-with-Google-Cast.apk") to "gms"
                else -> "universal" to "foss"
            }

            assets.add(ReleaseAsset(name, downloadUrl, size, arch, variant))
        }

        return assets to checksumsUrl
    }

    private suspend fun fetchChecksums(checksumsUrl: String?): Map<String, String> {
        if (checksumsUrl.isNullOrBlank()) return emptyMap()
        return runCatching {
            val text = client.get(checksumsUrl).bodyAsText()
            buildMap {
                text.lineSequence().forEach { line ->
                    val parts = line.trim().split(Regex("\\s+"))
                    if (parts.size >= 2 && parts[0].length == 64) {
                        val fileName = parts[1].removePrefix("*").substringAfterLast('/')
                        put(fileName, parts[0].lowercase())
                    }
                }
            }
        }.getOrDefault(emptyMap())
    }

    private suspend fun parseReleaseJson(json: JSONObject, includeChecksums: Boolean): ReleaseInfo {
        val (assets, checksumsUrl) = parseAssets(json.getJSONArray("assets"))
        val checksums = if (includeChecksums) fetchChecksums(checksumsUrl) else emptyMap()
        return ReleaseInfo(
            tagName = json.getString("tag_name"),
            versionName = json.optString("name").ifBlank { json.getString("tag_name") },
            description = json.optString("body", ""),
            releaseDate = json.optString("published_at", ""),
            assets = assets,
            isPrerelease = json.optBoolean("prerelease", false),
            sha256ByAsset = checksums,
        )
    }

    suspend fun getLatestRelease(
        forceRefresh: Boolean = false,
        channel: UpdateChannel = UpdateChannel.STABLE,
    ): Result<ReleaseInfo> = withContext(Dispatchers.IO) {
        runCatching {
            if (cachedReleaseInfo != null && !forceRefresh) {
                return@runCatching cachedReleaseInfo!!
            }

            val releaseInfo = if (channel == UpdateChannel.BETA) {
                val all = getAllReleases(forceRefresh = true).getOrThrow()
                val first = all.firstOrNull() ?: error("No releases published yet")
                first
            } else {
                val response = client.get("$GITHUB_API_BASE/releases/latest").bodyAsText()
                val json = JSONObject(response)
                if (json.has("tag_name")) {
                    parseReleaseJson(json, includeChecksums = true)
                } else {
                    error(json.optString("message", "No stable release found"))
                }
            }

            cachedReleaseInfo = releaseInfo
            lastCheckTime = System.currentTimeMillis()
            releaseInfo
        }
    }

    suspend fun getAllReleases(forceRefresh: Boolean = false): Result<List<ReleaseInfo>> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (cachedAllReleases.isNotEmpty() && !forceRefresh) {
                    return@runCatching cachedAllReleases
                }

                val releases = mutableListOf<ReleaseInfo>()
                var page = 1
                while (page <= 5) {
                    val response = client.get("$GITHUB_API_BASE/releases?page=$page&per_page=20").bodyAsText()
                    val json = JSONArray(response)
                    if (json.length() == 0) break

                    for (i in 0 until json.length()) {
                        val releaseObj = json.getJSONObject(i)
                        if (releaseObj.optBoolean("draft", false)) continue
                        releases.add(parseReleaseJson(releaseObj, includeChecksums = false))
                    }
                    page++
                }

                cachedAllReleases = releases
                releases
            }
        }

    fun getAssetForCurrentVariant(releaseInfo: ReleaseInfo): ReleaseAsset? {
        val (currentArch, currentVariant) = getCurrentAppVariant()
        val deviceArm64 = (Build.SUPPORTED_ABIS ?: emptyArray()).any { it.equals("arm64-v8a", ignoreCase = true) }

        return releaseInfo.assets.find { it.architecture == currentArch && it.variant == currentVariant }
            ?: (if (deviceArm64) releaseInfo.assets.find { it.architecture == "arm64-v8a" && it.variant == currentVariant } else null)
            ?: releaseInfo.assets.find { it.architecture == "universal" && it.variant == currentVariant }
            ?: releaseInfo.assets.find { it.architecture == "universal" }
            ?: releaseInfo.assets.firstOrNull()
    }

    fun getDownloadUrlForCurrentVariant(releaseInfo: ReleaseInfo): String? =
        getAssetForCurrentVariant(releaseInfo)?.downloadUrl

    suspend fun checkForUpdate(
        forceRefresh: Boolean = false,
        channel: UpdateChannel = UpdateChannel.STABLE,
    ): Result<Pair<ReleaseInfo?, Boolean>> = withContext(Dispatchers.IO) {
        runCatching {
            val shouldFetch = forceRefresh ||
                (System.currentTimeMillis() - lastCheckTime) > CHECK_INTERVAL_MILLIS

            if (!shouldFetch && cachedReleaseInfo != null) {
                val hasUpdate = isUpdateAvailable(
                    BuildConfig.BASE_VERSION_NAME,
                    cachedReleaseInfo!!.versionName,
                )
                return@runCatching cachedReleaseInfo!! to hasUpdate
            }

            val releaseInfo = getLatestRelease(forceRefresh = true, channel = channel).getOrThrow()
            val hasUpdate = isUpdateAvailable(
                BuildConfig.BASE_VERSION_NAME,
                releaseInfo.versionName,
            )
            releaseInfo to hasUpdate
        }
    }

    fun getCachedLatestRelease(): ReleaseInfo? = cachedReleaseInfo

    suspend fun downloadAndVerifyApk(
        context: Context,
        asset: ReleaseAsset,
        expectedSha256: String?,
        onProgress: (Float) -> Unit,
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val targetFile = File(updatesDir, asset.name)
            if (targetFile.exists()) targetFile.delete()

            val conn = (URL(asset.downloadUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 30_000
                instanceFollowRedirects = true
            }

            conn.connect()
            if (conn.responseCode !in 200..299) {
                error("HTTP ${conn.responseCode} downloading update")
            }

            val totalBytes = conn.contentLengthLong.takeIf { it > 0 } ?: asset.size.takeIf { it > 0 } ?: -1L
            val digest = MessageDigest.getInstance("SHA-256")

            conn.inputStream.use { input ->
                FileOutputStream(targetFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var downloaded = 0L
                    while (isActive) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        digest.update(buffer, 0, read)
                        downloaded += read
                        if (totalBytes > 0) {
                            onProgress((downloaded.toFloat() / totalBytes).coerceIn(0f, 1f))
                        }
                    }
                    output.flush()
                }
            }

            val actualSha256 = digest.digest().joinToString("") { "%02x".format(it) }
            if (!expectedSha256.isNullOrBlank() && !actualSha256.equals(expectedSha256, ignoreCase = true)) {
                targetFile.delete()
                error("SHA-256 verification failed for ${asset.name}")
            }

            verifyApkArchive(context, targetFile)
            onProgress(1f)
            targetFile
        }
    }

    @Suppress("DEPRECATION")
    private fun verifyApkArchive(context: Context, apkFile: File) {
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            PackageManager.GET_SIGNATURES
        }
        val archiveInfo = pm.getPackageArchiveInfo(apkFile.absolutePath, flags)
            ?: error("Downloaded APK archive could not be parsed")

        if (archiveInfo.packageName != context.packageName && archiveInfo.packageName != "com.suhailbutt.muzy") {
            apkFile.delete()
            error("Unexpected package ID in APK: ${archiveInfo.packageName}")
        }

        val installedInfo = runCatching { pm.getPackageInfo(context.packageName, flags) }.getOrNull()
        if (installedInfo != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val installedSigs = installedInfo.signingInfo?.apkContentsSigners?.map { it.toCharsString() }?.toSet()
            val archiveSigs = archiveInfo.signingInfo?.apkContentsSigners?.map { it.toCharsString() }?.toSet()
            if (!installedSigs.isNullOrEmpty() && !archiveSigs.isNullOrEmpty() && installedSigs != archiveSigs) {
                apkFile.delete()
                error("Signing certificate mismatch — refusing untrusted update")
            }
        }
    }

    fun launchApkInstaller(context: Context, apkFile: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.FileProvider", apkFile)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    }
}
