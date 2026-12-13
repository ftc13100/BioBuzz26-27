//package org.firstinspires.ftc.teamcode.opmodes.teleop
//
//import com.pedropathing.ivy.commands.Commands.instant
//import dev.nextftc.robot.opmode.NextOpMode
//import dev.nextftc.robot.opmode.NextTeleop
//import dev.nextftc.robot.triggers.CommandGamepad
//import org.firstinspires.ftc.teamcode.BeaverRobot
//
//@NextTeleop(name = "Turret Test & Tune")
//class TurretTuner(val robot: BeaverRobot) : NextOpMode(robot) {
//
//    private var manualAngle = 180.0
//
//    override fun start() {
//        robot.turret.stopTracking()
//
//        val driver = CommandGamepad(gamepad1)
//
//        driver.x.onTrue(instant {
//            if (robot.turret.goalTrackingActive) robot.turret.stopTracking()
//            else robot.turret.trackTarget()
//        })
//
//        driver.dpadRight.onTrue(instant { manualAngle += 20.0 })
//        driver.dpadLeft.onTrue(instant { manualAngle -= 20.0 })
//
//        driver.a.onTrue(instant {
//            if (!robot.turret.goalTrackingActive) {
//                robot.turret.toAngle(manualAngle)
//            }
//        })
//    }
//
//    override fun periodic() {
//        val robotPose = robot.follower.pose()
//
//        telemetry.addData("Tracking Active", robot.turret.goalTrackingActive)
//        telemetry.addData("X/Y", "(%.1f, %.1f)".format(robotPose.x(), robotPose.y()))
//        telemetry.addData("Turret Pos (Field)", "(%.1f, %.1f)".format(robot.turret.turretX, robot.turret.turretY))
//        telemetry.addData("Angular Vel", robot.follower.velocity().omega)
//        telemetry.addData("FF (kVF)", robot.follower.velocity().omega * robot.turret.kVF)
//        telemetry.addData("Target Angle (Robot Ref)", robot.turret.targetAngleRobotRef)
//        telemetry.update()
//    }
//}
