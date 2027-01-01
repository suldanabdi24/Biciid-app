package com.example.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.URL
import java.security.MessageDigest
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Handles HTTPS-only GitHub Releases update checks, APK downloads with SHA-256 verification,
 * signing-certificate compatibility checks, and user-approved installation via the official
 * Android package installer.
 */
class GitHubUpdateManager(
    private val context: Context,
    private val repoSlug: String = BuildConfig.GITHUB_REPOSITORY,
    private val installedVersionCode: Long = readInstalledVersionCode(context)
) {

    private val updatesDir: File
        get() = File(context.cacheDir, "ota_updates").apply { mkdirs() }

    fun cleanupOldApks() {
        runCatching {
            updatesDir.listFiles()?.forEach { file ->
                if (file.isFile && (file.name.endsWith(".apk") || file.name.endsWith(".part"))) {
                    file.delete()
                }
            }
        }
    }

    fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    suspend fun checkForUpdates(): UpdateCheckResult = withContext(Dispatchers.IO) {
        if (repoSlug.isBlank() || !GitHubReleaseParser.isValidRepoSlug(repoSlug)) {
            return@withContext UpdateCheckResult.NotConfigured
        }
        if (!isNetworkAvailable()) {
            return@withContext UpdateCheckResult.Offline
        }
        val apiUrl = GitHubReleaseParser.buildLatestReleaseApiUrl(repoSlug)
            ?: return@withContext UpdateCheckResult.NotConfigured

        runCatching {
            val json = fetchHttpsText(apiUrl)
                ?: return@runCatching UpdateCheckResult.Failed("Lagama helin xogta cusboonaysiinta.")
            val release = GitHubReleaseParser.parseLatestReleaseJson(json)
                ?: return@runCatching UpdateCheckResult.UpToDate

            if (GitHubReleaseParser.isNewerVersion(release.versionCode, installedVersionCode.toInt())) {
                UpdateCheckResult.UpdateAvailable(release)
            } else {
                UpdateCheckResult.UpToDate
            }
        }.getOrElse { error ->
            if (error is CancellationException) throw error
            UpdateCheckResult.Failed("Baaritaanka cusboonaysiinta waa ku fashilmay.")
        }
    }

    suspend fun downloadAndVerifyApk(
        release: GitHubReleaseInfo,
        onProgress: (Int?) -> Unit,
        onVerifying: () -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val partFile = File(updatesDir, "biciid-update.apk.part")
        val finalFile = File(updatesDir, "biciid-update.apk")
        partFile.delete()
        finalFile.delete()

        try {
            if (!isNetworkAvailable()) {
                return@withContext Result.failure(IllegalStateException("Internet la'aan. Fadlan isku day mar kale."))
            }
            if (!GitHubReleaseParser.isAllowedHttpsUrl(release.apkDownloadUrl)) {
                return@withContext Result.failure(SecurityException("Xiriirka soo-dejintu ma aha HTTPS la aamini karo."))
            }

            // Resolve expected SHA-256 from release notes or companion .sha256 file.
            val expectedSha = release.expectedSha256
                ?: release.sha256AssetUrl?.let { shaUrl ->
                    if (GitHubReleaseParser.isAllowedHttpsUrl(shaUrl)) {
                        fetchHttpsText(shaUrl)?.let { GitHubReleaseParser.extractSha256(it) }
                    } else null
                }

            if (expectedSha.isNullOrBlank()) {
                return@withContext Result.failure(
                    SecurityException("Hubinta SHA-256 ma jirto. Ammaanka dartii lama rakibi karo.")
                )
            }

            downloadHttpsFile(release.apkDownloadUrl, partFile, onProgress)

            onVerifying()
            val actualSha = computeFileSha256(partFile)
            if (!GitHubReleaseParser.verifySha256Hex(actualSha, expectedSha)) {
                partFile.delete()
                return@withContext Result.failure(
                    SecurityException("Hubinta ammaanka (SHA-256) kuma guulaysan. Faylka waa la tirtiray.")
                )
            }

            if (!partFile.renameTo(finalFile)) {
                partFile.copyTo(finalFile, overwrite = true)
                partFile.delete()
            }

            val compatError = verifyApkCompatibility(finalFile)
            if (compatError != null) {
                finalFile.delete()
                return@withContext Result.failure(SecurityException(compatError))
            }

            Result.success(finalFile)
        } catch (ce: CancellationException) {
            partFile.delete()
            throw ce
        } catch (e: Exception) {
            partFile.delete()
            finalFile.delete()
            Result.failure(
                IllegalStateException("Soo-dejinta way go'day ama khalad baa dhacay. Fadlan mar kale isku day.")
            )
        }
    }

    fun canRequestPackageInstalls(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }

    fun openInstallPermissionSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(intent) }
        }
    }

    fun launchSystemInstaller(apkFile: File): Result<Unit> = runCatching {
        require(apkFile.exists() && apkFile.length() > 0L) {
            "Faylka APK lama helin."
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    private fun verifyApkCompatibility(apkFile: File): String? {
        val pm = context.packageManager
        val archiveInfo = getArchivePackageInfo(pm, apkFile.absolutePath)
            ?: return "Faylka APK lama akhrin karin ama wuu kharribmay."

        if (archiveInfo.packageName != context.packageName) {
            return "App-ka cusub kuma habboona Biciid (package mismatch)."
        }

        val installedSigners = readInstalledSignerDigests(pm, context.packageName)
        val candidateSigners = extractSignerDigests(archiveInfo)
        if (!GitHubReleaseParser.areSignerSetsCompatible(installedSigners, candidateSigners)) {
            return "Saxiixa app-ka cusub ma waafaqsana nuqulka rakiban. Xogtaada si loo ilaaliyo lama rakibi karo toos; fadlan tirtir nuqulka hore oo dib u rakib haddii loo baahdo."
        }
        return null
    }

    private fun fetchHttpsText(startUrl: String): String? {
        val conn = openSafeHttpsConnection(startUrl, accept = "application/vnd.github+json")
        return try {
            val code = conn.responseCode
            if (code !in 200..299) return null
            conn.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                val text = reader.readText()
                if (text.length > MAX_JSON_BYTES) null else text
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun downloadHttpsFile(
        startUrl: String,
        destFile: File,
        onProgress: (Int?) -> Unit
    ) {
        val conn = openSafeHttpsConnection(startUrl, accept = "application/octet-stream")
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            val totalBytes = conn.contentLengthLong
            var downloaded = 0L
            var lastReported = -1
            conn.inputStream.use { input ->
                FileOutputStream(destFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (downloaded > MAX_APK_BYTES) {
                            throw SecurityException("APK file exceeds safe maximum size.")
                        }
                        if (totalBytes > 0L) {
                            val pct = ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100)
                            if (pct != lastReported) {
                                lastReported = pct
                                onProgress(pct)
                            }
                        } else if (lastReported != -2) {
                            lastReported = -2
                            onProgress(null)
                        }
                    }
                    output.flush()
                }
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun openSafeHttpsConnection(startUrl: String, accept: String): HttpsURLConnection {
        var currentUrl = startUrl
        repeat(MAX_REDIRECTS) {
            if (!GitHubReleaseParser.isAllowedHttpsUrl(currentUrl)) {
                throw SecurityException("Redirect blocked: untrusted host or non-HTTPS scheme.")
            }
            val connection = (URL(currentUrl).openConnection() as? HttpsURLConnection)
                ?: throw SecurityException("HTTPS connection required.")
            connection.instanceFollowRedirects = false
            connection.connectTimeout = CONNECT_TIMEOUT_MS
            connection.readTimeout = READ_TIMEOUT_MS
            connection.setRequestProperty("Accept", accept)
            connection.setRequestProperty("User-Agent", "Biciid-Android/${BuildConfig.VERSION_NAME}")
            val code = connection.responseCode
            if (code in 300..399) {
                val location = connection.getHeaderField("Location").orEmpty()
                connection.disconnect()
                if (location.isBlank()) throw IllegalStateException("Empty redirect.")
                currentUrl = URL(URL(currentUrl), location).toString()
            } else {
                return connection
            }
        }
        throw IllegalStateException("Too many redirects.")
    }

    private fun computeFileSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buffer = ByteArray(16 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    @Suppress("DEPRECATION")
    private fun getArchivePackageInfo(pm: PackageManager, path: String): PackageInfo? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val flags = PackageManager.GET_SIGNING_CERTIFICATES
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(path, PackageManager.PackageInfoFlags.of(flags.toLong()))
            } else {
                pm.getPackageArchiveInfo(path, flags)
            }
        } else {
            pm.getPackageArchiveInfo(path, PackageManager.GET_SIGNATURES)
        }
    }

    @Suppress("DEPRECATION")
    private fun readInstalledSignerDigests(pm: PackageManager, pkg: String): Set<String> {
        val info = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val flags = PackageManager.GET_SIGNING_CERTIFICATES
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(flags.toLong()))
                } else {
                    pm.getPackageInfo(pkg, flags)
                }
            } else {
                pm.getPackageInfo(pkg, PackageManager.GET_SIGNATURES)
            }
        }.getOrNull() ?: return emptySet()
        return extractSignerDigests(info)
    }

    @Suppress("DEPRECATION")
    private fun extractSignerDigests(info: PackageInfo): Set<String> {
        val sigs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = info.signingInfo ?: return emptySet()
            if (signingInfo.hasMultipleSigners()) {
                signingInfo.apkContentsSigners
            } else {
                signingInfo.signingCertificateHistory
            }
        } else {
            info.signatures
        } ?: return emptySet()
        return sigs.map { GitHubReleaseParser.sha256HexOf(it.toByteArray()) }.toSet()
    }

    companion object {
        private const val CONNECT_TIMEOUT_MS = 8_000
        private const val READ_TIMEOUT_MS = 15_000
        private const val MAX_REDIRECTS = 5
        private const val MAX_JSON_BYTES = 1_048_576
        private const val MAX_APK_BYTES = 200L * 1024L * 1024L

        @Suppress("DEPRECATION")
        fun readInstalledVersionCode(context: Context): Long {
            val pm = context.packageManager
            val info = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0L))
                } else {
                    pm.getPackageInfo(context.packageName, 0)
                }
            }.getOrNull() ?: return BuildConfig.VERSION_CODE.toLong()
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode
            } else {
                info.versionCode.toLong()
            }
        }
    }
}
