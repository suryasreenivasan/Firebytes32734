package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/**
 * Blue alliance, Near start, Alliance Wall Flower. The name below is what shows on the Driver Station.
 * Route and tuning live in BiobuzzAuto; Flywheel TeleOp is preselected for after auto.
 */
@Autonomous(name = "Blue Near Start - Alliance Wall Flower", group = "Blue", preselectTeleOp = BiobuzzAuto.TELEOP_NAME)
public class BlueNearAllianceWallFlower extends BiobuzzAuto {
    public BlueNearAllianceWallFlower() {
        super(Alliance.BLUE, StartSpot.NEAR, FlowerSide.ALLIANCE_WALL);
    }
}
