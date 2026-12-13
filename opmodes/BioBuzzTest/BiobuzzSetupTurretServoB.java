package org.firstinspires.ftc.teamcode.opmodes.BioBuzzTest;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Lib.BioBuzzLib.BioBuzzPollenShooterServo;
import org.firstinspires.ftc.teamcode.Lib.BioBuzzLib.BioBuzzPollenTurretServoB;

/**
 * This Opmode is a shell for a linear OpMode. Copy this file and fill in your code as indicated.
 */
@TeleOp(name = "Biobuzz Setup Gate Servo B", group = "Setup")
//@Disabled
public class BiobuzzSetupTurretServoB extends LinearOpMode {

    // Put your variable declarations here
    public BioBuzzPollenTurretServoB gateServo;

    @Override
    public void runOpMode() {


        // Put your initializations here
        gateServo = new BioBuzzPollenTurretServoB(hardwareMap, telemetry);

        // Wait for the start button
        telemetry.addData(">", "Press Start to run");
        telemetry.update();
        waitForStart();

        // Put your calls here - they will not run in a loop
        gateServo.setupServoPositionsUsingGamepad(this);


        // Put your cleanup code here - it runs as the application shuts down
        telemetry.addData(">", "Done");
        telemetry.update();

    }
}
