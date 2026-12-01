package com.avolu.aeropill.miniapps.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ExpressionEvaluatorTest {
    @Test fun respectsOperatorPrecedence() {
        assertEquals(14.0, ExpressionEvaluator.evaluate("2 + 3 * 4"), 0.000001)
    }

    @Test fun supportsParenthesesAndUnarySigns() {
        assertEquals(-10.0, ExpressionEvaluator.evaluate("-(2 + 3) * 2"), 0.000001)
    }

    @Test fun supportsPowerAndModulo() {
        assertEquals(2.0, ExpressionEvaluator.evaluate("2^3 % 3"), 0.000001)
    }

    @Test fun supportsRightAssociativePowerAndNegativeExponent() {
        assertEquals(512.0, ExpressionEvaluator.evaluate("2^3^2"), 0.000001)
        assertEquals(0.25, ExpressionEvaluator.evaluate("2^-2"), 0.000001)
    }

    @Test fun supportsScientificFunctionsAndPi() {
        assertEquals(3.0, ExpressionEvaluator.evaluate("sqrt(9)"), 0.000001)
        assertEquals(1.0, ExpressionEvaluator.evaluate("sin(90)"), 0.000001)
        assertEquals(1.0, ExpressionEvaluator.evaluate("cos(0)"), 0.000001)
        assertEquals(2.0, ExpressionEvaluator.evaluate("log(100)"), 0.000001)
        assertEquals(Math.PI, ExpressionEvaluator.evaluate("pi"), 0.000001)
        assertEquals(5.0, ExpressionEvaluator.evaluate("abs(-5)"), 0.000001)
    }

    @Test fun rejectsDivisionByZero() {
        assertThrows(IllegalArgumentException::class.java) {
            ExpressionEvaluator.evaluate("9 / (3 - 3)")
        }
    }

    @Test fun rejectsTrailingGarbage() {
        assertThrows(IllegalArgumentException::class.java) {
            ExpressionEvaluator.evaluate("12 + hello")
        }
    }
}
