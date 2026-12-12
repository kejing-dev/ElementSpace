#!/usr/bin/env python3
"""Writes index.json for a folder of .glb models: the bounding box (w, h, d, centre) and triangle
count of each, which ThingModels / LabScene use to centre and scale a model.

usage: python tools/glb_index.py app/src/main/assets/models/lab   (needs trimesh)
"""
import json
import sys
from pathlib import Path

import trimesh

folder = Path(sys.argv[1])
index = {}
for path in sorted(folder.glob("*.glb")):
    scene = trimesh.load(path, force="scene")
    # The box of the triangles, not of every vertex in the file: a model with a part cut away (ptir, v1.102.0)
    # keeps that part's vertices, and scene.bounds counts them.
    lo, hi = scene.dump(concatenate=True).bounds
    size = hi - lo
    centre = (hi + lo) / 2
    tris = sum(len(g.faces) for g in scene.geometry.values())
    index[path.stem] = {
        "w": round(float(size[0]), 4), "h": round(float(size[1]), 4), "d": round(float(size[2]), 4),
        "cx": round(float(centre[0]), 4), "cy": round(float(centre[1]), 4), "cz": round(float(centre[2]), 4),
        "tris": int(tris),
    }
(folder / "index.json").write_text(json.dumps(index, indent=1))
print(f"{len(index)} models -> {folder / 'index.json'}")
