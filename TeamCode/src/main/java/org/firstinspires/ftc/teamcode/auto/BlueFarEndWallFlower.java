package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/**
 * Blue alliance, Far start, End Wall Flower. The name below is what shows on the Driver Station.
 * Route and tuning live in BiobuzzAuto; Flywheel TeleOp is preselected for after auto.
 */
@Autonomous(name = "Blue Far Start - End Wall Flower", group = "Blue", preselectTeleOp = BiobuzzAuto.TELEOP_NAME)
public class BlueFarEndWallFlower extends BiobuzzAuto {
    public BlueFarEndWallFlower() {
        super(Alliance.BLUE, StartSpot.FAR, FlowerSide.END_WALL);
    }
}
