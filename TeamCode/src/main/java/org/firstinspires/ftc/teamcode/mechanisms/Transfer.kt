package org.firstinspires.ftc.teamcode.mechanisms

import com.bylazar.configurables.annotations.Configurable
import com.pedropathing.ivy.Command
import com.qualcomm.robotcore.hardware.DigitalChannel
import dev.nextftc.hardware.RobotController.hardwareMap
import dev.nextftc.hardware.actuators.NextMotor
import dev.nextftc.robot.Mechanism
import org.firstinspires.ftc.teamcode.core.RobotHardware
import org.firstinspires.ftc.teamcode.core.TimingManager
import org.firstinspires.ftc.teamcode.opmodes.teleop.MainTeleOp
import kotlin.math.abs

@Configurable
class Transfer : Mechanism {
    companion object {
        @JvmField var kP = 0.0
        @JvmField var kD = 0.0
        @JvmField var kS = 0.065
        @JvmField var kV = 0.000415
        @JvmField var kA = 0.0

        @JvmField var targetVelocity = 0.0
        @JvmField var manualOffset = 0.0
    }

    var kP: Double
        get() = Transfer.kP
        set(value) { Transfer.kP = value }

    var kD: Double
        get() = Transfer.kD
        set(value) { Transfer.kD = value }

    var kS: Double
        get() = Transfer.kS
        set(value) { Transfer.kS = value }

    var kV: Double
        get() = Transfer.kV
        set(value) { Transfer.kV = value }

    var kA: Double
        get() = Transfer.kA
        set(value) { Transfer.kA = value }

    var targetVelocity: Double
        get() = Transfer.targetVelocity
        set(value) { Transfer.targetVelocity = value }

    var manualOffset: Double
        get() = Transfer.manualOffset
        set(value) { Transfer.manualOffset = value }

    val motor = NextMotor(RobotHardware.M_TRANSFER.deviceName)
    val encoder = NextMotor(RobotHardware.Q_TRANSFER.deviceName)

    val MAX_SPEED = 9999.0
    var active = false
    var outerBallSpinDuration = 0.0
    var usePID = true

    val isRunning: Boolean
        get() = abs(motor.throttle) > 0.1

    val velocity: Double
        get() {
            return encoder.encoderVelocity.magnitude
        }

    fun setTarget(target: Double) = instant {
        targetVelocity = target
        active = target > 0.0
    }

    fun gripIn(): Command = Command.build()
        .setStart {
            targetVelocity = 500.0
            active = true
        }
        .setEnd { _ -> targetVelocity = 0.0 }
        .requiring(this)

    fun slowIn(): Command = Command.build()
        .setStart {
            targetVelocity = 1100.0
            active = true
        }
        .setEnd { _ -> targetVelocity = 0.0 }
        .requiring(this)

    fun outtake(): Command = Command.build()
        .setStart {
            targetVelocity = -1100.0
            active = true
        }
        .setEnd { _ -> targetVelocity = 0.0 }
        .requiring(this)

    fun shoot(): Command = Command.build()
        .setStart {
            targetVelocity = 1000.0
            active = true
        }
        .setEnd { _ -> targetVelocity = 0.0 }
        .requiring(this)

    fun stop(): Command = instant {
        active = false
        targetVelocity = 0.0
        motor.throttle = 0.0
    }

    fun shootAuto(): Command = instant {
        active = false
        motor.throttle = 0.39
    }.requiring(this)

    fun slowInAuto(): Command = instant {
        active = false
        motor.throttle = 0.4
    }.requiring(this)

    fun stopAuto(): Command = instant {
        active = false
        targetVelocity = 0.0
        motor.throttle = 0.0
    }.requiring(this)

    override fun periodic() {
        if (usePID) applyMotorPID()
    }

    fun applyMotorPID() {
        if (!active) return

        if (targetVelocity == 0.0) motor.throttle = 0.0

        val effectiveTarget = (targetVelocity + manualOffset).coerceIn(-MAX_SPEED, MAX_SPEED)
        val currentVel = abs(velocity)

        motor.velocityConstants.apply {
            this.kP = this@Transfer.kP
            this.kD = this@Transfer.kD
            this.kS = this@Transfer.kS
            this.kV = this@Transfer.kV
            this.kA = this@Transfer.kA
        }

        val pidPower = motor.velocityPID.calculate(
            reference = effectiveTarget,
            measured = currentVel
        )
        val ffPower = motor.velocityFF.calculate(effectiveTarget)

        setThrottle((pidPower + ffPower).coerceIn(-1.0, 1.0))
    }

    fun setThrottle(throttle: Double) { motor.throttle = throttle }
}