package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.follower.Follower
import com.pedropathing.math.Pose
import com.qualcomm.robotcore.hardware.AnalogInput
import com.qualcomm.robotcore.hardware.DcMotorEx
import com.qualcomm.robotcore.hardware.Servo
import dev.nextftc.control.feedback.PIDCoefficients
import dev.nextftc.control.feedback.PIDController
import dev.nextftc.hardware.RobotController.hardwareMap
import dev.nextftc.hardware.actuators.NextCRServo
import dev.nextftc.hardware.sensors.NextAnalogInput
import dev.nextftc.robot.Mechanism
import org.firstinspires.ftc.teamcode.core.RobotHardware
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

class InfiniteTurret(val follower: Follower, val hiveManager: HiveManager) : Mechanism {
    val servo1 = NextCRServo(RobotHardware.S_TURRET_1.deviceName)
    val servo2 = NextCRServo(RobotHardware.S_TURRET_2.deviceName).reverse()
    val absoluteEncoder = NextAnalogInput({ hardwareMap.get(AnalogInput::class.java, RobotHardware.A_TURRET.deviceName) })
    val relativeEncoder = hardwareMap.get(DcMotorEx::class.java, RobotHardware.Q_TURRET.deviceName)

    enum class State { PID, MANUAL }
    var state = State.MANUAL

    val ENCODER_MAX = 4000.0
    val ABS_ENC_V_MAX = 3.225
    var TURRET_OFFSET = -2.56549

    var initialized = false
    var goalTrackingActive = true

    var relativeEncoderOffset = 0.0
    var relativePosition = 0.0
    val absolutePosition: Double get() { return prettyFormat(relativePosition + relativeEncoderOffset, ENCODER_MAX) }
    val absoluteAngle: Double get() { return (absolutePosition / ENCODER_MAX) * 360.0 }

    var targetAngleField = 0.0
    var targetAngle = 0.0
    val targetPosition: Double get() { return (targetAngle / 360.0) * ENCODER_MAX }
    var targetReached = false
    var manualOffset = 0.0

    var turretX = 0.0
    var turretY = 0.0

    companion object {
        @JvmField var kVF = -0.0
        @JvmField var positionLookahead = 0.0
        @JvmField var kP = -0.0015
        @JvmField var kD = -0.000033
    }

    var positionLookahead: Double
        get() = InfiniteTurret.positionLookahead
        set(value) { InfiniteTurret.positionLookahead = value }

    var kVF: Double
        get() = InfiniteTurret.kVF
        set(value) { InfiniteTurret.kVF = value }

    var kP: Double
        get() = InfiniteTurret.kP
        set(value) { InfiniteTurret.kP = value }

    var kD: Double
        get() = InfiniteTurret.kD
        set(value) { InfiniteTurret.kD = value }

    init {
        collectOffset()
    }

    override fun periodic() {
        if (!initialized) return

        updateAngularPosition()
        if (goalTrackingActive) updateTargetPosition()

        if (state == State.PID) {
            updateServoThrottle()
        }
    }

    fun enableTracking() = instant { goalTrackingActive = true }
    fun disableTracking() = instant { goalTrackingActive = false }

    fun setThrottle(throttle: Double) {
        servo1.power = throttle
        servo2.power = throttle
    }

    fun collectOffset() {
        updateAngularPosition()

        val absoluteTicks = (absoluteEncoder.rawVoltage.magnitude / ABS_ENC_V_MAX) * ENCODER_MAX

        relativeEncoderOffset = getWrappedError(absoluteTicks, relativePosition)

        initialized = true
    }

    fun updateAngularPosition() {
        relativePosition = relativeEncoder.currentPosition.toDouble()
    }

    fun updateTargetPosition() {
        // Positioning
        val robotPose = follower.pose()
        val robotVelocity = follower.velocity()

        val projectedRobotPose = Pose(
            robotPose.x() + (robotVelocity.vx * positionLookahead),
            robotPose.y() + (robotVelocity.vy * positionLookahead),
            robotPose.heading() + (robotVelocity.omega * positionLookahead)
        )

        val robotHeading = prettyFormat(Math.toDegrees(robotPose.heading()), 360.0)
        val turretRobotAdj = 360.0 - robotHeading

        turretX = projectedRobotPose.x() + TURRET_OFFSET * cos(projectedRobotPose.heading())
        turretY = projectedRobotPose.y() + TURRET_OFFSET * sin(projectedRobotPose.heading())

        val goal = hiveManager.getTargetPose(follower.pose().x())

        // Position Calculation
        val dx = goal.x() - turretX
        val dy = goal.y() - turretY

        val targetAngleRad = atan2(dy, dx)
        targetAngleField = prettyFormat(Math.toDegrees(targetAngleRad), 360.0)

        val targetAngleAV = targetAngleField + turretRobotAdj + (robotVelocity.omega * kVF)
        targetAngle = targetAngleAV + manualOffset
    }

    fun updateServoThrottle() {
        val controller = PIDController(PIDCoefficients(Companion.kP, 0.0, kD))
        val error = (getWrappedError(targetAngle, absolutePosition / ENCODER_MAX * 360.0) / 360.0) * ENCODER_MAX
        setThrottle(controller.calculate(error = error).coerceIn(-1.0, 1.0))
    }

    fun prettyFormat(num: Double, max: Double): Double {
        return ((num % max) + max) % max
    }

    fun getWrappedError(target: Double, current: Double): Double {
        return ((target - current + 180.0) % 360.0 + 360.0) % 360.0 - 180.0
    }
}