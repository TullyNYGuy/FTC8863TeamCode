package org.firstinspires.ftc.teamcode.opmodes.BioBuzzTest;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.sun.tools.javac.util.List;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.Lib.BioBuzzLib.BioBuzzPollenSensorController;
import org.firstinspires.ftc.teamcode.Lib.BioBuzzLib.BioBuzzRobot;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.ColorDistanceSwitch;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.OpenClosedSwitch;

/**
 * This Opmode is a shell for a linear OpMode. Copy this file and fill in your code as indicated.
 */
@TeleOp(name = "BioBuzz Test Pollen", group = "Test")
//@Disabled
public class BioBuzzTestPollen extends LinearOpMode {

    // Put your variable declarations here
    BioBuzzPollenSensorController pollenSensor;

    @Override
    public void runOpMode() {


        // Put your initializations here
        List<OpenClosedSwitch> colorSensors = List.of(
                new ColorDistanceSwitch(hardwareMap, telemetry, BioBuzzRobot.HardwareName.COLOR_SENSOR_LEFT.hwName, 2.8, DistanceUnit.CM),
                new ColorDistanceSwitch(hardwareMap, telemetry, BioBuzzRobot.HardwareName.COLOR_SENSOR_RIGHT.hwName, 2.8, DistanceUnit.CM)
        );
        pollenSensor = new BioBuzzPollenSensorController(hardwareMap, telemetry, colorSensors);
        // BiobuzIntakeMotor = new DecodeIntakeMotor(hardwareMap, telemetry);
        // Wait for the start button
        telemetry.addData(">", "Press Start to run");
        telemetry.update();
        waitForStart();
        pollenSensor.turnSwitchesOn();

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
