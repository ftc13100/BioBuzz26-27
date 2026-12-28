package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.ivy.Command
import dev.nextftc.hardware.actuators.NextServo
import dev.nextftc.robot.Mechanism
import org.firstinspires.ftc.teamcode.core.RobotHardware

class Hood : Mechanism {
    val servo = NextServo(RobotHardware.S_HOOD_1.deviceName, cacheTolerance = 0.0005)

    var targetPosition = 0.52
    var manualOffset = 0.0

    // use SERVO_DOWN so that we don't have to redo lut
    val ANGLE_MIN = 0.52
    val ANGLE_MAX = 0.67
    val SERVO_DOWN = 0.76

    override fun periodic() {
        val angle = (targetPosition + manualOffset).coerceIn(ANGLE_MIN, ANGLE_MAX)
        servo.position = SERVO_DOWN - (angle - ANGLE_MIN)
    }

    fun toPos(pos: Double) {
        targetPosition = pos.coerceIn(ANGLE_MIN, ANGLE_MAX)
    }

    fun adjustAngle(adj: Double) {
        targetPosition = (targetPosition + adj).coerceIn(ANGLE_MIN, ANGLE_MAX)
    }

    fun toPosCommand(pos: Double): Command = instant { toPos(pos) }
    fun adjustAngleCommand(adj: Double): Command = instant { adjustAngle(adj) }

    fun angleUp() = toPos(ANGLE_MAX)
    fun angleDown() = toPos(ANGLE_MIN)
}
