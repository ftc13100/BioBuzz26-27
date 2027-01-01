package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.follower.Follower
import com.qualcomm.robotcore.hardware.Gamepad
import dev.nextftc.hardware.actuators.NextMotor
import dev.nextftc.robot.Mechanism

import kotlin.math.cos
import kotlin.math.sin

class Drivetrain : Mechanism {
    lateinit var gamepad: Gamepad
    lateinit var follower: Follower
    var driveScalar = 0.95
    val frontLeft = NextMotor("frontLeft")
    val frontRight = NextMotor("frontRight")
    val backLeft = NextMotor("backLeft")
    val backRight = NextMotor("backRight")
    var gamepadInitialized = false
    var fieldCentric = false

    init {
        frontRight.direction = NextMotor.Direction.REVERSE
        backRight.direction = NextMotor.Direction.REVERSE

        for (motor in arrayOf(frontLeft, frontRight, backLeft, backRight)) {
            motor.zeroPowerBehavior = NextMotor.ZeroPowerBehavior.BRAKE
        }
    }

    fun startDrivetrain(gamepad: Gamepad, follower: Follower) {
        this.gamepad = gamepad
        this.follower = follower
    }

    fun applyDrivetrain() {
        val rawX = gamepad.left_stick_x.toDouble()
        val rawY = -gamepad.left_stick_y.toDouble()
        val rx = gamepad.right_stick_x.toDouble()

        val x: Double
        val y: Double

        if (fieldCentric && ::follower.isInitialized) {
            val heading = follower.pose().heading()
            x = rawX * cos(heading) + rawY * sin(heading)
            y = -rawX * sin(heading) + rawY * cos(heading)
        } else {
            x = rawX
            y = rawY
        }

        frontLeft.throttle = ((y + x + rx) * driveScalar).coerceIn(-1.0, 1.0)
        frontRight.throttle = ((y - x - rx) * driveScalar).coerceIn(-1.0, 1.0)
        backLeft.throttle = ((y - x + rx) * driveScalar).coerceIn(-1.0, 1.0)
        backRight.throttle = ((y + x - rx) * driveScalar).coerceIn(-1.0, 1.0)
    }

    override fun periodic() {
        if (gamepadInitialized) applyDrivetrain()
        else if (::gamepad.isInitialized) gamepadInitialized = true
    }
}