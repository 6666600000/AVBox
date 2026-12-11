package com.github.avbox.osc.update

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import com.github.avbox.osc.R
import com.github.avbox.osc.net.HttpClients
import com.github.avbox.osc.util.AppLog
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONObject

object AppUpdater {

    private const val LATEST_RELEASE_URL =
        "https://api.github.com/repos/6666600000/AVBox/releases/latest"
    private const val BASE_VERSION_CODE = 44

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var checking = false

    var activityRef: java.lang.ref.WeakReference<Activity>? = null

    fun checkFromSettings() {
        activityRef?.get()?.let { check(it, manual = true) }
    }

    fun versionTextFromSettings(): String =
        activityRef?.get()?.let { versionText(it) } ?: ""

    fun currentBuild(activity: Activity): Int {
        val info = activity.packageManager.getPackageInfo(activity.packageName, 0)
        @Suppress("DEPRECATION")
        return (info.versionCode - BASE_VERSION_CODE).coerceAtLeast(0)
    }

    fun versionText(activity: Activity): String {
        val info = activity.packageManager.getPackageInfo(activity.packageName, 0)
        return info.versionName ?: ""
    }

    fun check(activity: Activity, manual: Boolean) {
        if (checking) return
        checking = true
        scope.launch {
            val release = try {
                withContext(Dispatchers.IO) { fetchLatest() }
            } catch (e: Exception) {
                AppLog.e("AppUpdater", e)
                null
            }
            checking = false
            if (activity.isFinishing || activity.isDestroyed) return@launch
            if (release == null) {
                if (manual) toast(activity, R.string.update_check_failed)
                return@launch
            }
            if (release.build <= currentBuild(activity)) {
                if (manual) toast(activity, R.string.update_latest)
                return@launch
            }
            showUpdateDialog(activity, release)
        }
    }

    private data class Release(val build: Int, val name: String, val apkUrl: String)

    private fun fetchLatest(): Release? {
        val client = HttpClients.defaultClient ?: return null
        val request = Request.Builder()
            .url(LATEST_RELEASE_URL)
            .header("Accept", "application/vnd.github+json")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val body = response.body?.string() ?: return null
            val json = JSONObject(body)
            val tag = json.optString("tag_name")
            val build = tag.substringAfterLast('-').toIntOrNull() ?: return null
            val assets = json.optJSONArray("assets") ?: return null
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                if (asset.optString("name").endsWith(".apk", ignoreCase = true)) {
                    return Release(
                        build = build,
                        name = json.optString("name", tag),
                        apkUrl = asset.optString("browser_download_url"),
                    )
                }
            }
            return null
        }
    }

    private fun showUpdateDialog(activity: Activity, release: Release) {
        AlertDialog.Builder(activity)
            .setTitle(R.string.update_available_title)
            .setMessage(activity.getString(R.string.update_available_message, release.name))
            .setPositiveButton(R.string.update_now) { _, _ -> download(activity, release) }
            .setNegativeButton(R.string.update_later, null)
            .show()
    }

    private fun download(activity: Activity, release: Release) {
        val progress = AlertDialog.Builder(activity)
            .setTitle(R.string.update_downloading)
            .setMessage("0%")
            .setCancelable(false)
            .show()
        scope.launch {
            val file = try {
                withContext(Dispatchers.IO) {
                    val client = HttpClients.defaultClient ?: return@withContext null
                    val target = File(activity.cacheDir, "OneBox-update.apk")
                    val request = Request.Builder().url(release.apkUrl).build()
                    client.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) return@withContext null
                        val body = response.body ?: return@withContext null
                        val total = body.contentLength()
                        var copied = 0L
                        body.byteStream().use { input ->
                            target.outputStream().use { output ->
                                val buffer = ByteArray(64 * 1024)
                                while (true) {
                                    val read = input.read(buffer)
                                    if (read < 0) break
                                    output.write(buffer, 0, read)
                                    copied += read
                                    if (total > 0) {
                                        val percent = (copied * 100 / total).toInt()
                                        withContext(Dispatchers.Main) {
                                            progress.setMessage("$percent%")
                                        }
                                    }
                                }
                            }
                        }
                    }
                    target
                }
            } catch (e: Exception) {
                AppLog.e("AppUpdater", e)
                null
            }
            progress.dismiss()
            if (file == null || !file.exists() || file.length() == 0L) {
                toast(activity, R.string.update_download_failed)
                return@launch
            }
            install(activity, file)
        }
    }

    private fun install(activity: Activity, file: File) {
        val uri = FileProvider.getUriForFile(
            activity,
            "${activity.packageName}.fileprovider",
            file,
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        activity.startActivity(intent)
    }

    private fun toast(activity: Activity, resId: Int) {
        Toast.makeText(activity, resId, Toast.LENGTH_SHORT).show()
    }
}
