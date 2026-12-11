package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/**
 * Red alliance, Near start, Center flower. The name below is what shows on the Driver Station.
 * Route and tuning live in BiobuzzAuto; Flywheel TeleOp is preselected for after auto.
 */
@Autonomous(name = "Red Near Start - Center Flower", group = "Red", preselectTeleOp = BiobuzzAuto.TELEOP_NAME)
public class RedNearCenterFlower extends BiobuzzAuto {
    public RedNearCenterFlower() {
        super(Alliance.RED, StartSpot.NEAR, FlowerSide.CENTER);
    }
}
