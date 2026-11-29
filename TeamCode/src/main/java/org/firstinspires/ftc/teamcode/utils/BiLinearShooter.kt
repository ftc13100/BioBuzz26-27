package org.firstinspires.ftc.teamcode.utils

import android.R
import android.provider.ContactsContract
import com.bylazar.pinger.Data
import com.pedropathing.math.Vector
import com.qualcomm.hardware.dfrobot.HuskyLens
import org.firstinspires.ftc.teamcode.BeaverRobot
import org.firstinspires.ftc.teamcode.core.Dimensions
import kotlin.math.pow
import kotlin.math.sqrt

object BiLinearShooter {
    var projectedX = 0.0
    var projectedY = 0.0
    var zoneProjectionLookahead = 0.4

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

    private const val IDW_POWER = 2.0
    private const val EPSILON = 1e-6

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

    fun getShot(x: Double, y: Double, velocity: Vector, hiveOnRight: Boolean): ShotParameters {
        val x = if (hiveOnRight) x else -x

        val velocityOffset = if (velocity.magnitude() > EPSILON) {
            velocity.normalized().times(velocity.magnitude() * zoneProjectionLookahead)
        } else {
            Vector(0.0, 0.0)
        }
        
        projectedX = x + velocityOffset.elements[0]
        projectedY = y + velocityOffset.elements[1]

        var distances = shotData.map { point ->
            val dx = projectedX - point.x
            val dy = projectedY - point.y
            sqrt(dx * dx + dy * dy)
        }

        if (!hiveOnRight) {
            distances = shotData.map { point ->
                val dx = -(projectedX - point.x)
                val dy = projectedY - point.y
                sqrt(dx * dx + dy * dy)
            }
        }

        val minDistance = distances.minOrNull() ?: 0.0
        if (minDistance < EPSILON) {
            val exactPoint = shotData[distances.indexOf(minDistance)]
            return ShotParameters(exactPoint.velocity, exactPoint.angle)
        }

        val weights = distances.map { 1.0 / it.pow(IDW_POWER) }
        val totalWeight = weights.sum()

        val velocityInterp = shotData.zip(weights).sumOf { it.first.velocity * it.second } / totalWeight
        val angleInterp = shotData.zip(weights).sumOf { it.first.angle * it.second } / totalWeight

        return ShotParameters(velocityInterp, angleInterp)
    }

    fun applyShot(params: ShotParameters, robot: BeaverRobot) {
        robot.turretHood.targetPosition = params.angle + robot.turretHood.manualOffset
        robot.turretHood.update().schedule()
        robot.shooter.spinAtSpeed(params.velocity + robot.shooter.manualOffset).schedule()
    }
}
