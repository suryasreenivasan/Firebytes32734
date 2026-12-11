package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.pedropathing.follower.Follower;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import com.pedropathing.math.Pose;
import static com.pedropathing.api.Paths.*;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

/**
 * Shared routine for the eight BIOBUZZ autos. Each OpMode (RedNearCenterFlower, ...)
 * only picks an alliance, a start spot and a flower; the route is built here.
 *
 * Route:
 *   1. Start -> shooting spot, then hold still to "shoot" the preload.
 *   2. Shooting spot -> flower, then hold still to "intake".
 *   3. (if SHOOT_AFTER_INTAKE) flower -> shooting spot, hold still to "shoot" again.
 *   4. Drive to park.
 *
 * Nothing on the shooter or intake runs yet: the holds are placeholders (waitMs) until
 * the turret, hood, flywheel and intake get auto commands.
 *
 * Picking an auto with your partner: each start spot has a "Wall Flower" and a
 * "Center Flower" version. Run the one that uses the OTHER flower from your partner.
 * Near + Center with Far + Wall stay on separate sides of the field; the swapped pair crosses on the first
 * leg, so use START_DELAY_MS if you need to let the partner go first.
 *
 * Every auto preselects our TeleOp (TELEOP_NAME), so when the auto ends the Driver Station
 * already has "Flywheel TeleOp" loaded: just press INIT and START for driver control.
 */
public abstract class BiobuzzAuto extends OpMode {

    /** Must match the name in FlywheelTeleOp's @TeleOp annotation exactly. */
    public static final String TELEOP_NAME = "Flywheel TeleOp";

    public enum Alliance { RED, BLUE }
    public enum StartSpot { NEAR, FAR }
    /** Which flower (and the shooting spot / park next to it) this auto uses. */
    public enum FlowerSide { WALL, CENTER }

    // ---------------- TIMING (all placeholders) ----------------
    /** Wait at the start before moving, to let the partner clear. TODO(tune) per match. */
    public static double START_DELAY_MS = 0;
    /** Pretend-shoot hold. Keep at 5000 or less. TODO: replace with real shooter commands. */
    public static double SHOOT_MS = 4000;
    /** Pretend-intake hold at the flower. TODO: replace with real intake commands. */
    public static double INTAKE_MS = 1500;
    /** Go back and shoot a second time after intaking. Set false to go straight to park. */
    public static boolean SHOOT_AFTER_INTAKE = true;

    private final Alliance alliance;
    private final StartSpot startSpot;
    private final FlowerSide flowerSide;

    private Follower follower;
    private Pose start, shoot, flower, park;

    protected BiobuzzAuto(Alliance alliance, StartSpot startSpot, FlowerSide flowerSide) {
        this.alliance = alliance;
        this.startSpot = startSpot;
        this.flowerSide = flowerSide;
    }

    private void buildPoses() {
        boolean blue = alliance == Alliance.BLUE;
        boolean wall = flowerSide == FlowerSide.WALL;

        start  = AutoPoses.of(startSpot == StartSpot.NEAR ? AutoPoses.START_NEAR : AutoPoses.START_FAR, blue);
        shoot  = AutoPoses.facingHive(wall ? AutoPoses.SHOOT_WALL : AutoPoses.SHOOT_CENTER, blue);
        flower = AutoPoses.of(wall ? AutoPoses.FLOWER_WALL : AutoPoses.FLOWER_CENTER, blue);
        park   = AutoPoses.of(wall ? AutoPoses.PARK_WALL : AutoPoses.PARK_CENTER, blue);
    }

    private static Path go(Pose from, Pose to) {
        return line(from, to).linear(from, to);
    }

    private Command autoRoutine() {
        Command secondShotThenPark = SHOOT_AFTER_INTAKE
                ? sequential(
                        follow(follower, go(flower, shoot)),
                        waitMs(SHOOT_MS),                     // pretend-shoot #2
                        follow(follower, go(shoot, park)))
                : follow(follower, go(flower, park));

        return sequential(
                waitMs(START_DELAY_MS),
                follow(follower, go(start, shoot)),
                waitMs(SHOOT_MS),                             // pretend-shoot preload
                follow(follower, go(shoot, flower)),
                waitMs(INTAKE_MS),                            // pretend-intake
                secondShotThenPark
        );
    }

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
        telemetry.addData("Flower", "%s flower (partner runs the other one)", flowerSide);
        telemetry.addData("TeleOp after auto", TELEOP_NAME);
        telemetry.addData("Second shot", SHOOT_AFTER_INTAKE);
        telemetry.addData("Start delay", "%.0f ms", START_DELAY_MS);
        telemetry.update();
    }

    @Override
    public void start() {
        schedule(autoRoutine());
    }

    @Override
    public void loop() {
        follower.update();
        Scheduler.execute();

        Pose pose = follower.pose();
        telemetry.addData("Pose", "x=%.1f y=%.1f h=%.1f deg",
                pose.x(), pose.y(), Math.toDegrees(pose.heading()));
        telemetry.update();
    }
}
