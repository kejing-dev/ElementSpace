# -*- coding: utf-8 -*-
"""Re-encodes the images inside a .glb as JPEG, optionally after a hue/tint change, and rebuilds the buffer.
usage: glb_tex.py in.glb out.glb [--quality 85] [--size 1024] [--recolor r,g,b]
--recolor keeps each pixel's brightness and saturation pattern but moves coloured pixels to the hue of r,g,b
(pixels that are near white / grey, e.g. a white dish, stay as they are)."""
import colorsys
import io
import json
import struct
import sys

import numpy as np
from PIL import Image


def load(path):
    data = open(path, "rb").read()
    n = struct.unpack_from("<I", data, 12)[0]
    doc = json.loads(data[20:20 + n])
    m = struct.unpack_from("<I", data, 20 + n)[0]
    return doc, data[28 + n:28 + n + m]


def save(path, doc, views):
    blob, out_views = b"", []
    for view, payload in views:
        blob += b"\0" * (-len(blob) % 4)
        v = dict(view)
        v["byteOffset"], v["byteLength"] = len(blob), len(payload)
        out_views.append(v)
        blob += payload
    blob += b"\0" * (-len(blob) % 4)
    doc["bufferViews"] = out_views
    doc["buffers"] = [{"byteLength": len(blob)}]
    text = json.dumps(doc, separators=(",", ":")).encode("utf-8")
    text += b" " * (-len(text) % 4)
    body = struct.pack("<II", len(text), 0x4E4F534A) + text + struct.pack("<II", len(blob), 0x004E4942) + blob
    open(path, "wb").write(struct.pack("<4sII", b"glTF", 2, 12 + len(body)) + body)


def recolor(img, rgb):
    a = np.asarray(img.convert("RGB"), dtype=np.float32) / 255.0
    mx, mn = a.max(axis=2), a.min(axis=2)
    sat = np.where(mx > 0, (mx - mn) / np.maximum(mx, 1e-6), 0)
    h, s, v = colorsys.rgb_to_hsv(*rgb)
    target = np.array(colorsys.hsv_to_rgb(h, s, 1.0), dtype=np.float32)
    lum = (a * np.array([0.299, 0.587, 0.114], dtype=np.float32)).sum(axis=2)
    lum = lum / max(float(np.percentile(lum[sat > 0.25], 90)) if (sat > 0.25).any() else 1.0, 1e-3)
    painted = np.clip(lum[..., None] * target[None, None, :] * v, 0, 1)
    w = np.clip((sat - 0.12) / 0.15, 0, 1)[..., None]
    return Image.fromarray((np.clip(a * (1 - w) + painted * w, 0, 1) * 255).astype(np.uint8))


def main():
    argv = sys.argv[1:]
    opts = {"--quality": "85", "--size": "0", "--recolor": ""}
    for key in list(opts):
        if key in argv:
            at = argv.index(key)
            opts[key] = argv[at + 1]
            del argv[at:at + 2]
    src, dst = argv
    doc, blob = load(src)
    image_views = {im["bufferView"]: im for im in doc.get("images", [])}
    views = []
    for i, view in enumerate(doc["bufferViews"]):
        payload = blob[view.get("byteOffset", 0):view.get("byteOffset", 0) + view["byteLength"]]
        if i in image_views:
            img = Image.open(io.BytesIO(payload)).convert("RGB")
            size = int(opts["--size"])
            if size and max(img.size) > size:
                img = img.resize((size, size), Image.LANCZOS)
            if opts["--recolor"]:
                img = recolor(img, [float(x) for x in opts["--recolor"].split(",")])
            out = io.BytesIO()
            img.save(out, "JPEG", quality=int(opts["--quality"]), optimize=True)
            payload = out.getvalue()
            image_views[i]["mimeType"] = "image/jpeg"
        views.append((view, payload))
    save(dst, doc, views)
    print(dst, len(open(dst, "rb").read()) // 1024, "KB")


if __name__ == "__main__":
    main()
