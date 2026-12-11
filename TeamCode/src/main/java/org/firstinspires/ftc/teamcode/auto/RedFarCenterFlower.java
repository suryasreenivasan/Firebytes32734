package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/**
 * Red alliance, Far start, Center flower. The name below is what shows on the Driver Station.
 * Route and tuning live in BiobuzzAuto; Flywheel TeleOp is preselected for after auto.
 */
@Autonomous(name = "Red Far Start - Center Flower", group = "Red", preselectTeleOp = BiobuzzAuto.TELEOP_NAME)
public class RedFarCenterFlower extends BiobuzzAuto {
    public RedFarCenterFlower() {
        super(Alliance.RED, StartSpot.FAR, FlowerSide.CENTER);
    }
}
