package org.firstinspires.ftc.teamcode.mechanisms

import android.util.Size
import com.pedropathing.ivy.Command
import com.pedropathing.math.Pose
import dev.nextftc.hardware.RobotController.hardwareMap
import dev.nextftc.robot.Mechanism
import org.firstinspires.ftc.robotcore.external.hardware.camera.CameraCompatibilityManager
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName
import org.firstinspires.ftc.teamcode.core.Dimensions
import org.firstinspires.ftc.teamcode.core.Dimensions.cellX
import org.firstinspires.ftc.teamcode.core.PoseManager
import org.firstinspires.ftc.teamcode.core.RobotHardware
import org.firstinspires.ftc.vision.VisionPortal
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor
import kotlin.math.abs

enum class HiveTagSide { AUDIENCE, SCORING }

class HiveManager : Mechanism {
    var HIVE_PITCH_THRESHOLD = 8.0
    val HIVE_FLIP_THRESHOLD = 15.0
    var lastPitch = 0.0
    var lastDetectedTagName = ""
    var lastPitchThresholdUsed = HIVE_PITCH_THRESHOLD
    var hiveOnRight = true

    val isHiveUp: Boolean
        get() = lastPitch < lastPitchThresholdUsed

    val isHiveDown: Boolean
        get() = lastPitch >= lastPitchThresholdUsed

    val targetTagFilter: Char
        get() = if (PoseManager.redAlliance) 'R' else 'B'

    var processor: AprilTagProcessor? = null
        private set

    var turretArducam: VisionPortal? = null
        private set

    fun initVision() {
        closeVision()

        CameraCompatibilityManager.getInstance().addQuirk(
            0x0C45, // Arducam Vendor ID
            0x6366, // OV9281 Product ID
            CameraCompatibilityManager.Quirk.AVOID_LIB_USB_RESET_DEVICE
        )

        val newProcessor = AprilTagProcessor.Builder()
            .setDrawTagID(true)
            .setDrawTagOutline(true)
            .setDrawAxes(true)
            .setDrawCubeProjection(true)
            .setLensIntrinsics(914.0, 914.0, 640.0, 400.0)
            .build()

        val newPortal = VisionPortal.Builder()
            .setCamera(hardwareMap.get(WebcamName::class.java, RobotHardware.CAM_TURRET.deviceName))
            .addProcessor(newProcessor)
            .setCameraResolution(Size(1280, 800))
            .setStreamFormat(VisionPortal.StreamFormat.MJPEG)
            .build()

        processor = newProcessor
        turretArducam = newPortal
    }

    fun closeVision() {
        turretArducam?.close()
        turretArducam = null
        processor = null
    }

    fun analyzeLatestFrame(
        alliance: Char? = null,
        side: HiveTagSide? = null,
        tagId: Int? = null,
        tagName: String? = null,
        pitchThreshold: Double = HIVE_PITCH_THRESHOLD
    ): AprilTagClusterDetection? {
        val activeProcessor = processor ?: return null
        val detections = activeProcessor.detections ?: emptyList()

        val targetAllianceChar = alliance ?: (if (PoseManager.redAlliance) 'R' else 'B')

        val clusterDetection = detections.filterIsInstance<AprilTagClusterDetection>()
            .firstOrNull { cluster ->
                val meta = cluster.metadata
                val name = meta?.name.orEmpty()

                val isMatchingAlliance = name.isNotEmpty() && name[0].equals(targetAllianceChar, ignoreCase = true)
                val isMatchingId = tagId == null || name.contains("$tagId")
                val isMatchingName = tagName == null || name.contains(tagName, ignoreCase = true)

                val isMatchingSide = when (side) {
                    HiveTagSide.AUDIENCE -> name.contains("AUDIENCE", ignoreCase = true)
                    HiveTagSide.SCORING -> name.contains("SCORING", ignoreCase = true)
                    null -> true
                }

                val isRightSideUp = cluster.ftcPose?.let { abs(it.roll) < 90.0 } ?: true

                isMatchingAlliance && isMatchingId && isMatchingName && isMatchingSide && isRightSideUp
            }

        if (clusterDetection?.ftcPose != null) {
            lastPitch = clusterDetection.ftcPose.pitch
            lastDetectedTagName = clusterDetection.metadata?.name.orEmpty()
            lastPitchThresholdUsed = pitchThreshold
        }

        return clusterDetection
    }

    fun takeSnapshot(pauseAfter: Boolean = false): AprilTagClusterDetection? {
        val result = analyzeLatestFrame()
        if (pauseAfter) {
            turretArducam?.stopStreaming()
        }
        return result
    }

    /**
     * One-line Command to check AprilTag detection by Alliance color & Side location.
     * Requires explicit alliance ('R' or 'B') and side (HiveTagSide.SCORING or HiveTagSide.AUDIENCE).
     *
     * Usages:
     * ```
     * beaverRobot.hiveManager.checkHive('R', HiveTagSide.SCORING, 8.0)
     * beaverRobot.hiveManager.checkHive('B', HiveTagSide.AUDIENCE, 10.0)
     * ```
     */
    @JvmOverloads
    fun checkHive(
        alliance: Char,
        side: HiveTagSide,
        pitchThreshold: Double = 8.0,
        pauseAfter: Boolean = false
    ): Command = Command.build()
        .setStart {
            analyzeLatestFrame(
                alliance = alliance,
                side = side,
                pitchThreshold = pitchThreshold
            )
            if (pauseAfter) {
                turretArducam?.stopStreaming()
            }
        }
        .requiring(this)

    /**
     * One-line Command to check AprilTag detection by specific Tag ID.
     *
     * Usage:
     * ```
     * beaverRobot.hiveManager.checkHive(tagId = 4, pitchThreshold = 8.0)
     * ```
     */
    @JvmOverloads
    fun checkHive(
        tagId: Int,
        pitchThreshold: Double = 8.0,
        pauseAfter: Boolean = false
    ): Command = Command.build()
        .setStart {
            analyzeLatestFrame(
                tagId = tagId,
                pitchThreshold = pitchThreshold
            )
            if (pauseAfter) {
                turretArducam?.stopStreaming()
            }
        }
        .requiring(this)

    /**
     * One-line Command to check AprilTag detection by specific Tag Name.
     *
     * Usage:
     * ```
     * beaverRobot.hiveManager.checkHive(tagName = "R_AUDIENCE", pitchThreshold = 10.0)
     * ```
     */
    @JvmOverloads
    fun checkHive(
        tagName: String,
        pitchThreshold: Double = 8.0,
        pauseAfter: Boolean = false
    ): Command = Command.build()
        .setStart {
            analyzeLatestFrame(
                tagName = tagName,
                pitchThreshold = pitchThreshold
            )
            if (pauseAfter) {
                turretArducam?.stopStreaming()
            }
        }
        .requiring(this)

    fun visionUpdate(): Command = Command.build()
        .setStart {
            analyzeLatestFrame()
        }
        .requiring(this)

    fun setHiveRight(): Command = Command.build().setStart { hiveOnRight = true }.requiring(this)
    fun setHiveLeft(): Command = Command.build().setStart { hiveOnRight = false }.requiring(this)
    fun flipHive(): Command = Command.build().setStart { hiveOnRight = !hiveOnRight }.requiring(this)

    fun updateHivePosition(robotPose: Pose) {
        if (hiveOnRight && robotPose.y() > (70.75 + HIVE_FLIP_THRESHOLD)) hiveOnRight = false
        else if (!hiveOnRight && robotPose.y() < (70.75 - HIVE_FLIP_THRESHOLD)) hiveOnRight = true
    }

    private val hiveDynamicOffset = listOf(
        0.0 to 1.0,
        (24.0) to 0.0,
        (Dimensions.fieldLength - 30.0) to -2.0
    )

    fun getTargetPose(robotX: Double): Pose {
        val offset = hiveDynamicOffset
            .lastOrNull { (minX, _) -> robotX >= minX }
            ?.second ?: 0.0

        val targetX = cellX + offset
        val targetY = if (hiveOnRight) 55.0 else 141.5 - 55.0
        return Pose(targetX, targetY, 0.0)
    }
}
