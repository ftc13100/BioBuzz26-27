package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.ivy.Command
import com.qualcomm.robotcore.hardware.DigitalChannel
import dev.nextftc.hardware.RobotController.hardwareMap
import dev.nextftc.hardware.actuators.NextMotor
import dev.nextftc.robot.Mechanism
import org.firstinspires.ftc.teamcode.core.RobotHardware
import kotlin.math.abs

class Transfer : Mechanism {
    val motor = NextMotor(RobotHardware.M_TRANSFER.deviceName)
    val encoder = NextMotor(RobotHardware.Q_TRANSFER.deviceName)
//    val beambreaks = arrayOf(
//        hardwareMap.get(DigitalChannel::class.java, RobotHardware.D_BEAM_BREAK_1.deviceName),
//        hardwareMap.get(DigitalChannel::class.java, RobotHardware.D_BEAM_BREAK_2.deviceName),
//        hardwareMap.get(DigitalChannel::class.java, RobotHardware.D_BEAM_BREAK_3.deviceName)
//    )

    val isRunning: Boolean
        get() = abs(motor.throttle) > 0.1

    init {
        motor.direction = NextMotor.Direction.REVERSE
    }

    fun slowIn(): Command = Command.build()
        .setStart { motor.throttle = 0.4 }
        .setEnd { _ -> motor.throttle = 0.0 }
        .requiring(this)

    fun outtake(): Command = Command.build()
        .setStart { motor.throttle = -0.4 }
        .setEnd { _ -> motor.throttle = 0.0 }
        .requiring(this)

    fun shoot(): Command = Command.build()
        .setStart { motor.throttle = 0.5 }
        .setEnd { _ -> motor.throttle = 0.0 }
        .requiring(this)

    fun stop(): Command = instant { motor.throttle = 0.0 }


    fun shootAuto(): Command = instant {
        motor.throttle = 0.45
    }.requiring(this)
    fun shootAuto2(): Command = instant {
        motor.throttle = 0.50
    }.requiring(this)

    fun slowInAuto(): Command = instant {
        motor.throttle = 0.4
    }.requiring(this)

    fun stopAuto(): Command = instant {
        motor.throttle = 0.0
    }.requiring(this)

    fun getBallCount(): Int {
        var count = 0
//        for (beambreak in beambreaks) if (beambreak.state) count++
        return count
    }
}