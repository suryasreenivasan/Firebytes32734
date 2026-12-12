package org.firstinspires.ftc.teamcode.auto;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;

/**
 * Every field position the BIOBUZZ autos use, measured from the team's Pedro field image
 * and the BIOBUZZ Competition Manual (TU12).
 *
 * Pedro coordinates: inches, origin = bottom-left corner, field is 141.5 x 141.5,
 * heading 0 = facing +x, 90 = facing +y.
 *   - Bottom wall (y = 0) is the audience side; top wall (y = 141.5) is the rear wall.
 *   - Red is the left half (x < 70.75, FIELD columns A-C), blue is the right half.
 *   - The field is rotationally symmetric, so blue = red rotated 180 deg about the centre
 *     (x -> 141.5 - x, y -> 141.5 - y, heading + 180). See {@link #of}.
 *
 * All numbers below are written for RED.
 */
public final class AutoPoses {
    private AutoPoses() {}

    public static final double FIELD_SIZE = 141.5;

    /** Half the robot's width; Auto.java's start poses sit this far off the wall. */
    static final double HALF_ROBOT = 8.843;

    // ---------------- SHOOTING SPOTS (red) ----------------
    // SHOOT_SPOT_A: against the wall straight in front of our CELL that starts tipped up
    // (red: audience wall, in front of the audience-end CELL of the red HIVE, centre x ~ 57.8).
    // SHOOT_SPOT_B: against the opposite wall in front of our other CELL (the one that is up
    // after the HIVE tips). It is right next to the End Wall Flower, so the robot can intake
    // and shoot without driving back across the field (like the KUDOS 15229 auto).
    // The turret aims either way. TODO(tune): line x up with the real CELL openings.
    static final double[] SHOOT_SPOT_A = {57.8, HALF_ROBOT, 90};
    static final double[] SHOOT_SPOT_B   = {59.0, FIELD_SIZE - HALF_ROBOT, 270};

    // ---------------- START POSES (red) ----------------
    // Near starts ON the shooting spot and shoots its preload without moving.
    // Far starts on the alliance (left) wall between the left flower and the LOADING ZONE.
    // Both are legal per G304: own half, touching the wall, not in the LOADING ZONE,
    // not touching a FLOWER. TODO(tune): check against the robot's real footprint.
    static final double[] START_NEAR = SHOOT_SPOT_A;
    static final double[] START_FAR  = {HALF_ROBOT, 72.0, 0};

    // ---------------- FLOWERS (red side) ----------------
    // Red's two FLOWERS: one on the alliance wall (~2.4, 47.4) and one on the rear wall
    // (~46.5, 139.5). These are where the robot stops with its FRONT (intake) facing the
    // FLOWER's bottom retrieval opening.
    // TODO(tune): confirm the intake is on the front (check the CAD) and the stop distance.
    static final double[] ALLIANCE_FLOWER_INTAKE = {14.5, 47.4, 180};
    static final double[] END_FLOWER_INTAKE      = {46.5, 127.5, 90};

    // ---------------- WAYPOINTS (red) ----------------
    // A lane up the red side, clear of the HIVE frame (x 46 - 96) and of the alliance-wall
    // flower. Used to reach the rear-wall flower without driving through the HIVE.
    static final double[] LANE_LOW  = {34.0, 28.0};
    static final double[] LANE_MID  = {34.0, 72.0};
    static final double[] LANE_HIGH = {34.0, 110.0};
    /** Far robot's way from its start to shooting spot A, staying near the wall. */
    static final double[] FAR_APPROACH = {22.0, 36.0};

    // ---------------- PARK (red LOADING ZONE) ----------------
    // The red LOADING ZONE is on the alliance wall, about x 0 - 11.5, y 94.3 - 117.9
    // (23 x 11 in). PARK = at least partly inside it at the end of AUTO (5 pts).
    // The two spots are 20 in apart so both robots fit; each is partly in the zone.
    // Solo autos take PARK_HIGH and leave PARK_LOW for the teammate.
    static final double[] PARK_LOW  = {HALF_ROBOT,  96.0, 0};
    static final double[] PARK_HIGH = {HALF_ROBOT, 116.0, 0};

    private static final PoseFactory POSES = PoseFactory.degrees();

    /** Builds a pose from red numbers {x, y, headingDeg}; rotated 180 deg if we are blue. */
    static Pose of(double[] red, boolean blue) {
        return of(red[0], red[1], red[2], blue);
    }

    /** Builds a waypoint from red numbers {x, y} with the given heading. */
    static Pose at(double[] red, double headingDeg, boolean blue) {
        return of(red[0], red[1], headingDeg, blue);
    }

    private static Pose of(double x, double y, double headingDeg, boolean blue) {
        if (blue) {
            return POSES.of(FIELD_SIZE - x, FIELD_SIZE - y, headingDeg + 180);
        }
        return POSES.of(x, y, headingDeg);
    }
}
