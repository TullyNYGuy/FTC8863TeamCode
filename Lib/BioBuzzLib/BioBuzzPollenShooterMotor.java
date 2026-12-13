package org.firstinspires.ftc.teamcode.Lib.BioBuzzLib;

import static com.qualcomm.robotcore.hardware.DcMotorSimple.Direction.FORWARD;
import static com.qualcomm.robotcore.hardware.DcMotorSimple.Direction.REVERSE;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.Lib.BioBuzzLib.BioBuzzRobot;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.Configuration;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogOnChange;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogging;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DcMotor8863;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.FTCRobotSubsystem;

public class BioBuzzPollenShooterMotor implements FTCRobotSubsystem {

    //*********************************************************************************************
    //          ENUMERATED TYPES
    //
    // user defined types
    //
    //*********************************************************************************************

    /**
     * Sets enums for direction to use.
     */
    public enum Direction {
        FORWARD,
        REVERSE
    }

    public enum ControlMode {
        CUSTOM_PIDF,
        STANDARD
    }
    private ControlMode controlMode = ControlMode.STANDARD;

    public void setControlMode(ControlMode controlMode) {
        PIDFCoefficients pidfCoefficients;
        this.controlMode = controlMode;
        if (controlMode == ControlMode.CUSTOM_PIDF) {
            pidfCoefficients = new PIDFCoefficients(120, 0,0, 15);
            shooterMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);
        }
    }
    //*********************************************************************************************
    //          PRIVATE DATA FIELDS
    //
    // can be accessed only by this class, or by using the public
    // getter and setter methods
    //*********************************************************************************************

    private DcMotor8863 shooterMotor;
    private DataLogOnChange logCommandOnchange;
    private DataLogOnChange logCommentOnChange;
    //*********************************************************************************************
    //          PROPERTIES AND GETTER and SETTER Methods
    //
    // allow access to private data fields for example setMotorPower,
    // getPositionInTermsOfAttachment
    //*********************************************************************************************
    private double RPM;
    private double RPMTolerance=300;

    public double getCommandedRPM() {
        return RPM;
    }

    public void setRPM (double aRPM){
        double maxRPM = shooterMotor.getNoLoadRPM();
        if (aRPM > maxRPM ){
            aRPM = maxRPM;
        }
        if (aRPM < -maxRPM){
            aRPM = -maxRPM;
        }
        this.RPM = aRPM;
        shooterMotor.runAtConstantRPM(this.RPM);
    }

    /**
     * Property that holds the direction of the output shaft.
     */
    private Direction direction;
    /**
     * Shows which direction the output shaft is turning.
     *
     * @return The direction that the output shaft is spinning
     */
    public Direction getDirection() {
        return direction;
    }

    /**
     * Sets the direction of the output shaft
     * @param direction
     */
    public void setDirection(Direction direction) {
        if (direction == Direction.FORWARD) {
            shooterMotor.setDirection(FORWARD);
            direction = Direction.FORWARD;
        }

        if (direction == Direction.REVERSE) {
            shooterMotor.setDirection(REVERSE);
            direction = Direction.REVERSE;
        }

    }
    private final String SUB_SYSTEM_NAME = BioBuzzRobot.HardwareName.POLLEN_SHOOTER_MOTOR.hwName;

    /**
     * Property that holds a log file
     */
    private DataLogging logFile;
    @Override
    public void setDataLog(DataLogging logFile) {
        logCommandOnchange = new DataLogOnChange(logFile);
        logCommentOnChange = new DataLogOnChange(logFile);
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
    //*********************************************************************************************
    //          Constructors
    //
    // the function that builds the class when an object is created
    // from it
    //*********************************************************************************************

    /**
     * @param hardwareMap    Hardware map from the FTC robot
     * @param telemetry      The telemetry from the FTC robot
     */
    public BioBuzzPollenShooterMotor(HardwareMap hardwareMap, Telemetry telemetry) {
        shooterMotor = new DcMotor8863(SUB_SYSTEM_NAME, hardwareMap, telemetry);
        shooterMotor.setMotorType(DcMotor8863.MotorType.GOBILDA_6000);
        shooterMotor.setMovementPerRev(360);
        shooterMotor.setFinishBehavior(DcMotor8863.FinishBehavior.FLOAT);

        setDirection(Direction.FORWARD);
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

    //*********************************************************************************************
    //          MAJOR METHODS
    //
    // public methods that give the class its functionality
    //*********************************************************************************************

    public void runAtRPMForLongShot() {
        logCommand("run for long shot");
        setRPM(3100);


    }
    public void runAtRPMForMediumShot() {
        logCommand("run for Medium shot");
        setRPM(3100);
    }
    public void runAtRPMForShortShot() {
        logCommand("run for short shot");
        setRPM(3100);
    }
    public boolean isShooterMotorAtCorrectSpeed() {
        if (getActualRPM() <= getCommandedRPM()+RPMTolerance && getActualRPM() >= getCommandedRPM()-RPMTolerance) {
            return true;
        }
        else {
            return false;
        }
    }

    public double getCurrent(CurrentUnit currentUnit){
        return shooterMotor.getCurrent(currentUnit);
    }
    public void off(){
        setRPM(0);
    }

    public void setPower(double power) {
        shooterMotor.setPower(power);
    }

    public double getActualRPM() {
        return shooterMotor.getCurrentRPM();
    }

    public int getCurrentPosition() {
        return shooterMotor.getCurrentPosition();
    }

    public double getCurrent() {
        return shooterMotor.getCurrent(CurrentUnit.AMPS);
    }
    public double getNoLoadRPM(){
        return shooterMotor.getNoLoadRPM();
    }

    public void setMode(DcMotor.RunMode mode) {
        shooterMotor.setMode(mode);
    }

    public void setPIDFCoefficients(DcMotor.RunMode mode, PIDFCoefficients pidfCoefficients) {
        shooterMotor.setPIDFCoefficients(mode, pidfCoefficients);
    }

    @Override
    public void update() {
    }

    /**
     * Stops the gearbox
     */
    public void stop() {
        // interrupt sets the motors to coast to a stop, not stop suddenly
        shooterMotor.interrupt();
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
        setRPM(0);
        return true;
    }
}
