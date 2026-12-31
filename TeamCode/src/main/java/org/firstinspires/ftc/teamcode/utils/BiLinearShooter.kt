//package org.firstinspires.ftc.teamcode.utils
//
//import org.firstinspires.ftc.teamcode.BeaverRobot
//import org.firstinspires.ftc.teamcode.core.Dimensions
//
//object BiLinearShooter {
//
//    data class ShotParameters(val velocity: Double, val angle: Double)
//
//    private data class DataPoint(
//        val x: Double,
//        val y: Double,
//        val velocity: Double,
//        val angle: Double
//    )
//
//    private val shortCornerData = arrayListOf(
//        DataPoint(64.05,23.55,1340.0,.661),
//        DataPoint(74.75,7.05,1470.0,.585),
//        DataPoint(94.4,23.7,1460.0,.59),
//        DataPoint(86.3,6.8,1500.0,.581),
//        DataPoint(106.6,21.9,1540.0,.567),
//        DataPoint(122.4,22.7,1570.0,.582),
//        DataPoint(79.5,12.5,1460.0,.584),
//        DataPoint(57.05,7.15,1410.0,.619),
//        DataPoint(80.3,23.0,1410.0,.606),
//        DataPoint(70.6,14.5,1450.0,.598),
//        DataPoint(89.6,18.1,1510.0,.572),
//        DataPoint(60.9,16.2,1380.0,.633),
//        DataPoint(80.3,23.0,1410.0,.606),
//        DataPoint(104.3,10.7,1580.0,.565),
//        DataPoint(119.5,8.9,1640.0,.564),
//    )
//
//    private var shotData = arrayListOf<DataPoint>()
//
//    fun generateTable() {
//        shotData.clear()
//
//        shotData.addAll(shortCornerData)
//
//        // Mirrored shotCornerData
//        for ((x, y, velocity, angle) in shortCornerData) {
//            shotData.add(DataPoint((2.0 * Dimensions.cellX - x), y, velocity, angle))
//        }
//
//        // Mirror everything
//        for (i in shotData.indices) {
//            val (x, y, velocity, angle) = shotData[i]
//            shotData.add(DataPoint(x, 141.5 - y, velocity, angle))
//        }
//    }
//
//    fun getShot(x: Double, y: Double, hiveOnRight: Boolean): ShotParameters {
//        if (shotData.isEmpty()) {
//            generateTable()
//        }
//
//        var totalWeight = 0.0
//        var weightedVelSum = 0.0
//        var weightedAngleSum = 0.0
//
//        for (i in shotData.indices) {
//            val point = shotData[i]
//            val dx = if (hiveOnRight) (x - point.x) else -(x - point.x)
//            val dy = y - point.y
//            val distSq = dx * dx + dy * dy
//
//            // Exact match check (distSq < EPSILON^2)
//            if (distSq < 1e-12) {
//                return ShotParameters(point.velocity, point.angle)
//            }
//
//            // Weight = 1 / dist^2
//            val weight = 1.0 / distSq
//            totalWeight += weight
//            weightedVelSum += point.velocity * weight
//            weightedAngleSum += point.angle * weight
//        }
//
//        if (totalWeight < 1e-9) return ShotParameters(0.0, 0.0)
//
//        return ShotParameters(
//            weightedVelSum / totalWeight,
//            weightedAngleSum / totalWeight
//        )
//    }
//
//    fun applyShot(params: ShotParameters, robot: BeaverRobot) {
//        robot.hood.toPos(params.angle)
//        robot.shooter.spinAtSpeed(params.velocity).schedule()
//    }
//}