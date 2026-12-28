package org.firstinspires.ftc.teamcode.Lib.BioBuzzLib;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.Configuration;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogOnChange;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogging;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.FTCRobotSubsystem;

public class BioBuzzTurretRotator implements FTCRobotSubsystem {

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
    private DataLogOnChange logCommandOnchange;
    private DataLogOnChange logCommentOnChange;

    private BioBuzzPollenTurretServoA servoA;
    private BioBuzzPollenTurretServoB servoB;
    private double minTurretAngle = -102.9; //degrees
    private double maxTurretAngle = 126.7; //degrees
    public double servoPosition = 0;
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

    private String subsystemName = BioBuzzRobot.HardwareName.POLLEN_TURRET_ROTATOR.hwName;

    //*********************************************************************************************
    //          Constructors
    //
    // the function that builds the class when an object is created
    // from it
    //*********************************************************************************************
    public BioBuzzTurretRotator (HardwareMap hardwareMap, Telemetry telemetry){
        servoA = new BioBuzzPollenTurretServoA(hardwareMap, telemetry);
        servoB = new BioBuzzPollenTurretServoB(hardwareMap, telemetry);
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

    private void logComment(String comment) {
        if (loggingOn && logFile != null) {
            logCommentOnChange.log(getName() + " " + comment);
        }
    }

    public void displayState(Telemetry telemetry) {
        //telemetry.addData("State = ", armIntakeState.toString());
    }

    //*********************************************************************************************
    //          MAJOR METHODS
    //
    // public methods that give the class its functionality
    //*********************************************************************************************
    public void setAngle(double angle){
        servoPosition = (angle-minTurretAngle)/(maxTurretAngle-minTurretAngle);
        servoA.setPosition(servoPosition);
        servoB.setPosition(servoPosition);
    }

    public void rotateLeft(){
        servoA.leftPosition();
        servoB.leftPosition();
    }

    public void rotateRight(){
        servoA.rightPosition();
        servoB.rightPosition();
    }
    public boolean isAngleReached(){
        return (servoA.isPositionReached() && servoB.isPositionReached());
    }
    //*********************************************************************************************
    //          METHODS needed to implement FTCRobotSubsystem
    //
    // public methods that give the class its functionality
    //*********************************************************************************************
    @Override
    /**
     * This method does not need to be called since isPositionReached() is typically called directly.
     */
    public void update() {
    }

    @Override
    public String getName() {
        return subsystemName;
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
        setAngle(0);
        return true;
    }
}
