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
 * Shared code for the eight BIOBUZZ autos. Each OpMode only picks an alliance, a start
 * spot and a plan; the routes are built here from {@link AutoPoses}.
 * The full guide with a diagram of every auto is in doc/AUTONOMOUS.md.
 *
 * Two plans for every start spot:
 *
 * Shooting spot A is against the wall in front of our CELL that starts tipped up (red: audience
 * wall). Shooting spot B is against the opposite wall next to the End Wall Flower.
 *
 *   SOLO   - our teammate only leaves the wall and parks, so we work our whole side:
 *              volley 1: preload, from shooting spot A
 *              volley 2: intake at the Alliance Wall Flower, shoot from spot A
 *              volley 3: intake at the End Wall Flower, shoot from spot B
 *              park in the top half of our LOADING ZONE (teammate gets the bottom half)
 *
 *   SHARED - our teammate also scores. Run SHARED on BOTH robots:
 *              Near takes the Alliance Wall Flower, parks in the bottom half
 *              Far  takes the End Wall Flower, parks in the top half
 *              each robot shoots twice; they take turns at spot A (Far shoots its
 *              second volley from spot B),
 *              timed on the AUTO clock
 *
 * A robot may hold at most 4 balls (G407), so every intake comes right after a volley.
 * If the clock runs short, the robot skips its last volley and goes straight to park.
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
    public enum Plan {
        /** Teammate only leaves and parks; we score from both of our FLOWERS. */
        SOLO,
        /** Teammate scores too; Near uses the Alliance Wall Flower, Far the End Wall Flower. */
        SHARED
    }

    // ---------------- HOLD TIMES (placeholders) ----------------
    /** Pretend-shoot hold. TODO: replace with real turret/flywheel/transfer commands. */
    public static double SHOOT_MS = 3000;
    /** Pretend-intake hold at a FLOWER. TODO: replace with real intake commands. */
    public static double INTAKE_MS = 1500;

    // ---------------- CLOCK TIMES (seconds into AUTO) ----------------
    // TODO(tune): time the robot on the real field and adjust these.
    /** SOLO: only start volley 3 (End Wall Flower) if we're done with volley 2 by now. */
    public static double SOLO_VOLLEY3_LATEST_S = 17.0;
    /** SHARED Far: leave the start no earlier than this, once Near has left the shooting spot. */
    public static double SHARED_FAR_GO_S = 3.5;
    /** SHARED Near: leave the flower for the second volley no earlier than this (Far has shot and left). */
    public static double SHARED_NEAR_RETURN_S = 10.5;
    /** SHARED Near: skip the second volley if we can't start back by this time. */
    public static double SHARED_NEAR_VOLLEY2_LATEST_S = 20.0;
    /** SHARED Far: skip the second volley if we're not done intaking by this time. */
    public static double SHARED_FAR_VOLLEY2_LATEST_S = 23.0;

    private final Alliance alliance;
    private final StartSpot startSpot;
    private final Plan plan;

    private Follower follower;
    private final ElapsedTime autoClock = new ElapsedTime();
    private String phase = "waiting for START";
    private int volleys = 0;

    private Pose start, spotA, spotB, allianceFlower, endFlower, parkLow, parkHigh;
    private Pose laneLow, laneMid, laneHigh, farApproach;

    protected BiobuzzAuto(Alliance alliance, StartSpot startSpot, Plan plan) {
        this.alliance = alliance;
        this.startSpot = startSpot;
        this.plan = plan;
    }

    private void buildPoses() {
        boolean blue = alliance == Alliance.BLUE;

        start          = AutoPoses.of(startSpot == StartSpot.NEAR ? AutoPoses.START_NEAR : AutoPoses.START_FAR, blue);
        spotA          = AutoPoses.of(AutoPoses.SHOOT_SPOT_A, blue);
        spotB          = AutoPoses.of(AutoPoses.SHOOT_SPOT_B, blue);
        allianceFlower = AutoPoses.of(AutoPoses.ALLIANCE_FLOWER_INTAKE, blue);
        endFlower      = AutoPoses.of(AutoPoses.END_FLOWER_INTAKE, blue);
        parkLow        = AutoPoses.of(AutoPoses.PARK_LOW, blue);
        parkHigh       = AutoPoses.of(AutoPoses.PARK_HIGH, blue);

        laneLow     = AutoPoses.at(AutoPoses.LANE_LOW, 90, blue);
        laneMid     = AutoPoses.at(AutoPoses.LANE_MID, 90, blue);
        laneHigh    = AutoPoses.at(AutoPoses.LANE_HIGH, 90, blue);
        farApproach = AutoPoses.at(AutoPoses.FAR_APPROACH, 0, blue);
    }

    // ---------------- BUILDING BLOCKS ----------------

    /** Drives straight through each pose in turn (one Pedro path per leg). */
    private Command drive(String label, Pose... poses) {
        List<Command> legs = new ArrayList<>();
        legs.add(setPhase(label));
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

    /** Holds still at a shooting spot for SHOOT_MS and counts the volley. */
    private Command shoot(Pose spot) {
        return sequential(
                instant(() -> { volleys++; phase = "shooting volley " + volleys + " (pretend)"; }),
                race(waitMs(SHOOT_MS), hold(follower, spot)));
    }

    /** Holds still at a FLOWER for INTAKE_MS. */
    private Command intake(Pose flower) {
        return sequential(
                setPhase("intaking at flower (pretend)"),
                race(waitMs(INTAKE_MS), hold(follower, flower)));
    }

    private Command waitForClock(String why, double seconds) {
        return sequential(setPhase(why), waitUntil(() -> autoClock.seconds() >= seconds));
    }

    private Command ifTimeLeft(double latestSeconds, Command thenDo, Command otherwise) {
        return conditional(() -> autoClock.seconds() < latestSeconds, thenDo, otherwise);
    }

    // ---------------- PLANS ----------------

    private Command soloRoutine() {
        Command firstVolley = startSpot == StartSpot.NEAR
                ? shoot(spotA)                                          // Near starts on spot A
                : sequential(drive("to shooting spot A", start, farApproach, spotA),
                             shoot(spotA));
        return sequential(
                firstVolley,                                                     // volley 1: preload
                drive("to alliance wall flower", spotA, allianceFlower),
                intake(allianceFlower),
                drive("back to shooting spot A", allianceFlower, spotA),
                shoot(spotA),                                            // volley 2
                ifTimeLeft(SOLO_VOLLEY3_LATEST_S,
                        sequential(
                                drive("to end wall flower", spotA, laneLow, laneHigh, endFlower),
                                intake(endFlower),
                                drive("to shooting spot B", endFlower, spotB),
                                shoot(spotB),                                // volley 3
                                drive("to park", spotB, laneHigh, parkHigh)),
                        drive("out of time: to park", spotA, laneLow, laneHigh, parkHigh)),
                setPhase("parked"));
    }

    private Command sharedNearRoutine() {
        return sequential(
                shoot(spotA),                                            // volley 1: preload
                drive("to alliance wall flower", spotA, allianceFlower),
                intake(allianceFlower),
                waitForClock("waiting for teammate to shoot", SHARED_NEAR_RETURN_S),
                ifTimeLeft(SHARED_NEAR_VOLLEY2_LATEST_S,
                        sequential(
                                drive("back to shooting spot A", allianceFlower, spotA),
                                shoot(spotA),                            // volley 2
                                drive("to park", spotA, parkLow)),
                        drive("out of time: to park", allianceFlower, parkLow)),
                setPhase("parked"));
    }

    private Command sharedFarRoutine() {
        return sequential(
                waitForClock("waiting for teammate to shoot", SHARED_FAR_GO_S),
                drive("to shooting spot A", start, laneMid, laneLow, spotA),
                shoot(spotA),                                            // volley 1: preload
                drive("to end wall flower", spotA, laneLow, laneHigh, endFlower),
                intake(endFlower),
                ifTimeLeft(SHARED_FAR_VOLLEY2_LATEST_S,
                        sequential(
                                drive("to shooting spot B", endFlower, spotB),
                                shoot(spotB),                                // volley 2
                                drive("to park", spotB, laneHigh, parkHigh)),
                        drive("out of time: to park", endFlower, parkHigh)),
                setPhase("parked"));
    }

    private Command routine() {
        if (plan == Plan.SOLO) return soloRoutine();
        return startSpot == StartSpot.NEAR ? sharedNearRoutine() : sharedFarRoutine();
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
        if (plan == Plan.SOLO) {
            telemetry.addData("Plan", "SOLO: 3 volleys, both flowers");
            telemetry.addData("Teammate", "just leave the wall and park (bottom of loading zone)");
        } else {
            telemetry.addData("Plan", "SHARED: 2 volleys, %s",
                    startSpot == StartSpot.NEAR ? "Alliance Wall Flower" : "End Wall Flower");
            telemetry.addData("Teammate", "must run the %s %s Start - Shared auto",
                    alliance == Alliance.RED ? "Red" : "Blue",
                    startSpot == StartSpot.NEAR ? "Far" : "Near");
        }
        telemetry.addData("TeleOp after auto", TELEOP_NAME);
        telemetry.update();
    }

    @Override
    public void start() {
        autoClock.reset();
        schedule(routine());
    }

    @Override
    public void loop() {
        follower.update();
        Scheduler.execute();

        Pose pose = follower.pose();
        telemetry.addData("Time", "%.1f s", autoClock.seconds());
        telemetry.addData("Phase", phase);
        telemetry.addData("Volleys", volleys);
        telemetry.addData("Pose", "x=%.1f y=%.1f h=%.1f deg",
                pose.x(), pose.y(), Math.toDegrees(pose.heading()));
        telemetry.update();
    }
}
