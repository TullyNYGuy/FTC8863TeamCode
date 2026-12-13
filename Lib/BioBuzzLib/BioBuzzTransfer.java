package org.firstinspires.ftc.teamcode.Lib.BioBuzzLib;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.Configuration;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogOnChange;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogging;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.FTCRobotSubsystem;

public class BioBuzzTransfer implements FTCRobotSubsystem {
    private final String SUB_SYSTEM_NAME = BioBuzzRobot.HardwareName.TRANSFER.hwName;
    private final int MAX_BALL_COUNT = 4;
    private final int CLEARING_TIME_MS = 2000;
    private BioBuzzTransferMotor motor;
    private BioBuzzColorSensorController colorSensor;
    private int ballCount;
    private boolean ballInProgress;
    private DataLogging logFile;
    private boolean loggingOn = false;
    private ElapsedTime clearingTime;
    private ElapsedTime ballInterval;
    private boolean clearingInProgress = false;
    private BioBuzzIntakeMotor intakeMotor;
    private DataLogOnChange logCommentOnChangeTransfer;
    public BioBuzzTransfer(HardwareMap hardware, Telemetry telemetry,int initialBallCount, BioBuzzIntakeMotor intakeMotor) {
        motor = new BioBuzzTransferMotor(hardware,telemetry);
        colorSensor = new BioBuzzColorSensorController(hardware,telemetry);
        ballCount = initialBallCount; ballInProgress = false;
        clearingTime = new ElapsedTime();
        this.intakeMotor = intakeMotor;
        this.ballInterval = new ElapsedTime();
    }
    public void intake() {
        motor.transfer();
    }
    public void off() {
        motor.off();
    }
    public boolean isOn() {
        return motor.isOn();
    }
    public void clearBalls() {
        clearingInProgress = true;
        clearingTime.reset();
        intake();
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
        return motor.isInitComplete()&& colorSensor.isInitComplete();

    }

    @Override
    public boolean init(Configuration config) {
        return motor.init(config) && colorSensor.init(config);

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
        if(isOn()) {
            if (ballInProgress) {
                if (!colorSensor.isPollenPresent()){
                    ballInProgress = false; ballInterval.reset();
                }
            } else {
                if (colorSensor.isPollenPresent()&& ballInterval.milliseconds() > 50) {
                    ballInProgress = true;
                    ballCount = ballCount + 1;
                    logCommentTransfer("Found new ball. current count "+ballCount+" balls");
                   //if (ballCount>=MAX_BALL_COUNT) stopTransfer();
                }
            }
        } else {
            if (clearingInProgress && clearingTime.milliseconds()>CLEARING_TIME_MS){
                clearingInProgress = false;
                ballCount = 0;
                ballInProgress = false;
                intake();
                if(intakeMotor != null)
                    intakeMotor.intake();
            }
        }
    }

    @Override
    public void shutdown() {
        motor.shutdown();

    }

    @Override
    public void setDataLog(DataLogging logFile) {
        this.logFile = logFile;
        // setup logging for the objects that make up this subsystem
        motor.setDataLog(logFile);
         colorSensor.setDataLog(logFile);
        logCommentOnChangeTransfer = new DataLogOnChange(logFile);

    }

    @Override
    public void enableDataLogging() {
        this.loggingOn = true;
        motor.enableDataLogging();
        colorSensor.enableDataLogging();
    }

    @Override
    public void disableDataLogging() {
        this.loggingOn = false;
        motor.disableDataLogging();
        colorSensor.disableDataLogging();

    }

    @Override
    public void timedUpdate(double timerValueMsec) {

    }
}
