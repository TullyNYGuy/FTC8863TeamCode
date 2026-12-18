package org.firstinspires.ftc.teamcode.Lib.BioBuzzLib;

import com.pedropathing.math.Pose;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class BioBuzzTarget {

    //*********************************************************************************************
    //          PRIVATE DATA FIELDS AND SETTERS and GETTERS
    //*********************************************************************************************
    private Pose targetPose;

    //*********************************************************************************************
    //          Constructors
    //*********************************************************************************************
    public BioBuzzTarget(Pose targetPose) {
        this.targetPose = targetPose;
    }

    //*********************************************************************************************
    //          MAJOR METHODS
    //*********************************************************************************************
    public double getBearingToTarget(Pose robotPose, AngleUnit unit) {
        // Pedro Pose x() and y() are already in inches (ratio is identical for MM)
        double bearingInFieldCoordinates = Math.atan2(
                targetPose.y() - robotPose.y(),
                targetPose.x() - robotPose.x()
        );
        // Pedro Pose heading() is already in radians
        double bearingInRobotCoordinates = bearingInFieldCoordinates - robotPose.heading();
        return unit.fromUnit(AngleUnit.RADIANS, bearingInRobotCoordinates);
    }

    public double getIntakeRangeToTarget(Pose robotPose, DistanceUnit unit) {
        double rangeInInches = Math.hypot(
                targetPose.x() - robotPose.x(),
                targetPose.y() - robotPose.y()
        );
        return unit.fromUnit(DistanceUnit.INCH, rangeInInches);
    }

    public double getShooterRangeToTarget(Pose robotPose, DistanceUnit unit) {
        double rangeInInches = Math.hypot(
                targetPose.x() - (robotPose.x() - 11 * Math.cos(robotPose.heading())),
                targetPose.y() - (robotPose.y() - 11 * Math.sin(robotPose.heading()))
        );
        return unit.fromUnit(DistanceUnit.INCH, rangeInInches);
    }
}
