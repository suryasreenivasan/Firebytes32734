package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/**
 * Blue alliance, Far start, Center flower. The name below is what shows on the Driver Station.
 * Route and tuning live in BiobuzzAuto; Flywheel TeleOp is preselected for after auto.
 */
@Autonomous(name = "Blue Far Start - Center Flower", group = "Blue", preselectTeleOp = BiobuzzAuto.TELEOP_NAME)
public class BlueFarCenterFlower extends BiobuzzAuto {
    public BlueFarCenterFlower() {
        super(Alliance.BLUE, StartSpot.FAR, FlowerSide.CENTER);
    }
}
