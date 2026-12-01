package com.avolu.aeropill.miniapps.calculator

import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.math.sin
import kotlin.math.cos
import kotlin.math.tan
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.abs
import kotlin.math.PI

/** Small arithmetic parser. It never evaluates user input as Kotlin or JavaScript. */
object ExpressionEvaluator {
    fun evaluate(source: String): Double {
        require(source.length <= 256) { "Ekspresi terlalu panjang" }
        val parser = Parser(source)
        val value = parser.expression()
        parser.skipSpaces()
        require(parser.atEnd()) { "Input tidak dikenal" }
        require(value.isFinite()) { "Hasil tidak valid" }
        return value
    }

    private class Parser(private val source: String) {
        private var index = 0
        fun atEnd(): Boolean = index >= source.length
        fun skipSpaces() { while (!atEnd() && source[index].isWhitespace()) index++ }

        fun expression(): Double {
            var value = term()
            while (true) {
                skipSpaces()
                value = when {
                    take('+') -> value + term()
                    take('-') -> value - term()
                    else -> return value
                }
                require(value.isFinite()) { "Hasil di luar batas" }
            }
        }

        private fun term(): Double {
            var value = unary()
            while (true) {
                skipSpaces()
                value = when {
                    take('*') || take('×') -> value * unary()
                    take('/') || take('÷') -> {
                        val divisor = unary()
                        require(divisor != 0.0) { "Tidak bisa membagi dengan nol" }
                        value / divisor
                    }
                    take('%') -> {
                        val divisor = unary()
                        require(divisor != 0.0) { "Modulus dengan nol tidak valid" }
                        value % divisor
                    }
                    else -> return value
                }
                require(value.isFinite()) { "Hasil di luar batas" }
            }
        }

        private fun unary(): Double {
            skipSpaces()
            if (take('+')) return unary()
            if (take('-')) return -unary()
            return power()
        }

        private fun power(): Double {
            val base = primary()
            skipSpaces()
            if (take('^')) {
                // Parse the exponent as unary so 2^3^2 is right-associative and 2^-2 works.
                val result = base.pow(unary())
                require(result.isFinite()) { "Pangkat di luar batas" }
                return result
            }
            return base
        }

        private fun primary(): Double {
            skipSpaces()
            if (take('(')) {
                val value = expression()
                skipSpaces()
                require(take(')')) { "Kurung tutup belum ada" }
                return value
            }
            if (!atEnd() && source[index].isLetter()) {
                val startName = index
                while (!atEnd() && source[index].isLetter()) index++
                val name = source.substring(startName, index).lowercase()
                if (name == "pi") return PI
                skipSpaces()
                require(take('(')) { "Fungsi $name perlu tanda kurung" }
                val argument = expression()
                skipSpaces()
                require(take(')')) { "Kurung tutup belum ada" }
                val value = when (name) {
                    "sqrt" -> { require(argument >= 0.0) { "Akar negatif tidak valid" }; sqrt(argument) }
                    "sin" -> sin(Math.toRadians(argument))
                    "cos" -> cos(Math.toRadians(argument))
                    "tan" -> tan(Math.toRadians(argument))
                    "ln" -> { require(argument > 0.0) { "ln hanya untuk angka positif" }; ln(argument) }
                    "log" -> { require(argument > 0.0) { "log hanya untuk angka positif" }; log10(argument) }
                    "abs" -> abs(argument)
                    else -> error("Fungsi tidak dikenal: $name")
                }
                require(value.isFinite()) { "Hasil tidak valid" }
                return value
            }
            val start = index
            var dotSeen = false
            while (!atEnd()) {
                val char = source[index]
                when {
                    char.isDigit() -> index++
                    char == '.' && !dotSeen -> { dotSeen = true; index++ }
                    else -> break
                }
            }
            require(index > start && source.substring(start, index) != ".") { "Angka diperlukan" }
            return source.substring(start, index).toDouble()
        }

        private fun take(char: Char): Boolean {
            if (!atEnd() && source[index] == char) { index++; return true }
            return false
        }

    }
}
