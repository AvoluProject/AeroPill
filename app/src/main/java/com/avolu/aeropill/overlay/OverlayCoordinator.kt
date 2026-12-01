package com.avolu.aeropill.overlay

import android.content.Context
import com.avolu.aeropill.core.FocusTimerController
import com.avolu.aeropill.core.StopwatchController
import com.avolu.aeropill.data.AeroPreferences
import com.avolu.aeropill.data.BrowserRepository
import com.avolu.aeropill.data.NotesRepository
import com.avolu.aeropill.workspace.MiniAppFactory

class OverlayCoordinator(private val context: Context) {
    private val preferences = AeroPreferences(context)
    private val focusTimer = FocusTimerController(context)
    private val stopwatch = StopwatchController(context)
    private val pill = PillOverlay(context, preferences) {
        if (!preferences.tapOpensLastPosition && !workspace.isShowing()) preferences.lastTab = "BROWSER"
        toggleWorkspace()
    }
    private lateinit var workspace: WorkspaceOverlay

    init {
        val factory = MiniAppFactory(
            context = context,
            preferences = preferences,
            browserRepository = BrowserRepository(context),
            notesRepository = NotesRepository(context),
            focusTimer = focusTimer,
            stopwatch = stopwatch,
            onSettingsChanged = { pill.applyPreferences(); if (::workspace.isInitialized) workspace.applyPreferences() }
        )
        workspace = WorkspaceOverlay(context, preferences, factory) {
            pill.setWorkspaceVisible(false)
        }
    }

    fun start() = pill.show()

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
        focusTimer.dispose()
    }
}
