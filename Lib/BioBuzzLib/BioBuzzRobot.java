package org.firstinspires.ftc.teamcode.Lib.BioBuzzLib;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Position;

import org.firstinspires.ftc.teamcode.Lib.FTCLib.AllianceColorTeamLocation;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.Color;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.Configuration;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.DataLogging;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.FTCRobot;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.FTCRobotSubsystem;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.LoopTimer;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.MatchPhase;
import org.firstinspires.ftc.teamcode.Lib.FTCLib.RobotPosition;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class BioBuzzRobot implements FTCRobot {

    public enum HardwareName {
        IMU("imu"),

        FRONT_LEFT_DRIVE_MOTOR("leftFrontMotor"),
        FRONT_RIGHT_DRIVE_MOTOR("rightFrontMotor"),
        REAR_LEFT_DRIVE_MOTOR("leftRearMotor"),
        REAR_RIGHT_DRIVE_MOTOR("rightRearMotor"),
        MECANUM_DRIVE("mecanumDrive"),
        //LIMELIGHT("limelight"),
        POLLEN_HOOD_SERVO("pollenHoodServo"),
        POLLEN_TURRET_SERVO_A("pollenTurretServoA"),
        POLLEN_TURRET_SERVO_B("pollenTurretServoB"),
        POLLEN_TURRET_ROTATOR("pollenTurretRotator"),
        POLLEN_SHOOTER_SERVO("pollenShooterServo"),
       // RAMP_SERVO("rampServo"),
        POLLEN_SHOOTER("pollenShooter"),
        POLLEN_SHOOTER_MOTOR("pollenShooterMotor"),
        COLOR_SENSOR_RIGHT("colorSensorRight"),
        COLOR_SENSOR_LEFT("colorSensorLeft"),
        COLOR_SENSOR_CONTROLLER("colorSensorController"),
        INTAKE_MOTOR("intakeMotor"),
        TRANSFER_MOTOR("transferMotor"),
        TRANSFER("transfer"),
        SORTER_CONTROLLER("sorterController"),
        SORTER_MOTOR("sorterMotor"),
      //TURNTABLE_MOTOR("turntableMotor"),
        INDICATOR_LIGHT("indicatorLight"),
        DELIVERY_CONTROLLER("deliveryController");

        public final String hwName;

        HardwareName(String name) {
            this.hwName = name;
        }
    }

    // to remove a subsystem, comment it out below. Then comment out the creation of the object (new statement)
    // down a little ways
    public enum Subsystem {
      //  IMU,
        MECANUM_DRIVE,
       // TURNTABLE_MOTOR,
        POLLEN_SHOOTER, // BALL SHOOTER IS MADE UP OF:
        //SHOOTER_MOTOR,
       // HOOD_SERVO,
        // SORTER CONTROLLER IS MADE UP OF:
       // SORTER_MOTOR,
        INTAKE_MOTOR,
        //TRANSFER_MOTOR,
        TRANSFER,
        DELIVERY_CONTROLLER
        //COLOR_SENSOR_CONTROLLER,
       // RAMP_SERVO, // END OF SORTER CONTROLLER OBJECTS
       // SORTER_CONTROLLER,
       // LIMELIGHT3A,
        //TURNTABLE_CONTROLLER,
        //INDICATOR_LIGHT;
    }

    Set<Subsystem> capabilities;
    HardwareMap hardwareMap;
    Telemetry telemetry;
    DistanceUnit units;
    Configuration config;
    private DataLogging dataLog;
    private MatchPhase matchPhase;
    Map<String, FTCRobotSubsystem> subsystemMap;
    private ElapsedTime timer;
    private LinearOpMode opMode;


    private boolean dataLoggingEnabled = true;

    public boolean isDataLoggingEnabled() {
        return dataLoggingEnabled;
    }

  //  private BioBuzzIMU imu;
    public BioBuzzMecanumDrive mecanumDrive;
    // this is the PedroPathing drivetrain
    // public BioBuzzMecanumDrive mecanumDrive;
   // public BioBuzzTurntableMotor turntableMotor;
    public BioBuzzPollenShooterController pollenShooterController;
    public BioBuzzDeliveryController deliveryController;
   // public BioBuzzShooterMotor shooterMotor;
    //public BioBuzzHoodServo hoodServo;

    //public BioBuzzSorterMotor sorterMotor;

    public BioBuzzIntakeMotor intakeMotor;
    public BioBuzzTransferIntakeController transferController;
   // public BioBuzzColorSensorController colorSensorController;
    //public BioBuzzRampServo rampServo;
   // public BioBuzzSorterController sorterController;
    //public BioBuzzLimelight limelight;

    public LoopTimer loopTimer;
    public BioBuzzRobotModes robotModes;
    public BioBuzzTarget redGoal;
    public BioBuzzTarget blueGoal;
    //public BioBuzzTurntableTrackingController turntableTrackingController;
    //public BioBuzzRGBIndicator indicator;

    public int PRELOAD_BALL_COUNT =4;


    public BioBuzzRobot(HardwareMap hardwareMap, Telemetry telemetry, Configuration config,
                        DataLogging dataLog, DistanceUnit units, LinearOpMode opMode) {
        timer = new ElapsedTime();
        loopTimer = new LoopTimer();
        this.hardwareMap = hardwareMap;
        this.telemetry = telemetry;
        this.units = units;
        this.config = config;
        this.dataLog = dataLog;
        this.opMode = opMode;
        // sets up robot driving modes (normal/inverse) and drive train power
        robotModes = new BioBuzzRobotModes();
        this.subsystemMap = new HashMap<String, FTCRobotSubsystem>();
        setCapabilities(Subsystem.values());
        enableDataLogging();
    }

    /*
     * This function should be called, if needed, before createRobot() call
     */
    public void setCapabilities(Subsystem[] subsystems) {
        capabilities = new HashSet<Subsystem>(Arrays.asList(subsystems));
    }

    boolean isCapableOf(Subsystem subsystem) {
        return capabilities.contains(subsystem);
    }

    /**
     * Create the robot should be called from the teleop or auto opmode.
     *
     * @return
     */

    @Override
    public boolean createRobot() {
//        if (capabilities.contains(Subsystem.IMU)) {
//            imu = new BioBuzzIMU(hardwareMap, telemetry);
//            subsystemMap.put(imu.getName(), imu);
//        }

        if (capabilities.contains(Subsystem.MECANUM_DRIVE)) {
            mecanumDrive = new BioBuzzMecanumDrive(hardwareMap,telemetry);
            subsystemMap.put(mecanumDrive.getName(),mecanumDrive);
        }

//        if (capabilities.contains(Subsystem.TURNTABLE_MOTOR)) {
//            turntableMotor = new BioBuzzTurntableMotor(hardwareMap, telemetry);
//            subsystemMap.put(turntableMotor.getName(), turntableMotor);
//        }




//        if (capabilities.contains(Subsystem.SHOOTER_MOTOR)) {
//            shooterMotor = new BioBuzzShooterMotor(hardwareMap, telemetry);
//            subsystemMap.put(shooterMotor.getName(), shooterMotor);
//            shooterMotor.setControlMode(BioBuzzShooterMotor.ControlMode.CUSTOM_PIDF );
//        }

//        if (capabilities.contains(Subsystem.HOOD_SERVO)) {
//            hoodServo = new BioBuzzHoodServo(hardwareMap, telemetry);
//            subsystemMap.put(hoodServo.getName(), hoodServo);
//        }

//        if (capabilities.contains(Subsystem.SORTER_MOTOR)) {
//            sorterMotor = new BioBuzzSorterMotor(hardwareMap, telemetry);
//            // The sorterController will handle logging, init and update() for its parts so we don't put it
//            // into the list of subsystems.
//            //subsystemMap.put(sorterMotor.getName(), sorterMotor);
//        }

        if (capabilities.contains(Subsystem.INTAKE_MOTOR)) {
            intakeMotor = new BioBuzzIntakeMotor(hardwareMap, telemetry);
            subsystemMap.put(intakeMotor.getName(), intakeMotor);
        }

        if (capabilities.contains(Subsystem.TRANSFER)) {
            transferController = new BioBuzzTransferIntakeController(hardwareMap, telemetry,PRELOAD_BALL_COUNT,intakeMotor);
            subsystemMap.put(transferController.getName(), transferController);
        }
        if (capabilities.contains(Subsystem.POLLEN_SHOOTER)) {
            pollenShooterController = new BioBuzzPollenShooterController(hardwareMap, telemetry, transferController);
            subsystemMap.put(pollenShooterController.getName(), pollenShooterController);
        }

        if (capabilities.contains(Subsystem.DELIVERY_CONTROLLER)) {
            deliveryController = new BioBuzzDeliveryController(telemetry, pollenShooterController, transferController);
            subsystemMap.put(deliveryController.getName(), deliveryController);
        }
//        if (capabilities.contains(Subsystem.COLOR_SENSOR_CONTROLLER)) {
//            colorSensorController = new BioBuzzColorSensorController(hardwareMap, telemetry);
//            // The sorterController will handle logging, init and update() for its parts so we don't put it
//            // into the list of subsystems.
//            //subsystemMap.put(colorSensorController.getName(), colorSensorController);
//        }
        
//        if (capabilities.contains(Subsystem.INDICATOR_LIGHT)) {
//            indicator = new BioBuzzRGBIndicator(hardwareMap, telemetry);
//            subsystemMap.put(indicator.getName(), indicator);
//        }

//        if (capabilities.contains(Subsystem.SORTER_CONTROLLER)) {
//            sorterController = new BioBuzzSorterController(hardwareMap, telemetry,
//                    colorSensorController,
//                    sorterMotor,
//                    rampServo,
//                    intakeMotor,
//                    indicator);
//            subsystemMap.put(sorterController.getName(), sorterController);
//        }

//        if (capabilities.contains(Subsystem.LIMELIGHT3A)) {
//            limelight = new BioBuzzLimelight(hardwareMap, telemetry, imu);
//            subsystemMap.put(limelight.getName(), limelight);
//        }

//        if (capabilities.contains(Subsystem.TURNTABLE_CONTROLLER)) {
//            turntableTrackingController = new BioBuzzTurntableTrackingController(hardwareMap, telemetry,
//                    limelight,
//                    turntableMotor,
//                    imu,
//                    mecanumDrive,
//                    indicator);
//            subsystemMap.put(turntableTrackingController.getName(), turntableTrackingController);
//        }

        // setup the goals
//        redGoal = new BioBuzzTarget(new Pose2D(DistanceUnit.INCH, -58.3, 55.6, AngleUnit.DEGREES, 0));
 //       blueGoal = new BioBuzzTarget(new Pose2D(DistanceUnit.INCH, -58.3, -55.6, AngleUnit.DEGREES, 0));
        // set a goal for the turntable controller so that it is not null when updates run during auto init
        setAllianceColor(AllianceColorTeamLocation.getAllianceColor());

        if (MatchPhase.getMatchPhase() == MatchPhase.AUTONOMOUS) {
            init();
        } else {
            init();
            dataLog.logData("Robot Init starting");
            timer.reset();

            for (FTCRobotSubsystem subsystem : subsystemMap.values()) {
                subsystem.setDataLog(dataLog);
                subsystem.enableDataLogging(); /*
                if (!subsystem.init(config)) {
                    if (dataLoggingEnabled)
                        dataLog.logData(subsystem.getName() + " initialization failed");
                }
                */
            }
        }

        return true;
    }

    /**
     * Every system has an init. Call it.
     */
    @Override
    public void init() {
        dataLog.logData("Robot Init starting");
        timer.reset();

        for (FTCRobotSubsystem subsystem : subsystemMap.values()) {
            subsystem.setDataLog(dataLog);
            subsystem.enableDataLogging();
            if (!subsystem.init(config)) {
                if (dataLoggingEnabled)
                    dataLog.logData(subsystem.getName() + " initialization failed");
            }
        }

        // wait until all the updates are complete or until the timer has expired
        timer.reset();
        while (!isInitComplete()) {
            update();

            if (timer.milliseconds() > 2000) {
                // something went wrong with the inits. They never finished. Proceed anyway
                dataLog.logData("Init failed to complete on time. Proceeding anyway!");
                break;
            }
            telemetry.update();
            opMode.idle();
        }
        //ledStrip.setPattern(RevBlinkinLedDriver.BlinkinPattern.COLOR_WAVES_FOREST_PALETTE);
    }

    /*
     * Every system must tell us when its init is complete. When all of the inits are complete, the
     * robot init is complete.
     *
     * @return
     */
    @Override
    public boolean isInitComplete() {
        boolean result = true;
        for (FTCRobotSubsystem subsystem : subsystemMap.values()) {
            // the subsystems now take care of their own logging for init and init completion
            // This is so we don't dump huge amounts of repetitive data into the log file.
//            if (subsystem.isInitComplete()) {
//                if (dataLoggingEnabled) {
//                    dataLog.logData("Init complete for " + subsystem.getName());
//                }
//
//            } else {
//                dataLog.logData("Init is not complete for " + subsystem.getName());
//            }
            result &= subsystem.isInitComplete();
        }
        if (dataLoggingEnabled && result == true) {
            dataLog.logData("Robot init complete");
        }
        return result;
    }

    /**
     * Every system has an update() method that can be used to run a state machine for that system.
     * Note that some systems don't have a state machine but the update() method will be there
     * anyway just in case that changes in the future.
     */
    @Override
    public void update() {
        for (FTCRobotSubsystem subsystem : subsystemMap.values()) {
            subsystem.update();
        }
    }

    @Override
    public void timedUpdate(double timerValueMsec) {
        for (FTCRobotSubsystem subsystem : subsystemMap.values()) {
            subsystem.timedUpdate(timerValueMsec);
        }
    }

    @Override
    public void shutdown() {
        for (FTCRobotSubsystem subsystem : subsystemMap.values()) {
            subsystem.shutdown();
        }
    }

    /**
     * For each subsystem that supports logging turn it on.
     */
    public void enableDataLogging() {
        for (FTCRobotSubsystem subsystem : subsystemMap.values()) {
            subsystem.enableDataLogging();
        }
        dataLoggingEnabled = true;
    }

    /**
     * For each subsystem that supports logging, turn it off
     */
    public void disableDataLogging() {
        for (FTCRobotSubsystem subsystem : subsystemMap.values()) {
            subsystem.disableDataLogging();
        }
        dataLoggingEnabled = false;
    }

    private void log(String stringToLog) {
        if (dataLog != null && dataLoggingEnabled) {
            dataLog.logData(stringToLog);

        }
    }

    public boolean getCurrentPosition(Position position) {
        return true;
    }

    @Override
    public double getCurrentRotation(AngleUnit unit) {
        return 0;
    }

//    public double getCurrentRotationIMU(AngleUnit unit) {
//        return unit.fromDegrees(imu.getHeading());
//    }

    public boolean getCurrentRobotPosition(RobotPosition position) {
        return true;
    }

    public void setAllianceColor(Color color) {
        if (color == Color.RED) {
//            turntableTrackingController.setGoal(redGoal);
//            ballShooter.setGoal(redGoal);
        } else {
//            turntableTrackingController.setGoal(blueGoal);
//            ballShooter.setGoal(blueGoal);
        }
    }

}


