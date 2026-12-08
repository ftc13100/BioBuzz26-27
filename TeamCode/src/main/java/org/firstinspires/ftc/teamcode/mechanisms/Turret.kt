package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.follower.Follower
import com.qualcomm.robotcore.robot.Robot
import dev.nextftc.hardware.actuators.NextMotor
import dev.nextftc.hardware.actuators.NextServo
import dev.nextftc.robot.Mechanism
import org.firstinspires.ftc.teamcode.core.OctoquadPorts
import org.firstinspires.ftc.teamcode.core.RobotHardware
import org.firstinspires.ftc.teamcode.utils.BiLinearShooter
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

class Turret(val follower: Follower, val hiveManager: HiveManager, val octoquadReader: OctoquadReader) : Mechanism {
    val servo = NextServo(RobotHardware.S_TURRET.deviceName, cacheTolerance = 0.0009)
    val LIMIT_LOW = 6.1
    val LIMIT_HIGH = 356.6

    var targetServoPosition = 0.5
    var targetAngleRobotRef: Double = 180.0
    var targetAngleField: Double = 270.0
    var angularVel = 0.0

    @JvmField var goalTrackingActive = false
    @JvmField var kVF = -0.0
    @JvmField var TURRET_OFFSET = -2.56549
    @JvmField var manualOffsetAngle: Double = 0.0

    var turretX = 0.0
    var turretY = 0.0
    var targetReached = false
    var relPos = 0.0

    init {
        servo.setPwmRange(500.0, 2500.0)
    }

    override fun periodic() {
        if (!goalTrackingActive) return

        val robotPose = follower.pose()
        val robotVelocity = follower.velocity()
        
        angularVel = robotVelocity.omega

        // Robot heading in degrees for offset calculation
        var robotHeading = Math.toDegrees(robotPose.heading())
        if (robotHeading < 0.0) robotHeading += 360.0
        val turretRobotAdj = 360.0 - robotHeading

        // Turret field position
        turretX = robotPose.x() + TURRET_OFFSET * cos(robotPose.heading())
        turretY = robotPose.y() + TURRET_OFFSET * sin(robotPose.heading())

        val goal = hiveManager.getTargetPose(follower.pose().x())

        val dx = goal.x() - turretX
        val dy = goal.y() - turretY

        var targetAngleRad = atan2(dy, dx)
        targetAngleField = Math.toDegrees(targetAngleRad)
        if (targetAngleField < 0.0) targetAngleField += 360.0

        val targetAngleAV = targetAngleField + turretRobotAdj + (angularVel * kVF)
        toAngle(targetAngleAV + manualOffsetAngle)

        val turretVelocity = abs(octoquadReader.getVelocity(OctoquadPorts.Q_TURRET.channel))
        relPos = octoquadReader.getPosition(OctoquadPorts.Q_TURRET.channel).toDouble()

        targetReached = turretVelocity < 100
    }

    fun toAngle(angle: Double) {
        targetAngleRobotRef = angle % 360.0
        if (targetAngleRobotRef < 0.0) targetAngleRobotRef += 360.0

        val clampedAngle = targetAngleRobotRef.coerceIn(LIMIT_LOW, LIMIT_HIGH)
        targetServoPosition = (clampedAngle - LIMIT_LOW) / (LIMIT_HIGH - LIMIT_LOW)
        
        servo.position = targetServoPosition
    }

    fun trackTarget() { goalTrackingActive = true }

    fun stopTracking() { goalTrackingActive = false }
}
