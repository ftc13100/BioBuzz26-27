package org.firstinspires.ftc.teamcode.mechanisms

import com.bylazar.configurables.annotations.Configurable
import com.pedropathing.follower.Follower
import com.pedropathing.math.Pose
import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorEx
import dev.nextftc.hardware.actuators.NextServo
import dev.nextftc.robot.Mechanism
import dev.nextftc.hardware.RobotController.hardwareMap
import org.firstinspires.ftc.teamcode.BeaverRobot
import org.firstinspires.ftc.teamcode.core.RobotHardware
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Configurable
class Turret(val follower: Follower, val hiveManager: HiveManager) : Mechanism {
    val servo = NextServo(RobotHardware.S_TURRET.deviceName, cacheTolerance = 0.0009)
    val encoder = hardwareMap.get(DcMotorEx::class.java, RobotHardware.Q_TURRET.deviceName)
    val LIMIT_LOW = 6.1
    val LIMIT_HIGH = 356.6

    var targetServoPosition = 0.5
    var targetAngleRobotRef: Double = 180.0
    var targetAngleField: Double = 270.0

    var goalTrackingActive = false
    var TURRET_OFFSET = -2.56549
    var manualOffsetAngle: Double = 0.0

    companion object {
        @JvmField var kVF = -4.5
        @JvmField var positionLookahead = 0.6
    }

    var positionLookahead: Double
        get() = Turret.positionLookahead
        set(value) { Turret.positionLookahead = value }

    var kVF: Double
        get() = Turret.kVF
        set(value) { Turret.kVF = value }

    var turretX = 0.0
    var turretY = 0.0
    var targetReached = false
    var relPosOffset = 0.0
    var relPos = 0.0
    var previousRelPos = 0.0
    var velocity = 0.0

    init {
        servo.setPwmRange(500.0, 2500.0)
    }

    override fun periodic() {
        previousRelPos = relPos
        relPos = (-(encoder.currentPosition / 8192.0) * 360.0 + relPosOffset)
        velocity = relPos - previousRelPos

        targetReached = velocity < 50

        if (targetReached) relPosOffset = targetAngleRobotRef - relPos

        if (!goalTrackingActive) return

        val robotPose = follower.pose()
        val robotVelocity = follower.velocity()

        val projectedRobotPose = Pose(
            robotPose.x() + (robotVelocity.vx * positionLookahead),
            robotPose.y() + (robotVelocity.vy * positionLookahead),
            robotPose.heading() + (robotVelocity.omega * positionLookahead)
        )

        // Robot heading in degrees for offset calculation
        var robotHeading = Math.toDegrees(robotPose.heading())
        if (robotHeading < 0.0) robotHeading += 360.0
        val turretRobotAdj = 360.0 - robotHeading

        // Turret field position
        turretX = projectedRobotPose.x() + TURRET_OFFSET * cos(projectedRobotPose.heading())
        turretY = projectedRobotPose.y() + TURRET_OFFSET * sin(projectedRobotPose.heading())

        val goal = hiveManager.getTargetPose(follower.pose().x())

        val dx = goal.x() - turretX
        val dy = goal.y() - turretY

        val targetAngleRad = atan2(dy, dx)
        targetAngleField = Math.toDegrees(targetAngleRad)
        if (targetAngleField < 0.0) targetAngleField += 360.0

        val targetAngleAV = targetAngleField + turretRobotAdj + (robotVelocity.omega * kVF)
        toAngle(targetAngleAV + manualOffsetAngle)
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
