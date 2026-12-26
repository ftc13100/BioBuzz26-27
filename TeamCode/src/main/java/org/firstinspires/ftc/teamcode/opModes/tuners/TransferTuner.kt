package org.firstinspires.ftc.teamcode.opmodes.teleop

import com.bylazar.configurables.PanelsConfigurables
import com.bylazar.configurables.annotations.Configurable
import com.bylazar.telemetry.PanelsTelemetry
import dev.nextftc.robot.opmode.NextOpMode
import dev.nextftc.robot.opmode.NextTeleop
import dev.nextftc.robot.triggers.CommandGamepad
import org.firstinspires.ftc.teamcode.BeaverRobot
import org.firstinspires.ftc.teamcode.mechanisms.Transfer
import kotlin.math.abs

@Configurable
@NextTeleop(name = "Transfer Test & Tune")
class TransferTuner(val robot: BeaverRobot) : NextOpMode(robot) {
    private val panelsTelemetry = PanelsTelemetry.telemetry

    companion object {
        @JvmField var targetVel = 1000.0
    }

    private var firstOnUpdate = true
    private var lastLoopTime = 0.0
    private var maxLoopTime = 0.0
    private var minLoopTime = Double.MAX_VALUE

    override fun start() {
        PanelsConfigurables.refreshClass(this::class)
        PanelsConfigurables.refreshClass(Transfer::class)

        val driver = CommandGamepad(gamepad1)

        driver.a.onTrue(robot.transfer.setTarget(targetVel))
        driver.b.onTrue(robot.transfer.stop())

        driver.dpadUp.onTrue(robot.transfer.slowIn())
        driver.dpadDown.onTrue(robot.transfer.outtake())
        driver.x.onTrue(robot.transfer.shoot())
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

        if (robot.transfer.active) {
            robot.transfer.targetVelocity = targetVel
        }

        val currentVelocity = abs(robot.transfer.getVelocity())
        val power = robot.transfer.motor.throttle
        val error = if (robot.transfer.active) targetVel - currentVelocity else 0.0

        val firingSensors = robot.transfer.getFiringSensors()

        panelsTelemetry.addData("targetVelocity", targetVel)
        panelsTelemetry.addData("currentVelocity", currentVelocity)
        panelsTelemetry.addData("error", error)
        panelsTelemetry.addData("power", power)
        panelsTelemetry.addData("ballCount", robot.transfer.getBallCount())
        panelsTelemetry.addData("firingSensors", if (firingSensors.isEmpty()) "None" else firingSensors.joinToString(", "))
        panelsTelemetry.addData("active", robot.transfer.active)
        panelsTelemetry.addData("loopTime", loopTime)
        panelsTelemetry.update(telemetry)
    }
    private var lastTelemetryTime = 0.0
}
