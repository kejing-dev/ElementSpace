package com.example.elementspace.p7c3a91e4.ui.table

import com.example.elementspace.p7c3a91e4.data.repository.BundledElementRepository
import com.example.elementspace.p7c3a91e4.data.repository.InMemorySessionRepository
import com.example.elementspace.p7c3a91e4.domain.model.AppLanguage
import com.example.elementspace.p7c3a91e4.domain.model.ElementCategory
import com.example.elementspace.p7c3a91e4.domain.model.TrendProperty
import com.example.elementspace.p7c3a91e4.domain.usecase.FilterElementsUseCase
import com.example.elementspace.p7c3a91e4.domain.usecase.TrendScaleUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PeriodicTableViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private lateinit var session: InMemorySessionRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        session = InMemorySessionRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() =
        PeriodicTableViewModel(BundledElementRepository(), session, FilterElementsUseCase(), TrendScaleUseCase())

    @Test
    fun `initial state shows all elements in the basic category colouring`() = runTest {
        val state = viewModel().state.value
        assertEquals(118, state.elements.size)
        assertEquals(118, state.matches.size)
        assertFalse(state.filtering)
        assertEquals(TrendProperty.CATEGORY, state.trend)
        assertNull(state.trendScale)
    }

    @Test
    fun `search narrows the matches and an unknown query reports no match`() = runTest {
        val vm = viewModel()
        vm.onEvent(PeriodicTableEvent.QueryChanged("Fe"))
        assertEquals(setOf(26), vm.state.value.matches)
        assertTrue(vm.state.value.filtering)

        vm.onEvent(PeriodicTableEvent.QueryChanged("zzzz"))
        assertTrue(vm.state.value.noMatch)

        vm.onEvent(PeriodicTableEvent.QueryChanged(""))
        assertEquals(118, vm.state.value.matches.size)
    }

    @Test
    fun `toggling a category twice clears the filter`() = runTest {
        val vm = viewModel()
        vm.onEvent(PeriodicTableEvent.CategoryToggled(ElementCategory.HALOGEN))
        assertEquals(setOf(9, 17, 35, 53, 85, 117), vm.state.value.matches)
        vm.onEvent(PeriodicTableEvent.CategoryToggled(ElementCategory.HALOGEN))
        assertNull(vm.state.value.category)
        assertEquals(118, vm.state.value.matches.size)
    }

    @Test
    fun `selecting a trend colours by it and selecting category returns to the basic view`() = runTest {
        val vm = viewModel()
        vm.onEvent(PeriodicTableEvent.TrendSelected(TrendProperty.ELECTRONEGATIVITY))
        assertEquals(TrendProperty.ELECTRONEGATIVITY, vm.state.value.trend)
        assertNotNull(vm.state.value.trendScale)

        vm.onEvent(PeriodicTableEvent.TrendSelected(TrendProperty.CATEGORY))
        assertEquals(TrendProperty.CATEGORY, vm.state.value.trend)
        assertNull(vm.state.value.trendScale)
    }

    @Test
    fun `selecting elements requests volumes and the fourth replaces the oldest`() = runTest {
        val vm = viewModel()
        for (z in listOf(6, 8, 11)) {
            vm.onEvent(PeriodicTableEvent.ElementSelected(z))
            assertEquals(AtomWindowRequest(open = z, close = null), vm.state.value.windowRequest)
            vm.onEvent(PeriodicTableEvent.WindowRequestHandled)
        }
        vm.onEvent(PeriodicTableEvent.ElementSelected(26))
        advanceUntilIdle()

        val state = vm.state.value
        assertEquals(AtomWindowRequest(open = 26, close = 6), state.windowRequest)
        assertEquals(6, state.replacedNotice?.atomicNumber)
        assertEquals(listOf(8, 11, 26), state.openAtoms)
    }

    @Test
    fun `selecting an unknown element does nothing`() = runTest {
        val vm = viewModel()
        vm.onEvent(PeriodicTableEvent.ElementSelected(999))
        assertNull(vm.state.value.windowRequest)
    }

    @Test
    fun `language choice is shared through the session and closes the menu`() = runTest {
        val vm = viewModel()
        vm.onEvent(PeriodicTableEvent.LanguageMenuVisible(true))
        vm.onEvent(PeriodicTableEvent.LanguageSelected(AppLanguage.EN))
        advanceUntilIdle()

        assertEquals(AppLanguage.EN, session.language.value)
        assertEquals(AppLanguage.EN, vm.state.value.language)
        assertFalse(vm.state.value.languageMenuOpen)
    }

    @Test
    fun `back closes exit confirm, then how-to, then the settings menu, and otherwise does nothing`() = runTest {
        val vm = viewModel()
        vm.onEvent(PeriodicTableEvent.HowToVisible(true))
        assertTrue(vm.state.value.howToOpen)
        vm.onEvent(PeriodicTableEvent.ExitConfirmVisible(true))
        assertTrue(vm.state.value.exitConfirmOpen)
        assertFalse(vm.state.value.howToOpen)
        vm.onEvent(PeriodicTableEvent.BackPressed)
        assertFalse(vm.state.value.overlayOpen)
        vm.onEvent(PeriodicTableEvent.LanguageMenuVisible(true))
        vm.onEvent(PeriodicTableEvent.BackPressed)
        assertFalse(vm.state.value.languageMenuOpen)
        val before = vm.state.value
        vm.onEvent(PeriodicTableEvent.BackPressed)
        assertEquals(before, vm.state.value)
    }

    @Test
    fun `leaving or switching a guided path keeps its step and picking it again carries on`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        vm.onEvent(PeriodicTableEvent.GuideStarted("sodium_water"))
        vm.onEvent(PeriodicTableEvent.GuideNext)
        vm.onEvent(PeriodicTableEvent.GuideNext)
        assertEquals(2, vm.state.value.guide?.step)
        // Switching to another path, then leaving that one too.
        vm.onEvent(PeriodicTableEvent.GuideStarted("table_salt"))
        assertEquals(0, vm.state.value.guide?.step)
        vm.onEvent(PeriodicTableEvent.GuideNext)
        vm.onEvent(PeriodicTableEvent.GuideExit)
        assertEquals(null, vm.state.value.guide)
        assertEquals(mapOf("sodium_water" to 2, "table_salt" to 1), vm.state.value.guideSaved)
        vm.onEvent(PeriodicTableEvent.GuideStarted("sodium_water"))
        assertEquals(2, vm.state.value.guide?.step)
    }

    @Test
    fun `a guided collide shows its result on the card of the volume in front and the next step clears it`() = runTest {
        val viewModel = PeriodicTableViewModel(BundledElementRepository(), session, FilterElementsUseCase(), TrendScaleUseCase(), volumeInFront = { true })
        viewModel.onEvent(PeriodicTableEvent.GuideStarted("table_salt"))
        repeat(3) { viewModel.onEvent(PeriodicTableEvent.GuideNext) }
        advanceUntilIdle()

        val shown = session.guideCollide.value
        assertNotNull(shown)
        assertEquals(listOf(11, 17), listOf(shown!!.a.atomicNumber, shown.b.atomicNumber))
        assertTrue(shown.result is com.example.elementspace.p7c3a91e4.domain.usecase.CollideResult.Reacts)
        // Nothing on the table window, which is dimmed behind the volume.
        assertNull(viewModel.state.value.collideOutcome)
        assertFalse(viewModel.state.value.collideMode)

        viewModel.onEvent(PeriodicTableEvent.GuideNext)
        assertNull(session.guideCollide.value)
    }

    @Test
    fun `a guided collide with no volume in front shows its result on the table and leaving the path clears the card`() = runTest {
        val table = viewModel()
        table.onEvent(PeriodicTableEvent.GuideStarted("table_salt"))
        repeat(3) { table.onEvent(PeriodicTableEvent.GuideNext) }
        assertNotNull(table.state.value.collideOutcome)
        assertNull(session.guideCollide.value)

        val front = PeriodicTableViewModel(BundledElementRepository(), session, FilterElementsUseCase(), TrendScaleUseCase(), volumeInFront = { true })
        front.onEvent(PeriodicTableEvent.GuideStarted("balloon"))
        while (session.guideCollide.value == null && front.state.value.guide?.finished == false) front.onEvent(PeriodicTableEvent.GuideNext)
        assertNotNull(session.guideCollide.value)
        front.onEvent(PeriodicTableEvent.GuideExit)
        assertNull(session.guideCollide.value)
    }

    @Test
    fun `a collide result lists what the pair makes and a compound's molecule opens in the molecule volume`() = runTest {
        val viewModel = viewModel()
        viewModel.onEvent(PeriodicTableEvent.CollideToggled)
        viewModel.onEvent(PeriodicTableEvent.ElementSelected(6))
        viewModel.onEvent(PeriodicTableEvent.ElementSelected(8))
        val outcome = viewModel.state.value.collideOutcome
        assertNotNull(outcome)
        assertEquals(listOf("CO", "CO2", "CO3²⁻"), outcome!!.compounds.map { it.shown ?: it.formula })

        viewModel.onEvent(PeriodicTableEvent.CollideMoleculeOpened("co2"))
        assertEquals("co2", session.openMolecule.value?.id)
        assertEquals(AuxWindow.MOLECULE, viewModel.state.value.auxWindow)
    }

    @Test
    fun `a third and fourth picked on the card stay with the result until it closes`() = runTest {
        val viewModel = viewModel()
        viewModel.onEvent(PeriodicTableEvent.CollideToggled)
        viewModel.onEvent(PeriodicTableEvent.ElementSelected(6))
        viewModel.onEvent(PeriodicTableEvent.ElementSelected(8))
        viewModel.onEvent(PeriodicTableEvent.CollideExtrasPicked(listOf("H", "N")))
        assertEquals(listOf("H", "N"), viewModel.state.value.collideOutcome!!.extras)
        viewModel.onEvent(PeriodicTableEvent.CollideDismissed)
        viewModel.onEvent(PeriodicTableEvent.ElementSelected(6))
        viewModel.onEvent(PeriodicTableEvent.ElementSelected(8))
        assertEquals(emptyList<String>(), viewModel.state.value.collideOutcome!!.extras)
        // With no result up there is nothing to add them to.
        viewModel.onEvent(PeriodicTableEvent.CollideDismissed)
        viewModel.onEvent(PeriodicTableEvent.CollideExtrasPicked(listOf("H")))
        assertNull(viewModel.state.value.collideOutcome)
    }

    @Test
    fun `two metals that do not react still show their alloy`() = runTest {
        val viewModel = viewModel()
        viewModel.onEvent(PeriodicTableEvent.CollideToggled)
        viewModel.onEvent(PeriodicTableEvent.ElementSelected(29))
        viewModel.onEvent(PeriodicTableEvent.ElementSelected(30))
        val outcome = viewModel.state.value.collideOutcome!!
        assertTrue(outcome.result is com.example.elementspace.p7c3a91e4.domain.usecase.CollideResult.NoReaction)
        assertEquals(listOf("Brass"), outcome.compounds.map { it.name.en })
    }

    @Test
    fun `frontier opens its list, then a topic, back steps out one level at a time, and an element button opens the atom`() = runTest {
        val viewModel = viewModel()
        viewModel.onEvent(PeriodicTableEvent.FrontierVisible(true))
        assertTrue(viewModel.state.value.frontierOpen && viewModel.state.value.frontierTopic == null)
        viewModel.onEvent(PeriodicTableEvent.FrontierTopicSelected("mof"))
        assertEquals("mof", viewModel.state.value.frontierTopic?.id)
        viewModel.onEvent(PeriodicTableEvent.BackPressed)
        assertTrue(viewModel.state.value.frontierOpen && viewModel.state.value.frontierTopic == null)
        viewModel.onEvent(PeriodicTableEvent.BackPressed)
        assertFalse(viewModel.state.value.frontierOpen)

        viewModel.onEvent(PeriodicTableEvent.FrontierVisible(true))
        viewModel.onEvent(PeriodicTableEvent.FrontierTopicSelected("mof"))
        viewModel.onEvent(PeriodicTableEvent.FrontierElementOpened(30))
        assertFalse(viewModel.state.value.frontierOpen)
        assertEquals(30, viewModel.state.value.windowRequest?.open)

        // A topic's 3D structure closes 前沿 and shows in the molecule Volume.
        viewModel.onEvent(PeriodicTableEvent.FrontierVisible(true))
        viewModel.onEvent(PeriodicTableEvent.FrontierTopicSelected("perovskite"))
        viewModel.onEvent(PeriodicTableEvent.FrontierModelOpened("perovskite"))
        assertFalse(viewModel.state.value.frontierOpen)
        assertEquals("perovskite", session.openMolecule.value?.id)
        assertEquals(AuxWindow.MOLECULE, viewModel.state.value.auxWindow)
    }
}
