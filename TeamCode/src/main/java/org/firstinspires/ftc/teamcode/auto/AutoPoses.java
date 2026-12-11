package org.firstinspires.ftc.teamcode.auto;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;

/**
 * Every field position the BIOBUZZ autos use.
 *
 * Pedro coordinates: inches, origin = bottom-left field corner, field is 144 x 144,
 * heading 0 = facing +x, 90 = facing +y.
 *
 * All numbers below are written for RED. Blue gets them mirrored across the field's
 * horizontal centre line (y -> 144 - y, heading -> -heading), see {@link #of}.
 *
 * The two start poses and the wall-side park come from the original Auto.java
 * (startC, startF and park). Everything else is a first guess: tune on the real field.
 */
public final class AutoPoses {
    private AutoPoses() {}

    public static final double FIELD_SIZE = 144.0;

    // TODO(tune): confirm red is the alliance on the bottom wall (y = 0) and blue is
    //  mirrored onto the top wall. If the alliances are mirrored left/right instead,
    //  change of() to mirror x (x -> 144 - x, heading -> 180 - heading).

    /** Centre of the HIVE. TODO(tune): measure on the field. */
    public static final double HIVE_X = 72.0;
    public static final double HIVE_Y = 72.0;

    // ---------------- START POSES (red) ----------------
    // From Auto.java. "Near" = the start closer to the HIVE (Auto.java's startF),
    // "Far" = the corner start (Auto.java's startC).
    // TODO(tune): swap these two if the team calls the corner start "Near".
    static final double[] START_NEAR = {82.542, 8.843, 90};
    static final double[] START_FAR  = { 8.843, 8.843, 90};

    // ---------------- SHOOTING SPOTS (red) ----------------
    // Heading is set so the robot faces the HIVE; the turret can still fine-aim.
    // TODO(tune): pick spots with a clear shot that are in range of the flywheel.
    static final double[] SHOOT_WALL   = {36.0, 36.0};
    static final double[] SHOOT_CENTER = {96.0, 36.0};

    // ---------------- FLOWERS (red) ----------------
    // Where the robot sits, facing +y, to intake from the flower.
    // TODO(tune): measure the real flower positions and the intake side of the robot.
    static final double[] FLOWER_WALL   = { 24.0, 52.0, 90};
    static final double[] FLOWER_CENTER = {120.0, 52.0, 90};

    // ---------------- PARK (red) ----------------
    // PARK_WALL is Auto.java's park. PARK_CENTER is a guess on the other side.
    // TODO(tune): move these into our garden / loading zone once it is measured.
    static final double[] PARK_WALL   = { 23.583, 8.843, 90};
    static final double[] PARK_CENTER = {120.417, 8.843, 90};

    private static final PoseFactory POSES = PoseFactory.degrees();

    /** Builds a pose from red numbers {x, y, headingDeg}, mirrored if we are blue. */
    static Pose of(double[] red, boolean blue) {
        return of(red[0], red[1], red[2], blue);
    }

    /** Builds a pose at a red {x, y} spot, facing the HIVE, mirrored if we are blue. */
    static Pose facingHive(double[] red, boolean blue) {
        double headingDeg = Math.toDegrees(Math.atan2(HIVE_Y - red[1], HIVE_X - red[0]));
        return of(red[0], red[1], headingDeg, blue);
    }

    private static Pose of(double x, double y, double headingDeg, boolean blue) {
        if (blue) {
            return POSES.of(x, FIELD_SIZE - y, -headingDeg);
        }
        return POSES.of(x, y, headingDeg);
    }
}
