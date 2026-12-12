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
        // v1.100.0: the answer stays, and with nitrogen it also says why nitrogen reacts so little (OpenStax §18.7).
        val note = collideNote(elements.getValue("C"), elements.getValue("N"), hit("C", "N"))!!
        assertTrue(note.text.zh.contains("三键") && note.text.en.contains("triple bond") && note.source.en.contains("§18.7"))
        assertEquals(note, collideNote(elements.getValue("N"), elements.getValue("Si"), hit("N", "Si")))
        // Only under that answer, and only with nitrogen.
        assertEquals(null, collideNote(elements.getValue("Li"), elements.getValue("N"), hit("Li", "N")))
        // (Carbon + phosphorus had no note until v1.102.0 gave phosphorus one; see below.)
        assertEquals(CollideResult.NoCommonReaction, hit("C", "P"))
        // v1.101.0: hydrogen has a note of its own (OpenStax §18.5), under the same answer only.
        assertEquals(CollideResult.NoCommonReaction, hit("H", "Fe"))
        val hydrogen = collideNote(elements.getValue("Fe"), elements.getValue("H"), hit("H", "Fe"))!!
        assertTrue(hydrogen.text.zh.contains("钙、锶、钡") && hydrogen.text.en.contains("group 1") && hydrogen.source.en.contains("§18.5"))
        assertEquals(hydrogen, collideNote(elements.getValue("H"), elements.getValue("B"), hit("B", "H")))
        assertEquals(null, collideNote(elements.getValue("H"), elements.getValue("Na"), hit("H", "Na")))
        assertEquals(null, collideNote(elements.getValue("H"), elements.getValue("P"), hit("H", "P")))
        // v1.101.0: hydrogen + carbon keeps its answer; its note is what Table 18.1 of §18.5 records, with no verdict added.
        assertEquals(CollideResult.NoCommonReaction, hit("H", "C"))
        val hc = collideNote(elements.getValue("C"), elements.getValue("H"), hit("H", "C"))!!
        assertTrue(hc.text.en, hc.text.en.contains("Table 18.1") && hc.text.en.contains("no conditions") && hc.text.zh.contains("没有写条件") && hc.source.en.contains("§18.5"))
        assertTrue(hc != hydrogen)
        // v1.101.0: boron and silicon have notes of their own (OpenStax §18.3), under the same answer only and after
        // nitrogen and hydrogen.
        assertEquals(CollideResult.NoCommonReaction, hit("B", "Fe"))
        val boron = collideNote(elements.getValue("Fe"), elements.getValue("B"), hit("B", "Fe"))!!
        assertTrue(boron.text.zh.contains("几乎所有金属") && boron.text.en.contains("nearly all metals") && boron.source.en.contains("§18.3"))
        // QA q18-1: that sentence is a general statement about metals, so the note says so and shows with a metal only.
        assertTrue(boron.general)
        assertEquals(null, collideNote(elements.getValue("B"), elements.getValue("C"), hit("B", "C")))
        assertEquals(CollideResult.NoCommonReaction, hit("Si", "Fe"))
        val silicon = collideNote(elements.getValue("Si"), elements.getValue("Fe"), hit("Si", "Fe"))!!
        assertTrue(silicon.text.zh.contains("四卤化物") && silicon.text.en.contains("tetrahalides") && silicon.source.en.contains("§18.3"))
        assertEquals(silicon, collideNote(elements.getValue("P"), elements.getValue("Si"), hit("P", "Si")))
        assertEquals(null, collideNote(elements.getValue("Si"), elements.getValue("Mg"), hit("Si", "Mg")))
        assertEquals(hydrogen, collideNote(elements.getValue("Si"), elements.getValue("H"), hit("H", "Si")))
        assertEquals(silicon, collideNote(elements.getValue("B"), elements.getValue("Si"), hit("B", "Si")))
        assertTrue(!silicon.general && !hydrogen.general && !note.general)
        if (hit("B", "Ge") == CollideResult.NoCommonReaction) {
            val room = collideNote(elements.getValue("B"), elements.getValue("Ge"), hit("B", "Ge"))!!
            assertTrue(!room.general && room.text.zh.contains("常温") && !room.text.zh.contains("几乎所有金属") && !room.text.en.contains("nearly all metals"))
        }
        // v1.102.0: phosphorus, arsenic, antimony and tellurium have notes of their own; carbon has one with a
        // transition metal only. Same answer only, after nitrogen, hydrogen, boron and silicon.
        fun note(a: String, b: String) = collideNote(elements.getValue(a), elements.getValue(b), hit(a, b))
        assertEquals(CollideResult.NoCommonReaction, hit("P", "Fe"))
        val phosphorus = note("Fe", "P")!!
        assertTrue(phosphorus.text.zh.contains("活泼的非金属") && phosphorus.text.en.contains("active nonmetal") && phosphorus.source.en.contains("§18.8"))
        // QA q19-1: with a transition metal §19.1's general sentence comes first, and the label is "only a general statement".
        assertTrue(phosphorus.general && phosphorus.text.zh.startsWith("d 区和 f 区元素都能和非金属反应") && phosphorus.source.en.contains("§19.1") && phosphorus.source.en.contains("§18.4"))
        assertEquals(phosphorus, note("Cu", "P"))
        val plain = note("P", "C")!!
        assertTrue(!plain.general && plain.text.zh.startsWith("磷是活泼的非金属") && !plain.source.en.contains("§19.1"))
        assertEquals(plain, note("P", "As"))
        assertEquals(silicon, note("P", "Si"))
        assertEquals(null, note("P", "Cl"))
        val arsenic = note("As", "Fe")!!
        assertTrue(arsenic.text.zh.contains("砷化物") && arsenic.text.en.contains("arsenides") && arsenic.source.en.contains("§18.3"))
        assertEquals(arsenic, note("Sb", "As"))
        val antimony = note("Sb", "Fe")!!
        assertTrue(antimony.text.zh.contains("Sb₂S₃") && antimony.text.en.contains("trihalides"))
        assertEquals(antimony, note("B", "Sb"))
        assertEquals(null, note("Sb", "S"))
        val tellurium = note("Te", "Fe")!!
        assertTrue(tellurium.text.zh.contains("大多数元素") && tellurium.text.en.contains("most elements"))
        assertEquals(tellurium, note("C", "Te"))
        // QA q18-1: "combines directly with most elements" is a general statement too.
        assertTrue(tellurium.general && !arsenic.general && !antimony.general)
        // QA q19-1: tellurium's own sentence shows with every partner, before the partner's note.
        listOf("H", "N", "Si", "P", "As", "Sb").forEach { assertEquals(it, tellurium, note("Te", it)) }
        assertEquals(arsenic, note("B", "As"))
        val carbon = note("C", "Fe")!!
        assertTrue(carbon.text.zh.contains("还原剂") && carbon.text.en.contains("reducing agent") && carbon.source.en.contains("§19.1"))
        assertTrue(carbon.general && carbon.text.en.startsWith("Both the d- and f-block elements react with nonmetals"))
        assertEquals(carbon, note("Zn", "C"))
        assertEquals(null, note("C", "Na"))
        assertEquals(null, note("C", "W"))
        assertEquals(hc, note("C", "H"))
    }

    @Test
    fun `a family rule from the textbook answers pairs the library has no equation for`() {
        val ti = hit("Ti", "F") as CollideResult.ReactsByRule
        assertTrue(ti.why.zh, ti.why.zh.contains("过渡金属") && ti.why.zh.contains("最高价态"))
        assertTrue(ti.source.en, ti.source.en.contains("§19.1"))
        assertTrue(!(hit("Br", "Ti") as CollideResult.ReactsByRule).why.zh.contains("最高价态"))
        assertTrue((hit("Nd", "I") as CollideResult.ReactsByRule).why.en.contains("lanthanide"))
        assertTrue((hit("U", "Br") as CollideResult.ReactsByRule).why.en.contains("actinide"))
        // QA q16-5 P6: group 12 is not a transition element in §19.1, so cadmium and mercury are not given its sentence;
        // with fluorine they have the sentence of §18.11.
        assertEquals(CollideResult.NoCommonReaction, hit("Cd", "Br"))
        assertTrue((hit("Cd", "F") as CollideResult.ReactsByRule).source.en.contains("§18.11"))
        assertTrue((hit("Hg", "F") as CollideResult.ReactsByRule).source.en.contains("§18.11"))
        // QA q16-5 P2: palladium and oxygen, as §19.1 has it.
        assertTrue((hit("Pd", "O") as CollideResult.NoReaction).why.en.contains("except palladium"))
        // A sentence of OpenStax's names its section; gold, platinum and silver with oxygen are worded by the app and name none.
        assertTrue((hit("Pd", "O") as CollideResult.NoReaction).source!!.en.contains("§19.1"))
        assertTrue((hit("O", "Cl") as CollideResult.NoReaction).source!!.en.contains("§18.9"))
        assertTrue((hit("C", "Cl") as CollideResult.NoReaction).source!!.en.contains("§18.11"))
        assertTrue((hit("H", "P") as CollideResult.NoReaction).source!!.en.contains("§18.5"))
        assertEquals(null, (hit("Au", "O") as CollideResult.NoReaction).source)
        assertEquals(null, (hit("Fe", "Cu") as CollideResult.NoReaction).source)
        assertTrue((hit("B", "Te") as CollideResult.NoReaction).source!!.en.contains("§18.3"))
        assertTrue((hit("S", "I") as CollideResult.NoReaction).source!!.en.contains("§18.11"))
        // QA q16-5 P2b: an alkali metal and nitrogen, from §18.7.
        // QA q17-4: no longer "they combine"; both sentences of §18.7 stand as a note under "no common direct reaction".
        for (metal in listOf("Na", "K", "Rb", "Cs")) assertEquals(metal, CollideResult.NoCommonReaction, hit(metal, "N"))
        val nan = collideNote(elements.getValue("N"), elements.getValue("Na"), hit("Na", "N"))!!
        assertTrue(nan.text.zh, nan.text.zh.contains("金属氮化物") && nan.text.zh.contains("Li₃N") && nan.text.zh.contains("没有给出钠和氮气的方程式") && nan.source.en.contains("§18.7"))
        assertTrue(nan.text.en, nan.text.en.contains("no equation for sodium and nitrogen"))
        assertTrue(nan != collideNote(elements.getValue("C"), elements.getValue("N"), hit("C", "N")))
        assertTrue(hit("Li", "N") is CollideResult.Reacts)
        val na = hit("P", "Na") as CollideResult.ReactsByRule
        assertTrue(na.why.zh, na.why.zh.contains("钠是碱金属") && na.source.en.contains("§18.1"))
        assertEquals(CollideVerdict.BY_RULE, collideVerdict(na, emptyList()))
        // v1.99.0: a metal with sulfur, from §18.10.
        val w = hit("S", "W") as CollideResult.ReactsByRule
        assertTrue(w.why.zh, w.why.zh.contains("钨是金属") && w.why.zh.contains("二元硫化物") && w.source.en.contains("§18.10"))
        assertTrue(hit("Bi", "S") is CollideResult.ReactsByRule)
        assertEquals(CollideResult.NoCommonReaction, hit("Au", "S"))
        // A post-transition metal is not given the d-block sentence about halogens.
        assertTrue(hit("Pb", "Br") !is CollideResult.ReactsByRule)
        // v1.100.0: fluorine with the elements that had no answer, from §18.11; oxygen, nitrogen and the radioactive ones are left out.
        val tl = hit("Tl", "F") as CollideResult.ReactsByRule
        assertTrue(tl.why.zh, tl.why.zh.contains("最强的氧化剂") && tl.why.zh.contains("铊和氟") && tl.source.en.contains("§18.11"))
        assertTrue(hit("F", "I") is CollideResult.ReactsByRule)
        for ((a, b) in listOf("F" to "O", "F" to "N", "F" to "Po")) assertEquals("$a + $b", CollideResult.NoCommonReaction, hit(a, b))
        // v1.100.0: pairs the book says do not combine directly (§18.9, §18.11).
        assertTrue((hit("O", "Cl") as CollideResult.NoReaction).why.zh.contains("卤素不和氧气直接反应"))
        assertEquals((hit("O", "Cl") as CollideResult.NoReaction).why, (hit("I", "O") as CollideResult.NoReaction).why)
        // QA q17-2: all three say "not directly", bromine too, although the library lists no oxide of bromine.
        for (halogen in listOf("Cl", "Br", "I")) {
            assertEquals(halogen, CollideVerdict.NOT_DIRECTLY, collideVerdict(hit("O", halogen), com.example.elementspace.p7c3a91e4.data.repository.Compounds.between("O", halogen)))
        }
        assertEquals(CollideVerdict.NO_REACTION, collideVerdict(hit("S", "I"), com.example.elementspace.p7c3a91e4.data.repository.Compounds.between("S", "I")))
        assertTrue((hit("Cl", "N") as CollideResult.NoReaction).why.en.contains("notable exceptions"))
        assertTrue(hit("C", "Cl") is CollideResult.NoReaction)
        assertEquals(CollideResult.NoCommonReaction, hit("C", "Br"))
        // v1.100.0: boron with carbon, phosphorus, sulfur and selenium, from §18.3; hydrogen and the metalloids are left out.
        val bs = hit("S", "B") as CollideResult.ReactsByRule
        assertTrue(bs.why.zh, bs.why.zh.contains("温度更高时") && bs.why.zh.contains("硫和硼") && bs.source.en.contains("§18.3"))
        for (x in listOf("C", "P", "Se")) assertTrue(x, hit("B", x) is CollideResult.ReactsByRule)
        for (x in listOf("H", "Si", "As")) assertEquals(x, CollideResult.NoCommonReaction, hit("B", x))
        assertTrue(hit("B", "Te") is CollideResult.NoReaction)
        // The library's own equation wins over the rule.
        assertTrue(hit("Fe", "Cl") is CollideResult.Reacts)
        // Left out on purpose: see factory polish/v1.97.0-rule-sources.md.
        for ((a, b) in listOf("Tc" to "Cl", "Pu" to "F", "Mo" to "I", "Os" to "I", "K" to "C", "Mg" to "P")) {
            assertEquals("$a + $b", CollideResult.NoCommonReaction, hit(a, b))
        }
        assertTrue(hit("At", "Ti") is CollideResult.NoExperiment)
        val all = elements.values.toList()
        var byRule = 0
        for (i in all.indices) for (j in i + 1 until all.size) if (collide(all[i], all[j]) is CollideResult.ReactsByRule) byRule++
        // 159 of v1.99.0 − 4 of group 12 + 13 with fluorine + 4 with boron (the 4 alkali metal + nitrogen of v1.100.0
        // went back to a note in v1.101.0, QA q17-4).
        assertEquals(172, byRule)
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
