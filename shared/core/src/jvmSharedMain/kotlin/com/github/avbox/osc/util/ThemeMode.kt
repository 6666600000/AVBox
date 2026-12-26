package com.github.avbox.osc.util

object ThemeSource {
    const val SYSTEM = 0

    const val CUSTOM = 1
}

object ThemeMode {
    const val FOLLOW_SYSTEM = 0

    const val LIGHT = 1

    const val DARK = 2
}

/** 对比度三档（MD3 官方 contrast level）：标准/中/高。 */
/**
 * 色彩规范（官方 ColorSpec.SpecVersion）：2021/2025/2026。
 * 默认 SPEC_2021（用户 2026-12-26 裁决：默认保真 + 2021）。
 *
 * 风格×规范支持表（material-color-utilities 6.1.0 jar 直跑
 * 实证，种子 #0F6FD8，读 DynamicScheme.specVersion）：
 * Fidelity/Content/Monochrome/Rainbow/FruitSalad 请求
 * 2025/2026 均被算法 normalize 回 SPEC_2021，仅 2021 真
 * 生效；TonalSpot/Vibrant/Expressive/Neutral 请求 2025 真
 * 生效、请求 2026 被 normalize 到 SPEC_2025；SPEC_2026
 * 仅官方 Variant.CMF 真生效（本 App 九种风格里没有）。
 * 外观页按此过滤风格菜单（用户 2026-12-26 裁决：没有的
 * 选项不显示）：2021 显示原九种，2025 只显示真支持的
 * 四种，2026 只显示 CMF（第十种风格，双种子，SchemeCmf
 * 非 2026 构造直接抛异常，jar 实证）。
 * 切规范后当前风格不可用时自动切该规范默认风格：
 * 2021→Fidelity（仅 CMF 切回时触发）、2025→TonalSpot、
 * 2026→Cmf。
 */
object ThemeSpecVersion {
    const val SPEC_2021 = 2021

    const val SPEC_2025 = 2025

    const val SPEC_2026 = 2026

    /** SPEC_2025 真生效的四种风格名（与 PaletteStyle 条目名一致）。 */
    val SPEC_2025_STYLE_NAMES: Set<String> =
        setOf("TonalSpot", "Vibrant", "Expressive", "Neutral")

    /** 该风格在该规范下是否真生效（支持表见上，jar 实证）。 */
    fun isStyleSupported(specVersion: Int, styleName: String): Boolean = when (specVersion) {
        SPEC_2025 -> styleName in SPEC_2025_STYLE_NAMES
        SPEC_2026 -> styleName == "Cmf"
        else -> styleName != "Cmf"
    }

    /** 切规范后当前风格不可用时自动切到的默认风格名。 */
    fun defaultStyleName(specVersion: Int): String = when (specVersion) {
        SPEC_2025 -> "TonalSpot"
        SPEC_2026 -> "Cmf"
        else -> "Fidelity"
    }

    /** 存量脏值回落默认规范 SPEC_2021。 */
    fun normalize(value: Int): Int = when (value) {
        SPEC_2021, SPEC_2025, SPEC_2026 -> value
        else -> SPEC_2021
    }
}

object ThemeContrast {
    const val STANDARD = 0

    const val MEDIUM = 1

    const val HIGH = 2

    /** 映射到 DynamicScheme contrastLevel（-1..1，官方三档取 0/0.5/1）。 */
    fun level(value: Int): Double = when (value) {
        MEDIUM -> 0.5
        HIGH -> 1.0
        else -> 0.0
    }
}

/** 默认种子色（MD3 纯规范版设计稿种子 #0F6FD8）。 */
val DefaultThemeSeedArgb: Int = 0xFF0F6FD8.toInt()

/** 默认次种子色（CMF 双种子第二颗，设计稿 tertiary 青 #0B7E9C，可改）。 */
val DefaultThemeSecondarySeedArgb: Int = 0xFF0B7E9C.toInt()
