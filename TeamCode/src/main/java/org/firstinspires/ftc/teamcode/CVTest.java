package org.firstinspires.ftc.teamcode;

import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.CVPathGen;

import java.util.ArrayList;

@TeleOp
public class CVTest extends LinearOpMode {
    private CVPathGen pather;
    private Follower follower;
    public static boolean isRed = true;
    private boolean isPathing = false;

    @Override
    public void runOpMode() throws InterruptedException {
        follower = Constants.create(hardwareMap);
        follower.setPose(new Pose(24, 70, Math.toRadians(90)));
        follower.update();
        pather = new CVPathGen(hardwareMap, follower, isRed, telemetry);

        waitForStart();
        while (opModeIsActive()) {
            follower.update();
            ArrayList<Pose> allBalls = pather.getBalls(false);

            if (gamepad1.a){
                Path curve = Paths.through(
                                follower.pose(),
                                allBalls.get(0), // First target point
                                allBalls.get(allBalls.size() - 1) // Final target point
                        )
                        .tangent(); // Fixed method name to apply tangent heading interpolation

                follower.follow(curve);
                isPathing = true;
            }

            if (follower.isBusy() && follower.atParametricEnd()) {
                follower.stop();
                isPathing = false;
            }

            for (Pose ball : allBalls) {
                telemetry.addLine("(" + ball.x() + ", " + ball.y() + ")");
            }
            telemetry.addData("Robot X", follower.pose().x());
            telemetry.addData("Robot Y", follower.pose().y());
            telemetry.addData("Remaining", follower.remainingDistance());
            telemetry.addData("Dist to endpoint", follower.distanceToEndpoint());
            telemetry.addData("Completion", follower.completion());
            telemetry.update();
        }
    }
}
