package com.github.avbox.osc.ui.settings

import com.github.avbox.osc.data.settings.DanmuSettingsSnapshot
import android.content.Intent
import com.github.avbox.osc.danmu.LogVarAdminActivity
import com.github.avbox.osc.data.settings.DanmuSettingsStore
import com.github.avbox.osc.util.AppContextHolder

internal fun DanmuSettingsSnapshot.toUi(): DanmuSettingsUi = DanmuSettingsUi(
    open = open,
    maxLine = maxLine,
    speed = speed,
    alpha = alpha,
    sizeScale = sizeScale,
    randomColor = randomColor,
    api = api,
    localEnabled = localEnabled,
)

internal fun danmuSettingsActions(): DanmuSettingsActions = DanmuSettingsActions(
    setOpen = DanmuSettingsStore::setOpen,
    setMaxLine = DanmuSettingsStore::setMaxLine,
    setSpeed = DanmuSettingsStore::setSpeed,
    setAlpha = DanmuSettingsStore::setAlpha,
    setSizeScale = DanmuSettingsStore::setSizeScale,
    setRandomColor = DanmuSettingsStore::setRandomColor,
    setApi = DanmuSettingsStore::setApi,
    openLocalAdmin = {
        AppContextHolder.context()?.let { context ->
            val intent = Intent(context, LogVarAdminActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
        Unit
    },
)
