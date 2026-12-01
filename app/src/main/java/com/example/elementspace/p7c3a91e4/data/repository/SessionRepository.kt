package com.example.elementspace.p7c3a91e4.data.repository

import com.example.elementspace.p7c3a91e4.domain.model.AppLanguage
import com.example.elementspace.p7c3a91e4.domain.model.AtomCommand
import com.example.elementspace.p7c3a91e4.domain.model.GuideCollide
import com.example.elementspace.p7c3a91e4.domain.model.GuideHint
import com.example.elementspace.p7c3a91e4.domain.model.GuideRequest
import com.example.elementspace.p7c3a91e4.domain.model.LearningLevel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Result of asking to open an atom Volume. */
data class OpenAtomResult(
    /** True when the element already had a Volume, so the existing one is focused instead. */
    val alreadyOpen: Boolean,
    /** Atomic number whose Volume was evicted to respect the limit, or null. */
    val replaced: Int?,
)

/** What the molecule Volume shows: [id], and [compare] beside it when comparing. */
data class MoleculeView(val id: String, val compare: String? = null)

/** App-wide state shared by the main window and every atom Volume. */
interface SessionRepository {
    val language: StateFlow<AppLanguage>

    /** Atomic numbers with an open Volume, least recently used first. */
    val openAtoms: StateFlow<List<Int>>

    fun setLanguage(language: AppLanguage)

    fun openAtom(atomicNumber: Int): OpenAtomResult

    /** Marks a Volume as just used so it is the last to be replaced. */
    fun touchAtom(atomicNumber: Int)

    fun closeAtom(atomicNumber: Int)

    fun closeAll()

    /** Id of the reaction shown in the single reaction Volume, or null when it is closed. */
    val openReaction: StateFlow<String?>

    /** Shows [id] in the reaction Volume; returns the id it replaced, or null. */
    fun showReaction(id: String): String?

    fun closeReaction()

    /** The single molecule Volume's content, or null when it is closed. */
    val openMolecule: StateFlow<MoleculeView?>

    /** Shows molecule [id] (leaving any comparison). */
    fun showMolecule(id: String)

    /** Puts [id] beside the current molecule; null goes back to the single molecule. */
    fun compareMolecule(id: String?)

    fun closeMolecule()

    /** Id of the experiment on the lab bench (v1.9.0), or null when the lab Volume is closed. */
    val openExperiment: StateFlow<String?>

    fun showExperiment(id: String)

    fun closeExperiment()

    /** How much the cards show (v1.7.0); beginner by default. */
    val level: StateFlow<LearningLevel>

    fun setLevel(level: LearningLevel)

    /** Requests from a guided path to an open atom Volume (remove an electron, show an allotrope…). */
    val atomCommands: SharedFlow<AtomCommand>

    fun sendAtomCommand(command: AtomCommand)

    /** The guided path's current step, shown on every Volume's card too; null when no path is followed. */
    val guideHint: StateFlow<GuideHint?>

    fun setGuideHint(hint: GuideHint?)

    /** The result of the path's last 碰一碰 step, shown on every Volume's card until the next step or [知道了]. */
    val guideCollide: StateFlow<GuideCollide?>

    fun setGuideCollide(value: GuideCollide?)

    /** Taps on a Volume's copy of the guide strip; the table window owns the path and acts on them. */
    val guideRequests: SharedFlow<GuideRequest>

    fun sendGuideRequest(request: GuideRequest)

    /** The path being followed (id, step) and the step reached on every path left half-way; outlives the table window (v1.18.2). */
    var guideCurrent: Pair<String, Int>?
    var guideSaved: Map<String, Int>

    /** False while the table window is closed: nobody can act on a card's guide button then. */
    val tableOpen: StateFlow<Boolean>

    fun setTableOpen(open: Boolean)

    /** Where each experiment was left (stage, choice, power); outlives the lab window. */
    val labProgress: MutableMap<String, Triple<Int, Int?, Int>>
}

class InMemorySessionRepository(initialLanguage: AppLanguage = AppLanguage.ZH) : SessionRepository {
    private val _language = MutableStateFlow(initialLanguage)
    override val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _openAtoms = MutableStateFlow<List<Int>>(emptyList())
    override val openAtoms: StateFlow<List<Int>> = _openAtoms.asStateFlow()

    override fun setLanguage(language: AppLanguage) {
        _language.value = language
    }

    override fun openAtom(atomicNumber: Int): OpenAtomResult {
        val current = _openAtoms.value
        if (atomicNumber in current) {
            touchAtom(atomicNumber)
            return OpenAtomResult(alreadyOpen = true, replaced = null)
        }
        val replaced = if (current.size >= MAX_OPEN_ATOMS) current.first() else null
        _openAtoms.value = current.filter { it != replaced } + atomicNumber
        return OpenAtomResult(alreadyOpen = false, replaced = replaced)
    }

    override fun touchAtom(atomicNumber: Int) {
        _openAtoms.update { list ->
            if (atomicNumber in list) list.filter { it != atomicNumber } + atomicNumber else list
        }
    }

    override fun closeAtom(atomicNumber: Int) {
        _openAtoms.update { list -> list.filter { it != atomicNumber } }
    }

    override fun closeAll() {
        _openAtoms.value = emptyList()
        _openReaction.value = null
        _openMolecule.value = null
        _openExperiment.value = null
    }

    private val _openExperiment = MutableStateFlow<String?>(null)
    override val openExperiment: StateFlow<String?> = _openExperiment.asStateFlow()

    override fun showExperiment(id: String) {
        _openExperiment.value = id
    }

    override fun closeExperiment() {
        _openExperiment.value = null
    }

    private val _level = MutableStateFlow(LearningLevel.BASIC)
    override val level: StateFlow<LearningLevel> = _level.asStateFlow()

    override fun setLevel(level: LearningLevel) {
        _level.value = level
    }

    private val _atomCommands = MutableSharedFlow<AtomCommand>(extraBufferCapacity = 8)
    override val atomCommands: SharedFlow<AtomCommand> = _atomCommands.asSharedFlow()

    override fun sendAtomCommand(command: AtomCommand) {
        _atomCommands.tryEmit(command)
    }

    private val _guideHint = MutableStateFlow<GuideHint?>(null)
    override val guideHint: StateFlow<GuideHint?> = _guideHint.asStateFlow()

    override fun setGuideHint(hint: GuideHint?) {
        _guideHint.value = hint
    }

    override var guideCurrent: Pair<String, Int>? = null
    override var guideSaved: Map<String, Int> = emptyMap()

    private val _guideCollide = MutableStateFlow<GuideCollide?>(null)
    override val guideCollide: StateFlow<GuideCollide?> = _guideCollide.asStateFlow()

    override fun setGuideCollide(value: GuideCollide?) {
        _guideCollide.value = value
    }

    private val _tableOpen = MutableStateFlow(false)
    override val tableOpen: StateFlow<Boolean> = _tableOpen.asStateFlow()

    override fun setTableOpen(open: Boolean) {
        _tableOpen.value = open
    }

    override val labProgress: MutableMap<String, Triple<Int, Int?, Int>> = HashMap()

    private val _guideRequests = MutableSharedFlow<GuideRequest>(extraBufferCapacity = 4)
    override val guideRequests: SharedFlow<GuideRequest> = _guideRequests.asSharedFlow()

    override fun sendGuideRequest(request: GuideRequest) {
        _guideRequests.tryEmit(request)
    }

    private val _openMolecule = MutableStateFlow<MoleculeView?>(null)
    override val openMolecule: StateFlow<MoleculeView?> = _openMolecule.asStateFlow()

    override fun showMolecule(id: String) {
        _openMolecule.value = MoleculeView(id)
    }

    override fun compareMolecule(id: String?) {
        _openMolecule.update { current -> current?.copy(compare = id?.takeIf { it != current.id }) }
    }

    override fun closeMolecule() {
        _openMolecule.value = null
    }

    private val _openReaction = MutableStateFlow<String?>(null)
    override val openReaction: StateFlow<String?> = _openReaction.asStateFlow()

    override fun showReaction(id: String): String? {
        val previous = _openReaction.value
        _openReaction.value = id
        return previous?.takeIf { it != id }
    }

    override fun closeReaction() {
        _openReaction.value = null
    }

    companion object {
        const val MAX_OPEN_ATOMS = 3

        /** Process-wide instance: windows live in one process and must share this state. */
        val shared: SessionRepository by lazy { InMemorySessionRepository() }
    }
}
