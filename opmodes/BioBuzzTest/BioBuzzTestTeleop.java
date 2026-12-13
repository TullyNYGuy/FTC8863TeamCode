package org.firstinspires.ftc.teamcode.opmodes.BioBuzzTest;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import com.pedropathing.follower.Follower;
import org.firstinspires.ftc.teamcode.pedro.Constants;

/**
 * This Opmode is a shell for a linear OpMode. Copy this file and fill in your code as indicated.
 */
@TeleOp(name = "BioBuzz Test Teleop", group = "Test")
//@Disabled
public class BioBuzzTestTeleop extends LinearOpMode {

    // Put your variable declarations here

    // declare a variable for the pedro pathing follower
    private Follower follower;

    @Override
    public void runOpMode() {


        // Put your initializations here

        // create the pedropathing follower
        follower = Constants.create(hardwareMap);

        // Wait for the start button
        telemetry.addData(">", "Press Start to run");
        telemetry.update();
        waitForStart();

        // Put your calls here - they will not run in a loop

        while (opModeIsActive()) {

            // Put your calls that need to run in a loop here

            // feed the joystick values into the pedropathing follower. It will control the wheel motors
            follower.manual(
                    -gamepad1.left_stick_y,
                    -gamepad1.left_stick_x,
                    -gamepad1.right_stick_x
            );
            follower.update();

            // Display the current value
            telemetry.addData(">", "Press Stop to end test.");
            telemetry.update();

            idle();
        }

        // Put your cleanup code here - it runs as the application shuts down
        telemetry.addData(">", "Done");
        telemetry.update();

    }
}
