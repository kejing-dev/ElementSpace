package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.data.repository.BundledElementRepository
import com.example.elementspace.p7c3a91e4.data.repository.BundledMoleculeRepository
import com.example.elementspace.p7c3a91e4.data.repository.BundledReactionRepository
import com.example.elementspace.p7c3a91e4.data.repository.EverydayThings
import com.example.elementspace.p7c3a91e4.domain.model.ThingInside
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class EverydayThingsTest {
    private val elements = BundledElementRepository()
    private val models = File("src/main/assets/models/things")

    @Test
    fun `every thing has a model, a size entry, both languages and real elements`() {
        val index = File(models, "index.json").readText()
        assertTrue(EverydayThings.ALL.size >= 33)
        assertEquals(EverydayThings.ALL.size, EverydayThings.ALL.map { it.id }.toSet().size)
        EverydayThings.ALL.forEach { thing ->
            assertTrue("${thing.id}.glb", File(models, "${thing.id}.glb").length() > 1000)
            assertTrue("${thing.id} in index.json", index.contains("\"${thing.id}\""))
            assertTrue(thing.name.zh.isNotBlank() && thing.name.en.isNotBlank() && thing.line.zh.isNotBlank() && thing.line.en.isNotBlank())
            thing.symbols.forEach { symbol -> assertTrue("${thing.id} $symbol", elements.elements().any { it.symbol == symbol }) }
            assertEquals(thing.id, thing.inside == null, thing.insideLabel == null)
        }
    }

    @Test
    fun `what is inside a thing exists in the app`() {
        val reactions = BundledReactionRepository()
        val molecules = BundledMoleculeRepository()
        EverydayThings.ALL.forEach { thing ->
            when (val inside = thing.inside) {
                is ThingInside.Molecule -> assertNotNull(thing.id, molecules.molecule(inside.id))
                is ThingInside.Reaction -> assertNotNull(thing.id, reactions.reaction(inside.id))
                is ThingInside.Allotrope -> {
                    assertTrue(thing.id, inside.index in elements.allotropes(inside.atomicNumber).indices)
                    // The lattice opens in this element's own Volume, so the thing must be on its card.
                    assertTrue(thing.id, elements.element(inside.atomicNumber)!!.symbol in thing.symbols)
                }
                null -> Unit
            }
        }
    }

    @Test
    fun `things with an action say what it does in both languages`() {
        val acting = EverydayThings.ALL.filter { it.action != null }
        assertTrue(acting.map { it.id }.containsAll(listOf("match", "cola", "bulb", "neon")))
        acting.forEach { t ->
            val a = t.action!!
            assertTrue(t.id, a.on.zh.isNotBlank() && a.on.en.isNotBlank() && a.off.zh.isNotBlank() && a.off.en.isNotBlank())
            // A switch works the thing's own light; anything else must show something.
            assertTrue(t.id, if (a.switch) t.glows && a.effects.isEmpty() else a.effects.isNotEmpty())
        }
    }

    @Test
    fun `a plain colour is only for a model that came without a texture`() {
        // The GLB's JSON chunk names an image when the model carries its own texture.
        EverydayThings.ALL.forEach { thing ->
            val textured = File(models, "${thing.id}.glb").readBytes().let { String(it, 0, minOf(it.size, 200_000), Charsets.ISO_8859_1) }.contains("\"images\"")
            // The magnet's texture is plain grey and is tinted red on purpose.
            if (thing.tint != null && thing.id != "magnet") assertTrue("${thing.id} is textured, a tint would stain it", !textured)
            if (thing.metal) assertNotNull(thing.id, thing.tint)
            if (thing.glow != null) assertTrue(thing.id, thing.glows)
        }
    }
}
