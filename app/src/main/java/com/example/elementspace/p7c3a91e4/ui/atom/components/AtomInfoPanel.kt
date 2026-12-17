package com.example.elementspace.p7c3a91e4.ui.atom.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import com.example.elementspace.p7c3a91e4.ui.common.CardSection
import androidx.compose.ui.unit.dp
import com.example.elementspace.p7c3a91e4.R
import com.example.elementspace.p7c3a91e4.ui.common.PagedCard
import com.example.elementspace.p7c3a91e4.ui.common.CardBody
import com.example.elementspace.p7c3a91e4.data.repository.ElementReactions
import com.example.elementspace.p7c3a91e4.data.repository.Frontiers
import com.example.elementspace.p7c3a91e4.domain.model.AppLanguage
import com.example.elementspace.p7c3a91e4.domain.model.AtomViewMode
import com.example.elementspace.p7c3a91e4.domain.model.Element
import com.example.elementspace.p7c3a91e4.domain.model.FrontierTopic
import com.example.elementspace.p7c3a91e4.domain.model.Isotope
import com.example.elementspace.p7c3a91e4.domain.model.Subshell
import com.example.elementspace.p7c3a91e4.domain.model.LearningLevel
import com.example.elementspace.p7c3a91e4.domain.model.ThingInside
import com.example.elementspace.p7c3a91e4.domain.model.SchoolStage
import com.example.elementspace.p7c3a91e4.domain.usecase.ElementSummary
import com.example.elementspace.p7c3a91e4.domain.usecase.IonText
import com.example.elementspace.p7c3a91e4.ui.atom.AtomEvent
import com.example.elementspace.p7c3a91e4.ui.atom.AtomUiState
import com.example.elementspace.p7c3a91e4.ui.molecule.components.formulaLine
import com.example.elementspace.p7c3a91e4.ui.reaction.components.EquationLine
import com.example.elementspace.p7c3a91e4.ui.reaction.components.TypeTags
import com.example.elementspace.p7c3a91e4.ui.table.components.labelRes
import com.example.elementspace.p7c3a91e4.ui.theme.ElementColors
import com.example.elementspace.p7c3a91e4.ui.theme.str
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.IconButton
import com.pico.spatial.ui.design.ListItem
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Switch
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.ToggleButton
import androidx.compose.ui.focus.focusProperties
import java.util.Locale

private const val SUPERSCRIPT_DIGITS = "⁰¹²³⁴⁵⁶⁷⁸⁹"

private fun superscript(value: Int): String = value.toString().map { SUPERSCRIPT_DIGITS[it - '0'] }.joinToString("")

/** "Na⁺", "O²⁻" or the bare symbol for a neutral atom. */
private fun ionSymbol(symbol: String, charge: Int): String {
    if (charge == 0) return symbol
    val magnitude = if (kotlin.math.abs(charge) == 1) "" else superscript(kotlin.math.abs(charge))
    return symbol + magnitude + if (charge > 0) "⁺" else "⁻"
}

private const val SHELL_NAMES = "KLMNOPQ"
/** The fullest shell any known atom has (N of the heaviest elements); bars are drawn against it. */
private const val SHELL_BAR_FULL = 32f

/**
 * Info card beside the Volume: who this atom is, what it is made of, what the current view shows
 * and what can be changed. It is the only place for text; the Volume holds just the model. The
 * sections follow the selected view, so the card stays about one screen tall and scrolls only
 * for heavy elements.
 */
@Composable
fun AtomInfoPanel(state: AtomUiState, onEvent: (AtomEvent) -> Unit, modifier: Modifier = Modifier) {
    val element = state.element ?: return
    val frontier = Frontiers.forElement(element.atomicNumber)
    // One kind of content per page (v1.3.0); pages without content are left out.
    val pages =
        buildList {
            // In the cloud view the orbital page comes first, so switching to the cloud shows it.
            // Orbitals, quantum numbers and Slater are university material (v1.7.0 levels).
            if (state.view == AtomViewMode.CLOUD && state.configuration != null && state.level == LearningLevel.UNIVERSITY) add(AtomPage.ORBITALS)
            add(AtomPage.STRUCTURE)
            // Every element has this page (M5): its reactions, or why it has none.
            add(AtomPage.REACTIONS)
            if (state.molecules.isNotEmpty()) add(AtomPage.MOLECULES)
            if (state.things.isNotEmpty() || state.experiments.isNotEmpty()) add(AtomPage.LIFE)
            add(AtomPage.PROPERTIES)
            // Last, so that the tabs a student uses first keep their places (v1.99.0).
            if (frontier.isNotEmpty()) add(AtomPage.FRONTIER)
        }
    val tabs =
        pages.map { page ->
            when (page) {
                AtomPage.STRUCTURE -> str(R.string.tab_structure)
                AtomPage.ORBITALS -> str(R.string.tab_orbitals)
                AtomPage.REACTIONS -> if (state.reactions.isEmpty()) str(R.string.tab_reactions_plain) else str(R.string.tab_reactions, reactionsFor(state).size)
                AtomPage.MOLECULES -> str(R.string.tab_molecules, state.molecules.size)
                AtomPage.PROPERTIES -> str(R.string.tab_properties)
                AtomPage.LIFE -> str(R.string.tab_life)
                AtomPage.FRONTIER -> str(R.string.tab_frontier, frontier.size)
            }
        }
    val reactions = reactionsFor(state)
    PagedCard(key = element.atomicNumber, tabs = tabs, modifier = modifier, header = { ElementHero(element, state.language) }) { index ->
        when (pages[index]) {
            AtomPage.STRUCTURE -> StructurePage(state, element, onEvent)
            AtomPage.ORBITALS -> OrbitalPage(state, onEvent)
            AtomPage.REACTIONS ->
                if (state.reactions.isEmpty()) {
                    ElementReactions.NOTES[element.symbol]?.let { note -> CardBody(note.get(state.language)) }
                } else {
                    ReactionsSection(state.copy(reactions = reactions), onEvent)
                    if (reactions.size < state.reactions.size) {
                        Text(str(R.string.level_more, state.reactions.size - reactions.size), style = PicoTheme.typography.bodyLarge, color = PicoTheme.colorScheme.labelSecondary)
                    }
                }
            AtomPage.MOLECULES -> {
                if (element.symbol == "C") CarbonBondingSection()
                MoleculesSection(state, onEvent)
            }
            AtomPage.PROPERTIES -> Section(str(R.string.properties)) { PropertyTable(element) }
            AtomPage.LIFE -> LifePage(state, onEvent)
            AtomPage.FRONTIER -> FrontierPage(element.atomicNumber, frontier, state.language)
        }
    }
}

/**
 * "生活里" (v1.8.0): everyday things that contain this element. One tap shows the thing's model in the
 * Volume; the selected row also offers "看里面" (the molecule, lattice or reaction behind it) and the
 * way back to the atom.
 */
@Composable
private fun LifePage(state: AtomUiState, onEvent: (AtomEvent) -> Unit) {
    val language = state.language
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        state.things.forEach { thing ->
            val selected = state.thing?.id == thing.id
            Column(
                modifier =
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (selected) ElementColors.ConditionChip else PicoTheme.colorScheme.fillTertiary)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                val ink = if (selected) Color(0xFF1D2127) else PicoTheme.colorScheme.labelPrimary
                Text(thing.name.get(language), style = PicoTheme.typography.titleLarge, color = ink)
                Text(thing.line.get(language), style = PicoTheme.typography.bodyLargeMultiline, color = ink)
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (!selected) {
                        Button(onClick = { onEvent(AtomEvent.ThingSelected(thing.id)) }, modifier = NoFocus.height(56.dp)) {
                            Icon(painterResource(R.drawable.ic_player_play), contentDescription = null, modifier = Modifier.size(22.dp))
                            Text(str(R.string.thing_show), maxLines = 1)
                        }
                    } else {
                        val inside = thing.inside
                        val label = thing.insideLabel
                        if (inside != null && label != null) {
                            Button(
                                onClick = {
                                    when (inside) {
                                        is ThingInside.Molecule -> onEvent(AtomEvent.MoleculeOpened(inside.id))
                                        is ThingInside.Reaction -> onEvent(AtomEvent.ReactionOpened(inside.id))
                                        is ThingInside.Allotrope -> onEvent(AtomEvent.ThingAllotropeOpened(inside.index))
                                    }
                                },
                                modifier = NoFocus.height(56.dp),
                            ) { Text(label.get(language), maxLines = 1) }
                        }
                        Button(onClick = { onEvent(AtomEvent.ThingSelected(null)) }, modifier = NoFocus.height(56.dp)) { Text(str(R.string.thing_back), maxLines = 1) }
                    }
                }
                // v1.14.0: the thing's own action, one tap (strike the match, open the drink, switch the lamp).
                val action = thing.action
                if (selected && action != null) {
                    Button(onClick = { onEvent(AtomEvent.ThingActionToggled) }, modifier = NoFocus.fillMaxWidth().height(64.dp)) {
                        Text((if (state.thingActive) action.off else action.on).get(language), maxLines = 1, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    }
                }
            }
        }
        // v1.12.0: bench experiments about this element, one tap to open the lab on it.
        if (state.experiments.isNotEmpty()) {
            CardSection(str(R.string.atom_experiments)) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    state.experiments.forEach { experiment ->
                        Button(onClick = { onEvent(AtomEvent.ExperimentOpened(experiment.id)) }, modifier = NoFocus.fillMaxWidth().height(64.dp)) {
                            Icon(painterResource(R.drawable.ic_player_play), contentDescription = null, modifier = Modifier.size(22.dp))
                            Text(experiment.name.get(language), maxLines = 1, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

/**
 * "前沿" (v1.99.0): the research topics that turn on this element, read on its own card. One topic
 * is open at a time; closed, a topic is its title and its one-line summary.
 */
@Composable
private fun FrontierPage(atomicNumber: Int, topics: List<FrontierTopic>, language: AppLanguage) {
    var open by rememberSaveable(atomicNumber) { mutableStateOf<String?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        topics.forEach { topic ->
            val expanded = open == topic.id
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(PicoTheme.colorScheme.fillTertiary).padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(topic.title.get(language), style = PicoTheme.typography.titleLarge, color = PicoTheme.colorScheme.labelPrimary)
                Text(topic.tagline.get(language), style = PicoTheme.typography.bodyLargeMultiline, color = PicoTheme.colorScheme.labelPrimary)
                topic.prize?.let { Text(it.get(language), style = PicoTheme.typography.labelLarge, color = PicoTheme.colorScheme.labelSecondary) }
                if (expanded) {
                    // QA #33: the 收起 at the end of an open topic is below the visible part of the card; this one stays in view.
                    Button(onClick = { open = null }, modifier = NoFocus.height(56.dp)) { Text(str(R.string.frontier_fold), maxLines = 1) }
                    listOf(R.string.frontier_what to topic.what, R.string.frontier_why to topic.why, R.string.frontier_open to topic.open).forEach { (heading, text) ->
                        Text(str(heading), style = PicoTheme.typography.titleMedium, color = PicoTheme.colorScheme.labelSecondary)
                        Text(text.get(language), style = PicoTheme.typography.bodyLargeMultiline, color = PicoTheme.colorScheme.labelPrimary)
                    }
                    Text(str(R.string.frontier_papers), style = PicoTheme.typography.titleMedium, color = PicoTheme.colorScheme.labelSecondary)
                    topic.papers.forEach { paper -> Text(paper.line, style = PicoTheme.typography.bodyLarge, color = PicoTheme.colorScheme.labelSecondary) }
                }
                Button(onClick = { open = if (expanded) null else topic.id }, modifier = NoFocus.height(56.dp)) {
                    Text(str(if (expanded) R.string.frontier_fold else R.string.frontier_read), maxLines = 1)
                }
            }
        }
    }
}

/**
 * Reactions for the chosen level: beginner = junior-school and hand-animated ones (at least three
 * when the element has that many), school = junior + senior, university = everything. A level that
 * would be empty falls through to the next one, so no element loses its list.
 */
private fun reactionsFor(state: AtomUiState): List<com.example.elementspace.p7c3a91e4.domain.model.Reaction> {
    val all = state.reactions
    // Beginner: junior-school reactions and the hand-animated ones, topped up to three from the next level.
    val junior = all.filter { SchoolStage.JUNIOR in it.stages || !it.schematic }
    val school = all.filter { it.stages.isNotEmpty() }
    val basic = (junior + (school + all).filter { it !in junior }).take(maxOf(junior.size, 3))
    return when (state.level) {
        LearningLevel.BASIC -> basic
        LearningLevel.SCHOOL -> school.ifEmpty { all }
        LearningLevel.UNIVERSITY -> all
    }
}

private enum class AtomPage { ORBITALS, STRUCTURE, REACTIONS, MOLECULES, LIFE, PROPERTIES, FRONTIER }

/** What the atom is made of; the sections follow the selected view. */
@Composable
private fun StructurePage(state: AtomUiState, element: Element, onEvent: (AtomEvent) -> Unit) {
    // v1.7.0 "一句话看懂": the plain sentence comes before anything else.
    Text(
        ElementSummary.of(element, ElementReactions.NOTES[element.symbol]).get(state.language),
        style = PicoTheme.typography.titleMedium,
        color = Color(0xFF1D2127),
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(ElementColors.ConditionChip).padding(horizontal = 20.dp, vertical = 14.dp),
    )
    ViewNote(state)
    if (state.charge != 0) {
        // v1.6.0: what the atom has just become, in one or two plain sentences.
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(ElementColors.ConditionChip).padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(str(R.string.ion, ionSymbol(element.symbol, state.charge)), style = PicoTheme.typography.titleLarge, color = Color(0xFF1D2127))
            Text(IonText.explain(element, state.charge, state.configuration?.shells.orEmpty()).get(state.language), style = PicoTheme.typography.bodyLargeMultiline, color = Color(0xFF1D2127))
        }
    }
    when (state.view) {
        AtomViewMode.SHELL -> {
            Section(str(R.string.particles)) { ParticleCounts(state) }
            state.configuration?.let { Section(str(R.string.electron_shells)) { ShellBars(it.shells) } }
            IsotopeList(state, element, onEvent)
        }
        AtomViewMode.NUCLEUS -> {
            Section(str(R.string.particles)) {
                ParticleCounts(state)
                MassNumberLine(state)
            }
            IsotopeList(state, element, onEvent)
        }
        AtomViewMode.CLOUD -> {
            state.configuration?.let { configuration ->
                Section(str(R.string.subshells)) {
                    SubshellToggles(
                        subshells = configuration.subshells,
                        hidden = state.hiddenSubshells,
                        onToggle = { onEvent(AtomEvent.SubshellToggled(it)) },
                    )
                }
                Section(str(R.string.configuration)) {
                    Text(
                        text = configuration.notation(),
                        style = PicoTheme.typography.bodyLargeMultiline,
                        color = PicoTheme.colorScheme.labelPrimary,
                    )
                }
            }
        }
        AtomViewMode.ALLOTROPE -> AllotropeList(state, onEvent)
    }
    if (state.advancedExpanded && state.view != AtomViewMode.ALLOTROPE) {
        ChargeStepper(state, element, onEvent)
    }
}

private val NoFocus = Modifier.focusProperties { canFocus = false }

/** Common school reactions with this element; ▶ shows one in the reaction Volume. */
@Composable
private fun ReactionsSection(state: AtomUiState, onEvent: (AtomEvent) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        state.reactions.forEach { reaction ->
            Row(
                modifier =
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(PicoTheme.colorScheme.fillTertiary)
                        .then(NoFocus)
                        .clickable { onEvent(AtomEvent.ReactionOpened(reaction.id)) }
                        .padding(start = 20.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // gate:allow button-gap equation and tag lines of one row; the only button is the trailing ▶
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    EquationLine(reaction, state.language, big = false)
                    TypeTags(reaction, state.language)
                }
                IconButton(onClick = { onEvent(AtomEvent.ReactionOpened(reaction.id)) }, modifier = NoFocus) {
                    Icon(painterResource(R.drawable.ic_player_play), contentDescription = str(R.string.open_reaction))
                }
            }
        }
    }
}

/** Four facts about how carbon bonds, one row each. */
@Composable
private fun CarbonBondingSection() {
    val facts =
        listOf(
            R.string.carbon_bond_four to R.string.carbon_bond_four_line,
            R.string.carbon_bond_orders to R.string.carbon_bond_orders_line,
            R.string.carbon_bond_chain to R.string.carbon_bond_chain_line,
            R.string.carbon_bond_ring to R.string.carbon_bond_ring_line,
        )
    Section(str(R.string.carbon_bonding)) {
        facts.forEach { (title, line) ->
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(PicoTheme.colorScheme.fillTertiary).padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(str(title), style = PicoTheme.typography.titleMedium, color = PicoTheme.colorScheme.labelPrimary, maxLines = 1)
                Text(str(line), style = PicoTheme.typography.bodyLargeMultiline, color = PicoTheme.colorScheme.labelSecondary)
            }
        }
    }
}

/** Molecules with this element, grouped by carbon skeleton; ▶ shows one in the molecule Volume. */
@Composable
private fun MoleculesSection(state: AtomUiState, onEvent: (AtomEvent) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        state.molecules.groupBy { it.skeleton }.toSortedMap().forEach { (skeleton, molecules) ->
            Text(
                if (state.language == AppLanguage.ZH) skeleton.zh else skeleton.en,
                style = PicoTheme.typography.titleMedium,
                color = PicoTheme.colorScheme.labelSecondary,
                modifier = Modifier.padding(top = 12.dp),
            )
            molecules.forEach { molecule ->
                Row(
                    modifier =
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(PicoTheme.colorScheme.fillTertiary)
                            .then(NoFocus)
                            .clickable { onEvent(AtomEvent.MoleculeOpened(molecule.id)) }
                            .heightIn(min = 72.dp)
                            .padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // gate:allow button-gap name and formula lines of one row; the only button is the trailing ▶
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(molecule.name.get(state.language), style = PicoTheme.typography.titleMedium, color = PicoTheme.colorScheme.labelPrimary, maxLines = 1)
                        Text(molecule.formulaLine(), style = PicoTheme.typography.bodyLarge, color = PicoTheme.colorScheme.labelSecondary, maxLines = 1)
                    }
                    IconButton(onClick = { onEvent(AtomEvent.MoleculeOpened(molecule.id)) }, modifier = NoFocus) {
                        Icon(painterResource(R.drawable.ic_player_play), contentDescription = str(R.string.open_molecule))
                    }
                }
            }
        }
    }
}

/** What the current view shows and that it is a teaching picture, not a measurement. */
@Composable
private fun ViewNote(state: AtomUiState) {
    val caption =
        when (state.view) {
            AtomViewMode.SHELL -> str(R.string.caption_shell)
            AtomViewMode.NUCLEUS -> str(R.string.caption_nucleus) + " · " + str(R.string.nucleus_note)
            AtomViewMode.CLOUD -> str(R.string.caption_cloud)
            AtomViewMode.ALLOTROPE -> str(R.string.allotrope_note)
        }
    Text(caption, style = PicoTheme.typography.bodyLarge, color = PicoTheme.colorScheme.labelSecondary)
}

/** The one-line sum that ties the nucleus picture to the mass number. */
@Composable
private fun MassNumberLine(state: AtomUiState) {
    Text(
        text = str(R.string.mass_number, state.protons, state.neutrons, state.protons + state.neutrons),
        style = PicoTheme.typography.titleMedium,
        color = PicoTheme.colorScheme.labelPrimary,
    )
}

/** One switch per occupied subshell so each orbital shape can be studied on its own. */
@Composable
private fun SubshellToggles(subshells: List<Subshell>, hidden: Set<String>, onToggle: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        subshells.sortedWith(compareBy({ it.n }, { it.l })).forEach { subshell ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(12.dp).clip(CircleShape).background(ElementColors.orbital(subshell.l)))
                Text(
                    text = subshell.label + superscript(subshell.electrons),
                    style = PicoTheme.typography.bodyLarge,
                    color = PicoTheme.colorScheme.labelPrimary,
                    modifier = Modifier.weight(1f),
                )
                Switch(checked = subshell.label !in hidden, onCheckedChange = { onToggle(subshell.label) })
            }
        }
    }
}

/** A titled block; every section of the panel uses the same title style and spacing. */
@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle(title)
        content()
    }
}

/** The element as a compact periodic-table cell: symbol on the left, name and numbers beside it. */
@Composable
private fun ElementHero(element: Element, language: AppLanguage) {
    val tint = ElementColors.category(element.category)
    val sheen = PicoTheme.colorScheme.labelPrimaryLight
    val onTint = PicoTheme.colorScheme.labelPrimaryLight
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(tint.copy(alpha = 0.8f))
                .background(Brush.verticalGradient(0f to sheen.copy(alpha = 0.22f), 0.6f to sheen.copy(alpha = 0.04f), 1f to Color.Transparent))
                .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text(element.symbol, style = PicoTheme.typography.displayMedium, color = onTint, maxLines = 1)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("${element.name(language)} · ${element.atomicNumber}", style = PicoTheme.typography.headlineSmall, color = onTint, maxLines = 1)
            val english = if (language != AppLanguage.EN) "${element.nameEn} · " else ""
            Text(english + String.format(Locale.US, "%.3f", element.atomicMass), style = PicoTheme.typography.bodyLarge, color = onTint.copy(alpha = 0.9f), maxLines = 1)
            val group = element.group
            val place = if (group != null) str(R.string.period_group, element.period, group) else str(R.string.period_fblock, element.period)
            Text("${str(element.category.labelRes())} · $place", style = PicoTheme.typography.bodyLarge, color = onTint.copy(alpha = 0.9f), maxLines = 1)
        }
    }
}

@Composable
private fun ParticleCounts(state: AtomUiState) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ParticleCell("p⁺", state.protons, str(R.string.proton), ElementColors.ParticleProton, null, Modifier.weight(1f))
        ParticleCell("n⁰", state.neutrons, str(R.string.neutron), ElementColors.ParticleNeutron, state.neutronDelta.takeIf { it != 0 }, Modifier.weight(1f))
        ParticleCell("e⁻", state.electrons, str(R.string.electron), ElementColors.ParticleElectron, (-state.charge).takeIf { it != 0 }, Modifier.weight(1f))
    }
}

@Composable
private fun ParticleCell(symbol: String, count: Int, label: String, color: Color, delta: Int?, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(20.dp)).background(PicoTheme.colorScheme.fillTertiary).padding(horizontal = 12.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.size(14.dp).clip(CircleShape).background(color))
            Text(symbol, style = PicoTheme.typography.labelLarge, color = PicoTheme.colorScheme.labelSecondary)
            if (delta != null) {
                Text(if (delta > 0) "+$delta" else delta.toString(), style = PicoTheme.typography.labelLarge, color = PicoTheme.colorScheme.passable)
            }
        }
        Text(count.toString(), style = PicoTheme.typography.headlineSmall, color = PicoTheme.colorScheme.labelPrimary, maxLines = 1)
        Text(label, style = PicoTheme.typography.bodyLarge, color = PicoTheme.colorScheme.labelSecondary, maxLines = 1)
    }
}

/** One bar per electron shell, matching the rings of the shell view from the inside out. */
@Composable
private fun ShellBars(shells: List<Int>) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        shells.forEachIndexed { index, electrons ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = SHELL_NAMES.getOrNull(index)?.toString() ?: (index + 1).toString(),
                    style = PicoTheme.typography.titleMedium,
                    color = PicoTheme.colorScheme.labelSecondary,
                    modifier = Modifier.width(20.dp),
                )
                Box(modifier = Modifier.weight(1f).height(12.dp).clip(CircleShape).background(PicoTheme.colorScheme.fillTertiary)) {
                    Box(
                        modifier =
                            Modifier.fillMaxWidth((electrons / SHELL_BAR_FULL).coerceIn(0.04f, 1f))
                                .height(12.dp)
                                .clip(CircleShape)
                                .background(ElementColors.ParticleElectron)
                    )
                }
                Text(
                    text = electrons.toString(),
                    style = PicoTheme.typography.titleMedium,
                    color = PicoTheme.colorScheme.labelPrimary,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(28.dp),
                )
            }
        }
    }
}

/** Reference values for the element; the same numbers the trend colouring of the table uses. */
@Composable
private fun PropertyTable(element: Element) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(PicoTheme.colorScheme.fillTertiary).padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        PropertyRow(str(R.string.trend_electronegativity), element.electronegativity?.let { String.format(Locale.US, "%.2f", it) }, "")
        PropertyRow(str(R.string.trend_radius), element.atomicRadiusPm?.let { String.format(Locale.US, "%.0f", it) }, "pm")
        PropertyRow(str(R.string.ionization_first), element.ionizationEnergyKjMol?.let { String.format(Locale.US, "%.0f", it) }, "kJ/mol")
        PropertyRow(str(R.string.trend_density), element.densityGcm3?.let { if (it < 0.01) "<0.01" else String.format(Locale.US, "%.2f", it) }, "g/cm³")
    }
}

@Composable
private fun PropertyRow(label: String, value: String?, unit: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = PicoTheme.typography.bodyLarge, color = PicoTheme.colorScheme.labelSecondary, maxLines = 1)
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value ?: "—", style = PicoTheme.typography.titleMedium, color = PicoTheme.colorScheme.labelPrimary, maxLines = 1)
            if (value != null && unit.isNotEmpty()) {
                Text(unit, style = PicoTheme.typography.labelLarge, color = PicoTheme.colorScheme.labelTertiary, maxLines = 1)
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = PicoTheme.typography.titleMedium, color = PicoTheme.colorScheme.labelPrimary)
}

@Composable
private fun IsotopeList(state: AtomUiState, element: Element, onEvent: (AtomEvent) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionTitle(str(R.string.isotopes))
        state.isotopes.forEachIndexed { index, isotope ->
            ListItem(
                modifier = Modifier.fillMaxWidth().clickable { onEvent(AtomEvent.IsotopeSelected(index)) },
                headlineContent = { Text("${element.name(state.language)}-${isotope.massNumber}", maxLines = 1) },
                supportingContent = { IsotopeDetail(isotope, state.language) },
                leadingContent = { Text(superscript(isotope.massNumber) + element.symbol, style = PicoTheme.typography.titleMedium) },
                trailingContent = { if (index == state.isotopeIndex) SelectedMark() },
            )
        }
    }
}

@Composable
private fun IsotopeDetail(isotope: Isotope, language: AppLanguage) {
    val abundance = isotope.abundancePercent
    val amount = if (abundance != null) str(R.string.abundance, formatAbundance(abundance)) else str(R.string.trace)
    val halfLife = if (language == AppLanguage.ZH) isotope.halfLifeZh else isotope.halfLifeEn
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        if (!isotope.stable) {
            Icon(
                painter = painterResource(R.drawable.ic_exclamation_mark_fill),
                contentDescription = str(R.string.radioactive),
                modifier = Modifier.size(14.dp),
                tint = PicoTheme.colorScheme.alert,
            )
        }
        val stability = if (halfLife == null) str(R.string.stable) else "${str(R.string.radioactive)} · ${str(R.string.half_life, halfLife)}"
        Text("$amount · $stability", maxLines = 2)
    }
}

private fun formatAbundance(value: Double): String =
    if (value >= 10) String.format(Locale.US, "%.1f", value) else String.format(Locale.US, "%.3f", value).trimEnd('0').trimEnd('.')

@Composable
private fun AllotropeList(state: AtomUiState, onEvent: (AtomEvent) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionTitle(str(R.string.allotropes))
        if (state.allotropes.isEmpty()) {
            Text(str(R.string.no_allotrope), style = PicoTheme.typography.bodyLarge, color = PicoTheme.colorScheme.labelSecondary)
        }
        state.allotropes.forEachIndexed { index, allotrope ->
            val zh = state.language == AppLanguage.ZH
            ListItem(
                modifier = Modifier.fillMaxWidth().clickable { onEvent(AtomEvent.AllotropeSelected(index)) },
                headlineContent = { Text(if (zh) allotrope.nameZh else allotrope.nameEn, maxLines = 1) },
                supportingContent = { Text(if (zh) allotrope.noteZh else allotrope.noteEn, maxLines = 2) },
                leadingContent = { Text(allotrope.badge, style = PicoTheme.typography.titleMedium) },
                trailingContent = { if (index == state.allotropeIndex) SelectedMark() },
            )
        }
    }
}

@Composable
private fun SelectedMark() {
    Icon(painter = painterResource(R.drawable.ic_check), contentDescription = null, modifier = Modifier.size(24.dp))
}

@Composable
private fun ChargeStepper(state: AtomUiState, element: Element, onEvent: (AtomEvent) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(str(R.string.charge), style = PicoTheme.typography.titleMedium, color = PicoTheme.colorScheme.labelPrimary)
            Text(
                text = if (state.charge == 0) str(R.string.neutral_atom) else str(R.string.ion, ionSymbol(element.symbol, state.charge)),
                style = PicoTheme.typography.bodyLarge,
                color = PicoTheme.colorScheme.labelSecondary,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            IconButton(onClick = { onEvent(AtomEvent.ChargeStepped(-1)) }, enabled = state.charge > state.minCharge) {
                Icon(painterResource(R.drawable.ic_minus), contentDescription = str(R.string.charge_decrease))
            }
            Text(
                text = if (state.charge > 0) "+${state.charge}" else state.charge.toString(),
                style = PicoTheme.typography.titleMedium,
                color = PicoTheme.colorScheme.labelPrimary,
            )
            IconButton(onClick = { onEvent(AtomEvent.ChargeStepped(1)) }, enabled = state.charge < state.maxCharge) {
                Icon(painterResource(R.drawable.ic_plus), contentDescription = str(R.string.charge_increase))
            }
        }
    }
}
