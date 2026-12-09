package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.data.repository.BundledElementRepository
import com.example.elementspace.p7c3a91e4.data.repository.BundledMoleculeRepository
import com.example.elementspace.p7c3a91e4.data.repository.Compounds
import com.example.elementspace.p7c3a91e4.data.repository.Ions
import com.example.elementspace.p7c3a91e4.domain.model.CompoundKind
import com.example.elementspace.p7c3a91e4.domain.model.Molecule
import com.example.elementspace.p7c3a91e4.domain.model.Skeleton
import com.example.elementspace.p7c3a91e4.domain.model.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.acos

/** Polyatomic ions (v1.80.0): the counts, shapes and distances the cards state, and where the ions are listed. */
class IonsTest {
    private val byId = Ions.ALL.associateBy { it.id }
    private val library = BundledMoleculeRepository().all().associateBy { it.id }

    private fun bondsOf(m: Molecule, atom: Int) = m.bonds.filter { it.a == atom || it.b == atom }

    private fun degrees(at: Vec3, a: Vec3, b: Vec3): Float {
        val u = a - at
        val v = b - at
        val cos = (u.x * v.x + u.y * v.y + u.z * v.z) / (at.distanceTo(a) * at.distanceTo(b))
        return Math.toDegrees(acos(cos.coerceIn(-1f, 1f)).toDouble()).toFloat()
    }

    private fun length(m: Molecule, a: Int, b: Int) = m.atoms[a].position.distanceTo(m.atoms[b].position)

    @Test
    fun `twenty-one ions, in the library, with both languages, a charge and atoms that match the formula`() {
        val elements = BundledElementRepository().elements().map { it.symbol }.toSet()
        assertEquals(21, Ions.ALL.size)
        assertEquals(library.size, BundledMoleculeRepository().all().size)
        Ions.ALL.forEach { m ->
            assertTrue(m.id, library[m.id] === m && m.skeleton == Skeleton.ION)
            listOf(m.name, m.geometry, m.property, m.source).forEach { assertTrue(m.id, it.zh.isNotBlank() && it.en.isNotBlank()) }
            assertEquals(m.id, ChemicalFormula.count(m.formula), m.atoms.groupingBy { it.symbol }.eachCount())
            assertTrue(m.id, m.symbols.all { it in elements })
            // Written with its charge, and the same atoms as the formula.
            assertTrue(m.id, Regex("^[A-Za-z0-9]+[²³]?[⁺⁻]$").matches(m.condensed))
            assertEquals(m.id, m.formula, m.condensed.trimEnd('²', '³', '⁺', '⁻'))
            assertTrue(m.id, m.name.zh.endsWith("离子") && m.name.en.endsWith(" ion"))
            // The chapter it is met in, and two structure determinations.
            assertTrue(m.id, m.source.zh.startsWith("人教版") || m.source.zh.startsWith("价层电子对互斥模型"))
            assertEquals(m.id, 2, Regex("\\((19|20)\\d\\d\\)").findAll(m.source.zh.substringAfter("晶体结构测定")).count())
            assertTrue(m.id, "等" !in m.source.en && "：" !in m.source.en && "（" !in m.source.en)
            assertEquals(m.id, m.source.zh.split("doi:").size, m.source.en.split("doi:").size)
            // A marked feature is named, and a named feature is marked.
            assertEquals(m.id, m.group != null, m.atoms.any { it.group })
        }
    }

    @Test
    fun `every bond is as long as the measured value and atoms that are not bonded keep apart`() {
        Ions.ALL.forEach { m ->
            val reference = Ions.REFERENCE.getValue(m.id)
            val used = HashSet<String>()
            m.bonds.forEach { b ->
                val key = listOf(m.atoms[b.a].symbol, m.atoms[b.b].symbol).sorted().joinToString("-")
                val candidates = listOf(key, "$key long").filter { it in reference.lengths }
                assertTrue("${m.id}: no reference length for $key", candidates.isNotEmpty())
                val hit = candidates.firstOrNull { abs(reference.lengths.getValue(it) - length(m, b.a, b.b)) < 0.005f }
                assertNotNull("${m.id} $key ${length(m, b.a, b.b)}", hit)
                used += hit!!
            }
            assertEquals(m.id, reference.lengths.keys, used)
            val bonded = m.bonds.map { setOf(it.a, it.b) }.toSet()
            for (i in m.atoms.indices) for (j in i + 1 until m.atoms.size) {
                if (setOf(i, j) in bonded) continue
                assertTrue("${m.id} $i-$j ${length(m, i, j)}", length(m, i, j) > 1.6f)
            }
            assertTrue(m.id, m.atoms.size == 2 || m.angles.isNotEmpty())
            m.angles.forEach { a ->
                val shown = if (a.label == "109°28′") 109.47f else a.label.removeSuffix("°").toFloat()
                assertEquals("${m.id} ${a.label}", shown, a.degrees, 0.15f)
            }
        }
    }

    @Test
    fun `shapes are what the cards say`() {
        fun angles(m: Molecule, centre: Int): List<Float> {
            val around = bondsOf(m, centre).map { if (it.a == centre) it.b else it.a }
            return around.indices.flatMap { i -> (i + 1 until around.size).map { j -> degrees(m.atoms[centre].position, m.atoms[around[i]].position, m.atoms[around[j]].position) } }
        }
        // Regular tetrahedra: four equal bonds, six angles of 109.47°.
        listOf("ammonium", "sulfate", "phosphate", "perchlorate", "permanganate", "chromate", "tetrafluoroborate").forEach { id ->
            val m = byId.getValue(id)
            assertEquals(id, 5, m.atoms.size)
            angles(m, 0).let { all -> assertEquals(id, 6, all.size); all.forEach { assertEquals(id, 109.47f, it, 0.1f) } }
        }
        // Flat triangles.
        listOf("carbonate", "nitrate").forEach { id ->
            val m = byId.getValue(id)
            m.atoms.forEach { assertEquals(id, 0f, it.position.z, 0.001f) }
            angles(m, 0).forEach { assertEquals(id, 120f, it, 0.1f) }
        }
        // Pyramids: three equal angles below 109.5° and the central atom out of the plane of the three.
        mapOf("sulfite" to 104f, "chlorate" to 106.4f).forEach { (id, degrees) ->
            val m = byId.getValue(id)
            angles(m, 0).let { all -> assertEquals(id, 3, all.size); all.forEach { assertEquals(id, degrees, it, 0.1f) } }
            assertTrue(id, m.atoms[0].position.y - m.atoms[1].position.y > 0.4f)
        }
        assertEquals(115f, angles(byId.getValue("nitrite"), 0).single(), 0.1f)
        // The octahedron: twelve right angles and three straight lines.
        angles(byId.getValue("hexafluorophosphate"), 0).let { all ->
            assertEquals(12, all.count { abs(it - 90f) < 0.1f })
            assertEquals(3, all.count { abs(it - 180f) < 0.1f })
        }
        // Three in a line.
        listOf("thiocyanate", "azide", "triiodide").forEach { id -> assertEquals(id, 180f, angles(byId.getValue(id), 0).single(), 0.1f) }
        // Hydrogencarbonate is flat; its two short bonds are 124.5° apart and each is 117.75° from the long one.
        byId.getValue("hydrogencarbonate").let { m ->
            m.atoms.forEach { assertEquals(0f, it.position.z, 0.001f) }
            assertEquals(listOf(117.75f, 117.75f, 124.5f), angles(m, 0).sorted().map { Math.round(it * 100f) / 100f })
            assertEquals(1, m.atoms.count { it.symbol == "H" })
        }
        // Thiosulfate: one sulfur holds everything, the other is bonded to it alone; O–S–O follows from S–S–O = 108.5°.
        byId.getValue("thiosulfate").let { m ->
            val sulfurs = m.atoms.indices.filter { m.atoms[it].symbol == "S" }
            assertEquals(listOf(1, 4), sulfurs.map { bondsOf(m, it).size }.sorted())
            assertEquals(listOf(108.5f, 108.5f, 108.5f, 110.4f, 110.4f, 110.4f), angles(m, sulfurs.first { bondsOf(m, it).size == 4 }).sorted().map { Math.round(it * 10f) / 10f })
        }
        // Dichromate: one oxygen bonded to both chromiums, each chromium with four oxygens, the bridge bent at 126°.
        byId.getValue("dichromate").let { m ->
            val chromiums = m.atoms.indices.filter { m.atoms[it].symbol == "Cr" }
            chromiums.forEach { cr -> assertEquals(4, bondsOf(m, cr).size); angles(m, cr).forEach { assertEquals(109.47f, it, 0.1f) } }
            val bridge = m.atoms.indices.single { m.atoms[it].symbol == "O" && bondsOf(m, it).size == 2 }
            assertTrue(m.atoms[bridge].group)
            assertEquals(126f, degrees(m.atoms[bridge].position, m.atoms[chromiums[0]].position, m.atoms[chromiums[1]].position), 0.1f)
            assertEquals(1.78f, length(m, bridge, chromiums[0]), 0.005f)
        }
    }

    @Test
    fun `compared ions point at each other or at a molecule of the library`() {
        Ions.ALL.forEach { m ->
            val other = m.compareWith ?: return@forEach
            assertNotNull(m.id, m.compareNote)
            // The other one has its own line for the table (it may itself be compared with a third).
            assertNotNull(m.id, library.getValue(other).compareNote)
        }
        assertEquals("bf3", byId.getValue("tetrafluoroborate").compareWith)
    }

    @Test
    fun `an ion of two elements is listed under its pair, after the compounds that were there before`() {
        val two = Ions.ALL.filter { it.symbols.size == 2 }
        assertEquals(16, two.size)
        two.forEach { m ->
            val rows = Compounds.between(m.symbols.first(), m.symbols.last())
            val row = rows.single { it.moleculeId == m.id }
            assertEquals(m.id, CompoundKind.ION, row.kind)
            assertEquals(m.id, m.condensed, row.shown)
            assertTrue(m.id, row.note.zh.isNotBlank() && row.note.en.isNotBlank() && row.source.zh.isNotBlank() && row.source.en.isNotBlank())
            // The pair had compounds already, so no "no reaction" verdict turns into "not directly" because of an ion.
            assertTrue(m.id, rows.any { it.kind != CompoundKind.ION })
            assertTrue(m.id, rows.dropWhile { it.kind != CompoundKind.ION }.all { it.kind == CompoundKind.ION })
        }
        assertEquals(16, Compounds.ALL.values.flatten().count { it.kind == CompoundKind.ION })
    }

    @Test
    fun `an ion of three elements is listed under its three, and linked reactions exist and contain the ion's elements`() {
        val three = Ions.ALL.filter { it.symbols.size == 3 }
        assertEquals(listOf("hydrogencarbonate", "thiocyanate"), three.map { it.id })
        three.forEach { m ->
            val rows = Compounds.TERNARY.getValue(m.symbols)
            assertEquals(m.id, CompoundKind.ION, rows.single { it.moleculeId == m.id }.kind)
            assertTrue(m.id, rows.dropWhile { it.kind != CompoundKind.ION }.all { it.kind == CompoundKind.ION })
        }
        val reactions = com.example.elementspace.p7c3a91e4.data.repository.BundledReactionRepository()
        // Every ion but ClO4- and PF6- has a reaction of the library since v1.83.0 (no checked source was found for those two).
        assertEquals(listOf("perchlorate", "hexafluorophosphate"), Ions.ALL.filter { it.reactionIds.isEmpty() }.map { it.id })
        Ions.ALL.forEach { m ->
            m.reactionIds.forEach { id ->
                val reaction = reactions.reaction(id)
                assertNotNull("${m.id} -> $id", reaction)
                val inEquation = (reaction!!.reactants + reaction.products).flatMap { ChemicalFormula.count(it.formula).keys }.toSet()
                assertTrue("${m.id} -> $id", inEquation.containsAll(m.symbols))
            }
        }
    }
}
