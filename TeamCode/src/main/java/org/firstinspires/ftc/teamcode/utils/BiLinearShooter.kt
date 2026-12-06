package org.firstinspires.ftc.teamcode.utils

import org.firstinspires.ftc.teamcode.BeaverRobot
import org.firstinspires.ftc.teamcode.core.Dimensions

object BiLinearShooter {

    data class ShotParameters(val velocity: Double, val angle: Double)

    private data class DataPoint(
        val x: Double,
        val y: Double,
        val velocity: Double,
        val angle: Double
    )

    private val shortCornerData = arrayListOf(
        DataPoint(0.0, 0.0, 500.0, 0.0)
    )

    private val farCornerHoleData = arrayListOf(
        DataPoint(0.0, 0.0, 500.0, 0.0)
    )

    private var shotData = arrayListOf<DataPoint>()

    fun generateTable() {
        shotData.clear()

        shotData.addAll(shortCornerData)

        // Mirrored shotCornerData
        for ((x, y, velocity, angle) in shortCornerData) {
            shotData.add(DataPoint((2.0 * Dimensions.cellX - x), y, velocity, angle))
        }

        shotData.addAll(farCornerHoleData)

        // Mirror everything
        for (i in shotData.indices) {
            val (x, y, velocity, angle) = shotData[i]
            shotData.add(DataPoint(x, Dimensions.fieldLength - y, velocity, angle))
        }
    }

    fun getShot(x: Double, y: Double, hiveOnRight: Boolean): ShotParameters {
        if (shotData.isEmpty()) {
            generateTable()
        }

        val posX = if (hiveOnRight) x else -x

        var totalWeight = 0.0
        var weightedVelSum = 0.0
        var weightedAngleSum = 0.0

        for (i in shotData.indices) {
            val point = shotData[i]
            val dx = if (hiveOnRight) (posX - point.x) else -(posX - point.x)
            val dy = y - point.y
            val distSq = dx * dx + dy * dy

            // Exact match check (distSq < EPSILON^2)
            if (distSq < 1e-12) {
                return ShotParameters(point.velocity, point.angle)
            }

            // Weight = 1 / dist^2
            val weight = 1.0 / distSq
            totalWeight += weight
            weightedVelSum += point.velocity * weight
            weightedAngleSum += point.angle * weight
        }

        if (totalWeight < 1e-9) return ShotParameters(0.0, 0.0)

        return ShotParameters(
            weightedVelSum / totalWeight,
            weightedAngleSum / totalWeight
        )
    }

    fun applyShot(params: ShotParameters, robot: BeaverRobot) {
        robot.turretHood.targetPosition = params.angle
//        robot.shooter.spinAtSpeed(params.velocity) // manualOffset is automatically added inside Shooter.periodic()
    }
}
