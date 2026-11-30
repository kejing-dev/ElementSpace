package com.example.elementspace.p7c3a91e4.ui.lab

import com.example.elementspace.p7c3a91e4.data.repository.InMemorySessionRepository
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LabViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun lab(): Pair<InMemorySessionRepository, LabViewModel> {
        val session = InMemorySessionRepository()
        return session to LabViewModel(session)
    }

    @Test
    fun `starting over half-way asks first and keeps the steps when declined`() = runTest {
        val (session, vm) = lab()
        session.showExperiment("zn_h2so4")
        advanceUntilIdle()
        vm.onEvent(LabEvent.Next)
        vm.onEvent(LabEvent.Restart)
        assertTrue(vm.state.value.restartAsk)
        assertEquals(1, vm.state.value.stage)
        vm.onEvent(LabEvent.RestartAnswered(false))
        assertFalse(vm.state.value.restartAsk)
        assertEquals(1, vm.state.value.stage)
        vm.onEvent(LabEvent.Restart)
        vm.onEvent(LabEvent.RestartAnswered(true))
        assertEquals(0, vm.state.value.stage)
    }

    @Test
    fun `a finished experiment replays without asking`() = runTest {
        val (session, vm) = lab()
        session.showExperiment("zn_h2so4")
        advanceUntilIdle()
        repeat(10) { vm.onEvent(LabEvent.Next) }
        assertTrue(vm.state.value.finished)
        vm.onEvent(LabEvent.Restart)
        assertFalse(vm.state.value.restartAsk)
        assertEquals(0, vm.state.value.stage)
    }

    @Test
    fun `switching experiments and coming back keeps the step`() = runTest {
        val (session, vm) = lab()
        session.showExperiment("zn_h2so4")
        advanceUntilIdle()
        vm.onEvent(LabEvent.Next)
        vm.onEvent(LabEvent.ExperimentSelected("mg_burn"))
        advanceUntilIdle()
        assertEquals(0, vm.state.value.stage)
        vm.onEvent(LabEvent.ExperimentSelected("zn_h2so4"))
        advanceUntilIdle()
        assertEquals(1, vm.state.value.stage)
    }
}
