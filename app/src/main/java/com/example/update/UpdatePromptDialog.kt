package com.example.update

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Non-blocking GitHub Releases OTA update checker integrated into MainActivity.
 * Never blocks offline usage, verifies SHA-256 + signing compatibility before installing,
 * and opens the official Android Package Installer for user approval.
 */
@Composable
fun GitHubOtaUpdateHost() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val manager = remember(context) { GitHubUpdateManager(context.applicationContext) }

    var uiState by remember { mutableStateOf<UpdateUiState>(UpdateUiState.Hidden) }
    var dismissedThisSession by remember { mutableStateOf(false) }
    var hasCheckedOnline by remember { mutableStateOf(false) }
    var downloadJob by remember { mutableStateOf<Job?>(null) }

    fun triggerCheck() {
        if (dismissedThisSession || hasCheckedOnline) return
        scope.launch {
            when (val result = manager.checkForUpdates()) {
                is UpdateCheckResult.UpdateAvailable -> {
                    hasCheckedOnline = true
                    uiState = UpdateUiState.Available(result.release)
                }
                is UpdateCheckResult.UpToDate -> {
                    hasCheckedOnline = true
                }
                is UpdateCheckResult.NotConfigured -> {
                    hasCheckedOnline = true
                }
                is UpdateCheckResult.Offline,
                is UpdateCheckResult.Failed -> {
                    // Stay completely silent and non-blocking; retry when connectivity returns.
                }
            }
        }
    }

    LaunchedEffect(manager) {
        manager.cleanupOldApks()
        triggerCheck()
    }

    // Re-check automatically if the app opened offline and connectivity returns later.
    DisposableEffect(context) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                ) {
                    triggerCheck()
                }
            }
        }
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        runCatching { cm?.registerNetworkCallback(request, callback) }
        onDispose {
            runCatching { cm?.unregisterNetworkCallback(callback) }
            downloadJob?.cancel()
        }
    }

    fun startDownload(release: GitHubReleaseInfo) {
        downloadJob?.cancel()
        uiState = UpdateUiState.Downloading(release, progressPercent = 0)
        downloadJob = scope.launch {
            val result = manager.downloadAndVerifyApk(
                release = release,
                onProgress = { pct ->
                    uiState = UpdateUiState.Downloading(release, progressPercent = pct)
                },
                onVerifying = {
                    uiState = UpdateUiState.Verifying(release)
                }
            )
            result.onSuccess { apkFile ->
                if (!manager.canRequestPackageInstalls()) {
                    uiState = UpdateUiState.NeedsInstallPermission(release, apkFile)
                } else {
                    uiState = UpdateUiState.ReadyToInstall(release, apkFile)
                    manager.launchSystemInstaller(apkFile).onFailure {
                        uiState = UpdateUiState.Error(
                            release = release,
                            messageSomali = "Lagama furi karin rakibaha Android. Fadlan mar kale isku day."
                        )
                    }
                }
            }.onFailure { error ->
                uiState = UpdateUiState.Error(
                    release = release,
                    messageSomali = error.message ?: "Soo-dejinta cusboonaysiinta waa fashilantay."
                )
            }
        }
    }

    when (val state = uiState) {
        UpdateUiState.Hidden -> Unit

        is UpdateUiState.Available -> {
            AlertDialog(
                onDismissRequest = {
                    dismissedThisSession = true
                    uiState = UpdateUiState.Hidden
                },
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                title = {
                    Text(
                        text = "Cusboonaysiin cusub ayaa diyaar ah.",
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Nooca cusub: v${state.release.versionName} (build ${state.release.versionCode})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (state.release.releaseNotes.isNotBlank()) {
                            Text(
                                text = state.release.releaseNotes.take(260),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { startDownload(state.release) },
                        modifier = Modifier.testTag("ota_update_now_button")
                    ) {
                        Text("UPDATE NOW")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            dismissedThisSession = true
                            uiState = UpdateUiState.Hidden
                        },
                        modifier = Modifier.testTag("ota_later_button")
                    ) {
                        Text("LATER")
                    }
                }
            )
        }

        is UpdateUiState.Downloading -> {
            AlertDialog(
                onDismissRequest = { /* Keep cancel explicit */ },
                title = { Text("Waa la soo dejinayaa...") },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val pct = state.progressPercent
                        if (pct != null) {
                            LinearProgressIndicator(
                                progress = { pct / 100f },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "$pct% — v${state.release.versionName}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        } else {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Text(
                                text = "Soo-dejinta HTTPS ayaa socota...",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(
                        onClick = {
                            downloadJob?.cancel()
                            dismissedThisSession = true
                            uiState = UpdateUiState.Hidden
                        }
                    ) {
                        Text("LATER")
                    }
                }
            )
        }

        is UpdateUiState.Verifying -> {
            AlertDialog(
                onDismissRequest = {},
                title = { Text("Hubinta ammaanka...") },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text(
                            text = "Waxaa la hubinayaa SHA-256 iyo saxiixa APK-ga.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                confirmButton = {}
            )
        }

        is UpdateUiState.NeedsInstallPermission -> {
            AlertDialog(
                onDismissRequest = {
                    dismissedThisSession = true
                    uiState = UpdateUiState.Hidden
                },
                title = { Text("Oggolaansho ayaa loo baahan yahay") },
                text = {
                    Text(
                        text = "Fadlan u oggolow Biciid inuu furo rakibaha Android (Install unknown apps), kaddib ku noqo si aad u dhammaystirto rakibaadda.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            manager.openInstallPermissionSettings()
                            uiState = UpdateUiState.ReadyToInstall(state.release, state.apkFile)
                        }
                    ) {
                        Text("Fur Dejinta")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            dismissedThisSession = true
                            uiState = UpdateUiState.Hidden
                        }
                    ) {
                        Text("LATER")
                    }
                }
            )
        }

        is UpdateUiState.ReadyToInstall -> {
            AlertDialog(
                onDismissRequest = {
                    dismissedThisSession = true
                    uiState = UpdateUiState.Hidden
                },
                title = { Text("Diyaar u ah rakibaadda") },
                text = {
                    Text(
                        text = "APK-ga v${state.release.versionName} waa la xaqiijiyay (SHA-256 & saxiixa). Riix UPDATE NOW si aad u furto rakibaha Android oo aad u ansixiso.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            manager.launchSystemInstaller(state.apkFile).onFailure {
                                uiState = UpdateUiState.Error(
                                    release = state.release,
                                    messageSomali = "Lagama furi karin rakibaha Android. Hubi oggolaanshaha rakibaadda."
                                )
                            }
                        }
                    ) {
                        Text("UPDATE NOW")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            dismissedThisSession = true
                            uiState = UpdateUiState.Hidden
                        }
                    ) {
                        Text("LATER")
                    }
                }
            )
        }

        is UpdateUiState.Error -> {
            AlertDialog(
                onDismissRequest = {
                    dismissedThisSession = true
                    uiState = UpdateUiState.Hidden
                },
                title = { Text("Cusboonaysiintu ma hirgelin") },
                text = {
                    Text(
                        text = state.messageSomali,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    if (state.release != null) {
                        Button(onClick = { startDownload(state.release) }) {
                            Text("UPDATE NOW")
                        }
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            dismissedThisSession = true
                            uiState = UpdateUiState.Hidden
                        }
                    ) {
                        Text("LATER")
                    }
                }
            )
        }
    }
}
