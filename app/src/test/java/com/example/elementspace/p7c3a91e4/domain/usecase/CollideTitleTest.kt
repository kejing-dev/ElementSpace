package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.data.repository.BundledElementRepository
import com.example.elementspace.p7c3a91e4.domain.model.AppLanguage
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** QA #33: the 碰一碰 title lists every element picked (q33-2), and an orbital count has no colon of its own (q33-1). */
class CollideTitleTest {
    private val all = BundledElementRepository().elements()
    private fun el(symbol: String) = all.first { it.symbol == symbol }

    @Test
    fun `the title lists the pair, then the third and fourth in the order picked`() {
        val glycine = collideTitleElements(listOf(el("C"), el("O")), listOf("H", "N"), all)
        assertEquals("C 碳  +  O 氧  +  H 氢  +  N 氮", collideTitle(glycine, AppLanguage.ZH))
        assertEquals("C Carbon  +  O Oxygen  +  H Hydrogen  +  N Nitrogen", collideTitle(glycine, AppLanguage.EN))
        assertEquals("Na 钠  +  Cl 氯", collideTitle(collideTitleElements(listOf(el("Na"), el("Cl")), emptyList(), all), AppLanguage.ZH))
    }

    @Test
    fun `the line above the table gives symbols in English and names in Chinese`() {
        val glycine = collideTitleElements(listOf(el("C"), el("O")), listOf("H", "N"), all)
        assertEquals("C  +  O  +  H  +  N", collideLine(glycine, AppLanguage.EN))
        assertEquals("C 碳  +  O 氧  +  H 氢  +  N 氮", collideLine(glycine, AppLanguage.ZH))
        assertEquals("Pr  +  Nd", collideLine(listOf(el("Pr"), el("Nd")), AppLanguage.EN))
    }

    @Test
    fun `both result cards title what is picked`() {
        val ui = File("src/main/java/com/example/elementspace/p7c3a91e4/ui")
        val side = File(ui, "common/SideCard.kt").readText()
        assertTrue(side.contains("collideTitleElements(listOf(outcome.a, outcome.b), picked.value, elements)"))
        assertTrue(side.contains("onPicked = { picked.value = it }"))
        // The table keeps what is picked in its state, so the line above the table says the same (q34-2).
        val overlay = File(ui, "table/components/SettingsOverlays.kt").readText()
        assertTrue(overlay.contains("collideTitleElements(listOf(outcome.a, outcome.b), outcome.extras, elements)"))
        assertTrue(overlay.contains("onPicked = { onEvent(PeriodicTableEvent.CollideExtrasPicked(it)) }"))
        val screen = File(ui, "table/PeriodicTableScreen.kt").readText()
        assertTrue(screen.contains("collideTitleElements(listOf(it.a, it.b), it.extras, state.elements)"))
        assertTrue(screen.contains("usecase.collideLine("))
    }

    @Test
    fun `an orbital count is not a second label`() {
        val res = File("src/main/res")
        val en = File(res, "values/strings.xml").readText()
        assertTrue(en.contains("<string name=\"mol_box_count\">%1\$d orbitals</string>"))
        assertTrue(en.contains("<string name=\"mol_box_count_one\">1 orbital</string>"))
        assertFalse(en.contains("orbitals: %1"))
        assertTrue(File(res, "values-zh/strings.xml").readText().contains("<string name=\"mol_box_count_one\">1 个轨道</string>"))
    }
}
