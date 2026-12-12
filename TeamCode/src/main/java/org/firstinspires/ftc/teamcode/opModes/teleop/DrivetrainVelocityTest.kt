//package org.firstinspires.ftc.teamcode.opmodes.teleop
//
//import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
//import com.qualcomm.robotcore.eventloop.opmode.TeleOp
//import com.qualcomm.robotcore.hardware.DcMotor
//import com.qualcomm.robotcore.hardware.DcMotorEx
//import com.qualcomm.robotcore.hardware.DcMotorSimple
//
//@TeleOp(name = "Drivetrain Velocity Test", group = "TeleOp")
//class DrivetrainVelocityTest : LinearOpMode() {
//
//    override fun runOpMode() {
//        val frontLeft = hardwareMap.get(DcMotorEx::class.java, "frontLeft").apply {
//            direction = DcMotorSimple.Direction.FORWARD
//            zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
//        }
//        val frontRight = hardwareMap.get(DcMotorEx::class.java, "frontRight").apply {
//            direction = DcMotorSimple.Direction.REVERSE
//            zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
//        }
//        val backLeft = hardwareMap.get(DcMotorEx::class.java, "backLeft").apply {
//            direction = DcMotorSimple.Direction.FORWARD
//            zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
//        }
//        val backRight = hardwareMap.get(DcMotorEx::class.java, "backRight").apply {
//            direction = DcMotorSimple.Direction.REVERSE
//            zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
//        }
//
//        val motors = arrayOf(frontLeft, frontRight, backLeft, backRight)
//        val names = arrayOf("frontLeft", "frontRight", "backLeft", "backRight")
//
//        telemetry.addLine("Initialized. Press START.")
//        telemetry.update()
//
//        waitForStart()
//
//        var lastTime = System.currentTimeMillis()
//
//        while (opModeIsActive()) {
//            val now = System.currentTimeMillis()
//            val loopTimeMs = now - lastTime
//            lastTime = now
//
//            val y = -gamepad1.left_stick_y.toDouble()
//            val x = gamepad1.left_stick_x.toDouble()
//            val rx = gamepad1.right_stick_x.toDouble()
//
//            frontLeft.power = (y + x + rx).coerceIn(-1.0, 1.0)
//            frontRight.power = (y - x - rx).coerceIn(-1.0, 1.0)
//            backLeft.power = (y - x + rx).coerceIn(-1.0, 1.0)
//            backRight.power = (y + x - rx).coerceIn(-1.0, 1.0)
//
//            telemetry.addData("Loop Time", "%d ms", loopTimeMs)
//            telemetry.addLine("---------------------------------------------------------")
//            telemetry.addLine("%-12s | %-6s | %-10s | %-12s".format("Motor", "Power", "Position", "Vel (ticks/s)"))
//            telemetry.addLine("---------------------------------------------------------")
//
//            for (i in motors.indices) {
//                val m = motors[i]
//                telemetry.addLine("%-12s | %-6.2f | %-10d | %-12.1f".format(
//                    names[i],
//                    m.power,
//                    m.currentPosition,
//                    m.velocity
//                ))
//            }
//            telemetry.addLine("---------------------------------------------------------")
//            telemetry.update()
//        }
//    }
//}
