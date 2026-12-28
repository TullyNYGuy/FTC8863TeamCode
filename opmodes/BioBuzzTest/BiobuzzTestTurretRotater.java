package org.firstinspires.ftc.teamcode.opmodes.BioBuzzTest;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.Lib.BioBuzzLib.BioBuzzPollenGateServo;
import org.firstinspires.ftc.teamcode.Lib.BioBuzzLib.BioBuzzTurretRotator;
import org.firstinspires.ftc.teamcode.Lib.DecodeLib.DecodeBallShooter;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.Debouncer;

/**
 * This Opmode is a shell for a linear OpMode. Copy this file and fill in your code as indicated.
 */
@TeleOp(name = "Biobuzz Setup Turret Rotater", group = "Setup")
//@Disabled
public class BiobuzzTestTurretRotater extends LinearOpMode {

    // Put your variable declarations here
    public BioBuzzTurretRotator bioBuzzTurretRotator;

    @Override
    public void runOpMode() {
        int currentAngle = 0;
        int nextAngle = 0;
        int coarseAngleAdjustment = 10;
        int fineAngleAdjustment = 1;
        double actualAngle = 0;
        Debouncer debouncedY = new Debouncer();
        Debouncer debouncedB = new Debouncer();
        Debouncer debouncedX = new Debouncer();
        Debouncer debouncedA = new Debouncer();
        Debouncer debouncedDpadUp = new Debouncer();
        Debouncer debouncedDpadDown = new Debouncer();
        Debouncer debouncedDpadLeft = new Debouncer();
        Debouncer debouncedDpadRight = new Debouncer();
        // Put your initializations here
        bioBuzzTurretRotator = new BioBuzzTurretRotator(hardwareMap, telemetry);

        // Wait for the start button
        telemetry.addData(">", "Press Start to run");
        telemetry.update();
        waitForStart();

        // Put your calls here - they will not run in a loop
        
        while (opModeIsActive()){
            if (debouncedY.isPressed(gamepad1.y)) {
                nextAngle = nextAngle + coarseAngleAdjustment;
            }
            if (debouncedA.isPressed(gamepad1.a)) {
                nextAngle = nextAngle - coarseAngleAdjustment;
            }
            if (debouncedX.isPressed(gamepad1.x)) {
                nextAngle = nextAngle + fineAngleAdjustment;
            }
            if (debouncedB.isPressed(gamepad1.b)) {
                nextAngle = nextAngle - fineAngleAdjustment;
            }
            if (debouncedDpadUp.isPressed(gamepad1.dpad_up)) {
                bioBuzzTurretRotator.rotateLeft();
                nextAngle = 150;
            }
            if (debouncedDpadDown.isPressed(gamepad1.dpad_down)) {
                bioBuzzTurretRotator.rotateRight();
                nextAngle = -150;
            }
            if (debouncedDpadLeft.isPressed(gamepad1.dpad_left)) {
                bioBuzzTurretRotator.setAngle(nextAngle);
                currentAngle = nextAngle;
            }
            if (debouncedDpadRight.isPressed(gamepad1.dpad_right)) {
               
            }
            nextAngle = Range.clip(nextAngle, -150, 150);
            
            // limit the currentAngle between 0 and 1

            
            telemetry.addData("gamepad 1 Y = ", "+" + Integer.toString(coarseAngleAdjustment));
            telemetry.addData("gamepad 1 X = ", "+" + Integer.toString(fineAngleAdjustment));
            telemetry.addData("gamepad 1 B = ", "-" + Integer.toString(fineAngleAdjustment));
            telemetry.addData("gamepad 1 A = ", "-" + Integer.toString(coarseAngleAdjustment));
            telemetry.addData("gamepad 1 Dpad up = ", "150");
            telemetry.addData("gamepad 1 Dpad down = ","-150");
            telemetry.addData("gamepad 1 Dpad left = ", "Set motor to next currentAngle");
            telemetry.addLine();
            telemetry.addData("Current Angle = ", currentAngle);
            telemetry.addData("Next Angle = ", nextAngle);
            telemetry.addData(">", "stop to finish");
            telemetry.update();
            idle();
        }
        // Put your cleanup code here - it runs as the application shuts down
        telemetry.addData(">", "Done");
        telemetry.update();

    }
}
