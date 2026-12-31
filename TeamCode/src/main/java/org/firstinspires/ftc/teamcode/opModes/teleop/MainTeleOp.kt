//package org.firstinspires.ftc.teamcode.opmodes.teleop
//
//import com.bylazar.configurables.annotations.Configurable
//import com.pedropathing.ivy.commands.Commands.instant
//import com.pedropathing.ivy.groups.Groups.parallel
//import com.pedropathing.math.Pose
//import com.sun.tools.javac.Main
//import dev.nextftc.robot.opmode.NextOpMode
//import dev.nextftc.robot.opmode.NextTeleop
//import dev.nextftc.robot.triggers.CommandGamepad
//import org.firstinspires.ftc.teamcode.BeaverRobot
//import org.firstinspires.ftc.teamcode.core.PoseManager
//import org.firstinspires.ftc.teamcode.core.TimingManager
//import org.firstinspires.ftc.teamcode.mechanisms.Transfer
//import org.firstinspires.ftc.teamcode.utils.BeaverLogger
//import org.firstinspires.ftc.teamcode.utils.BiLinearShooter
//
//private const val TELEMETRY_INTERVAL: Int = 250
//
//@NextTeleop("MainTeleOp")
//class MainTeleOp(val robot: BeaverRobot) : NextOpMode(robot) {
//    private lateinit var logger: BeaverLogger
//
//    val driver = CommandGamepad(gamepad1)
//    val operator = CommandGamepad(gamepad2)
//
//    val intakeCommand = parallel(
//        robot.intake.intake(),
//        robot.transfer.slowIn()
//    )
//
//    val shootCommand = parallel(
//        robot.gate.open(),
//        robot.transfer.shoot(),
//        robot.intake.intakeShoot()
//    )
//
//    val outtakeCommand = parallel(
//        robot.intake.outtake(),
//        robot.transfer.gripIn()
//    )
//
//    init {
//        buildDriverControls()
//        BiLinearShooter.generateTable()
//        robot.follower.stop()
//        robot.turret.trackTarget()
//
//        robot.gate.close().schedule()
//        robot.ramp.lift().schedule()
//
//         logger = BeaverLogger()
//    }
//
//    override fun start() {
//        robot.follower.setPose(Pose(11.1337, 91.7137, Math.toRadians(8.7431)))
//        robot.updateFollower()
//        intakeCommand.schedule()
//    }
//
//    override fun periodic() {
//        TimingManager.updateTiming()
//
//        robot.updateFollower()
//        robot.hiveManager.updateHivePosition(robot.follower.pose())
//
//        if (robot.turret.goalTrackingActive) {
//            val shot = BiLinearShooter.getShot(
//                robot.turret.turretX,
//                robot.turret.turretY,
//                robot.hiveManager.hiveOnRight
//            )
//            BiLinearShooter.applyShot(shot, robot)
//        }
//
//        if (driver.leftTrigger.isOver(0.5).getAsBoolean()) {
//            shootCommand.schedule()
//        } else {
//            robot.gate.close().schedule()
//            if (driver.rightBumper.getAsBoolean()) outtakeCommand.schedule()
//            else {
//                if (robot.transfer.outerBallSpinDuration > 800 || robot.intake.motor.current.magnitude > 6.0)
//                    outtakeCommand.schedule()
//                else if (robot.intake.motor.throttle < 0)
//                    parallel(robot.intake.stop(), robot.transfer.stop()).schedule()
//                else intakeCommand.schedule()
//            }
//        }
//
//        writeTelemetry()
//        writeLog()
//    }
//
//    override fun end() {
//        PoseManager.EndPose = robot.follower.pose()
//        logger.close()
//        robot.turret.stopTracking()
//        robot.shooter.stop().schedule()
//    }
//
//    fun resetPose(pose: Pose) {
//        robot.follower.setPose(pose)
//        robot.shooter.manualOffset = 0.0
//        robot.hood.manualOffset = 0.0
//        robot.turret.manualOffsetAngle = 0.0
//    }
//
//    fun buildDriverControls() {// Driver Controls
//        robot.drivetrain.startDrivetrain(gamepad1, robot.follower)
//
////        driver.leftBumper.toggleOnTrue(intakeCommand)
//
////        driver.rightBumper.toggleOnTrue(outtakeCommand)
//
//        driver.rightTrigger.isOver(0.5)
//            .toggleOnTrue(instant { robot.follower.setPose(PoseManager.getResetPose(robot.follower.pose())) })
//
////        driver.leftTrigger.isOver(0.2)
////            .toggleOnTrue(shootCommand)
////            .toggleOnFalse(robot.gate.close())
//
//        driver.a.toggleOnTrue(instant { robot.ramp.switchPosition() })
//
//        driver.b.toggleOnTrue(instant { resetPose(PoseManager.masterResetPose) })
//
//        driver.y.onTrue(instant { robot.drivetrain.driveScalar = 0.5})
//        driver.y.onFalse(instant { robot.drivetrain.driveScalar = 0.95})
//
////        driver.dpadDown.onTrue(parallel(
////            robot.intake.outtake(),
////            robot.transfer.outtake()
////        ))
//
//        driver.leftStickButton.onTrue(robot.shooter.stop())
//
//        // Operator Controls
//        operator.dpadUp.onTrue(instant { robot.shooter.manualOffset += 10.0 })
//        operator.dpadDown.onTrue(instant { robot.shooter.manualOffset -= 10.0 })
//        operator.dpadRight.onTrue(instant { robot.hood.manualOffset += .01 })
//        operator.dpadLeft.onTrue(instant { robot.hood.manualOffset -= .01 })
//
//        operator.y.toggleOnTrue(instant { robot.ramp.switchPosition() })
//        operator.x.toggleOnTrue(instant { robot.shooter.spinAtSpeed(1400.0) })
//
//        operator.a.toggleOnTrue(instant { robot.transfer.manualOffset -= 60 })
//        operator.b.toggleOnTrue(instant { robot.transfer.manualOffset += 60 })
//    }
//
//    fun writeTelemetry() {
//        if (TimingManager.now - TimingManager.lastTelemetryTime > TELEMETRY_INTERVAL) {
//            val runtime = Runtime.getRuntime()
//            TimingManager.lastTelemetryTime = TimingManager.now
//
//            val firingSensors = robot.transfer.getFiringSensors()
//
//            telemetry.addData("Robot Pos", "(%.1f, %.1f, %.1f)".format(robot.follower.pose().x(), robot.follower.pose().y(), Math.toDegrees(robot.follower.pose().heading())))
//            telemetry.addData("Turret Pos", "(%.1f, %.1f)".format(robot.turret.turretX, robot.turret.turretY))
//            telemetry.addData("Omega", robot.follower.velocity().omega)
//            telemetry.addData("Turret Angle", robot.turret.targetAngleRobotRef)
////            telemetry.addData("Shooter Vel (Actual/Target)", "%.0f / %.0f".format(robot.shooter.getVelocity(), robot.shooter.targetVelocity + robot.shooter.manualOffset))
////            telemetry.addData("Hood Pos", "%.3f".format(robot.hood.targetPosition + robot.hood.manualOffset))
////            telemetry.addData("Tracking Active", robot.turret.goalTrackingActive)
////            telemetry.addData("Target Pos", robot.hiveManager.getTargetPose(robot.follower.pose().x()))
//            telemetry.addData("Loop Time (Cur/Min/Max)", "%.2f / %.2f / %.2f ms".format(TimingManager.loopTime, TimingManager.minLoopTime, TimingManager.maxLoopTime))
//            telemetry.addData("Turret Pos", robot.turret.relPos)
//            telemetry.update()
//        }
//    }
//
//    fun writeLog() {
//        logger.log(
//            "time" to System.currentTimeMillis() - TimingManager.startSystemTime,
//            "posX" to robot.follower.pose().x(),
//            "posY" to robot.follower.pose().y(),
//            "heading" to robot.follower.pose().heading(),
//            "shooterTarget" to robot.shooter.targetVelocity,
//            "shooterActual" to robot.shooter.getVelocity(),
//            "shooterThrottle" to robot.shooter.motor.throttle,
//            "turretTargetAngle" to robot.turret.targetAngleRobotRef,
//            "turretRelPosition" to robot.turret.encoder.currentPosition,
//            "transferVelocity" to robot.transfer.encoder.encoderVelocity.magnitude
//        )
//    }
//}