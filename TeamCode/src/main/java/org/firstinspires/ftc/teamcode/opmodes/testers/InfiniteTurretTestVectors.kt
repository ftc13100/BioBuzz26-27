package org.firstinspires.ftc.teamcode.opmodes.testers

import com.bylazar.configurables.PanelsConfigurables
import com.bylazar.configurables.annotations.Configurable
import com.bylazar.telemetry.PanelsTelemetry
import com.pedropathing.ivy.commands.Commands.instant
import dev.nextftc.robot.opmode.NextOpMode
import dev.nextftc.robot.opmode.NextTeleop
import dev.nextftc.robot.triggers.CommandGamepad
import org.firstinspires.ftc.teamcode.BeaverRobot
import org.firstinspires.ftc.teamcode.mechanisms.InfiniteTurret
import org.firstinspires.ftc.teamcode.utils.BeaverLogger
import org.firstinspires.ftc.teamcode.utils.SinusoidalVectorParameters
import org.firstinspires.ftc.teamcode.utils.TestVectors

@Configurable
@NextTeleop(name = "Infinite Turret Test Vectors")
class InfiniteTurretTestVectors(val robot: BeaverRobot) : NextOpMode(robot) {
    private val panelsTelemetry = PanelsTelemetry.telemetry
    private lateinit var logger: BeaverLogger

    companion object {
        var targetPos = 180.0
    }

    private var firstOnUpdate = true
    private var lastLoopTime = 0.0
    private var maxLoopTime = 0.0
    private var minLoopTime = Double.MAX_VALUE

    private var sineParameters = SinusoidalVectorParameters(30 * 1000.0, 0.0, 360.0)

    private val periodIterations = 5
    private val periods = arrayOf(10000.0, 5000.0, 2000.0, 1000.0)
    private var periodIndex = 0

    init {
        logger = BeaverLogger()
    }

    override fun start() {
        PanelsConfigurables.refreshClass(this::class)
        PanelsConfigurables.refreshClass(InfiniteTurret::class)

        val turret = robot.infiniteTurret
        turret.state = InfiniteTurret.State.PID
        turret.disableTracking().schedule()
        turret.targetAngle = targetPos

        val driver = CommandGamepad(gamepad1)

        driver.a.onTrue(instant {
            turret.state = InfiniteTurret.State.PID
        })

        driver.b.onTrue(instant {
            turret.state = InfiniteTurret.State.MANUAL
            turret.setThrottle(0.0)
        })

        driver.dpadUp.onTrue(instant {
            sineParameters.high = (sineParameters.high + 10.0).coerceAtMost(360.0)
            sineParameters.low = (sineParameters.low - 10.0).coerceAtLeast(0.0)
        })

        driver.dpadDown.onTrue(instant {
            sineParameters.high = (sineParameters.high - 10.0).coerceAtLeast(sineParameters.low)
            sineParameters.low = (sineParameters.low + 10.0).coerceAtMost(sineParameters.high)
        })

        sineParameters.period = periods[periodIndex]
        TestVectors.referenceTime = System.nanoTime() / 1_000_000.0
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

        val periodsPassed = ((now - TestVectors.referenceTime) / sineParameters.period).toInt()

        if (periodsPassed >= periodIterations) {
            TestVectors.referenceTime += periodIterations * sineParameters.period
            periodIndex++
        }

        val turret = robot.infiniteTurret

        if (periodIndex >= periods.size) {
            targetPos = 0.0
            turret.state = InfiniteTurret.State.MANUAL
            turret.setThrottle(0.0)
        } else {
            sineParameters.period = periods[periodIndex]
            targetPos = TestVectors.getSine(now, sineParameters).coerceIn(0.0, 360.0)
        }

        if (turret.state == InfiniteTurret.State.PID) {
            turret.targetAngle = targetPos
        }

        val currentAngle = turret.currentAngle
        val error = turret.getWrappedError(targetPos, currentAngle)
        val servoPower = turret.servo1.power

        panelsTelemetry.addData("targetPos", targetPos)
        panelsTelemetry.addData("currentAngle", currentAngle)
        panelsTelemetry.addData("error", error)
        panelsTelemetry.addData("servoPower", servoPower)
        panelsTelemetry.addData("state", turret.state)
        panelsTelemetry.addData("loopTime", loopTime)
        panelsTelemetry.update(telemetry)

        logger.log(
            "time" to System.currentTimeMillis(),
            "infiniteTurretTarget" to targetPos,
            "infiniteTurretActual" to currentAngle,
            "infiniteTurretError" to error,
            "infiniteTurretPower" to servoPower
        )
    }
    private var lastTelemetryTime = 0.0
}
