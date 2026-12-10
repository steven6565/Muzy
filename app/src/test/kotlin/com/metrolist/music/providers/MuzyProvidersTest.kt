package com.metrolist.music.providers

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MuzyProvidersTest {
    @Test
    fun registryReportsHonestProviderCapabilities() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val descriptors = MusicProvidersRegistry.getAllDescriptors(context)

        val yt = descriptors.first { it.id == MusicProvidersRegistry.ID_YOUTUBE_MUSIC }
        assertTrue(yt.supportsNativePlayback)

        val jio = descriptors.first { it.id == MusicProvidersRegistry.ID_JIOSAAVN }
        assertFalse(jio.supportsNativePlayback)
        assertFalse(jio.supportsDownloads)

        val gaana = descriptors.first { it.id == MusicProvidersRegistry.ID_GAANA }
        assertFalse(gaana.supportsNativePlayback)
    }
}
