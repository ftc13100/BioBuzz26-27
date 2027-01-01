//package org.firstinspires.ftc.teamcode.opmodes.teleop
//
//import com.bylazar.configurables.PanelsConfigurables
//import com.bylazar.configurables.annotations.Configurable
//import com.bylazar.telemetry.PanelsTelemetry
//import dev.nextftc.robot.opmode.NextOpMode
//import dev.nextftc.robot.opmode.NextTeleop
//import dev.nextftc.robot.triggers.CommandGamepad
//import org.firstinspires.ftc.teamcode.BeaverRobot
//import org.firstinspires.ftc.teamcode.mechanisms.Turret
//import org.firstinspires.ftc.teamcode.utils.BeaverLogger
//import org.firstinspires.ftc.teamcode.utils.SinusoidalVectorParameters
//import org.firstinspires.ftc.teamcode.utils.TestVectors
//
//@Configurable
//@NextTeleop(name = "Turret Test Vectors")
//class TurretTestVectors(val robot: BeaverRobot) : NextOpMode(robot) {
//    private val panelsTelemetry = PanelsTelemetry.telemetry
//    private lateinit var logger: BeaverLogger
//
//    companion object {
//        var targetPos = 180.0
//    }
//
//    private var firstOnUpdate = true
//    private var lastLoopTime = 0.0
//    private var maxLoopTime = 0.0
//    private var minLoopTime = Double.MAX_VALUE
//
//    private var sineParameters = SinusoidalVectorParameters(30 * 1000.0, 0.0, 360.0)
//
//    private val periodIterations = 5
//    private val periods = arrayOf(10000.0, 5000.0, 2000.0, 1000.0)
//    private var periodIndex = 0
//
//    init {
//        logger = BeaverLogger()
//    }
//
//    override fun start() {
//        PanelsConfigurables.refreshClass(this::class)
//        PanelsConfigurables.refreshClass(Turret::class)
//
//        val driver = CommandGamepad(gamepad1)
//        robot.turret.toAngle(targetPos)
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
//        if (periodIndex >= periods.size) targetPos = 0.0
//        else {
//            sineParameters.period = periods[periodIndex]
//            targetPos = TestVectors.getSine(now, sineParameters).coerceIn(0.0, 360.0)
//        }
//
//        robot.turret.toAngle(targetPos)
//
//        val turretRelPos = robot.turret.encoder.currentPosition
//        val error = targetPos - turretRelPos
//
//        panelsTelemetry.addData("targetPos", targetPos)
//        panelsTelemetry.addData("turretRelPos", turretRelPos)
//        panelsTelemetry.addData("error", error)
//        panelsTelemetry.addData("loopTime", loopTime)
//        panelsTelemetry.update(telemetry)
//
//        logger.log(
//            "time" to System.currentTimeMillis(),
//            "turretTarget" to targetPos,
//            "turretActual" to turretRelPos,
//            "turretError" to error
//        )
//    }
//    private var lastTelemetryTime = 0.0
//}
