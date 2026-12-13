package org.firstinspires.ftc.teamcode.Lib.BioBuzzLib;


import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.Configuration;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogOnChange;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogging;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.FTCRobotSubsystem;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.Servo8863New;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.ServoPosition;

import java.util.concurrent.TimeUnit;

@Config
public class BioBuzzPollenShooterServo implements FTCRobotSubsystem {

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
    private Servo8863New shooterServo;

    private DataLogging logFile;

    private boolean loggingOn = false;

    private DataLogOnChange logCommandOnchange;
    private DataLogOnChange logCommentOnChange;

    private boolean initComplete = false;


    private double blockPosition = 0.00;
    private double unblockPosition = 0.50;

    //New index position (hood down)  = .06
    //Max position (hood up)  = .35

    private double shutdownPosition = blockPosition;

    private final String SUB_SYSTEM_NAME = BioBuzzRobot.HardwareName.POLLEN_SHOOTER_SERVO.hwName;

    //*********************************************************************************************
    //          GETTER and SETTER Methods
    //
    // allow access to private data fields for example setMotorPower,
    // getPositionInTermsOfAttachment
    //*********************************************************************************************


    //*********************************************************************************************
    //          Constructors
    //
    // the function that builds the class when an object is created
    // from it
    //*********************************************************************************************

    public BioBuzzPollenShooterServo(HardwareMap hardwareMap, Telemetry telemetry) {
        shooterServo = new Servo8863New(SUB_SYSTEM_NAME, hardwareMap, telemetry);

        shooterServo.addPosition("initPosition", initPosition, 250, TimeUnit.MILLISECONDS);
        shooterServo.addPosition("shortPosition", shortPosition, 250, TimeUnit.MILLISECONDS);
        shooterServo.addPosition("mediumPosition", mediumPosition, 250, TimeUnit.MILLISECONDS);
        shooterServo.addPosition("longPosition", longPosition, 250, TimeUnit.MILLISECONDS);
        shooterServo.addPosition("shutdownPosition", shutdownPosition, 250, TimeUnit.MILLISECONDS);
        // old lift was forward direction
        shooterServo.setDirection(Servo.Direction.FORWARD);
    }
    //*********************************************************************************************
    //          Helper Methods
    //
    // methods that aid or support the major functions in the class
    //*********************************************************************************************


    //*********************************************************************************************
    //          MAJOR METHODS
    //
    // public methods that give the class its functionality
    //*********************************************************************************************

    //*********************************************************************************************
    //          Commands
    //*********************************************************************************************

    public void initPosition() {
        shooterServo.setPosition("initPosition");
        logCommand("Init position");
    }

    public void shortPosition() {
        shooterServo.setPosition("shortPosition");
        logCommand("short Position");
    }

    public void mediumPosition() {
        shooterServo.setPosition("mediumPosition");
        logCommand("medium Position");
    }

    public void longPosition() {
        shooterServo.setPosition("longPosition");
        logCommand("long Position");
    }

    @Override
    public void shutdown() {
        initPosition();
        logCommand("shutdown");
    }


    public void bumpUpBig() {
        shooterServo.bump(0.1);
    }

    public void bumpDownBig() {
        shooterServo.bump(-0.1);
    }

    public void bumpUpSmall() {
        shooterServo.bump(0.01);
    }

    public void bumpDownSmall() {
        shooterServo.bump(-0.01);
    }

    //*********************************************************************************************
    //          Feedback
    //*********************************************************************************************
    public boolean isPositionReached() {
        boolean result = shooterServo.isPositionReached();
        logComment("pollen hood servo position reached = " + Boolean.toString(result));
        return result;
    }

    //*********************************************************************************************
    //          Wrappers
    //*********************************************************************************************

    public double getCurrentPosition() {
        return shooterServo.getCurrentPosition();
    }

    public ServoPosition getServoPosition(String positionName) {
        return shooterServo.getServoPosition(positionName);
    }

    public void changeServoPosition(String positionName, double position) {
        shooterServo.changePosition(positionName, position);
    }

    public void testPositionUsingJoystick(LinearOpMode opmode) {
        shooterServo.testPositionsUsingJoystick(opmode);
    }

    public void setupServoPositionsUsingGamepad(LinearOpMode opmode) {
        shooterServo.setupServoPositionsUsingGamepad(opmode);
    }

    //*********************************************************************************************
    //          Housekeeping stuff
    //*********************************************************************************************
    @Override
    public String getName() {
        return SUB_SYSTEM_NAME;
    }

    /**
     * Since the bucket arm servo will probably not be a robot subsystem directly, this should not
     * get called. The intake arm / bucket arm / extension arm controller will contain this subsystem.
     *
     * @param config
     * @return
     */
    @Override
    public boolean init(Configuration config) {
        initPosition();
        return true;
    }

    /**
     * Since the bucket arm servo will probably not be a robot subsystem directly, this should not
     * get called. The intake arm / bucket arm / extension arm controller will contain this subsystem.
     */
    @Override
    public boolean isInitComplete() {
        return true;
    }

    @Override
    public void setDataLog(DataLogging logFile) {
        logCommandOnchange = new DataLogOnChange(logFile);
        logCommentOnChange = new DataLogOnChange(logFile);
        this.logFile = logFile;
    }

    @Override
    public void enableDataLogging() {
        this.loggingOn = true;
    }

    @Override
    public void disableDataLogging() {
        this.loggingOn = false;
    }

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

    @Override
    public void timedUpdate(double timerValueMsec) {

    }

    /**
     * This method does not need to be called since isPositionReached() is typically called directly.
     */
    public void update() {
    }
}
