package com.avolu.aeropill.workspace

import android.content.Context
import com.avolu.aeropill.core.FocusTimerController
import com.avolu.aeropill.core.StopwatchController
import com.avolu.aeropill.data.AeroPreferences
import com.avolu.aeropill.data.BrowserRepository
import com.avolu.aeropill.data.NotesRepository
import com.avolu.aeropill.miniapps.browser.BrowserScreen
import com.avolu.aeropill.miniapps.calculator.CalculatorScreen
import com.avolu.aeropill.miniapps.clipboard.ClipboardScreen
import com.avolu.aeropill.miniapps.converter.ConverterScreen
import com.avolu.aeropill.miniapps.diagnostics.DiagnosticsScreen
import com.avolu.aeropill.miniapps.notes.NotesScreen
import com.avolu.aeropill.miniapps.settings.SettingsScreen
import com.avolu.aeropill.miniapps.texttools.TextToolsScreen
import com.avolu.aeropill.miniapps.time.TimeScreen

class MiniAppFactory(
    private val context: Context,
    private val preferences: AeroPreferences,
    private val browserRepository: BrowserRepository,
    private val notesRepository: NotesRepository,
    private val focusTimer: FocusTimerController,
    private val stopwatch: StopwatchController,
    private val onSettingsChanged: () -> Unit
) {
    fun create(tab: WorkspaceTab): MiniAppScreen = when (tab) {
        WorkspaceTab.BROWSER -> BrowserScreen(context, browserRepository, preferences)
        WorkspaceTab.CALCULATOR -> CalculatorScreen(context)
        WorkspaceTab.NOTES -> NotesScreen(context, notesRepository)
        WorkspaceTab.TIME -> TimeScreen(context, focusTimer, stopwatch)
        WorkspaceTab.CONVERTER -> ConverterScreen(context)
        WorkspaceTab.CLIPBOARD -> ClipboardScreen(context)
        WorkspaceTab.TEXT_TOOLS -> TextToolsScreen(context)
        WorkspaceTab.SETTINGS -> SettingsScreen(context, preferences, onSettingsChanged)
        WorkspaceTab.DIAGNOSTICS -> DiagnosticsScreen(context)
    }
}
