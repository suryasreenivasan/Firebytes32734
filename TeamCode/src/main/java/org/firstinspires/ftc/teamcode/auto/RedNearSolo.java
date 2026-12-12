package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/**
 * Red alliance, Near start, Solo plan.
 * Use when our teammate can only leave the wall and park. We shoot 3 volleys from both
 * of our flowers and park in the top half of the loading zone.
 * Route and timings live in BiobuzzAuto; diagram in doc/AUTONOMOUS.md.
 */
@Autonomous(name = "Red Near Start - Solo (teammate only parks)", group = "Red", preselectTeleOp = BiobuzzAuto.TELEOP_NAME)
public class RedNearSolo extends BiobuzzAuto {
    public RedNearSolo() {
        super(Alliance.RED, StartSpot.NEAR, Plan.SOLO);
    }
}
