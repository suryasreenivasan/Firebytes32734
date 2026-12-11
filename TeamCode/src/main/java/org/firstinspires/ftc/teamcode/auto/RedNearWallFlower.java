package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/**
 * Red alliance, Near start, Wall flower. The name below is what shows on the Driver Station.
 * Route and tuning live in BiobuzzAuto; Flywheel TeleOp is preselected for after auto.
 */
@Autonomous(name = "Red Near Start - Wall Flower", group = "Red", preselectTeleOp = BiobuzzAuto.TELEOP_NAME)
public class RedNearWallFlower extends BiobuzzAuto {
    public RedNearWallFlower() {
        super(Alliance.RED, StartSpot.NEAR, FlowerSide.WALL);
    }
}
