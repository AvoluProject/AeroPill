package com.avolu.aeropill.overlay

import android.os.Build
import android.view.WindowManager

/** Android 7/7.1 still uses TYPE_PHONE for user-approved overlays. */
internal object OverlayWindowType {
    fun resolve(): Int = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
    } else {
        @Suppress("DEPRECATION")
        WindowManager.LayoutParams.TYPE_PHONE
    }
}
