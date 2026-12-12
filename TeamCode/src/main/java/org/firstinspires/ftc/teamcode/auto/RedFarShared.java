package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/**
 * Red alliance, Far start, Shared plan.
 * Use when our teammate also scores: they must run "Red Near Start - Shared".
 * We shoot 2 volleys using the End Wall Flower.
 * Route and timings live in BiobuzzAuto; diagram in doc/AUTONOMOUS.md.
 */
@Autonomous(name = "Red Far Start - Shared (teammate scores too)", group = "Red", preselectTeleOp = BiobuzzAuto.TELEOP_NAME)
public class RedFarShared extends BiobuzzAuto {
    public RedFarShared() {
        super(Alliance.RED, StartSpot.FAR, Plan.SHARED);
    }
}
