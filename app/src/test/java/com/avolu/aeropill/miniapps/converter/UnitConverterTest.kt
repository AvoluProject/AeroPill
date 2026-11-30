package com.avolu.aeropill.miniapps.converter

import org.junit.Assert.assertEquals
import org.junit.Test

class UnitConverterTest {
    @Test fun convertsKilometersToMeters() {
        val units = UnitConverter.units(UnitCategory.LENGTH)
        val result = UnitConverter.convert(2.5, units.first { it.symbol == "km" }, units.first { it.symbol == "m" }, UnitCategory.LENGTH)
        assertEquals(2500.0, result, 0.000001)
    }

    @Test fun convertsCelsiusToFahrenheit() {
        val units = UnitConverter.units(UnitCategory.TEMPERATURE)
        val result = UnitConverter.convert(100.0, units.first { it.symbol == "C" }, units.first { it.symbol == "F" }, UnitCategory.TEMPERATURE)
        assertEquals(212.0, result, 0.000001)
    }

    @Test fun rejectsTemperaturesBelowAbsoluteZero() {
        val units = UnitConverter.units(UnitCategory.TEMPERATURE)
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            UnitConverter.convert(-1.0, units.first { it.symbol == "K" }, units.first { it.symbol == "C" }, UnitCategory.TEMPERATURE)
        }
    }

    @Test fun keepsVerySmallValuesWhenFormatting() {
        assertEquals("0.000000001", UnitConverter.format(0.000000001))
    }

    @Test fun distinguishesDecimalAndBinaryDataUnits() {
        val units = UnitConverter.units(UnitCategory.DATA)
        val result = UnitConverter.convert(1.0, units.first { it.symbol == "GiB" }, units.first { it.symbol == "B" }, UnitCategory.DATA)
        assertEquals(1_073_741_824.0, result, 0.000001)
    }
}
