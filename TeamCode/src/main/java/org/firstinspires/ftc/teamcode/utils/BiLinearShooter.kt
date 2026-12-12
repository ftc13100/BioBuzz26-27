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
        DataPoint(72.0, 24.0, 1320.0, 0.65),
        DataPoint(72.0, 6.0, 1410.0, 0.6),
        DataPoint(84.0, 6.0, 1440.0, 0.6),
        DataPoint(95.0, 24.0, 1420.0, 0.62),
        DataPoint(107.5, 8.0, 1540.0, 0.58),
        DataPoint(119.0, 24.0, 1580.0, 0.58),
        DataPoint(119.0, 6.0, 1560.0, 0.56),
    )

    private val constantData = arrayListOf(
        // Line of Reflection
        DataPoint(57.05,7.15,1410.0,.619),
        DataPoint(54.95,24.15,1370.0,.654),
        DataPoint(64.05,23.55,1340.0,.661),
        DataPoint(74.75,7.05,1470.0,.585),
        DataPoint(94.4,23.7,1460.0,.59),
        DataPoint(86.3,6.8,1500.0,.581),
        DataPoint(106.6,21.9,1540.0,.567),
        DataPoint(122.4,22.7,1570.0,.582),






//        DataPoint(59.7, 24.0, 1360.0, 0.65),
//        DataPoint(59.7, 8.4, 1380.0, 0.64),
//        // Furthest Corner
//        DataPoint(134.7, 5.0, 1630.0, 0.52),
//        DataPoint(136.5, 24.0, 1620.0, 0.58)
    )

    private var shotData = arrayListOf<DataPoint>()

    fun generateTable() {
        shotData.clear()

        shotData.addAll(shortCornerData)

        // Mirrored shotCornerData
        for ((x, y, velocity, angle) in shortCornerData) {
            shotData.add(DataPoint((2.0 * Dimensions.cellX - x), y, velocity, angle))
        }

        shotData.addAll(constantData)

        // Mirror everything
        for (i in shotData.indices) {
            val (x, y, velocity, angle) = shotData[i]
            shotData.add(DataPoint(x, 144 - y, velocity, angle))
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
        robot.hood.toPos(params.angle).schedule()
        robot.shooter.spinAtSpeed(params.velocity).schedule()
    }
}