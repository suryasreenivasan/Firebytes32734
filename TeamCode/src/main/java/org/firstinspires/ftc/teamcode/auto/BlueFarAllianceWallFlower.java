package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/**
 * Blue alliance, Far start, Alliance Wall Flower. The name below is what shows on the Driver Station.
 * Route and tuning live in BiobuzzAuto; Flywheel TeleOp is preselected for after auto.
 */
@Autonomous(name = "Blue Far Start - Alliance Wall Flower", group = "Blue", preselectTeleOp = BiobuzzAuto.TELEOP_NAME)
public class BlueFarAllianceWallFlower extends BiobuzzAuto {
    public BlueFarAllianceWallFlower() {
        super(Alliance.BLUE, StartSpot.FAR, FlowerSide.ALLIANCE_WALL);
    }
}
