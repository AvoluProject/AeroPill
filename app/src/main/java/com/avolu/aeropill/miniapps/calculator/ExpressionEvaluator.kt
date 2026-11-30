package com.avolu.aeropill.miniapps.calculator

import kotlin.math.pow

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
