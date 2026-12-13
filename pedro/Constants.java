package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {
    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }
    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("leftFrontMotor");
        c.frontRightName.set("rightFrontMotor");
        c.backLeftName.set("leftRearMotor");
        c.backRightName.set("rightRearMotor");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
    });
    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(3.229335500594172);
        c.yPodOffset.set(-6.815511940033799);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });
    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.17395218043303587);
                Controller secondaryTranslationalForward = Controller.proportional(0.06427068258214053);
                Controller primaryTranslationalLateral = Controller.proportional(0.2652048389756613);
                Controller secondaryTranslationalLateral = Controller.proportional(0.09798610159769724);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.016786941725898882));
                c.brake.set(Controller.proportionalFeedforward(0.01426890046701405));

                c.headingFeedback.set(Controller.proportional(1.3345108954236433));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.04024515131256836, 0.005137128089822465));

                c.linearBrakeCoefficients.set(Matrix.diag(0.03819690657346082, 0.04529734610632083));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0019096368708043923, 0.0017922315719100745));

                c.maxAchievableForwardVelocity.set(59.770046052270324);
                c.maxAchievableStrafeVelocity.set(46.839499029095094);
                c.naturalForwardDeceleration.set(36.63747150011717);
                c.naturalStrafeDeceleration.set(60.42814131411446);
            }
    );
}