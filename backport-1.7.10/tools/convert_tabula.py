import json
import sys
import zipfile
from pathlib import Path


def read_tbl(path):
    with zipfile.ZipFile(path) as archive:
        return json.loads(archive.read("model.json"))


def convert_model(model):
    if model.get("projVersion", 0) >= 5:
        raise ValueError("Tabula projVersion 5 is not supported")
    bones = []
    root_origin = [0.0, 24.0, 0.0]
    bones.append({"name": "root", "pivot": root_origin, "rotation": [0.0, 0.0, 0.0], "cubes": []})

    def visit(cube, parent_name, parent_origin):
        scale = cube.get("scale", [1.0, 1.0, 1.0])
        position = cube.get("position", [0.0, 0.0, 0.0])
        if any(value == 0 for value in scale):
            raise ValueError("Zero scale in cube " + cube["name"])
        origin = [
            parent_origin[0] + position[0] / scale[0],
            parent_origin[1] - position[1] / scale[1],
            parent_origin[2] + position[2] / scale[2],
        ]
        source_rotation = cube.get("rotation", [0.0, 0.0, 0.0])
        rotation = [-source_rotation[0], -source_rotation[1], -source_rotation[2]]
        offset = cube.get("offset", [0.0, 0.0, 0.0])
        dimensions = cube["dimensions"]
        from_point = [
            origin[0] + offset[0],
            origin[1] - offset[1] - dimensions[1],
            origin[2] + offset[2],
        ]
        to_point = [
            origin[0] + offset[0] + dimensions[0],
            origin[1] - offset[1],
            origin[2] + offset[2] + dimensions[2],
        ]
        converted_cube = {
            "origin": [-to_point[0], from_point[1], from_point[2]],
            "size": dimensions,
            "uv": cube.get("txOffset", [0, 0]),
            "inflate": cube.get("mcScale", 0.0),
            "mirror": cube.get("txMirror", False),
        }
        bone = {
            "name": cube["name"],
            "parent": parent_name,
            "pivot": [-origin[0], origin[1], origin[2]],
            "rotation": rotation,
            "cubes": [converted_cube],
        }
        if cube.get("hidden", False):
            bone["neverRender"] = True
        bones.append(bone)
        for child in cube.get("children", []):
            visit(child, cube["name"], origin)

    for cube in model.get("cubes", []):
        visit(cube, "root", root_origin)
    geometry = {
        "format_version": "1.12.0",
        "minecraft:geometry": [
            {
                "description": {
                    "identifier": "geometry.iceandfire.fire_dragon",
                    "texture_width": model["textureWidth"],
                    "texture_height": model["textureHeight"],
                    "visible_bounds_width": 32,
                    "visible_bounds_height": 32,
                    "visible_bounds_offset": [0, 16, 0],
                },
                "bones": bones,
            }
        ],
    }
    signatures = {}
    rotations = {}

    def collect_signatures(cubes):
        for cube in cubes:
            signatures[cube["name"]] = (cube["dimensions"], cube.get("offset", [0.0, 0.0, 0.0]))
            collect_signatures(cube.get("children", []))

    collect_signatures(model.get("cubes", []))
    for bone in bones[1:]:
        rotations[bone["name"]] = bone["rotation"]
    return geometry, signatures, rotations


def subtract_base_rotations(rotations_by_pose, base_rotations):
    zero = [0.0, 0.0, 0.0]
    deltas = {}
    for pose, rotations in rotations_by_pose.items():
        deltas[pose] = {}
        for name, rotation in rotations.items():
            base = base_rotations.get(name, zero)
            deltas[pose][name] = [value - base[index] for index, value in enumerate(rotation)]
    return deltas


def pose_animation(rotations, loop=False, length=1.0):
    return {
        "animation_length": length,
        "loop": loop,
        "bones": {name: {"rotation": rotation} for name, rotation in rotations.items()},
    }


def sequence_animation(sequences, rotations_by_pose, frame_ticks=10, loop=False):
    length = frame_ticks * len(sequences) / 20.0
    bones = {}
    bone_names = set()
    for pose in sequences:
        bone_names.update(rotations_by_pose[pose])
    for name in sorted(bone_names):
        keyframes = {}
        for index, pose in enumerate(sequences):
            rotation = rotations_by_pose[pose].get(name, [0.0, 0.0, 0.0])
            keyframes[str(index * frame_ticks / 20.0)] = rotation
        keyframes[str(length)] = rotations_by_pose[sequences[0]].get(name, [0.0, 0.0, 0.0])
        bones[name] = {"rotation": keyframes}
    return {"animation_length": length, "loop": loop, "bones": bones}


def write_json(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, indent=2) + "\n")


def main():
    if len(sys.argv) != 3:
        raise SystemExit("Usage: convert_tabula.py <tbl-directory> <assets-directory>")
    input_dir = Path(sys.argv[1])
    assets_dir = Path(sys.argv[2])
    paths = sorted(input_dir.glob("*.tbl"))
    if not paths:
        raise SystemExit("No .tbl files found in " + str(input_dir))
    converted = {}
    signatures = {}
    rotations = {}
    for path in paths:
        pose = path.stem.replace("firedragon_", "", 1)
        geometry, pose_signatures, pose_rotations = convert_model(read_tbl(path))
        converted[pose] = geometry
        signatures[pose] = pose_signatures
        rotations[pose] = pose_rotations
    reference_pose = "base_male" if "base_male" in signatures else next(iter(signatures))
    reference = signatures[reference_pose]
    for pose, pose_signatures in signatures.items():
        if pose_signatures != reference:
            raise ValueError("Incompatible cube geometry in pose " + pose)
    for gender in ("male", "female"):
        pose = "base_" + gender
        if pose in converted:
            write_json(assets_dir / "geo" / ("fire_dragon_" + gender + ".geo.json"), converted[pose])
    sequences = {
        "walk": (["walk1", "walk2", "walk3", "walk4"], 10, True),
        "fly": (["flight1", "flight2", "flight3", "flight4", "flight5", "flight6"], 10, True),
        "swim": (["swim1", "swim2", "swim3", "swim4"], 10, True),
        "bite": (["bite1", "bite2", "bite3"], 5, False),
        "blast": (["attack_blast_charge1", "attack_blast_charge2", "attack_blast_charge3", "attack_blast_breath"], 10, False),
        "stream": (["attack_stream_charge1", "attack_stream_charge2", "attack_stream_charge3", "attack_stream_breath"], 10, False),
        "roar": (["roar1", "roar2", "roar3"], 5, False),
        "epic_roar": (["epic_roar1", "epic_roar2", "epic_roar3"], 5, False),
        "tail_whip": (["tail1", "tail2", "tail3"], 5, False),
        "wing_blast": (["wing_blast1", "wing_blast2", "wing_blast3", "wing_blast4", "wing_blast5", "wing_blast6", "wing_blast7"], 5, False),
        "grab": (["grab1", "grab2", "grab_shake1", "grab_shake2", "grab_shake3"], 5, False),
    }
    animation_count = 0
    for gender in ("male", "female"):
        base_pose = "base_" + gender
        if base_pose not in rotations:
            continue
        gender_rotations = subtract_base_rotations(rotations, rotations[base_pose])
        animations = {}
        for pose in ("ground", "hovering", "flying", "diving", "sitting", "sleeping", "swimming", "dead", "attack_tackle", "sitting_shoulder"):
            if pose in gender_rotations:
                animations["animation.fire_dragon." + pose] = pose_animation(gender_rotations[pose], pose not in ("dead", "attack_tackle"), 1.0)
        for pose_gender in ("male", "female"):
            pose = "base_" + pose_gender
            if pose in gender_rotations:
                animations["animation.fire_dragon.ground_" + pose_gender] = pose_animation(gender_rotations[pose], True, 1.0)
        for name, (poses, frame_ticks, loop) in sequences.items():
            present = [pose for pose in poses if pose in gender_rotations]
            if present:
                animations["animation.fire_dragon." + name] = sequence_animation(present, gender_rotations, frame_ticks, loop)
        write_json(assets_dir / "animations" / ("fire_dragon_" + gender + ".animation.json"), {"format_version": "1.8.0", "animations": animations})
        animation_count = len(animations)
    print("Converted %d poses, %d cubes, %d animations per gender" % (len(paths), len(reference), animation_count))


if __name__ == "__main__":
    main()
