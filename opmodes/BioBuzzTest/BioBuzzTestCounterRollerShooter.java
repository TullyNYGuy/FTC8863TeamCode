package org.firstinspires.ftc.teamcode.opmodes.BioBuzzTest;

import com.acmerobotics.dashboard.FtcDashboard;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.Lib.BioBuzzLib.BioBuzzCounterRollerHoodServo;
import org.firstinspires.ftc.teamcode.Lib.BioBuzzLib.BioBuzzCounterRollerShooterMotor;
import org.firstinspires.ftc.teamcode.Lib.DecodeLib.DecodeBallShooter;
import org.firstinspires.ftc.teamcode.Lib.DecodeLib.DecodeIntakeMotor;
import org.firstinspires.ftc.teamcode.Lib.DecodeLib.DecodePinpointDrive;
import org.firstinspires.ftc.teamcode.Lib.DecodeLib.DecodeRampServo;
import org.firstinspires.ftc.teamcode.Lib.DecodeLib.DecodeSorterMotor;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.Debouncer;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.PIDCoefficients;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.PIDFController;

/**
 * This Opmode is a shell for a linear OpMode. Copy this file and fill in your code as indicated.
 */
@TeleOp(name = "BioBuzz Test Counter Roller Shooter", group = "Test")
//@Disabled
public class BioBuzzTestCounterRollerShooter extends LinearOpMode {

    // Put your variable declarations her
    BioBuzzCounterRollerShooterMotor shooterMotor;
    BioBuzzCounterRollerHoodServo hoodServo;

    PIDFController controller;

    @Override
    public void runOpMode() {
        int rpm = 0;
        int nextRPM = 0;
        int courseRPMAdjustment = 500;
        int fineRPMAdjustment = 50;
        boolean pIDFMode = false;
        double actualRPM = 0;

        // These debounce the buttons so that you only see a single press even if a button is held
        // down for a long time.
        Debouncer debouncedY = new Debouncer();
        Debouncer debouncedB = new Debouncer();
        Debouncer debouncedX = new Debouncer();
        Debouncer debouncedA = new Debouncer();
        Debouncer debouncedDpadUp = new Debouncer();
        Debouncer debouncedDpadDown = new Debouncer();
        Debouncer debouncedDpadLeft = new Debouncer();

        shooterMotor = new BioBuzzCounterRollerShooterMotor(hardwareMap, telemetry);
        hoodServo = new BioBuzzCounterRollerHoodServo(hardwareMap, telemetry);

        // Put your initializations here
        shooterMotor.init(null);
        controller = new PIDFController(new PIDCoefficients(0,0,.00),.000185,0,0);
        controller.setOutputBounds(-1,1);

        hoodServo.initPosition();

        // Wait for the start button
        telemetry.addData(">", "Press Start to run");
        telemetry.update();

        waitForStart();

        // Put your calls here - they will not run in a loop

        while (opModeIsActive()) {

            if (debouncedY.isPressed(gamepad1.y)) {
                nextRPM = nextRPM + courseRPMAdjustment;
            }

            if (debouncedA.isPressed(gamepad1.a)) {
                nextRPM = nextRPM - courseRPMAdjustment;
            }

            if (debouncedX.isPressed(gamepad1.x)) {
                nextRPM = 6000;
            }

            if (debouncedB.isPressed(gamepad1.b)) {
                nextRPM = 0;
            }

            if (debouncedDpadUp.isPressed(gamepad1.dpad_up)) {
                nextRPM = nextRPM + fineRPMAdjustment;
            }

            if (debouncedDpadDown.isPressed(gamepad1.dpad_down)) {
                nextRPM = nextRPM - fineRPMAdjustment;
            }

            if (debouncedDpadLeft.isPressed(gamepad1.dpad_left)) {
                rpm = nextRPM;
                if (pIDFMode) {
                    // running using our own pidf controller to set the RPM
                    controller.setTargetVelocity(rpm);
                    controller.setTargetPosition(rpm);
                } else {
                    // running using the SDK's PIDF controller to set the RPM
                    shooterMotor.setRPM(rpm);
                }

            }

            if (gamepad2.yWasPressed()) {
                shooterMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                pIDFMode = true;
            }

            if (gamepad2.aWasPressed()) {
                shooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
                pIDFMode = false;
            }

            if (gamepad2.dpad_up){
                hoodServo.longPosition();
            }

            if (gamepad2.dpad_down){
                hoodServo.shortPosition();
            }

            if (gamepad2.dpadLeftWasPressed()) {
                hoodServo.mediumPosition();
            }

            // limit the rpm between 0 and 1
            nextRPM = Range.clip(nextRPM, 0, 6000);
            actualRPM = shooterMotor.getActualRPM();;

            if (pIDFMode) {
                double newMotorPower = controller.update(actualRPM, actualRPM);
                shooterMotor.setPower(newMotorPower);
            } else {
                // use the sdk to control speed
            }

            // instructions
            telemetry.addData("gamepad 1 Y = ", "+" + Integer.toString(courseRPMAdjustment));
            telemetry.addData("gamepad 1 X = ", "6000");
            telemetry.addData("gamepad 1 A = ", "-" + Integer.toString(courseRPMAdjustment));
            telemetry.addData("gamepad 1 B = ", "0");
            telemetry.addData("gamepad 1 Dpad up = ", "+" + Integer.toString(fineRPMAdjustment));
            telemetry.addData("gamepad 1 Dpad down = ", "-" + Integer.toString(fineRPMAdjustment));
            telemetry.addData("gamepad 1 Dpad left = ", "Set motor to next rpm");
            telemetry.addData("gamepad 2 Y = ", "PIDF mode");
            telemetry.addData("gamepad 2 A = ", "SDK mode");
            telemetry.addLine();
            // update the user with values
            telemetry.addData("Current Speed = ", rpm);
            telemetry.addData("Next Speed    = ", nextRPM);
            // round actual rpm to an int
            telemetry.addData("Actual RPM    = ", (int) Math.round(actualRPM));
            // round current to 1 decimal place
            telemetry.addData("Current       = ", String.format("%.1f", shooterMotor.getCurrent(CurrentUnit.AMPS)));
            telemetry.addData(">", "stop to finish");
            telemetry.update();

            idle();
        }

        // Put your cleanup code here - it runs as the application shuts down
        telemetry.addData(">", "Done");
        telemetry.update();

    }
}
