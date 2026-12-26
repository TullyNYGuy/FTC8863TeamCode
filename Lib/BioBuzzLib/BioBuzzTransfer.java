package org.firstinspires.ftc.teamcode.Lib.BioBuzzLib;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.sun.tools.javac.util.List;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.ColorDistanceSwitch;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.Configuration;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogOnChange;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogging;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.FTCRobotSubsystem;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.OpenClosedSwitch;

public class BioBuzzTransfer implements FTCRobotSubsystem {
    private enum States {
        OFF,
        INTAKING,
        WAITING_FOR_TRANSFER_WHILE_OUTTAKING,
        WAITING_FOR_TRANSFER,
        TRANSFERRING_TO_SHOOTER,
        OUTTAKING
    }
    private States currentState = States.OFF;

    private final String SUB_SYSTEM_NAME = BioBuzzRobot.HardwareName.TRANSFER.hwName;
    private final int MAX_BALL_COUNT = 4;
    private final int CLEARING_TIME_MS = 2000;
    private BioBuzzTransferMotor transferMotor;
    private BioBuzzPollenSensorController pollenSensor;
    private int ballCount;
    private boolean ballInProgress;
    private DataLogging logFile;
    private boolean loggingOn = false;
    private ElapsedTime intakeTimer;
    private ElapsedTime transferTimer;
    private ElapsedTime ballInterval;
    private boolean clearingInProgress = false;
    private BioBuzzIntakeMotor intakeMotor;
    private DataLogOnChange logCommentOnChangeTransfer;
    public BioBuzzTransfer(HardwareMap hardwareMap, Telemetry telemetry,int initialBallCount, BioBuzzIntakeMotor intakeMotor) {
        transferMotor = new BioBuzzTransferMotor(hardwareMap,telemetry);
        List<OpenClosedSwitch> colorSensors = List.of(
            new ColorDistanceSwitch(hardwareMap, telemetry, BioBuzzRobot.HardwareName.COLOR_SENSOR_LEFT.hwName, 2.8, DistanceUnit.CM),
            new ColorDistanceSwitch(hardwareMap, telemetry, BioBuzzRobot.HardwareName.COLOR_SENSOR_RIGHT.hwName, 2.8, DistanceUnit.CM)
        );
        pollenSensor = new BioBuzzPollenSensorController(hardwareMap,telemetry, colorSensors);
        ballCount = initialBallCount; ballInProgress = false;
        intakeTimer = new ElapsedTime();
        transferTimer = new ElapsedTime();
        this.intakeMotor = intakeMotor;
        this.ballInterval = new ElapsedTime();
    }

    // ***************************
    // commands
    //****************************

    public void intake() {
        intakeMotor.intake();
        transferMotor.transfer();
        currentState = States.INTAKING;
    }

    public void transferToShooter() {
        transferMotor.transfer();
        // the color sensor will start to detect after a delay that allows the pollen to clear
        pollenSensor.resetObjectDetection();
        transferTimer.reset();
        currentState = States.TRANSFERRING_TO_SHOOTER;
    }

    public void off() {
        intakeMotor.off();
        transferMotor.off();
        currentState = States.OFF;
    }

    public void outtake() {
        intakeMotor.outtake();
        transferMotor.outtake();
        intakeTimer.reset();
        currentState = States.OUTTAKING;
    }

    public boolean isOn() {
        return transferMotor.isOn();
    }

    public int getBallCount() {
        return ballCount;
    }
    @Override
    public String getName() {
        return SUB_SYSTEM_NAME;
    }

    @Override
    public boolean isInitComplete() {
        return transferMotor.isInitComplete() && pollenSensor.isInitComplete();

    }

    @Override
    public boolean init(Configuration config) {
        return transferMotor.init(config) && pollenSensor.init(config);

    }
    private void logCommentTransfer(String comment) {
        if (loggingOn && logFile != null) {
            logCommentOnChangeTransfer.log(getName() + " " + comment);
        }
    }
    public void stopTransfer() {

            off();
            if(intakeMotor != null)
                intakeMotor.outtake();

    }

    @Override
    public void update() {
        switch(currentState) {
            case OFF:
                // the intake and the transfer are off
                break;
            case INTAKING:
                // the intake and the transfer are running
                // look for the 4th pollen while we intake
                if (pollenSensor.isObjectPresentLongTerm()) {
                    // there are 4 pollen in the robot
                    transferMotor.off();
                    // get rid of excess pollen
                    intakeMotor.outtake();
                    intakeTimer.reset();
                    currentState = States.WAITING_FOR_TRANSFER_WHILE_OUTTAKING;
                }
                break;
            case WAITING_FOR_TRANSFER_WHILE_OUTTAKING:
                // the intake is running backwards to clear excess balls
                if (intakeTimer.milliseconds() > 500) {
                    // after this time we assume that any balls have been cleared out of the intake
                    intakeMotor.off();
                    currentState = States.WAITING_FOR_TRANSFER;
                }
                break;
            case WAITING_FOR_TRANSFER:
                // the intake and the transfer are off
                // there are 4 pollen and the intake has finished running backwards
                // sit here waiting for a command to transfer to the shooter
                break;
            case TRANSFERRING_TO_SHOOTER:
                // the transfer is running. The intake may be running backwards clearing balls, or it may be off.
                // if the driver immediately request shots then we might still be running the intake
                // backwards to clear the intake while the shooting starts
                if (intakeTimer.milliseconds() > 500) {
                    // after this time we assume that any balls have been cleared out of the intake
                    intakeMotor.off();
                }
                if (transferTimer.milliseconds() > 500) {
                    // we assume all the balls have been shot
                    // start the intake process again automatically
                    intakeMotor.intake();
                    transferMotor.transfer();
                    currentState = States.INTAKING;
                }
                break;
            case OUTTAKING:
                if (intakeTimer.milliseconds() > 1000) {
                    // we assume that all balls are out of the intake and transfer
                    intakeMotor.off();
                    transferMotor.off();
                    currentState = States.OFF;
                }
                break;
        }
    }

    @Override
    public void shutdown() {
        transferMotor.shutdown();

    }

    @Override
    public void setDataLog(DataLogging logFile) {
        this.logFile = logFile;
        // setup logging for the objects that make up this subsystem
        transferMotor.setDataLog(logFile);
         pollenSensor.setDataLog(logFile);
        logCommentOnChangeTransfer = new DataLogOnChange(logFile);

    }

    @Override
    public void enableDataLogging() {
        this.loggingOn = true;
        transferMotor.enableDataLogging();
        pollenSensor.enableDataLogging();
    }

    @Override
    public void disableDataLogging() {
        this.loggingOn = false;
        transferMotor.disableDataLogging();
        pollenSensor.disableDataLogging();

    }

    @Override
    public void timedUpdate(double timerValueMsec) {

    }
}
