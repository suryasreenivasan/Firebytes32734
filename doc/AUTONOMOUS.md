# Autonomous guide (BIOBUZZ)

Eight autos: two for each start position. All of them **pretend** to shoot and intake (the robot
holds still) until the shooter and intake get auto commands. They all end in our LOADING ZONE
(PARK, 5 pts) and preselect **Flywheel TeleOp**, so after AUTO just press INIT and START.

## Which auto do I run?

| Our teammate can... | We start Near | We start Far | Teammate runs |
| --- | --- | --- | --- |
| only leave the wall and park | **Solo** (3 volleys) | **Solo** (3 volleys) | their own leave + park, ending in the bottom half of our loading zone |
| score too | **Shared** (2 volleys) | **Shared** (2 volleys) | the **Shared** auto for the other start |

Driver Station names: `<Red|Blue> <Near|Far> Start - Solo (teammate only parks)` and
`<Red|Blue> <Near|Far> Start - Shared (teammate scores too)`. The INIT screen repeats which auto
the teammate should run.

## Field key

* Field is 141.5 x 141.5 in (Pedro coordinates, origin bottom-left). Bottom = audience wall.
* Red owns the left half, blue the right half during AUTO (G402). Blue autos are the red ones
  rotated 180 degrees.
* **Shooting spot A**: against the wall right in front of our CELL that starts tipped up
  (red: audience wall at x = 57.8; blue: rear wall). **Start Near** is on spot A.
* **Shooting spot B**: against the opposite wall in front of our other CELL, right next to the
  End Wall Flower (red: rear wall; blue: audience wall).
* **Start Far**: on our alliance wall, between the alliance-wall FLOWER and the LOADING ZONE (red y = 72).
* **Alliance Wall Flower**: the FLOWER on our alliance wall. **End Wall Flower**: our FLOWER on the
  end wall past the HIVE (red: rear wall, blue: audience wall).
* A robot can hold at most 4 balls (G407), so every intake comes right after a volley.

## How the plans work

**Solo**: our robot works both of our FLOWERS. Volley 1 is the preload from shooting spot A,
volley 2 after the Alliance Wall Flower, volley 3 after the End Wall Flower from shooting spot B
(intake and shoot in the same corner, like the KUDOS 15229 auto). We park in the top half of the
loading zone and leave the bottom half for our teammate.

**Shared**: both robots score. Near shoots first and goes to the Alliance Wall Flower; Far waits
until 3.5 s, takes shooting spot A, then heads up the lane to the End Wall Flower and shoots
again from the rear wall. Near comes back for its second volley at 10.5 s, once Far has left.

## Red Near Start

### Red Near Start - Solo

![Red Near Start - Solo](autos/red-near-solo.svg)

### Red Near Start - Shared

![Red Near Start - Shared](autos/red-near-shared.svg)

## Red Far Start

### Red Far Start - Solo

![Red Far Start - Solo](autos/red-far-solo.svg)

### Red Far Start - Shared

![Red Far Start - Shared](autos/red-far-shared.svg)

## Blue Near Start

### Blue Near Start - Solo

![Blue Near Start - Solo](autos/blue-near-solo.svg)

### Blue Near Start - Shared

![Blue Near Start - Shared](autos/blue-near-shared.svg)

## Blue Far Start

### Blue Far Start - Solo

![Blue Far Start - Solo](autos/blue-far-solo.svg)

### Blue Far Start - Shared

![Blue Far Start - Shared](autos/blue-far-shared.svg)


## Tuning

All positions are in `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/auto/AutoPoses.java`
and all times in `BiobuzzAuto.java` (each marked TODO). Check first:

1. The intake side (assumed front) and how close to stop at each FLOWER.
2. The shooting spots line up with the CELL openings.
3. Hold times (`SHOOT_MS` = 3 s, `INTAKE_MS` = 1.5 s) once real shooting is added.
4. The Shared turn-taking times (`SHARED_FAR_GO_S`, `SHARED_NEAR_RETURN_S`) with both robots on the field.
5. In Solo, our teammate's route is unknown: make sure it stays clear of ours.

After changing positions or times, update the numbers at the top of `doc/autos/gen_auto_docs.py`
to match and redraw the diagrams with `python doc/autos/gen_auto_docs.py .` (run from the
project folder).
