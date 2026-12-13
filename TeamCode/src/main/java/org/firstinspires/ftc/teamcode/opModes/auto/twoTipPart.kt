package org.firstinspires.ftc.teamcode
import com.pedropathing.api.Paths
import com.pedropathing.api.PoseFactory
import com.pedropathing.ivy.Command
import com.pedropathing.ivy.Scheduler.schedule
import com.pedropathing.ivy.commands.Commands.*
import com.pedropathing.ivy.groups.Groups.parallel
import com.pedropathing.ivy.groups.Groups.sequential
import com.pedropathing.ivy.pedro.PedroCommands.follow
import com.pedropathing.paths.Path
import com.pedropathing.paths.interpolator.Interpolator
import dev.nextftc.hardware.actuators.NextServo
import dev.nextftc.robot.opmode.NextAutonomous
import dev.nextftc.robot.opmode.NextOpMode
import org.firstinspires.ftc.teamcode.core.PoseManager
import org.firstinspires.ftc.teamcode.core.RobotHardware
import org.firstinspires.ftc.teamcode.pedro.Constants

@NextAutonomous("twoTipPart")
class twoTipPart(val robot: BeaverRobot) : NextOpMode(robot) {


    private val poseFactory = PoseFactory.degrees()

    val servo = NextServo(RobotHardware.S_HOOD_1.deviceName, cacheTolerance = 0.0005)

    private val start = poseFactory.of(56.0, 8.0, 180.0)
    private val path1 = poseFactory.of(8.8353, 7.8061, 180.0)
    private val point2 = poseFactory.of(56.9953, 8.2337, -179.4913)
    private val point3Start = poseFactory.of(56.9953, 8.2337, 180.0)
    private val point3 = poseFactory.of(9.5089, 93.1219, 90.0)
    init {
        robot.follower.setPose(start)
        robot.gate.close()
        robot.ramp.lift().schedule()
        robot.follower.update()
    }
    fun low() = instant { servo.position = 0.6 }
    fun higher() = instant { servo.position = 0.635 }


    // Autonomous routine
    fun autoRoutine(): Command = sequential(
        robot.gate.open(),
        robot.shooter.spinAtSpeed(1465.0),
        low(),
        waitMs(2000.0),
        robot.intake.intakeAuto(),
        robot.transfer.shootAuto(),
        waitMs(1000.0),
        robot.gate.close(),
        robot.transfer.stopAuto(),
        robot.intake.stopAuto(),
        parallel(
            follow(robot.follower, path1()),
            robot.intake.intakeAuto(),
            robot.transfer.slowInAuto(),
        ),
        waitMs(10000.0),
        parallel(
            robot.intake.stopAuto(),
            robot.transfer.stopAuto(),
            follow(robot.follower, path2())
        ),
        robot.gate.open(),
        parallel(
            robot.intake.intakeAuto(),
            robot.transfer.shootAuto()
        ),
        waitMs(1000.0),
        robot.intake.stopAuto(),
        parallel(
        robot.gate.close(),
        robot.transfer.stopAuto(),
        follow(robot.follower, path3())
        )
    )


    override fun start() {
        robot.follower.setPose(start)
        robot.turret.goalTrackingActive = true
        schedule(autoRoutine())
    }

    override fun end() {
        PoseManager.EndPose = robot.follower.pose()
        robot.follower.stop()
        robot.turret.stopTracking()
    }

    override fun periodic() {
        robot.follower.update()

        telemetry.addData("x", robot.follower.pose().x())
        telemetry.addData("y", robot.follower.pose().y())
        telemetry.addData("heading", robot.follower.pose().heading())

        if (robot.follower.currentPath() != null) {
            telemetry.addData("Current path distance remaining", robot.follower.distanceToEndpoint())
            telemetry.addData("Path number", robot.follower.pathIndex())
        }

        telemetry.update()
    }

    fun path1(): Path = Paths.line(start, path1).constant(path1)
        .with(
            Constants.foresightConfig.maxPathSpeed.at(0.26)
        )

    fun path2(): Path = Paths.line(path1, point2).reverseTangent()

    fun path3(): Path = Paths.line(point3Start, point3).linear(point3Start, point3)


}
