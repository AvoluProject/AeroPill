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

        root.addView(section("Gaya floating"))
        root.addView(UiKit.text(context, "Pilih bentuk yang paling nyaman. Perubahan diterapkan langsung.", 12f, UiKit.MUTED))
        val modeScroll = android.widget.HorizontalScrollView(context).apply { isHorizontalScrollBarEnabled = false }
        val modes = UiKit.row(context)
        listOf("PILL" to "Pill", "BUBBLE" to "Bubble", "SIDE" to "Side", "ISLAND" to "Island", "COMPACT" to "Compact").forEach { (mode, title) ->
            modes.addView(UiKit.button(context, title, preferences.floatingMode == mode) {
                preferences.floatingMode = mode
                onChanged()
                rebuildModeSelection(modes)
            }, LinearLayout.LayoutParams(UiKit.dp(context, 76), UiKit.dp(context, 44)).apply { rightMargin = UiKit.dp(context, 6) })
        }
        modeScroll.addView(modes)
        root.addView(modeScroll, LinearLayout.LayoutParams(-1, -2).apply { topMargin = UiKit.dp(context, 8) })

        val opacityLabel = UiKit.text(context, "Opasitas: ${preferences.floatingOpacity}% (0% = sepenuhnya tak terlihat)", 12f, UiKit.MUTED)
        root.addView(opacityLabel, LinearLayout.LayoutParams(-1, -2).apply { topMargin = UiKit.dp(context, 14) })
        root.addView(SeekBar(context).apply {
            max = 100
            progress = preferences.floatingOpacity
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    opacityLabel.text = "Opasitas: $progress%${if (progress == 0) " (tak terlihat, area sentuh tetap aktif)" else ""}"
                    if (fromUser) { preferences.floatingOpacity = progress; onChanged() }
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
                override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
            })
        }, LinearLayout.LayoutParams(-1, UiKit.dp(context, 42)))

        val scaleLabel = UiKit.text(context, "Skala: ${preferences.floatingScale}%", 12f, UiKit.MUTED)
        root.addView(scaleLabel)
        root.addView(SeekBar(context).apply {
            max = 70
            progress = preferences.floatingScale - 70
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    val value = progress + 70
                    scaleLabel.text = "Skala: $value%"
                    if (fromUser) { preferences.floatingScale = value; onChanged() }
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
                override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
            })
        }, LinearLayout.LayoutParams(-1, UiKit.dp(context, 42)))

        val autoHide = Switch(context).apply {
            text = "Sembunyikan otomatis"
            textSize = 13f
            setTextColor(UiKit.WHITE)
            isChecked = preferences.floatingAutoHide
            setOnCheckedChangeListener { _, checked -> preferences.floatingAutoHide = checked; onChanged() }
        }
        root.addView(autoHide)

        val tapLast = Switch(context).apply {
            text = "Ketuk floating untuk membuka ruang kerja terakhir"
            textSize = 13f
            setTextColor(UiKit.WHITE)
            isChecked = preferences.tapOpensLastPosition
            setOnCheckedChangeListener { _, checked -> preferences.tapOpensLastPosition = checked; onChanged() }
        }
        root.addView(tapLast)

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
            preferences.floatingMode = "PILL"
            preferences.floatingOpacity = 96
            preferences.floatingScale = 100
            preferences.floatingAutoHide = true
            preferences.tapOpensLastPosition = true
            onChanged()
        }, LinearLayout.LayoutParams(-1, UiKit.dp(context, 44)).apply { topMargin = UiKit.dp(context, 12) })
        return UiKit.scroll(context, root)
    }

    private fun section(value: String): TextView = UiKit.text(context, value, 13f, UiKit.WHITE, true).apply {
        setPadding(0, UiKit.dp(context, 20), 0, UiKit.dp(context, 8))
    }

    private fun rebuildModeSelection(row: LinearLayout) {
        val values = listOf("PILL", "BUBBLE", "SIDE", "ISLAND", "COMPACT")
        for (index in 0 until row.childCount) {
            val view = row.getChildAt(index) as? TextView ?: continue
            val active = values.getOrNull(index) == preferences.floatingMode
            view.background = UiKit.rounded(if (active) UiKit.accent(context) else UiKit.CHIP, 13, context = context)
            view.setTextColor(if (active) UiKit.BG else UiKit.WHITE)
        }
    }

    private fun rebuildSelection(row: LinearLayout, values: List<Int>, selected: Int) {
        for (index in 0 until row.childCount) {
            val view = row.getChildAt(index) as? TextView ?: continue
            view.background = UiKit.rounded(if (values.getOrNull(index) == selected) UiKit.accent(context) else UiKit.CHIP, 13, context = context)
            view.setTextColor(if (values.getOrNull(index) == selected) UiKit.BG else UiKit.WHITE)
        }
    }
}
