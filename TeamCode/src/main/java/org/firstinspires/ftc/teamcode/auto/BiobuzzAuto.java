package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.pedropathing.follower.Follower;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import com.pedropathing.math.Pose;
import static com.pedropathing.api.Paths.*;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.conditional;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static com.pedropathing.ivy.pedro.PedroCommands.hold;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared routine for the eight BIOBUZZ autos. Each OpMode only picks an alliance, a start
 * spot and a FLOWER; the routes are built here from {@link AutoPoses}.
 *
 * Both robots on an alliance shoot from the same spot: against the audience wall (blue: rear
 * wall) right in front of our CELL that is tipped up. They take turns, timed on the AUTO
 * clock, and split the two FLOWERS on our side:
 *
 *   NEAR robot (starts on the shooting spot)
 *     1. Shoot the preload without moving.
 *     2. Drive to its FLOWER and intake.
 *     3. Wait until the Far robot has shot and left, come back, shoot again.
 *     4. Park in its half of the LOADING ZONE.
 *
 *   FAR robot (starts on the alliance wall)
 *     1. Wait until the Near robot has left the shooting spot, drive there, shoot.
 *     2. Drive to its FLOWER and intake.
 *     3. Park in its half of the LOADING ZONE. (No second shot.)
 *
 * Pick your auto so you and your partner use DIFFERENT flowers:
 *   Near + Alliance Wall Flower  goes with  Far + End Wall Flower
 *   Near + End Wall Flower       goes with  Far + Alliance Wall Flower
 *
 * "Shooting" and "intaking" are placeholders (the robot holds still) until the turret,
 * hood, flywheel and intake get auto commands.
 *
 * Every auto preselects our TeleOp (TELEOP_NAME), so when AUTO ends the Driver Station
 * already has "Flywheel TeleOp" loaded: just press INIT and START for driver control.
 */
public abstract class BiobuzzAuto extends OpMode {

    /** Must match the name in FlywheelTeleOp's @TeleOp annotation exactly. */
    public static final String TELEOP_NAME = "Flywheel TeleOp";

    public enum Alliance { RED, BLUE }
    public enum StartSpot { NEAR, FAR }
    /** Which of our two FLOWERS this auto uses. */
    public enum FlowerSide {
        /** On our alliance-station wall (red: left wall). */
        ALLIANCE_WALL,
        /** On the end wall past the HIVE (red: rear wall, blue: audience wall). */
        END_WALL
    }

    // ---------------- HOLD TIMES (placeholders) ----------------
    /** Pretend-shoot hold. TODO: replace with real turret/flywheel/transfer commands. */
    public static double SHOOT_MS = 3000;
    /** Pretend-intake hold at the FLOWER. TODO: replace with real intake commands. */
    public static double INTAKE_MS = 1500;

    // ---------------- TURN-TAKING TIMES (seconds on the AUTO clock) ----------------
    // These keep the two robots out of each other's way at the shooting spot.
    // TODO(tune): time both robots on the real field and adjust.
    /** Far robot leaves its start no earlier than this (partner uses the Alliance Wall Flower). */
    public static double FAR_GO_END_FLOWER_S = 3.5;
    /** Far robot leaves its start no earlier than this (partner uses the End Wall Flower lane). */
    public static double FAR_GO_ALLIANCE_FLOWER_S = 5.0;
    /** Near robot leaves its Alliance Wall Flower for the second shot no earlier than this. */
    public static double NEAR_RETURN_ALLIANCE_FLOWER_S = 11.5;
    /** Near robot leaves its End Wall Flower for the second shot no earlier than this. */
    public static double NEAR_RETURN_END_FLOWER_S = 11.0;
    /** If the Near robot is not on its way back by this time, it skips the second shot and parks. */
    public static double NEAR_SECOND_SHOT_LATEST_S = 20.0;

    private final Alliance alliance;
    private final StartSpot startSpot;
    private final FlowerSide flowerSide;

    private Follower follower;
    private final ElapsedTime autoClock = new ElapsedTime();
    private String phase = "waiting for START";

    private Pose start, shootSpot, flower, park;
    private Pose laneLow, laneMid, laneHigh, farApproach;

    protected BiobuzzAuto(Alliance alliance, StartSpot startSpot, FlowerSide flowerSide) {
        this.alliance = alliance;
        this.startSpot = startSpot;
        this.flowerSide = flowerSide;
    }

    private boolean usesEndFlower() {
        return flowerSide == FlowerSide.END_WALL;
    }

    private void buildPoses() {
        boolean blue = alliance == Alliance.BLUE;

        start     = AutoPoses.of(startSpot == StartSpot.NEAR ? AutoPoses.START_NEAR : AutoPoses.START_FAR, blue);
        shootSpot = AutoPoses.of(AutoPoses.SHOOT_SPOT, blue);
        flower    = AutoPoses.of(usesEndFlower() ? AutoPoses.END_FLOWER_INTAKE : AutoPoses.ALLIANCE_FLOWER_INTAKE, blue);
        park      = AutoPoses.of(usesEndFlower() ? AutoPoses.PARK_HIGH : AutoPoses.PARK_LOW, blue);

        laneLow     = AutoPoses.at(AutoPoses.LANE_LOW, 90, blue);
        laneMid     = AutoPoses.at(AutoPoses.LANE_MID, 90, blue);
        laneHigh    = AutoPoses.at(AutoPoses.LANE_HIGH, 90, blue);
        farApproach = AutoPoses.at(AutoPoses.FAR_APPROACH, 0, blue);
    }

    // ---------------- COMMAND HELPERS ----------------

    /** Drives straight through each pose in turn (one Pedro path per leg). */
    private Command driveThrough(Pose... poses) {
        List<Command> legs = new ArrayList<>();
        for (int i = 0; i + 1 < poses.length; i++) {
            Pose from = poses[i];
            Pose to = poses[i + 1];
            legs.add(follow(follower, line(from, to).linear(from, to)));
        }
        return sequential(legs.toArray(new Command[0]));
    }

    private Command setPhase(String name) {
        return instant(() -> phase = name);
    }

    /** Holds still on the shooting spot for SHOOT_MS. */
    private Command pretendShoot() {
        return sequential(
                setPhase("shooting (pretend)"),
                race(waitMs(SHOOT_MS), hold(follower, shootSpot)));
    }

    /** Holds still at the FLOWER for INTAKE_MS. */
    private Command pretendIntake() {
        return sequential(
                setPhase("intaking (pretend)"),
                race(waitMs(INTAKE_MS), hold(follower, flower)));
    }

    private Command waitForClock(String why, double seconds) {
        return sequential(setPhase(why), waitUntil(() -> autoClock.seconds() >= seconds));
    }

    // ---------------- ROUTES ----------------

    private Command spotToFlower() {
        return usesEndFlower()
                ? driveThrough(shootSpot, laneLow, laneHigh, flower)
                : driveThrough(shootSpot, flower);
    }

    private Command flowerToSpot() {
        return usesEndFlower()
                ? driveThrough(flower, laneHigh, laneLow, shootSpot)
                : driveThrough(flower, shootSpot);
    }

    private Command spotToPark() {
        return usesEndFlower()
                ? driveThrough(shootSpot, laneLow, laneHigh, park)
                : driveThrough(shootSpot, park);
    }

    private Command flowerToPark() {
        return driveThrough(flower, park);
    }

    private Command nearRoutine() {
        double returnAt = usesEndFlower() ? NEAR_RETURN_END_FLOWER_S : NEAR_RETURN_ALLIANCE_FLOWER_S;
        return sequential(
                pretendShoot(),                                     // preload, from the start
                setPhase("to flower"), spotToFlower(),
                pretendIntake(),
                waitForClock("waiting for partner to shoot", returnAt),
                conditional(
                        () -> autoClock.seconds() < NEAR_SECOND_SHOT_LATEST_S,
                        sequential(
                                setPhase("back to shooting spot"), flowerToSpot(),
                                pretendShoot(),                     // second shot
                                setPhase("to park"), spotToPark()),
                        sequential(
                                setPhase("out of time: to park"), flowerToPark())),
                setPhase("parked"));
    }

    private Command farRoutine() {
        double goAt = usesEndFlower() ? FAR_GO_END_FLOWER_S : FAR_GO_ALLIANCE_FLOWER_S;
        // With the End Wall Flower, our partner is at the alliance-wall flower, so use the lane.
        // With the Alliance Wall Flower, our partner is using the lane, so stay near the wall.
        Command toSpot = usesEndFlower()
                ? driveThrough(start, laneMid, laneLow, shootSpot)
                : driveThrough(start, farApproach, shootSpot);
        return sequential(
                waitForClock("waiting for partner to shoot", goAt),
                setPhase("to shooting spot"), toSpot,
                pretendShoot(),
                setPhase("to flower"), spotToFlower(),
                pretendIntake(),
                setPhase("to park"), flowerToPark(),
                setPhase("parked"));
    }

    // ---------------- OPMODE ----------------

    @Override
    public void init() {
        Scheduler.reset();
        buildPoses();
        follower = Constants.createfollower(hardwareMap);
        follower.setPose(start);
        follower.update();
    }

    @Override
    public void init_loop() {
        Autonomous info = getClass().getAnnotation(Autonomous.class);
        telemetry.addLine(">> " + (info != null ? info.name() : getClass().getSimpleName()) + " <<");
        telemetry.addData("Alliance", alliance);
        telemetry.addData("Start", "%s start", startSpot);
        telemetry.addData("Flower", flowerSide == FlowerSide.END_WALL
                ? "End Wall Flower (partner: Alliance Wall Flower)"
                : "Alliance Wall Flower (partner: End Wall Flower)");
        telemetry.addData("TeleOp after auto", TELEOP_NAME);
        telemetry.update();
    }

    @Override
    public void start() {
        autoClock.reset();
        schedule(startSpot == StartSpot.NEAR ? nearRoutine() : farRoutine());
    }

    @Override
    public void loop() {
        follower.update();
        Scheduler.execute();

        Pose pose = follower.pose();
        telemetry.addData("Time", "%.1f s", autoClock.seconds());
        telemetry.addData("Phase", phase);
        telemetry.addData("Pose", "x=%.1f y=%.1f h=%.1f deg",
                pose.x(), pose.y(), Math.toDegrees(pose.heading()));
        telemetry.update();
    }
}
