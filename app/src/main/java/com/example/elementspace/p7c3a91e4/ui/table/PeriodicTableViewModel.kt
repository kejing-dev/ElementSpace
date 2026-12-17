package com.example.elementspace.p7c3a91e4.ui.table

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.elementspace.p7c3a91e4.data.repository.ElementRepository
import com.example.elementspace.p7c3a91e4.data.repository.InMemorySessionRepository
import com.example.elementspace.p7c3a91e4.data.repository.SessionRepository
import com.example.elementspace.p7c3a91e4.domain.model.TrendProperty
import com.example.elementspace.p7c3a91e4.data.repository.BundledReactionRepository
import com.example.elementspace.p7c3a91e4.data.repository.Compounds
import com.example.elementspace.p7c3a91e4.data.repository.Frontiers
import com.example.elementspace.p7c3a91e4.data.repository.ElementReactions
import com.example.elementspace.p7c3a91e4.data.repository.Experiments
import com.example.elementspace.p7c3a91e4.data.repository.GuidePaths
import com.example.elementspace.p7c3a91e4.domain.model.AtomAction
import com.example.elementspace.p7c3a91e4.domain.model.AtomCommand
import com.example.elementspace.p7c3a91e4.domain.model.GuideAction
import com.example.elementspace.p7c3a91e4.domain.model.GuideCollide
import com.example.elementspace.p7c3a91e4.domain.model.GuideHint
import com.example.elementspace.p7c3a91e4.domain.model.GuideRequest
import com.example.elementspace.p7c3a91e4.domain.usecase.CollideElementsUseCase
import com.example.elementspace.p7c3a91e4.domain.usecase.FilterElementsUseCase
import com.example.elementspace.p7c3a91e4.domain.usecase.TrendScaleUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PeriodicTableViewModel(
    private val elementRepository: ElementRepository,
    private val sessionRepository: SessionRepository,
    private val filterElements: FilterElementsUseCase,
    private val trendScale: TrendScaleUseCase,
    /** Null: made from the whole reaction library the first time two elements are put together (v1.18.7: building
     *  the library with the view model held the first frame of a cold start). Tests pass their own. */
    collideUseCase: CollideElementsUseCase? = null,
    /** Whether an open atom's Volume stands in front (not parked at the side); the screen layer knows. */
    private val atomInFront: (Int) -> Boolean = { true },
    /** Whether some Volume stands in front of the table window (which the system then dims). */
    private val volumeInFront: () -> Boolean = { false },
) : ViewModel() {

    private val collide: CollideElementsUseCase by lazy { collideUseCase ?: CollideElementsUseCase(BundledReactionRepository.shared.all(), ElementReactions.NOTES) }

    private val _state = MutableStateFlow(PeriodicTableUiState())
    val state: StateFlow<PeriodicTableUiState> = _state.asStateFlow()

    init {
        val elements = elementRepository.elements()
        _state.update {
            it.copy(
                elements = elements,
                matches = filterElements(elements, "", null),
                maxOpenAtoms = InMemorySessionRepository.MAX_OPEN_ATOMS,
                // The table window may have been closed and opened again in the middle of a path (QA k14).
                guide = sessionRepository.guideCurrent?.let { (id, step) -> GuidePaths.path(id)?.let { path -> GuideProgress(path, step) } },
                guideSaved = sessionRepository.guideSaved,
            )
        }
        viewModelScope.launch {
            state.collect {
                sessionRepository.guideCurrent = it.guide?.let { g -> g.path.id to g.step }
                sessionRepository.guideSaved = it.guideSaved
            }
        }
        viewModelScope.launch {
            sessionRepository.language.collect { language -> _state.update { it.copy(language = language) } }
        }
        viewModelScope.launch { sessionRepository.level.collect { level -> _state.update { it.copy(level = level) } } }
        viewModelScope.launch {
            sessionRepository.openAtoms.collect { open -> _state.update { it.copy(openAtoms = open) } }
        }
        // Every Volume's card shows the step too, and its button comes back here (v1.18.1).
        viewModelScope.launch {
            state.map { it.guide }.distinctUntilChanged().collect { progress ->
                sessionRepository.setGuideHint(
                    progress?.let { p ->
                        val step = p.path.steps.getOrNull(p.step)
                        GuideHint(p.path.title, step?.text ?: p.path.done, step?.button, p.step, p.path.steps.size)
                    },
                )
            }
        }
        viewModelScope.launch {
            sessionRepository.guideRequests.collect { request ->
                onEvent(if (request == GuideRequest.NEXT) PeriodicTableEvent.GuideNext else PeriodicTableEvent.GuideExit)
            }
        }
    }

    /** The saved steps with the path being followed added (or removed once it is finished). */
    private fun PeriodicTableUiState.remembered(): Map<String, Int> {
        val current = guide ?: return guideSaved
        return if (current.finished || current.step == 0) guideSaved - current.path.id else guideSaved + (current.path.id to current.step)
    }

    fun onEvent(event: PeriodicTableEvent) {
        when (event) {
            is PeriodicTableEvent.QueryChanged -> refilter { it.copy(query = event.query) }
            is PeriodicTableEvent.CategoryToggled ->
                refilter { it.copy(category = if (it.category == event.category) null else event.category) }
            is PeriodicTableEvent.TrendSelected -> selectTrend(event.trend)
            is PeriodicTableEvent.ElementSelected -> if (_state.value.collideMode) pick(event.atomicNumber) else openAtom(event.atomicNumber)
            is PeriodicTableEvent.LevelSelected -> {
                sessionRepository.setLevel(event.level)
                _state.update { it.copy(languageMenuOpen = false) }
            }
            is PeriodicTableEvent.GuideSavedLoaded -> _state.update { if (it.guideSaved.isEmpty() && it.guide == null) it.copy(guideSaved = event.saved.filter { (id, step) -> GuidePaths.path(id)?.let { p -> step in 1 until p.steps.size } == true }) else it }
            is PeriodicTableEvent.GuideListVisible -> _state.update { it.copy(guideListOpen = event.visible, languageMenuOpen = false) }
            is PeriodicTableEvent.GuideStarted ->
                GuidePaths.path(event.id)?.let { path ->
                    sessionRepository.setGuideCollide(null)
                    _state.update {
                        val saved = it.remembered()
                        it.copy(guideListOpen = false, guide = GuideProgress(path, saved[path.id] ?: 0), guideSaved = saved, collideMode = false, collidePicks = emptyList(), collideOutcome = null)
                    }
                }
            PeriodicTableEvent.GuideNext -> guideNext()
            PeriodicTableEvent.GuideExit -> {
                sessionRepository.setGuideCollide(null)
                _state.update { it.copy(guide = null, guideSaved = it.remembered()) }
            }
            is PeriodicTableEvent.LabOpened -> {
                val id = event.id?.takeIf { Experiments.experiment(it) != null } ?: sessionRepository.openExperiment.value ?: Experiments.ALL.first().id
                sessionRepository.showExperiment(id)
                _state.update { it.copy(auxWindow = AuxWindow.LAB, languageMenuOpen = false) }
            }
            is PeriodicTableEvent.FirstRunVisible -> _state.update { it.copy(firstRunOpen = event.visible) }
            PeriodicTableEvent.AuxWindowHandled -> _state.update { it.copy(auxWindow = null) }
            PeriodicTableEvent.CollideToggled -> _state.update { it.copy(collideMode = !it.collideMode, collidePicks = emptyList(), collideOutcome = null, languageMenuOpen = false) }
            PeriodicTableEvent.CollideDismissed -> _state.update { it.copy(collidePicks = emptyList(), collideOutcome = null) }
            is PeriodicTableEvent.CollideExtrasPicked -> _state.update { s -> s.collideOutcome?.let { s.copy(collideOutcome = it.copy(extras = event.symbols)) } ?: s }
            // 碰一碰 always opens the view that shows the electrons (v1.16.0).
            is PeriodicTableEvent.CollideReactionOpened -> sessionRepository.showReaction(BundledReactionRepository.shared.electronView(event.id)?.id ?: event.id)
            is PeriodicTableEvent.FrontierVisible -> _state.update { it.copy(frontierOpen = event.visible, frontierTopic = null, languageMenuOpen = false) }
            is PeriodicTableEvent.FrontierTopicSelected -> _state.update { it.copy(frontierTopic = event.id?.let(Frontiers::topic)) }
            is PeriodicTableEvent.FrontierModelOpened -> {
                sessionRepository.showMolecule(event.id)
                _state.update { it.copy(frontierOpen = false, frontierTopic = null, auxWindow = AuxWindow.MOLECULE) }
            }
            is PeriodicTableEvent.FrontierElementOpened -> {
                _state.update { it.copy(frontierOpen = false, frontierTopic = null, collideMode = false, collidePicks = emptyList(), collideOutcome = null) }
                openAtom(event.atomicNumber)
            }
            is PeriodicTableEvent.FrontierFormOpened -> {
                _state.update { it.copy(frontierOpen = false, frontierTopic = null, collideMode = false, collidePicks = emptyList(), collideOutcome = null) }
                val index = elementRepository.allotropes(event.atomicNumber).indexOfFirst { it.id == event.id }
                if (index >= 0) atomCommand(AtomCommand(event.atomicNumber, AtomAction.Allotrope(index))) else openAtom(event.atomicNumber)
            }
            is PeriodicTableEvent.CollideMoleculeOpened -> {
                sessionRepository.showMolecule(event.id)
                _state.update { it.copy(auxWindow = AuxWindow.MOLECULE) }
            }
            is PeriodicTableEvent.CollideElementOpened -> {
                _state.update { it.copy(collideMode = false, collidePicks = emptyList(), collideOutcome = null) }
                openAtom(event.atomicNumber)
            }
            is PeriodicTableEvent.LanguageMenuVisible ->
                _state.update { it.copy(languageMenuOpen = event.visible) }
            is PeriodicTableEvent.LanguageSelected -> {
                sessionRepository.setLanguage(event.language)
                _state.update { it.copy(languageMenuOpen = false) }
            }
            is PeriodicTableEvent.HowToVisible ->
                _state.update { it.copy(howToOpen = event.visible, exitConfirmOpen = false, languageMenuOpen = false) }
            is PeriodicTableEvent.ExitConfirmVisible ->
                _state.update { it.copy(exitConfirmOpen = event.visible, howToOpen = false, languageMenuOpen = false) }
            PeriodicTableEvent.BackPressed ->
                _state.update {
                    when {
                        it.firstRunOpen -> it.copy(firstRunOpen = false)
                        it.frontierTopic != null -> it.copy(frontierTopic = null)
                        it.frontierOpen -> it.copy(frontierOpen = false)
                        it.guideListOpen -> it.copy(guideListOpen = false)
                        it.collideOutcome != null -> it.copy(collidePicks = emptyList(), collideOutcome = null)
                        it.exitConfirmOpen -> it.copy(exitConfirmOpen = false)
                        it.howToOpen -> it.copy(howToOpen = false)
                        it.languageMenuOpen -> it.copy(languageMenuOpen = false)
                        else -> it
                    }
                }
            PeriodicTableEvent.WindowRequestHandled -> _state.update { it.copy(windowRequest = null) }
            PeriodicTableEvent.ReplacedNoticeShown -> _state.update { it.copy(replacedNotice = null) }
        }
    }

    /** Runs the current step's action, then shows the next step (or the closing line). */
    private fun guideNext() {
        val progress = _state.value.guide ?: return
        val step = progress.path.steps.getOrNull(progress.step) ?: return
        // A result card left over from an earlier step would cover what this step opens.
        _state.update { it.copy(collideOutcome = null, collidePicks = emptyList(), collideMode = false) }
        sessionRepository.setGuideCollide(null)
        when (val action = step.action) {
            is GuideAction.OpenAtom -> openAtom(action.atomicNumber)
            is GuideAction.Atom -> {
                atomCommand(AtomCommand(action.atomicNumber, action.action))
            }
            is GuideAction.Reaction -> {
                sessionRepository.showReaction(action.id)
                _state.update { it.copy(auxWindow = AuxWindow.REACTION) }
            }
            is GuideAction.Molecule -> {
                sessionRepository.showMolecule(action.id)
                _state.update { it.copy(auxWindow = AuxWindow.MOLECULE) }
            }
            is GuideAction.Lab -> {
                sessionRepository.showExperiment(action.id)
                _state.update { it.copy(auxWindow = AuxWindow.LAB) }
            }
            is GuideAction.Collide -> {
                val a = elementRepository.element(action.a)
                val b = elementRepository.element(action.b)
                if (a != null && b != null) {
                    // With a Volume in front the table is dimmed and its result card cannot be read (QA q3-1):
                    // the result goes on that Volume's card, under the guide strip that was just pressed.
                    if (volumeInFront()) sessionRepository.setGuideCollide(GuideCollide(a, b, collide(a, b), Compounds.between(a.symbol, b.symbol)))
                    else _state.update { it.copy(collideMode = true, collidePicks = listOf(a.atomicNumber, b.atomicNumber), collideOutcome = CollideOutcome(a, b, collide(a, b), Compounds.between(a.symbol, b.symbol))) }
                }
            }
        }
        _state.update { it.copy(guide = progress.copy(step = progress.step + 1)) }
    }

    /** First tap picks, tapping it again unpicks, the second element shows the result. */
    private fun pick(atomicNumber: Int) {
        _state.update { current ->
            val picks = current.collidePicks
            when {
                atomicNumber in picks -> current.copy(collidePicks = picks - atomicNumber)
                picks.isEmpty() -> current.copy(collidePicks = listOf(atomicNumber))
                else -> {
                    val a = elementRepository.element(picks.first())
                    val b = elementRepository.element(atomicNumber)
                    if (a == null || b == null) current
                    else current.copy(collidePicks = listOf(a.atomicNumber, b.atomicNumber), collideOutcome = CollideOutcome(a, b, collide(a, b), Compounds.between(a.symbol, b.symbol)))
                }
            }
        }
    }

    private fun refilter(change: (PeriodicTableUiState) -> PeriodicTableUiState) {
        _state.update { current ->
            val next = change(current)
            next.copy(matches = filterElements(next.elements, next.query, next.category))
        }
    }

    private fun selectTrend(trend: TrendProperty) {
        _state.update { it.copy(trend = trend, trendScale = trendScale(it.elements, trend)) }
    }

    /** Sends [command] to its atom's window, opening it or bringing it to the front first. */
    private fun atomCommand(command: AtomCommand) {
        // In front already: act at once. Parked at the side or closed: bring it to the front first (v1.18.2).
        if (command.atomicNumber in sessionRepository.openAtoms.value && atomInFront(command.atomicNumber)) sessionRepository.sendAtomCommand(command)
        else {
            // The atom's window was closed: open it again and give it time to start listening.
            openAtom(command.atomicNumber)
            viewModelScope.launch {
                kotlinx.coroutines.delay(1500)
                sessionRepository.sendAtomCommand(command)
            }
        }
    }

    private fun openAtom(atomicNumber: Int) {
        if (elementRepository.element(atomicNumber) == null) return
        val result = sessionRepository.openAtom(atomicNumber)
        _state.update { current ->
            current.copy(
                windowRequest = AtomWindowRequest(open = atomicNumber, close = result.replaced),
                replacedNotice = result.replaced?.let(elementRepository::element) ?: current.replacedNotice,
            )
        }
    }
}
