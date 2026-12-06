package org.firstinspires.ftc.teamcode.mechanisms

import com.qualcomm.robotcore.hardware.Gamepad
import dev.nextftc.robot.Mechanism
import dev.nextftc.hardware.actuators.NextMotor

class Drivetrain : Mechanism {
    lateinit var gamepad: Gamepad
    var driveScalar = 0.95
    val frontLeft = NextMotor("frontLeft")
    val frontRight = NextMotor("frontRight")
    val backLeft = NextMotor("backLeft")
    val backRight = NextMotor("backRight")

    init {
        frontLeft.zeroPowerBehavior = NextMotor.ZeroPowerBehavior.BRAKE
        frontRight.zeroPowerBehavior = NextMotor.ZeroPowerBehavior.BRAKE
        backLeft.zeroPowerBehavior = NextMotor.ZeroPowerBehavior.BRAKE
        backRight.zeroPowerBehavior = NextMotor.ZeroPowerBehavior.BRAKE
        frontRight.direction = NextMotor.Direction.REVERSE
        backRight.direction = NextMotor.Direction.REVERSE

        for (motor in arrayOf(frontLeft, frontRight, backLeft, backRight)) {
            motor.zeroPowerBehavior = NextMotor.ZeroPowerBehavior.BRAKE
        }
    }

    fun startDrivetrain(gamepad: Gamepad) {
        this.gamepad = gamepad
    }

    fun applyDrivetrain() {
        fun format(x: Float): Double {
            return x.toDouble()
        }

        val x = format(gamepad.left_stick_x)
        val y = format(-gamepad.left_stick_y)
        val rx = format(gamepad.right_stick_x)

        frontLeft.throttle = ( ( (y + x + rx) * driveScalar ).coerceIn(-1.0, 1.0) * .956)
        frontRight.throttle = ( ( (y - x - rx) * driveScalar).coerceIn(-1.0, 1.0) * 1.0)
        backLeft.throttle = ( ( (y - x + rx) * driveScalar).coerceIn(-1.0, 1.0) * .957)
        backRight.throttle = ( ( (y + x - rx) * driveScalar).coerceIn(-1.0, 1.0) * .936)
    }

    override fun periodic() {
        if (::gamepad.isInitialized) applyDrivetrain()
    }
}