"""Generates doc/autos/*.svg and doc/AUTONOMOUS.md for the BIOBUZZ autos.

Coordinates mirror TeamCode/.../auto/AutoPoses.java (red side; blue = rotated 180 deg).
Usage (from the project folder): python doc/autos/gen_auto_docs.py .
Keep the numbers below in step with AutoPoses.java and BiobuzzAuto.java.
"""
import math
import os
import sys

FS = 141.5
HR = 8.843
AUD = (57.8, HR)
REAR = (59.0, FS - HR)
AF = (14.5, 47.4)
EF = (46.5, 127.5)
LL, LM, LH = (34, 28), (34, 72), (34, 110)
FA = (22, 36)
PL, PH = (HR, 96), (HR, 116)
FST = (HR, 72)

RED, BLUE = "#D93B3B", "#2F7BD8"
INK, MUTED, GRID = "#222222", "#6B6B6B", "#D9D9D9"

# Each step: (kind, points-or-point, text, time)
#   kind: drive | shoot | intake | wait
PLANS = {
    ("NEAR", "SOLO"): dict(start=AUD, steps=[
        ("shoot", AUD, "Shoot preload (volley 1) from shooting spot A", "0-3 s"),
        ("drive", [AUD, AF], "Drive to the Alliance Wall Flower", "3-5.5 s"),
        ("intake", AF, "Intake from the flower", "5.5-7 s"),
        ("drive", [AF, AUD], "Drive back to shooting spot A", "7-9.5 s"),
        ("shoot", AUD, "Shoot volley 2", "9.5-12.5 s"),
        ("drive", [AUD, LL, LH, EF], "Drive the lane to the End Wall Flower", "12.5-17 s"),
        ("intake", EF, "Intake from the flower", "17-18.5 s"),
        ("drive", [EF, REAR], "Slide over to shooting spot B", "18.5-19.5 s"),
        ("shoot", REAR, "Shoot volley 3", "19.5-22.5 s"),
        ("drive", [REAR, LH, PH], "Park in the top half of the loading zone", "22.5-25.5 s"),
    ]),
    ("FAR", "SOLO"): dict(start=FST, steps=[
        ("drive", [FST, FA, AUD], "Drive along the wall to shooting spot A", "0-2.5 s"),
        ("shoot", AUD, "Shoot preload (volley 1)", "2.5-5.5 s"),
        ("drive", [AUD, AF], "Drive to the Alliance Wall Flower", "5.5-8 s"),
        ("intake", AF, "Intake from the flower", "8-9.5 s"),
        ("drive", [AF, AUD], "Drive back to shooting spot A", "9.5-12 s"),
        ("shoot", AUD, "Shoot volley 2", "12-15 s"),
        ("drive", [AUD, LL, LH, EF], "Drive the lane to the End Wall Flower", "15-19.5 s"),
        ("intake", EF, "Intake from the flower", "19.5-21 s"),
        ("drive", [EF, REAR], "Slide over to shooting spot B", "21-22 s"),
        ("shoot", REAR, "Shoot volley 3", "22-25 s"),
        ("drive", [REAR, LH, PH], "Park in the top half of the loading zone", "25-28 s"),
    ]),
    ("NEAR", "SHARED"): dict(start=AUD, steps=[
        ("shoot", AUD, "Shoot preload (volley 1) from shooting spot A", "0-3 s"),
        ("drive", [AUD, AF], "Drive to the Alliance Wall Flower (teammate takes the spot)", "3-5.5 s"),
        ("intake", AF, "Intake from the flower", "5.5-7 s"),
        ("wait", AF, "Wait until 10.5 s while the teammate shoots", "7-10.5 s"),
        ("drive", [AF, AUD], "Drive back to shooting spot A", "10.5-13 s"),
        ("shoot", AUD, "Shoot volley 2", "13-16 s"),
        ("drive", [AUD, PL], "Park in the bottom half of the loading zone", "16-19 s"),
    ]),
    ("FAR", "SHARED"): dict(start=FST, steps=[
        ("wait", FST, "Wait until 3.5 s for the teammate to leave the spot", "0-3.5 s"),
        ("drive", [FST, LM, LL, AUD], "Drive the lane to shooting spot A", "3.5-6.5 s"),
        ("shoot", AUD, "Shoot preload (volley 1)", "6.5-9.5 s"),
        ("drive", [AUD, LL, LH, EF], "Drive the lane to the End Wall Flower", "9.5-14 s"),
        ("intake", EF, "Intake from the flower", "14-15.5 s"),
        ("drive", [EF, REAR], "Slide over to shooting spot B", "15.5-16.5 s"),
        ("shoot", REAR, "Shoot volley 2", "16.5-19.5 s"),
        ("drive", [REAR, LH, PH], "Park in the top half of the loading zone", "19.5-22.5 s"),
    ]),
}

# Pixel layout
K = 4.0          # px per inch
OX, OY = 20, 70  # field origin (top-left) in px
FW = FS * K
LIST_X = OX + FW + 30
W, H = int(LIST_X + 440), int(OY + FW + 40)


def rot(p, blue):
    return (FS - p[0], FS - p[1]) if blue else p


def px(p, blue):
    q = rot(p, blue)
    return (OX + q[0] * K, OY + (FS - q[1]) * K)


def rect_in(x1, y1, x2, y2, blue_rot, **attrs):
    a = px((x1, y2), blue_rot)
    b = px((x2, y1), blue_rot)
    x, y = min(a[0], b[0]), min(a[1], b[1])
    w, h = abs(b[0] - a[0]), abs(b[1] - a[1])
    extra = " ".join(f'{k.replace("_", "-")}="{v}"' for k, v in attrs.items())
    return f'<rect x="{x:.1f}" y="{y:.1f}" width="{w:.1f}" height="{h:.1f}" {extra}/>'


def hexagon(p):
    cx, cy = px(p, False)
    pts = " ".join(f"{cx + 9 * math.cos(math.pi / 3 * i):.1f},{cy + 9 * math.sin(math.pi / 3 * i):.1f}" for i in range(6))
    return f'<polygon points="{pts}" fill="#F4C542" stroke="#8A6200" stroke-width="1.2"/>'


def field_svg():
    s = [f'<rect x="{OX}" y="{OY}" width="{FW}" height="{FW}" fill="#F4F4F2" stroke="#444" stroke-width="1.5" rx="4"/>']
    for i in range(1, 6):
        v = OX + i * FW / 6
        s.append(f'<line x1="{v:.1f}" y1="{OY}" x2="{v:.1f}" y2="{OY + FW}" stroke="{GRID}"/>')
        h = OY + i * FW / 6
        s.append(f'<line x1="{OX}" y1="{h:.1f}" x2="{OX + FW}" y2="{h:.1f}" stroke="{GRID}"/>')
    mid = OX + FW / 2
    s.append(f'<line x1="{mid}" y1="{OY}" x2="{mid}" y2="{OY + FW}" stroke="#999" stroke-dasharray="6 5"/>')
    # loading zones and gardens
    s.append(rect_in(0, 94.3, 11.5, 117.9, False, fill=RED, fill_opacity="0.15", stroke=RED, stroke_width="2"))
    s.append(rect_in(130, 23.6, FS, 47.2, False, fill=BLUE, fill_opacity="0.15", stroke=BLUE, stroke_width="2"))
    s.append(rect_in(0, 0, 23.5, 2.4, False, fill=RED))
    s.append(rect_in(118, 139.1, FS, FS, False, fill=BLUE))
    # hive
    s.append(rect_in(45.9, 45.2, 95.9, 95.6, False, fill="#E6E6E3", stroke="#888", stroke_width="1.2", rx="3"))
    s.append(rect_in(47.5, 46.5, 68, 94.5, False, fill="none", stroke=RED, stroke_width="1.5", rx="3"))
    s.append(rect_in(73.6, 46.5, 94.3, 94.5, False, fill="none", stroke=BLUE, stroke_width="1.5", rx="3"))
    s.append(rect_in(49, 47, 66.5, 58, False, fill=RED, fill_opacity="0.35"))
    s.append(rect_in(75, 83.5, 92.9, 94, False, fill=BLUE, fill_opacity="0.35"))
    hc = px((70.75, 70.75), False)
    hb = px((70.75, 45.2), False)
    s.append(f'<text x="{hb[0]:.1f}" y="{hb[1] + 15:.1f}" text-anchor="middle" font-size="12" fill="{MUTED}">HIVE</text>')
    for f in [(46.5, 139.5), (138.9, 94.7), (2.4, 47.4), (94.1, 2.4)]:
        s.append(hexagon(f))
    # wall labels
    s.append(f'<text x="{OX + FW / 2:.1f}" y="{OY + FW + 18:.1f}" text-anchor="middle" font-size="12" fill="{MUTED}">audience wall</text>')
    s.append(f'<text x="{OX + FW / 2:.1f}" y="{OY - 7:.1f}" text-anchor="middle" font-size="12" fill="{MUTED}">rear wall</text>')
    return "\n".join(s)


def offset_poly(points, off):
    """Shift a polyline sideways by `off` px (to keep out-and-back legs apart)."""
    if off == 0:
        return points
    out = []
    for i, (x, y) in enumerate(points):
        a = points[max(i - 1, 0)]
        b = points[min(i + 1, len(points) - 1)]
        dx, dy = b[0] - a[0], b[1] - a[1]
        n = math.hypot(dx, dy) or 1
        out.append((x - dy / n * off, y + dx / n * off))
    return out


def badge(x, y, text, color, kind):
    fill = {"shoot": "#F28C28", "intake": "#2E9E5B", "wait": "#8C8C8C"}.get(kind, "#FFFFFF")
    tcol = "#FFFFFF" if kind in ("shoot", "intake", "wait") else color
    r = 11 if len(text) < 3 else 15
    return (f'<circle cx="{x:.1f}" cy="{y:.1f}" r="{r}" fill="{fill}" stroke="{color}" stroke-width="2"/>'
            f'<text x="{x:.1f}" y="{y + 4:.1f}" text-anchor="middle" font-size="12" font-weight="bold" fill="{tcol}">{text}</text>')


def route_svg(plan, blue, color, faded=False):
    s = []
    badges = []
    stop_badges = {}
    drive_n = 0
    for n, (kind, where, _text, _t) in enumerate(plan["steps"], start=1):
        if kind == "drive":
            pts = [px(p, blue) for p in where]
            pts = offset_poly(pts, 7 if drive_n % 2 else -7)
            frac = 0.3  # each leg's number sits 30% along its own direction
            drive_n += 1
            d = " ".join(f"{x:.1f},{y:.1f}" for x, y in pts)
            if faded:
                s.append(f'<polyline points="{d}" fill="none" stroke="#9A9A9A" stroke-width="2.5" stroke-dasharray="7 5" marker-end="url(#arrowGray)" stroke-linejoin="round"/>')
                continue
            s.append(f'<polyline points="{d}" fill="none" stroke="{color}" stroke-width="3.5" marker-end="url(#arrow{"B" if blue else "R"})" stroke-linejoin="round"/>')
            # number on the longest segment
            segs = list(zip(pts, pts[1:]))
            a, b = max(segs, key=lambda ab: math.dist(ab[0], ab[1]))
            badges.append(badge(a[0] + (b[0] - a[0]) * frac, a[1] + (b[1] - a[1]) * frac, str(n), color, "drive"))
        elif not faded:
            key = (round(where[0], 1), round(where[1], 1))
            stop_badges.setdefault(key, []).append((n, kind))
    for (x, y), items in stop_badges.items():
        cx, cy = px((x, y), blue)
        label = ",".join(str(n) for n, _ in items)
        badges.append(badge(cx, cy, label, color, items[0][1]))
    return "\n".join(s + badges)


def robot_box(p, blue, color):
    cx, cy = px(p, blue)
    w = 2 * HR * K
    return f'<rect x="{cx - w / 2:.1f}" y="{cy - w / 2:.1f}" width="{w:.1f}" height="{w:.1f}" rx="4" fill="{color}" fill-opacity="0.18" stroke="{color}" stroke-width="2"/>'


def step_list(plan, color, note):
    s = []
    y = OY + 4
    icons = {"drive": "Drive", "shoot": "Shoot", "intake": "Intake", "wait": "Wait"}
    for n, (kind, _w, text, t) in enumerate(plan["steps"], start=1):
        s.append(badge(LIST_X + 12, y + 8, str(n), color, kind))
        s.append(f'<text x="{LIST_X + 32}" y="{y + 7}" font-size="13" fill="{INK}">{text}</text>')
        s.append(f'<text x="{LIST_X + 32}" y="{y + 23}" font-size="11.5" fill="{MUTED}">{icons[kind]}, about {t}</text>')
        y += 36
    y += 6
    for line in note:
        s.append(f'<text x="{LIST_X}" y="{y}" font-size="12" fill="{MUTED}">{line}</text>')
        y += 17
    return "\n".join(s)


def legend(y):
    items = [("#FFFFFF", "drive (number = step)"), ("#F28C28", "shoot"), ("#2E9E5B", "intake"), ("#8C8C8C", "wait")]
    s, x = [], LIST_X
    for fill, label in items:
        s.append(f'<circle cx="{x + 7}" cy="{y}" r="7" fill="{fill}" stroke="#555" stroke-width="1.5"/>')
        s.append(f'<text x="{x + 19}" y="{y + 4}" font-size="11.5" fill="{MUTED}">{label}</text>')
        x += 32 + 6.3 * len(label)
    return "\n".join(s)


def make_svg(alliance, start, plan_name):
    blue = alliance == "Blue"
    color = BLUE if blue else RED
    plan = PLANS[(start.upper(), plan_name.upper())]
    title = f"{alliance} {start} Start - {plan_name}"
    sub = ("Teammate only leaves the wall and parks" if plan_name == "Solo"
           else f"Teammate runs {alliance} {'Far' if start == 'Near' else 'Near'} Start - Shared (gray)")
    parts = [f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}" font-family="Segoe UI, Helvetica, Arial, sans-serif">',
             f'<rect width="{W}" height="{H}" fill="#FFFFFF"/>',
             '<defs>'
             f'<marker id="arrowR" viewBox="0 0 10 10" refX="7" refY="5" markerWidth="4" markerHeight="4" orient="auto"><path d="M0,0 L10,5 L0,10 z" fill="{RED}"/></marker>'
             f'<marker id="arrowB" viewBox="0 0 10 10" refX="7" refY="5" markerWidth="4" markerHeight="4" orient="auto"><path d="M0,0 L10,5 L0,10 z" fill="{BLUE}"/></marker>'
             '<marker id="arrowGray" viewBox="0 0 10 10" refX="7" refY="5" markerWidth="4" markerHeight="4" orient="auto"><path d="M0,0 L10,5 L0,10 z" fill="#9A9A9A"/></marker>'
             '</defs>',
             f'<text x="{OX}" y="28" font-size="20" font-weight="bold" fill="{color}">{title}</text>',
             f'<text x="{OX}" y="50" font-size="13" fill="{MUTED}">{sub}</text>',
             field_svg()]
    if plan_name == "Shared":
        partner = PLANS[("FAR" if start == "Near" else "NEAR", "SHARED")]
        parts.append(robot_box(partner["start"], blue, "#9A9A9A"))
        parts.append(route_svg(partner, blue, "#9A9A9A", faded=True))
    else:
        cx, cy = px(PL, blue)
        parts.append(f'<rect x="{cx - HR * K:.1f}" y="{cy - HR * K:.1f}" width="{2 * HR * K:.1f}" height="{2 * HR * K:.1f}" rx="4" fill="none" stroke="#9A9A9A" stroke-width="2" stroke-dasharray="6 4"/>')
        tx = cx + (HR * K + 6) * (-1 if blue else 1)
        anchor = "end" if blue else "start"
        parts.append(f'<text x="{tx:.1f}" y="{cy + 4:.1f}" text-anchor="{anchor}" font-size="11.5" fill="{MUTED}">teammate parks</text>')
    parts.append(robot_box(plan["start"], blue, color))
    parts.append(route_svg(plan, blue, color))
    volleys = sum(1 for st in plan["steps"] if st[0] == "shoot")
    note = [f"{volleys} volleys. Times are estimates: tune on the field.",
            "Short on time? The robot skips its last volley and parks."]
    parts.append(step_list(plan, color, note))
    parts.append(legend(H - 22))
    parts.append("</svg>")
    return "\n".join(parts)


AUTOS = [(a, s, p) for a in ("Red", "Blue") for s in ("Near", "Far") for p in ("Solo", "Shared")]


def slug(a, s, p):
    return f"{a}-{s}-{p}".lower()


MD = """# Autonomous guide (BIOBUZZ)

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

{sections}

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
"""


def main(root):
    out = os.path.join(root, "doc", "autos")
    os.makedirs(out, exist_ok=True)
    sections = []
    for a, s, p in AUTOS:
        name = f"{a} {s} Start - {p}"
        with open(os.path.join(out, slug(a, s, p) + ".svg"), "w", encoding="utf-8", newline="\n") as f:
            f.write(make_svg(a, s, p))
        if p == "Solo":
            sections.append(f"## {a} {s} Start\n")
        sections.append(f"### {name}\n\n![{name}](autos/{slug(a, s, p)}.svg)\n")
    with open(os.path.join(root, "doc", "AUTONOMOUS.md"), "w", encoding="utf-8", newline="\n") as f:
        f.write(MD.replace("{sections}", "\n".join(sections)))
    print("wrote", len(AUTOS), "diagrams to", out)


if __name__ == "__main__":
    main(sys.argv[1])
