package org.firstinspires.ftc.teamcode.opmodes.tuners

import com.bylazar.configurables.PanelsConfigurables
import com.bylazar.configurables.annotations.Configurable
import com.bylazar.telemetry.PanelsTelemetry
import com.pedropathing.ivy.commands.Commands.instant
import dev.nextftc.robot.opmode.NextOpMode
import dev.nextftc.robot.opmode.NextTeleop
import dev.nextftc.robot.triggers.CommandGamepad
import org.firstinspires.ftc.teamcode.BeaverRobot
import org.firstinspires.ftc.teamcode.mechanisms.InfiniteTurret

@Configurable
@NextTeleop(name = "Infinite Turret Tuner")
class InfiniteTurretTuner(val robot: BeaverRobot) : NextOpMode(robot) {
    private val panelsTelemetry = PanelsTelemetry.telemetry

    companion object {
        @JvmField var targetAngle = 180.0
        @JvmField var testPower = 0.3
    }

    private var firstOnUpdate = true
    private var lastLoopTime = 0.0
    private var maxLoopTime = 0.0
    private var minLoopTime = Double.MAX_VALUE

    override fun start() {
        PanelsConfigurables.refreshClass(this::class)
        PanelsConfigurables.refreshClass(InfiniteTurret::class)

        val turret = robot.infiniteTurret
        val driver = CommandGamepad(gamepad1)

        driver.a.onTrue(instant {
            turret.state = InfiniteTurret.State.PID
            turret.targetAngle = targetAngle
        })

        driver.b.onTrue(instant {
            turret.state = InfiniteTurret.State.MANUAL
            turret.setThrottle(0.0)
        })

        driver.x.onTrue(instant {
            if (turret.goalTrackingActive) turret.disableTracking().schedule()
            else turret.enableTracking().schedule()
        })

        driver.dpadUp.onTrue(instant {
            if (turret.state == InfiniteTurret.State.PID) {
                targetAngle = (targetAngle + 15.0) % 360.0
                turret.targetAngle = targetAngle
            } else {
                testPower = (testPower + 0.05).coerceIn(0.0, 1.0)
            }
        })

        driver.dpadDown.onTrue(instant {
            if (turret.state == InfiniteTurret.State.PID) {
                targetAngle = ((targetAngle - 15.0) % 360.0 + 360.0) % 360.0
                turret.targetAngle = targetAngle
            } else {
                testPower = (testPower - 0.05).coerceIn(0.0, 1.0)
            }
        })

        driver.dpadRight.onTrue(instant {
            turret.manualOffset += 5.0
        })

        driver.dpadLeft.onTrue(instant {
            turret.manualOffset -= 5.0
        })

        driver.rightBumper.onTrue(instant {
            if (turret.state == InfiniteTurret.State.MANUAL) {
                turret.setThrottle(testPower)
            }
        }).onFalse(instant {
            if (turret.state == InfiniteTurret.State.MANUAL) {
                turret.setThrottle(0.0)
            }
        })

        driver.leftBumper.onTrue(instant {
            if (turret.state == InfiniteTurret.State.MANUAL) {
                turret.setThrottle(-testPower)
            }
        }).onFalse(instant {
            if (turret.state == InfiniteTurret.State.MANUAL) {
                turret.setThrottle(0.0)
            }
        })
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

        val turret = robot.infiniteTurret
        if (turret.state == InfiniteTurret.State.PID && !turret.goalTrackingActive) {
            turret.targetAngle = targetAngle
        }

        val absAngle = turret.currentAngle
        val currentTarget = turret.targetAngle
        val error = turret.getWrappedError(currentTarget, absAngle)

        panelsTelemetry.addData("State", turret.state)
        panelsTelemetry.addData("Tracking Active", turret.goalTrackingActive)
        panelsTelemetry.addData("Target Angle", currentTarget)
        panelsTelemetry.addData("Absolute Angle", absAngle)
        panelsTelemetry.addData("Wrapped Error", error)
        panelsTelemetry.addData("Servo Power", turret.servo1.power)
        panelsTelemetry.addData("kP", InfiniteTurret.kP)
        panelsTelemetry.addData("kD", InfiniteTurret.kD)
        panelsTelemetry.addData("kVF", InfiniteTurret.kVF)
        panelsTelemetry.addData("positionLookahead", InfiniteTurret.positionLookahead)
        panelsTelemetry.addData("loopTime", loopTime)
        panelsTelemetry.update(telemetry)
    }

    private var lastTelemetryTime = 0.0
}
