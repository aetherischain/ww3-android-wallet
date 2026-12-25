package com.brainwallet.tools.manager

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.content.edit
import com.brainwallet.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

data class GitHubReleaseInfo(
    val versionCode: Int,
    val versionName: String,
    val tagName: String,
    val apkUrl: String,
    val apkSizeBytes: Long = 0L,
    val sha256: String = "",
    val releaseNotes: String = "",
    val htmlUrl: String = GitHubUpdateManager.REPO_WEB_URL
)

sealed interface GitHubUpdateState {
    data object Idle : GitHubUpdateState
    data object Checking : GitHubUpdateState
    data class UpToDate(val currentVersionName: String, val currentVersionCode: Int) : GitHubUpdateState
    data class UpdateAvailable(val release: GitHubReleaseInfo) : GitHubUpdateState
    data class Downloading(
        val release: GitHubReleaseInfo,
        val progressPercent: Int,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : GitHubUpdateState
    data class ReadyToInstall(val release: GitHubReleaseInfo, val apkFile: File) : GitHubUpdateState
    data class Error(val message: String) : GitHubUpdateState
}

/**
 * Automatic and manual GitHub updater for `aetherischain/ww3-android-wallet`.
 * Checks both `version.json` on `main` and GitHub `/releases/latest`, verifies APK integrity,
 * and launches Android's PackageInstaller via [FileProvider].
 */
object GitHubUpdateManager {
    const val REPO_OWNER = "aetherischain"
    const val REPO_NAME = "ww3-android-wallet"
    const val REPO_WEB_URL = "https://github.com/$REPO_OWNER/$REPO_NAME"
    private const val MANIFEST_URL =
        "https://raw.githubusercontent.com/$REPO_OWNER/$REPO_NAME/main/version.json"
    private const val LATEST_RELEASE_API_URL =
        "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases/latest"

    private const val PREFS_NAME = "ww3_github_updater_prefs"
    private const val KEY_AUTO_CHECK = "auto_check_updates"
    private const val KEY_AUTO_DOWNLOAD = "auto_download_updates"
    private const val KEY_LAST_CHECK_MS = "last_update_check_ms"
    private const val KEY_DISMISSED_CODE = "dismissed_version_code"
    private const val AUTO_CHECK_INTERVAL_MS = 3L * 3600L * 1000L

    private val _state = MutableStateFlow<GitHubUpdateState>(GitHubUpdateState.Idle)
    val state: StateFlow<GitHubUpdateState> = _state.asStateFlow()

    private val _dismissedVersionCode = MutableStateFlow(0)
    val dismissedVersionCode: StateFlow<Int> = _dismissedVersionCode.asStateFlow()

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    fun isAutoCheckEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_AUTO_CHECK, true)

    fun setAutoCheckEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putBoolean(KEY_AUTO_CHECK, enabled)
        }
    }

    fun isAutoDownloadEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_AUTO_DOWNLOAD, true)

    fun setAutoDownloadEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putBoolean(KEY_AUTO_DOWNLOAD, enabled)
        }
    }

    fun dismissUpdateBanner(context: Context, versionCode: Int) {
        _dismissedVersionCode.value = versionCode
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putInt(KEY_DISMISSED_CODE, versionCode)
        }
    }

    fun isUpdateDismissed(context: Context, versionCode: Int): Boolean {
        if (versionCode <= 0) return false
        val stored = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_DISMISSED_CODE, 0)
        if (_dismissedVersionCode.value != stored) _dismissedVersionCode.value = stored
        return stored == versionCode
    }

    suspend fun checkForUpdatesIfDue(context: Context) {
        if (!isAutoCheckEnabled(context)) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastCheck = prefs.getLong(KEY_LAST_CHECK_MS, 0L)
        if (System.currentTimeMillis() - lastCheck < AUTO_CHECK_INTERVAL_MS) return
        checkForUpdates(context, force = false)
    }

    suspend fun checkForUpdates(
        context: Context,
        force: Boolean = true
    ) = withContext(Dispatchers.IO) {
        val currentState = _state.value
        if (currentState is GitHubUpdateState.Downloading || currentState is GitHubUpdateState.Checking) {
            return@withContext
        }
        val appContext = context.applicationContext
        if (force) {
            _dismissedVersionCode.value = 0
            appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
                remove(KEY_DISMISSED_CODE)
            }
        }
        _state.value = GitHubUpdateState.Checking

        val manifestInfo = fetchUrlText(MANIFEST_URL)?.let(::parseVersionManifestJson)
        val releaseInfo = fetchUrlText(LATEST_RELEASE_API_URL, acceptJson = true)?.let(::parseGitHubReleaseJson)

        if (manifestInfo == null && releaseInfo == null) {
            if (force) {
                _state.value = GitHubUpdateState.Error("Nu s-au putut verifica actualizările pe GitHub.")
            } else {
                _state.value = GitHubUpdateState.Idle
            }
            return@withContext
        }

        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putLong(KEY_LAST_CHECK_MS, System.currentTimeMillis())
        }

        val currentCode = BuildConfig.VERSION_CODE
        val currentName = BuildConfig.VERSION_NAME
        val bestUpdate = selectBestUpdate(currentCode, currentName, manifestInfo, releaseInfo)

        if (bestUpdate == null) {
            cleanStaleApkFiles(appContext, keepFileName = null)
            _state.value = GitHubUpdateState.UpToDate(currentName, currentCode)
            return@withContext
        }

        val cachedApk = expectedApkFile(appContext, bestUpdate)
        if (isValidCachedApk(appContext, cachedApk, bestUpdate)) {
            _state.value = GitHubUpdateState.ReadyToInstall(bestUpdate, cachedApk)
            return@withContext
        }

        if (isAutoDownloadEnabled(appContext) && (!isUpdateDismissed(appContext, bestUpdate.versionCode) || force)) {
            downloadUpdate(appContext, bestUpdate)
        } else {
            _state.value = GitHubUpdateState.UpdateAvailable(bestUpdate)
        }
    }

    suspend fun downloadUpdate(
        context: Context,
        release: GitHubReleaseInfo
    ) = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val updatesDir = File(appContext.filesDir, "updates").apply { mkdirs() }
        val targetApk = expectedApkFile(appContext, release)
        val partFile = File(updatesDir, "${targetApk.name}.part")

        if (isValidCachedApk(appContext, targetApk, release)) {
            _state.value = GitHubUpdateState.ReadyToInstall(release, targetApk)
            return@withContext
        }

        runCatching {
            _state.value = GitHubUpdateState.Downloading(release, 0, 0L, release.apkSizeBytes)
            val request = Request.Builder()
                .url(release.apkUrl)
                .header("User-Agent", "WW3Wallet/${BuildConfig.VERSION_NAME}")
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("HTTP ${response.code} la descărcarea APK")
                }
                val body = response.body ?: error("Răspuns gol la descărcarea APK")
                val totalBytes = body.contentLength().takeIf { it > 0L } ?: release.apkSizeBytes
                var downloaded = 0L
                val digest = MessageDigest.getInstance("SHA-256")
                val buf = ByteArray(16 * 1024)

                body.byteStream().use { input ->
                    FileOutputStream(partFile).use { output ->
                        var lastUiMs = 0L
                        while (true) {
                            val read = input.read(buf)
                            if (read <= 0) break
                            output.write(buf, 0, read)
                            digest.update(buf, 0, read)
                            downloaded += read
                            val now = System.currentTimeMillis()
                            if (now - lastUiMs > 180L || (totalBytes > 0L && downloaded >= totalBytes)) {
                                lastUiMs = now
                                val pct = if (totalBytes > 0L) {
                                    ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100)
                                } else {
                                    0
                                }
                                _state.value = GitHubUpdateState.Downloading(release, pct, downloaded, totalBytes)
                            }
                        }
                    }
                }

                if (release.sha256.isNotBlank()) {
                    val actualSha = digest.digest().joinToString("") { "%02x".format(it) }
                    if (!actualSha.equals(release.sha256.trim(), ignoreCase = true)) {
                        partFile.delete()
                        error("Verificarea SHA-256 a pachetului APK a eșuat.")
                    }
                }
            }

            if (!verifyArchivePackage(appContext, partFile, release)) {
                partFile.delete()
                error("Fișierul APK descărcat nu aparține pachetului ${appContext.packageName}.")
            }

            if (targetApk.exists()) targetApk.delete()
            if (!partFile.renameTo(targetApk)) {
                partFile.copyTo(targetApk, overwrite = true)
                partFile.delete()
            }
            cleanStaleApkFiles(appContext, keepFileName = targetApk.name)
            _state.value = GitHubUpdateState.ReadyToInstall(release, targetApk)
        }.onFailure { err ->
            Timber.e(err, "GitHub APK download failed")
            partFile.delete()
            _state.value = GitHubUpdateState.Error(
                err.localizedMessage ?: "Eroare la descărcarea actualizării"
            )
        }
    }

    fun launchApkInstaller(context: Context, apkFile: File): Boolean {
        if (!apkFile.exists()) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            Toast.makeText(
                context,
                "Permite instalarea din sursa WW3 Wallet pentru a aplica actualizarea.",
                Toast.LENGTH_LONG
            ).show()
            runCatching {
                val permIntent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                    data = Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(permIntent)
            }
            return false
        }

        return runCatching {
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
            true
        }.onFailure { err ->
            Timber.e(err, "launchApkInstaller failed")
            Toast.makeText(context, "Nu s-a putut deschide instalatorul: ${err.localizedMessage}", Toast.LENGTH_LONG).show()
        }.getOrDefault(false)
    }

    private fun expectedApkFile(context: Context, release: GitHubReleaseInfo): File {
        val dir = File(context.filesDir, "updates").apply { mkdirs() }
        val safeTag = release.tagName.replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { "latest" }
        return File(dir, "WW3-Wallet-${release.versionCode}-$safeTag.apk")
    }

    private fun isValidCachedApk(context: Context, file: File, release: GitHubReleaseInfo): Boolean {
        if (!file.exists() || file.length() < 1_000_000L) return false
        if (release.sha256.isNotBlank()) {
            val sha = computeFileSha256(file)
            if (!sha.equals(release.sha256.trim(), ignoreCase = true)) return false
        }
        return verifyArchivePackage(context, file, release)
    }

    private fun verifyArchivePackage(context: Context, apkFile: File, release: GitHubReleaseInfo): Boolean {
        return runCatching {
            val pm = context.packageManager
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.PackageInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageArchiveInfo(apkFile.absolutePath, 0)
            }
            info != null &&
                info.packageName == context.packageName &&
                (release.versionCode <= 0 || info.longVersionCode >= release.versionCode.toLong())
        }.getOrDefault(false)
    }

    private fun cleanStaleApkFiles(context: Context, keepFileName: String?) {
        runCatching {
            val dir = File(context.filesDir, "updates")
            dir.listFiles()?.forEach { file ->
                if (file.name != keepFileName) file.delete()
            }
        }
    }

    private fun computeFileSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buf = ByteArray(16 * 1024)
            while (true) {
                val read = input.read(buf)
                if (read <= 0) break
                digest.update(buf, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun fetchUrlText(url: String, acceptJson: Boolean = false): String? = runCatching {
        val builder = Request.Builder()
            .url(url)
            .header("User-Agent", "WW3Wallet/${BuildConfig.VERSION_NAME}")
        if (acceptJson) {
            builder.header("Accept", "application/vnd.github+json")
        }
        httpClient.newCall(builder.build()).execute().use { resp ->
            if (resp.isSuccessful) resp.body?.string() else null
        }
    }.getOrNull()

    internal fun parseVersionManifestJson(rawJson: String): GitHubReleaseInfo? = runCatching {
        val json = JSONObject(rawJson)
        val versionCode = json.optInt("versionCode", 0)
        val versionName = json.optString("versionName").trim()
        val tagName = json.optString("tag").ifBlank { versionName }
        val apkUrl = json.optString("apkUrl").trim()
        if (apkUrl.isBlank() || versionCode <= 0) return@runCatching null
        GitHubReleaseInfo(
            versionCode = versionCode,
            versionName = versionName.ifBlank { tagName },
            tagName = tagName,
            apkUrl = apkUrl,
            apkSizeBytes = json.optLong("apkSizeBytes", 0L),
            sha256 = json.optString("sha256").trim(),
            releaseNotes = json.optString("notes").trim(),
            htmlUrl = json.optString("releaseUrl").ifBlank { REPO_WEB_URL }
        )
    }.getOrNull()

    internal fun parseGitHubReleaseJson(rawJson: String): GitHubReleaseInfo? = runCatching {
        val root = JSONObject(rawJson)
        val tagName = root.optString("tag_name").trim()
        val name = root.optString("name").ifBlank { tagName }
        val body = root.optString("body").trim()
        val htmlUrl = root.optString("html_url").ifBlank { "$REPO_WEB_URL/releases" }
        val assets = root.optJSONArray("assets") ?: return@runCatching null

        var apkUrl = ""
        var apkSize = 0L
        var sha256 = ""
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val assetName = asset.optString("name")
            if (assetName.endsWith(".apk", ignoreCase = true)) {
                apkUrl = asset.optString("browser_download_url").trim()
                apkSize = asset.optLong("size", 0L)
                val digestRaw = asset.optString("digest").trim()
                if (digestRaw.startsWith("sha256:", ignoreCase = true)) {
                    sha256 = digestRaw.substringAfter(':').trim()
                }
                break
            }
        }
        if (apkUrl.isBlank()) return@runCatching null

        val codeMatch = Regex("""versionCode\s*[:=]\s*(\d+)""", RegexOption.IGNORE_CASE).find(body)
        val parsedCode = codeMatch?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
        if (sha256.isBlank()) {
            sha256 = Regex("""sha256\s*[:=]\s*([0-9a-fA-F]{64})""", RegexOption.IGNORE_CASE)
                .find(body)?.groupValues?.getOrNull(1).orEmpty()
        }

        GitHubReleaseInfo(
            versionCode = parsedCode,
            versionName = name,
            tagName = tagName,
            apkUrl = apkUrl,
            apkSizeBytes = apkSize,
            sha256 = sha256,
            releaseNotes = body,
            htmlUrl = htmlUrl
        )
    }.getOrNull()

    internal fun selectBestUpdate(
        currentVersionCode: Int,
        currentVersionName: String,
        manifest: GitHubReleaseInfo?,
        release: GitHubReleaseInfo?
    ): GitHubReleaseInfo? {
        val candidates = listOfNotNull(manifest, release)
            .filter { isNewerVersion(currentVersionCode, currentVersionName, it) }
        if (candidates.isEmpty()) return null
        return candidates.maxWithOrNull(
            compareBy<GitHubReleaseInfo> { it.versionCode }
                .thenBy { extractBetaNumber(it.tagName) ?: extractBetaNumber(it.versionName) ?: 0 }
        )
    }

    internal fun isNewerVersion(
        currentVersionCode: Int,
        currentVersionName: String,
        candidate: GitHubReleaseInfo
    ): Boolean {
        if (candidate.versionCode > 0) {
            return candidate.versionCode > currentVersionCode
        }
        val candSemver = extractSemver(candidate.versionName) ?: extractSemver(candidate.tagName)
        val curSemver = extractSemver(currentVersionName)
        if (candSemver != null && curSemver != null) {
            val cmp = compareSemver(candSemver, curSemver)
            if (cmp != 0) return cmp > 0
        }
        val candBeta = extractBetaNumber(candidate.tagName) ?: extractBetaNumber(candidate.versionName)
        val curBeta = extractBetaNumber(currentVersionName) ?: 1
        return candBeta != null && candBeta > curBeta
    }

    private fun extractSemver(text: String): List<Int>? {
        val match = Regex("""v?(\d+)\.(\d+)(?:\.(\d+))?""").find(text) ?: return null
        return listOf(
            match.groupValues[1].toIntOrNull() ?: 0,
            match.groupValues[2].toIntOrNull() ?: 0,
            match.groupValues.getOrNull(3)?.toIntOrNull() ?: 0
        )
    }

    private fun compareSemver(a: List<Int>, b: List<Int>): Int {
        for (i in 0 until maxOf(a.size, b.size)) {
            val av = a.getOrElse(i) { 0 }
            val bv = b.getOrElse(i) { 0 }
            if (av != bv) return av.compareTo(bv)
        }
        return 0
    }

    private fun extractBetaNumber(text: String): Int? =
        Regex("""beta[-_\s]*(\d+)""", RegexOption.IGNORE_CASE)
            .find(text)?.groupValues?.getOrNull(1)?.toIntOrNull()
}
