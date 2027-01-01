package com.example.update

import java.io.File

data class GitHubReleaseInfo(
    val tagName: String,
    val releaseName: String,
    val versionCode: Int,
    val versionName: String,
    val releaseNotes: String,
    val apkAssetName: String,
    val apkDownloadUrl: String,
    val expectedSha256: String?,
    val sha256AssetUrl: String?
)

sealed interface UpdateCheckResult {
    data class UpdateAvailable(val release: GitHubReleaseInfo) : UpdateCheckResult
    data object UpToDate : UpdateCheckResult
    data object Offline : UpdateCheckResult
    data object NotConfigured : UpdateCheckResult
    data class Failed(val reason: String) : UpdateCheckResult
}

sealed interface UpdateUiState {
    data object Hidden : UpdateUiState
    data class Available(val release: GitHubReleaseInfo) : UpdateUiState
    data class Downloading(val release: GitHubReleaseInfo, val progressPercent: Int?) : UpdateUiState
    data class Verifying(val release: GitHubReleaseInfo) : UpdateUiState
    data class NeedsInstallPermission(val release: GitHubReleaseInfo, val apkFile: File) : UpdateUiState
    data class ReadyToInstall(val release: GitHubReleaseInfo, val apkFile: File) : UpdateUiState
    data class Error(val release: GitHubReleaseInfo?, val messageSomali: String) : UpdateUiState
}
