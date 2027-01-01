package com.example.update

import java.net.URI
import java.security.MessageDigest
import java.util.Locale
import org.json.JSONObject

/**
 * Pure Kotlin parser and security validator for GitHub Releases API responses.
 * Rejects non-HTTPS URLs, untrusted hosts, malformed checksums, and ambiguous version metadata.
 */
object GitHubReleaseParser {

    private val REPO_SLUG_REGEX = Regex("^[A-Za-z0-9._-]+/[A-Za-z0-9._-]+$")
    private val VERSION_CODE_BODY_REGEX = Regex(
        pattern = "(?:versionCode|version_code)\\s*[:=][\\s*`]*(\\d+)",
        option = RegexOption.IGNORE_CASE
    )
    private val VERSION_CODE_TAG_REGEX = Regex("\\+(\\d+)$")
    private val SHA256_HEX_REGEX = Regex("^[0-9a-fA-F]{64}$")
    private val SHA256_BODY_REGEX = Regex(
        pattern = "SHA-?256\\s*[:=][\\s*`]*([0-9a-fA-F]{64})",
        option = RegexOption.IGNORE_CASE
    )

    private val ALLOWED_HOSTS = setOf(
        "api.github.com",
        "github.com",
        "objects.githubusercontent.com",
        "release-assets.githubusercontent.com"
    )

    fun isValidRepoSlug(repo: String): Boolean {
        val trimmed = repo.trim()
        return REPO_SLUG_REGEX.matches(trimmed) && !trimmed.contains("..")
    }

    fun isAllowedHttpsUrl(rawUrl: String): Boolean {
        if (rawUrl.isBlank()) return false
        val uri = runCatching { URI(rawUrl.trim()) }.getOrNull() ?: return false
        if (!"https".equals(uri.scheme, ignoreCase = true)) return false
        val host = uri.host?.lowercase(Locale.ROOT) ?: return false
        return host in ALLOWED_HOSTS
    }

    fun buildLatestReleaseApiUrl(repoSlug: String): String? {
        if (!isValidRepoSlug(repoSlug)) return null
        return "https://api.github.com/repos/${repoSlug.trim()}/releases/latest"
    }

    fun parseLatestReleaseJson(jsonBody: String): GitHubReleaseInfo? {
        val root = runCatching { JSONObject(jsonBody) }.getOrNull() ?: return null
        if (root.optBoolean("draft", false) || root.optBoolean("prerelease", false)) {
            return null
        }

        val tagName = root.optString("tag_name", "").trim()
        val releaseName = root.optString("name", tagName).trim().ifEmpty { tagName }
        val body = root.optString("body", "")

        val versionCode = extractVersionCode(tagName, body) ?: return null
        val versionName = extractVersionName(tagName, releaseName)

        val assets = root.optJSONArray("assets") ?: return null
        var apkName: String? = null
        var apkUrl: String? = null
        var shaAssetUrl: String? = null

        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name", "").trim()
            val url = asset.optString("browser_download_url", "").trim()
            if (!isAllowedHttpsUrl(url)) continue

            val lowerName = name.lowercase(Locale.ROOT)
            if (lowerName.endsWith(".apk") && !lowerName.contains("debug")) {
                if (apkUrl == null || lowerName.contains("release")) {
                    apkName = name
                    apkUrl = url
                }
            } else if (lowerName.endsWith(".sha256") && shaAssetUrl == null) {
                shaAssetUrl = url
            }
        }

        if (apkName == null || apkUrl == null) return null

        val bodySha = extractSha256(body)
        return GitHubReleaseInfo(
            tagName = tagName,
            releaseName = releaseName,
            versionCode = versionCode,
            versionName = versionName,
            releaseNotes = body.trim().take(600),
            apkAssetName = apkName,
            apkDownloadUrl = apkUrl,
            expectedSha256 = bodySha,
            sha256AssetUrl = shaAssetUrl
        )
    }

    fun extractVersionCode(tagName: String, body: String): Int? {
        VERSION_CODE_BODY_REGEX.find(body)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let {
            if (it > 0) return it
        }
        VERSION_CODE_TAG_REGEX.find(tagName)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let {
            if (it > 0) return it
        }
        return null
    }

    fun extractVersionName(tagName: String, releaseName: String): String {
        val cleanedTag = tagName.removePrefix("v").removePrefix("V").substringBefore("+").trim()
        return cleanedTag.ifEmpty { releaseName.ifEmpty { "latest" } }
    }

    fun extractSha256(text: String): String? {
        SHA256_BODY_REGEX.find(text)?.groupValues?.getOrNull(1)?.let {
            return it.lowercase(Locale.ROOT)
        }
        val firstToken = text.trim().split(Regex("\\s+")).firstOrNull().orEmpty()
        return if (SHA256_HEX_REGEX.matches(firstToken)) firstToken.lowercase(Locale.ROOT) else null
    }

    fun isNewerVersion(remoteVersionCode: Int, installedVersionCode: Int): Boolean =
        remoteVersionCode > installedVersionCode

    fun verifySha256Hex(actualHex: String, expectedHex: String?): Boolean {
        if (expectedHex.isNullOrBlank()) return false
        if (!SHA256_HEX_REGEX.matches(actualHex) || !SHA256_HEX_REGEX.matches(expectedHex)) {
            return false
        }
        val actualBytes = actualHex.lowercase(Locale.ROOT).toByteArray(Charsets.US_ASCII)
        val expectedBytes = expectedHex.lowercase(Locale.ROOT).toByteArray(Charsets.US_ASCII)
        return MessageDigest.isEqual(actualBytes, expectedBytes)
    }

    fun sha256HexOf(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun areSignerSetsCompatible(installedDigests: Set<String>, candidateDigests: Set<String>): Boolean {
        if (installedDigests.isEmpty() || candidateDigests.isEmpty()) return false
        return installedDigests == candidateDigests
    }
}
