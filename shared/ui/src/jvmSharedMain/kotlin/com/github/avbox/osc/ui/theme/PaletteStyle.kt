package com.github.avbox.osc.ui.theme

import com.github.avbox.osc.util.ThemeSpecVersion

/**
 * 配色风格（条目名与 material-color-utilities 的 Scheme* /
 * 官方 Variant 一一对应，存储的风格名无需迁移）。主题本体
 * 与海报种子色取色（rememberSeedColors）同消费所选风格，
 * 默认保真 Fidelity（用户 2026-12-26 拍板）。
 */
enum class PaletteStyle {
    TonalSpot,
    Neutral,
    Vibrant,
    Expressive,
    Rainbow,
    FruitSalad,
    Monochrome,
    Fidelity,
    Content,

    /** CMF 双种子风格，仅 SPEC_2026 真生效（SchemeCmf，jar 实证）。 */
    Cmf,
}

/**
 * 该色彩规范下真生效的风格（支持表见 ThemeSpecVersion，
 * 6.1.0 jar 实证）：2021 原九种，2025 只四种，2026 只 CMF。
 * 外观页风格菜单按此过滤，没有的选项不显示。
 */
fun paletteStylesForSpec(specVersion: Int): List<PaletteStyle> =
    PaletteStyle.entries.filter {
        ThemeSpecVersion.isStyleSupported(specVersion, it.name)
    }
