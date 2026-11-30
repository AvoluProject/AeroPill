package com.avolu.aeropill.workspace

import android.view.View

interface MiniAppScreen {
    val view: View
    fun onShown() = Unit
    fun onHidden() = Unit
    fun onDestroy() = Unit
}
