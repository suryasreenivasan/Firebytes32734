
package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.ServoImplEx;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

@TeleOp(name = "Flywheel TeleOp", group = "TeleOp")
public class FlywheelTeleOp extends LinearOpMode {

    // ---------------- HARDWARE NAMES ----------------
    private static final String FRONT_LEFT_NAME  = "left_front_drive";
    private static final String FRONT_RIGHT_NAME = "right_front_drive";
    private static final String BACK_LEFT_NAME   = "left_back_drive";
    private static final String BACK_RIGHT_NAME  = "right_back_drive";
    private static final String INTAKE_NAME      = "intake";
    private static final String FLOWER_NAME      = "flower";
    private static final String TRANSFER_NAME    = "transfer";
    private static final String FLYWHEEL_NAME    = "flywheel";
    private static final String SERVO_NAME       = "servo";
    private static final String PINPOINT_NAME    = "pinpoint";

    // ---------------- FLYWHEEL ----------------
    private static final double TICKS_PER_REV = 28.0;
    private static final double MAX_RPM = 6000.0;

    public static double FLYWHEEL_P = 10.0;
    public static double FLYWHEEL_I = 3.0;
    public static double FLYWHEEL_D = 0.0;
    public static double FLYWHEEL_F = 12.0;

    private static final double RPM_STEP = 100.0;
    private static final double LOW_PRESET_RPM = 3000.0;
    private static final double HIGH_PRESET_RPM = 4500.0;
    private static final double DEFAULT_RPM = 3500.0;
    private static final double RPM_TOLERANCE = 100.0;

    // ---------------- OTHER MECHANISM POWERS ----------------
    private static final double TRANSFER_POWER = 1.0;
    private static final double FLOWER_POWER = 1.0;

    // ---------------- SERVO ----------------
    private static final double SERVO_ZERO_POSITION = 0.0;

    private static final double SERVO_RANGE_DEG = 300.0;
    private static final double SERVO_NORMAL_POSITION = 0.5;
    private ServoImplEx servo;
    //private static final double SERVO_RANGE_DEG = 300.0;  // full physical range of the servo (don't change)
    private static final double SERVO_MAX_DEG   = 70.0;   // your usable window: 0 to 70
    private static final boolean SERVO_REVERSED = true;   // flip to false if it goes the wrong way

    private static final double SERVO_ANGLE_A = 8.0;      // start position
    private static final double SERVO_ANGLE_B = 55.0;


    // ---------------- HARDWARE ----------------
    private DcMotor frontLeft, frontRight, backLeft, backRight;
    private DcMotor intake, flower, transfer;
    private DcMotorEx flywheel;
    //private Servo servo;

    // ---------------- HEADLESS (FIELD-CENTRIC) DRIVE ----------------
    // Headless: pushing the stick "forward" always drives away from the driver,
    // no matter which way the robot is facing. Uses the Pinpoint's built-in IMU.
    //   gamepad1 X = toggle headless on/off
    //   gamepad1 Y = reset heading (point the robot away from you, then press)
    private static final boolean HEADLESS_DEFAULT = true;
    private GoBildaPinpointDriver pinpoint;   // null if not found -> robot-centric only
    private boolean headless = HEADLESS_DEFAULT;
    private double headingOffset = 0.0;       // radians

    // ---------------- STATE ----------------
    private double targetRpm = DEFAULT_RPM;
    private boolean flywheelOn = false;
    private boolean transferOn = false;

    private boolean servoAtZero = false;

    // Previous button states for edge detection
    private boolean prevA, prevY, prevB;
    private boolean prevHeadlessToggle, prevHeadingReset;
    private boolean prevDpadUp, prevDpadDown;
    private boolean prevDpadLeft, prevDpadRight;

    @Override
    public void runOpMode() {

        initHardware();

        telemetry.addLine("Initialized - press PLAY");
        telemetry.update();

        waitForStart();

        // Whatever way the robot faces at PLAY is "forward" for headless mode
        resetHeading();

        while (opModeIsActive()) {
            drive();
            handleIntake();
            handleFlower();
            handleTransfer();
            handleFlywheel();
            handleServo();
            updateTelemetry();
        }

        stopAll();
    }

    // =====================================================================================
    // INIT
    // =====================================================================================

    private void initHardware() {

        frontLeft  = hardwareMap.get(DcMotor.class, FRONT_LEFT_NAME);
        frontRight = hardwareMap.get(DcMotor.class, FRONT_RIGHT_NAME);
        backLeft   = hardwareMap.get(DcMotor.class, BACK_LEFT_NAME);
        backRight  = hardwareMap.get(DcMotor.class, BACK_RIGHT_NAME);

        // Same directions as pedro/Constants.java
        frontLeft.setDirection(DcMotorSimple.Direction.FORWARD);
        frontRight.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.FORWARD);
        backRight.setDirection(DcMotorSimple.Direction.REVERSE);

        for (DcMotor m : new DcMotor[]{frontLeft, frontRight, backLeft, backRight}) {
            m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            m.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }

        intake   = hardwareMap.get(DcMotor.class, INTAKE_NAME);
        flower   = hardwareMap.get(DcMotor.class, FLOWER_NAME);
        transfer = hardwareMap.get(DcMotor.class, TRANSFER_NAME);

        for (DcMotor m : new DcMotor[]{intake, flower, transfer}) {
            m.setDirection(DcMotorSimple.Direction.FORWARD);
            m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            m.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }

        flywheel = hardwareMap.get(DcMotorEx.class, FLYWHEEL_NAME);
        flywheel.setDirection(DcMotorSimple.Direction.FORWARD);
        flywheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        flywheel.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        setFlywheelPIDF(FLYWHEEL_P, FLYWHEEL_I, FLYWHEEL_D, FLYWHEEL_F);

        // Pinpoint (heading for headless mode). If it's missing, fall back to normal driving.
        try {
            pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, PINPOINT_NAME);
        } catch (Exception e) {
            pinpoint = null;
            headless = false;
        }

        // Initialize servo
        //servo = hardwareMap.get(Servo.class, SERVO_NAME);
        //servo.setPosition(SERVO_ZERO_POSITION);
        //servoAtZero = true;
        // Initialize servo
        servo = hardwareMap.get(ServoImplEx.class, SERVO_NAME);

        // <-- ADD THIS LINE to match goBILDA's wide pulse range -->
        servo.setPwmRange(new PwmControl.PwmRange(500, 2500));
        setServoAngle(SERVO_ANGLE_A);
        //servo.setPosition(SERVO_ZERO_POSITION);
        servoAtZero = true;
    }

    private void setServoAngle(double degrees) {
        degrees = Range.clip(degrees, 0, SERVO_MAX_DEG);
        double physical = SERVO_REVERSED ? (SERVO_MAX_DEG - degrees) : degrees;
        servo.setPosition(physical / SERVO_RANGE_DEG);
    }

    // =====================================================================================
    // MECANUM DRIVE
    // =====================================================================================

    private void drive() {

        if (gamepad1.x && !prevHeadlessToggle && pinpoint != null) headless = !headless;
        if (gamepad1.y && !prevHeadingReset) resetHeading();
        prevHeadlessToggle = gamepad1.x;
        prevHeadingReset = gamepad1.y;

        double y  = -gamepad1.left_stick_y;
        double x  = gamepad1.left_stick_x;
        double rx = gamepad1.right_stick_x;

        if (headless) {
            // Rotate the stick input by the robot's heading so it's relative to the field
            double heading = getHeading();
            double rotX = x * Math.cos(-heading) - y * Math.sin(-heading);
            double rotY = x * Math.sin(-heading) + y * Math.cos(-heading);
            x = rotX;
            y = rotY;
        }

        x *= 1.1; // counteract imperfect strafing

        double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1.0);

        frontLeft.setPower((y + x + rx) / denominator);
        backLeft.setPower((y - x + rx) / denominator);
        frontRight.setPower((y - x - rx) / denominator);
        backRight.setPower((y + x - rx) / denominator);
    }

    /** Robot heading in radians (CCW positive), relative to the last reset. */
    private double getHeading() {
        if (pinpoint == null) return 0.0;
        pinpoint.update();
        return pinpoint.getPosition().getHeading(AngleUnit.RADIANS) - headingOffset;
    }

    /** Makes the robot's current facing direction "forward" for headless mode. */
    private void resetHeading() {
        if (pinpoint == null) return;
        pinpoint.update();
        headingOffset = pinpoint.getPosition().getHeading(AngleUnit.RADIANS);
    }

    // =====================================================================================
    // INTAKE / FLOWER / TRANSFER
    // =====================================================================================

    private void handleIntake() {
        intake.setPower(gamepad2.right_trigger - gamepad2.left_trigger);
    }

    private void handleFlower() {

        if (gamepad1.right_bumper) {
            flower.setPower(FLOWER_POWER);
        } else if (gamepad1.left_bumper) {
            flower.setPower(-FLOWER_POWER);
        } else {
            flower.setPower(0);
        }
    }

    private void handleTransfer() {

        if (gamepad2.y && !prevY) {
            transferOn = !transferOn;
        }

        prevY = gamepad2.y;

        if (transferOn) {
            transferOn();
        } else {
            transferOff();
        }
    }

    public void transferOn() {
        transferOn = true;
        transfer.setPower(TRANSFER_POWER);
    }

    public void transferOff() {
        transferOn = false;
        transfer.setPower(0);
    }

    // =====================================================================================
    // SERVO
    // =====================================================================================

    private void handleServo() {
        if (gamepad1.b && !prevB) {
            servoAtZero = !servoAtZero;
            setServoAngle(servoAtZero ? SERVO_ANGLE_A : SERVO_ANGLE_B);
        }
        prevB = gamepad1.b;
    }

    // =====================================================================================
    // FLYWHEEL
    // =====================================================================================

    private void handleFlywheel() {

        if (gamepad2.a && !prevA) flywheelOn = !flywheelOn;

        if (gamepad2.dpad_up && !prevDpadUp) targetRpm += RPM_STEP;
        if (gamepad2.dpad_down && !prevDpadDown) targetRpm -= RPM_STEP;
        if (gamepad2.dpad_right && !prevDpadRight) targetRpm = HIGH_PRESET_RPM;
        if (gamepad2.dpad_left && !prevDpadLeft) targetRpm = LOW_PRESET_RPM;

        targetRpm = Range.clip(targetRpm, 0, MAX_RPM);

        prevA = gamepad2.a;
        prevDpadUp = gamepad2.dpad_up;
        prevDpadDown = gamepad2.dpad_down;
        prevDpadLeft = gamepad2.dpad_left;
        prevDpadRight = gamepad2.dpad_right;

        if (flywheelOn) {
            setFlywheelRPM(targetRpm);
        } else {
            stopFlywheel();
        }
    }

    public void setFlywheelRPM(double rpm) {
        rpm = Range.clip(rpm, 0, MAX_RPM);
        flywheel.setVelocity(rpmToTicksPerSec(rpm));
    }

    public void setFlywheelVelocity(double ticksPerSecond) {
        flywheel.setVelocity(ticksPerSecond);
    }

    public void stopFlywheel() {
        flywheel.setVelocity(0);
        flywheel.setPower(0);
    }

    public double getFlywheelRPM() {
        return ticksPerSecToRpm(flywheel.getVelocity());
    }

    public boolean isFlywheelAtSpeed() {
        return flywheelOn &&
                Math.abs(getFlywheelRPM() - targetRpm) <= RPM_TOLERANCE;
    }

    public void setFlywheelPIDF(double p, double i, double d, double f) {
        flywheel.setPIDFCoefficients(
                DcMotor.RunMode.RUN_USING_ENCODER,
                new PIDFCoefficients(p, i, d, f)
        );
    }

    private static double rpmToTicksPerSec(double rpm) {
        return rpm * TICKS_PER_REV / 60.0;
    }

    private static double ticksPerSecToRpm(double ticksPerSec) {
        return ticksPerSec * 60.0 / TICKS_PER_REV;
    }

    // =====================================================================================
    // TELEMETRY / SHUTDOWN
    // =====================================================================================

    private void updateTelemetry() {

        PIDFCoefficients pidf =
                flywheel.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER);

        telemetry.addData("Drive Mode", pinpoint == null ? "ROBOT-CENTRIC (no pinpoint found)"
                : headless ? "HEADLESS (X to toggle, Y to reset)" : "ROBOT-CENTRIC (X to toggle)");
        if (pinpoint != null) {
            telemetry.addData("Heading (deg)", "%.1f", Math.toDegrees(getHeading()));
        }

        telemetry.addData("Flywheel", flywheelOn ? "ON" : "OFF");
        telemetry.addData("Target RPM", "%.0f", targetRpm);
        telemetry.addData("Actual RPM", "%.0f", getFlywheelRPM());

        telemetry.addData("Encoder Pos", flywheel.getCurrentPosition());
        telemetry.addData("Velocity (ticks/s)", "%.0f", flywheel.getVelocity());

        telemetry.addData("At Speed",
                isFlywheelAtSpeed() ? "YES - SHOOT" : "no");

        telemetry.addData("PIDF",
                "P=%.2f I=%.2f D=%.2f F=%.2f",
                pidf.p, pidf.i, pidf.d, pidf.f);

        telemetry.addData("Transfer", transferOn ? "ON" : "OFF");
        telemetry.addData("Servo Position",
                servoAtZero ? "ZERO" : "NORMAL");

        telemetry.addData("Intake Power", "%.2f", intake.getPower());
        telemetry.addData("Flower Power", "%.2f", flower.getPower());

        telemetry.update();
    }

    private void stopAll() {

        frontLeft.setPower(0);
        frontRight.setPower(0);
        backLeft.setPower(0);
        backRight.setPower(0);

        intake.setPower(0);
        flower.setPower(0);

        transferOff();
        stopFlywheel();
    }
}
