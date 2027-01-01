package org.firstinspires.ftc.teamcode.mechanisms

import dev.nextftc.hardware.actuators.NextServo
import dev.nextftc.robot.Mechanism
import org.firstinspires.ftc.teamcode.core.RobotHardware

class IndicatorLED : Mechanism {
    val led1 = NextServo(RobotHardware.PWM_LED_1.deviceName)

    fun setColorRed() = instant { led1.position = 0.28 }
    fun setColorYellow() = instant { led1.position = 0.38 }
    fun setColorGreen() = instant { led1.position = 0.44 }
    fun turnOff() = instant { led1.position = 0.0 }
}