package com.github.avbox.osc.net

import com.github.avbox.osc.util.StringUtils

object SearchSettings {

    /**
     * 精准搜索匹配：归一化（去括号备注/空格/标点/大小写）后
     * 标题包含关键词即命中——「庆余年」命中「庆余年第二季」。
     * 此前全等匹配会把续作整批滤掉且无提示，易误判源没结果；
     * 放宽为包含后仍滤掉标题不含关键词的无关结果。
     */
    fun isPreciseMatch(title: String?, keyword: String?): Boolean {
        val normalizedKeyword = normalize(keyword)
        return normalizedKeyword.isNotEmpty() &&
            normalize(title).contains(normalizedKeyword)
    }

    internal fun normalize(text: String?): String = StringUtils.normalizeTitle(text)
}
