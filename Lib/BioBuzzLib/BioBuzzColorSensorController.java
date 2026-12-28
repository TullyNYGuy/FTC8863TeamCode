package org.firstinspires.ftc.teamcode.Lib.BioBuzzLib;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.Lib.BioBuzzLib.BioBuzzRobot;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.Color;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.Configuration;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogOnChange;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogging;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.FTCRobotSubsystem;

public class BioBuzzColorSensorController implements FTCRobotSubsystem {
    private enum States {
        NO_OBJECT_DETECTED,
        OBJECT_DETECTED,
        OBJECT_PRESENT_LONG_TERM,
        DELAY_BEFORE_RESETTING_OBJECT_DETECTION
    }
    private States currentState = States.NO_OBJECT_DETECTED;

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
        logStateOnChange = new DataLogOnChange(logFile);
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
    private DataLogOnChange logStateOnChange;

    private ColorSensorA intakeColorSensorRight;
    private ColorSensorB intakeColorSensorLeft;

    private ElapsedTime timer;
    private Color pollenColorRight = Color.UNKNOWN;
    private Color pollenColorLeft = Color.UNKNOWN;
    private final String COLOR_SENSOR_RIGHT_NAME = BioBuzzRobot.HardwareName.COLOR_SENSOR_RIGHT.hwName;
    private final String COLOR_SENSOR_LEFT_NAME = BioBuzzRobot.HardwareName.COLOR_SENSOR_LEFT.hwName;
    private final String SUB_SYSTEM_NAME = BioBuzzRobot.HardwareName.COLOR_SENSOR_CONTROLLER.hwName;
    private boolean sensorOn = false;

    public boolean isSensorOn() {
        return sensorOn;
    }

    // the time that an object has to be in the intake in order to be determined to be detected
    // in milliseconds
    private double objectDetectionDelay = 500;
    // the time interval used to recheck if long term pollen is still present
    // in milliseconds
    private double objectRecheckInterval = 500;

    public void setObjectDetectionDelay(double objectDetectionDelay) {
        // the object detection delay has to be positive
        if (objectDetectionDelay < 0) {
            objectDetectionDelay = 0;
        }
        this.objectDetectionDelay = objectDetectionDelay;
    }

    private double detectionStartDelay = 100;

    public void setDetectionStartDelay(double detectionStartDelay) {
        // the object detection start delay has to be positive
        if (detectionStartDelay < 0 ) {
            detectionStartDelay = 0;
        }
        this.detectionStartDelay = detectionStartDelay;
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
        timer = new ElapsedTime();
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

    private void logState() {
        if (loggingOn && logFile != null) {
            logStateOnChange.log(getName() + " state = " + currentState.toString());
        }
    }

    public void displayState(Telemetry telemetry) {
        telemetry.addLine(getName() + " state = " + currentState.toString());
    }

    /**
     * This method gets fresh color data from the color sensor. Communication with the sensor takes
     * time. So only call this once in each update. Don't combine it with getFreshDistanceFromSensor().
     */
    private void getFreshColorFromRightSensor() {
        intakeColorSensorRight.sensor.updateDataColor();
        // using the just updated HSV values, determine the color seen by the pollen
        pollenColorRight = intakeColorSensorRight.sensor.getMostLikelyColor();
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

    public boolean isObjectPresentLongTerm() {
        if (currentState == States.OBJECT_PRESENT_LONG_TERM) {
            return true;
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

    public void resetObjectDetection() {
        // allow a delay while objects clear out of the area of the sensors
        currentState = States.DELAY_BEFORE_RESETTING_OBJECT_DETECTION;
        timer.reset();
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
        logState();
        // State machine that looks for an object that is stationary in front of the sensors rather than attempting to
        // track the number of objects passing by the sensor.
        switch (currentState) {
            case NO_OBJECT_DETECTED:
                if (isPollenPresent()) {
                    // an object was detected, start a timer. The object has to be continuously present until
                    // the timer trips in order to be determined to be present. This will allow balls to
                    // pass by the sensors and only detect a ball that sits in front of the sensor for a long
                    // time.
                    timer.reset();
                    currentState = States.OBJECT_DETECTED;
                }
                break;
            case OBJECT_DETECTED:
                if (!isPollenPresent()) {
                    // If the object disappears before the timer trips, then it was only there
                    // temporarily, i.e. it was just passing by the sensors on its way up the transfer
                    // chute.
                    currentState = States.NO_OBJECT_DETECTED;
                } else {
                    // The object detection delay should be a long time (500ms?). The transfer will continue to run during
                    // this time but I don't think it will do any damage to the transfer.
                    if (timer.milliseconds() > objectDetectionDelay) {
                        // The object has been in front of the sensors for a long time. It must be stopped there.
                        // This should be the 4th ball.
                        currentState = States.OBJECT_PRESENT_LONG_TERM;
                        timer.reset();
                    }
                }
                break;
            case OBJECT_PRESENT_LONG_TERM:
                if (timer.milliseconds()>=objectRecheckInterval) {
                    if (!isPollenPresent()) {
                        // If the object disappears, restart
                        currentState = States.NO_OBJECT_DETECTED;
                    }
                    timer.reset();
                }
                // sit here until there is a reset command is received that tells us to start looking for objects again.
                break;
            case DELAY_BEFORE_RESETTING_OBJECT_DETECTION:
                // A reset command placed us into this state. We are going to delay looking for an object for a bit
                // just to give the balls time to clear out of the transfer while they are being shot.
                if (timer.milliseconds() > detectionStartDelay) {
                    // We have allowed enough time for objects to clear out of the area of the sensors
                    // We can now start looking for objects
                    currentState = States.NO_OBJECT_DETECTED;
                }
                break;
        }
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
