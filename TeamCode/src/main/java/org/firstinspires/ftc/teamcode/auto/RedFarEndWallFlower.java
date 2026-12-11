package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/**
 * Red alliance, Far start, End Wall Flower. The name below is what shows on the Driver Station.
 * Route and tuning live in BiobuzzAuto; Flywheel TeleOp is preselected for after auto.
 */
@Autonomous(name = "Red Far Start - End Wall Flower", group = "Red", preselectTeleOp = BiobuzzAuto.TELEOP_NAME)
public class RedFarEndWallFlower extends BiobuzzAuto {
    public RedFarEndWallFlower() {
        super(Alliance.RED, StartSpot.FAR, FlowerSide.END_WALL);
    }
}
