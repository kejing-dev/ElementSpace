package com.example.elementspace.p7c3a91e4.ui.table

import kotlinx.coroutines.launch
import android.os.Bundle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.elementspace.p7c3a91e4.R
import com.example.elementspace.p7c3a91e4.data.repository.InMemorySessionRepository
import com.example.elementspace.p7c3a91e4.domain.model.AppLanguage
import com.example.elementspace.p7c3a91e4.platform.AppExit
import com.example.elementspace.p7c3a91e4.platform.BackKeys
import com.example.elementspace.p7c3a91e4.ui.common.frameCount
import com.example.elementspace.p7c3a91e4.ui.common.placedIf
import com.example.elementspace.p7c3a91e4.ui.navigation.DebugBus
import com.example.elementspace.p7c3a91e4.ui.navigation.DemoMode
import com.example.elementspace.p7c3a91e4.ui.table.components.ExitConfirmOverlay
import com.example.elementspace.p7c3a91e4.ui.table.components.HowToOverlay
import com.example.elementspace.p7c3a91e4.ui.navigation.WindowIds
import com.example.elementspace.p7c3a91e4.ui.navigation.WindowPlacer
import com.example.elementspace.p7c3a91e4.ui.table.components.ColourControl
import com.example.elementspace.p7c3a91e4.domain.model.LearningLevel
import com.example.elementspace.p7c3a91e4.ui.table.components.CollideOverlay
import com.example.elementspace.p7c3a91e4.ui.table.components.FirstRunOverlay
import com.example.elementspace.p7c3a91e4.ui.table.components.GuideBar
import com.example.elementspace.p7c3a91e4.ui.table.components.GuideListOverlay
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.example.elementspace.p7c3a91e4.ui.table.components.ElementGrid
import com.example.elementspace.p7c3a91e4.ui.table.components.StatusRow
import com.example.elementspace.p7c3a91e4.ui.table.components.TableTitleBar
import com.example.elementspace.p7c3a91e4.ui.theme.AppLocale
import com.example.elementspace.p7c3a91e4.ui.theme.str
import com.pico.spatial.ui.design.windows.LocalSnackbarHostState
import com.pico.spatial.ui.design.windows.SnackbarHost
import com.pico.spatial.ui.platform.containers.LocalSpatialNavigator

/** Main window: the periodic table. Opens one atom Volume per selected element. */
private const val FIRST_RUN_DELAY_MS = 900L

/** After a card of the table closes, how long until the Volume parked for it is put back (a button of the card may be opening a model). */
private const val CARD_CLOSED_SETTLE_MS = 400L

@Composable
fun PeriodicTableScreen(modifier: Modifier = Modifier) {
    val viewModel: PeriodicTableViewModel = viewModel(factory = PeriodicTableViewModelFactory())
    val state by viewModel.state.collectAsStateWithLifecycle()
    val navigator = LocalSpatialNavigator.current

    // Demo recording only; does nothing unless the emulator setting is present.
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        DemoMode.atoms(context).forEachIndexed { index, atomicNumber ->
            if (index > 0) kotlinx.coroutines.delay(DemoMode.SECOND_ATOM_DELAY_MS)
            viewModel.onEvent(PeriodicTableEvent.ElementSelected(atomicNumber))
        }
    }

    // Guided paths open the reaction / molecule Volume through here.
    LaunchedEffect(state.auxWindow) {
        val aux = state.auxWindow ?: return@LaunchedEffect
        runCatching {
            when (aux) {
                AuxWindow.REACTION -> WindowPlacer.open(navigator, WindowIds.REACTION_VOLUME, WindowIds.REACTION_TAG)
                AuxWindow.MOLECULE -> WindowPlacer.open(navigator, WindowIds.MOLECULE_VOLUME, WindowIds.MOLECULE_TAG)
                AuxWindow.LAB -> WindowPlacer.open(navigator, WindowIds.LAB_VOLUME, WindowIds.LAB_TAG)
            }
        }
        viewModel.onEvent(PeriodicTableEvent.AuxWindowHandled)
    }

    // QA q15-5, q16-2: a card of the table (前沿, the 碰一碰 result, how-to, the guide list, the exit question) opened
    // while a Volume stands in front of the table. The system dims the table then, and the Volume's model stands in
    // front of the card. The Volume in front is parked beside the table while the card is open and comes back when
    // the card is gone (QA q17-1; v1.100.0 closed it, and it did not come back); parked ones stay.
    // The settings menu drops from the title bar into the same place, behind the model (QA q18-2): it parks it too.
    val parking = state.overlayOpen || state.languageMenuOpen
    LaunchedEffect(parking) {
        if (parking) {
            WindowPlacer.parkFront(navigator)
        } else {
            // A button of the card may be opening a model of its own: that one takes the front, and this is left alone.
            kotlinx.coroutines.delay(CARD_CLOSED_SETTLE_MS)
            WindowPlacer.restoreFront(navigator)
        }
    }

    // First launch only: a card with three things to try (v1.7.0).
    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("element_space", android.content.Context.MODE_PRIVATE)
        // The content depth picked in Settings is kept between launches (v1.9.1).
        val savedLanguage = prefs.getString("language", null) ?: if (java.util.Locale.getDefault().language == "zh") "ZH" else "EN"
        AppLanguage.entries.firstOrNull { it.name == savedLanguage }?.let { InMemorySessionRepository.shared.setLanguage(it) }
        // Steps reached on paths left half-way are kept between launches (v1.18.2, QA k15): "id:step,id:step".
        prefs.getString("guide_saved", null)?.split(",")?.mapNotNull { part -> part.split(":").takeIf { it.size == 2 }?.let { (id, step) -> step.toIntOrNull()?.let { id to it } } }?.toMap()
            ?.let { viewModel.onEvent(PeriodicTableEvent.GuideSavedLoaded(it)) }
        LearningLevel.entries.firstOrNull { it.name == prefs.getString("level", null) }?.let { viewModel.onEvent(PeriodicTableEvent.LevelSelected(it)) }
        if (!prefs.getBoolean("first_run_done", false)) {
            prefs.edit().putBoolean("first_run_done", true).apply()
            // After the table has been laid out, not in the same frames (QA round-6: the first start held the main thread about 1.2 s).
            kotlinx.coroutines.delay(FIRST_RUN_DELAY_MS)
            viewModel.onEvent(PeriodicTableEvent.FirstRunVisible(true))
        }
    }

    LaunchedEffect(state.guide, state.guideSaved) {
        val all = state.guideSaved + listOfNotNull(state.guide?.takeIf { it.step > 0 && !it.finished }?.let { it.path.id to it.step })
        context.getSharedPreferences("element_space", android.content.Context.MODE_PRIVATE).edit().putString("guide_saved", all.entries.joinToString(",") { "${it.key}:${it.value}" }).apply()
    }

    // The cards of the Volumes show the guide step too; without this window nobody can act on their button (QA k14).
    DisposableEffect(Unit) {
        InMemorySessionRepository.shared.setTableOpen(true)
        com.example.elementspace.p7c3a91e4.platform.MainThreadWatch.start()
        com.example.elementspace.p7c3a91e4.ui.common.SceneBuilds.prewarm()
        com.example.elementspace.p7c3a91e4.platform.Background.start()
        WindowPlacer.tableWindow(navigator)
        onDispose {
            InMemorySessionRepository.shared.setTableOpen(false)
            WindowPlacer.tableWindow(null)
        }
    }

    LaunchedEffect(state.language) {
        context.getSharedPreferences("element_space", android.content.Context.MODE_PRIVATE).edit().putString("language", state.language.name).apply()
    }

    LaunchedEffect(state.level) {
        context.getSharedPreferences("element_space", android.content.Context.MODE_PRIVATE).edit().putString("level", state.level.name).apply()
    }

    LaunchedEffect(state.windowRequest) {
        val request = state.windowRequest ?: return@LaunchedEffect
        // Free the replaced atom's place first, so the new one takes it instead of landing on another (QA q2-2).
        request.close?.let {
            navigator.closeWindowContainer(WindowPlacer.idOf(WindowIds.ATOM_VOLUME, WindowIds.atomTag(it)), WindowIds.atomTag(it))
            WindowPlacer.forget(WindowIds.atomTag(it))
        }
        WindowPlacer.open(navigator, WindowIds.ATOM_VOLUME, WindowIds.atomTag(request.open), Bundle().apply { putInt(WindowIds.ARG_ATOMIC_NUMBER, request.open) })
        viewModel.onEvent(PeriodicTableEvent.WindowRequestHandled)
    }

    // BACK / controller B closes the topmost overlay or menu; it never leaves the app (D60).
    LaunchedEffect(Unit) { BackKeys.presses.collect { viewModel.onEvent(PeriodicTableEvent.BackPressed) } }

    // QA screenshots: see DebugBus / AGENTS.md.
    val benchScope = androidx.compose.runtime.rememberCoroutineScope()
    DebugBus.Collect { command ->
        when (command.cmd) {
            "lab" -> viewModel.onEvent(PeriodicTableEvent.LabOpened(command.arg))
            "guide" -> if (command.arg == null) viewModel.onEvent(PeriodicTableEvent.GuideListVisible(true)) else viewModel.onEvent(PeriodicTableEvent.GuideStarted(command.arg))
            "gnext" -> viewModel.onEvent(PeriodicTableEvent.GuideNext)
            // "block 400": holds the main thread that many ms, to check that MainThreadWatch reports it.
            "block" -> Thread.sleep((command.number ?: 400).toLong().coerceIn(50L, 3000L))
            // "labelfail 40": the next 40 labels get no texture ahead of time, as when the system refuses one (v1.103.0 crash).
            "labelfail" -> com.example.elementspace.p7c3a91e4.ui.common.SceneLabels.refuseAhead(command.number ?: 40)
            "bench" -> benchScope.launch { com.example.elementspace.p7c3a91e4.platform.SceneBench.run() }
            "gexit" -> viewModel.onEvent(PeriodicTableEvent.GuideExit)
            "firstrun" -> viewModel.onEvent(PeriodicTableEvent.FirstRunVisible(true))
            "level" -> LearningLevel.entries.firstOrNull { it.name.equals(command.arg, ignoreCase = true) }?.let { viewModel.onEvent(PeriodicTableEvent.LevelSelected(it)) }
            "atom" -> command.number?.let { viewModel.onEvent(PeriodicTableEvent.ElementSelected(it)) }
            // "collide 11,17": turn the mode on and pick both; "collide off" leaves it.
            "collide" -> {
                if (viewModel.state.value.collideMode) viewModel.onEvent(PeriodicTableEvent.CollideToggled)
                if (command.arg != "off") {
                    viewModel.onEvent(PeriodicTableEvent.CollideToggled)
                    command.arg?.split(",")?.mapNotNull { it.trim().toIntOrNull() }?.forEach { viewModel.onEvent(PeriodicTableEvent.ElementSelected(it)) }
                }
            }
            "reaction" ->
                command.arg?.let { id ->
                    InMemorySessionRepository.shared.showReaction(id)
                    runCatching { WindowPlacer.open(navigator, WindowIds.REACTION_VOLUME, WindowIds.REACTION_TAG) }
                }
            "molecule" ->
                command.arg?.let { id ->
                    InMemorySessionRepository.shared.showMolecule(id)
                    runCatching { WindowPlacer.open(navigator, WindowIds.MOLECULE_VOLUME, WindowIds.MOLECULE_TAG) }
                }
            "compare" -> InMemorySessionRepository.shared.compareMolecule(command.arg?.takeIf { it != "none" })
            "settings" -> viewModel.onEvent(PeriodicTableEvent.LanguageMenuVisible(true))
            // "frontier" opens the list, "frontier mof" one topic.
            "frontier" -> {
                viewModel.onEvent(PeriodicTableEvent.FrontierVisible(true))
                command.arg?.let { viewModel.onEvent(PeriodicTableEvent.FrontierTopicSelected(it)) }
            }
            "howto" -> viewModel.onEvent(PeriodicTableEvent.HowToVisible(true))
            "exit" -> viewModel.onEvent(PeriodicTableEvent.ExitConfirmVisible(true))
            "lang" -> viewModel.onEvent(PeriodicTableEvent.LanguageSelected(if (command.arg == "en") AppLanguage.EN else AppLanguage.ZH))
            "reset" -> repeat(3) { viewModel.onEvent(PeriodicTableEvent.BackPressed) }
            // Same call as the [退出] button on the confirm card (the emulator CLI cannot tap in 3D).
            "exit-yes" -> AppExit.exit(context, navigator)
        }
    }

    AppLocale(state.language) {
        SnackbarHost {
            PeriodicTableContent(
                state = state,
                onEvent = { event ->
                    viewModel.onEvent(event)
                    if (event is PeriodicTableEvent.CollideReactionOpened) {
                        runCatching { WindowPlacer.open(navigator, WindowIds.REACTION_VOLUME, WindowIds.REACTION_TAG) }
                    }
                },
                onExit = { AppExit.exit(context, navigator) },
                modifier = modifier,
            )
        }
    }
}

private const val ROWS_STAGE = 5
private const val TABLE_STAGE = 6

@Composable
internal fun PeriodicTableContent(
    state: PeriodicTableUiState,
    onEvent: (PeriodicTableEvent) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbar = LocalSnackbarHostState.current
    val replaced = state.replacedNotice
    val replacedMessage = replaced?.let { str(R.string.replaced_volume, "${it.symbol} ${it.name(state.language)}") }
    LaunchedEffect(replaced) {
        if (replacedMessage != null) {
            onEvent(PeriodicTableEvent.ReplacedNoticeShown)
            snackbar.show(message = replacedMessage)
        }
    }

    // The window puts itself on screen a part per frame (v1.18.7, QA round 7: everything in the first frame made that
    // frame one message of 0.5 s on a quiet host and 2.1–2.5 s on a busy one). 0: the empty bar; 1–4: the bar's parts;
    // 5: the rows above and below the table; 6: the table, which then adds its tiles a few per frame.
    val stage = frameCount(TABLE_STAGE)
    Box(modifier = modifier.fillMaxSize()) {
    Column(modifier = Modifier.fillMaxSize()) {
        TableTitleBar(
            // The cards of the table keep clear of the bar when they fit under it (Scrim).
            modifier = Modifier.onSizeChanged { com.example.elementspace.p7c3a91e4.ui.table.components.titleBarPx.intValue = it.height },
            stage = stage,
            query = state.query,
            onQueryChange = { onEvent(PeriodicTableEvent.QueryChanged(it)) },
            language = state.language,
            languageMenuOpen = state.languageMenuOpen,
            onLanguageMenuVisible = { onEvent(PeriodicTableEvent.LanguageMenuVisible(it)) },
            onLanguageSelected = { onEvent(PeriodicTableEvent.LanguageSelected(it)) },
            onHowTo = { onEvent(PeriodicTableEvent.HowToVisible(true)) },
            onExit = { onEvent(PeriodicTableEvent.ExitConfirmVisible(true)) },
            level = state.level,
            onLevelSelected = { onEvent(PeriodicTableEvent.LevelSelected(it)) },
            onGuide = { onEvent(PeriodicTableEvent.GuideListVisible(true)) },
            onLab = { onEvent(PeriodicTableEvent.LabOpened()) },
            onFrontier = { onEvent(PeriodicTableEvent.FrontierVisible(true)) },
            collideMode = state.collideMode,
            onCollideToggle = { onEvent(PeriodicTableEvent.CollideToggled) },
        )
        val statusRowPx = remember { mutableIntStateOf(0) }
        val guideBarPx = remember { mutableIntStateOf(0) }
        if (stage >= ROWS_STAGE) Box(modifier = Modifier.fillMaxSize().padding(start = 32.dp, end = 32.dp, bottom = 24.dp)) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // The grid's tile size follows the height left for it. If a row above or below it changed height, all
            // 118 tiles were measured and drawn again in one frame (v1.18.7, QA round 7: 0.8–1.1 s when a guided
            // path started). So the rows keep their height: both versions are measured, one is placed.
            Box {
                Box(Modifier.placedIf(!state.collideMode)) {
                    ColourControl(
                        selected = state.trend,
                        onSelect = { onEvent(PeriodicTableEvent.TrendSelected(it)) },
                    )
                }
                if (state.collideMode) {
                    val first = state.collidePicks.firstOrNull()?.let { z -> state.elements.getOrNull(z - 1) }
                    Text(
                        // With the result up, the line names the pair instead of asking for a second element (QA round 10).
                        text =
                            state.collideOutcome?.let {
                                // QA q34-2: with the third and fourth picked on the card, as its title says.
                                // QA q35-1: symbols only in English, where the names ran under the open card.
                                com.example.elementspace.p7c3a91e4.domain.usecase.collideLine(
                                    com.example.elementspace.p7c3a91e4.domain.usecase.collideTitleElements(listOf(it.a, it.b), it.extras, state.elements), state.language,
                                )
                            }
                                ?: if (first == null) str(R.string.collide_hint) else str(R.string.collide_hint_one, "${first.symbol} ${first.name(state.language)}"),
                        style = PicoTheme.typography.titleMedium,
                        color = PicoTheme.colorScheme.labelPrimary,
                        modifier = Modifier.align(Alignment.CenterStart),
                        maxLines = 1,
                    )
                }
            }
            if (stage < TABLE_STAGE) Spacer(Modifier.weight(1f)) else ElementGrid(
                elements = state.elements,
                language = state.language,
                matches = state.matches,
                filtering = state.filtering,
                openAtoms = state.openAtoms,
                trend = state.trend,
                trendScale = state.trendScale,
                selectedCategory = state.category,
                onCategoryToggle = { onEvent(PeriodicTableEvent.CategoryToggled(it)) },
                onElementClick = { onEvent(PeriodicTableEvent.ElementSelected(it)) },
                modifier = Modifier.fillMaxWidth().weight(1f),
                // The guide bar is taller than the status row it stands on: the grid is scaled to end above it.
                covered = { (guideBarPx.intValue - statusRowPx.intValue).coerceAtLeast(0) },
                // Raised tiles would poke through the result card, so they drop back while it is open.
                picked = if (state.collideOutcome == null) state.collidePicks else emptyList(),
                flat = state.overlayOpen || state.languageMenuOpen,
            )
            StatusRow(
                openElements = state.openAtoms.mapNotNull { z -> state.elements.getOrNull(z - 1) },
                maxOpen = state.maxOpenAtoms,
                language = state.language,
                noMatch = state.noMatch,
                onOpenElementClick = { onEvent(PeriodicTableEvent.ElementSelected(it)) },
                modifier = Modifier.fillMaxWidth().onSizeChanged { statusRowPx.intValue = it.height }.placedIf(state.guide == null),
            )
        }
        state.guide?.let { guide ->
            Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().onSizeChanged { guideBarPx.intValue = it.height }) { GuideBar(guide, state.language, onEvent) }
        }
        LaunchedEffect(state.guide == null) { if (state.guide == null) guideBarPx.intValue = 0 }
        }
    }
    if (state.guideListOpen) GuideListOverlay(state.language, state.guideSaved, onEvent)
    if (state.frontierOpen) com.example.elementspace.p7c3a91e4.ui.table.components.FrontierOverlay(state.frontierTopic, state.elements, state.language, onEvent)
    if (state.firstRunOpen) FirstRunOverlay(onEvent)
    state.collideOutcome?.let { CollideOverlay(it, state.language, onEvent) }
    if (state.howToOpen) HowToOverlay(onClose = { onEvent(PeriodicTableEvent.HowToVisible(false)) })
    if (state.exitConfirmOpen) ExitConfirmOverlay(onCancel = { onEvent(PeriodicTableEvent.ExitConfirmVisible(false)) }, onExit = onExit)
    }
}
