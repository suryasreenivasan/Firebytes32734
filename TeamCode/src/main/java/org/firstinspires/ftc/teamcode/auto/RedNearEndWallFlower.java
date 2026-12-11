package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/**
 * Red alliance, Near start, End Wall Flower. The name below is what shows on the Driver Station.
 * Route and tuning live in BiobuzzAuto; Flywheel TeleOp is preselected for after auto.
 */
@Autonomous(name = "Red Near Start - End Wall Flower", group = "Red", preselectTeleOp = BiobuzzAuto.TELEOP_NAME)
public class RedNearEndWallFlower extends BiobuzzAuto {
    public RedNearEndWallFlower() {
        super(Alliance.RED, StartSpot.NEAR, FlowerSide.END_WALL);
    }
}
