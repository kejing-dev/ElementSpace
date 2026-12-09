package com.example.elementspace.p7c3a91e4.data.repository

/**
 * Cells, symmetry operators and atom sites as the database entries give them (v1.76.0, v1.77.0). Written by
 * polish/v1.77.0-gen.py of the factory from the fetched entries; do not edit by hand. Each entry's reference
 * is on its card (Crystals.kt) and in polish/v1.76.0- and v1.77.0-structure-sources.md.
 */
internal object CellData {
    class Atom(val symbol: String, val x: Float, val y: Float, val z: Float)

    class Source(val a: Float, val b: Float, val c: Float, val alpha: Float, val beta: Float, val gamma: Float, val operations: List<String>, val atoms: List<Atom>)

    /** COD 1000025 — Kisi, Buckley & Gray 1992 */
    val LANI5 =
        Source(
            5.0125f, 5.0125f, 3.9873f, 90.0f, 90.0f, 120.0f,
            listOf(
                "x,y,z", "-y,x-y,z", "-x+y,-x,z", "-x,-y,z", "y,-x+y,z", "x-y,x,z",
                "y,x,-z", "x-y,-y,-z", "-x,-x+y,-z", "-y,-x,-z", "-x+y,y,-z", "x,x-y,-z",
                "-x,-y,-z", "y,-x+y,-z", "x-y,x,-z", "x,y,-z", "-y,x-y,-z", "-x+y,-x,-z",
                "-y,-x,z", "-x+y,y,z", "x,x-y,z", "y,x,z", "x-y,-y,z", "-x,-x+y,z",
            ),
            listOf(Atom("La", 0.0f, 0.0f, 0.0f), Atom("Ni", 0.3333f, 0.6667f, 0.0f), Atom("Ni", 0.5f, 0.0f, 0.5f)),
        )

    /** COD 1567488 — Ali & Yashima 2005, Pbnm, "ortho phase at 296 K" */
    val CATIO3 =
        Source(
            5.3789f, 5.4361f, 7.6388f, 90.0f, 90.0f, 90.0f,
            listOf(
                "x,y,z", "-x,-y,-z", "x+1/2,-y+1/2,-z", "-x+1/2,y+1/2,z", "-x,-y,z+1/2", "x,y,-z+1/2",
                "-x+1/2,y+1/2,-z+1/2", "x+1/2,-y+1/2,z+1/2",
            ),
            listOf(Atom("Ca", -0.0078f, 0.0357f, 0.25f), Atom("Ti", 0.0f, 0.5f, 0.0f), Atom("O", 0.0736f, 0.4828f, 0.25f), Atom("O", 0.7113f, 0.2893f, 0.0375f)),
        )

    /** COD 9004485 — Jacobsen, Smyth, Swope & Downs 1998, Pbnm (AMCSD copy) */
    val BASO4 =
        Source(
            7.154f, 8.879f, 5.454f, 90.0f, 90.0f, 90.0f,
            listOf(
                "x,y,z", "x,y,1/2-z", "-x,-y,1/2+z", "1/2+x,1/2-y,1/2+z", "1/2-x,1/2+y,1/2-z", "1/2-x,1/2+y,z",
                "1/2+x,1/2-y,-z", "-x,-y,-z",
            ),
            listOf(Atom("Ba", 0.15842f, 0.18453f, 0.25f), Atom("S", 0.19082f, 0.43749f, 0.75f), Atom("O", 0.1072f, 0.587f, 0.75f), Atom("O", 0.0498f, 0.3176f, 0.75f), Atom("O", 0.3118f, 0.4194f, 0.9704f)),
        )

    /** COD 9004096 — Hawthorne & Ferguson 1975, Amma (AMCSD copy) */
    val CASO4 =
        Source(
            6.993f, 6.995f, 6.245f, 90.0f, 90.0f, 90.0f,
            listOf(
                "x,y,z", "x,1/2+y,1/2+z", "1/2+x,y,-z", "1/2+x,1/2+y,1/2-z", "1/2-x,-y,z", "1/2-x,1/2-y,1/2+z",
                "x,-y,z", "x,1/2-y,1/2+z", "-x,y,-z", "-x,1/2+y,1/2-z", "1/2-x,y,z", "1/2-x,1/2+y,1/2+z",
                "1/2+x,-y,-z", "1/2+x,1/2-y,1/2-z", "-x,-y,-z", "-x,1/2-y,1/2-z",
            ),
            listOf(Atom("Ca", 0.75f, 0.0f, 0.3476f), Atom("S", 0.25f, 0.0f, 0.15556f), Atom("O", 0.25f, 0.1699f, 0.0162f), Atom("O", 0.0819f, 0.0f, 0.2975f)),
        )

    /** COD 9000319 — Smyth & Hazen 1973, Pbnm, 25 °C (AMCSD copy) */
    val MG2SIO4 =
        Source(
            4.756f, 10.207f, 5.98f, 90.0f, 90.0f, 90.0f,
            listOf(
                "x,y,z", "x,y,1/2-z", "-x,-y,1/2+z", "1/2+x,1/2-y,1/2+z", "1/2-x,1/2+y,1/2-z", "1/2-x,1/2+y,z",
                "1/2+x,1/2-y,-z", "-x,-y,-z",
            ),
            listOf(Atom("Mg", 0.0f, 0.0f, 0.0f), Atom("Mg", 0.9915f, 0.2774f, 0.25f), Atom("Si", 0.4262f, 0.094f, 0.25f), Atom("O", 0.7657f, 0.0913f, 0.25f), Atom("O", 0.2215f, 0.4474f, 0.25f), Atom("O", 0.2777f, 0.1628f, 0.0331f)),
        )

    /** COD 9000684 — Hazen & Finger 1979, 1 atm (AMCSD copy) */
    val ZRSIO4 =
        Source(
            6.6042f, 6.6042f, 5.9796f, 90.0f, 90.0f, 90.0f,
            listOf(
                "x,y,z", "1/2+x,1/2+y,1/2+z", "1/4-y,3/4-x,1/4+z", "3/4-y,1/4-x,3/4+z", "1/4+y,3/4+x,1/4-z", "3/4+y,1/4+x,3/4-z",
                "1/4+y,3/4-x,1/4-z", "3/4+y,1/4-x,3/4-z", "1/4-y,3/4+x,1/4+z", "3/4-y,1/4+x,3/4+z", "1/2+x,-y,1/2+z", "+x,1/2-y,+z",
                "1/2-x,y,1/2-z", "-x,1/2+y,-z", "1/2+x,y,1/2-z", "+x,1/2+y,-z", "1/2-x,-y,1/2+z", "-x,1/2-y,+z",
                "1/4+y,1/4+x,3/4+z", "3/4+y,3/4+x,1/4+z", "1/4-y,1/4-x,3/4-z", "3/4-y,3/4-x,1/4-z", "1/4-y,1/4+x,3/4-z", "3/4-y,3/4+x,1/4-z",
                "1/4+y,1/4-x,3/4+z", "3/4+y,3/4-x,1/4+z", "-x,y,z", "1/2-x,1/2+y,1/2+z", "x,-y,-z", "1/2+x,1/2-y,1/2-z",
                "-x,-y,-z", "1/2-x,1/2-y,1/2-z",
            ),
            listOf(Atom("Zr", 0.0f, 0.75f, 0.125f), Atom("Si", 0.0f, 0.25f, 0.375f), Atom("O", 0.0f, 0.066f, 0.1951f)),
        )

    /** COD 2102550 — du Boulay et al. 2004, synchrotron X-ray, 295 K */
    val SI3N4 =
        Source(
            7.6044f, 7.6044f, 2.9063f, 90.0f, 90.0f, 120.0f,
            listOf(
                "+x,+y,+z", "-x,-y,1/2+z", "-y,+x-y,+z", "+y,-x+y,1/2+z", "-x+y,-x,+z", "+x-y,+x,1/2+z",
                "-x,-y,-z", "+x,+y,1/2-z", "+y,-x+y,-z", "-y,+x-y,1/2-z", "+x-y,+x,-z", "-x+y,-x,1/2-z",
            ),
            listOf(Atom("Si", 0.76848f, 0.17456f, 0.25f), Atom("N", 0.0305f, 0.33024f, 0.25f), Atom("N", 0.66666f, 0.33333f, 0.25f)),
        )

    /** COD 9012000 — Hashimoto, Forster & Moss (year 1988 in the CIF; Wikipedia cites the paper as 1989) (AMCSD copy) */
    val FECL3 =
        Source(
            6.065f, 6.065f, 17.42f, 90.0f, 90.0f, 120.0f,
            listOf(
                "x,y,z", "2/3+x,1/3+y,1/3+z", "1/3+x,2/3+y,2/3+z", "y,-x+y,-z", "2/3+y,1/3-x+y,1/3-z", "1/3+y,2/3-x+y,2/3-z",
                "-x+y,-x,z", "2/3-x+y,1/3-x,1/3+z", "1/3-x+y,2/3-x,2/3+z", "-x,-y,-z", "2/3-x,1/3-y,1/3-z", "1/3-x,2/3-y,2/3-z",
                "-y,x-y,z", "2/3-y,1/3+x-y,1/3+z", "1/3-y,2/3+x-y,2/3+z", "x-y,x,-z", "2/3+x-y,1/3+x,1/3-z", "1/3+x-y,2/3+x,2/3-z",
            ),
            listOf(Atom("Fe", 0.0f, 0.0f, 0.33333f), Atom("Cl", 0.358f, 0.0f, 0.078f)),
        )

    /** COD 9000523 — Evans & Konnert 1976 (AMCSD copy) */
    val CUS =
        Source(
            3.7938f, 3.7938f, 16.341f, 90.0f, 90.0f, 120.0f,
            listOf(
                "x,y,z", "-x,-x+y,1/2+z", "x,x-y,1/2-z", "-x+y,-x,1/2-z", "x-y,x,1/2+z", "-y,-x,z",
                "y,x,-z", "y,-x+y,-z", "-y,x-y,z", "x-y,-y,1/2+z", "-x+y,y,1/2-z", "x,y,1/2-z",
                "-x,-y,1/2+z", "x,x-y,z", "-x,-x+y,-z", "x-y,x,-z", "-x+y,-x,z", "y,x,1/2+z",
                "-y,-x,1/2-z", "-y,x-y,1/2-z", "y,-x+y,1/2+z", "-x+y,y,z", "x-y,-y,-z", "-x,-y,-z",
            ),
            listOf(Atom("Cu", 0.66667f, 0.33333f, 0.25f), Atom("Cu", 0.33333f, 0.66667f, 0.10733f), Atom("S", 0.33333f, 0.66667f, 0.25f), Atom("S", 0.0f, 0.0f, 0.06337f)),
        )

    /** COD 9012700 — Boher, Garnier, Gavarri & Hewat 1985, X-ray, 295 K, in the cryostat (AMCSD copy) */
    val PBO =
        Source(
            3.9744f, 3.9744f, 5.022f, 90.0f, 90.0f, 90.0f,
            listOf(
                "x,y,z", "1/2-y,1/2-x,z", "y,x,-z", "y,-x,-z", "1/2-y,1/2+x,z", "x,-y,z",
                "1/2-x,1/2+y,-z", "1/2+x,1/2+y,-z", "-x,-y,z", "1/2+y,1/2+x,z", "-y,-x,-z", "-y,x,-z",
                "1/2+y,1/2-x,z", "-x,y,z", "1/2+x,1/2-y,-z", "1/2-x,1/2-y,-z",
            ),
            listOf(Atom("Pb", 0.0f, 0.5f, 0.2351f), Atom("O", 0.0f, 0.0f, 0.0f)),
        )

    /** COD 2020756 — Enjalbert & Galy 1986, 292 K */
    val V2O5 =
        Source(
            11.512f, 3.564f, 4.368f, 90.0f, 90.0f, 90.0f,
            listOf(
                "x,y,z", "1/2-x,1/2-y,z", "1/2+x,-y,-z", "-x,1/2+y,-z", "-x,-y,-z", "1/2+x,1/2+y,-z",
                "1/2-x,y,z", "x,1/2-y,z",
            ),
            listOf(Atom("V", 0.10118f, 0.25f, 0.8917f), Atom("O", 0.1043f, 0.25f, 0.531f), Atom("O", -0.0689f, 0.25f, 0.003f), Atom("O", 0.25f, 0.25f, 0.001f)),
        )

    /** COD 2310494 — Stevens & Hope 1977, hexagonal axes */
    val NAN3 =
        Source(
            3.646f, 3.646f, 15.223f, 90.0f, 90.0f, 120.0f,
            listOf(
                "x,y,z", "-y,x-y,z", "-x+y,-x,z", "y,x,-z", "-x,-x+y,-z", "x-y,-y,-z",
                "-x,-y,-z", "y,-x+y,-z", "x-y,x,-z", "-y,-x,z", "x,x-y,z", "-x+y,y,z",
                "x+2/3,y+1/3,z+1/3", "-y+2/3,x-y+1/3,z+1/3", "-x+y+2/3,-x+1/3,z+1/3", "y+2/3,x+1/3,-z+1/3", "-x+2/3,-x+y+1/3,-z+1/3", "x-y+2/3,-y+1/3,-z+1/3",
                "-x+2/3,-y+1/3,-z+1/3", "y+2/3,-x+y+1/3,-z+1/3", "x-y+2/3,x+1/3,-z+1/3", "-y+2/3,-x+1/3,z+1/3", "x+2/3,x-y+1/3,z+1/3", "-x+y+2/3,y+1/3,z+1/3",
                "x+1/3,y+2/3,z+2/3", "-y+1/3,x-y+2/3,z+2/3", "-x+y+1/3,-x+2/3,z+2/3", "y+1/3,x+2/3,-z+2/3", "-x+1/3,-x+y+2/3,-z+2/3", "x-y+1/3,-y+2/3,-z+2/3",
                "-x+1/3,-y+2/3,-z+2/3", "y+1/3,-x+y+2/3,-z+2/3", "x-y+1/3,x+2/3,-z+2/3", "-y+1/3,-x+2/3,z+2/3", "x+1/3,x-y+2/3,z+2/3", "-x+y+1/3,y+2/3,z+2/3",
            ),
            listOf(Atom("N", 0.0f, 0.0f, 0.57598f), Atom("Na", 0.0f, 0.0f, 0.0f), Atom("N", 0.0f, 0.0f, 0.5f)),
        )

    /** AFLOW YAHB — Gesing & Jeitschko 1995 (structure refinement of Al4C3) */
    val AL4C3 =
        Source(
            3.335f, 3.335f, 24.967f, 90.0f, 90.0f, 120.0f,
            listOf(
                "x,y,z", "-y,x-y,z", "-x+y,-x,z", "y,x,-z", "x-y,-y,-z", "-x,-x+y,-z",
                "-x,-y,-z", "y,-x+y,-z", "x-y,x,-z", "-y,-x,z", "-x+y,y,z", "x,x-y,z",
                "x+2/3,y+1/3,z+1/3", "-y+2/3,x-y+1/3,z+1/3", "-x+y+2/3,-x+1/3,z+1/3", "y+2/3,x+1/3,-z+1/3", "x-y+2/3,-y+1/3,-z+1/3", "-x+2/3,-x+y+1/3,-z+1/3",
                "-x+2/3,-y+1/3,-z+1/3", "y+2/3,-x+y+1/3,-z+1/3", "x-y+2/3,x+1/3,-z+1/3", "-y+2/3,-x+1/3,z+1/3", "-x+y+2/3,y+1/3,z+1/3", "x+2/3,x-y+1/3,z+1/3",
                "x+1/3,y+2/3,z+2/3", "-y+1/3,x-y+2/3,z+2/3", "-x+y+1/3,-x+2/3,z+2/3", "y+1/3,x+2/3,-z+2/3", "x-y+1/3,-y+2/3,-z+2/3", "-x+1/3,-x+y+2/3,-z+2/3",
                "-x+1/3,-y+2/3,-z+2/3", "y+1/3,-x+y+2/3,-z+2/3", "x-y+1/3,x+2/3,-z+2/3", "-y+1/3,-x+2/3,z+2/3", "-x+y+1/3,y+2/3,z+2/3", "x+1/3,x-y+2/3,z+2/3",
            ),
            listOf(Atom("C", 0.0f, 0.0f, 0.0f), Atom("Al", -0.0f, 0.0f, 0.29422f), Atom("Al", 0.0f, -0.0f, 0.12967f), Atom("C", -0.0f, -0.0f, 0.2168f)),
        )

    /** COD 1544904 — Kawada et al. 1986, time-of-flight neutron, "Sample: 20 C" */
    val LI3N =
        Source(
            3.652f, 3.652f, 3.866f, 90.0f, 90.0f, 120.0f,
            listOf(
                "x,y,z", "-x,-y,-z", "-y,x-y,z", "y,-x+y,-z", "-x+y,-x,z", "x-y,x,-z",
                "-x,-y,z", "x,y,-z", "y,-x+y,z", "-y,x-y,-z", "x-y,x,z", "-x+y,-x,-z",
                "y,x,-z", "-y,-x,z", "x-y,-y,-z", "-x+y,y,z", "-x,-x+y,-z", "x,x-y,z",
                "-y,-x,-z", "y,x,z", "-x+y,y,-z", "x-y,-y,z", "x,x-y,-z", "-x,-x+y,z",
            ),
            listOf(Atom("N", 0.0f, 0.0f, 0.0f), Atom("Li", 0.0f, 0.0f, 0.5f), Atom("Li", 0.33333f, 0.66667f, 0.0f)),
        )

    /** COD 1008353 — Beech, Miraglia, Santoro & Roth 1987 (oxygen content 7 per the CIF formula; all sites fully occupied) */
    val YBA2CU3O7 =
        Source(
            3.8198f, 3.8849f, 11.6762f, 90.0f, 90.0f, 90.0f,
            listOf(
                "x,y,z", "-x,-y,z", "x,-y,-z", "-x,y,-z", "-x,-y,-z", "x,y,-z",
                "-x,y,z", "x,-y,z",
            ),
            listOf(Atom("Ba", 0.5f, 0.5f, 0.1839f), Atom("Y", 0.5f, 0.5f, 0.5f), Atom("Cu", 0.0f, 0.0f, 0.0f), Atom("Cu", 0.0f, 0.0f, 0.3547f), Atom("O", 0.0f, 0.0f, 0.1581f), Atom("O", 0.5f, 0.0f, 0.3779f), Atom("O", 0.0f, 0.5f, 0.3776f), Atom("O", 0.0f, 0.5f, 0.0f)),
        )

    /** COD 1008541 — Tuilier, Chevalier, Tressaud, Brisson, Soubeyroux & Etourneau 1992, written `B m a b` */
    val LA2CUO4 =
        Source(
            5.352f, 5.4f, 13.157f, 90.0f, 90.0f, 90.0f,
            listOf(
                "x,y,z", "x,-y,-z", "x,1/2+y,1/2-z", "x,1/2-y,1/2+z", "-x,-y,-z", "-x,y,z",
                "-x,1/2-y,1/2+z", "-x,1/2+y,1/2-z", "1/2+x,y,1/2+z", "1/2+x,-y,1/2-z", "1/2+x,1/2+y,-z", "1/2+x,1/2-y,z",
                "1/2-x,-y,1/2-z", "1/2-x,y,1/2+z", "1/2-x,1/2-y,z", "1/2-x,1/2+y,-z",
            ),
            listOf(Atom("La", 0.0f, 0.0068f, 0.3615f), Atom("Cu", 0.0f, 0.0f, 0.0f), Atom("O", 0.0f, 0.4673f, 0.3169f), Atom("O", 0.25f, 0.25f, 0.0066f)),
        )

    /** COD 2100916 — Streltsov, Belokoneva, Tsirelson & Hansen 1993 (single-crystal X-ray, triphylite) */
    val LIFEPO4 =
        Source(
            10.332f, 6.01f, 4.692f, 90.0f, 90.0f, 90.0f,
            listOf(
                "x,y,z", "-x+1/2,-y,z+1/2", "x+1/2,-y+1/2,-z+1/2", "-x,y+1/2,-z", "-x,-y,-z", "x+1/2,y,-z+1/2",
                "-x+1/2,y+1/2,z+1/2", "x,-y+1/2,z",
            ),
            listOf(Atom("Li", 0.0f, 0.0f, 0.0f), Atom("Fe", 0.28222f, 0.25f, 0.97472f), Atom("P", 0.09486f, 0.25f, 0.4182f), Atom("O", 0.09678f, 0.25f, 0.7428f), Atom("O", 0.4571f, 0.25f, 0.206f), Atom("O", 0.16558f, 0.04646f, 0.2848f)),
        )
}
