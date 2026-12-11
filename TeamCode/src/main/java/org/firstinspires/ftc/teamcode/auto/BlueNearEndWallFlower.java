package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/**
 * Blue alliance, Near start, End Wall Flower. The name below is what shows on the Driver Station.
 * Route and tuning live in BiobuzzAuto; Flywheel TeleOp is preselected for after auto.
 */
@Autonomous(name = "Blue Near Start - End Wall Flower", group = "Blue", preselectTeleOp = BiobuzzAuto.TELEOP_NAME)
public class BlueNearEndWallFlower extends BiobuzzAuto {
    public BlueNearEndWallFlower() {
        super(Alliance.BLUE, StartSpot.NEAR, FlowerSide.END_WALL);
    }
}
