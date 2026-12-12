package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/**
 * Red alliance, Near start, Shared plan.
 * Use when our teammate also scores: they must run "Red Far Start - Shared".
 * We shoot 2 volleys using the Alliance Wall Flower.
 * Route and timings live in BiobuzzAuto; diagram in doc/AUTONOMOUS.md.
 */
@Autonomous(name = "Red Near Start - Shared (teammate scores too)", group = "Red", preselectTeleOp = BiobuzzAuto.TELEOP_NAME)
public class RedNearShared extends BiobuzzAuto {
    public RedNearShared() {
        super(Alliance.RED, StartSpot.NEAR, Plan.SHARED);
    }
}
