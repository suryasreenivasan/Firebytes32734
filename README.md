# Firebytes #32734 — Robot Code

Robot code for **Firebytes**, *FIRST* Tech Challenge team **#32734** from BASIS Phoenix, for the 2026–2027 **BIOBUZZ** season.

🌐 [firebytes32734.com](https://firebytes32734.com)

This is an Android Studio project built on the official FTC SDK (v12.0) with [Pedro Pathing](https://pedropathing.com) for autonomous path following. All of our code is in `TeamCode/`.

## What's in here

| File | What it does |
| --- | --- |
| `FlywheelTeleOp.java` | **Flywheel TeleOp**, the driver-controlled OpMode: mecanum drive, intake, flower, transfer, a velocity-controlled flywheel shooter and an angle servo |
| `Auto.java` | Autonomous OpMode: follows a Pedro path from the start position to the park position |
| `auto/` | **The 8 BIOBUZZ autos** (Solo and Shared for Red/Blue, Near/Far): see [doc/AUTONOMOUS.md](doc/AUTONOMOUS.md) for which one to run and a diagram of each |
| `pedro/Constants.java` | Pedro Pathing setup: drivetrain motors, goBILDA Pinpoint odometry (4-bar pods) and follower tuning |
| `pedro/Tuning.java`, `pedro/procedures/` | Pedro tuning OpModes (localization, drive and follower tests) |

## Driver controls (Flywheel TeleOp)

**Gamepad 1 — driver**

| Control | Action |
| --- | --- |
| Left stick | Drive forward/back and strafe |
| Right stick X | Turn |
| Right bumper / left bumper (hold) | Flower forward / reverse |
| B | Toggle servo between its two angles (8° and 55°) |

**Gamepad 2 — operator**

| Control | Action |
| --- | --- |
| Right trigger / left trigger | Intake in / out |
| Y | Toggle transfer on/off |
| A | Toggle flywheel on/off |
| D-pad up / down | Flywheel speed +100 / −100 RPM |
| D-pad right / left | Flywheel preset: high (4500 RPM) / low (3000 RPM) |

The flywheel starts at 3500 RPM. Telemetry shows whether it is at speed (within 100 RPM of the target).

## Hardware configuration

The names in the Robot Controller configuration must match these exactly:

| Device | Config name |
| --- | --- |
| Drive motors | `left_front_drive`, `right_front_drive`, `left_back_drive`, `right_back_drive` |
| Intake motor | `intake` |
| Flower motor | `flower` |
| Transfer motor | `transfer` |
| Flywheel motor (goBILDA 6000 RPM, 1:1) | `flywheel` |
| Angle servo (goBILDA, 500–2500 µs) | `servo` |
| goBILDA Pinpoint odometry computer | `pinpoint` |

## Autonomous

`Auto` starts the robot at **start C** (8.8, 8.8, 90°) and follows a straight line to the park pose (23.6, 8.8, 90°). To start from **start F** (82.5, 8.8, 90°) instead, change `startC` to `startF` in the two places marked `//Change C or F` in `Auto.java`.

## Getting started

1. Install the latest Android Studio (Narwhal 3 Feature Drop or newer).
2. Open **File → New → Project from Version Control** and paste `https://github.com/suryasreenivasan/Firebytes32734`.
3. Let Gradle sync, connect to the Control Hub, and run **TeamCode**.

If you're tuning Pedro Pathing, follow the [Pedro Pathing docs](https://pedropathing.com) and update the values in `pedro/Constants.java`.

## About the FTC SDK

Everything outside `TeamCode/` comes from the official FTC SDK. The SDK's original README, with release notes and documentation links, is in [`doc/FTC_SDK_README.md`](doc/FTC_SDK_README.md). See `LICENSE` for licensing.
