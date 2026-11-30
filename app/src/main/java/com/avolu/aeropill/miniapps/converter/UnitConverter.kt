package com.avolu.aeropill.miniapps.converter

enum class UnitCategory(val label: String) {
    LENGTH("Panjang"), MASS("Massa"), VOLUME("Volume"), TEMPERATURE("Suhu"), DATA("Data"), TIME("Waktu")
}

data class UnitOption(val symbol: String, val label: String, val factor: Double = 1.0)

object UnitConverter {
    fun units(category: UnitCategory): List<UnitOption> = when (category) {
        UnitCategory.LENGTH -> listOf(
            UnitOption("mm", "Milimeter", 0.001), UnitOption("cm", "Sentimeter", 0.01),
            UnitOption("m", "Meter", 1.0), UnitOption("km", "Kilometer", 1000.0),
            UnitOption("in", "Inci", 0.0254), UnitOption("ft", "Kaki", 0.3048),
            UnitOption("mi", "Mil", 1609.344)
        )
        UnitCategory.MASS -> listOf(
            UnitOption("mg", "Miligram", 0.000001), UnitOption("g", "Gram", 0.001),
            UnitOption("kg", "Kilogram", 1.0), UnitOption("lb", "Pound", 0.45359237),
            UnitOption("oz", "Auns", 0.028349523125)
        )
        UnitCategory.VOLUME -> listOf(
            UnitOption("ml", "Mililiter", 0.001), UnitOption("l", "Liter", 1.0),
            UnitOption("m3", "Meter kubik", 1000.0), UnitOption("cup", "Cangkir", 0.2365882365),
            UnitOption("gal", "Galon AS", 3.785411784)
        )
        UnitCategory.TEMPERATURE -> listOf(
            UnitOption("C", "Celsius"), UnitOption("F", "Fahrenheit"), UnitOption("K", "Kelvin")
        )
        UnitCategory.DATA -> listOf(
            UnitOption("B", "Byte", 1.0), UnitOption("KB", "Kilobyte", 1_000.0),
            UnitOption("MB", "Megabyte", 1_000_000.0), UnitOption("GB", "Gigabyte", 1_000_000_000.0),
            UnitOption("KiB", "Kibibyte", 1024.0), UnitOption("MiB", "Mebibyte", 1_048_576.0),
            UnitOption("GiB", "Gibibyte", 1_073_741_824.0)
        )
        UnitCategory.TIME -> listOf(
            UnitOption("ms", "Milidetik", 0.001), UnitOption("s", "Detik", 1.0),
            UnitOption("min", "Menit", 60.0), UnitOption("h", "Jam", 3600.0),
            UnitOption("day", "Hari", 86400.0)
        )
    }

    fun convert(value: Double, from: UnitOption, to: UnitOption, category: UnitCategory): Double {
        require(value.isFinite()) { "Nilai tidak valid" }
        val result = if (category == UnitCategory.TEMPERATURE) {
            val celsius = when (from.symbol) {
                "C" -> value
                "F" -> (value - 32.0) * 5.0 / 9.0
                "K" -> value - 273.15
                else -> error("Satuan suhu tidak dikenal")
            }
            require(celsius >= -273.15) { "Suhu tidak boleh di bawah nol mutlak" }
            when (to.symbol) {
                "C" -> celsius
                "F" -> celsius * 9.0 / 5.0 + 32.0
                "K" -> celsius + 273.15
                else -> error("Satuan suhu tidak dikenal")
            }
        } else {
            require(from.factor > 0.0 && to.factor > 0.0) { "Faktor satuan tidak valid" }
            value * from.factor / to.factor
        }
        require(result.isFinite()) { "Hasil di luar batas" }
        return result
    }

    fun format(value: Double): String {
        require(value.isFinite()) { "Hasil tidak valid" }
        if (value == 0.0) return "0"
        return java.math.BigDecimal.valueOf(value).stripTrailingZeros().toPlainString()
    }
}
