package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.data.repository.BundledElementRepository
import com.example.elementspace.p7c3a91e4.data.repository.BundledReactionRepository
import com.example.elementspace.p7c3a91e4.data.repository.ElementReactions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CollideElementsTest {
    private val elements = BundledElementRepository().elements().associateBy { it.symbol }
    private val collide = CollideElementsUseCase(BundledReactionRepository().all(), ElementReactions.NOTES)

    private fun hit(a: String, b: String) = collide(elements.getValue(a), elements.getValue(b))

    @Test
    fun `sodium and chlorine react and the reason names who loses and who gains`() {
        val r = hit("Na", "Cl") as CollideResult.Reacts
        assertTrue(r.reactions.any { it.id == "na_cl2" })
        assertTrue(r.why.zh, r.why.zh.contains("最外层只有 1 个电子") && r.why.zh.contains("再得 1 个就排满"))
        // Order of the two picks does not matter.
        assertEquals(r.reactions.map { it.id }, (hit("Cl", "Na") as CollideResult.Reacts).reactions.map { it.id })
    }

    @Test
    fun `non-metals share electrons and the pair leans to the more electronegative one`() {
        val r = hit("H", "O") as CollideResult.Reacts
        assertTrue(r.why.zh, r.why.zh.contains("共用电子对") && r.why.zh.contains("偏向得电子能力更强的氧"))
    }

    @Test
    fun `noble gases, two metals and atom-at-a-time elements do not react, each with its reason`() {
        assertTrue((hit("He", "O") as CollideResult.NoReaction).why.zh.contains("最外层 2 个电子已经排满"))
        assertTrue((hit("Ar", "Na") as CollideResult.NoReaction).why.zh.contains("最外层 8 个电子"))
        assertTrue((hit("Xe", "O") as CollideResult.NoReaction).why.zh.contains("只有氟"))
        assertTrue((hit("Fe", "Cu") as CollideResult.NoReaction).twoMetals)
        // Caesium and gold make an ionic compound (CsAu): the card must not say "an alloy, no reaction".
        assertTrue(hit("Cs", "Au") is CollideResult.NoCommonReaction)
        assertTrue(hit("Og", "H") is CollideResult.NoExperiment)
        assertTrue(hit("Xe", "F") is CollideResult.Reacts)
    }

    @Test
    fun `the verdict does not say no reaction above a list of alloys or compounds`() {
        fun verdict(a: String, b: String) = collideVerdict(hit(a, b), com.example.elementspace.p7c3a91e4.data.repository.Compounds.between(a, b))
        assertEquals(CollideVerdict.REACTS, verdict("Na", "Cl"))
        // Two metals with an alloy in the list; two metals with nothing listed; a noble gas with nothing; one with an oxide made another way.
        assertEquals(CollideVerdict.ALLOY, verdict("Os", "Ir"))
        assertEquals(CollideVerdict.ALLOY, verdict("Cu", "Zn"))
        assertEquals(CollideVerdict.NO_REACTION, verdict("He", "O"))
        assertEquals(CollideVerdict.NOT_DIRECTLY, verdict("Xe", "O"))
        assertEquals(CollideVerdict.UNKNOWN, verdict("Cs", "Au"))
        assertEquals(CollideVerdict.NO_EXPERIMENT, verdict("Og", "H"))
        // v1.84.0 (QA #12): the reason promises an alloy only where the verdict shows one.
        fun why(a: String, b: String) = collideWhy(hit(a, b) as CollideResult.NoReaction, com.example.elementspace.p7c3a91e4.data.repository.Compounds.between(a, b))
        listOf("Cu" to "Zn", "Fe" to "Ni", "Os" to "Ir").forEach { (a, b) ->
            assertEquals(CollideVerdict.ALLOY, verdict(a, b))
            assertTrue("$a+$b", why(a, b).zh.contains("得到的是合金") && why(a, b).en.contains("they form an alloy"))
        }
        listOf("Au" to "Pt", "Na" to "Au", "Li" to "Au").forEach { (a, b) ->
            assertEquals(CollideVerdict.NO_REACTION, verdict(a, b))
            assertTrue("$a+$b", !why(a, b).zh.contains("得到的是合金") && why(a, b).zh.contains("这里没有收录") && why(a, b).en.contains("not listed here"))
        }
        assertEquals((hit("He", "O") as CollideResult.NoReaction).why, why("He", "O"))
        // Every pair of elements: "no reaction" stands alone only where nothing is listed below it.
        val all = elements.values.toList()
        for (i in all.indices) for (j in i + 1 until all.size) {
            val made = com.example.elementspace.p7c3a91e4.data.repository.Compounds.between(all[i].symbol, all[j].symbol)
            if (collideVerdict(collide(all[i], all[j]), made) == CollideVerdict.NO_REACTION) assertTrue("${all[i].symbol}+${all[j].symbol}", made.isEmpty())
        }
    }

    @Test
    fun `pairs without a sourced reaction never get an invented one`() {
        assertEquals(CollideResult.NoCommonReaction, hit("C", "N"))
    }

    @Test
    fun `the common elements give plenty of reacting pairs`() {
        val common = listOf("H", "C", "N", "O", "F", "Na", "Mg", "Al", "Si", "P", "S", "Cl", "K", "Ca", "Fe", "Cu", "Zn", "Br", "I")
        var reacting = 0
        for (i in common.indices) for (j in i + 1 until common.size) if (hit(common[i], common[j]) is CollideResult.Reacts) reacting++
        assertTrue("$reacting reacting pairs", reacting >= 45)
    }

    @Test
    fun `ion text compares with the noble gas it now resembles`() {
        val na = IonText.explain(elements.getValue("Na"), 1, listOf(2, 8))
        assertTrue(na.zh, na.zh.contains("失去 1 个电子") && na.zh.contains("和氖原子一样"))
        val cl = IonText.explain(elements.getValue("Cl"), -1, listOf(2, 8, 8))
        assertTrue(cl.zh, cl.zh.contains("得到 1 个电子") && cl.zh.contains("和氩原子一样"))
    }
}
