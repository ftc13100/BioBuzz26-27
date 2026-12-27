package org.firstinspires.ftc.teamcode.mechanisms

import dev.nextftc.hardware.actuators.NextServo
import dev.nextftc.robot.Mechanism
import org.firstinspires.ftc.teamcode.core.RobotHardware

class Ramp : Mechanism {
    val servo = NextServo(RobotHardware.S_RAMP.deviceName)
    var up = true

    fun lift() = instant {
        servo.position = 0.72
        up = true
    }
    fun deploy() = instant {
        servo.position = 0.35
        up = false
    }

    fun switchPosition() {
        if (up) deploy().schedule()
        else lift().schedule()
    }
}