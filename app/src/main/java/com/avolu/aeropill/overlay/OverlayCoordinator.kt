package com.avolu.aeropill.overlay

import android.content.Context
import com.avolu.aeropill.data.AeroPreferences

class OverlayCoordinator(private val context: Context) {
    private val preferences = AeroPreferences(context)
    private lateinit var workspace: WorkspaceOverlay
    private val pill = PillOverlay(context, preferences) {
        if (!preferences.tapOpensLastPosition && !workspace.isShowing()) preferences.lastTab = "BROWSER"
        toggleWorkspace()
    }

    init {
        workspace = WorkspaceOverlay(
            context = context,
            preferences = preferences,
            onSettingsChanged = { pill.applyPreferences() },
            onClosed = { pill.setWorkspaceVisible(false) }
        )
    }

    /** Start the native handle and open the workspace as a near-full-screen overlay. */
    fun start() {
        pill.show()
        val opened = workspace.show()
        pill.setWorkspaceVisible(opened)
    }

    fun toggleWorkspace() {
        if (workspace.isShowing()) {
            workspace.close()
            pill.setWorkspaceVisible(false)
        } else {
            val opened = workspace.show()
            pill.setWorkspaceVisible(opened)
        }
    }

    fun destroy() {
        workspace.destroy()
        pill.destroy()
    }
}
