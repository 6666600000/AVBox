package com.github.avbox.osc.data.settings

import com.github.avbox.osc.util.DefaultThemeSecondarySeedArgb
import com.github.avbox.osc.util.DefaultThemeSeedArgb
import com.github.avbox.osc.util.KV
import com.github.avbox.osc.util.KVKeys
import com.github.avbox.osc.util.ThemeContrast
import com.github.avbox.osc.util.ThemeMode
import com.github.avbox.osc.util.ThemeSource
import com.github.avbox.osc.util.ThemeSpecVersion
import kotlinx.coroutines.flow.StateFlow

/**
 * 主题设置快照（MD3 纯规范版批 1）：source 默认 SYSTEM（官方
 * 默认动态取色；KV 已有存量值不迁移，读到什么用什么），
 * contrast 三档（标准/中/高）。纯黑档已删除（非官方形态），
 * 旧 KV 键不再注册/读取，存量值成孤儿键无副作用。
 * styleName 配色风格（默认保真 Fidelity，存量值保留不迁移），
 * specVersion 色彩规范（默认 SPEC_2021）；切规范后当前风格
 * 不可用时自动切该规范默认风格并持久化（2021→Fidelity、
 * 2025→TonalSpot、2026→Cmf，用户 2026-12-26 裁决）；
 * secondarySeedArgb 次种子色（仅 CMF 双种子消费，默认
 * 设计稿 tertiary 青 #0B7E9C）；风格/规范/种子仅自定义配色
 * （source=CUSTOM）时生效，主题本体与海报取色同消费。
 */
data class ThemeSettingsSnapshot(
    val source: Int = ThemeSource.SYSTEM,
    val mode: Int = ThemeMode.FOLLOW_SYSTEM,
    val seedArgb: Int = DefaultThemeSeedArgb,
    val styleName: String = "Fidelity",
    val contrast: Int = ThemeContrast.STANDARD,
    val specVersion: Int = ThemeSpecVersion.SPEC_2021,
    val secondarySeedArgb: Int = DefaultThemeSecondarySeedArgb,
) {

    fun isDark(systemDark: Boolean): Boolean = when (mode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        else -> systemDark
    }
}

object ThemeSettingsStore {

    private val slot = SettingsSlot(load())

    val state: StateFlow<ThemeSettingsSnapshot> = slot.state

    val current: ThemeSettingsSnapshot
        get() = slot.current

    fun setSource(value: Int) =
        slot.set(
            persist = { KV.put(KVKeys.THEME_SOURCE, it.source) },
            transform = { it.copy(source = value) },
        )

    fun setMode(value: Int) =
        slot.set(
            persist = { KV.put(KVKeys.THEME_MODE, it.mode) },
            transform = { it.copy(mode = value) },
        )

    fun setSeed(value: Int) =
        slot.set(
            persist = { KV.put(KVKeys.THEME_SEED, it.seedArgb) },
            transform = { it.copy(seedArgb = value) },
        )

    fun setStyle(value: String) =
        slot.set(
            persist = { KV.put(KVKeys.THEME_PALETTE_STYLE, it.styleName) },
            transform = { it.copy(styleName = value) },
        )

    fun setContrast(value: Int) =
        slot.set(
            persist = { KV.put(KVKeys.THEME_CONTRAST, it.contrast) },
            transform = { it.copy(contrast = value) },
        )

    fun setSpecVersion(value: Int) {
        val normalized = ThemeSpecVersion.normalize(value)
        val styleSwitched = !ThemeSpecVersion.isStyleSupported(normalized, current.styleName)
        slot.set(
            persist = {
                KV.put(KVKeys.THEME_SPEC_VERSION, it.specVersion)
                if (styleSwitched) KV.put(KVKeys.THEME_PALETTE_STYLE, it.styleName)
            },
            transform = {
                it.copy(
                    specVersion = normalized,
                    styleName = if (styleSwitched) {
                        ThemeSpecVersion.defaultStyleName(normalized)
                    } else {
                        it.styleName
                    },
                )
            },
        )
    }

    fun setSecondarySeed(value: Int) =
        slot.set(
            persist = { KV.put(KVKeys.THEME_SECONDARY_SEED, it.secondarySeedArgb) },
            transform = { it.copy(secondarySeedArgb = value) },
        )

    internal fun reloadForTest() = slot.reload { load() }

    private fun load(): ThemeSettingsSnapshot {
        val storedSpec = ThemeSpecVersion.normalize(
            KV.get(KVKeys.THEME_SPEC_VERSION, ThemeSpecVersion.SPEC_2021),
        )
        val storedStyle = KV.get(KVKeys.THEME_PALETTE_STYLE, "Fidelity")
        // 存量迁移：旧版可选 SPEC_2026+非 CMF，但算法实际按
        // 2025（四种真支持风格）或 2021（其余五种）生成。
        // 降回实际生效规范、保留原风格，颜色与迁移前一致，
        // 不擅自把用户风格换成 CMF。其余不合法组合（如
        // 2021/2025+CMF）读时纠到该规范默认风格，与
        // setSpecVersion 自动切换同口径，避免菜单无选中项。
        val specVersion = if (
            storedSpec == ThemeSpecVersion.SPEC_2026 && storedStyle != "Cmf"
        ) {
            if (storedStyle in ThemeSpecVersion.SPEC_2025_STYLE_NAMES) {
                ThemeSpecVersion.SPEC_2025
            } else {
                ThemeSpecVersion.SPEC_2021
            }
        } else {
            storedSpec
        }
        return ThemeSettingsSnapshot(
            source = KV.get(KVKeys.THEME_SOURCE, ThemeSource.SYSTEM),
            mode = KV.get(KVKeys.THEME_MODE, ThemeMode.FOLLOW_SYSTEM),
            seedArgb = KV.get(KVKeys.THEME_SEED, DefaultThemeSeedArgb),
            styleName = if (ThemeSpecVersion.isStyleSupported(specVersion, storedStyle)) {
                storedStyle
            } else {
                ThemeSpecVersion.defaultStyleName(specVersion)
            },
            contrast = KV.get(KVKeys.THEME_CONTRAST, ThemeContrast.STANDARD),
            specVersion = specVersion,
            secondarySeedArgb = KV.get(
                KVKeys.THEME_SECONDARY_SEED,
                DefaultThemeSecondarySeedArgb,
            ),
        )
    }
}
