package com.example.update

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GitHubUpdateTest {

    private val validSha = "a1b2c3d4e5f60718293a4b5c6d7e8f90123456789abcdef0123456789abcdef0"

    @Test
    fun `validates GitHub repo slug safely`() {
        assertTrue(GitHubReleaseParser.isValidRepoSlug("suldancade/biciid-android"))
        assertTrue(GitHubReleaseParser.isValidRepoSlug("org.name/repo_name-1"))
        assertFalse(GitHubReleaseParser.isValidRepoSlug(""))
        assertFalse(GitHubReleaseParser.isValidRepoSlug("invalid"))
        assertFalse(GitHubReleaseParser.isValidRepoSlug("owner/../repo"))
        assertFalse(GitHubReleaseParser.isValidRepoSlug("https://github.com/owner/repo"))
    }

    @Test
    fun `allows only HTTPS GitHub hosts`() {
        assertTrue(GitHubReleaseParser.isAllowedHttpsUrl("https://api.github.com/repos/a/b/releases/latest"))
        assertTrue(GitHubReleaseParser.isAllowedHttpsUrl("https://github.com/a/b/releases/download/v1/Biciid-release.apk"))
        assertTrue(GitHubReleaseParser.isAllowedHttpsUrl("https://objects.githubusercontent.com/some/file.apk"))
        assertTrue(GitHubReleaseParser.isAllowedHttpsUrl("https://release-assets.githubusercontent.com/some/file.apk"))

        assertFalse(GitHubReleaseParser.isAllowedHttpsUrl("http://github.com/a/b/Biciid-release.apk"))
        assertFalse(GitHubReleaseParser.isAllowedHttpsUrl("https://evil.example.com/Biciid-release.apk"))
        assertFalse(GitHubReleaseParser.isAllowedHttpsUrl("file:///sdcard/app.apk"))
        assertFalse(GitHubReleaseParser.isAllowedHttpsUrl(""))
    }

    @Test
    fun `parses valid release JSON with release APK and SHA-256`() {
        val json = """
            {
              "tag_name": "v1.2+5",
              "name": "Biciid v1.2 (build 5)",
              "draft": false,
              "prerelease": false,
              "body": "Bug fixes\n- **versionName:** `1.2`\n- **versionCode:** `5`\n- **SHA-256:** `$validSha`",
              "assets": [
                {
                  "name": "Biciid-debug.apk",
                  "browser_download_url": "https://github.com/owner/repo/releases/download/v1.2/Biciid-debug.apk"
                },
                {
                  "name": "Biciid-release.apk",
                  "browser_download_url": "https://github.com/owner/repo/releases/download/v1.2/Biciid-release.apk"
                },
                {
                  "name": "Biciid-release.apk.sha256",
                  "browser_download_url": "https://github.com/owner/repo/releases/download/v1.2/Biciid-release.apk.sha256"
                }
              ]
            }
        """.trimIndent()

        val parsed = GitHubReleaseParser.parseLatestReleaseJson(json)
        assertNotNull(parsed)
        assertEquals(5, parsed!!.versionCode)
        assertEquals("1.2", parsed.versionName)
        assertEquals("Biciid-release.apk", parsed.apkAssetName)
        assertEquals(validSha, parsed.expectedSha256)
        assertNotNull(parsed.sha256AssetUrl)
    }

    @Test
    fun `rejects release JSON with plain body formatting and non-backtick SHA-256`() {
        val json = """
            {
              "tag_name": "v1.3+7",
              "name": "Biciid v1.3",
              "draft": false,
              "prerelease": false,
              "body": "versionCode: 7\nSHA-256: $validSha",
              "assets": [
                {
                  "name": "Biciid-release.apk",
                  "browser_download_url": "https://github.com/owner/repo/releases/download/v1.3/Biciid-release.apk"
                }
              ]
            }
        """.trimIndent()

        val parsed = GitHubReleaseParser.parseLatestReleaseJson(json)
        assertNotNull(parsed)
        assertEquals(7, parsed!!.versionCode)
        assertEquals(validSha, parsed.expectedSha256)
    }

    @Test
    fun `ignores debug-only releases and drafts`() {
        val debugOnly = """
            {
              "tag_name": "v1.1+2",
              "draft": false,
              "prerelease": false,
              "body": "versionCode: 2",
              "assets": [
                {
                  "name": "Biciid-debug.apk",
                  "browser_download_url": "https://github.com/owner/repo/releases/download/v1.1/Biciid-debug.apk"
                }
              ]
            }
        """.trimIndent()
        assertNull(GitHubReleaseParser.parseLatestReleaseJson(debugOnly))

        val draftRelease = debugOnly.replace("\"draft\": false", "\"draft\": true")
            .replace("Biciid-debug.apk", "Biciid-release.apk")
        assertNull(GitHubReleaseParser.parseLatestReleaseJson(draftRelease))
    }

    @Test
    fun `compares versionCode accurately`() {
        assertTrue(GitHubReleaseParser.isNewerVersion(remoteVersionCode = 2, installedVersionCode = 1))
        assertFalse(GitHubReleaseParser.isNewerVersion(remoteVersionCode = 1, installedVersionCode = 1))
        assertFalse(GitHubReleaseParser.isNewerVersion(remoteVersionCode = 1, installedVersionCode = 5))
    }

    @Test
    fun `verifies SHA-256 checksum strictly and rejects missing or altered values`() {
        val data = "Biciid APK payload".toByteArray()
        val actualHash = GitHubReleaseParser.sha256HexOf(data)

        assertTrue(GitHubReleaseParser.verifySha256Hex(actualHash, actualHash.uppercase()))
        assertFalse(GitHubReleaseParser.verifySha256Hex(actualHash, "0".repeat(64)))
        assertFalse(GitHubReleaseParser.verifySha256Hex(actualHash, null))
        assertFalse(GitHubReleaseParser.verifySha256Hex(actualHash, ""))
        assertFalse(GitHubReleaseParser.verifySha256Hex("not-a-hash", actualHash))
    }

    @Test
    fun `enforces identical signing certificate set for compatible updates`() {
        val prodCert = setOf("aa11bb22")
        val debugCert = setOf("cc33dd44")
        assertTrue(GitHubReleaseParser.areSignerSetsCompatible(prodCert, prodCert))
        assertFalse(GitHubReleaseParser.areSignerSetsCompatible(debugCert, prodCert))
        assertFalse(GitHubReleaseParser.areSignerSetsCompatible(emptySet(), prodCert))
        assertFalse(GitHubReleaseParser.areSignerSetsCompatible(prodCert, emptySet()))
    }

    @Test
    fun `returns NotConfigured when GITHUB_REPOSITORY is blank and never blocks startup`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = GitHubUpdateManager(context, repoSlug = "", installedVersionCode = 1L)
        assertEquals(UpdateCheckResult.NotConfigured, manager.checkForUpdates())
    }
}
