package org.firstinspires.ftc.teamcode.utils

import com.pedropathing.math.Pose
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object PoseUtils {
    fun getPoseDistance(p1: Pose, p2: Pose): Double {
        val dx = p1.x() - p2.x()
        val dy = p1.y() - p2.y()
        if (abs(p1.heading() - p2.heading()) > Math.toRadians(10.0)) return sqrt(dx * dx + dy * dy) * 2
        else return sqrt(dx * dx + dy * dy)
    }

    fun rotatePose(target: Pose, center: Pose, angleRadians: Double): Pose {
        val dx = target.x() - center.x()
        val dy = target.y() - center.y()

        val cos = cos(angleRadians)
        val sin = sin(angleRadians)

        val rotatedDx = dx * cos - dy * sin
        val rotatedDy = dx * sin + dy * cos

        val newX = center.x() + rotatedDx
        val newY = center.y() + rotatedDy
        val newHeading = target.heading() + angleRadians

        return Pose(newX, newY, newHeading)
    }

    fun mirrorPoseX(pose: Pose): Pose {
        return Pose(141.5 - pose.x(), pose.y(), Math.PI - pose.heading())
    }

    fun mirrorPoseY(pose: Pose): Pose {
        return Pose(pose.x(), 141.5 - pose.y(), Math.PI - pose.heading())
    }

    fun mirrorPoseAlongX(pose: Pose, pivot: Double): Pose {
        return Pose(2.0 * pivot - pose.x(), pose.y(), Math.PI - pose.heading())
    }
}