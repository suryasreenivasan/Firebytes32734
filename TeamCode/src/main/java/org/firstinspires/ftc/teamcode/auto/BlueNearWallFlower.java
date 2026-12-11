package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/**
 * Blue alliance, Near start, Wall flower. The name below is what shows on the Driver Station.
 * Route and tuning live in BiobuzzAuto; Flywheel TeleOp is preselected for after auto.
 */
@Autonomous(name = "Blue Near Start - Wall Flower", group = "Blue", preselectTeleOp = BiobuzzAuto.TELEOP_NAME)
public class BlueNearWallFlower extends BiobuzzAuto {
    public BlueNearWallFlower() {
        super(Alliance.BLUE, StartSpot.NEAR, FlowerSide.WALL);
    }
}
