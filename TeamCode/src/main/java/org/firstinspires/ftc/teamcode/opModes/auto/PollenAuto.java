package org.firstinspires.ftc.teamcode.opModes.auto;

import static org.firstinspires.ftc.teamcode.CVTest.isRed;

import com.pedropathing.api.Paths;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.skeletonarmy.marrow.weaver.PathConfig;
import com.skeletonarmy.marrow.weaver.PathResult;
import com.skeletonarmy.marrow.weaver.PedroPathingConverter;
import com.skeletonarmy.marrow.weaver.Weaver;
import com.skeletonarmy.marrow.zones.CircleZone;
import com.skeletonarmy.marrow.zones.Point;
import com.skeletonarmy.marrow.zones.PolygonZone;

import org.firstinspires.ftc.teamcode.CVPathGen;
import org.firstinspires.ftc.teamcode.mechanisms.Vision;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.ArrayList;

@Autonomous(name = "PollenAuto", group = "Autonomous")
public class PollenAuto extends OpMode {
    private Follower follower;
    private CVPathGen pather;

    private PathResult result;
    private boolean pathGenerated = false;

    @Override
    public void init() {
        // 1. Initialize the follower FIRST so it isn't null when passed to Vision
        follower = Constants.create(hardwareMap);
        follower.setPose(new Pose(24, 70, Math.toRadians(90)));
        // FIX: Instantiate the pather object so it isn't null when init_loop calls it
        pather = new CVPathGen(hardwareMap, follower, isRed, telemetry);

        // 3. Configure Weaver
        Weaver.setConfig(new PathConfig()
                .intakeWidth(5.0)
                .turnCostWeight(1.0)
                .clearance(1.0)
                .robotWidth(14.0)
                .robotHeight(16.0)
                .smoothing(true));




        telemetry.addData("Status", "Initialized. Waiting for vision targets...");
    }

    @Override
    public void init_loop() {
        // Update the follower to ensure localizer tracking stays healthy
        follower.update();

        // Grab the latest game elements detected by the Limelight
        ArrayList<Pose> allBalls = pather.getBalls(false);

        telemetry.addData("Detected Elements", allBalls.size());



        // Only build the path once elements are found and we haven't generated a path yet
        if (!allBalls.isEmpty() && !pathGenerated) {
            result = Weaver.builder()
                    .start(new Point(24, 70, Math.toRadians(90.0)))
                    .targets(allBalls, ball -> new Point(ball.x(), ball.y(), ball.heading()))
                    .obstacles( new PolygonZone(new Point(0, 141.5), new Point(141.5, 141.5), 1),
                     new PolygonZone(new Point(0, 0), new Point(0, 141.5), 1))
                    .maxTargets(3)
                    .build();



            // Mark as true to satisfy the IDE warning and stop rebuilding every cycle
            pathGenerated = true;

            telemetry.addData("Path Status", "Path Generated successfully!");
        }
        telemetry.update();
    }

    @Override
    public void start() {
        if (result != null) {
            Path generatedPath = PedroPathingConverter.toPath(result)
                    .with(Constants.foresightConfig.maxPathSpeed.at(0.5));

            follower.follow(generatedPath);
        } else {
            telemetry.addData("Warning", "No targets detected before match start!");
            telemetry.update();
        }
    }

    @Override
    public void loop() {
        // Keep updating Pedro Pathing control loops during execution
        follower.update();
    }
}
