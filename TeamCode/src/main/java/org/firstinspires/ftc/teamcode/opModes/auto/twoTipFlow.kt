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

@NextAutonomous("twoTip8")
class twoTipFlow(val robot: BeaverRobot) : NextOpMode(robot) {
    private val poseFactory = PoseFactory.degrees()

    // val servo = NextServo(RobotHardware.S_HOOD_1.deviceName, cacheTolerance = 0.0005)

    private val start = poseFactory.of(58.2, 6.8, 180.0)
    private val path1 = poseFactory.of(11.0353, 6.6061, 180.0)
    private val point2 = poseFactory.of(62.2101, 129.932, 90.0)
    private val point2Control1 = poseFactory.of(16.8533, 77.4754, 0.0)
    private val point2Segment1Start = poseFactory.of(62.2101, 129.932, 180.0)
    private val point2Segment1End = poseFactory.of(62.2101, 129.932, 90.0)
    private val point3 = poseFactory.of(9.5312, 112.323, 90.0)
    private val point3Control1 = poseFactory.of(77.6045, 116.2549, 0.0)
    private val point3Control2 = poseFactory.of(2.3608, 71.2891, 0.0)
    private val point3Segment1Heading = poseFactory.of(9.5312, 112.323, 90.0)

    private val point3Segment1Start = poseFactory.of(9.5312, 112.323, 90.0)
    private val point3Segment1End = poseFactory.of(9.5312, 112.323, 180.0)
    private val point3Segment2Heading = poseFactory.of(9.5312, 112.323, 180.0)
    private val point4 = poseFactory.of(62.21, 129.93, 90.0)
    private val point4Control1 = poseFactory.of(89.9743, 112.3917, 0.0)
    private val point4Segment1Heading = poseFactory.of(62.21, 129.93, 180.0)
    private val point4Segment2Start = poseFactory.of(62.21, 129.93, 180.0)
    private val point4Segment2End = poseFactory.of(62.21, 129.93, 90.0)
    private val point5 = poseFactory.of(11.1337, 91.7137, 8.7431)
    private val point5Control1 = poseFactory.of(62.7816, 99.6568, 0.0)
    init {
        robot.follower.setPose(start)
        robot.gate.close()
        robot.ramp.lift().schedule()
        robot.follower.update()
    }
    //fun low() = instant { robot.hood.targetPosition = 0.6 }
    //fun higher() = instant { servo.position = 0.635 }


    // Autonomous routine
    fun autoRoutine(): Command = sequential(
        robot.gate.open(),
        robot.shooter.spinAtSpeed(1460.0),
        robot.hood.toPosCommand(0.6),
        waitMs(2000.0),
        robot.intake.intakeAuto(),
        robot.transfer.shootAuto(),
        waitMs(1000.0),
        robot.gate.close(),
        robot.transfer.stopAuto(),
        robot.intake.stopAuto(),
        parallel(
            follow(robot.follower, path1()),
            robot.shooter.spinAtSpeed(1425.0),
            robot.intake.intakeAuto(),
            robot.transfer.slowInAuto(),
        ),
        waitMs(1000.0),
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
        robot.gate.close(),
        robot.transfer.stopAuto(),
        parallel(
            follow(robot.follower, path3()),
            robot.intake.intakeAuto(),
            robot.transfer.slowInAuto(),
        ),
        waitMs(2000.0),
        parallel(
            follow(robot.follower, path4()),
            robot.transfer.stopAuto(),
            robot.intake.stopAuto()

        ),
        robot.gate.open(),
        parallel(
            robot.intake.intakeAuto(),
            robot.transfer.shootAuto()
        ),
        waitMs(1000.0),
        robot.intake.stopAuto(),
        robot.gate.close(),
        robot.transfer.stopAuto(),
        follow(robot.follower, path5()),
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

    fun path2(): Path = Paths.curve(path1, point2Control1, point2).heading(Interpolator.piecewise().until(1.0, Interpolator.linear(point2Segment1Start, point2Segment1End)))

    fun path3(): Path = Paths.curve(point2, point3Control1, point3Control2, point3).heading(Interpolator.piecewise().until(1.0, Interpolator.constant(point3Segment1Heading)))
        .with(
            Constants.foresightConfig.maxPathSpeed.at(0.75)
        )
    fun path4(): Path = Paths.curve(point3, point4Control1, point4).heading(Interpolator.piecewise().until(0.5, Interpolator.constant(point4Segment1Heading)).until(1.0, Interpolator.linear(point4Segment2Start, point4Segment2End)))

    fun path5(): Path = Paths.curve(point4, point5Control1, point5).reverseTangent()
}