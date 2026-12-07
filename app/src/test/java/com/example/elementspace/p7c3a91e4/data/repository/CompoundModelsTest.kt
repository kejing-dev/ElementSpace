package com.example.elementspace.p7c3a91e4.data.repository

import com.example.elementspace.p7c3a91e4.domain.model.Compound
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Every compound and alloy of 碰一碰 needs a 3D model that loads (v1.70.0): a molecule or a unit cell in the
 * library, or a sample GLB in assets/models/compounds. The rows written before this rule are listed in
 * src/test/resources/compounds-without-model.txt; that list may only get shorter. A new row without a model
 * is not in the list, so this test fails until it gets one.
 */
class CompoundModelsTest {
    private val molecules = BundledMoleculeRepository()
    private val folder = File("src/main/assets/models/compounds")
    private val index: Set<String> = Regex("\"([a-z0-9_]+)\":\\s*\\{").findAll(File(folder, "index.json").readText()).map { it.groupValues[1] }.toSet()
    private val pending: List<String> =
        File("src/test/resources/compounds-without-model.txt").readLines().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }

    private fun key(compound: Compound) = compound.formula ?: compound.name.en

    /** Why the sample GLB of [id] cannot be loaded, or null when it can. */
    private fun sampleProblem(id: String): String? {
        val file = File(folder, "$id.glb")
        if (!file.isFile) return "no file $id.glb"
        val bytes = file.readBytes()
        if (bytes.size < 20 || String(bytes, 0, 4, Charsets.US_ASCII) != "glTF") return "$id.glb is not a GLB"
        val header = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        if (header.getInt(8) != bytes.size) return "$id.glb is cut short"
        if (header.getInt(16) != 0x4E4F534A) return "$id.glb has no JSON chunk"
        val json = String(bytes, 20, header.getInt(12), Charsets.UTF_8)
        if (!json.contains("\"meshes\"")) return "$id.glb has no mesh"
        if (id !in index) return "$id is not in index.json (run tools/glb_index.py)"
        return null
    }

    /** Problems with the models [compound] names; empty when each of them loads. */
    private fun problems(compound: Compound): List<String> =
        listOfNotNull(
            compound.moleculeId?.let { id -> "molecule $id is not in the library".takeIf { molecules.molecule(id) == null } },
            compound.crystalId?.let { id -> "crystal $id is not in the library".takeIf { molecules.molecule(id) == null } },
            compound.sample?.let { sampleProblem(it.id) },
        )

    private fun hasModel(compound: Compound) = compound.moleculeId != null || compound.crystalId != null || compound.sample != null

    @Test
    fun everyModelACompoundNamesLoads() {
        val broken = Compounds.all().flatMap { compound -> problems(compound).map { "${key(compound)}: $it" } }
        assertTrue("models that do not load:\n" + broken.joinToString("\n"), broken.isEmpty())
    }

    @Test
    fun everyCompoundHasAModelOrIsOnTheOldList() {
        val missing = Compounds.all().filterNot(::hasModel).map(::key).distinct().filter { it !in pending }
        assertTrue(
            "these compounds have no 3D model (give each a molecule, a unit cell or a sample GLB; the old list is not to be added to):\n" + missing.joinToString("\n"),
            missing.isEmpty(),
        )
    }

    @Test
    fun theOldListOnlyShrinks() {
        val without = Compounds.all().filterNot(::hasModel).map(::key).toSet()
        val stale = pending.filter { it !in without }
        assertTrue("these now have a model (or are gone): take them off compounds-without-model.txt:\n" + stale.joinToString("\n"), stale.isEmpty())
        assertEquals("duplicate lines in compounds-without-model.txt", pending.size, pending.toSet().size)
        assertTrue("compounds-without-model.txt has grown: ${pending.size} lines, it had $OLD_LIST_SIZE in v1.70.0", pending.size <= OLD_LIST_SIZE)
    }

    @Test
    fun everySampleFileIsUsed() {
        assertEquals("sample ids no row uses (check the formula key in Compounds.SAMPLES)", emptyList<String>(), Compounds.unusedSamples())
        val used = Compounds.all().mapNotNull { it.sample?.id }.toSet()
        val files = folder.listFiles { file -> file.extension == "glb" }.orEmpty().map { it.nameWithoutExtension }.toSet()
        assertEquals("GLB files in models/compounds that no compound shows", emptySet<String>(), files - used)
        assertEquals("index.json entries without a compound", emptySet<String>(), index - used)
    }

    private companion object {
        /** Lines in compounds-without-model.txt when the rule came in. */
        const val OLD_LIST_SIZE = 199
    }
}
