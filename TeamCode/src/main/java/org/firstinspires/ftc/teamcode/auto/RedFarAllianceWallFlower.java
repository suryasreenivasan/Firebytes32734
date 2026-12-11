package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/**
 * Red alliance, Far start, Alliance Wall Flower. The name below is what shows on the Driver Station.
 * Route and tuning live in BiobuzzAuto; Flywheel TeleOp is preselected for after auto.
 */
@Autonomous(name = "Red Far Start - Alliance Wall Flower", group = "Red", preselectTeleOp = BiobuzzAuto.TELEOP_NAME)
public class RedFarAllianceWallFlower extends BiobuzzAuto {
    public RedFarAllianceWallFlower() {
        super(Alliance.RED, StartSpot.FAR, FlowerSide.ALLIANCE_WALL);
    }
}
