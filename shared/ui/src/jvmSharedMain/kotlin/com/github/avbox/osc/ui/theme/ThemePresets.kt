package com.github.avbox.osc.ui.theme

import com.github.avbox.shared.ui.resources.Res
import com.github.avbox.shared.ui.resources.theme_seed_blue
import com.github.avbox.shared.ui.resources.theme_seed_cyan
import com.github.avbox.shared.ui.resources.theme_seed_green
import com.github.avbox.shared.ui.resources.theme_seed_orange
import com.github.avbox.shared.ui.resources.theme_seed_pink
import com.github.avbox.shared.ui.resources.theme_seed_purple
import com.github.avbox.shared.ui.resources.theme_seed_red
import com.github.avbox.shared.ui.resources.theme_seed_yellow
import org.jetbrains.compose.resources.StringResource

val BlueSeedArgb: Int = 0xFF1B6EF3.toInt()

val PresetSeeds: List<Pair<StringResource, Int>> = listOf(
    Res.string.theme_seed_red to 0xFFD02020.toInt(),
    Res.string.theme_seed_orange to 0xFFE07A00.toInt(),
    Res.string.theme_seed_yellow to 0xFFB08000.toInt(),
    Res.string.theme_seed_green to 0xFF208040.toInt(),
    Res.string.theme_seed_cyan to 0xFF008080.toInt(),
    Res.string.theme_seed_blue to BlueSeedArgb,
    Res.string.theme_seed_purple to 0xFF6750A4.toInt(),
    Res.string.theme_seed_pink to 0xFFB04080.toInt(),
)
