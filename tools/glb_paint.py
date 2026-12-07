#!/usr/bin/env python3
"""Bakes one plain colour into every material of an untextured .glb, so the file itself is not a
grey-white model (Tripo Smart Mesh exports come with baseColorFactor 0.8 grey and no texture).
Only the JSON chunk is rewritten; the geometry is copied byte for byte. No dependencies.

usage: python tools/glb_paint.py in.glb out.glb R G B [--metal] [--rough 0.4]
       (R G B are 0–1, the same numbers as LabColor in the app)
"""
import json
import struct
import sys


def paint(src, dst, rgb, metal=False, rough=None):
    data = open(src, "rb").read()
    magic, version, _ = struct.unpack_from("<4sII", data, 0)
    if magic != b"glTF":
        raise SystemExit(f"{src}: not a .glb")
    chunks, offset = [], 12
    while offset < len(data):
        length, kind = struct.unpack_from("<II", data, offset)
        chunks.append((kind, data[offset + 8:offset + 8 + length]))
        offset += 8 + length
    doc = json.loads(chunks[0][1])
    materials = doc.setdefault("materials", [])
    if not materials:
        materials.append({"name": "plain"})
        for mesh in doc.get("meshes", []):
            for primitive in mesh.get("primitives", []):
                primitive["material"] = 0
    for material in materials:
        pbr = material.setdefault("pbrMetallicRoughness", {})
        if "baseColorTexture" in pbr:
            raise SystemExit(f"{src}: has a colour texture, not painting over it")
        pbr["baseColorFactor"] = [round(float(c), 4) for c in rgb] + [1.0]
        pbr["metallicFactor"] = 0.85 if metal else 0.0
        pbr["roughnessFactor"] = rough if rough is not None else (0.42 if metal else 0.3)
    text = json.dumps(doc, separators=(",", ":")).encode("utf-8")
    text += b" " * (-len(text) % 4)
    body = struct.pack("<II", len(text), 0x4E4F534A) + text
    for kind, payload in chunks[1:]:
        body += struct.pack("<II", len(payload), kind) + payload
    open(dst, "wb").write(struct.pack("<4sII", b"glTF", version, 12 + len(body)) + body)


if __name__ == "__main__":
    argv = sys.argv[1:]
    rough = None
    if "--rough" in argv:
        at = argv.index("--rough")
        rough = float(argv[at + 1])
        del argv[at:at + 2]
    metal = "--metal" in argv
    args = [a for a in argv if a != "--metal"]
    if len(args) != 5:
        raise SystemExit(__doc__)
    paint(args[0], args[1], [float(x) for x in args[2:5]], metal, rough)
    print(f"{args[1]}: painted {args[2:5]}{' metal' if metal else ''}")
