package com.github.avbox.osc.ui.page

// 网格分页预取判定（原 HomeGridLayout.kt 内，2026-12-24 删普通布局时
// 误删，#187 编译失败后原样恢复）：分区列表与单测共用，语义不变。
fun shouldPrefetchNextPage(
    lastVisibleIndex: Int,
    totalItemsCount: Int,
    columns: Int,
): Boolean = totalItemsCount > 0 && lastVisibleIndex >= totalItemsCount - 1 - columns
