package com.avolu.aeropill.overlay

import android.content.Context
import android.os.Build
import android.provider.Settings

object OverlayPermissionGate {
    fun canDraw(context: Context): Boolean = Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(context)
}
