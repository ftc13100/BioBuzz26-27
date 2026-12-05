package org.firstinspires.ftc.teamcode.opmodes.teleop

import com.pedropathing.follower.ManualDrive
import com.pedropathing.ivy.commands.Commands.instant
import dev.nextftc.robot.opmode.NextOpMode
import dev.nextftc.robot.opmode.NextTeleop
import dev.nextftc.robot.triggers.CommandGamepad
import org.firstinspires.ftc.teamcode.BeaverRobot
import kotlin.math.abs

@NextTeleop(name = "Hood Tester")
class HoodTester(val robot: BeaverRobot) : NextOpMode(robot) {
    var manualAngle = 0.52

    override fun start() {
        val driver = CommandGamepad(gamepad1)

        driver.dpadRight.onTrue(instant { manualAngle += 0.02 })
        driver.dpadLeft.onTrue(instant { manualAngle -= 0.02 })

        driver.a.onTrue(instant {
            robot.turretHood.toPos(manualAngle).schedule()
        })
    }

    override fun periodic() {
        telemetry.addData("Angle", manualAngle)
        telemetry.update()
    }
}
