package com.github.avbox.osc.util

object SubscribeList {

    private const val Split = "\t"

    fun vodUrls(): Set<String> = parseNamed(KVKeys.SUBSCRIBE_LIST) + raw(KVKeys.API_HISTORY)

    fun nameOf(url: String?): String {
        if (url.isNullOrEmpty()) return ""
        for (value in KV.get(KVKeys.SUBSCRIBE_LIST, ArrayList<String>())) {
            val index = value.indexOf(Split)
            if (index >= 0 && value.substring(index + Split.length).trim() == url) {
                return value.substring(0, index).trim()
            }
        }
        return ""
    }

    private fun parseNamed(key: String): Set<String> =
        KV.get(key, ArrayList<String>())
            .map { value ->
                val index = value.indexOf(Split)
                if (index < 0) value else value.substring(index + Split.length)
            }
            .map { it.filterNot { ch -> ch.isISOControl() }.trim() }
            .filter { it.isNotEmpty() }
            .toSet()

    private fun raw(key: String): Set<String> =
        KV.get(key, ArrayList<String>())
            .map { it.filterNot { ch -> ch.isISOControl() }.trim() }
            .filter { it.isNotEmpty() }
            .toSet()
}
