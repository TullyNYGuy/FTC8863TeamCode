package org.firstinspires.ftc.teamcode.Lib.BioBuzzLib;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.Configuration;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogOnChange;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogging;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.FTCRobotSubsystem;

public class BioBuzzTransferIntakeController implements FTCRobotSubsystem {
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
        transferMotor.transfer();
        currentState = States.INTAKING;
        //todo add logging for the command
    }

    public void transferToShooter() {
        transferMotor.transfer();
        // the color sensor will start to detect after a delay that allows the pollen to clear
        colorSensorController.resetObjectDetection();
        transferTimer.reset();
        currentState = States.TRANSFERRING_TO_SHOOTER;
        //todo add logging for the command
    }

    public void off() {
        //todo is there anything that needs to be done to turn the sensor controller off?
        intakeMotor.off();
        transferMotor.off();
        currentState = States.OFF;
        //todo add logging for the command
    }

    public void outtake() {
        intakeMotor.outtake();
        transferMotor.outtake();
        intakeTimer.reset();
        currentState = States.OUTTAKING;
        //todo add logging for the command
    }

    public boolean isOn() {
        return transferMotor.isOn();
    }

    public boolean isTransferComplete() {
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
        //todo need to add the intake motor too
        return transferMotor.isInitComplete() && colorSensorController.isInitComplete();

    }

    @Override
    public boolean init(Configuration config) {
        //todo need to add the intake motor too
        return transferMotor.init(config) && colorSensorController.init(config);

    }
    public void stopTransfer() {
            off();
        //todo the intake motor should never be null since this class is now creating it
            if(intakeMotor != null)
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
        //todo need to call shutdown for the intake motor and sensor controller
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
        //todo need to enable data logging for the intake motor
        transferMotor.enableDataLogging();
        colorSensorController.enableDataLogging();
    }

    @Override
    public void disableDataLogging() {
        this.loggingOn = false;
        //todo need to disable data logging for the intake motor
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
