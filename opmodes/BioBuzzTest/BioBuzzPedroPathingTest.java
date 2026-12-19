package org.firstinspires.ftc.teamcode.opmodes.BioBuzzTest;
import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.util.ElapsedTime;


import org.firstinspires.ftc.teamcode.Lib.FTCLib.GobildaRGBIndicator;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "AutoPath", group = "Autonomous")
public class BioBuzzPedroPathingTest extends LinearOpMode {
    public enum AutoStates {
        WAIT_FOR_START,
        RUNNING_PATH_ONE,
        START_ACTION_ONE,
        RUNNING_ACTION_ONE,
        START_PATH_TWO,
        RUNNING_PATH_TWO,
        RUNNING_PATH_THREE,
        RUNNING_PATH_FOUR,
        RUNNING_PATH_FIVE,
        WAITING_FOR_TIMER,
        WAITING_FOR_TIMER2,
        COMPLETE;
    }

    private AutoStates currentState = AutoStates.WAIT_FOR_START;
    private GobildaRGBIndicator robotLight;

    private Follower follower;
    private ElapsedTime timer;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(56, 8, 90);
    private final Pose path1 = poseFactory.of(56.3542, 46.0945, 180);
    private final Pose point2 = poseFactory.of(88.8487, 46.1939, -179.8246);
    private final Pose point3 = poseFactory.of(89.036, 74.3417, -90.3812);
    private final Pose point4 = poseFactory.of(57.8372, 73.3712, 1.7818);
    private final Pose point5 = poseFactory.of(55.6655, 8.7664, 88.0747);

    public Path path1() {
        return Paths.line(start, path1).linear(start, path1);
    }

    public Path path2() {
        return Paths.line(path1, point2).reverseTangent();
    }

    public Path path3() {
        return Paths.line(point2, point3).reverseTangent();
    }

    public Path path4() {
        return Paths.line(point3, point4).reverseTangent();
    }

    public Path path5() {
        return Paths.line(point4, point5).reverseTangent();
    }

    // Autonomous routine

    @Override
    public void runOpMode() {
        robotLight = new GobildaRGBIndicator(hardwareMap,telemetry,"Daryl");
//        Scheduler.reset();
        timer= new ElapsedTime();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        waitForStart();
        follower.follow(path1());
        currentState=AutoStates.RUNNING_PATH_ONE;
        while (opModeIsActive()) {
            follower.update();
            switch (currentState){
                case RUNNING_PATH_ONE:
                    if (!follower.isBusy()) {
                    robotLight.setColor(GobildaRGBIndicator.IndicatorColor.RED);
                        timer.reset();
                    currentState = AutoStates.WAITING_FOR_TIMER;
                    }
                    break;
                case WAITING_FOR_TIMER:
                    if (timer.milliseconds() >2000) {
                        follower.follow(path2());
                        currentState= AutoStates.RUNNING_PATH_TWO;
                    }
                    break;
                case RUNNING_PATH_TWO:
                    if (!follower.isBusy()) {
                        robotLight.setColor(GobildaRGBIndicator.IndicatorColor.GREEN);
                        timer.reset();
                        currentState = AutoStates.WAITING_FOR_TIMER2;
                    }
                    break;
                case WAITING_FOR_TIMER2:
                    if (timer.milliseconds() >5000) {
                        follower.follow(path3());
                        currentState= AutoStates.RUNNING_PATH_THREE;
                    }
                    break;
                case RUNNING_PATH_THREE:
                    if (!follower.isBusy()) {
                        robotLight.setColor(GobildaRGBIndicator.IndicatorColor.ORANGE);
                        follower.follow(path4());
                        currentState = AutoStates.RUNNING_PATH_FOUR;
                    }
                    break;
                case RUNNING_PATH_FOUR:
                    if (!follower.isBusy()) {
                        robotLight.setColor(GobildaRGBIndicator.IndicatorColor.BLUE);
                        follower.follow(path5());
                        currentState = AutoStates.RUNNING_PATH_FIVE;
                    }
                    break;
                case RUNNING_PATH_FIVE:
                    if (!follower.isBusy()) {
                        robotLight.setColor(GobildaRGBIndicator.IndicatorColor.YELLOW);
                        currentState = AutoStates.COMPLETE;
                    }
                    break;
                case COMPLETE:
                    break;
            }


            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }


}

