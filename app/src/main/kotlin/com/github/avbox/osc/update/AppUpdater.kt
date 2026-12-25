package com.github.avbox.osc.update

import android.app.Activity
import android.content.Intent
import android.view.ViewGroup
import com.github.avbox.osc.ui.platform.PlatformToast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.github.avbox.osc.ui.components.AVBoxAlertDialog
import com.github.avbox.osc.ui.components.AVBoxDialog
import com.github.avbox.osc.ui.settings.AppThemeHost
import com.github.avbox.osc.R
import com.github.avbox.osc.net.HttpClients
import com.github.avbox.osc.util.AppLog
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Request
import org.json.JSONObject
import com.github.avbox.osc.ui.md3.LinearProgressIndicator
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.TextButton
import java.util.concurrent.atomic.AtomicReference

object AppUpdater {

    private const val LATEST_RELEASE_URL =
        "https://api.github.com/repos/6666600000/AVBox/releases/latest"
    private const val RELEASES_URL =
        "https://api.github.com/repos/6666600000/AVBox/releases?per_page=30"
    private const val DEV_TAG_PREFIX = "onebox-dev-"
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
                withContext(Dispatchers.IO) { fetchLatest(isDevChannel(activity)) }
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

    private data class Release(val build: Int, val name: String, val notes: String, val apkUrl: String)

    // 双通道：main 正式版只跟 /releases/latest（GitHub 自动跳过
    // pre-release）；分支构建 versionName 带 -dev 后缀，只跟
    // onebox-dev-* pre-release。两条线互不推送，版本号共用构建
    // 序号全局递增，互覆盖安装保留数据。
    private fun isDevChannel(activity: Activity): Boolean =
        versionText(activity).endsWith("-dev")

    private fun fetchLatest(devChannel: Boolean): Release? {
        val client = HttpClients.defaultClient ?: return null
        val request = Request.Builder()
            .url(if (devChannel) RELEASES_URL else LATEST_RELEASE_URL)
            .header("Accept", "application/vnd.github+json")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val body = response.body?.string() ?: return null
            if (!devChannel) return parseRelease(JSONObject(body))
            val releases = org.json.JSONArray(body)
            for (i in 0 until releases.length()) {
                val json = releases.optJSONObject(i) ?: continue
                if (!json.optBoolean("prerelease")) continue
                if (!json.optString("tag_name").startsWith(DEV_TAG_PREFIX)) continue
                return parseRelease(json)
            }
            return null
        }
    }

    private fun parseRelease(json: JSONObject): Release? {
        val tag = json.optString("tag_name")
        val build = tag.substringAfterLast('-').toIntOrNull() ?: return null
        val assets = json.optJSONArray("assets") ?: return null
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            if (asset.optString("name").endsWith(".apk", ignoreCase = true)) {
                return Release(
                    build = build,
                    name = json.optString("name", tag),
                    notes = json.optString("body").trim(),
                    apkUrl = asset.optString("browser_download_url"),
                )
            }
        }
        return null
    }

    private fun showUpdateDialog(activity: Activity, release: Release) {
        showComposeOverlay(activity) { overlay ->
            AVBoxAlertDialog(
                title = stringResource(R.string.update_available_title),
                summary = if (release.notes.isEmpty()) {
                    activity.getString(R.string.update_available_message, release.name)
                } else {
                    activity.getString(R.string.update_available_message, release.name) +
                        "\n\n" + release.notes
                },
                confirmText = stringResource(R.string.update_now),
                // 回调均在官方退场动画结束后触发（宿主
                // dismissThen/onDismissFinished 语义），此时
                // 摘除挂载层不截断动画。
                onConfirm = {
                    overlay.dismiss()
                    download(activity, release)
                },
                dismissText = stringResource(R.string.update_later),
                onDismiss = { overlay.dismiss() },
                onDismissRequest = { overlay.dismiss() },
            )
        }
    }

    /**
     * 单层挂载：ComposeView 直接挂到 Activity decor 顶层，
     * AVBoxAlertDialog/AVBoxDialog 内部的官方 Md3Dialog
     * （scrim+面板+预测返回）是唯一弹窗层。不再套原生
     * android.app.Dialog 窗口——旧形态是原生窗口（透明全屏）
     * 里再渲染一层 Md3Dialog，双层窗口/scrim/返回语义
     * 叠加。返回键由 Md3Dialog 的 NavigationBackHandler
     * 与宿主 PlatformBackHandler 经 Activity dispatcher 承担，
     * 与页内弹窗一致。
     */
    private class ComposeOverlay(private val view: ComposeView) {
        fun dismiss() {
            (view.parent as? ViewGroup)?.removeView(view)
            view.disposeComposition()
        }
    }

    private fun showComposeOverlay(
        activity: Activity,
        content: @Composable (ComposeOverlay) -> Unit,
    ): ComposeOverlay {
        lateinit var overlay: ComposeOverlay
        val view = ComposeView(activity).apply {
            if (activity is ComponentActivity) {
                setViewTreeLifecycleOwner(activity)
                setViewTreeViewModelStoreOwner(activity)
                setViewTreeSavedStateRegistryOwner(activity)
            }
            setContent {
                AppThemeHost(manageStatusBarIcons = false) {
                    content(overlay)
                }
            }
        }
        overlay = ComposeOverlay(view)
        (activity.window.decorView as ViewGroup).addView(
            view,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            ),
        )
        return overlay
    }

    private fun download(activity: Activity, release: Release) {
        val percentState = mutableIntStateOf(0)
        val callRef = AtomicReference<Call?>(null)
        var job: Job? = null
        var cancelled = false
        val progress = showProgressDialog(activity, percentState) {
            // 取消钮/返回/点外同走此路：先断 OkHttp Call
            // （阻塞 read 不吃协程取消），再取消协程。
            cancelled = true
            callRef.get()?.cancel()
            job?.cancel()
        }
        job = scope.launch {
            val file = try {
                withContext(Dispatchers.IO) {
                    val client = HttpClients.defaultClient ?: return@withContext null
                    val target = File(activity.cacheDir, "OneBox-update.apk")
                    val request = Request.Builder().url(release.apkUrl).build()
                    val call = client.newCall(request)
                    callRef.set(call)
                    call.execute().use { response ->
                        if (!response.isSuccessful) return@withContext null
                        val body = response.body ?: return@withContext null
                        val total = body.contentLength()
                        var copied = 0L
                        body.byteStream().use { input ->
                            target.outputStream().use { output ->
                                val buffer = ByteArray(64 * 1024)
                                while (true) {
                                    ensureActive()
                                    val read = input.read(buffer)
                                    if (read < 0) break
                                    output.write(buffer, 0, read)
                                    copied += read
                                    if (total > 0) {
                                        val percent = (copied * 100 / total).toInt()
                                        withContext(Dispatchers.Main) {
                                            percentState.intValue = percent
                                        }
                                    }
                                }
                            }
                        }
                    }
                    target
                }
            } catch (e: CancellationException) {
                // 用户取消：删半成品、静默收尾，不报下载失败。
                File(activity.cacheDir, "OneBox-update.apk").delete()
                progress.dismiss()
                return@launch
            } catch (e: Exception) {
                if (cancelled) {
                    File(activity.cacheDir, "OneBox-update.apk").delete()
                    progress.dismiss()
                    return@launch
                }
                AppLog.e("AppUpdater", e)
                null
            }
            progress.dismiss()
            if (cancelled) {
                File(activity.cacheDir, "OneBox-update.apk").delete()
                return@launch
            }
            if (file == null || !file.exists() || file.length() == 0L) {
                toast(activity, R.string.update_download_failed)
                return@launch
            }
            install(activity, file)
        }
    }

    private fun showProgressDialog(
        activity: Activity,
        percentState: MutableIntState,
        onCancel: () -> Unit,
    ): ComposeOverlay {
        // MD3 进度对话框带取消 action：footer 右对齐 TextButton；
        // 返回/点外同样取消（dismissible=true，onDismissRequest
        // 走 onCancel），不再不可关闭无取消。
        return showComposeOverlay(activity) { overlay ->
            val percent by percentState
            AVBoxDialog(
                onDismissRequest = {
                    onCancel()
                    overlay.dismiss()
                },
                dismissible = true,
                title = stringResource(R.string.update_downloading),
                footerContent = {
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End,
                    ) {
                        TextButton(
                            text = stringResource(R.string.common_cancel),
                            onClick = {
                                onCancel()
                                overlay.dismiss()
                            },
                        )
                    }
                },
            ) {
                Column {
                    // 官方默认：高 6dp、primary/secondaryContainer；
                    // 总长未知（percent 恒 0）时不定式。
                    if (percent > 0) {
                        LinearProgressIndicator(
                            progress = { percent / 100f },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "$percent%",
                        style = com.github.avbox.osc.ui.md3.Md3Theme.textStyles.labelMedium
                            .copy(fontFeatureSettings = "tnum"),
                    )
                }
            }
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
        PlatformToast.show(activity.getString(resId))
    }
}
