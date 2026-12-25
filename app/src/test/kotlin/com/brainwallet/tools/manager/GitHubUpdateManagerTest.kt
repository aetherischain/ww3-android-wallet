package com.brainwallet.tools.manager

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubUpdateManagerTest {

    @Test
    fun `parseVersionManifestJson parses manifest cleanly`() {
        val json = """
            {
              "versionCode": 202506363,
              "versionName": "v4.14.1-beta3",
              "tag": "WW3-Wallet-beta3",
              "apkUrl": "https://github.com/aetherischain/ww3-android-wallet/raw/main/releases/WW3-Wallet-beta3.apk",
              "apkSizeBytes": 74167511,
              "sha256": "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
              "notes": "Auto-update test release"
            }
        """.trimIndent()

        val parsed = GitHubUpdateManager.parseVersionManifestJson(json)
        assertNotNull(parsed)
        assertEquals(202506363, parsed!!.versionCode)
        assertEquals("WW3-Wallet-beta3", parsed.tagName)
        assertEquals(74167511L, parsed.apkSizeBytes)
        assertTrue(parsed.apkUrl.endsWith("WW3-Wallet-beta3.apk"))
    }

    @Test
    fun `parseGitHubReleaseJson selects apk asset and extracts versionCode and digest`() {
        val releaseJson = """
            {
              "tag_name": "WW3-Wallet-beta3",
              "name": "WW3 Wallet Beta 3",
              "html_url": "https://github.com/aetherischain/ww3-android-wallet/releases/tag/WW3-Wallet-beta3",
              "body": "Changelog\nversionCode: 202506363",
              "assets": [
                {
                  "name": "README.txt",
                  "browser_download_url": "https://example.com/readme.txt",
                  "size": 100
                },
                {
                  "name": "WW3-Wallet-beta3.apk",
                  "browser_download_url": "https://github.com/aetherischain/ww3-android-wallet/releases/download/WW3-Wallet-beta3/WW3-Wallet-beta3.apk",
                  "size": 72000000,
                  "digest": "sha256:abcdef0123456789"
                }
              ]
            }
        """.trimIndent()

        val parsed = GitHubUpdateManager.parseGitHubReleaseJson(releaseJson)
        assertNotNull(parsed)
        assertEquals(202506363, parsed!!.versionCode)
        assertEquals("abcdef0123456789", parsed.sha256)
        assertTrue(parsed.apkUrl.endsWith("WW3-Wallet-beta3.apk"))
    }

    @Test
    fun `selectBestUpdate ignores same or older version and picks newest candidate`() {
        val current = GitHubReleaseInfo(
            versionCode = 202506362,
            versionName = "v4.14.0-beta2",
            tagName = "WW3-Wallet-beta2",
            apkUrl = "https://example.com/beta2.apk"
        )
        val newer = GitHubReleaseInfo(
            versionCode = 202506363,
            versionName = "v4.14.1-beta3",
            tagName = "WW3-Wallet-beta3",
            apkUrl = "https://example.com/beta3.apk"
        )
        assertNull(GitHubUpdateManager.selectBestUpdate(202506362, "v4.14.0-beta2", current, null))

        val picked = GitHubUpdateManager.selectBestUpdate(202506362, "v4.14.0-beta2", current, newer)
        assertNotNull(picked)
        assertEquals(202506363, picked!!.versionCode)
    }
}
