package org.firstinspires.ftc.teamcode.Lib.BioBuzzLib;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.Configuration;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogOnChange;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogging;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.FTCRobotSubsystem;

public class BioBuzzDeliveryController implements FTCRobotSubsystem {

    //*********************************************************************************************
    //          ENUMERATED TYPES
    //
    // user defined types
    //
    //*********************************************************************************************

    private enum States {

        // Shooter specific states
        NOT_SHOOTING,
        PREPARING_TO_SHOOT,
        WAITING_FOR_SHOT_TO_COMPLETE,

        SHOOTING_ALL
    }
    //*********************************************************************************************
    //          PRIVATE DATA FIELDS
    //
    // can be accessed only by this class, or by using the public
    // getter and setter methods
    //*********************************************************************************************

    private States currentState = States.NOT_SHOOTING;
    private BioBuzzPollenShooterController pollenShooterController;
    private BioBuzzTransferIntakeController transferIntakeController;

    private final String SUB_SYSTEM_NAME = BioBuzzRobot.HardwareName.DELIVERY_CONTROLLER.hwName;
    /**
     * Property that holds a log file
     */
    private DataLogging logFile;

    public void setDataLog(DataLogging logFile) {
        logCommandOnchange = new DataLogOnChange(logFile);
        logStateOnChange = new DataLogOnChange(logFile);
        this.logFile = logFile;
    }

    /**
     * Property that holds whether data is being logged into the log file.
     */
    private boolean loggingOn = false;

    public void enableDataLogging() {
        this.loggingOn = true;
    }

    public void disableDataLogging() {
        this.loggingOn = false;
    }

    @Override
    public void timedUpdate(double timerValueMsec) {

    }
    private DataLogOnChange logCommandOnchange;
    private DataLogOnChange logStateOnChange;

    //*********************************************************************************************
    //          COMMANDS
    //
    // can be accessed only
    // by this class
    //*********************************************************************************************
    public void update() {
        logState();
        switch (currentState) {
            case NOT_SHOOTING:
                break;
            case PREPARING_TO_SHOOT:
                if (pollenShooterController.isReadyToShoot()) {
                    pollenShooterController.unblockServo();
                    //todo the controller will log this in its command. No need for it here.
                    logCommand("start shooting");
                    transferIntakeController.transferToShooter();
                    //todo the controller will log this in its command. No need for it here.
                    logCommand("start transfer to shooter");
                    currentState = States.WAITING_FOR_SHOT_TO_COMPLETE;
                }
                break;
            case WAITING_FOR_SHOT_TO_COMPLETE:
                // if shot is complete
                // any actions that need to be done after shots are complete
                if (transferIntakeController.isShotTransferComplete() == true) {
                    pollenShooterController.blockServo();
                    currentState = States.NOT_SHOOTING;
                }
                break;

        }
    }

    public void shootShort() {
        pollenShooterController.prepareShortShot();
        currentState = States.PREPARING_TO_SHOOT;
        logCommand("prepare to shoot short");
    }

    public void shootMedium() {
        pollenShooterController.prepareMediumShot();
        currentState = States.PREPARING_TO_SHOOT;
        logCommand("prepare to shoot medium");
    }

    public void shootLong() {
        pollenShooterController.prepareLongShot();
        currentState = States.PREPARING_TO_SHOOT;
        logCommand("prepare to shoot long");
    }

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

    //*********************************************************************************************
    //          Constructors
    //
    // the function that builds the class when an object is created
    // from it
    //*********************************************************************************************
    public BioBuzzDeliveryController(Telemetry telemetry,
                                     BioBuzzPollenShooterController pollenShooterController,
                                     BioBuzzTransferIntakeController transferIntakeController) {
        this.pollenShooterController = pollenShooterController;
        this.transferIntakeController = transferIntakeController;
        //todo remove this. setDataLog() already handles this
        if (logFile != null) {
            logCommandOnchange = new DataLogOnChange(logFile);
            logStateOnChange = new DataLogOnChange(logFile);
        }
    }


    //*********************************************************************************************
    //          Helper Methods
    //
    // methods that aid or support the major functions in the class
    //*********************************************************************************************

    @Override
    public String getName() {
        return SUB_SYSTEM_NAME;
    }

    @Override
    public boolean isInitComplete() {
        return true;
    }

    @Override
    public boolean init(Configuration config) {
        return true;
    }

    @Override
    public void shutdown() {
    }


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

    public void displayState(Telemetry telemetry) {
        telemetry.addLine(getName() + " state = " + currentState.toString());
    }

    //*********************************************************************************************
    //          MAJOR METHODS
    //
    // public methods that give the class its functionality
    //*********************************************************************************************
    //*********************************************************************************************
    //          Public status
    //*********************************************************************************************

    //*********************************************************************************************
    //          METHODS needed to implement FTCRobotSubsystem
    //
    // public methods that give the class its functionality
    //*********************************************************************************************

}


