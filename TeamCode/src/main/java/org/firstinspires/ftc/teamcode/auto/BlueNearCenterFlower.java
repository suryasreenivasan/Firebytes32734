package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/**
 * Blue alliance, Near start, Center flower. The name below is what shows on the Driver Station.
 * Route and tuning live in BiobuzzAuto; Flywheel TeleOp is preselected for after auto.
 */
@Autonomous(name = "Blue Near Start - Center Flower", group = "Blue", preselectTeleOp = BiobuzzAuto.TELEOP_NAME)
public class BlueNearCenterFlower extends BiobuzzAuto {
    public BlueNearCenterFlower() {
        super(Alliance.BLUE, StartSpot.NEAR, FlowerSide.CENTER);
    }
}
