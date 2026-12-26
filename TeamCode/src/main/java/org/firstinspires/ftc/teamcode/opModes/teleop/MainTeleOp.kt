package org.firstinspires.ftc.teamcode.opmodes.teleop

import com.pedropathing.ivy.commands.Commands.instant
import com.pedropathing.ivy.groups.Groups.parallel
import com.pedropathing.ivy.groups.Groups.sequential
import com.pedropathing.math.Pose
import dev.nextftc.robot.opmode.NextOpMode
import dev.nextftc.robot.opmode.NextTeleop
import dev.nextftc.robot.triggers.CommandGamepad
import org.firstinspires.ftc.teamcode.BeaverRobot
import org.firstinspires.ftc.teamcode.core.PoseManager
import org.firstinspires.ftc.teamcode.twoTip
import org.firstinspires.ftc.teamcode.utils.BeaverLogger
import org.firstinspires.ftc.teamcode.utils.BiLinearShooter

private const val TELEMETRY_INTERVAL: Int = 250
private var firstOnUpdate = true
private var lastLoopTime = 0.0
private var maxLoopTime = 0.0
private var minLoopTime = Double.MAX_VALUE
private var lastTelemetryTime = 0.0
private var startSystemTime = 0.toLong()

@NextTeleop("MainTeleOp")
class MainTeleOp(val robot: BeaverRobot) : NextOpMode(robot) {
    private lateinit var logger: BeaverLogger

    init {
        buildDriverControls()
        BiLinearShooter.generateTable()
        robot.follower.stop()
        robot.turret.trackTarget()

        robot.gate.close().schedule()
        robot.ramp.lift().schedule()

         logger = BeaverLogger()
    }

    override fun start() {
        robot.follower.setPose(Pose(11.1337, 91.7137, Math.toRadians(8.7431)))
        robot.updateFollower()
    }

    override fun periodic() {
        val now = System.nanoTime() / 1_000_000.0

        if (firstOnUpdate) {
            lastTelemetryTime = now
            lastLoopTime = now
            firstOnUpdate = false
            return
        }

        val loopTime = now - lastLoopTime
        lastLoopTime = now
        if (loopTime > maxLoopTime) maxLoopTime = loopTime
        if (loopTime < minLoopTime) minLoopTime = loopTime

        robot.hiveManager.updateHivePosition(robot.follower.pose())

        if (robot.turret.goalTrackingActive) {
            val shot = BiLinearShooter.getShot(
                robot.turret.turretX,
                robot.turret.turretY,
                robot.hiveManager.hiveOnRight
            )
            BiLinearShooter.applyShot(shot, robot)
        }

        robot.updateFollower()

        if (now - lastTelemetryTime > TELEMETRY_INTERVAL) {
            val runtime = Runtime.getRuntime()
            lastTelemetryTime = now

            telemetry.addData("Robot Pos", "(%.1f, %.1f, %.1f)".format(robot.follower.pose().x(), robot.follower.pose().y(), Math.toDegrees(robot.follower.pose().heading())))
            telemetry.addData("Turret Pos", "(%.1f, %.1f)".format(robot.turret.turretX, robot.turret.turretY))
            telemetry.addData("Shooter Vel (Actual/Target)", "%.0f / %.0f".format(robot.shooter.getVelocity(), robot.shooter.targetVelocity + robot.shooter.manualOffset))
            telemetry.addData("Hood Pos", "%.3f".format(robot.hood.targetPosition + robot.hood.manualOffset))
//            telemetry.addData("Tracking Active", robot.turret.goalTrackingActive)
//            telemetry.addData("Target Pos", robot.hiveManager.getTargetPose(robot.follower.pose().x()))
            telemetry.addData("LoopTime (Cur/Min/Max)", "%.2f / %.2f / %.2f ms".format(loopTime, minLoopTime, maxLoopTime))
            telemetry.addData("Memory (Total/Used/Free)", "%.2f / %.2f / %.2f ms".format(runtime.totalMemory() / 1024.0 / 1024.0, (runtime.totalMemory() - runtime.freeMemory())  / 1024.0 / 1024.0, runtime.freeMemory()  / 1024.0 / 1024.0))
            telemetry.update()
        }

        logger.log(
            "time" to System.currentTimeMillis() - startSystemTime,
            "posX" to robot.follower.pose().x(),
            "posY" to robot.follower.pose().y(),
            "heading" to robot.follower.pose().heading(),
            "shooterTarget" to robot.shooter.targetVelocity,
            "shooterActual" to robot.shooter.getVelocity(),
            "shooterThrottle" to robot.shooter.motor.throttle,
            "turretTargetAngle" to robot.turret.targetAngleRobotRef,
            "turretRelPosition" to robot.turret.relPos,
            "turretVelocity" to robot.turret.encoder.encoderVelocity.magnitude,
            "transferVelocity" to robot.transfer.encoder.encoderVelocity.magnitude
        )
    }

    override fun end() {
        PoseManager.EndPose = robot.follower.pose()
        logger.close()
        robot.turret.stopTracking()
        robot.shooter.stop().schedule()
    }

    fun resetPose(pose: Pose) {
        robot.follower.setPose(pose)
        robot.shooter.manualOffset = 0.0
        robot.hood.manualOffset = 0.0
        robot.turret.manualOffsetAngle = 0.0
    }

    fun buildDriverControls() {
        val driver = CommandGamepad(gamepad1)
        val operator = CommandGamepad(gamepad2)

        // Driver Controls
        robot.drivetrain.startDrivetrain(gamepad1)

        driver.leftBumper.toggleOnTrue(parallel(
            robot.intake.intake(),
            robot.transfer.slowIn()
        ))

        driver.rightBumper.toggleOnTrue(robot.intake.outtake())

        driver.rightTrigger.isOver(0.5)
            .toggleOnTrue(instant { resetPose(PoseManager.masterResetPose) })

        driver.leftTrigger.isOver(0.2)
            .toggleOnTrue(parallel(
                robot.gate.open(),
                robot.transfer.shoot(),
                robot.intake.intakeShoot()
            ))
            .toggleOnFalse(robot.gate.close())

        driver.a.toggleOnTrue(instant { robot.ramp.switchPosition() })

        driver.b.toggleOnTrue(instant { resetPose(PoseManager.masterResetPose) })

        driver.y.onTrue(instant { robot.drivetrain.driveScalar = 0.5})
        driver.y.onFalse(instant { robot.drivetrain.driveScalar = 0.95})

        driver.dpadDown.onTrue(parallel(
            robot.intake.outtake(),
            robot.transfer.outtake()
        ))

        driver.leftStickButton.onTrue(robot.shooter.stop())

        // Operator Controls
        operator.dpadUp.onTrue(instant { robot.shooter.manualOffset += 10.0 })
        operator.dpadDown.onTrue(instant { robot.shooter.manualOffset -= 10.0 })
        operator.dpadRight.onTrue(instant { robot.hood.manualOffset += .01 })
        operator.dpadLeft.onTrue(instant { robot.hood.manualOffset -= .01 })

        operator.a.toggleOnTrue(instant { robot.ramp.switchPosition() })
        operator.x.toggleOnTrue(instant { robot.shooter.spinAtSpeed(1400.0) })

        operator.rightBumper.toggleOnTrue(sequential(
            instant { robot.ramp.servoOffset += 0.05 },
            instant { robot.ramp.updatePosition() }
        ))
        operator.leftBumper.toggleOnTrue(sequential(
            instant { robot.ramp.servoOffset -= 0.05 },
            instant { robot.ramp.updatePosition() }
        ))
    }
}