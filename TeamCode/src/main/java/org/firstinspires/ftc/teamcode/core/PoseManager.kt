package org.firstinspires.ftc.teamcode.core

import com.pedropathing.math.Pose
import org.firstinspires.ftc.teamcode.utils.PoseUtils
object PoseManager {
    val center = Pose(0.0, 0.0, 0.0)
    val d = Dimensions
    val masterResetPose = Pose(84.75, 10.2, Math.toRadians(270.0))
    val cornerResetPose = Pose(d.robotWidthCenter, 10.2, Math.toRadians(270.0))
    var EndPose: Pose = Pose(70.75, 70.75, Math.toRadians(90.0))
    var redAlliance = true

    //    val baseResetPostions = arrayOf(
//        // Right Corner
//        Pose(d.robotLengthCenterIntake, d.robotWidthCenter, Math.toRadians(180.0)),
//        Pose(d.robotWidthCenter, d.robotLengthCenterIntake, Math.toRadians(270.0)),
//        // Right Side Flower
//        Pose(d.robotLengthCenterIntake, d.distanceFlowerEdgeFieldRightCorner - d.robotWidthCenter, Math.toRadians(180.0)),
//        Pose(d.robotWidthCenter, d.distanceFlowerEdgeFieldRightCorner - d.robotLengthCenterIntake, Math.toRadians(270.0)),
//        // Left Side Flower
//        Pose(d.robotLengthCenterIntake, d.distanceFlowerEdgeFieldRightCorner + d.flowerLength + d.robotWidthCenter, Math.toRadians(180.0)),
//        Pose(d.robotWidthCenter, d.distanceFlowerEdgeFieldRightCorner + d.flowerLength + d.robotLengthCenterIntake, Math.toRadians(270.0)),
//    )
//
    var resetPoses = arrayListOf(
        Pose(86.2, 11.5, Math.toRadians(270.0)),
        Pose(130.0, 86.2, Math.toRadians(0.0)),
        Pose(55.3, 130.0, Math.toRadians(90.0)),
        Pose(11.5, 55.3, Math.toRadians(180.0))
    )

    fun getResetPose(robotPose: Pose): Pose {
//        var closestPose = resetPoses[0]
//        var closestPoseDist = PoseUtils.getPoseDistance(robotPose, closestPose)
//
//        for (pose in resetPoses) {
//            val dist = PoseUtils.getPoseDistance(robotPose, pose)
//            if (dist < closestPoseDist) {
//                closestPose = pose; closestPoseDist = dist
//            }
//        }

        return masterResetPose
    }
}