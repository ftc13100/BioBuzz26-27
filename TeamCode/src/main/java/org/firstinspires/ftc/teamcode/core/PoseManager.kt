package org.firstinspires.ftc.teamcode.core

import com.pedropathing.math.Pose
import org.firstinspires.ftc.teamcode.utils.PoseUtils
object PoseManager {
    val center = Pose(0.0, 0.0, 0.0)
    val d = Dimensions
    val masterResetPose = Pose(d.robotLengthCenterBack, d.robotWidthCenter, 0.0)
    var EndPose: Pose = masterResetPose
    var redAlliance = true

    val baseResetPostions = arrayOf(
        // Right Corner
        Pose(d.robotLengthCenterBack, d.robotWidthCenter, 0.0),
        Pose(d.robotWidthCenter, d.robotLengthCenterBack, Math.toRadians(90.0)),
        // Right Side Flower
        Pose(d.robotLengthCenterBack, d.distanceFlowerEdgeFieldRightCorner - d.robotWidthCenter, 0.0),
        Pose(d.robotWidthCenter, d.distanceFlowerEdgeFieldRightCorner - d.robotLengthCenterBack, Math.toRadians(90.0)),
        // Left Side Flower
        Pose(d.robotLengthCenterBack, d.distanceFlowerEdgeFieldRightCorner + d.flowerLength + d.robotWidthCenter, 0.0),
        Pose(d.robotWidthCenter, d.distanceFlowerEdgeFieldRightCorner + d.flowerLength + d.robotLengthCenterBack, Math.toRadians(90.0)),
    )

    var resetPoses = ArrayList<Pose>()

    init {
        var rotation = 0.0
        for (i in 1..4) {
            baseResetPostions.forEach { resetPoses.add(PoseUtils.rotatePose(it, center, rotation)) }
            rotation += Math.PI / 2
        }
    }

    fun getResetPose(robotPose: Pose): Pose {
        var closestPose = resetPoses[0]
        var closestPoseDist = PoseUtils.getPoseDistance(robotPose, closestPose)

        for (pose in resetPoses) {
            val dist = PoseUtils.getPoseDistance(robotPose, pose)
            if (dist < closestPoseDist) {
                closestPose = pose; closestPoseDist = dist
            }
        }

        return closestPose
    }
}
