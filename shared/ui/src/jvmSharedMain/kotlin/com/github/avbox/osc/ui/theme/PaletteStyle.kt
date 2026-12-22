package com.github.avbox.osc.ui.theme

/**
 * 配色风格（自有枚举，条目名与旧 material-kolor PaletteStyle 一致，
 * 存储的风格名无需迁移）。
 *
 * 不再依赖 com.materialkolor:material-kolor：其最新版 5.0.1 按
 * material-color-utilities 5 编译，而 Miuix 0.9.5-rc06 强制 utilities
 * 6.1.0（DynamicScheme 已从 scheme 包移到 dynamiccolor 包），Gradle
 * 解析到 6.1.0 后 material-kolor 运行时 NoClassDefFoundError 闪退。
 * 色板生成改直用 utilities 6.1.0（与 Miuix 同版），见 ThemeScheme。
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
}
