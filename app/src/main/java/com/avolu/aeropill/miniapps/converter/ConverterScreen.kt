package com.avolu.aeropill.miniapps.converter

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.Spinner
import com.avolu.aeropill.ui.UiKit
import com.avolu.aeropill.workspace.MiniAppScreen

class ConverterScreen(private val context: Context) : MiniAppScreen {
    private val amount = UiKit.input(context, "Masukkan angka")
    private val category = Spinner(context)
    private val from = Spinner(context)
    private val to = Spinner(context)
    private val output = UiKit.text(context, "Hasil konversi muncul di sini", 18f, UiKit.MUTED, true)
    private var currentCategory = UnitCategory.LENGTH
    override val view: View = buildView()

    private fun buildView(): View {
        val root = UiKit.column(context, 2)
        root.addView(UiKit.title(context, "Konverter satuan"))
        root.addView(UiKit.text(context, "Panjang, massa, volume, suhu, data, dan waktu.", 12f, UiKit.MUTED))
        category.adapter = adapter(UnitCategory.entries.map { it.label })
        root.addView(label("Kategori"))
        root.addView(category, LinearLayout.LayoutParams(-1, UiKit.dp(context, 48)))
        category.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                currentCategory = UnitCategory.entries[position]
                updateUnits()
            }
        }
        root.addView(label("Nilai"))
        root.addView(amount, LinearLayout.LayoutParams(-1, UiKit.dp(context, 50)))
        root.addView(label("Dari"))
        root.addView(from, LinearLayout.LayoutParams(-1, UiKit.dp(context, 48)))
        root.addView(label("Ke"))
        root.addView(to, LinearLayout.LayoutParams(-1, UiKit.dp(context, 48)))
        root.addView(UiKit.button(context, "Konversi", true) { convert() }, LinearLayout.LayoutParams(-1, UiKit.dp(context, 46)).apply { topMargin = UiKit.dp(context, 14) })
        output.gravity = Gravity.CENTER
        output.setPadding(UiKit.dp(context, 10), UiKit.dp(context, 28), UiKit.dp(context, 10), UiKit.dp(context, 28))
        root.addView(output)
        root.addView(UiKit.text(context, "Catatan: konversi data memakai basis desimal untuk KB/MB/GB dan basis biner untuk KiB/MiB/GiB.", 11f, UiKit.MUTED))
        updateUnits()
        return root
    }

    private fun label(value: String) = UiKit.text(context, value, 11f, UiKit.MUTED, true).apply {
        setPadding(UiKit.dp(context, 2), UiKit.dp(context, 12), 0, UiKit.dp(context, 5))
    }

    private fun adapter(items: List<String>): ArrayAdapter<String> = ArrayAdapter(
        context, android.R.layout.simple_spinner_item, items
    ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

    private fun updateUnits() {
        val units = UnitConverter.units(currentCategory)
        from.adapter = adapter(units.map { "${it.label} (${it.symbol})" })
        to.adapter = adapter(units.map { "${it.label} (${it.symbol})" })
        if (units.size > 1) to.setSelection(1)
    }

    private fun convert() {
        val number = amount.text.toString().trim().replace(',', '.').toDoubleOrNull()
        if (number == null) {
            output.text = "Masukkan angka yang valid"
            output.setTextColor(UiKit.DANGER)
            return
        }
        val units = UnitConverter.units(currentCategory)
        val source = units.getOrNull(from.selectedItemPosition) ?: units.first()
        val target = units.getOrNull(to.selectedItemPosition) ?: units.first()
        try {
            val result = UnitConverter.convert(number, source, target, currentCategory)
            output.text = "${UnitConverter.format(result)} ${target.symbol}"
            output.setTextColor(UiKit.accent(context))
        } catch (error: Exception) {
            output.text = error.message ?: "Konversi gagal"
            output.setTextColor(UiKit.DANGER)
        }
    }
}
