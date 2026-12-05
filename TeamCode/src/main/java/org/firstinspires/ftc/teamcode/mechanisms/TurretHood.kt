package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.ivy.Command
import com.pedropathing.math.Pose
import dev.nextftc.hardware.actuators.NextServo
import dev.nextftc.robot.Mechanism
import org.firstinspires.ftc.teamcode.core.RobotHardware

class TurretHood : Mechanism {
    val servo1 = NextServo(RobotHardware.S_HOOD_1.deviceName) // Normal
    // val servo2 = NextServo(RobotHardware.S_HOOD_2.deviceName) // Inverted

    var targetPosition = 0.0
    var manualOffset = 0.0

    val ANGLE_MIN = 0.52
    val ANGLE_MAX = 0.62

    fun updateServos(): Command = instant {
        servo1.position = (targetPosition + manualOffset).coerceIn(ANGLE_MIN, ANGLE_MAX)
        // servo2.position = 1 - (targetPosition + manualOffset).coerceIn(ANGLE_MIN, ANGLE_MAX)
    }

    fun toPos(pos: Double): Command = instant {
        targetPosition = pos
        updateServos().schedule()
    }

    fun adjustAngle(adj: Double) : Command = instant {
        targetPosition = (targetPosition + adj).coerceIn(ANGLE_MIN, ANGLE_MAX)
        updateServos().schedule()
    }

    fun angleUp() = toPos(ANGLE_MAX)
    fun angleDown() = toPos(ANGLE_MIN)
}