package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/**
 * Blue alliance, Far start, Shared plan.
 * Use when our teammate also scores: they must run "Blue Near Start - Shared".
 * We shoot 2 volleys using the End Wall Flower.
 * Route and timings live in BiobuzzAuto; diagram in doc/AUTONOMOUS.md.
 */
@Autonomous(name = "Blue Far Start - Shared (teammate scores too)", group = "Blue", preselectTeleOp = BiobuzzAuto.TELEOP_NAME)
public class BlueFarShared extends BiobuzzAuto {
    public BlueFarShared() {
        super(Alliance.BLUE, StartSpot.FAR, Plan.SHARED);
    }
}
