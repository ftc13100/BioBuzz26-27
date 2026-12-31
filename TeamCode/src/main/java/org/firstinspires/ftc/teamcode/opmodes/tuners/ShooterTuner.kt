//package org.firstinspires.ftc.teamcode.opmodes.teleop
//
//import com.bylazar.configurables.PanelsConfigurables
//import com.bylazar.configurables.annotations.Configurable
//import com.bylazar.telemetry.PanelsTelemetry
//import com.pedropathing.ivy.commands.Commands.instant
//import com.pedropathing.ivy.groups.Groups.parallel
//import dev.nextftc.robot.opmode.NextOpMode
//import dev.nextftc.robot.opmode.NextTeleop
//import dev.nextftc.robot.triggers.CommandGamepad
//import org.firstinspires.ftc.teamcode.BeaverRobot
//import org.firstinspires.ftc.teamcode.mechanisms.Shooter
//import kotlin.math.abs
//
//@Configurable
//@NextTeleop(name = "Shooter Test & Tune")
//class ShooterTuner(val robot: BeaverRobot) : NextOpMode(robot) {
//    private val panelsTelemetry = PanelsTelemetry.telemetry
//
//    companion object {
//        @JvmField var targetVel = 1600.0
//    }
//
//    private var firstOnUpdate = true
//    private var lastLoopTime = 0.0
//    private var maxLoopTime = 0.0
//    private var minLoopTime = Double.MAX_VALUE
//
//    override fun start() {
//        PanelsConfigurables.refreshClass(this::class)
//        PanelsConfigurables.refreshClass(Shooter::class)
//
//        val driver = CommandGamepad(gamepad1)
//
//        driver.a.onTrue(robot.shooter.spinAtSpeed(targetVel))
//        driver.b.onTrue(robot.shooter.stop())
//
//        driver.dpadUp.onTrue(robot.gate.close())
//        driver.dpadDown.onTrue(robot.gate.open())
//
//        driver.dpadLeft.onTrue(robot.hood.adjustAngleCommand(.05))
//        driver.dpadRight.onTrue(robot.hood.adjustAngleCommand(-.05))
//
//        driver.rightBumper.toggleOnTrue(robot.intake.intake())
//
//        driver.x.toggleOnTrue(
//            parallel(
//                robot.intake.intake(),
//                instant { robot.transfer.setThrottle(1.0) }
//            )
//        )
//    }
//
//    override fun periodic() {
//        val now = System.nanoTime() / 1_000_000.0
//        if (firstOnUpdate) {
//            lastTelemetryTime = now
//            lastLoopTime = now
//            firstOnUpdate = false
//            return
//        }
//
//        val loopTime = now - lastLoopTime
//        lastLoopTime = now
//        if (loopTime > maxLoopTime) maxLoopTime = loopTime
//        if (loopTime < minLoopTime) minLoopTime = loopTime
//
//        if (robot.shooter.active) {
//            Shooter.targetVelocity = targetVel
//        }
//
//        val currentVelocity = abs(robot.shooter.getVelocity())
//        val power = robot.shooter.motor.throttle
//        val error = targetVel - currentVelocity
//
//        panelsTelemetry.addData("targetVelocity", targetVel)
//        panelsTelemetry.addData("currentVelocity", currentVelocity)
//        panelsTelemetry.addData("error", error)
//        panelsTelemetry.addData("power", power)
//        panelsTelemetry.addData("voltageCompEnabled", Shooter.useVoltageComp)
//        panelsTelemetry.addData("bangBangEnabled", Shooter.useBangBang)
//        panelsTelemetry.addData("loopTime", loopTime)
//        panelsTelemetry.update(telemetry)
//    }
//    private var lastTelemetryTime = 0.0
//}
