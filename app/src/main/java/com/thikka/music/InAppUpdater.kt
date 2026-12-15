package com.thikka.music

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class UpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val changelog: String
)

object InAppUpdater {

    const val VERSION_JSON_URL =
        "https://raw.githubusercontent.com/theekhanas-png/thikka-music/main/version.json"

    fun getCurrentVersionCode(context: Context): Long {
        return try {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                info.versionCode.toLong()
            }
        } catch (_: Exception) {
            1L
        }
    }

    fun getCurrentVersionName(context: Context): String {
        return try {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            info.versionName ?: "0.4.0"
        } catch (_: Exception) {
            "0.4.0"
        }
    }

    fun checkForUpdate(
        context: Context,
        onResult: (updateAvailable: Boolean, info: UpdateInfo?, error: String?) -> Unit
    ) {
        Thread {
            try {
                HttpURLConnection.setFollowRedirects(true)
                val conn = (URL(VERSION_JSON_URL).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    instanceFollowRedirects = true
                    connectTimeout = 10000
                    readTimeout = 10000
                    setRequestProperty("User-Agent", "ThikkaMusic-Updater")
                }
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                conn.disconnect()

                val json = JSONObject(body)
                val remoteCode = json.optInt("versionCode", 0)
                val remoteName = json.optString("versionName", "")
                val apkUrl = json.optString("apkUrl", "")
                val changelog = json.optString("changelog", "")

                val info = UpdateInfo(
                    versionCode = remoteCode,
                    versionName = remoteName,
                    apkUrl = apkUrl,
                    changelog = changelog
                )

                val currentCode = getCurrentVersionCode(context)
                val hasUpdate = remoteCode > currentCode && apkUrl.isNotBlank()

                (context as? Activity)?.runOnUiThread {
                    onResult(hasUpdate, info, null)
                } ?: onResult(hasUpdate, info, null)
            } catch (e: Exception) {
                (context as? Activity)?.runOnUiThread {
                    onResult(false, null, e.message ?: "Failed to check update")
                } ?: onResult(false, null, e.message ?: "Failed to check update")
            }
        }.start()
    }

    fun downloadAndInstallApk(
        context: Context,
        apkUrl: String,
        onProgress: (Int) -> Unit,
        onError: (String) -> Unit
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (!context.packageManager.canRequestPackageInstalls()) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                ).apply {
                    if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                onError("Please allow 'Install unknown apps' for Thikka Music and tap Install again.")
                return
            }
        }

        Thread {
            try {
                HttpURLConnection.setFollowRedirects(true)
                val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
                val apkFile = File(updatesDir, "thikka_music_update.apk")
                if (apkFile.exists()) {
                    apkFile.delete()
                }

                val conn = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    instanceFollowRedirects = true
                    connectTimeout = 15000
                    readTimeout = 30000
                    setRequestProperty("User-Agent", "ThikkaMusic-Updater")
                }
                conn.connect()

                if (conn.responseCode !in 200..299) {
                    val code = conn.responseCode
                    conn.disconnect()
                    throw IllegalStateException("Download failed (HTTP $code)")
                }

                val totalBytes = conn.contentLengthLong
                var downloadedBytes = 0L

                conn.inputStream.use { input ->
                    FileOutputStream(apkFile).use { output ->
                        val buffer = ByteArray(16384)
                        var lastPct = -1
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloadedBytes += read
                            if (totalBytes > 0) {
                                val pct = ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
                                if (pct != lastPct) {
                                    lastPct = pct
                                    (context as? Activity)?.runOnUiThread { onProgress(pct) }
                                }
                            } else {
                                val indeterminatePct = ((downloadedBytes / 100_000L).toInt()).coerceIn(1, 95)
                                if (indeterminatePct != lastPct) {
                                    lastPct = indeterminatePct
                                    (context as? Activity)?.runOnUiThread { onProgress(indeterminatePct) }
                                }
                            }
                        }
                        output.flush()
                    }
                }
                conn.disconnect()

                if (!apkFile.exists() || apkFile.length() < 100_000L) {
                    throw IllegalStateException("Downloaded APK file is incomplete or invalid.")
                }

                val apkUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    apkFile
                )

                val installIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(apkUri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    if (context !is Activity) {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                }

                (context as? Activity)?.runOnUiThread {
                    onProgress(100)
                    context.startActivity(installIntent)
                } ?: run {
                    onProgress(100)
                    context.startActivity(installIntent)
                }
            } catch (e: Exception) {
                (context as? Activity)?.runOnUiThread {
                    onError(e.message ?: "Download failed")
                } ?: onError(e.message ?: "Download failed")
            }
        }.start()
    }
}
