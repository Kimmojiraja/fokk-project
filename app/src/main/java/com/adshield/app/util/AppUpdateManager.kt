package com.adshield.app.util

import android.app.Activity
import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.Socket
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SNIHostName
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory
import kotlin.concurrent.thread

object AppUpdateManager {

    private const val VERSION_JSON_URL = "https://raw.githubusercontent.com/fokk-labs/fokknox/main/version.json"
    private const val GITHUB_LATEST_RELEASE_API = "https://api.github.com/repos/fokk-labs/fokknox/releases/latest"
    private const val GITHUB_RELEASES_LIST_API = "https://api.github.com/repos/fokk-labs/fokknox/releases?per_page=10"

    private data class ReleaseCandidate(
        val versionCode: Int,
        val versionName: String,
        val downloadUrl: String,
        val changelog: String
    )

    private fun resolveViaDoh(host: String): String? {
        val endpoints = listOf(
            "https://1.1.1.1/dns-query?name=${java.net.URLEncoder.encode(host, "UTF-8")}&type=A",
            "https://8.8.8.8/resolve?name=${java.net.URLEncoder.encode(host, "UTF-8")}&type=A"
        )
        for (ep in endpoints) {
            var c: HttpURLConnection? = null
            try {
                c = (URL(ep).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 4000; readTimeout = 4000
                    setRequestProperty("Accept", "application/dns-json")
                }
                if (c.responseCode == 200) {
                    val ans = JSONObject(c.inputStream.bufferedReader().use { it.readText() }).optJSONArray("Answer")
                    if (ans != null) {
                        for (i in 0 until ans.length()) {
                            val item = ans.getJSONObject(i)
                            if (item.optInt("type") == 1) {
                                val ip = item.optString("data", "").trim()
                                if (ip.isNotBlank()) return ip
                            }
                        }
                    }
                }
            } catch (_: Exception) {
            } finally {
                runCatching { c?.disconnect() }
            }
        }
        return null
    }

    private fun openWithDohFallback(urlStr: String, connectTimeoutMs: Int, readTimeoutMs: Int, accept: String? = null): HttpURLConnection {
        try {
            val direct = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = connectTimeoutMs
                readTimeout = readTimeoutMs
                instanceFollowRedirects = false
                useCaches = false
                setRequestProperty("User-Agent", "FokkShield-App")
                setRequestProperty("Cache-Control", "no-cache, no-store, max-age=0")
                setRequestProperty("Pragma", "no-cache")
                if (accept != null) setRequestProperty("Accept", accept)
            }
            direct.connect()
            return direct
        } catch (directErr: Exception) {
            val parsed = URL(urlStr)
            if (!parsed.protocol.equals("https", true)) throw directErr
            val ip = resolveViaDoh(parsed.host) ?: throw directErr
            val port = if (parsed.port > 0) parsed.port else 443
            val ipUrl = URL("https", ip, port, parsed.file)
            val baseFactory = SSLSocketFactory.getDefault() as SSLSocketFactory
            val sniFactory = object : SSLSocketFactory() {
                override fun getDefaultCipherSuites() = baseFactory.defaultCipherSuites
                override fun getSupportedCipherSuites() = baseFactory.supportedCipherSuites
                override fun createSocket(s: Socket?, host: String?, p: Int, autoClose: Boolean): Socket {
                    val sock = baseFactory.createSocket(s, parsed.host, p, autoClose) as SSLSocket
                    val params = sock.sslParameters
                    params.serverNames = listOf(SNIHostName(parsed.host))
                    sock.sslParameters = params
                    return sock
                }
                override fun createSocket(h: String?, p: Int) = baseFactory.createSocket(ip, p)
                override fun createSocket(h: String?, p: Int, lh: InetAddress?, lp: Int) = baseFactory.createSocket(ip, p, lh, lp)
                override fun createSocket(h: InetAddress?, p: Int) = baseFactory.createSocket(h, p)
                override fun createSocket(a: InetAddress?, p: Int, la: InetAddress?, lp: Int) = baseFactory.createSocket(a, p, la, lp)
            }
            val conn = (ipUrl.openConnection() as HttpsURLConnection).apply {
                connectTimeout = connectTimeoutMs
                readTimeout = readTimeoutMs
                instanceFollowRedirects = false
                useCaches = false
                sslSocketFactory = sniFactory
                setHostnameVerifier { _, session ->
                    HttpsURLConnection.getDefaultHostnameVerifier().verify(parsed.host, session)
                }
                setRequestProperty("Host", parsed.host)
                setRequestProperty("User-Agent", "FokkShield-App")
                setRequestProperty("Cache-Control", "no-cache, no-store, max-age=0")
                setRequestProperty("Pragma", "no-cache")
                if (accept != null) setRequestProperty("Accept", accept)
            }
            conn.connect()
            return conn
        }
    }

    private fun parseReleaseObject(releaseObj: JSONObject, defaultChangelog: String): ReleaseCandidate? {
        if (releaseObj.optBoolean("draft", false) || releaseObj.optBoolean("prerelease", false)) {
            return null
        }
        val bodyRaw = releaseObj.optString("body", "").trim()
        val bodyJson = runCatching { JSONObject(bodyRaw) }.getOrNull()
        val tagName = releaseObj.optString("tag_name", "")
        val tagVersionCode = parseVersionCodeFromTag(tagName)
        val parsedCode = bodyJson?.optInt("versionCode", 0)?.takeIf { it > 0 }
            ?: tagVersionCode
        if (parsedCode <= 0) return null
        val parsedName = bodyJson?.optString("versionName", "")?.takeIf { it.isNotBlank() }
            ?: tagName.removePrefix("v")
        val parsedLog = bodyJson?.optString("changelog", "")?.takeIf { it.isNotBlank() }
            ?: bodyRaw.ifBlank { defaultChangelog }
        var apkAssetUrl = bodyJson?.optString("downloadUrl", "")?.takeIf { it.startsWith("http") } ?: ""
        val assets = releaseObj.optJSONArray("assets")
        if (assets != null && assets.length() > 0) {
            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                if (asset.optString("name", "").endsWith(".apk", ignoreCase = true)) {
                    val url = asset.optString("browser_download_url", "")
                    if (url.startsWith("https://")) {
                        apkAssetUrl = url
                        break
                    }
                }
            }
        }
        if (apkAssetUrl.isBlank()) return null
        return ReleaseCandidate(parsedCode, parsedName, apkAssetUrl, parsedLog)
    }

    fun checkForUpdates(activity: Activity, manualCheck: Boolean = false) {
        if (!com.adshield.app.BuildConfig.ENABLE_IN_APP_UPDATER) {
            if (manualCheck) {
                activity.runOnUiThread {
                    Toast.makeText(activity, "Updates are managed via Google Play", Toast.LENGTH_SHORT).show()
                }
            }
            return
        }
        val currentCode = getCurrentVersionCode(activity)
        val currentName = getCurrentVersionName(activity)

        thread {
            var latestCode = currentCode
            var latestName = currentName
            var downloadUrl = ""
            var changelog = "General performance improvements and bug fixes."
            var metadataLoaded = false
            var bestCandidate: ReleaseCandidate? = null

            fun considerCandidate(candidate: ReleaseCandidate?) {
                if (candidate == null) return
                metadataLoaded = true
                if (bestCandidate == null || candidate.versionCode > bestCandidate!!.versionCode) {
                    bestCandidate = candidate
                }
            }

            // 1. Check /releases/latest (GitHub's designated Latest release, not just index 0 by created_at)
            try {
                val conn = openWithDohFallback(GITHUB_LATEST_RELEASE_API, 5000, 5000, accept = "application/vnd.github+json")
                try {
                    if (conn.responseCode == 200) {
                        val text = conn.inputStream.bufferedReader().use { it.readText() }
                        considerCandidate(parseReleaseObject(JSONObject(text), changelog))
                    }
                } finally {
                    conn.disconnect()
                }
            } catch (_: Exception) {}

            // 2. Also scan recent releases and keep the one with the highest versionCode
            try {
                val conn = openWithDohFallback(GITHUB_RELEASES_LIST_API, 5000, 5000, accept = "application/vnd.github+json")
                try {
                    if (conn.responseCode == 200) {
                        val text = conn.inputStream.bufferedReader().use { it.readText() }
                        val releasesArray = org.json.JSONArray(text)
                        for (i in 0 until releasesArray.length()) {
                            considerCandidate(parseReleaseObject(releasesArray.getJSONObject(i), changelog))
                        }
                    }
                } finally {
                    conn.disconnect()
                }
            } catch (_: Exception) {}

            bestCandidate?.let {
                latestCode = it.versionCode
                latestName = it.versionName
                downloadUrl = it.downloadUrl
                changelog = it.changelog
            }

            // 3. Also check raw version.json and keep whichever has the higher versionCode
            try {
                val urlWithCache = "$VERSION_JSON_URL?t=${System.currentTimeMillis()}"
                val conn = openWithDohFallback(urlWithCache, 5000, 5000)
                if (conn.responseCode != HttpURLConnection.HTTP_OK) {
                    conn.disconnect()
                    throw IllegalStateException("Version metadata returned HTTP ${conn.responseCode}")
                }
                val text = try {
                    conn.inputStream.bufferedReader().use { it.readText() }
                } finally {
                    conn.disconnect()
                }
                val json = JSONObject(text)
                val rawCode = json.optInt("versionCode", 0)
                val rawUrl = json.optString("downloadUrl", "")
                if (rawCode > 0 && rawUrl.isNotBlank() && (!metadataLoaded || rawCode > latestCode)) {
                    latestCode = rawCode
                    latestName = json.optString("versionName", currentName)
                    downloadUrl = rawUrl
                    changelog = json.optString("changelog", changelog)
                    metadataLoaded = true
                }
            } catch (_: Exception) {}

            activity.runOnUiThread {
                if (activity.isFinishing || activity.isDestroyed) return@runOnUiThread
                if (latestCode > currentCode && downloadUrl.isNotBlank()) {
                    val prefs = activity.getSharedPreferences("fokk_update_prefs", Context.MODE_PRIVATE)
                    val lastPrompt = prefs.getLong("last_prompt_time", 0L)
                    val lastPromptedCode = prefs.getInt("last_prompted_version", 0)
                    val isNewerThanLastPrompt = latestCode > lastPromptedCode
                    val isCoolingDown = !manualCheck && !isNewerThanLastPrompt && (System.currentTimeMillis() - lastPrompt < 12 * 60 * 60 * 1000L)
                    if (!isCoolingDown) {
                        prefs.edit()
                            .putLong("last_prompt_time", System.currentTimeMillis())
                            .putInt("last_prompted_version", latestCode)
                            .apply()
                        showUpdateDialog(activity, latestName, changelog, downloadUrl, latestCode)
                    }
                } else if (manualCheck) {
                    if (downloadUrl.isNotBlank() && latestCode >= currentCode) {
                        AlertDialog.Builder(activity)
                            .setTitle("Installed Version: v$currentName")
                            .setMessage("Current app version: v$currentName (code $currentCode)\nLatest published release: v$latestName (code $latestCode)\n\n$changelog\n\nWould you like to download and install this build?")
                            .setPositiveButton("Download Build") { _, _ ->
                                checkInstallPermissionAndDownload(activity, downloadUrl, latestName, latestCode)
                            }
                            .setNeutralButton("Web Releases") { _, _ ->
                                openReleasesPage(activity)
                            }
                            .setNegativeButton("Close", null)
                            .show()
                    } else if (metadataLoaded) {
                        AlertDialog.Builder(activity)
                            .setTitle("Up to Date: v$currentName")
                            .setMessage("You are already on the latest version (v$currentName, code $currentCode).\nLatest published release: v$latestName (code $latestCode).")
                            .setNeutralButton("Web Releases") { _, _ ->
                                openReleasesPage(activity)
                            }
                            .setNegativeButton("Close", null)
                            .show()
                    } else {
                        Toast.makeText(activity, "Could not check for updates. Check your connection and try again.", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    fun openReleasesPage(activity: Activity) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/fokk-labs/fokknox/releases")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            activity.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(activity, "Could not open browser for releases", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showUpdateDialog(
        activity: Activity,
        newVersion: String,
        notes: String,
        downloadUrl: String,
        expectedVersionCode: Int
    ) {
        if (activity.isFinishing || activity.isDestroyed) return
        AlertDialog.Builder(activity)
            .setTitle("Update Available: FokkNox v$newVersion")
            .setMessage("$notes\n\nWould you like to download and install this update now?")
            .setPositiveButton("Update Now") { _, _ ->
                checkInstallPermissionAndDownload(activity, downloadUrl, newVersion, expectedVersionCode)
            }
            .setNeutralButton("Web Releases") { _, _ ->
                openReleasesPage(activity)
            }
            .setNegativeButton("Later", null)
            .show()
    }

    private fun checkInstallPermissionAndDownload(
        activity: Activity,
        downloadUrl: String,
        newVersion: String,
        expectedVersionCode: Int
    ) {
        if (activity.isFinishing || activity.isDestroyed) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (!activity.packageManager.canRequestPackageInstalls()) {
                AlertDialog.Builder(activity)
                    .setTitle("Allow App Installation")
                    .setMessage("To install direct updates, please allow FokkShield to install apps in Android Settings.")
                    .setPositiveButton("Open Settings") { _, _ ->
                        try {
                            val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                                data = Uri.parse("package:${activity.packageName}")
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            activity.startActivity(intent)
                        } catch (e: Exception) {
                            try {
                                activity.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                })
                            } catch (_: Exception) {
                                openReleasesPage(activity)
                            }
                        }
                    }
                    .setNeutralButton("Web Releases") { _, _ ->
                        openReleasesPage(activity)
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
                return
            }
        }
        startApkDownload(activity, downloadUrl, newVersion, expectedVersionCode)
    }

    fun clearStaleUpdateApks(context: Context) {
        listOfNotNull(context.externalCacheDir, context.cacheDir).forEach { root ->
            val dir = File(root, "updates")
            if (dir.isDirectory) {
                dir.listFiles()?.forEach { file ->
                    if (file.isFile && file.name.endsWith(".apk", ignoreCase = true)) {
                        runCatching { file.delete() }
                    }
                }
            }
        }
    }

    private fun startApkDownload(
        activity: Activity,
        downloadUrl: String,
        newVersion: String,
        expectedVersionCode: Int
    ) {
        if (activity.isFinishing || activity.isDestroyed) return
        val uri = Uri.parse(downloadUrl)
        if (uri.scheme != "https") {
            Toast.makeText(activity, "Update download must use HTTPS", Toast.LENGTH_LONG).show()
            openReleasesPage(activity)
            return
        }

        // Safe programmatic layout compatible with Theme.Material3 (avoids ProgressDialog crashes)
        val density = activity.resources.displayMetrics.density
        val padding = (20 * density).toInt()

        val layout = android.widget.LinearLayout(activity).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(padding, padding / 2, padding, padding / 2)
        }

        val statusLabel = android.widget.TextView(activity).apply {
            text = "Connecting to update server..."
            textSize = 14f
            setTextColor(0xFFE2E8F0.toInt())
        }

        val progressBar = android.widget.ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = false
            max = 100
            progress = 0
            val lp = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = (14 * density).toInt() }
            layoutParams = lp
        }

        layout.addView(statusLabel)
        layout.addView(progressBar)

        var isCancelled = false
        val downloadDialog = AlertDialog.Builder(activity)
            .setTitle("Downloading FokkShield v$newVersion")
            .setView(layout)
            .setCancelable(false)
            .setNegativeButton("Cancel") { d, _ ->
                isCancelled = true
                d.dismiss()
            }
            .create()

        downloadDialog.show()

        thread {
            try {
                var currentUrl = downloadUrl
                var conn: HttpURLConnection
                var redirectCount = 0
                while (true) {
                    if (isCancelled) return@thread
                    conn = openWithDohFallback(currentUrl, 15000, 30000)
                    val code = conn.responseCode
                    if ((code == HttpURLConnection.HTTP_MOVED_TEMP || code == HttpURLConnection.HTTP_MOVED_PERM || code == 307 || code == 308) && redirectCount < 5) {
                        val newLocation = conn.getHeaderField("Location")
                        conn.disconnect()
                        if (!newLocation.isNullOrBlank()) {
                            currentUrl = URL(URL(currentUrl), newLocation).toString()
                            redirectCount++
                            continue
                        }
                    }
                    break
                }

                if (isCancelled) return@thread
                if (conn.responseCode !in 200..299) {
                    throw IllegalStateException("Update server returned HTTP ${conn.responseCode}")
                }
                val contentType = conn.contentType.orEmpty().lowercase()
                if (contentType.contains("text/html") || contentType.contains("application/json")) {
                    throw IllegalStateException("Update server did not return an APK package")
                }

                val fileLength = conn.contentLength
                clearStaleUpdateApks(activity)
                val updateDirectory = File(activity.externalCacheDir ?: activity.cacheDir, "updates")
                if (!updateDirectory.isDirectory && !updateDirectory.mkdirs()) {
                    throw IllegalStateException("Could not create update cache directory")
                }
                val safeVer = newVersion.replace(Regex("[^A-Za-z0-9._-]"), "_")
                val apkFile = File(updateDirectory, "FokkNox_v${safeVer}_${System.currentTimeMillis()}.apk")
                if (apkFile.exists()) apkFile.delete()

                val input = conn.inputStream
                val output = FileOutputStream(apkFile)

                val data = ByteArray(4096)
                var total: Long = 0
                var count: Int

                while (input.read(data).also { count = it } != -1) {
                    if (isCancelled) {
                        output.close()
                        input.close()
                        if (apkFile.exists()) apkFile.delete()
                        return@thread
                    }
                    total += count.toLong()
                    if (fileLength > 0) {
                        val progress = (total * 100 / fileLength).toInt()
                        activity.runOnUiThread {
                            if (!activity.isFinishing && !activity.isDestroyed && downloadDialog.isShowing) {
                                progressBar.progress = progress
                                val mbDone = String.format("%.1f", total / (1024f * 1024f))
                                val mbTotal = String.format("%.1f", fileLength / (1024f * 1024f))
                                statusLabel.text = "Downloaded $progress% ($mbDone MB / $mbTotal MB)"
                            }
                        }
                    }
                    output.write(data, 0, count)
                }

                output.flush()
                output.close()
                input.close()

                if (apkFile.length() < 32 * 1024) {
                    apkFile.delete()
                    throw IllegalStateException("Downloaded update package is incomplete")
                }
                val isZipApk = runCatching {
                    java.io.RandomAccessFile(apkFile, "r").use { raf ->
                        raf.readByte() == 0x50.toByte() && raf.readByte() == 0x4B.toByte()
                    }
                }.getOrDefault(false)
                if (!isZipApk) {
                    apkFile.delete()
                    throw IllegalStateException("Downloaded file is not a valid APK archive")
                }

                validateDownloadedApk(activity, apkFile, expectedVersionCode)

                activity.runOnUiThread {
                    if (!activity.isFinishing && !activity.isDestroyed) {
                        if (downloadDialog.isShowing) downloadDialog.dismiss()
                        promptInstallApk(activity, apkFile)
                    }
                }
            } catch (e: Exception) {
                activity.runOnUiThread {
                    if (!activity.isFinishing && !activity.isDestroyed) {
                        if (downloadDialog.isShowing) downloadDialog.dismiss()
                        AlertDialog.Builder(activity)
                            .setTitle("Update Download Failed")
                            .setMessage("Could not download update package directly: ${e.message ?: "Unknown error"}.\n\nWould you like to open the GitHub Releases page to download the latest APK manually?")
                            .setPositiveButton("Open Web Releases") { _, _ ->
                                openReleasesPage(activity)
                            }
                            .setNegativeButton("Close", null)
                            .show()
                    }
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun validateDownloadedApk(context: Context, apkFile: File, expectedVersionCode: Int) {
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            android.content.pm.PackageManager.GET_SIGNATURES
        }
        val archiveInfo = pm.getPackageArchiveInfo(apkFile.absolutePath, flags)
            ?: run {
                apkFile.delete()
                throw IllegalStateException("Downloaded APK package is corrupted or invalid")
            }
        if (archiveInfo.packageName != context.packageName) {
            apkFile.delete()
            throw IllegalStateException("Package ID mismatch (${archiveInfo.packageName})")
        }
        val archiveCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            archiveInfo.longVersionCode.toInt()
        } else {
            archiveInfo.versionCode
        }
        val currentCode = getCurrentVersionCode(context)
        if (archiveCode < currentCode) {
            apkFile.delete()
            throw IllegalStateException("Downloaded build (code $archiveCode) is older than installed app (code $currentCode)")
        }
        if (expectedVersionCode > currentCode && archiveCode < expectedVersionCode) {
            apkFile.delete()
            throw IllegalStateException("Update server returned stale build (code $archiveCode, expected $expectedVersionCode)")
        }
        // Verify signing certificate matches the installed app so Android won't reject with "package appears to be invalid"
        val installedInfo = runCatching { pm.getPackageInfo(context.packageName, flags) }.getOrNull()
        if (installedInfo != null) {
            val installedSigs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                installedInfo.signingInfo?.apkContentsSigners?.map { it.toCharsString() }?.toSet().orEmpty()
            } else {
                installedInfo.signatures?.map { it.toCharsString() }?.toSet().orEmpty()
            }
            val archiveSigs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                archiveInfo.signingInfo?.apkContentsSigners?.map { it.toCharsString() }?.toSet().orEmpty()
            } else {
                archiveInfo.signatures?.map { it.toCharsString() }?.toSet().orEmpty()
            }
            if (installedSigs.isNotEmpty() && archiveSigs.isNotEmpty() && installedSigs.intersect(archiveSigs).isEmpty()) {
                apkFile.delete()
                throw IllegalStateException("Signing key mismatch with installed app. Uninstall FokkNox once and install the latest build from Web Releases.")
            }
        }
    }

    private fun promptInstallApk(activity: Activity, apkFile: File) {
        try {
            val uri: Uri = FileProvider.getUriForFile(
                activity,
                "${activity.packageName}.provider",
                apkFile
            )

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
            }

            // Explicitly grant URI read permission to all matching package installer handlers
            val resolveInfos = activity.packageManager.queryIntentActivities(intent, 0)
            for (resolveInfo in resolveInfos) {
                val pkg = resolveInfo.activityInfo.packageName
                activity.grantUriPermission(pkg, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            activity.startActivity(intent)
        } catch (e: Exception) {
            AlertDialog.Builder(activity)
                .setTitle("Installer Launch Error")
                .setMessage("Could not open system installer (${e.message}). You can download the latest APK directly from the releases page.")
                .setPositiveButton("Open Releases") { _, _ ->
                    openReleasesPage(activity)
                }
                .setNegativeButton("Close", null)
                .show()
        }
    }

    fun getCurrentVersionCode(context: Context): Int {
        return try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pInfo.longVersionCode.toInt()
            } else {
                @Suppress("DEPRECATION")
                pInfo.versionCode
            }
        } catch (e: Exception) {
            1
        }
    }

    fun getCurrentVersionName(context: Context): String {
        return try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
        } catch (e: Exception) {
            "1.0.0"
        }
    }

    private fun parseVersionCodeFromTag(tag: String): Int {
        return try {
            val clean = tag.removePrefix("v").trim()
            val parts = clean.split(".")
            if (parts.size >= 2) {
                val major = parts[0].toIntOrNull() ?: 0
                val minor = parts[1].toIntOrNull() ?: 0
                val patch = if (parts.size >= 3) parts[2].toIntOrNull() ?: 0 else 0
                major * 100 + minor * 10 + patch
            } else 0
        } catch (_: Exception) { 0 }
    }
}
