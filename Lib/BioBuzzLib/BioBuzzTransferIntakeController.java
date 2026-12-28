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
    private BioBuzzColorSensorController colorSensor;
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
    public BioBuzzTransferIntakeController(HardwareMap hardware, Telemetry telemetry, int initialBallCount, BioBuzzIntakeMotor intakeMotor) {
        //todo the intake motor should be created here and not passed as an argument
        transferMotor = new BioBuzzTransferMotor(hardware,telemetry);
        colorSensor = new BioBuzzColorSensorController(hardware,telemetry);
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
        colorSensor.resetObjectDetection();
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
        return transferMotor.isInitComplete() && colorSensor.isInitComplete();

    }

    @Override
    public boolean init(Configuration config) {
        //todo need to add the intake motor too
        return transferMotor.init(config) && colorSensor.init(config);

    }
    private void logCommentTransfer(String comment) {
        if (loggingOn && logFile != null) {
            logCommentOnChangeTransfer.log(getName() + " " + comment);
        }
    }
    public void stopTransfer() {
            off();
            //todo the intake motor should never be null since this class is now creating it
            if(intakeMotor != null)
                intakeMotor.outtake();
    }

    @Override
    public void update() {
        //todo call the updates for the intake motor, transfer motor and sensor controller
        //todo add logging of the current state
        switch(currentState) {
            case OFF:
                // the intake and the transfer are off
                break;
            case INTAKING:
                // the intake and the transfer are running
                // look for the 4th pollen while we intake
                if (colorSensor.isObjectPresentLongTerm()) {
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
                isPollenShot = false;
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
                    isPollenShot = true;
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
        //todo need to call shutdown for the intake motor and sensor controller
        transferMotor.shutdown();

    }

    @Override
    public void setDataLog(DataLogging logFile) {
        this.logFile = logFile;
        // setup logging for the objects that make up this subsystem
        transferMotor.setDataLog(logFile);
         colorSensor.setDataLog(logFile);
        logCommentOnChangeTransfer = new DataLogOnChange(logFile);

    }

    @Override
    public void enableDataLogging() {
        this.loggingOn = true;
        //todo need to enable data logging for the intake motor
        transferMotor.enableDataLogging();
        colorSensor.enableDataLogging();
    }

    @Override
    public void disableDataLogging() {
        this.loggingOn = false;
        //todo need to disable data logging for the intake motor
        transferMotor.disableDataLogging();
        colorSensor.disableDataLogging();

    }

    @Override
    public void timedUpdate(double timerValueMsec) {

    }
}
