package org.firstinspires.ftc.teamcode.Lib.BioBuzzLib;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.Lib.BioBuzzLib.BioBuzzRobot;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.Color;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.Configuration;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogOnChange;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogging;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.FTCRobotSubsystem;
//import org.firstinspires.ftc.teamcode.Lib.IntoTheDeepLib.ITDColorSensorA;
////import org.firstinspires.ftc.teamcode.Lib.IntoTheDeepLib.ITDColorSensorB;

public class BioBuzzColorSensorController implements FTCRobotSubsystem {

    //*********************************************************************************************
    //          ENUMERATED TYPES
    //
    // user defined types
    //
    //*********************************************************************************************

    //*********************************************************************************************
    //          PRIVATE DATA FIELDS
    //
    // can be accessed only by this class, or by using the public
    // getter and setter methods
    //*********************************************************************************************

    //*********************************************************************************************
    //          PROPERTIES AND GETTER and SETTER Methods
    //
    // allow access to private data fields for example setMotorPower,
    // getPositionInTermsOfAttachment
    //*********************************************************************************************

    //*********************************************************************************************
    //          PROPERTIES AND GETTER and SETTER Methods For Implementing FTCRobotSubsystem
    //
    // allow access to private data fields for example setMotorPower,
    // getPositionInTermsOfAttachment
    //*********************************************************************************************

    /**
     * Property that holds a log file
     */
    private DataLogging logFile;

    @Override
    public void setDataLog(DataLogging logFile) {
        logCommandOnchange = new DataLogOnChange(logFile);
        logCommentOnChangeRightSensor = new DataLogOnChange(logFile);
        logCommentOnChangeLeftSensor = new DataLogOnChange(logFile);
        this.logFile = logFile;
    }

    /**
     * Property that holds whether data is being logged into the log file.
     */
    private boolean loggingOn = false;

    @Override
    public void enableDataLogging() {
        this.loggingOn = true;
    }

    @Override
    public void disableDataLogging() {
        this.loggingOn = false;
    }
    private DataLogOnChange logCommandOnchange;
    private DataLogOnChange logCommentOnChangeRightSensor;
    private DataLogOnChange logCommentOnChangeLeftSensor;

    private ColorSensorA intakeColorSensorRight;
    private ColorSensorB intakeColorSensorLeft;
    private Color pollenColorRight = Color.UNKNOWN;
    private Color pollenColorLeft = Color.UNKNOWN;
    private final String COLOR_SENSOR_RIGHT_NAME = BioBuzzRobot.HardwareName.COLOR_SENSOR_RIGHT.hwName;
    private final String COLOR_SENSOR_LEFT_NAME = BioBuzzRobot.HardwareName.COLOR_SENSOR_LEFT.hwName;
    private final String SUB_SYSTEM_NAME = BioBuzzRobot.HardwareName.COLOR_SENSOR_CONTROLLER.hwName;
    private boolean sensorOn = false;

    public boolean isSensorOn() {
        return sensorOn;
    }

    //*********************************************************************************************
    //          Constructors
    //
    // the function that builds the class when an object is created
    // from it
    //*********************************************************************************************
    public BioBuzzColorSensorController(HardwareMap hardwareMap, Telemetry telemetry) {
        intakeColorSensorRight = new ColorSensorA(hardwareMap, telemetry, COLOR_SENSOR_RIGHT_NAME);
        intakeColorSensorLeft = new ColorSensorB(hardwareMap, telemetry, COLOR_SENSOR_LEFT_NAME);
        // turn on the lights
        colorSensorsOn();
    }

    //*********************************************************************************************
    //          Helper Methods
    //
    // methods that aid or support the major functions in the class
    //*********************************************************************************************

    private void logCommand(String command) {
        if (loggingOn && logFile != null) {
            logCommandOnchange.log(getName() + " command = " + command);
        }
    }

    private void logCommentRightSensor(String comment) {
        if (loggingOn && logFile != null) {
            logCommentOnChangeRightSensor.log(getName() + " " + comment);
        }
    }

    private void logCommentLeftSensor(String comment) {
        if (loggingOn && logFile != null) {
            logCommentOnChangeLeftSensor.log(getName() + " " + comment);
        }
    }

    /**
     * This method gets fresh color data from the color sensor. Communication with the sensor takes
     * time. So only call this once in each update. Don't combine it with getFreshDistanceFromSensor().
     */
    private void getFreshColorFromRightSensor() {
        intakeColorSensorRight.sensor.updateDataColor();
        // using the just updated HSV values, determine the color seen by the pollen
        pollenColorRight = intakeColorSensorRight.sensor.getMostLikelyColor();
        ;
        // logComment2("Front Sample color = " + pollenColorRight.toString());
    }

    private void getFreshDistanceFromRightSensor() {
        intakeColorSensorRight.sensor.updateDataDistance();
    }

    private void getFreshDistanceAndColorFromRightSensor() {
        intakeColorSensorRight.sensor.updateDataDistanceAndColor();
    }

    private void getFreshColorFromLeftSensor() {
        intakeColorSensorLeft.sensor.updateDataColor();
        // using the just updated HSV values, determine the color seen by the pollen
        pollenColorLeft = intakeColorSensorLeft.sensor.getMostLikelyColor();
        // logComment2("Front Sample color = " + pollenColorRight.toString());
    }

    private void getFreshDistanceFromLeftSensor() {
        intakeColorSensorLeft.sensor.updateDataDistance();
    }

    private void getFreshDistanceAndColorFromLeftSensor() {
        intakeColorSensorLeft.sensor.updateDataDistanceAndColor();
    }

    private boolean isPollenPresentInLeftSensor() {
        if (intakeColorSensorLeft.sensor.getDistance(DistanceUnit.CM) < 2.8) {
            logCommentLeftSensor("Pollen present for left sensor");
            return true;
        } else {
            logCommentLeftSensor("Pollen not present for left sensor");
            return false;
        }
    }

    private boolean isPollenPresentInRightSensor() {
        if (intakeColorSensorRight.sensor.getDistance(DistanceUnit.CM) < 2.8) {
            logCommentRightSensor("Pollen present for right sensor");
            return true;
        } else {
            logCommentRightSensor("Pollen not present for right sensor");
            return false;
        }
    }

    //*********************************************************************************************
    //          MAJOR METHODS
    //
    // public methods that give the class its functionality
    //*********************************************************************************************
    public boolean isPollenPresent() {
        if (sensorOn) {
            getFreshData();
            if (isPollenPresentInRightSensor() || isPollenPresentInLeftSensor()) {
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public void colorSensorsOn() {
        logCommand("Color sensors on");
        intakeColorSensorRight.sensor.turnSensorOn();
        intakeColorSensorLeft.sensor.turnSensorOn();
        sensorOn = true;
    }

    public void colorSensorsOff() {
        logCommand("Color sensors off");
        intakeColorSensorRight.sensor.turnSensorOff();
        intakeColorSensorLeft.sensor.turnSensorOff();
        sensorOn = false;
    }

    private void getFreshData() {
        getFreshDistanceFromLeftSensor();
        getFreshDistanceFromRightSensor();
    }

    //*********************************************************************************************
    //          METHODS needed to implement FTCRobotSubsystem
    //
    // public methods that give the class its functionality
    //*********************************************************************************************
    @Override
    public void update() {
    }

    @Override
    public String getName() {
        return SUB_SYSTEM_NAME;
    }

    @Override
    public boolean isInitComplete() {
        return true;
    }

    @Override
    public void shutdown() {
    }

    @Override
    public void timedUpdate(double timerValueMsec) {
    }

    @Override
    public boolean init(Configuration config) {
        return true;
    }
}
