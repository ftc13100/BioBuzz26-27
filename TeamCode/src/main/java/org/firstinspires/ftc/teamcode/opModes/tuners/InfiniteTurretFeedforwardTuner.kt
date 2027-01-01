package org.firstinspires.ftc.teamcode.opModes.tuners

import com.bylazar.configurables.PanelsConfigurables
import com.bylazar.configurables.annotations.Configurable
import com.bylazar.telemetry.PanelsTelemetry
import com.pedropathing.ivy.commands.Commands.instant
import dev.nextftc.robot.opmode.NextOpMode
import dev.nextftc.robot.opmode.NextTeleop
import dev.nextftc.robot.triggers.CommandGamepad
import org.firstinspires.ftc.teamcode.BeaverRobot
import org.firstinspires.ftc.teamcode.core.TimingManager
import org.firstinspires.ftc.teamcode.mechanisms.Turret
import org.firstinspires.ftc.teamcode.utils.BeaverLogger

@Configurable
@NextTeleop(name = "Infinite Turret Feedforward Tuner")
class InfiniteTurretFeedforwardTuner(val robot: BeaverRobot) : NextOpMode(robot) {
    private val panelsTelemetry = PanelsTelemetry.telemetry
    private lateinit var logger: BeaverLogger

    companion object {
        @JvmField var rampTimeSeconds = 10.0
        @JvmField var maxPower = 1.0
        @JvmField var reverseDirection = false
    }

    private var running = false
    private var startTimeMs = 0.0
    private var lastAngle = 0.0
    private var currentPower = 0.0
    private var currentVelocity = 0.0
    private var firstOnUpdate = true

    override fun start() {
        PanelsConfigurables.refreshClass(this::class)
        PanelsConfigurables.refreshClass(Turret::class)

        logger = BeaverLogger()

        val turret = robot.turret
        turret.state = Turret.State.MANUAL
        turret.disableTracking().schedule()
        turret.setThrottle(0.0)

        val driver = CommandGamepad(gamepad1)

        driver.a.onTrue(instant {
            startRamp()
        })

        driver.b.onTrue(instant {
            stopRamp()
        })

        driver.x.onTrue(instant {
            reverseDirection = !reverseDirection
        })

        driver.dpadUp.onTrue(instant {
            rampTimeSeconds = (rampTimeSeconds + 1.0).coerceAtMost(60.0)
        })

        driver.dpadDown.onTrue(instant {
            rampTimeSeconds = (rampTimeSeconds - 1.0).coerceAtLeast(1.0)
        })
    }

    private fun startRamp() {
        val turret = robot.turret
        turret.state = Turret.State.MANUAL
        turret.disableTracking().schedule()
        startTimeMs = TimingManager.now
        lastAngle = turret.currentAngle
        currentPower = 0.0
        currentVelocity = 0.0
        running = true
    }

    private fun stopRamp() {
        running = false
        currentPower = 0.0
        robot.turret.setThrottle(0.0)
    }

    override fun periodic() {
        TimingManager.updateTiming()
        val nowMs = TimingManager.now
        val turret = robot.turret
        val currentAngle = turret.currentAngle

        if (firstOnUpdate) {
            lastAngle = currentAngle
            firstOnUpdate = false
            return
        }

        val dt = TimingManager.loopTime / 1000.0

        if (dt > 0.0) {
            var angleDelta = currentAngle - lastAngle
            if (angleDelta > 180.0) angleDelta -= 360.0
            if (angleDelta < -180.0) angleDelta += 360.0
            currentVelocity = angleDelta / dt
        }
        lastAngle = currentAngle

        if (running) {
            val elapsedTimeSec = (nowMs - startTimeMs) / 1000.0
            val progress = (elapsedTimeSec / rampTimeSeconds).coerceIn(0.0, 1.0)
            val targetThrottle = progress * maxPower
            currentPower = if (reverseDirection) -targetThrottle else targetThrottle

            turret.setThrottle(currentPower)

            if (progress >= 1.0) {
                running = false
            }

            logger.log(
                "time" to nowMs,
                "elapsedSec" to (nowMs - startTimeMs) / 1000.0,
                "power" to currentPower,
                "velocityDegPerSec" to currentVelocity,
                "currentAngle" to currentAngle
            )
        } else {
            turret.setThrottle(0.0)
            currentPower = 0.0
        }

        panelsTelemetry.addData("Running", running)
        panelsTelemetry.addData("Ramp Time (s)", rampTimeSeconds)
        panelsTelemetry.addData("Direction", if (reverseDirection) "Reverse" else "Forward")
        panelsTelemetry.addData("Current Power", currentPower)
        panelsTelemetry.addData("Turret Angle (deg)", currentAngle)
        panelsTelemetry.addData("Turret Velocity (deg/s)", currentVelocity)
        panelsTelemetry.addData("Loop Time (ms)", TimingManager.loopTime)
        panelsTelemetry.addData("Controls", "A=Start, B=Stop, X=Flip Dir, DPad Up/Down=Ramp Time")
        panelsTelemetry.update(telemetry)
    }

    override fun end() {
        logger.close()
        robot.turret.setThrottle(0.0)
    }
}
