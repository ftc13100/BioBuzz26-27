//package org.firstinspires.ftc.teamcode.opmodes.teleop
//
//import com.bylazar.configurables.PanelsConfigurables
//import com.bylazar.configurables.annotations.Configurable
//import com.bylazar.telemetry.PanelsTelemetry
//import com.pedropathing.ivy.commands.Commands.instant
//import dev.nextftc.robot.opmode.NextOpMode
//import dev.nextftc.robot.opmode.NextTeleop
//import dev.nextftc.robot.triggers.CommandGamepad
//import org.firstinspires.ftc.teamcode.BeaverRobot
//import org.firstinspires.ftc.teamcode.mechanisms.Shooter
//import org.firstinspires.ftc.teamcode.utils.BeaverLogger
//import org.firstinspires.ftc.teamcode.utils.SinusoidalVectorParameters
//import org.firstinspires.ftc.teamcode.utils.TestVectors
//import kotlin.math.abs
//
//@Configurable
//@NextTeleop(name = "Shooter Test Vectors")
//class ShooterTestVectors(val robot: BeaverRobot) : NextOpMode(robot) {
//    private val panelsTelemetry = PanelsTelemetry.telemetry
//    private lateinit var logger: BeaverLogger
//
//    companion object {
//        var targetVel = 1600.0
//    }
//
//    private var firstOnUpdate = true
//    private var lastLoopTime = 0.0
//    private var maxLoopTime = 0.0
//    private var minLoopTime = Double.MAX_VALUE
//
//    private var sineParameters = SinusoidalVectorParameters(30 * 1000.0, 1000.0, 2000.0)
//
//    private val periodIterations = 5
//    private val periods = arrayOf(20000.0, 10000.0, 5000.0)
//    private var periodIndex = 0
//
//    init {
//        logger = BeaverLogger()
//    }
//
//    override fun start() {
//        PanelsConfigurables.refreshClass(this::class)
//        PanelsConfigurables.refreshClass(Shooter::class)
//
//        val driver = CommandGamepad(gamepad1)
//        robot.shooter.spinAtSpeed(targetVel)
//
//        driver.a.onTrue(robot.shooter.spinAtSpeed(targetVel))
//        driver.b.onTrue(robot.shooter.stop())
//        driver.x.onTrue(instant { robot.shooter.useBangBang = !robot.shooter.useBangBang })
//
//        driver.dpadUp.onTrue(instant {
//            sineParameters.high += 40
//            sineParameters.low -= 40
//        })
//
//        driver.dpadDown.onTrue(instant {
//            sineParameters.high -= 40
//            sineParameters.low += 40
//        })
//
//        sineParameters.period = periods[periodIndex]
//        TestVectors.referenceTime = System.nanoTime() / 1_000_000.0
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
//        val periodsPassed = ((now - TestVectors.referenceTime) / sineParameters.period).toInt()
//
//        if (periodsPassed >= periodIterations) {
//            TestVectors.referenceTime += periodIterations * sineParameters.period
//            periodIndex++
//        }
//
//        if (periodIndex >= periods.size) targetVel = 0.0
//        else {
//            sineParameters.period = periods[periodIndex]
//            targetVel = TestVectors.getSine(now, sineParameters)
//        }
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
//
//        logger.log(
//            "time" to System.currentTimeMillis(),
//            "shooterTarget" to targetVel,
//            "shooterActual" to currentVelocity,
//            "shooterError" to error,
//            "shooterThrottle" to power,
//        )
//    }
//    private var lastTelemetryTime = 0.0
//}