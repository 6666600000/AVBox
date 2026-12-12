package com.github.avbox.osc.bean

object LogVarRuntime {

    const val VERSION = "1.22.2-1"
    const val ENDPOINT = "http://127.0.0.1:9321/87654321"

    @Volatile
    var healthy: Boolean = false
}
