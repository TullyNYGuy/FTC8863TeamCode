package org.firstinspires.ftc.teamcode.Lib.BioBuzzLib;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.Configuration;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogOnChange;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogging;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.FTCRobotSubsystem;

public class BioBuzzPollenShooterController implements FTCRobotSubsystem {

    //*********************************************************************************************
    //          ENUMERATED TYPES
    //
    // user defined types
    //
    //*********************************************************************************************
    public enum HoodPositions {
        SHORT,
        MEDIUM,
        LONG
    }
    private HoodPositions hoodPosition = HoodPositions.SHORT;

    public enum ShooterControlMode {
        MANUAL,
        AUTOMATIC;
    }
    private ShooterControlMode controlMode = ShooterControlMode.MANUAL;
    public ShooterControlMode getControlMode() {
        return controlMode;
    }

    public void setControlMode(ShooterControlMode controlMode) {
        this.controlMode = controlMode;
    }
    //*********************************************************************************************
    //          PRIVATE DATA FIELDS
    //
    // can be accessed only by this class, or by using the public
    // getter and setter methods
    //*********************************************************************************************

    private BioBuzzPollenShooterMotor shooterMotor;
    private final String SHOOTER_MOTOR_NAME = BioBuzzRobot.HardwareName.POLLEN_SHOOTER_MOTOR.hwName;
    private BioBuzzPollenHoodServo hoodServo;
    private BioBuzzPollenGateServo shooterServo;

    //todo need to remove the transfer intake controller from this class. The delivery controller should coordinate between this class and the transfer intake controller
    private BioBuzzTransferIntakeController transfer;
    private DataLogOnChange logCommandOnchange;
    private DataLogOnChange logStateOnChange;

    //*********************************************************************************************
    //          PROPERTIES AND GETTER and SETTER Methods
    //
    // allow access to private data fields for example setMotorPower,
    // getPositionInTermsOfAttachment
    //*********************************************************************************************
    private int requestedRPM = 0;

    public int getRequestedRPM() {
        return requestedRPM;
    }

    public void setRequestedRPM(int aRequestedRPM) {
        this.requestedRPM = aRequestedRPM;
        shooterMotor.setRPM(this.requestedRPM);
    }

    public HoodPositions getHoodPosition() {
        return hoodPosition;
    }

    double robotRangeToTarget;

    public double getRobotRangeToTarget() {
        return robotRangeToTarget;
    }
    Pose2D robotPose;
   // BioBuzzPinpointDrive pinpointDrive;
    BioBuzzTarget goal;

    public void setGoal(BioBuzzTarget goal) {
        this.goal = goal;
    }

    /**
     * Property that holds a log file
     */
    private DataLogging logFile;

    @Override
    public void setDataLog(DataLogging logFile) {
        this.logFile = logFile;
        // setup logging for the objects that make up this subsystem
        hoodServo.setDataLog(logFile);
        shooterMotor.setDataLog(logFile);
        shooterServo.setDataLog(logFile);
        logCommandOnchange = new DataLogOnChange(logFile);
        logStateOnChange = new DataLogOnChange(logFile);
    }

    /**
     * Property that holds whether data is being logged into the log file.
     */
    private boolean loggingOn = false;

    @Override
    public void enableDataLogging() {
        this.loggingOn = true;
        hoodServo.enableDataLogging();
        shooterMotor.enableDataLogging();
        shooterServo.enableDataLogging();
    }

    @Override
    public void disableDataLogging() {
        this.loggingOn = false;
        hoodServo.disableDataLogging();
        shooterMotor.disableDataLogging();
        shooterServo.disableDataLogging();
    }

    private final String SUB_SYSTEM_NAME = BioBuzzRobot.HardwareName.POLLEN_SHOOTER.hwName;
    //*********************************************************************************************
    //          Constructors
    //
    // the function that builds the class when an object is created
    // from it
    //*********************************************************************************************

    /**
     * @param hardwareMap      Hardware map from the FTC robot
     * @param telemetry        The telemetry from the FTC robot
     */
    public BioBuzzPollenShooterController(HardwareMap hardwareMap, Telemetry telemetry, BioBuzzTransferIntakeController transfer)
    {
        shooterMotor = new BioBuzzPollenShooterMotor(hardwareMap, telemetry);
        hoodServo = new BioBuzzPollenHoodServo(hardwareMap, telemetry);
        shooterServo = new BioBuzzPollenGateServo(hardwareMap, telemetry);
        //todo need to remove the transfer intake controller from this class. The delivery controller should coordinate between this class and the transfer intake controller
        this.transfer = transfer;
//        this.pinpointDrive = pinpointDrive;
    }
    //*********************************************************************************************
    //          Helper Methods
    //
    // methods that aid or support the major functions in the class
    //*********************************************************************************************

    private void calculateRPMAndHoodServoPosition() {
        // set the rpm of the shooter motor and the servo hood position based on the distance to the goal,
        // as measured from the intake of the robot
//        robotRangeToTarget = goal.getShooterRangeToTarget(robotPose, DistanceUnit.INCH);
//        if (robotRangeToTarget >= 128) {
//            hoodPosition = HoodPositions.LONG;
//            requestedRPM = 5100;
//        } else if (robotRangeToTarget >= 122) {
//            hoodPosition = HoodPositions.LONG;
//            requestedRPM = 4950;
//        } else if (robotRangeToTarget >= 96) {
//            hoodPosition = HoodPositions.MEDIUM;
//            requestedRPM = 4100;
//        } else if (robotRangeToTarget >= 90) {
//            hoodPosition = HoodPositions.MEDIUM;
//            requestedRPM = 4100;
//        } else if (robotRangeToTarget >= 84) {
//            hoodPosition = HoodPositions.MEDIUM;
//            requestedRPM = 4100;
//        } else if (robotRangeToTarget >= 78) {
//            hoodPosition = HoodPositions.LONG;
//            requestedRPM = 4100;
//        } else if (robotRangeToTarget >= 72) {
//            hoodPosition = HoodPositions.LONG;
//            requestedRPM = 4100;
//        } else if (robotRangeToTarget >= 66) {
//            hoodPosition = HoodPositions.LONG;
//            requestedRPM = 4100;
//        } else if (robotRangeToTarget >= 60) {
//            hoodPosition = HoodPositions.LONG;
//            requestedRPM = 4100;
//        } else if (robotRangeToTarget >= 54) {
//            hoodPosition = HoodPositions.LONG;
//            requestedRPM = 4100;
//        } else if (robotRangeToTarget >= 48) {
//            hoodPosition = HoodPositions.LONG;
//            requestedRPM = 4100;
//        } else if (robotRangeToTarget >= 42) {
//            hoodPosition = HoodPositions.LONG;
//            requestedRPM = 4100;
//        } else if (robotRangeToTarget >= 36) {
//            hoodPosition = HoodPositions.LONG;
//            requestedRPM = 4100;
//        } else if (robotRangeToTarget >= 30) {
//            hoodPosition = HoodPositions.LONG;
//            requestedRPM = 4100;
//        } else if (robotRangeToTarget >= 24) {
//            hoodPosition = HoodPositions.LONG;
//            requestedRPM = 4100;
//        } else {
//            hoodPosition = HoodPositions.LONG;
//            requestedRPM = 4100;
//        }
    }

    //*********************************************************************************************
    //          MAJOR METHODS
    //
    // public methods that give the class its functionality
    //*********************************************************************************************

    public void prepareLongShot() {
        if (controlMode == ShooterControlMode.MANUAL) {
            shooterMotor.runAtRPMForLongShot();
            setHoodPosition(HoodPositions.LONG);
            //todo log the command
        }
    }

    public void prepareMediumShot() {
        if (controlMode == ShooterControlMode.MANUAL) {
            shooterMotor.runAtRPMForMediumShot();
            setHoodPosition(HoodPositions.MEDIUM);
            //todo log the command
        }
    }
    public void prepareShortShot() {
        if (controlMode == ShooterControlMode.MANUAL) {
            shooterMotor.runAtRPMForShortShot();
            setHoodPosition(HoodPositions.SHORT);
            //todo log the command
        }
    }

    public void startShooting() {
        shooterServo.unblockPosition();
        //todo need to remove the transfer intake controller from this class. The delivery controller should coordinate between this class and the transfer intake controller
        if(transfer != null)
            transfer.transferToShooter();
    }
    public void courseRPMIncrease() {
        requestedRPM = requestedRPM + 500;
        setRequestedRPM(requestedRPM);
    }
    public void fineRPMIncrease() {
        requestedRPM = requestedRPM + 100;
        setRequestedRPM(requestedRPM);
    }
    public void courseRPMDecrease() {
        requestedRPM = requestedRPM - 500;
        setRequestedRPM(requestedRPM);
    }
    public void fineRPMDecrease() {
        requestedRPM = requestedRPM - 100;
        setRequestedRPM(requestedRPM);
    }

    public void calculatedShot() {
        calculateRPMAndHoodServoPosition();
        setHoodPosition(hoodPosition);
        shooterMotor.setRPM(requestedRPM);
    }

    public void setRPM(int rpm) {

    }
    /**
     * Set the rpm to 0, but does not change the hood position
     */
    public void shooterMotorOff() {
        setRequestedRPM(0);
        //todo log the command
    }

    public void setHoodPosition(HoodPositions hoodPosition) {
        this.hoodPosition = hoodPosition;
        if (hoodPosition == HoodPositions.SHORT) {
            hoodServo.shortPosition();
        }
        if (hoodPosition == HoodPositions.MEDIUM) {
            hoodServo.mediumPosition();
        }
        if (hoodPosition == HoodPositions.LONG) {
            hoodServo.longPosition();
        }
        //todo log the command
    }

    public double getActualRPM() {
        return shooterMotor.getActualRPM();
    }

    public void displayActualRPM(Telemetry telemetry) {
        telemetry.addData("Shooter actual RPM ", shooterMotor.getActualRPM());
    }

    public void displayHoodPosition(Telemetry telemetry) {
        telemetry.addData("Hood Position ", hoodPosition.toString() );
    }

    public void setMode(DcMotor.RunMode mode) {
        shooterMotor.setMode(mode);
    }

    public void setPower(double power) {
        shooterMotor.setPower(power);
    }

    //checks to see if RPM and hood position is reached
    public boolean isReadyToShoot() {
        return hoodServo.isPositionReached() && shooterMotor.isShooterMotorAtCorrectSpeed();
    }

    /**
     * Stops the gearbox, sets the servo hood to init position
     */
    public void stop() {
        // interrupt sets the motors to coast to a stop, not stop suddenly
        shooterMotor.stop();
        hoodServo.initPosition();
        //todo gate servo needs to be set too
    }

    public int getShooterMotorEncoderCount() {
        return shooterMotor.getCurrentPosition();
    }

    @Override
    public void update() {
        logState();
        shooterMotor.update();
        switch (controlMode) {
            case MANUAL:
                // the driver sets the hood position and rpm manually using button on the gamepad
                break;
            case AUTOMATIC:
                calculateRPMAndHoodServoPosition();
                setHoodPosition(hoodPosition);
                //setRPM(requestedRPM);
                break;
        }
        // The hood servo updates when isPositionReached() is called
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
        //todo need to handle shutdown of subsystems
    }

    @Override
    public void timedUpdate(double timerValueMsec) {
    }

    @Override
    public boolean init(Configuration config) {
        // init all of the objects that make up this subsystem
        hoodServo.init(null);
        shooterMotor.init(null);
        shooterServo.init(null);
        return true;
    }
    private void logState() {
        if (loggingOn && logFile != null) {
            logStateOnChange.log(getName() + " state = " + controlMode.toString());
        }
    }

    public void displayControlMode(Telemetry telemetry) {
        telemetry.addLine(getName() + " state = " + controlMode.toString());
    }

    private void logCommand(String command) {
        if (loggingOn && logFile != null) {
            logCommandOnchange.log(getName() + " command = " + command);
        }
    }
}
