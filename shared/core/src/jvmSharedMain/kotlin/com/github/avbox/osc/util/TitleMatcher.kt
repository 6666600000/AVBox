package com.github.avbox.osc.util

object TitleMatcher {

    private val bracketRegex = Regex("[\\[【(（][^\\]】)）]*[\\]】)）]")
    private val trailingYearRegex = Regex("(19|20)\\d{2}$")
    private val tagWords = listOf(
        "web-dl", "webdl", "bluray", "blu-ray", "1080p", "720p", "2160p", "480p",
        "4k", "8k", "hd", "bd", "dvd", "hdtv", "hdr", "杜比视界", "杜比", "蓝光", // i18n: keep(标题匹配标签词表)
        "高清", "超清", "国语", "粤语", "中字", "中英字幕", "双字", "内嵌字幕", // i18n: keep(标题匹配标签词表)
        "完整版", "未删减", "修复版", "重制版", "剧场版", "ova", "sp", // i18n: keep(标题匹配标签词表)
    ) // i18n: keep(标题匹配标签词表)

    fun normalize(raw: String?): String {
        val text = raw.orEmpty()
        val builder = StringBuilder()
        for (ch in text) {
            val c = when {
                ch in '！'..'～' -> (ch.code - 0xFEE0).toChar()
                ch == '　' -> ' '
                else -> ch
            }
            if (c.isLetterOrDigit()) builder.append(c.lowercaseChar())
        }
        return builder.toString()
    }

    private fun stripTags(normalized: String): String {
        var result = normalized
        var changed = true
        while (changed && result.isNotEmpty()) {
            changed = false
            val yearStripped = trailingYearRegex.replace(result, "")
            if (yearStripped != result && yearStripped.isNotEmpty()) {
                result = yearStripped
                changed = true
            }
            for (tag in tagWords) {
                val normalizedTag = normalize(tag)
                if (result.length > normalizedTag.length && result.endsWith(normalizedTag)) {
                    result = result.dropLast(normalizedTag.length)
                    changed = true
                }
            }
        }
        return result
    }

    private fun core(raw: String?): String {
        val withoutBrackets = bracketRegex.replace(raw.orEmpty(), " ")
        return stripTags(normalize(withoutBrackets))
    }

    fun matches(target: String?, candidate: String?): Boolean {
        val targetCore = core(target)
        if (targetCore.isEmpty()) return false
        val candidateCore = core(candidate)
        if (candidateCore.isEmpty()) return false
        if (candidateCore == targetCore) return true
        if (candidateCore.startsWith(targetCore)) {
            val rest = candidateCore.removePrefix(targetCore)
            if (rest.none { it.isDigit() } && stripTags(rest).isEmpty()) return true
        }
        if (targetCore.startsWith(candidateCore)) {
            val rest = targetCore.removePrefix(candidateCore)
            if (rest.none { it.isDigit() } && stripTags(rest).isEmpty()) return true
        }
        return false
    }
}
