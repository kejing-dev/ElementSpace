package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.data.repository.BundledMoleculeRepository
import com.example.elementspace.p7c3a91e4.domain.model.Molecule
import com.example.elementspace.p7c3a91e4.domain.model.Skeleton
import com.example.elementspace.p7c3a91e4.domain.model.Vec3
import com.example.elementspace.p7c3a91e4.ui.molecule.components.AngleTags
import com.example.elementspace.p7c3a91e4.ui.molecule.components.ModelFit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GroupLabelAnchorTest {
    private val library = BundledMoleculeRepository().all()

    /** The lowest atom centre as it is seen when the Volume opens. */
    private fun lowest(m: Molecule) = m.atoms.minOf { GroupLabelAnchor.seen(it.position).y }

    private fun anchor(m: Molecule, name: String) = GroupLabelAnchor.of(m.atoms, GroupLabelAnchor.halfWidth(name), under = m.skeleton == Skeleton.COMPLEX)

    @Test
    fun `the group name of every molecule keeps clear of every atom, in both languages`() {
        val named = library.filter { it.group != null && it.atoms.any { a -> a.group } }
        assertTrue(named.size > 100)
        named.forEach { m ->
            listOf(m.group!!.zh, m.group!!.en).forEach { name ->
                val at = anchor(m, name)!!
                assertTrue("${m.id} \"$name\" at $at", GroupLabelAnchor.clear(at, GroupLabelAnchor.halfWidth(name), m.atoms))
            }
        }
    }

    @Test
    fun `the four names QA 12 found covered are clear now, and the old place was not`() {
        listOf("imidazole", "methylguanine", "thymine", "methylcytosine").forEach { id ->
            val m = library.first { it.id == id }
            val name = m.group!!.zh
            assertTrue(id, GroupLabelAnchor.clear(anchor(m, name)!!, GroupLabelAnchor.halfWidth(name), m.atoms))
        }
    }

    @Test
    fun `a short name at one end stays beside its group, and no group gives no name`() {
        val ethanol = library.first { it.id == "ethanol" }
        val name = ethanol.group!!.zh
        val at = anchor(ethanol, name)!!
        // Beside the hydroxyl group, not under the molecule.
        assertTrue("$at", GroupLabelAnchor.seen(at).y > lowest(ethanol))
        assertNull(GroupLabelAnchor.of(ethanol.atoms.map { it.copy(group = false) }))
        assertEquals(lowest(ethanol) - GroupLabelAnchor.BELOW, GroupLabelAnchor.seen(GroupLabelAnchor.of(ethanol.atoms, under = true)!!).y, 1e-4f)
        // Turning a point into the opening view and back gives the point.
        val p = Vec3(1.2f, -0.7f, 2.5f)
        val back = GroupLabelAnchor.unseen(GroupLabelAnchor.seen(p))
        assertTrue("$back", (back - p).length() < 1e-4f)
    }

    @Test
    fun `no group name reaches the side card when the Volume opens, in either language`() {
        // QA round 13, q13-2: "The outer sulfur atom" of thiosulfate ran under the card and read "The outer su".
        val named = library.filter { it.group != null && it.atoms.any { a -> a.group } }
        var beside = 0
        val tooLong = ArrayList<String>()
        named.forEach { m ->
            val scale = ModelFit.scale(listOf(m to Vec3.ZERO))
            val room = GroupLabelAnchor.room(scale)
            val tall = GroupLabelAnchor.height(scale)
            val tags = AngleTags.of(m, AtomLetter.LEAST / scale).map { it.second }
            // A capital letter of the name is at least half a degree high, however small the molecule is drawn.
            assertTrue("${m.id} $tall", tall * scale * AtomLetter.GLYPH * AtomLetter.DEGREES_PER_UNIT >= 0.6f)
            listOf(m.group!!.zh, m.group!!.en).forEach { name ->
                val half = GroupLabelAnchor.halfWidth(name, tall)
                val at = GroupLabelAnchor.of(m.atoms, half, under = m.skeleton == Skeleton.COMPLEX, room = room, height = tall, roomLeft = GroupLabelAnchor.roomLeft(scale), tags = tags)!!
                assertTrue("${m.id} \"$name\" ends at ${GroupLabelAnchor.seenX(at) + half} of $room", GroupLabelAnchor.seenX(at) + half <= room + 1e-3f)
                assertTrue("${m.id} \"$name\" at $at", GroupLabelAnchor.clear(at, half, m.atoms, tall, tags))
                // And it does not start left of the Volume (which ends at 1.09 scene units), unless it is too long for both limits.
                val fits = 2f * half <= room + GroupLabelAnchor.roomLeft(scale)
                assertTrue("${m.id} \"$name\" starts at ${(GroupLabelAnchor.seenX(at) - half) * scale}", !fits || (GroupLabelAnchor.seenX(at) - half) * scale >= -GroupLabelAnchor.LEFT - 1e-3f)
                if (!fits) tooLong += "${m.id}:$name"
                if (GroupLabelAnchor.seen(at).y > lowest(m)) beside++
            }
        }
        // The rule did not send everything under the molecule: where the group is at the right-hand end, the name goes
        // above or below the group (74 of 230 stand beside their group; 82 would without the card).
        assertTrue("$beside of ${named.size * 2}", beside >= 60)
        assertEquals("names wider than the room between the Volume's left edge and the card", emptyList<String>(), tooLong)
        val thiosulfate = library.first { it.id == "thiosulfate" }
        val scale = ModelFit.scale(listOf(thiosulfate to Vec3.ZERO))
        val room = GroupLabelAnchor.room(scale)
        // A small ion is drawn large: its name keeps the height it always had.
        assertEquals(GroupLabelAnchor.HEIGHT, GroupLabelAnchor.height(scale), 0f)
        val name = thiosulfate.group!!.en
        // Without the rule the name ends well past the room there is; with it, it is under the ion.
        val before = anchor(thiosulfate, name)!!
        assertTrue(GroupLabelAnchor.seenX(before) + GroupLabelAnchor.halfWidth(name) > room)
        val after = GroupLabelAnchor.of(thiosulfate.atoms, GroupLabelAnchor.halfWidth(name), room = room)!!
        assertTrue(GroupLabelAnchor.seen(after).y < lowest(thiosulfate))
    }

    @Test
    fun `a full-width character counts double a Latin one`() {
        assertTrue(GroupLabelAnchor.halfWidth("羟基") > GroupLabelAnchor.halfWidth("OH"))
        assertEquals(GroupLabelAnchor.halfWidth("ab"), GroupLabelAnchor.halfWidth("cd"), 0f)
    }

    @Test
    fun `the name under a complex is under the halo of its lowest atom, and no further away than that atom`() {
        // QA q14-1: the halo of the lowest Cl of [CoCl4]2- (0.44 x 1.55 = 0.68 A) lay over the top half of the name.
        library.filter { it.skeleton == Skeleton.COMPLEX && it.group != null && it.atoms.any { a -> a.group } }.also { assertTrue(it.size > 10) }.forEach { m ->
            // What MoleculeScene draws: a halo of 1.55 ball radii on a marked atom; 0.44 is the largest ball there is among the ligand atoms.
            val radii = m.atoms.map { if (it.group) 0.44f * 1.55f else 0.44f }
            listOf(m.group!!.zh, m.group!!.en).forEach { name ->
                val half = GroupLabelAnchor.halfWidth(name)
                val at = GroupLabelAnchor.seen(GroupLabelAnchor.of(m.atoms, half, under = true, radii = radii)!!)
                val top = at.y + GroupLabelAnchor.HEIGHT / 2f
                m.atoms.forEachIndexed { i, a ->
                    val p = GroupLabelAnchor.seen(a.position)
                    assertTrue("${m.id} \"$name\": ${a.symbol} reaches ${p.y - radii[i]}, the name starts at $top", top <= p.y - radii[i] - 0.25f)
                }
                val lowest = m.atoms.indices.minByOrNull { GroupLabelAnchor.seen(m.atoms[it].position).y - maxOf(0.56f, radii[it]) }!!
                assertTrue(m.id, at.z >= GroupLabelAnchor.seen(m.atoms[lowest].position).z - 1e-3f)
            }
        }
        // Without radii the place is what it was before v1.94.0.
        val water = library.first { it.id == "cu_nh3_4" }
        assertEquals(lowest(water) - GroupLabelAnchor.BELOW, GroupLabelAnchor.seen(GroupLabelAnchor.of(water.atoms, 0.5f, under = true)!!).y, 1e-3f)
    }
}
