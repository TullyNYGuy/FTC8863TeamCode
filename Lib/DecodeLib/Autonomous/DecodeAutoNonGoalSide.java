package org.firstinspires.ftc.teamcode.Lib.DecodeLib.Autonomous;

import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Lib.DecodeLib.DecodeRobot;
import org.firstinspires.ftc.teamcode.Lib.DecodeLib.DecodeTurntableTrackingController;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.AllianceColorTeamLocation;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.Color;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogOnChange;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogging;

public class DecodeAutoNonGoalSide implements DecodeAutonomousStateMachine {

    //*********************************************************************************************
    //          ENUMERATED TYPES
    //
    // user defined types
    //
    //*********************************************************************************************
    public enum AutoStates {
        WAIT_FOR_START,
        WAIT_FOR_LIMELIGHT_LOCK,
        WAIT_FOR_SHOOTER_SPIN,
        READY_TO_SHOOT,
        WAIT_FOR_SHOOT_TWO_COMPLETE,
        WAIT_FOR_SHOOTER_SPIN_AGAIN,
        WAIT_FOR_SHOOT_ONE_COMPLETE,
        WAIT_FOR_MOVEMENT_COMPLETE,
        WAIT_FOR_ROBOT_FULLY_STOP,
        COMPLETE;
    }

    private AutoStates currentState = AutoStates.WAIT_FOR_START;
    //*********************************************************************************************
    //          PRIVATE DATA FIELDS
    //
    // can be accessed only by this class, or by using the public
    // getter and setter methods
    //*********************************************************************************************

    private DecodeRobot robot;
    private boolean started = false;
    private ElapsedTime timer;
    private DataLogOnChange logStateOnChange;
    private DataLogOnChange logCommentOnChange;

    //*********************************************************************************************
    //          PROPERTIES AND GETTER and SETTER Methods
    //
    // allow access to private data fields for example setMotorPower,
    // getPositionInTermsOfAttachment
    //*********************************************************************************************


    //*********************************************************************************************
    //          PROPERTIES AND GETTER and SETTER Methods For Implementing DecodeAutonomousStateMachine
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
        logStateOnChange = new DataLogOnChange(logFile);
        logCommentOnChange = new DataLogOnChange(logFile);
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

    private String subsystemName = "AutoNonGoalSide";

    //*********************************************************************************************
    //          Constructors
    //
    // the function that builds the class when an object is created
    // from it
    //*********************************************************************************************
    public DecodeAutoNonGoalSide(DecodeRobot robot) {
        this.robot = robot;
        currentState = AutoStates.WAIT_FOR_START;
        timer = new ElapsedTime();
    }

    //*********************************************************************************************
    //          Helper Methods
    //
    // methods that aid or support the major functions in the class
    //*********************************************************************************************

    private void logState() {
        if (loggingOn && logFile != null) {
            logStateOnChange.log(getName() + " state = " + currentState.toString());
        }
    }

    private void logComment(String comment) {
        if (loggingOn && logFile != null) {
            logCommentOnChange.log(getName() + " " + comment);
        }
    }

    //*********************************************************************************************
    //          MAJOR METHODS
    //
    // public methods that give the class its functionality
    //*********************************************************************************************


    //*********************************************************************************************
    //          METHODS needed to implement FTCRobotSubsystem
    //
    // public methods that give the class its functionality
    //*********************************************************************************************

    @Override
    public void start() {
        started = true;
    }

    @Override
    public void createMovements() {

    }

    @Override
    public void update() {
        logState();

        switch (currentState) {
            case WAIT_FOR_START:
                //Check if play button is pressed
                if (started) {
                    robot.ballShooter.shootLong();
                    // might need to send the turntable tracking controller an angle to get it to lock on
                    // The angle will be different for each team color
                    if (AllianceColorTeamLocation.getAllianceColor()== Color.RED) {
                        robot.turntableTrackingController.setMode(DecodeTurntableTrackingController.ControlMode.REQUESTED_ANGLE_CONTROL_WITH_LIMELIGHT);
                        robot.turntableTrackingController.setRequestedTurntableAngle(-22);
                    }
                    else {
                        robot.turntableTrackingController.setMode(DecodeTurntableTrackingController.ControlMode.REQUESTED_ANGLE_CONTROL_WITH_LIMELIGHT);
                        robot.turntableTrackingController.setRequestedTurntableAngle(22);
                    }
                    timer.reset();
                    currentState = AutoStates.WAIT_FOR_LIMELIGHT_LOCK;
                }
                break;
            case WAIT_FOR_LIMELIGHT_LOCK:
                //Wait for the limelight to lock onto the april tag
                // might need to check a timer here to go even if the limelight has not locked
                if (robot.turntableTrackingController.isOnTarget() || timer.milliseconds()>5000) {
                    currentState = AutoStates.WAIT_FOR_SHOOTER_SPIN;
                    timer.reset();
                }
                break;
            case WAIT_FOR_SHOOTER_SPIN:
                //Wait for the shooter wheel to get up to speed
                // might need to add a timer to go even if the wheel is not up to speed
                //If up to speed, shoot two
                if (robot.shooterMotor.isShooterMotorAtCorrectSpeed()|| timer.milliseconds()>3000){
                    logComment("shooter RPM" + robot.shooterMotor.getActualRPM());
                    robot.sorterController.shootTwo();
                    currentState = AutoStates.WAIT_FOR_SHOOT_TWO_COMPLETE;
                    timer.reset();
                }
                break;
            case WAIT_FOR_SHOOT_TWO_COMPLETE:
                //If shoot two is done, wait for the shooter to come up to speed agian
                if (robot.sorterController.isTwoShootComplete()) {
                    currentState = AutoStates.WAIT_FOR_SHOOTER_SPIN_AGAIN;
                    timer.reset();
                }
                if (timer.milliseconds()>5000) {
                    timer.reset();
                    robot.mecanumDrive.rightBack.setPower(-1.0);
                    robot.mecanumDrive.rightFront.setPower(-1.0);
                    robot.mecanumDrive.leftBack.setPower(-1.0);
                    robot.mecanumDrive.leftFront.setPower(-1.0);
                    currentState = AutoStates.WAIT_FOR_MOVEMENT_COMPLETE;
                }

                break;
            case WAIT_FOR_SHOOTER_SPIN_AGAIN:
                //If shooters up to speed, shoot one
                if (robot.shooterMotor.isShooterMotorAtCorrectSpeed() || timer.milliseconds()>1000) {
                    logComment("shooter RPM" + robot.shooterMotor.getActualRPM());
                    robot.sorterController.shootOne();
                    currentState = AutoStates.WAIT_FOR_SHOOT_ONE_COMPLETE;
                }
                break;
            case WAIT_FOR_SHOOT_ONE_COMPLETE:
                //If done, turn motors on and start timer
                if (robot.sorterController.isOneShootComplete()) {
                    currentState = AutoStates.WAIT_FOR_MOVEMENT_COMPLETE;
                    timer.reset();
                    robot.mecanumDrive.rightBack.setPower(-1.0);
                    robot.mecanumDrive.rightFront.setPower(-1.0);
                    robot.mecanumDrive.leftBack.setPower(-1.0);
                    robot.mecanumDrive.leftFront.setPower(-1.0);
                }
                break;
            case WAIT_FOR_MOVEMENT_COMPLETE:
                //If done, stop the motors and do NOTHING
                if (timer.milliseconds() > 500) {
                    robot.mecanumDrive.rightBack.setPower(0);
                    robot.mecanumDrive.rightFront.setPower(0);
                    robot.mecanumDrive.leftBack.setPower(0);
                    robot.mecanumDrive.leftFront.setPower(0);
                    currentState = AutoStates.WAIT_FOR_ROBOT_FULLY_STOP;
                    timer.reset();
                }
                break;
            case WAIT_FOR_ROBOT_FULLY_STOP:
                //When the robot stops fully
                if (timer.milliseconds() > 500) {
                    currentState = AutoStates.COMPLETE;
                }
                break;
            case COMPLETE:
                break;
        }
    }

    @Override
    public boolean isComplete() {
        if (currentState == AutoStates.COMPLETE) {
            return true;
        }
        else {
            return false;
        }
    }

    @Override
    public String getCurrentState() {
        return currentState.toString();
    }

    @Override
    public String getName() {
        return subsystemName;
    }

//    @Override
//    public boolean isInitComplete() {
//        return true;
//    }
//
//    @Override
//    public void shutdown() {
//    }
//
//    @Override
//    public boolean init(Configuration config) {
//        return true;
//    }
}
