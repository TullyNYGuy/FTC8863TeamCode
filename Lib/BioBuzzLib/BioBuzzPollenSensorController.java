package org.firstinspires.ftc.teamcode.Lib.BioBuzzLib;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.Configuration;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogOnChange;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogging;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.FTCRobotSubsystem;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.OpenClosedSwitch;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BioBuzzPollenSensorController implements FTCRobotSubsystem {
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
        this.logFile = logFile;
        if(loggingOn) enableDataLogging();
    }

    /**
     * Property that holds whether data is being logged into the log file.
     */
    private boolean loggingOn = false;

    @Override
    public void enableDataLogging() {
        this.loggingOn = true;
        for(SwitchData item: switches.values()) {
            item.setLog(new DataLogOnChange(logFile));
        }
    }

    @Override
    public void disableDataLogging() {
        this.loggingOn = false;
        for(SwitchData item: switches.values()) {
            item.setLog(null);
        }
    }
    private DataLogOnChange logCommandOnchange;
    private DataLogOnChange logStateOnChange;



    private ElapsedTime timer;
    private final String SUB_SYSTEM_NAME = BioBuzzRobot.HardwareName.COLOR_SENSOR_CONTROLLER.hwName;
    private boolean sensorOn = false;

    private class SwitchData {
        private final OpenClosedSwitch sw;
        private DataLogOnChange log;

        public SwitchData(@NotNull String switchName, @NotNull OpenClosedSwitch sw, DataLogOnChange log) {
            this.sw = sw;
            this.log = log;
        }
        private void logComment(@NotNull String comment) {
            if(log != null) {
                log.log(getName() + " [" + sw.getName() + "] " + comment);
            }
        }

        public OpenClosedSwitch getSwitch() {
            return sw;
        }

        public void setLog(DataLogOnChange log) {
            this.log = log;
        }

    }

    private Map<String, SwitchData> switches;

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
    public BioBuzzPollenSensorController(HardwareMap hardwareMap, Telemetry telemetry, List<OpenClosedSwitch> switches) {
        this.switches = new HashMap<String, SwitchData>();
        int i = 0;
        for(OpenClosedSwitch sw: switches) {
            if(sw == null)
                throw new IllegalArgumentException("Received null item in the switches list");
            this.switches.put(sw.getName(), new SwitchData(sw.getName(), sw, null));
            i++;
        }
        // turn on the lights
        turnSwitchesOn();
        timer = new ElapsedTime();
    }

    public BioBuzzPollenSensorController(HardwareMap hardwareMap, Telemetry telemetry, Map<String, OpenClosedSwitch> switches) {
        this.switches = new HashMap<String, SwitchData>();
        for(Map.Entry<String, OpenClosedSwitch> entry: switches.entrySet()) {
            if(entry.getValue() == null)
                throw new IllegalArgumentException("Received null item in the switches map");
            this.switches.put(entry.getKey(), new SwitchData(entry.getKey(), entry.getValue(), null));
        }
        // turn on the lights
        turnSwitchesOn();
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

    private void logState() {
        if (loggingOn && logFile != null) {
            logStateOnChange.log(getName() + " state = " + currentState.toString());
        }
    }

    /**
     * This method gets fresh color data from the switches. Communication with the switches takes
     * time. So only call this once in each update.
     */
    private void getFreshData() {
        for(SwitchData entry: switches.values()) {
            entry.sw.refreshData();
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
            boolean present = true;
            for(SwitchData entry: switches.values()) {
                if(entry.sw.isOpen()) {
                    entry.logComment("Pollen present");
                    present = false;
                } else {
                    entry.logComment("Pollen not present");
                }
            }
            return present;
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
    public void turnSwitchesOn() {
        logCommand("Switches on");
        for(SwitchData entry: switches.values()) {
            entry.sw.turnOn();
        }
        sensorOn = true;
    }

    public void turnSwitchesOff() {
        logCommand("Switches off");
        for(SwitchData entry: switches.values()) {
            entry.sw.turnOff();
        }
        sensorOn = false;
    }

    public void resetObjectDetection() {
        // allow a delay while objects clear out of the area of the sensors
        currentState = States.DELAY_BEFORE_RESETTING_OBJECT_DETECTION;
        timer.reset();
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
