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

@NextAutonomous("twoTip")
class twoTip(val robot: BeaverRobot) : NextOpMode(robot) {

    private val poseFactory = PoseFactory.degrees()
    val servo = NextServo(RobotHardware.S_HOOD_1.deviceName, cacheTolerance = 0.0005)

    private val start = poseFactory.of(56.0, 7.0, 180.0)
    private val path1 = poseFactory.of(5.9572, 10.5338, -90.0)
    private val path1Control1 = poseFactory.of(7.8724, 35.7768, 0.0)

    private val point2 = poseFactory.of(58.4762, 132.671, -270.0)
    private val point2Control1 = poseFactory.of(42.9318, 26.1416, 0.0)
    private val point2Control2 = poseFactory.of(14.3111, 82.3642, 0.0)
    private val point2Segment1Heading = poseFactory.of(58.4762, 132.671, -90.0)
    private val point2Segment2Start = poseFactory.of(58.4762, 132.671, -90.0)
    private val point2Segment2End = poseFactory.of(58.4762, 132.671, 90.0)

    private val point3 = poseFactory.of(46.64, 126.8049, 90.0)
    private val point3Control1 = poseFactory.of(50.4589, 106.838, 0.0)
    // Heading is 90 deg (+Y), so backward is -Y and forward is +Y
    private val point3Back = poseFactory.of(46.64, 121.8049, 90.0)
    private val point3Forward = poseFactory.of(46.64, 126.8049, 90.0)

    private val point4 = poseFactory.of(59.4406, 126.2992, 90.0)
    private val point4Control1 = poseFactory.of(50.1489, 107.3414, 0.0)

    private val point5 = poseFactory.of(7.0971, 112.5494, 90.0)
    private val point5Control1 = poseFactory.of(45.4878, 105.2209, 0.0)
    private val point5Control2 = poseFactory.of(0.0, 58.385, 0.0)

    private val point6 = poseFactory.of(38.5954, 20.2505, 90.0)

    private val point7 = poseFactory.of(13.9392, 46.5628, 179.9479)
    private val point7Control1 = poseFactory.of(35.7462, 49.2849, 0.0)
    private val point7Control2 = poseFactory.of(36.2326, 48.9142, 0.0)
    // Heading is ~180 deg (-X), so backward is +X and forward is -X
    private val point7Back = poseFactory.of(18.6392, 46.5628, 179.9479)
    private val point7Forward = poseFactory.of(13.9392, 46.5628, 179.9479)

    private val point8Control1 = poseFactory.of(47.5295, 46.1201, 0.0)
    private val point8 = poseFactory.of(38.6, 20.25, 70.9571)
    private val point9 = poseFactory.of(12.2067, 93.0616, 109.9249)

    fun up() = instant { servo.position = 0.67 }
    fun lessUp() = instant { servo.position = 0.635 }

    init {
        robot.follower.setPose(start)
        robot.gate.close()
        robot.ramp.lift().schedule()
        robot.follower.update()
    }

    fun autoRoutine(): Command = sequential(
        robot.turret.toAngle(270.0),
        robot.gate.open(),
        robot.shooter.spinAtSpeed(1475.0),
        up(),
        waitMs(2000.0),
        robot.intake.intakeAuto(),
        robot.transfer.shootAuto(),
        waitMs(650.0),
        robot.gate.close(),
        robot.transfer.stopAuto(),
        robot.intake.stopAuto(),

        parallel(
            follow(robot.follower, path1()),
            robot.intake.intakeAuto(),
            robot.transfer.slowInAuto(),
        ),
        waitMs(1500.0),

        parallel(
            robot.turret.toAngle(180.0),
            robot.intake.stopAuto(),
            robot.transfer.stopAuto(),
            follow(robot.follower, path2())
        ),
        waitMs(200.0),
        robot.gate.open(),
        parallel(
            robot.intake.intakeAuto(),
            robot.transfer.shootAuto()
        ),
        waitMs(650.0),
        robot.intake.stopAuto(),
        robot.gate.close(),
        robot.transfer.stopAuto(),

        // Path 3 + Back/Forward Intake Pass
        parallel(
            robot.shooter.spinAtSpeed(1430.0),
            robot.ramp.deploy(),
            sequential(
                follow(robot.follower, path3()),
                waitMs(300.0),
                follow(robot.follower, path3Back()),
                waitMs(200.0),
                follow(robot.follower, path3Forward())
            ),
            robot.intake.intakeAuto(),
            robot.transfer.slowInAuto(),
        ),
        waitMs(1500.0), // Reduced from 3000ms since the extra movement adds intake time

        parallel(
            follow(robot.follower, path4()),
            robot.transfer.stopAuto(),
            robot.intake.stopAuto()
        ),
        waitMs(200.0),
        robot.gate.open(),
        parallel(
            robot.intake.intakeAuto(),
            robot.transfer.shootAuto()
        ),
        waitMs(650.0),
        robot.intake.stopAuto(),
        robot.gate.close(),
        robot.transfer.stopAuto(),

        parallel(
            robot.turret.toAngle(330.0),
            follow(robot.follower, path5()),
            sequential(
                waitUntil({ robot.follower.completion() >= 0.5 }),
                robot.ramp.lift()
            ),
            robot.transfer.slowInAuto(),
            robot.intake.intakeAuto()
        ),
        waitMs(2500.0),

        parallel(
            robot.shooter.spinAtSpeed(1420.0),
            robot.transfer.stopAuto(),
            robot.intake.stopAuto(),
            follow(robot.follower, path6()),
        ),
        waitMs(200.0),
        robot.gate.open(),
        parallel(
            robot.intake.intakeAuto(),
            robot.transfer.shootAuto()
        ),
        waitMs(650.0),
        robot.intake.stopAuto(),
        robot.gate.close(),
        robot.transfer.stopAuto(),
        // Path 7 + Back/Forward Intake Pass
        parallel(
            sequential(
                follow(robot.follower, path7()),
                waitMs(2000.0),
            ),
            robot.ramp.deploy(),
            robot.intake.intakeAuto(),
            robot.transfer.slowInAuto(),
        ),
        waitMs(1500.0), // Reduced from 3000ms since the extra movement adds intake time

        parallel(
            robot.intake.stopAuto(),
            robot.transfer.stopAuto(),
            follow(robot.follower, path8())
        ),
        waitMs(350.0),
        robot.gate.open(),
        parallel(
            robot.ramp.lift(),
            robot.intake.intakeAuto(),
            robot.transfer.shootAuto()
        ),
        waitMs(650.0),
        parallel(
            follow(robot.follower, path9()),
            robot.intake.stopAuto(),
            robot.gate.close(),
            robot.transfer.stopAuto(),
        )
    )

    override fun start() {
        robot.follower.setPose(start)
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

    fun path1(): Path = Paths.curve(start, path1Control1, path1).linear(start, path1)
    fun path2(): Path = Paths.curve(path1, point2Control1, point2Control2, point2).heading(
        Interpolator.piecewise()
            .until(0.7, Interpolator.constant(point2Segment1Heading))
            .until(1.0, Interpolator.linear(point2Segment2Start, point2Segment2End))
    )

    fun path3(): Path = Paths.curve(point2, point3Control1, point3).constant(point3)
    fun path3Back(): Path = Paths.line(point3, point3Back).constant(point3Back)
    fun path3Forward(): Path = Paths.line(point3Back, point3Forward).constant(point3Forward)

    // Updated start point from point3 -> point3Forward so path4 starts cleanly from the new end position
    fun path4(): Path = Paths.curve(point3Forward, point4Control1, point4).constant(point4)

    fun path5(): Path = Paths.curve(point4, point5Control1, point5Control2, point5).constant(point5)
    fun path6(): Path = Paths.line(point5, point6).constant(point6)

    fun path7(): Path = Paths.curve(point6, point7Control1, point7Control2, point7).constant(point7)
    fun path7Back(): Path = Paths.line(point7, point7Back).constant(point7Back)
    fun path7Forward(): Path = Paths.line(point7Back, point7Forward).constant(point7Forward)

    // Updated start point from point7 -> point7Forward so path8 starts cleanly from the new end position
    fun path8(): Path = Paths.curve(point7Forward, point8Control1, point8).reverseTangent()
    fun path9(): Path = Paths.line(point8, point9).tangent()
}
