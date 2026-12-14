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
import dev.nextftc.hardware.actuators.NextServo
import dev.nextftc.robot.opmode.NextAutonomous
import dev.nextftc.robot.opmode.NextOpMode
import org.firstinspires.ftc.teamcode.core.PoseManager
import org.firstinspires.ftc.teamcode.core.RobotHardware

@NextAutonomous("offsides")
class offsides(val robot: BeaverRobot) : NextOpMode(robot) {


    private val poseFactory = PoseFactory.degrees()

    val servo = NextServo(RobotHardware.S_HOOD_1.deviceName, cacheTolerance = 0.0005)

    private val start = poseFactory.of(59.0256, 133.4254, 180.0)
    private val path1 = poseFactory.of(10.1244, 118.308, 180.0)
    private val path1Control1 = poseFactory.of(58.8911, 113.4649, 0.0)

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
        robot.shooter.spinAtSpeed(1455.0),
        waitMs(4000.0),
        robot.gate.open(),
        low(),
        waitMs(2000.0),
        robot.intake.intakeAuto(),
        robot.transfer.shootAuto(),
        waitMs(1000.0),
        robot.gate.close(),
        parallel(
            follow(robot.follower, path1()),
            robot.transfer.stopAuto(),
            robot.intake.stopAuto(),
        ),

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

    fun path1(): Path = Paths.curve(start, path1Control1, path1).constant(path1)




}
