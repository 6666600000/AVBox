package com.github.avbox.osc.ui.page

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.github.avbox.osc.ui.DetailActivity
import com.github.avbox.osc.ui.PageRoute

fun Context.jumpToDetail(id: String?, sourceKey: String?, title: String?, picture: String?, collect: Boolean = false, restoreCid: String? = null, restoreToken: String? = null, aggregate: Boolean = false) {
    val bundle = Bundle()
    bundle.putString("id", id.orEmpty())
    bundle.putString("sourceKey", sourceKey.orEmpty())
    bundle.putString("title", title)
    bundle.putString("picture", picture)
    bundle.putBoolean("collect", collect)
    bundle.putString("restoreCid", restoreCid)
    bundle.putString("restoreToken", restoreToken)
    bundle.putBoolean("aggregate", aggregate)
    startActivity(Intent(this, DetailActivity::class.java).putExtras(bundle))
}

fun Context.jumpToSearch(title: String) {
    PageRoute.SEARCH.start(this, title)
}
