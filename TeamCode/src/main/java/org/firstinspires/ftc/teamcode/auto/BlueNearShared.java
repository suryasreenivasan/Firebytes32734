package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/**
 * Blue alliance, Near start, Shared plan.
 * Use when our teammate also scores: they must run "Blue Far Start - Shared".
 * We shoot 2 volleys using the Alliance Wall Flower.
 * Route and timings live in BiobuzzAuto; diagram in doc/AUTONOMOUS.md.
 */
@Autonomous(name = "Blue Near Start - Shared (teammate scores too)", group = "Blue", preselectTeleOp = BiobuzzAuto.TELEOP_NAME)
public class BlueNearShared extends BiobuzzAuto {
    public BlueNearShared() {
        super(Alliance.BLUE, StartSpot.NEAR, Plan.SHARED);
    }
}
