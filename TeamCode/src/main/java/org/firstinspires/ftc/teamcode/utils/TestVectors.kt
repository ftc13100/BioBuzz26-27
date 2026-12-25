package org.firstinspires.ftc.teamcode.utils

import kotlin.math.sin

object TestVectors {
    var referenceTime = 0.0 // Should be a System.nanoTime() / 1_000_000.0

    fun getSine(time: Double, parameters: SinusoidalVectorParameters): Double {
        if (parameters.period <= 0.0) return 0.0

        val elapsed = (time - referenceTime).coerceAtLeast(0.0)
        val amplitude = (parameters.high - parameters.low) / 2.0
        val offset = (parameters.high + parameters.low) / 2.0
        val angularFrequency = 2.0 * Math.PI / parameters.period

        return offset + amplitude * sin(angularFrequency * elapsed)
    }
}

data class SinusoidalVectorParameters(var period: Double, var low: Double, var high: Double)