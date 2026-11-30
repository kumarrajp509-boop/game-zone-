package com.example.settings.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import com.example.BuildConfig
import com.example.settings.model.DistributionChannel
import com.example.settings.model.RemoteUpdateManifest
import com.example.settings.model.UpdateSecurityValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.Locale

sealed interface UpdateCheckResult {
    data class UpToDate(val manifest: RemoteUpdateManifest) : UpdateCheckResult
    data class UpdateAvailable(val manifest: RemoteUpdateManifest) : UpdateCheckResult
    data class NotConfigured(val channel: DistributionChannel) : UpdateCheckResult
    data class Error(val reason: String) : UpdateCheckResult
}

sealed interface ApkVerificationResult {
    data class Verified(val apkFile: File, val computedSha256: String) : ApkVerificationResult
    data class Failed(val reason: String) : ApkVerificationResult
}

class AppUpdateManager(context: Context) {

    private val appContext = context.applicationContext
    private val updatesDir = File(appContext.cacheDir, "updates")

    fun currentVersionName(): String = BuildConfig.VERSION_NAME

    fun currentVersionCode(): Long = BuildConfig.VERSION_CODE.toLong()

    fun detectDistributionChannel(): DistributionChannel {
        val installer = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                appContext.packageManager.getInstallSourceInfo(appContext.packageName).installingPackageName
            } else {
                @Suppress("DEPRECATION")
                appContext.packageManager.getInstallerPackageName(appContext.packageName)
            }
        }.getOrNull()
        return if (installer == "com.android.vending") {
            DistributionChannel.GOOGLE_PLAY
        } else {
            DistributionChannel.INDEPENDENT
        }
    }

    suspend fun checkForUpdates(manifestUrl: String): UpdateCheckResult = withContext(Dispatchers.IO) {
        val channel = detectDistributionChannel()
        val trimmed = manifestUrl.trim()
        if (trimmed.isEmpty()) {
            return@withContext UpdateCheckResult.NotConfigured(channel)
        }
        if (!UpdateSecurityValidator.isValidSecureHttpsUrl(trimmed)) {
            return@withContext UpdateCheckResult.Error("Update server URL must be a valid public HTTPS URL.")
        }

        runCatching {
            val conn = (URL(trimmed).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                instanceFollowRedirects = false
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "GameZone-Android/${BuildConfig.VERSION_NAME}")
            }
            try {
                val code = conn.responseCode
                if (code !in 200..299) {
                    return@runCatching UpdateCheckResult.Error("Update server returned HTTP $code.")
                }
                val body = conn.inputStream.bufferedReader().use { reader ->
                    val sb = StringBuilder()
                    val buf = CharArray(2048)
                    var total = 0
                    while (true) {
                        val n = reader.read(buf)
                        if (n <= 0) break
                        total += n
                        if (total > 128_000) {
                            return@runCatching UpdateCheckResult.Error("Manifest response exceeded safety size limit.")
                        }
                        sb.append(buf, 0, n)
                    }
                    sb.toString()
                }
                val manifest = parseManifestJson(body)
                    ?: return@runCatching UpdateCheckResult.Error("Invalid update manifest format or insecure download URL.")

                if (manifest.versionCode > currentVersionCode()) {
                    UpdateCheckResult.UpdateAvailable(manifest)
                } else {
                    UpdateCheckResult.UpToDate(manifest)
                }
            } finally {
                conn.disconnect()
            }
        }.getOrElse { err ->
            UpdateCheckResult.Error("Could not reach update server: ${err.localizedMessage ?: "Network unavailable"}")
        }
    }

    suspend fun downloadAndVerifyUpdate(
        manifest: RemoteUpdateManifest,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit,
    ): ApkVerificationResult = withContext(Dispatchers.IO) {
        if (!UpdateSecurityValidator.isValidSecureHttpsUrl(manifest.downloadUrl)) {
            return@withContext ApkVerificationResult.Failed("Download blocked: APK URL must be a valid public HTTPS URL.")
        }

        if (!updatesDir.exists()) updatesDir.mkdirs()
        val safeFilename = "gamezone-release-v${manifest.versionCode}.apk"
        val targetFile = File(updatesDir, safeFilename).canonicalFile
        val baseCanonical = updatesDir.canonicalPath + File.separator
        if (!targetFile.path.startsWith(baseCanonical)) {
            return@withContext ApkVerificationResult.Failed("Invalid download destination path.")
        }

        val downloadResult = runCatching {
            val conn = (URL(manifest.downloadUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15_000
                readTimeout = 30_000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "GameZone-Android/${BuildConfig.VERSION_NAME}")
            }
            try {
                val code = conn.responseCode
                if (code !in 200..299) {
                    return@runCatching ApkVerificationResult.Failed("Download failed with HTTP $code.")
                }
                val total = conn.contentLengthLong.coerceAtLeast(0L)
                val digest = MessageDigest.getInstance("SHA-256")
                var downloaded = 0L

                BufferedInputStream(conn.inputStream).use { input ->
                    FileOutputStream(targetFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            digest.update(buffer, 0, read)
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (downloaded > 300L * 1024L * 1024L) {
                                throw IllegalStateException("APK size exceeded 300 MB safety cap.")
                            }
                            onProgress(downloaded, total)
                        }
                    }
                }
                val computedSha256 = digest.digest().joinToString("") { "%02x".format(it) }
                verifyDownloadedApk(targetFile, manifest, computedSha256)
            } finally {
                conn.disconnect()
            }
        }.getOrElse { err ->
            targetFile.delete()
            ApkVerificationResult.Failed("Download error: ${err.localizedMessage ?: "Network interrupted"}")
        }

        if (downloadResult is ApkVerificationResult.Failed) {
            runCatching { targetFile.delete() }
        }
        downloadResult
    }

    private fun verifyDownloadedApk(
        apkFile: File,
        manifest: RemoteUpdateManifest,
        computedSha256: String,
    ): ApkVerificationResult {
        // 1. Verify SHA-256 checksum against manifest when provided
        if (manifest.sha256.isNotBlank()) {
            if (!UpdateSecurityValidator.isValidSha256Hex(manifest.sha256)) {
                return ApkVerificationResult.Failed("Manifest SHA-256 checksum is malformed.")
            }
            if (!UpdateSecurityValidator.constantTimeEquals(computedSha256, manifest.sha256)) {
                return ApkVerificationResult.Failed("Integrity check failed: APK SHA-256 checksum mismatch.")
            }
        }

        // 2. Verify APK package name, version upgrade, and publisher digital signing certificate
        val pm = appContext.packageManager
        val archiveInfo: PackageInfo = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.GET_SIGNING_CERTIFICATES)
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.GET_SIGNATURES)
            }
        }.getOrNull() ?: return ApkVerificationResult.Failed("Downloaded file is not a valid Android APK package.")

        if (archiveInfo.packageName != appContext.packageName) {
            return ApkVerificationResult.Failed("Package mismatch: APK does not belong to GAME ZONE.")
        }

        val archiveVersionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            archiveInfo.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            archiveInfo.versionCode.toLong()
        }
        if (archiveVersionCode <= currentVersionCode()) {
            return ApkVerificationResult.Failed("Downgrade blocked: APK version ($archiveVersionCode) is not newer than installed version.")
        }

        val installedCerts = extractSigningCertDigests(getInstalledPackageInfo(pm))
        val archiveCerts = extractSigningCertDigests(archiveInfo)
        if (installedCerts.isNotEmpty() && archiveCerts.isNotEmpty()) {
            val matchesPublisherKey = installedCerts.any { it in archiveCerts }
            if (!matchesPublisherKey) {
                return ApkVerificationResult.Failed("Digital signature mismatch: APK was not signed with the official GAME ZONE key.")
            }
        }

        return ApkVerificationResult.Verified(apkFile, computedSha256)
    }

    private fun getInstalledPackageInfo(pm: PackageManager): PackageInfo? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pm.getPackageInfo(appContext.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(appContext.packageName, PackageManager.GET_SIGNATURES)
        }
    }.getOrNull()

    private fun extractSigningCertDigests(info: PackageInfo?): Set<String> {
        if (info == null) return emptySet()
        val rawCerts = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = info.signingInfo ?: return emptySet()
            if (signingInfo.hasMultipleSigners()) signingInfo.apkContentsSigners else signingInfo.signingCertificateHistory
        } else {
            @Suppress("DEPRECATION")
            info.signatures
        } ?: return emptySet()

        val md = MessageDigest.getInstance("SHA-256")
        return rawCerts.map { sig ->
            md.digest(sig.toByteArray()).joinToString("") { "%02x".format(it) }.lowercase(Locale.US)
        }.toSet()
    }

    /**
     * Launches the supported, Google-Play-policy-compliant installation or Play Store handoff.
     * Never silently installs APKs and never pretends an update is installed.
     */
    fun launchSupportedInstallHandoff(manifest: RemoteUpdateManifest?): Boolean {
        val channel = detectDistributionChannel()
        return if (channel == DistributionChannel.GOOGLE_PLAY || manifest == null) {
            openPlayStoreListing()
        } else {
            // Open verified HTTPS release URL via system browser / supported Android handler
            if (!UpdateSecurityValidator.isValidSecureHttpsUrl(manifest.downloadUrl)) return false
            runCatching {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(manifest.downloadUrl)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                appContext.startActivity(intent)
                true
            }.getOrDefault(false)
        }
    }

    fun openPlayStoreListing(): Boolean {
        val pkg = appContext.packageName
        return runCatching {
            val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            appContext.startActivity(marketIntent)
            true
        }.getOrElse {
            runCatching {
                val webIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=$pkg"),
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                appContext.startActivity(webIntent)
                true
            }.getOrDefault(false)
        }
    }

    companion object {
        fun parseManifestJson(rawJson: String): RemoteUpdateManifest? = runCatching {
            val obj = JSONObject(rawJson)
            val versionCode = obj.optLong("versionCode", -1L)
            val versionName = obj.optString("versionName", "").trim()
            val downloadUrl = obj.optString("downloadUrl", "").trim()
            val sha256 = obj.optString("sha256", "").trim()
            val releaseDate = obj.optString("releaseDate", "").trim()
            val description = obj.optString("description", "").trim()
            val whatsNewArr = obj.optJSONArray("whatsNew")
            val whatsNew = buildList {
                if (whatsNewArr != null) {
                    for (i in 0 until whatsNewArr.length()) {
                        val line = whatsNewArr.optString(i, "").trim()
                        if (line.isNotEmpty()) add(line)
                    }
                }
            }
            if (versionCode <= 0L || versionName.isEmpty()) return null
            if (!UpdateSecurityValidator.isValidSecureHttpsUrl(downloadUrl)) return null
            if (sha256.isNotEmpty() && !UpdateSecurityValidator.isValidSha256Hex(sha256)) return null

            RemoteUpdateManifest(
                versionCode = versionCode,
                versionName = versionName,
                downloadUrl = downloadUrl,
                sha256 = sha256,
                releaseDate = releaseDate.ifBlank { SettingsStorage.todayDate() },
                description = description.ifBlank { "Performance, stability, and new gameplay improvements." },
                whatsNew = whatsNew,
            )
        }.getOrNull()
    }
}
