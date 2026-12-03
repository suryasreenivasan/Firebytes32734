package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.follower.Follower;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.robotcore.hardware.HardwareMap;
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
        public static MecanumConfig drivetrainConfig = new MecanumConfig(
                c -> {
                    c.frontLeftName.set("left_front_drive");
                    c.frontRightName.set("right_front_drive");
                    c.backLeftName.set("left_back_drive");
                    c.backRightName.set("right_back_drive");
                    c.frontLeftDirection.set(DcMotorSimple.Direction.FORWARD);
                    c.frontRightDirection.set(DcMotorSimple.Direction.REVERSE);
                    c.backLeftDirection.set(DcMotorSimple.Direction.FORWARD);
                    c.backRightDirection.set(DcMotorSimple.Direction.REVERSE);
                    c.manualBrakeMode.set(true);
                }
        );
    public static PinpointConfig localizerConfig = new PinpointConfig(
            c -> {
                c.name.set("pinpoint");
                c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
                c.xPodOffset.set(-5.470715019646592); //was prev -
                c.yPodOffset.set(2.0032863166388566); //was prev +
                c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED); //was prev reversed
                c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
                c.globalDistanceUnit.set(DistanceUnit.INCH);
                c.offsetUnits.set(DistanceUnit.INCH);
            }
    );

    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.2967999324050383);
                Controller secondaryTranslationalForward = Controller.proportional(0.10965964438340711);
                Controller primaryTranslationalLateral = Controller.proportional(0.4951630474966393);
                Controller secondaryTranslationalLateral = Controller.proportional(0.1829495150497003);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.016835176212441665));
                c.brake.set(Controller.proportionalFeedforward(0.014309899780575414));

                c.headingFeedback.set(Controller.proportional(5.105548252008561));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.06440919824083402, 0.0077586602420639025));

                c.linearBrakeCoefficients.set(Matrix.diag(0.0507345374279629, 0.08377849644195008));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0023273694289000424, 0.0014348126298853782));

                c.maxAchievableForwardVelocity.set(59.6152344124723);
                c.maxAchievableStrafeVelocity.set(47.74492370920274);
                c.naturalForwardDeceleration.set(27.18811326611223);
                c.naturalStrafeDeceleration.set(45.76291953251277);
            }
    );
    public static Follower createfollower(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }
}