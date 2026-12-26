package com.github.avbox.osc.util

/**
 * 播放倍速档位单源（第33条）：底栏倍速菜单、参数面板、
 * 默认倍速设置共用同一档位表，禁各处复制。
 * 现码口径：倍速按片持久化在 VodInfo.playerCfg 的 "sp"，
 * 手动改倍速只写该片配置、不回写全局默认；默认倍速仅在
 * 该片无 "sp" 时作为开播初值填入。
 */
object PlaybackSpeed {

    val OPTIONS: List<Float> = listOf(0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f, 3.0f)

    const val DEFAULT: Float = 1.0f

    /** 非档位值（脏数据/旧版本）归一回 1.0x。 */
    fun normalize(value: Float): Float =
        if (value in OPTIONS) value else DEFAULT

    fun indexOf(value: Float): Int =
        OPTIONS.indexOf(normalize(value))
}
