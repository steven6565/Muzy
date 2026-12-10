package com.metrolist.music.utils

import com.metrolist.music.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MuzyUpdaterTest {
    @Test
    fun compareVersionsHandlesSemverAndPrefixes() {
        assertEquals(1, Updater.compareVersions("v1.0.1", "1.0.0"))
        assertEquals(-1, Updater.compareVersions("1.0.0", "1.1.0"))
        assertEquals(0, Updater.compareVersions("v1.0.0", "1.0.0+abc1234"))
        assertTrue(Updater.isUpdateAvailable("1.0.0", "v1.2.0"))
        assertFalse(Updater.isUpdateAvailable("1.0.0", "1.0.0"))
    }

    @Test
    fun selectsMatchingReleaseAsset() {
        val release = ReleaseInfo(
            tagName = "v1.0.1",
            versionName = "1.0.1",
            description = "Bug fixes",
            releaseDate = "2026-12-10T00:00:00Z",
            assets = listOf(
                ReleaseAsset("MUZY-1.0.1-universal.apk", "https://example.com/u.apk", 100L, "universal", "foss"),
                ReleaseAsset("MUZY-1.0.1-arm64-v8a.apk", "https://example.com/a.apk", 80L, "arm64-v8a", "foss"),
            ),
        )
        val url = Updater.getDownloadUrlForCurrentVariant(release)
        assertNotNull(url)
        assertEquals(10000, BuildConfig.VERSION_CODE)
    }
}
