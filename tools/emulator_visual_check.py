"""Production-entry Android smoke gate. Not an S60 reference comparison."""
from itertools import combinations
import json
from pathlib import Path
import re

from PIL import Image, ImageChops

root = Path("build/emulator-frames")

def parse_frames(text):
    result = {}
    for line in text.splitlines():
        if not re.fullmatch(
            r"case=\d+ camera=\d+ opening=[01] wait=[01] head=\d+ heading=\d+ "
            r"queue=-?\d+ dirs=\d+ area=\d+ turns=\d+ turn=-?\d+ "
            r"turn_heading=\d+ triangles=\d+ lines=\d+ matrix=[0-9a-f]+ "
            r"intro=\d+ fbmode=\d+ history=[01] screen=\d+ grid=\d+ terrain=\d+ "
            r"holes=\d+ hole_faces=\d+ soft=\d+ hard=\d+ small=\d+ large=\d+ channel=\d+",
            line,
        ):
            continue
        frame = {k: int(v, 16 if k == "matrix" else 10)
                 for k, v in (token.split("=") for token in line.split())}
        result.setdefault(frame["case"], []).append(frame)
    return result

def committed_turn(initial, frames, turn):
    previous = initial["heading"]
    face = initial["head"] // initial["area"]
    expected = (previous + (turn if face == 1 else -turn)) % initial["dirs"]
    # The queue is consumed by Game.move. Require the corresponding heading
    # and a different cell, not merely the overlay disappearing.
    return next((f for f in frames
                 if f["opening"] == 0 and f["wait"] == 0 and
                 f["queue"] == 0 and f["turns"] == 1 and f["turn"] == turn and f["turn_heading"] == expected and
                 f["head"] != initial["head"]), None)

def assert_rendered_modes(frames):
    matrices = {}
    for case_id, mode in zip(range(4, 8), (0, 6, 7, 10)):
        cases = frames.get(case_id, ())
        assert cases and all(
            f["camera"] == mode and f["opening"] == 0 and f["triangles"] > 0
            for f in cases
        ), (case_id, mode, cases)
        captured = {f["matrix"] for f in cases}
        assert len(captured) == 1, (case_id, "deterministic camera changed", captured)
        matrices[mode] = next(iter(captured))
    assert len(set(matrices.values())) == 4, ("identical projection matrices", matrices)
    return matrices

def changed_fraction(a, b, channel_delta=20):
    assert a.size == b.size, (a.size, b.size)
    diff = ImageChops.difference(a, b)
    return sum(max(p) > channel_delta for p in diff.getdata()) / (a.width * a.height)

def main():
    frames = parse_frames((root / "state.txt").read_text())
    assert set(frames) == set(range(1, 32)), frames.keys()
    multi=(root/"multitouch.txt").read_text()
    passes=set(re.findall(r"^PASS scenario=([1-4]) entry=hud_dispatch distinct_ids=11,23$",multi,re.MULTILINE))
    assert passes==set("1234"),multi
    matrices = assert_rendered_modes(frames)
    assert all(f["opening"] == 1 and f["lines"] > 0 for f in frames[1]), frames[1]
    assert all(f["opening"] == 1 for f in frames[2]), frames[2]
    assert all(f["opening"] == 0 and f["triangles"] > 0 for f in frames[8]), frames[8]

    intro=frames[19]
    assert any(f["opening"]==1 and f["fbmode"]==2 and f["history"]==1 for f in intro),intro[-8:]
    assert any(f["opening"]==0 and f["fbmode"]==1 and f["history"]==0 for f in intro),intro[-8:]

    camera_tap = [f for f in frames[14] if f["opening"] == 0]
    assert camera_tap and camera_tap[0]["camera"] == 0 and any(
        f["camera"] == 6 and f["wait"] == 1 and f["turns"] == 0 for f in camera_tap[1:]
    ), ("camera gesture failed or consumed a turn", camera_tap)

    # Structural classification comes from the Android renderer, not pixel color.
    map_checks = {
        20: lambda f: f["dirs"]==6 and f["terrain"]==2,
        21: lambda f: f["terrain"]==7 and f["holes"]>0,
        22: lambda f: f["dirs"]==6 and f["terrain"]==7,
        23: lambda f: f["holes"]>0,
        24: lambda f: f["small"]>0 and f["large"]>0,
        25: lambda f: f["channel"]>1,
        26: lambda f: f["soft"]>0 and f["hard"]>0,
    }
    for case_id, check in map_checks.items():
        assert any(f["screen"]==1 and f["triangles"]>0 and check(f) for f in frames[case_id]),(case_id,frames[case_id])
    for case_id in range(27,32):
        assert all(f["screen"]==4 and f["triangles"]>0 for f in frames[case_id]),(case_id,frames[case_id])
    for case_id in (27,28,29):
        assert all(f["grid"]==64 and f["dirs"]==6 for f in frames[case_id]), (case_id,frames[case_id])
    assert all(f["dirs"]==4 for f in frames[30]),frames[30]
    assert all(f["terrain"]==7 for f in frames[31]),frames[31]

    controls = {}
    for case_id, face, dirs, camera, turn in (
        (9,1,4,None,-1), (10,0,4,7,1), (11,1,6,10,-1),
        (12,0,6,7,1), (13,1,6,10,-2),
    ):
        live=frames[case_id]
        initial=next((f for f in live if f["opening"]==0 and f["wait"]==1),None)
        assert initial, ("live game did not reach its ready state",case_id,live[-8:])
        assert initial["head"]//initial["area"]==face and initial["dirs"]==dirs, initial
        assert camera is None or initial["camera"]==camera, initial
        moved=committed_turn(initial,live[live.index(initial)+1:],turn)
        assert moved, ("turn was not consumed into gameplay",case_id,initial,live[-8:])
        controls[case_id]=dict(ready=initial,moved=moved)

    expected = {"opening-wireframe", "opening-transition", "curved-level17",
                "live-level03", "level03-moving", *(f"level01-intro-{i}" for i in (99,100,132,133)),
                "map-hex07","map-curve17","map-curve-hex20","map-boss36-holes",
                "object-energy01","object-channel23","object-walls03",
                "select-bonus06","select-level35","select-boss36","select-square01","select-curved20",
                *(f"level03-camera{i}" for i in range(5))}
    files = {f.stem: f for f in root.glob("*.png")}
    assert set(files) == expected, files.keys()
    metrics, regions = {}, {}
    for name, path in sorted(files.items()):
        with Image.open(path) as src:
            im = src.convert("RGB")
        w, h = im.size
        # This 720x1600 emulator layout puts PLAY controls below 66%; compare
        # the projected playfield without HUD text/buttons or status bar.
        region = im.crop((0, int(.025*h), w, int(.64*h)))
        regions[name] = region
        pixels = list(region.getdata())
        n = len(pixels)
        lit = sum(max(p) > 35 for p in pixels) / n
        sat = sum(max(p)-min(p) > 40 and max(p) > 70 for p in pixels) / n
        white = sum(min(p) > 100 and max(p)-min(p) < 35 for p in pixels) / n
        metrics[name] = dict(width=w, height=h, lit=lit, saturated=sat, white=white)
        if name == "opening-wireframe":
            assert white > .0001, (name, "wireframe absent", white)
        elif name == "opening-transition" or name.startswith("level01-intro-"):
            assert lit > .002, (name, "blank transition", lit)
        else:
            assert sat > .005, (name, "no colored playfield", sat)

    comparisons = {}
    # AUTO can legitimately match one of the four DAT-independent manual modes.
    for a, b in combinations(range(1, 5), 2):
        f = changed_fraction(regions[f"level03-camera{a}"], regions[f"level03-camera{b}"])
        assert f > .002, (a, b, "same playfield or difference confined to HUD", f)
        comparisons[f"{a}-{b}"] = f
    before, after = regions["live-level03"], regions["level03-moving"]
    # The wait card is an overlay. Leave it out of the moving-frame metric.
    limit = min(before.height, 800)
    box = (0,0,before.width,limit)
    movement = changed_fraction(before.crop(box), after.crop(box))
    assert movement > .002, ("live playfield did not visibly change", movement)
    (root / "metrics.json").write_text(json.dumps(
        dict(frames=metrics, camera_matrices=matrices, camera_pair_delta=comparisons,
             movement_delta=movement, controls=controls, 
             map_states={key: frames[key][-1] for key in range(20,32)}), indent=2))

if __name__ == "__main__":
    main()
