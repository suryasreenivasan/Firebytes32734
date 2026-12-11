package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/**
 * Red alliance, Near start, Alliance Wall Flower. The name below is what shows on the Driver Station.
 * Route and tuning live in BiobuzzAuto; Flywheel TeleOp is preselected for after auto.
 */
@Autonomous(name = "Red Near Start - Alliance Wall Flower", group = "Red", preselectTeleOp = BiobuzzAuto.TELEOP_NAME)
public class RedNearAllianceWallFlower extends BiobuzzAuto {
    public RedNearAllianceWallFlower() {
        super(Alliance.RED, StartSpot.NEAR, FlowerSide.ALLIANCE_WALL);
    }
}
