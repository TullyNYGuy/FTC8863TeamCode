package org.firstinspires.ftc.teamcode.opmodes.BioBuzzTest;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.Lib.BioBuzzLib.BioBuzzColorSensorController;
import org.firstinspires.ftc.teamcode.Lib.BioBuzzLib.ColorSensorA;
import org.firstinspires.ftc.teamcode.Lib.BioBuzzLib.ColorSensorB;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.Switch;

/**
 * This Opmode is a shell for a linear OpMode. Copy this file and fill in your code as indicated.
 */
@TeleOp(name = "BioBuzz Test Pollen", group = "Test")
//@Disabled
public class BioBuzzTestPollen extends LinearOpMode {

    // Put your variable declarations here
    BioBuzzColorSensorController pollenSensor;

    @Override
    public void runOpMode() {


        // Put your initializations here
        pollenSensor = new BioBuzzColorSensorController(hardwareMap, telemetry);
        // BiobuzIntakeMotor = new DecodeIntakeMotor(hardwareMap, telemetry);
        // Wait for the start button
        telemetry.addData(">", "Press Start to run");
        telemetry.update();
        waitForStart();
        pollenSensor.colorSensorsOn();

        // Put your calls here - they will not run in a loop

        while (opModeIsActive()) {
            pollenSensor.update();
            telemetry.addData("Pollen Detected: ", pollenSensor.isPollenPresent());
            telemetry.addData("Pollen Detected LT: ", pollenSensor.isObjectPresentLongTerm());
            telemetry.addData("","");
            telemetry.addData(">", "Press Stop to end test.");

            telemetry.update();

            idle();
        }

        // Put your cleanup code here - it runs as the application shuts down
        telemetry.addData(">", "Done");
        telemetry.update();

    }
}
