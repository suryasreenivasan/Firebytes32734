package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/**
 * Blue alliance, Far start, Solo plan.
 * Use when our teammate can only leave the wall and park. We shoot 3 volleys from both
 * of our flowers and park in the top half of the loading zone.
 * Route and timings live in BiobuzzAuto; diagram in doc/AUTONOMOUS.md.
 */
@Autonomous(name = "Blue Far Start - Solo (teammate only parks)", group = "Blue", preselectTeleOp = BiobuzzAuto.TELEOP_NAME)
public class BlueFarSolo extends BiobuzzAuto {
    public BlueFarSolo() {
        super(Alliance.BLUE, StartSpot.FAR, Plan.SOLO);
    }
}
