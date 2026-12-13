package org.firstinspires.ftc.teamcode.opmodes.BioBuzzTest;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.Lib.BioBuzzLib.ColorSensorA;
import org.firstinspires.ftc.teamcode.Lib.BioBuzzLib.ColorSensorB;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.Switch;

/**
 * This Opmode is a shell for a linear OpMode. Copy this file and fill in your code as indicated.
 */
@TeleOp(name = "BioBuzz Test Color Sensor", group = "Test")
//@Disabled
public class BioBuzzTestColorSensor extends LinearOpMode {

    // Put your variable declarations here
    ColorSensorA colorSensorRight;
    ColorSensorB colorSensorLeft;
    Switch counterSwitch;
    // DecodeColorSensorLeft colorSensorLeft;
    int ballIndicator = 0;
    //DecodeIntakeMotor decodeIntakeMotor;

    @Override
    public void runOpMode() {


        // Put your initializations here
        colorSensorRight = new ColorSensorA(hardwareMap, telemetry, "colorSensorRight");
        // counterSwitch = new Switch(hardwareMap,"counterSwitch", Switch.SwitchType.NORMALLY_OPEN);
        colorSensorLeft = new ColorSensorB(hardwareMap, telemetry, "colorSensorRight");
        // BiobuzIntakeMotor = new DecodeIntakeMotor(hardwareMap, telemetry);
        // Wait for the start button
        telemetry.addData(">", "Press Start to run");
        telemetry.update();
        waitForStart();
        colorSensorRight.sensor.turnSensorOn();
        colorSensorLeft.sensor.turnSensorOn();
        // decodeIntakeMotor.intake();

        // Put your calls here - they will not run in a loop

        while (opModeIsActive()) {


            colorSensorRight.sensor.updateDataDistanceAndColor();
            colorSensorRight.sensor.displayColorSensorDistance(telemetry);
            colorSensorRight.sensor.displayColorData(telemetry);
            if (colorSensorRight.sensor.getDistance(DistanceUnit.CM) < 4.0 /*|| counterSwitch.isPressed() == true*/)  {
                    ballIndicator ++;
            }
            telemetry.addData("Ball Count: ", ballIndicator);
            telemetry.addData("A Color......", colorSensorRight.sensor.getMostLikelyColor().toString());
            telemetry.addData("","");
            colorSensorLeft.sensor.updateDataDistanceAndColor();
            colorSensorLeft.sensor.displayColorSensorDistance(telemetry);
            colorSensorLeft.sensor.displayColorData(telemetry);
            telemetry.addData("B Color......", colorSensorLeft.sensor.getMostLikelyColor().toString());
            telemetry.addData(">", "Press Stop to end test.");

            telemetry.update();

            idle();
        }

        // Put your cleanup code here - it runs as the application shuts down
        telemetry.addData(">", "Done");
        telemetry.update();

    }
}
