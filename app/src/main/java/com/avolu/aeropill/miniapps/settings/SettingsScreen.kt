package com.avolu.aeropill.miniapps.settings

import android.content.Context
import android.view.View
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import com.avolu.aeropill.data.AeroPreferences
import com.avolu.aeropill.ui.UiKit
import com.avolu.aeropill.workspace.MiniAppScreen

class SettingsScreen(
    private val context: Context,
    private val preferences: AeroPreferences,
    private val onChanged: () -> Unit
) : MiniAppScreen {
    override val view: View = buildView()

    private fun buildView(): View {
        val root = UiKit.column(context, 2)
        root.addView(UiKit.title(context, "Pengaturan AeroWind"))
        root.addView(UiKit.text(context, "Atur perilaku pill dan ruang kerja tanpa mengubah aplikasi lain.", 12f, UiKit.MUTED))

        root.addView(section("Perilaku pill"))
        root.addView(UiKit.text(context, "Sembunyikan otomatis setelah", 12f, UiKit.MUTED))
        val times = UiKit.row(context)
        listOf(2, 3, 5, 10).forEach { seconds ->
            times.addView(UiKit.button(context, "${seconds}s", preferences.autoHideSeconds == seconds) {
                preferences.autoHideSeconds = seconds
                onChanged()
                rebuildSelection(times, listOf(2, 3, 5, 10), seconds)
            }, LinearLayout.LayoutParams(0, UiKit.dp(context, 42), 1f).apply { rightMargin = UiKit.dp(context, 5) })
        }
        root.addView(times, LinearLayout.LayoutParams(-1, -2).apply { topMargin = UiKit.dp(context, 8) })

        val snap = Switch(context).apply {
            text = "Tempel otomatis ke tepi layar"
            textSize = 13f
            setTextColor(UiKit.WHITE)
            isChecked = preferences.edgeSnapEnabled
            setOnCheckedChangeListener { _, checked ->
                preferences.edgeSnapEnabled = checked
                onChanged()
            }
        }
        root.addView(snap, LinearLayout.LayoutParams(-1, -2).apply { topMargin = UiKit.dp(context, 14) })

        val haptics = Switch(context).apply {
            text = "Getaran sentuh ringan"
            textSize = 13f
            setTextColor(UiKit.WHITE)
            isChecked = preferences.hapticsEnabled
            setOnCheckedChangeListener { _, checked ->
                preferences.hapticsEnabled = checked
                onChanged()
            }
        }
        root.addView(haptics, LinearLayout.LayoutParams(-1, -2).apply { topMargin = UiKit.dp(context, 8) })

        root.addView(section("Ukuran ruang kerja"))
        val heightLabel = UiKit.text(context, "Tinggi panel: ${preferences.panelHeightPercent}%", 12f, UiKit.MUTED)
        root.addView(heightLabel)
        val height = SeekBar(context).apply {
            max = 32
            progress = preferences.panelHeightPercent - 60
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    val value = progress + 60
                    heightLabel.text = "Tinggi panel: $value%"
                    if (fromUser) {
                        preferences.panelHeightPercent = value
                        onChanged()
                    }
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
                override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
            })
        }
        root.addView(height, LinearLayout.LayoutParams(-1, UiKit.dp(context, 44)))

        root.addView(section("Privasi & penyimpanan"))
        root.addView(UiKit.text(context,
            "Catatan, pengaturan, riwayat browser, dan timer disimpan secara lokal di perangkat. Papan klip hanya dibaca saat kamu menekan tombol Tempel.",
            12f, UiKit.MUTED))
        root.addView(UiKit.button(context, "Pulihkan pengaturan awal", false) {
            preferences.autoHideSeconds = 3
            preferences.edgeSnapEnabled = true
            preferences.hapticsEnabled = true
            preferences.panelHeightPercent = 78
            onChanged()
        }, LinearLayout.LayoutParams(-1, UiKit.dp(context, 44)).apply { topMargin = UiKit.dp(context, 12) })
        return UiKit.scroll(context, root)
    }

    private fun section(value: String): TextView = UiKit.text(context, value, 13f, UiKit.WHITE, true).apply {
        setPadding(0, UiKit.dp(context, 20), 0, UiKit.dp(context, 8))
    }

    private fun rebuildSelection(row: LinearLayout, values: List<Int>, selected: Int) {
        for (index in 0 until row.childCount) {
            val view = row.getChildAt(index) as? TextView ?: continue
            view.background = UiKit.rounded(if (values.getOrNull(index) == selected) UiKit.accent(context) else UiKit.CHIP, 13, context = context)
            view.setTextColor(if (values.getOrNull(index) == selected) UiKit.BG else UiKit.WHITE)
        }
    }
}
