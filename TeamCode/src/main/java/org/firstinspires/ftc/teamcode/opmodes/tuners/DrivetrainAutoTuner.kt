//package org.firstinspires.ftc.teamcode.opmodes.teleop
//
//import com.bylazar.configurables.PanelsConfigurables
//import com.bylazar.configurables.annotations.Configurable
//import com.bylazar.telemetry.PanelsTelemetry
//import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
//import com.qualcomm.robotcore.eventloop.opmode.TeleOp
//import com.qualcomm.robotcore.hardware.DcMotor
//import com.qualcomm.robotcore.hardware.DcMotorEx
//import com.qualcomm.robotcore.hardware.DcMotorSimple
//import com.qualcomm.robotcore.util.ElapsedTime
//import kotlin.math.abs
//
//@Configurable
//@TeleOp(name = "Drivetrain Auto Tuner", group = "TeleOp")
//class DrivetrainAutoTuner : LinearOpMode() {
//
//    enum class State { IDLE, TUNING, STABILIZING, COMPLETE }
//
//    companion object {
//        @JvmField var targetVelocity = 2500.0
//        @JvmField var tuningKp = 0.00003
//        @JvmField var tolerance = 20.0
//    }
//
//    private val motorNames = arrayOf("frontLeft", "frontRight", "backLeft", "backRight")
//    private val motorPowers = doubleArrayOf(0.65, 0.65, 0.65, 0.65)
//    private var currentState = State.IDLE
//
//    private val stabilityTimer = ElapsedTime()
//    private val panelsTelemetry = PanelsTelemetry.telemetry
//
//    override fun runOpMode() {
//        PanelsConfigurables.refreshClass(this::class)
//
//        val motors = arrayOf(
//            hardwareMap.get(DcMotorEx::class.java, "frontLeft").apply {
//                direction = DcMotorSimple.Direction.FORWARD
//                zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
//            },
//            hardwareMap.get(DcMotorEx::class.java, "frontRight").apply {
//                direction = DcMotorSimple.Direction.REVERSE
//                zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
//            },
//            hardwareMap.get(DcMotorEx::class.java, "backLeft").apply {
//                direction = DcMotorSimple.Direction.FORWARD
//                zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
//            },
//            hardwareMap.get(DcMotorEx::class.java, "backRight").apply {
//                direction = DcMotorSimple.Direction.REVERSE
//                zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
//            }
//        )
//
//        var lastA = false
//        var lastB = false
//
//        telemetry.addLine("Initialized. Press A to start Auto-Tuning to 2500 t/s.")
//        telemetry.update()
//
//        waitForStart()
//
//        while (opModeIsActive()) {
//            // Start tuning on A Button
//            if (gamepad1.a && !lastA) {
//                if (currentState == State.IDLE || currentState == State.COMPLETE) {
//                    currentState = State.TUNING
//                    for (i in motorPowers.indices) motorPowers[i] = 0.65
//                }
//            }
//
//            // Emergency Stop on B Button
//            if (gamepad1.b && !lastB) {
//                currentState = State.IDLE
//                for (m in motors) m.power = 0.0
//            }
//
//            if (gamepad1.right_bumper) {
//                targetVelocity += 10
//            }
//
//            if (gamepad1.left_bumper) {
//                targetVelocity -= 10
//            }
//
//            lastA = gamepad1.a
//            lastB = gamepad1.b
//
//            // Auto-Tuning FSM
//            when (currentState) {
//                State.IDLE -> {
//                    for (m in motors) m.power = 0.0
//                }
//
//                State.TUNING -> {
//                    var allWithinTolerance = true
//
//                    for (i in motors.indices) {
//                        val currentVel = abs(motors[i].velocity)
//                        val error = targetVelocity - currentVel
//
//                        if (abs(error) > tolerance) {
//                            allWithinTolerance = false
//                        }
//
//                        // Proportional power update directly
//                        motorPowers[i] = (motorPowers[i] + error * tuningKp).coerceIn(0.0, 1.0)
//                        motors[i].power = motorPowers[i]
//                    }
//
//                    if (allWithinTolerance) {
//                        currentState = State.STABILIZING
//                        stabilityTimer.reset()
//                    }
//                }
//
//                State.STABILIZING -> {
//                    var allWithinTolerance = true
//
//                    for (i in motors.indices) {
//                        val currentVel = abs(motors[i].velocity)
//                        val error = targetVelocity - currentVel
//
//                        if (abs(error) > tolerance) {
//                            allWithinTolerance = false
//                        }
//
//                        motorPowers[i] = (motorPowers[i] + error * tuningKp).coerceIn(0.0, 1.0)
//                        motors[i].power = motorPowers[i]
//                    }
//
//                    if (!allWithinTolerance) {
//                        currentState = State.TUNING
//                    } else if (stabilityTimer.seconds() >= 1.5) {
//                        currentState = State.COMPLETE
//                    }
//                }
//
//                State.COMPLETE -> {
//                    // Zero motor powers and stop OpMode
//                    for (m in motors) m.power = 0.0
//                }
//            }
//
//            // Display Telemetry
//            telemetry.addData("State", currentState)
//            telemetry.addData("Target Velocity", "%.0f ticks/sec", targetVelocity)
//            telemetry.addLine("------------------------------------------------------------------")
//            telemetry.addLine("%-12s | %-8s | %-10s | %-8s".format("Motor", "Power", "Velocity", "Error"))
//            telemetry.addLine("------------------------------------------------------------------")
//
//            for (i in motors.indices) {
//                val currentVel = abs(motors[i].velocity)
//                val error = targetVelocity - currentVel
//                telemetry.addLine("%-12s | %-8.3f | %-10.0f | %-8.0f".format(
//                    motorNames[i],
//                    motorPowers[i],
//                    currentVel,
//                    error
//                ))
//            }
//            telemetry.addLine("------------------------------------------------------------------")
//
//            if (currentState == State.COMPLETE) {
//                val arrayStr = motorPowers.joinToString(", ") { "%.3f".format(it) }
//                telemetry.addLine("TUNING COMPLETE!")
//                telemetry.addLine("Final Powers: [$arrayStr]")
//            } else {
//                telemetry.addLine("Controls: A (Start Auto-Tune) | B (Emergency Stop)")
//            }
//
//            telemetry.update()
//
//            panelsTelemetry.addData("state", currentState.name)
//            panelsTelemetry.addData("targetVel", targetVelocity)
//            for (i in motorNames.indices) {
//                panelsTelemetry.addData("power_${motorNames[i]}", motorPowers[i])
//                panelsTelemetry.addData("vel_${motorNames[i]}", abs(motors[i].velocity))
//            }
//            panelsTelemetry.update(telemetry)
//
//            if (currentState == State.COMPLETE) {
//                requestOpModeStop()
//            }
//        }
//    }
//}
