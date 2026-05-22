package com.example.model

import kotlin.math.E
import kotlin.math.pow
import kotlin.math.roundToInt

data class MathContinuousResult(
    val sum: Double,
    val isNumVariablesFixed: Boolean,
    val numVariables: Double, // Can be decimal if continuous theoretical
    val optimalIntegerN: Int,
    val optimalValuePerVariable: Double,
    val maxProduct: Double,
    val parts: List<Double>
)

data class MathDiscreteResult(
    val sum: Int,
    val parts: List<Int>,
    val product: Double
)

object MathOptimizer {

    /**
     * Continuous case: Maximize the product of variables x_1 * x_2 * ... * x_N such that:
     * x_1 + x_2 + ... + x_N = S
     *
     * If [fixedN] is provided, uses exactly that many variables (x_i = S / fixedN).
     * If [fixedN] is null, finds the theoretically optimal continuous N = S / e and the
     * closest practical integer N.
     */
    fun optimizeContinuous(sum: Double, fixedN: Int? = null): MathContinuousResult {
        if (sum <= 0.0) {
            return MathContinuousResult(sum, fixedN != null, 0.0, 0, 0.0, 0.0, emptyList())
        }

        if (fixedN != null) {
            val valPerVar = sum / fixedN
            val maxProd = valPerVar.pow(fixedN)
            return MathContinuousResult(
                sum = sum,
                isNumVariablesFixed = true,
                numVariables = fixedN.toDouble(),
                optimalIntegerN = fixedN,
                optimalValuePerVariable = valPerVar,
                maxProduct = maxProd,
                parts = List(fixedN) { valPerVar }
            )
        } else {
            // Theoretical continuous optimum: N = S / e, each variable is exactly e
            val theoreticalN = sum / E
            
            // Realistically, the number of parts must be an integer.
            // Check the lower and upper integer bounds for N (at least 1)
            val nLow = kotlin.math.max(1, kotlin.math.floor(theoreticalN).toInt())
            val nHigh = kotlin.math.max(1, kotlin.math.ceil(theoreticalN).toInt())
            
            val prodLow = (sum / nLow).pow(nLow)
            val prodHigh = (sum / nHigh).pow(nHigh)
            
            val (optN, maxProd) = if (prodHigh > prodLow) {
                Pair(nHigh, prodHigh)
            } else {
                Pair(nLow, prodLow)
            }
            
            val valPerVar = sum / optN
            return MathContinuousResult(
                sum = sum,
                isNumVariablesFixed = false,
                numVariables = theoreticalN,
                optimalIntegerN = optN,
                optimalValuePerVariable = valPerVar,
                maxProduct = maxProd,
                parts = List(optN) { valPerVar }
            )
        }
    }

    /**
     * Discrete Integer Break problem:
     * Partition a positive integer sum [sum] into a sum of positive integers to maximize their product.
     */
    fun optimizeInteger(sum: Int): MathDiscreteResult {
        if (sum <= 0) {
            return MathDiscreteResult(0, emptyList(), 0.0)
        }
        if (sum == 1) {
            return MathDiscreteResult(1, listOf(1), 1.0)
        }
        if (sum == 2) {
            return MathDiscreteResult(2, listOf(2), 2.0)
        }
        if (sum == 3) {
            return MathDiscreteResult(3, listOf(3), 3.0)
        }

        val parts = mutableListOf<Int>()
        var temp = sum
        while (temp > 4) {
            parts.add(3)
            temp -= 3
        }
        if (temp == 4) {
            parts.add(2)
            parts.add(2)
        } else if (temp == 3) {
            parts.add(3)
        } else if (temp == 2) {
            parts.add(2)
        }

        // Sort descending
        parts.sortDescending()

        // Calculate product (use double to avoid 32-bit overflow)
        var product = 1.0
        for (part in parts) {
            product *= part
        }

        return MathDiscreteResult(sum, parts, product)
    }
}
