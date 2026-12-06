package org.firstinspires.ftc.teamcode.opmodes.teleop

import com.pedropathing.ivy.commands.Commands.instant
import com.pedropathing.ivy.groups.Groups.parallel
import dev.nextftc.robot.opmode.NextOpMode
import dev.nextftc.robot.opmode.NextTeleop
import dev.nextftc.robot.triggers.CommandGamepad
import dev.nextftc.units.degrees
import org.firstinspires.ftc.teamcode.BeaverRobot
import org.firstinspires.ftc.teamcode.core.OctoquadPorts
import org.firstinspires.ftc.teamcode.utils.BiLinearShooter
import org.firstinspires.ftc.teamcode.utils.BeaverLogger
import org.firstinspires.ftc.teamcode.core.PoseManager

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
        robot.follower.setPose(PoseManager.EndPose)
        buildDriverControls()
        BiLinearShooter.generateTable()

        robot.turret.trackTarget()

        robot.gate.close().schedule()
        robot.ramp.lift().schedule()

        logger = BeaverLogger()
    }

    override fun start() {
        robot.shooter.spinAtSpeed(1500.0).schedule()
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

        robot.octoquadReader.readAll()

        if (robot.follower.pose().y() > 72.0) robot.hiveManager.hiveOnRight = false
        else robot.hiveManager.hiveOnRight = true

        if (robot.turret.goalTrackingActive) {
            val shot = BiLinearShooter.getShot(
                if (robot.hiveManager.hiveOnRight) robot.turret.turretX else -robot.turret.turretX,
                robot.turret.turretY,
                robot.hiveManager.hiveOnRight
            )
            //    BiLinearShooter.applyShot(shot, robot)
        }

        robot.updateFollower()

        if (now - lastTelemetryTime > TELEMETRY_INTERVAL) {
            lastTelemetryTime = now

            telemetry.addData("Robot Pos", "(%.1f, %.1f, %.1f)".format(robot.follower.pose().x(), robot.follower.pose().y(), Math.toDegrees(robot.follower.pose().heading())))
            telemetry.addData("Turret Pos", "(%.1f, %.1f)".format(robot.turret.turretX, robot.turret.turretY))
            telemetry.addData("Shooter Vel (Actual/Target)", "%.0f / %.0f".format(robot.octoquadReader.getVelocity(OctoquadPorts.Q_SHOOTER.channel), robot.shooter.targetVelocity + robot.shooter.manualOffset))
            telemetry.addData("Hood Pos", "%.3f".format(robot.turretHood.targetPosition + robot.turretHood.manualOffset))
//            telemetry.addData("Tracking Active", robot.turret.goalTrackingActive)
//            telemetry.addData("Min Loop Time", "%.2f ms".format(minLoopTime))
//            telemetry.addData("Max Loop Time", "%.2f ms".format(maxLoopTime))
//            telemetry.addData("Target Pos", robot.hiveManager.getTargetPose())
//            telemetry.addData("Hood", robot.turretHood.targetPosition + robot.turretHood.manualOffset)
//            telemetry.addData("Turret Velocity", robot.octoquadReader.getVelocity(OctoquadPorts.Q_TURRET.channel))
            telemetry.addData("LoopTime (Cur/Min/Max)", "%.2f / %.2f / %.2f ms".format(loopTime, minLoopTime, maxLoopTime))
            telemetry.update()

//            logger.log(
//                "time" to System.currentTimeMillis() - startSystemTime,
//                "posX" to robot.follower.pose().x(),
//                "posY" to robot.follower.pose().y(),
//                "heading" to robot.follower.pose().heading(),
//                "shooterTarget" to robot.shooter.targetVelocity,
//                "shooterActual" to robot.shooter.motor.encoderVelocity.magnitude,
//                "shooterThrottle" to robot.shooter.motor.throttle,
//                "turretTargetAngle" to robot.turret.targetAngleRobotRef,
//                "turretRelPosition" to robot.turret.relPos,
//                "turretVelocity" to robot.octoquadReader.getVelocity(OctoquadPorts.Q_TURRET.channel)
//            )
        }
    }

    override fun end() {
        PoseManager.EndPose = robot.follower.pose()
        logger.close()
        robot.turret.stopTracking()
        robot.shooter.stop().schedule()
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
            .toggleOnTrue(instant { robot.follower.setPose(PoseManager.getResetPose(robot.follower.pose())) })

        driver.leftTrigger.isOver(0.2)
            .toggleOnTrue(parallel(
                robot.gate.open(),
                robot.transfer.shoot(),
                robot.intake.intake()
            ))
            .toggleOnFalse(robot.gate.close())

        driver.a.toggleOnTrue(instant { robot.ramp.switchPosition() })

        driver.b.toggleOnTrue(instant { robot.follower.setPose(PoseManager.masterResetPose) })

        driver.y.onTrue(instant { robot.drivetrain.driveScalar = 0.5 })
        driver.y.onFalse(instant { robot.drivetrain.driveScalar = 1.0})

        driver.dpadDown.onTrue(parallel(
            robot.intake.outtake(),
            robot.transfer.outtake()
        ))

        driver.leftStickButton.onTrue(robot.shooter.stop())

        // Operator Controls
        operator.dpadUp.onTrue(instant { robot.shooter.manualOffset += 10.0 })
        operator.dpadDown.onTrue(instant { robot.shooter.manualOffset -= 10.0 })
        operator.dpadRight.onTrue(instant { robot.turretHood.manualOffset += .01 })
        operator.dpadLeft.onTrue(instant { robot.turretHood.manualOffset -= .01 })
    }
}