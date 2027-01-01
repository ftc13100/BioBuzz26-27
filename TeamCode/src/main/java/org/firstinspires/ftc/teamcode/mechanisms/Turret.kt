package org.firstinspires.ftc.teamcode.mechanisms

import com.bylazar.configurables.annotations.Configurable
import com.pedropathing.follower.Follower
import com.pedropathing.math.Pose
import com.qualcomm.robotcore.hardware.AnalogInput
import com.qualcomm.robotcore.hardware.DcMotorEx
import dev.nextftc.control.feedback.PIDCoefficients
import dev.nextftc.control.feedback.PIDController
import dev.nextftc.control.feedforward.SimpleFFCoefficients
import dev.nextftc.control.feedforward.SimpleFeedforward
import dev.nextftc.hardware.RobotController.hardwareMap
import dev.nextftc.hardware.actuators.NextCRServo
import dev.nextftc.hardware.sensors.NextAnalogInput
import dev.nextftc.robot.Mechanism
import org.firstinspires.ftc.teamcode.core.RobotHardware
import org.firstinspires.ftc.teamcode.core.TimingManager
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Configurable
class Turret(val follower: Follower, val hiveManager: HiveManager) : Mechanism {
    val servo1 = NextCRServo(RobotHardware.S_TURRET_1.deviceName)
    val servo2 = NextCRServo(RobotHardware.S_TURRET_2.deviceName)
    val absoluteEncoder = NextAnalogInput({ hardwareMap.get(AnalogInput::class.java, RobotHardware.A_TURRET.deviceName) })
    val relativeEncoder = hardwareMap.get(DcMotorEx::class.java, RobotHardware.Q_TURRET.deviceName)

    enum class State { PID, MANUAL }
    var state = State.MANUAL

    val ABS_ENC_V_MAX = 3.225
    var TURRET_OFFSET = -2.56549

    var goalTrackingActive = true

    var currentAngle = 0.0

    var targetAngleField = 0.0
    var targetAngle = 0.0
    var targetReached = false
    var manualOffset = 0.0

    var turretX = 0.0
    var turretY = 0.0

    companion object {
        @JvmField var kVF = -0.0
        @JvmField var positionLookahead = 0.0
        @JvmField var kP = -0.005
        @JvmField var kD = 0.0
        @JvmField var kS = 0.0
        @JvmField var kV = 0.0
        @JvmField var kA = 0.0
    }

    var positionLookahead: Double
        get() = Turret.positionLookahead
        set(value) { Turret.positionLookahead = value }

    var controller = PIDController(PIDCoefficients(kP, 0.0, kD))
    var feedforward = SimpleFeedforward(SimpleFFCoefficients(kS, kV, kA))

    private var previousTargetAngle = 0.0
    var targetVelocity = 0.0

    override fun periodic() {
        currentAngle = (encoder.rawVoltage.magnitude / ABS_ENC_V_MAX) * 360.0

        if (TimingManager.loopTime > 0.0) {
            val dt = TimingManager.loopTime / 1000.0
            targetVelocity = getWrappedError(targetAngle, previousTargetAngle) / dt
        }
        previousTargetAngle = targetAngle

        controller.coefficients.apply {
            this.kP = Companion.kP
            this.kD = Companion.kD
        }

        feedforward.coefficients.apply {
            this.kS = Companion.kS
            this.kV = Companion.kV
            this.kA = Companion.kA
        }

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
        val error = getWrappedError(targetAngle, currentAngle)
        val pidPower = controller.calculate(error = error)
        val ffPower = feedforward.calculate(targetVelocity)
        setThrottle((pidPower + ffPower).coerceIn(-1.0, 1.0))
    }

    fun prettyFormat(num: Double, max: Double): Double {
        return ((num % max) + max) % max
    }

    fun getWrappedError(target: Double, current: Double): Double {
        return ((target - current + 180.0) % 360.0 + 360.0) % 360.0 - 180.0
    }
}