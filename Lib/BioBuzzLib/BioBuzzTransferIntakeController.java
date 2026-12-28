package org.firstinspires.ftc.teamcode.Lib.BioBuzzLib;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.Configuration;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogOnChange;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogging;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.FTCRobotSubsystem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BioBuzzTransferIntakeController implements FTCRobotSubsystem {
    private static final Logger log = LoggerFactory.getLogger(BioBuzzTransferIntakeController.class);

    private enum States {
        OFF,
        INTAKING,
        WAITING_FOR_TRANSFER_WHILE_OUTTAKING,
        WAITING_FOR_TRANSFER,
        TRANSFERRING_TO_SHOOTER,
        OUTTAKING
    }
    private States currentState = States.OFF;

    private boolean isPollenShot = false;
    private final String SUB_SYSTEM_NAME = BioBuzzRobot.HardwareName.TRANSFER.hwName;
    private final int MAX_BALL_COUNT = 4;
    private final int CLEARING_TIME_MS = 2000;
    private BioBuzzTransferMotor transferMotor;
    private BioBuzzColorSensorController colorSensorController;
    private int ballCount;
    private boolean ballInProgress;
    private DataLogging logFile;
    private boolean loggingOn = false;
    private ElapsedTime intakeTimer;
    private ElapsedTime transferTimer;
    private ElapsedTime ballInterval;
    private boolean clearingInProgress = false;
    private BioBuzzIntakeMotor intakeMotor;
    private DataLogOnChange logCommandOnchange;
    private DataLogOnChange logStateOnChange;
    public BioBuzzTransferIntakeController(HardwareMap hardware, Telemetry telemetry, int initialBallCount) {
        transferMotor = new BioBuzzTransferMotor(hardware,telemetry);
        intakeMotor = new BioBuzzIntakeMotor(hardware, telemetry);
        colorSensorController = new BioBuzzColorSensorController(hardware,telemetry);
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
        logCommand("intake on");
        transferMotor.transfer();
        logCommand("transfer on");
        currentState = States.INTAKING;
    }

    public void transferToShooter() {
        transferMotor.transfer();
        logCommand("transfer on");
        // the color sensor will start to detect after a delay that allows the pollen to clear
        colorSensorController.resetObjectDetection();
        logCommand("reset object detection");
        transferTimer.reset();
        logCommand("reset transfer timer");
        currentState = States.TRANSFERRING_TO_SHOOTER;
    }

    public void off() {
        colorSensorController.colorSensorsOff();
        logCommand("color sensors off");
        intakeMotor.off();
        logCommand("intake off");
        transferMotor.off();
        logCommand("transfer off");
        currentState = States.OFF;
    }

    public void outtake() {
        intakeMotor.outtake();
        logCommand("intake outake");
        transferMotor.outtake();
        logCommand("transfer outake");
        intakeTimer.reset();
        logCommand("reset intake timer");
        currentState = States.OUTTAKING;
    }

    public boolean isOn() {
        return transferMotor.isOn();
    }

    public boolean isShotTransferComplete() {
        return currentState == States.INTAKING && isPollenShot;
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
        return (transferMotor.isInitComplete()
                && colorSensorController.isInitComplete()
                && intakeMotor.isInitComplete());
    }

    @Override
    public boolean init(Configuration config) {
        return (transferMotor.init(config)
                && colorSensorController.init(config)
                && intakeMotor.init(config));


    }
    public void stopTransfer() {
        off();
        intakeMotor.outtake();
    }

    @Override
    public void update() {
        logState();
        transferMotor.update();
        intakeMotor.update();
        colorSensorController.update();
        switch(currentState) {
            case OFF:
                // the intake and the transfer are off
                break;
            case INTAKING:
                // the intake and the transfer are running
                // look for the 4th pollen while we intake
                if (colorSensorController.isObjectPresentLongTerm()) {
                    // there are 4 pollen in the robot
                    transferMotor.off();
                    logCommand("transfer motor off");
                    // get rid of excess pollen
                    intakeMotor.outtake();
                    logCommand("intake motor outake");
                    intakeTimer.reset();
                    currentState = States.WAITING_FOR_TRANSFER_WHILE_OUTTAKING;
                }
                break;
            case WAITING_FOR_TRANSFER_WHILE_OUTTAKING:
                // the intake is running backwards to clear excess balls
                if (intakeTimer.milliseconds() > 500) {
                    // after this time we assume that any balls have been cleared out of the intake
                    intakeMotor.off();
                    logCommand("intake motor off");
                    currentState = States.WAITING_FOR_TRANSFER;
                }
                break;
            case WAITING_FOR_TRANSFER:
                // the intake and the transfer are off
                // there are 4 pollen and the intake has finished running backwards
                // sit here waiting for a command to transfer to the shooter
                break;
            case TRANSFERRING_TO_SHOOTER:
                isPollenShot = false;
                // the transfer is running. The intake may be running backwards clearing balls, or it may be off.
                // if the driver immediately request shots then we might still be running the intake
                // backwards to clear the intake while the shooting starts
                if (intakeTimer.milliseconds() > 500) {
                    // after this time we assume that any balls have been cleared out of the intake
                    intakeMotor.off();
                    logCommand("intake motor off");

                }
                if (transferTimer.milliseconds() > 500) {
                    // we assume all the balls have been shot
                    // start the intake process again automatically
                    isPollenShot = true;
                    intakeMotor.intake();
                    logCommand("intake motor on");

                    transferMotor.transfer();
                    logCommand("transfer motor on");

                    currentState = States.INTAKING;

                }
                break;
            case OUTTAKING:
                if (intakeTimer.milliseconds() > 1000) {
                    // we assume that all balls are out of the intake and transfer
                    intakeMotor.off();
                    logCommand("intake motor off");
                    transferMotor.off();
                    logCommand("transfer motor off");
                    currentState = States.OFF;
                }
                break;
        }
    }

    @Override
    public void shutdown() {
        intakeMotor.shutdown();
        colorSensorController.shutdown();
        transferMotor.shutdown();

    }

    @Override
    public void setDataLog(DataLogging logFile) {
        this.logFile = logFile;
        // setup logging for the objects that make up this subsystem
        transferMotor.setDataLog(logFile);
         colorSensorController.setDataLog(logFile);
        logCommandOnchange = new DataLogOnChange(logFile);
        logStateOnChange = new DataLogOnChange(logFile);

    }

    @Override
    public void enableDataLogging() {
        this.loggingOn = true;
        intakeMotor.enableDataLogging();
        transferMotor.enableDataLogging();
        colorSensorController.enableDataLogging();
    }

    @Override
    public void disableDataLogging() {
        this.loggingOn = false;
        intakeMotor.disableDataLogging();
        transferMotor.disableDataLogging();
        colorSensorController.disableDataLogging();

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
        colorSensorController.displayState(telemetry);
    }

    @Override
    public void timedUpdate(double timerValueMsec) {

    }
}
