#!/usr/bin/env python3
"""Writes OrganicGeometry.kt: atoms, bonds and one aromatic ring of each molecule in SPEC, taken from the
3D conformer PubChem computes for it (MMFF94). Only the geometry is generated; names, formulas and what
the card says are written by hand in OrganicMolecules.kt and checked against this by the unit tests.

usage: python3 tools/pubchem_molecules.py [acids]   (standard library only; needs network access to PubChem)
`acids` writes OxoacidGeometry.kt (the oxoacids) instead of OrganicGeometry.kt.
"""
import json
import sys
import time
import urllib.parse
import urllib.request
from pathlib import Path

# id in the app -> PubChem compound name (or CID as an int when the name is ambiguous)
SPEC = [
    ("propane", "propane"), ("propene", "propene"), ("butadiene", "1,3-butadiene"),
    ("cis2butene", "cis-2-butene"), ("trans2butene", "trans-2-butene"),
    ("toluene", "toluene"), ("styrene", "styrene"), ("isoprene", "isoprene"), ("tfe", "tetrafluoroethylene"),
    ("methanol", "methanol"), ("glycol", "ethylene glycol"), ("glycerol", "glycerol"), ("phenol", "phenol"),
    ("formaldehyde", "formaldehyde"), ("acetaldehyde", "acetaldehyde"), ("acetone", "acetone"),
    ("formic", "formic acid"), ("oxalic", "oxalic acid"), ("benzoic", "benzoic acid"),
    ("chloromethane", "chloromethane"), ("chloroform", "chloroform"), ("vinylchloride", "vinyl chloride"),
    ("diethylether", "diethyl ether"), ("methylamine", "methylamine"), ("aniline", "aniline"),
    ("urea", "urea"), ("nitrobenzene", "nitrobenzene"),
    ("l_lactic", "L-lactic acid"), ("d_lactic", "D-lactic acid"),
    ("glycine", "glycine"), ("l_alanine", "L-alanine"), ("d_alanine", "D-alanine"),
    ("glucose", 64689), ("vitc", "L-ascorbic acid"), ("citric", "citric acid"),
    ("caffeine", "caffeine"), ("aspirin", "aspirin"), ("paracetamol", "acetaminophen"),
    ("vanillin", "vanillin"), ("menthol", "L-menthol"), ("r_carvone", 439570), ("s_carvone", 16724),
    ("adenine", "adenine"),
    # v1.78.0: aromatic heterocycles, fused aromatic hydrocarbons, the other nucleobases
    ("pyridine", "pyridine"), ("pyrrole", "pyrrole"), ("furan", "furan"), ("thiophene", "thiophene"), ("imidazole", "imidazole"),
    # PubChem keeps one tautomer per compound: its 1,2,3-triazole is the 2H form, its cytosine and guanine carry the
    # ring hydrogen where DNA has none. The N-methyl compounds have the hydrogens where a click product and DNA have them.
    ("methyltriazole", 140119), ("indole", "indole"), ("quinoline", "quinoline"),
    ("naphthalene", "naphthalene"), ("anthracene", "anthracene"), ("pentacene", "pentacene"),
    ("methylguanine", 135403591), ("methylcytosine", 79143), ("thymine", "thymine"), ("uracil", "uracil"),
    # v1.79.0: sugars, amino acids, fatty acids, and molecules of medicine and the senses. CIDs are given where the
    # name alone would not fix the ring form (sugars) or the double-bond geometry (retinal).
    ("fructose", 24310), ("sucrose", 5988), ("ribose", 447347), ("deoxyribose", 439576),
    ("l_phenylalanine", 6140), ("l_glutamic", 33032), ("l_cysteine", 5862), ("l_proline", 145742),
    ("palmitic", 985), ("oleic", 445639), ("elaidic", 637517),
    ("artemisinin", 68827), ("pfoa", 9554), ("terephthalic", 7489), ("capsaicin", 1548943),
    ("retinal_cis", 5280490), ("retinal_trans", 638015), ("dopamine", 681), ("penicillin_g", 5904),
]

SYMBOLS = {1: "H", 6: "C", 7: "N", 8: "O", 9: "F", 15: "P", 16: "S", 17: "Cl", 35: "Br", 53: "I"}


def fetch(query):
    kind = "cid" if isinstance(query, int) else "name"
    url = f"https://pubchem.ncbi.nlm.nih.gov/rest/pug/compound/{kind}/{urllib.parse.quote(str(query))}/record/JSON?record_type=3d"
    request = urllib.request.Request(url, headers={"User-Agent": "molecule-fetch/1.0"})
    return json.load(urllib.request.urlopen(request, timeout=40))["PC_Compounds"][0]


def hill(symbols):
    counts = {}
    for s in symbols:
        counts[s] = counts.get(s, 0) + 1
    order = (["C", "H"] if "C" in counts else []) + sorted(k for k in counts if not ("C" in counts and k in ("C", "H")))
    return "".join(k + (str(counts[k]) if counts[k] > 1 else "") for k in order if k in counts)


def benzene_rings(symbols, bonds, alternating=True):
    """Six-membered rings of C / N whose bonds alternate double and single, as lists of atom indices in order.
    With alternating=False: every six-membered ring of C / N, whatever its bonds."""
    near = {}
    order = {}
    for a, b, o in bonds:
        near.setdefault(a, []).append(b)
        near.setdefault(b, []).append(a)
        order[frozenset((a, b))] = o
    rings = set()

    def walk(path):
        if len(path) == 6:
            if path[0] in near[path[-1]]:
                orders = [order[frozenset((path[i], path[(i + 1) % 6]))] for i in range(6)]
                if not alternating or (sorted(orders) == [1, 1, 1, 2, 2, 2] and all(orders[i] != orders[(i + 1) % 6] for i in range(6))):
                    rings.add(tuple(path))
            return
        for n in near.get(path[-1], []):
            if n not in path and symbols[n] in ("C", "N"):
                walk(path + [n])

    for start in range(len(symbols)):
        if symbols[start] in ("C", "N"):
            walk([start])
    unique = {}
    for ring in rings:
        unique.setdefault(frozenset(ring), ring)
    return list(unique.values())


# The oxoacids of 碰一碰's three-element list (v1.33.0), by CID; written to OxoacidGeometry.kt.
ACIDS = [
    ("h2so4", 1118), ("h2so3", 1100), ("hno3", 944),  # nitrous acid (24529): the computed N=O is 0.16 Å too long, left out
    ("h3po4", 1004), ("h2co3", 767), ("hclo", 24341),  # perchloric acid (24247) has no computed conformer
]


# PubChem's first conformer of a long flexible chain is usually folded up. For these the most stretched-out one of the
# conformers PubChem offers is taken instead, so that a cis double bond shows as a bend and a trans one does not.
EXTENDED = {"oleic", "elaidic", "capsaicin"}

# Even the most stretched-out conformer PubChem offers of the two C18 acids has a turn somewhere along the chain, which
# hides the one difference the pair is there to show. For these the chain is straightened: every C–C single bond that
# has a carbon on both sides is turned until the four carbons around it are anti (180°). Bond lengths and bond angles
# stay PubChem's; the double bond is not touched, so cis stays a bend and trans stays straight.
STRAIGHTENED = {"oleic", "elaidic"}


def straighten(symbols, xyz, bonds):
    import math

    def sub(p, q): return (p[0] - q[0], p[1] - q[1], p[2] - q[2])
    def dot(p, q): return p[0] * q[0] + p[1] * q[1] + p[2] * q[2]
    def cross(p, q): return (p[1] * q[2] - p[2] * q[1], p[2] * q[0] - p[0] * q[2], p[0] * q[1] - p[1] * q[0])
    def unit(p):
        n = math.sqrt(dot(p, p))
        return (p[0] / n, p[1] / n, p[2] / n)

    def dihedral(a, b, c, d):
        b1, b2, b3 = sub(b, a), sub(c, b), sub(d, c)
        n1, n2 = cross(b1, b2), cross(b2, b3)
        return math.atan2(dot(cross(n1, n2), unit(b2)), dot(n1, n2))

    xyz = list(xyz)
    near = {i: [] for i in range(len(symbols))}
    for i, j, _ in bonds:
        near[i].append(j)
        near[j].append(i)
    for b, c, order in bonds:
        if order != 1 or symbols[b] != "C" or symbols[c] != "C":
            continue
        before = [n for n in near[b] if n != c and symbols[n] == "C"]
        after = [n for n in near[c] if n != b and symbols[n] == "C"]
        if len(before) != 1 or len(after) != 1:
            continue
        side, todo = {c}, [c]  # everything on c's side of the bond (the molecule has no ring)
        while todo:
            for n in near[todo.pop()]:
                if n != b and n not in side:
                    side.add(n)
                    todo.append(n)
        turn = math.pi - dihedral(xyz[before[0]], xyz[b], xyz[c], xyz[after[0]])
        axis, origin = unit(sub(xyz[c], xyz[b])), xyz[b]
        for n in side:  # Rodrigues' rotation about the b–c axis
            v = sub(xyz[n], origin)
            k = cross(axis, v)
            f = dot(axis, v) * (1 - math.cos(turn))
            xyz[n] = tuple(origin[m] + v[m] * math.cos(turn) + k[m] * math.sin(turn) + axis[m] * f for m in range(3))
    return xyz


def most_extended(cid):
    def get(url):
        request = urllib.request.Request(url, headers={"User-Agent": "molecule-fetch/1.0"})
        return json.load(urllib.request.urlopen(request, timeout=40))

    ids = get(f"https://pubchem.ncbi.nlm.nih.gov/rest/pug/compound/cid/{cid}/conformers/JSON")["InformationList"]["Information"][0]["ConformerID"]
    best = None
    for conformer_id in ids:
        record = get(f"https://pubchem.ncbi.nlm.nih.gov/rest/pug/conformers/{conformer_id}/JSON")["PC_Compounds"][0]
        time.sleep(0.3)
        xyz = record["coords"][0]["conformers"][0]
        heavy = [(xyz["x"][i], xyz["y"][i], xyz["z"][i]) for i, e in enumerate(record["atoms"]["element"]) if e != 1]
        span = max(sum((p[k] - q[k]) ** 2 for k in range(3)) for p in heavy for q in heavy)
        if best is None or span > best[0]:
            best = (span, record)
    return best[1]["coords"]


def main():
    acids = len(sys.argv) > 1 and sys.argv[1] == "acids"
    name = "OxoacidGeometry" if acids else "OrganicGeometry"
    out = Path(__file__).resolve().parent.parent / f"app/src/main/java/com/example/elementspace/p7c3a91e4/data/repository/{name}.kt"
    lines = []
    for app_id, query in (ACIDS if acids else SPEC):
        c = fetch(query)
        time.sleep(0.35)
        if app_id in EXTENDED:
            c["coords"] = most_extended(c["id"]["id"]["cid"])
        aids = c["atoms"]["aid"]
        index = {aid: i for i, aid in enumerate(aids)}
        symbols = [SYMBOLS[e] for e in c["atoms"]["element"]]
        conformer = c["coords"][0]["conformers"][0]
        coord_index = {aid: i for i, aid in enumerate(c["coords"][0]["aid"])}
        xyz = [(conformer["x"][coord_index[a]], conformer["y"][coord_index[a]], conformer["z"][coord_index[a]]) for a in aids]
        bonds = [(index[a], index[b], o) for a, b, o in zip(c["bonds"]["aid1"], c["bonds"]["aid2"], c["bonds"]["order"])]
        if app_id in STRAIGHTENED:
            xyz = straighten(symbols, xyz, bonds)
        cx, cy, cz = (sum(p[k] for p in xyz) / len(xyz) for k in range(3))
        rings = benzene_rings(symbols, bonds)
        # Fused six-membered rings (naphthalene, quinoline, pentacene) stay as PubChem writes them, single and double
        # bonds in turn: marking the one ring that happens to alternate would draw the rings of one molecule two ways.
        ring = list(rings[0]) if len(rings) == 1 and len(benzene_rings(symbols, bonds, alternating=False)) == 1 else []
        if ring:
            members = {frozenset((ring[i], ring[(i + 1) % 6])) for i in range(6)}
            bonds = [(a, b, 4 if frozenset((a, b)) in members else o) for a, b, o in bonds]
        atoms_text = ";".join(f"{s} {x - cx:.3f} {y - cy:.3f} {z - cz:.3f}" for s, (x, y, z) in zip(symbols, xyz))
        bonds_text = ";".join(f"{a}-{b}-{o}" for a, b, o in bonds)
        ring_text = ",".join(str(i) for i in ring)
        cid = c["id"]["id"]["cid"]
        print(f"{app_id:14} cid {cid:<8} {hill(symbols):12} atoms {len(symbols):3} rings {len(rings)}", file=sys.stderr)
        lines.append(f'            "{app_id}" to {"OrganicGeometry." if acids else ""}Shape({cid}, "{hill(symbols)}", "{atoms_text}", "{bonds_text}", "{ring_text}"),')
    out.write_text(
        "package com.example.elementspace.p7c3a91e4.data.repository\n\n"
        "/**\n * GENERATED by tools/pubchem_molecules.py: do not edit by hand.\n"
        " * Atom positions (Å, centred), bonds (a-b-order; 4 = aromatic) and one benzene ring of each molecule, from the 3D\n"
        " * conformer PubChem computes with the MMFF94 force field (https://pubchem.ncbi.nlm.nih.gov, by CID).\n */\n"
        + (
            "internal object OxoacidGeometry {\n    val SHAPES: Map<String, OrganicGeometry.Shape> =\n        mapOf(\n"
            if acids
            else "internal object OrganicGeometry {\n"
            "    class Shape(val cid: Int, val formula: String, val atoms: String, val bonds: String, val ring: String)\n\n"
            "    val SHAPES: Map<String, Shape> =\n        mapOf(\n"
        )
        + "\n".join(lines) + "\n        )\n}\n"
    )
    print(f"{len(lines)} molecules -> {out}", file=sys.stderr)


if __name__ == "__main__":
    main()
