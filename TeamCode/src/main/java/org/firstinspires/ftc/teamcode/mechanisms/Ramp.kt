package org.firstinspires.ftc.teamcode.mechanisms

import dev.nextftc.hardware.actuators.NextServo
import dev.nextftc.robot.Mechanism
import org.firstinspires.ftc.teamcode.core.RobotHardware

class Ramp : Mechanism {
    val servo = NextServo(RobotHardware.S_RAMP.deviceName)
    var up = true
    var servoOffset = 0.0

    fun lift() = instant {
        servo.position = (0.67 + servoOffset).coerceIn(0.0, 1.0)
        up = true
    }
    fun deploy() = instant {
        servo.position = (0.29 + servoOffset).coerceIn(0.0, 1.0)
        up = false
    }

    fun switchPosition() {
        if (up) deploy().schedule()
        else lift().schedule()
    }

    fun updatePosition() {
        if (up) lift().schedule()
        else deploy().schedule()
    }
}