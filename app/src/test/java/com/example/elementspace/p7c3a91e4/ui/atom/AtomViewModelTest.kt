package com.example.elementspace.p7c3a91e4.ui.atom

import com.example.elementspace.p7c3a91e4.data.repository.BundledElementRepository
import com.example.elementspace.p7c3a91e4.data.repository.BundledReactionRepository
import com.example.elementspace.p7c3a91e4.data.repository.InMemorySessionRepository
import com.example.elementspace.p7c3a91e4.domain.model.AppLanguage
import com.example.elementspace.p7c3a91e4.domain.model.AtomViewMode
import com.example.elementspace.p7c3a91e4.domain.usecase.BuildAllotropeLatticeUseCase
import com.example.elementspace.p7c3a91e4.domain.usecase.BuildNucleusLayoutUseCase
import com.example.elementspace.p7c3a91e4.domain.usecase.ElectronConfigurationUseCase
import com.example.elementspace.p7c3a91e4.domain.usecase.SampleOrbitalCloudUseCase
import com.example.elementspace.p7c3a91e4.domain.usecase.OrbitalRef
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
class AtomViewModelTest {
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

    private fun viewModel(atomicNumber: Int) =
        AtomViewModel(
            atomicNumber,
            BundledElementRepository(),
            session,
            ElectronConfigurationUseCase(),
            BuildNucleusLayoutUseCase(),
            SampleOrbitalCloudUseCase(),
            BuildAllotropeLatticeUseCase(),
            BundledReactionRepository(),
        )

    @Test
    fun `carbon opens on the basic shell view as carbon 12`() = runTest {
        val state = viewModel(6).state.value
        assertEquals("C", state.element?.symbol)
        assertEquals(AtomViewMode.SHELL, state.view)
        assertFalse(state.advancedExpanded)
        assertEquals(Triple(6, 6, 6), Triple(state.protons, state.neutrons, state.electrons))
        assertEquals(listOf(2, 4), state.configuration?.shells)
        assertEquals(12, state.nucleus!!.protons.size + state.nucleus!!.neutrons.size)
    }

    @Test
    fun `switching to carbon 14 adds two neutrons and leaves electrons alone`() = runTest {
        val vm = viewModel(6)
        val index = vm.state.value.isotopes.indexOfFirst { it.massNumber == 14 }
        vm.onEvent(AtomEvent.IsotopeSelected(index))

        val state = vm.state.value
        assertEquals(8, state.neutrons)
        assertEquals(2, state.neutronDelta)
        assertEquals(6, state.electrons)
        assertEquals(8, state.nucleus!!.neutrons.size)
    }

    @Test
    fun `sodium ion drops the valence electron and charge is clamped`() = runTest {
        val vm = viewModel(11)
        vm.onEvent(AtomEvent.AdvancedToggled)
        vm.onEvent(AtomEvent.ChargeStepped(1))
        assertEquals(1, vm.state.value.charge)
        assertEquals(10, vm.state.value.electrons)
        assertEquals(listOf(2, 8), vm.state.value.configuration?.shells)

        vm.onEvent(AtomEvent.ChargeStepped(1)) // sodium has one valence electron: stays at +1
        assertEquals(1, vm.state.value.charge)
        vm.onEvent(AtomEvent.ChargeStepped(-5)) // sodium does not form anions here
        assertEquals(0, vm.state.value.charge)
    }

    @Test
    fun `advanced views build their geometry and collapsing returns to basics`() = runTest {
        val vm = viewModel(6)
        vm.onEvent(AtomEvent.AdvancedToggled)
        vm.onEvent(AtomEvent.ViewSelected(AtomViewMode.CLOUD))
        // The cloud view opens on one orbital: carbon's outermost, 2p.
        assertEquals(OrbitalRef(2, 1, 0), vm.state.value.orbitalSample?.ref)
        assertTrue(vm.state.value.clouds.isEmpty())
        vm.onEvent(AtomEvent.CloudModeSelected(single = false))
        assertEquals(3, vm.state.value.clouds.size) // 1s 2s 2p
        assertNull(vm.state.value.orbitalSample)
        vm.onEvent(AtomEvent.OrbitalSelected(OrbitalRef(2, 0, 0)))
        assertEquals(OrbitalRef(2, 0, 0), vm.state.value.orbitalSample?.ref)
        assertNull(vm.state.value.lattice)

        vm.onEvent(AtomEvent.ViewSelected(AtomViewMode.ALLOTROPE))
        assertNotNull(vm.state.value.lattice)
        vm.onEvent(AtomEvent.AllotropeStepped(-1)) // wraps to the last allotrope
        assertEquals(2, vm.state.value.allotropeIndex)

        vm.onEvent(AtomEvent.AdvancedToggled)
        assertEquals(AtomViewMode.SHELL, vm.state.value.view)
        assertFalse(vm.state.value.advancedExpanded)
        assertTrue(vm.state.value.clouds.isEmpty())
    }

    @Test
    fun `subshell toggles pause and reset only touch view state`() = runTest {
        val vm = viewModel(8)
        vm.onEvent(AtomEvent.SubshellToggled("2p"))
        assertEquals(setOf("2p"), vm.state.value.hiddenSubshells)
        vm.onEvent(AtomEvent.SubshellToggled("2p"))
        assertTrue(vm.state.value.hiddenSubshells.isEmpty())

        vm.onEvent(AtomEvent.PauseToggled)
        vm.onEvent(AtomEvent.ResetView)
        assertTrue(vm.state.value.paused)
        assertEquals(1, vm.state.value.resetToken)
        assertEquals(8, vm.state.value.electrons)
    }

    @Test
    fun `unknown element leaves an empty state and out of range selections are ignored`() = runTest {
        assertNull(viewModel(500).state.value.element)

        val vm = viewModel(2)
        vm.onEvent(AtomEvent.IsotopeSelected(99))
        vm.onEvent(AtomEvent.AllotropeStepped(1)) // helium has no bundled structure
        assertEquals(0, vm.state.value.isotopeIndex)
        assertEquals(0, vm.state.value.allotropeIndex)
        assertEquals(0 to 0, vm.state.value.minCharge to vm.state.value.maxCharge)
    }

    @Test
    fun `language follows the session and closing frees the slot`() = runTest {
        session.openAtom(6)
        val vm = viewModel(6)
        session.setLanguage(AppLanguage.EN)
        advanceUntilIdle()
        assertEquals(AppLanguage.EN, vm.state.value.language)

        vm.onEvent(AtomEvent.Closed)
        assertTrue(session.openAtoms.value.isEmpty())
    }

    @Test
    fun `sodium lists its common reactions and opening one shows it in the reaction Volume`() = runTest {
        val vm = viewModel(11)
        val ids = vm.state.value.reactions.map { it.id }
        assertTrue(ids.toString(), "na_cl2" in ids && ids.size >= 5)
        vm.onEvent(AtomEvent.ReactionOpened("na_cl2"))
        assertEquals("na_cl2", session.openReaction.value)
    }

    @Test
    fun `carbon lists its molecules by skeleton and opening one shows it in the molecule Volume`() = runTest {
        val vm = viewModel(6)
        val molecules = vm.state.value.molecules
        assertEquals(13, molecules.count { it in com.example.elementspace.p7c3a91e4.data.repository.BundledMoleculeRepository.LIBRARY }) // every school molecule except water
        assertTrue(molecules.any { it.id == "co" } && molecules.any { it.id == "ccl4" })
        assertTrue(molecules.any { it.id == "benzene" } && molecules.any { it.id == "isobutane" })
        vm.onEvent(AtomEvent.MoleculeOpened("benzene"))
        assertEquals("benzene", session.openMolecule.value?.id)
    }

    @Test
    fun `oxygen lists only molecules with oxygen and helium lists none`() = runTest {
        val oxygen = viewModel(8).state.value.molecules
        assertTrue(oxygen.isNotEmpty() && oxygen.all { "O" in it.symbols })
        // The school library, then the small inorganic molecules (v1.19.0).
        assertEquals(setOf("ethanol", "ether", "acetic", "ester", "co2", "water"), oxygen.map { it.id }.toSet() - (com.example.elementspace.p7c3a91e4.data.repository.InorganicMolecules.ALL + com.example.elementspace.p7c3a91e4.data.repository.Crystals.ALL).map { it.id }.toSet())
        assertTrue(oxygen.any { it.id == "so2" } && oxygen.any { it.id == "h2o2" })
        assertTrue(viewModel(2).state.value.molecules.isEmpty())
    }

    @Test
    fun `every element of the three sample reactions lists them and helium lists none`() = runTest {
        mapOf(1 to "h2_o2", 8 to "h2_o2", 17 to "na_cl2", 26 to "fe_cuso4", 29 to "fe_cuso4", 16 to "fe_cuso4").forEach { (z, id) ->
            assertTrue("Z=$z", vm(z).contains(id))
        }
        assertTrue(viewModel(2).state.value.reactions.isEmpty())
    }

    private fun vm(z: Int) = viewModel(z).state.value.reactions.map { it.id }
}
