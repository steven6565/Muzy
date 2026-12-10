/**
 * MUZY AURA v2.0.0 — "MUZY JUST GOT BETTER" OTA Update Dialog
 * Designed by Suhail Butt | Licensed under GPL-3.0
 */

package com.metrolist.music.ui.dialog

import android.text.format.Formatter
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metrolist.music.BuildConfig
import com.metrolist.music.R
import com.metrolist.music.ui.aura.AuraRadius
import com.metrolist.music.ui.aura.AuraWordmark
import com.metrolist.music.ui.aura.LocalAuraTokens
import com.metrolist.music.utils.ReleaseInfo
import com.metrolist.music.utils.Updater
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Composable
fun MuzyUpdateDialog(
    release: ReleaseInfo,
    onDismiss: () -> Unit,
) {
    val aura = LocalAuraTokens.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val asset = remember(release) { Updater.getAssetForCurrentVariant(release) }
    val sizeText = remember(asset) {
        asset?.size?.takeIf { it > 0 }?.let { Formatter.formatShortFileSize(context, it) } ?: "Unknown"
    }
    var isDownloading by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var downloadJob by remember { mutableStateOf<Job?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isDownloading) onDismiss() },
        containerColor = aura.surface,
        shape = RoundedCornerShape(AuraRadius.xl),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AuraWordmark()
                Text(
                    text = "MUZY JUST GOT BETTER",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = aura.primary,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(AuraRadius.md))
                        .background(aura.surfaceElevated)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "Installed: v${BuildConfig.BASE_VERSION_NAME}   →   Available: ${release.versionName}",
                        style = MaterialTheme.typography.titleSmall,
                        color = aura.textPrimary,
                    )
                    Text(
                        text = "APK download size: $sizeText (${asset?.architecture ?: "universal"})",
                        style = MaterialTheme.typography.bodySmall,
                        color = aura.accent,
                    )
                }

                Text(
                    text = "What's new, improvements & fixes",
                    style = MaterialTheme.typography.labelLarge,
                    color = aura.textPrimary,
                )
                Text(
                    text = release.description.ifBlank { stringResource(R.string.changelog_empty) },
                    style = MaterialTheme.typography.bodySmall,
                    color = aura.textSecondary,
                )

                if (isDownloading) {
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        color = aura.primary,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = "Downloading & verifying SHA-256… ${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = aura.accent,
                    )
                }

                errorMessage?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            if (isDownloading) {
                OutlinedButton(
                    onClick = {
                        downloadJob?.cancel()
                        isDownloading = false
                    },
                    shape = RoundedCornerShape(AuraRadius.pill),
                ) {
                    Text(stringResource(android.R.string.cancel))
                }
            } else {
                Button(
                    enabled = asset != null,
                    shape = RoundedCornerShape(AuraRadius.pill),
                    colors = ButtonDefaults.buttonColors(containerColor = aura.primary),
                    onClick = {
                        val targetAsset = asset ?: return@Button
                        errorMessage = null
                        isDownloading = true
                        progress = 0f
                        downloadJob = scope.launch {
                            val expectedHash = release.sha256ByAsset[targetAsset.name]
                            Updater.downloadAndVerifyApk(
                                context = context,
                                asset = targetAsset,
                                expectedSha256 = expectedHash,
                                onProgress = { progress = it },
                            ).onSuccess { apkFile ->
                                isDownloading = false
                                onDismiss()
                                runCatching {
                                    Updater.launchApkInstaller(context, apkFile)
                                }.onFailure {
                                    Toast.makeText(
                                        context,
                                        "Allow 'Install unknown apps' to complete update",
                                        Toast.LENGTH_LONG,
                                    ).show()
                                }
                            }.onFailure { err ->
                                isDownloading = false
                                errorMessage = err.message ?: "Download failed"
                            }
                        }
                    },
                ) {
                    Text("Update Now")
                }
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isDownloading,
                onClick = onDismiss,
            ) {
                Text("Remind Me Later", color = aura.textSecondary)
            }
        },
    )
}
