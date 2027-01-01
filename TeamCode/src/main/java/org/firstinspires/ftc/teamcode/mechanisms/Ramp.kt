package org.firstinspires.ftc.teamcode.mechanisms

import dev.nextftc.hardware.actuators.NextServo
import dev.nextftc.robot.Mechanism
import org.firstinspires.ftc.teamcode.core.RobotHardware

class Ramp : Mechanism {
    val servo1 = NextServo(RobotHardware.S_RAMP_1.deviceName)
    val servo2 = NextServo(RobotHardware.S_RAMP_2.deviceName)

    var up = true
    var targetPosition = 0.0

    fun updatePosition() {
        servo1.position = targetPosition
        servo2.position = 1 - targetPosition
    }

    fun lift() = instant {
        targetPosition = 0.42
        up = true
        updatePosition()
    }

    fun deploy() = instant {
        targetPosition = 0.74
        up = false
        updatePosition()
    }

    fun switchPosition() {
        if (up) deploy().schedule()
        else lift().schedule()
    }
}