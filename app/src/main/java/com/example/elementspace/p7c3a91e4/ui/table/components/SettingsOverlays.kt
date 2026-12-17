package com.example.elementspace.p7c3a91e4.ui.table.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import com.example.elementspace.p7c3a91e4.data.repository.Experiments
import androidx.compose.ui.unit.dp
import com.example.elementspace.p7c3a91e4.R
import com.example.elementspace.p7c3a91e4.domain.model.AppLanguage
import com.example.elementspace.p7c3a91e4.domain.usecase.CollideResult
import com.example.elementspace.p7c3a91e4.domain.usecase.CollideVerdict
import com.example.elementspace.p7c3a91e4.domain.usecase.collideNote
import com.example.elementspace.p7c3a91e4.domain.usecase.collideVerdict
import com.example.elementspace.p7c3a91e4.domain.usecase.collideWhy
import com.example.elementspace.p7c3a91e4.ui.reaction.components.EquationLine
import com.example.elementspace.p7c3a91e4.ui.table.CollideOutcome
import com.example.elementspace.p7c3a91e4.ui.table.PeriodicTableEvent
import com.example.elementspace.p7c3a91e4.ui.theme.ElementColors
import com.example.elementspace.p7c3a91e4.ui.theme.str
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.IconButton
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text

internal val NoFocus = Modifier.focusProperties { canFocus = false }

/** Height of the table's title bar in px, as the screen measured it; see [Scrim]. */
internal val titleBarPx = androidx.compose.runtime.mutableIntStateOf(0)

/**
 * Dims the table and swallows taps so only the card on top can be used.
 *
 * A card that fits under the title bar is centred in that part of the window, so it does not lie half over the bar's
 * buttons (QA q17-5: centred in the whole window, 29 of the 30 English topic cards of v1.101.0 reached over them). A
 * card gets no more height than the room under the bar (QA q18-5: seven English topic cards still reached over the
 * bar's buttons): a longer one scrolls its text, and every card has a scrolling body with a "more below" line. Until
 * the bar has been measured a card may be as tall as the window. See [cardTop].
 */
@Composable
internal fun Scrim(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    val bar = titleBarPx.intValue
    androidx.compose.ui.layout.Layout(
        content = {
            // The card itself eats taps so they do not reach the scrim.
            Box(modifier = Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}) { content() }
        },
        modifier =
            Modifier.fillMaxSize()
                .background(Color.Black.copy(alpha = 0.35f))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
    ) { measurables, constraints ->
        val foot = CARD_FOOT.roundToPx()
        val room = constraints.maxHeight - bar - foot
        val card = measurables.first().measure(constraints.copy(minWidth = 0, minHeight = 0, maxHeight = if (bar > 0 && room > 0) room else constraints.maxHeight))
        val y = cardTop(constraints.maxHeight, bar, card.height, foot)
        layout(constraints.maxWidth, constraints.maxHeight) { card.place((constraints.maxWidth - card.width) / 2, y) }
    }
}

/** Room kept under a card that stands below the title bar. */
private val CARD_FOOT = 16.dp

@Composable
internal fun Card(width: androidx.compose.ui.unit.Dp, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier =
            Modifier.width(width)
                .clip(RoundedCornerShape(32.dp))
                // Opaque so the table tiles behind never show through the text (emulator check v1.1.0).
                .background(ElementColors.OverlayCard)
                .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) { content() }
}

/** "How to use": one row per action, hand and controller side by side (profile B19, D19). */
@Composable
fun HowToOverlay(onClose: () -> Unit) {
    val rows =
        listOf(
            Triple(R.string.how_to_open, R.string.how_to_open_hand, R.string.how_to_open_ctrl),
            Triple(R.string.how_to_rotate, R.string.how_to_rotate_hand, R.string.how_to_rotate_ctrl),
            Triple(R.string.how_to_scale, R.string.how_to_scale_hand, R.string.how_to_scale_ctrl),
            Triple(R.string.how_to_reaction, R.string.how_to_reaction_both, 0),
            Triple(R.string.how_to_molecule, R.string.how_to_molecule_both, 0),
            Triple(R.string.how_to_play, R.string.how_to_play_both, 0),
            Triple(R.string.how_to_guide, R.string.how_to_guide_both, 0),
            Triple(R.string.how_to_lab, R.string.how_to_lab_both, 0),
            Triple(R.string.how_to_collide, R.string.how_to_collide_both, 0),
            Triple(R.string.how_to_close, R.string.how_to_close_hand, R.string.how_to_close_ctrl),
            // BACK / B only closes a card on the table window, never a window (v1.18.1: the page claimed it did).
            Triple(R.string.how_to_back, R.string.how_to_back_hand, R.string.how_to_back_ctrl),
        )
    Scrim(onDismiss = onClose) {
        Card(width = 860.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(str(R.string.how_to_title), style = PicoTheme.typography.headlineSmall, color = PicoTheme.colorScheme.labelPrimary, modifier = Modifier.weight(1f))
                IconButton(onClick = onClose, modifier = NoFocus) {
                    Icon(painterResource(R.drawable.ic_check), contentDescription = str(R.string.close))
                }
            }
            HowToRow(str(R.string.how_to_col_action), str(R.string.how_to_col_hand), str(R.string.how_to_col_controller), header = true)
            // The rows give way (and scroll) before the title and the last line are pushed out of the window
            // (v1.18.2: with eleven rows the gold-electron line was cut off, QA k13).
            Column(modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                rows.forEach { (action, hand, ctrl) ->
                    HowToRow(str(action), str(hand), if (ctrl == 0) null else str(ctrl), header = false)
                }
            }
            Text(str(R.string.how_to_hint), style = PicoTheme.typography.bodyMedium, color = PicoTheme.colorScheme.labelSecondary)
        }
    }
}

@Composable
private fun HowToRow(action: String, hand: String, controller: String?, header: Boolean) {
    val style = if (header) PicoTheme.typography.titleSmall else PicoTheme.typography.bodyLarge
    val color = if (header) PicoTheme.colorScheme.labelSecondary else PicoTheme.colorScheme.labelPrimary
    Row(modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(action, style = if (header) style else PicoTheme.typography.titleSmall, color = color, modifier = Modifier.width(220.dp), maxLines = 2)
        if (controller == null) {
            Text(hand, style = style, color = color, modifier = Modifier.weight(2f), maxLines = 2)
        } else {
            Text(hand, style = style, color = color, modifier = Modifier.weight(1f), maxLines = 2)
            Text(controller, style = style, color = color, modifier = Modifier.weight(1f), maxLines = 2)
        }
    }
}

/** Exit with a second confirmation (profile D26). */
@Composable
fun ExitConfirmOverlay(onCancel: () -> Unit, onExit: () -> Unit) {
    Scrim(onDismiss = onCancel) {
        Card(width = 520.dp) {
            Icon(
                painterResource(R.drawable.ic_exit),
                contentDescription = null,
                modifier = Modifier.size(56.dp).align(Alignment.CenterHorizontally),
                tint = PicoTheme.colorScheme.labelPrimary,
            )
            Text(
                str(R.string.exit_confirm_title),
                style = PicoTheme.typography.headlineSmall,
                color = PicoTheme.colorScheme.labelPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                str(R.string.exit_confirm_line),
                style = PicoTheme.typography.bodyLarge,
                color = PicoTheme.colorScheme.labelSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(onClick = onCancel, modifier = NoFocus.weight(1f).height(64.dp)) {
                    Text(str(R.string.cancel), maxLines = 1, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                }
                Button(onClick = onExit, modifier = NoFocus.weight(1f).height(64.dp)) {
                    Icon(painterResource(R.drawable.ic_exit), contentDescription = null, modifier = Modifier.size(24.dp), tint = PicoTheme.colorScheme.alert)
                    Text(str(R.string.exit_yes), maxLines = 1, color = PicoTheme.colorScheme.alert)
                }
            }
        }
    }
}

/**
 * Result of 碰一碰 (v1.6.0): the two elements, whether they react, why, and what to do next.
 * Everything is a single tap: ▶ opens the 3D reaction, the other buttons close or open an element.
 */
@Composable
fun CollideOverlay(outcome: CollideOutcome, language: AppLanguage, onEvent: (PeriodicTableEvent) -> Unit) {
    val close = { onEvent(PeriodicTableEvent.CollideDismissed) }
    Scrim(onDismiss = close) {
        Card(width = 760.dp) {
            // QA q18-1: a general statement of the book about one of the two is not "no common direct reaction".
            val general = collideNote(outcome.a, outcome.b, outcome.result)?.general == true
            val picked = remember(outcome) { androidx.compose.runtime.mutableStateOf(emptyList<String>()) }
            val elements = remember { com.example.elementspace.p7c3a91e4.data.repository.BundledElementRepository().elements() }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    com.example.elementspace.p7c3a91e4.domain.usecase.collideTitle(
                        com.example.elementspace.p7c3a91e4.domain.usecase.collideTitleElements(listOf(outcome.a, outcome.b), picked.value, elements), language,
                    ),
                    style = PicoTheme.typography.headlineSmall,
                    color = PicoTheme.colorScheme.labelPrimary,
                    modifier = Modifier.weight(1f),
                    // Two lines: four English names do not fit on one next to the verdict chip (q33-2).
                    maxLines = 2,
                )
                val (label, ink, chip) =
                    when (collideVerdict(outcome.result, outcome.compounds)) {
                        CollideVerdict.REACTS -> Triple(R.string.collide_yes, Color(0xFF1F9D55), Color(0xFFE3F6EA))
                        CollideVerdict.BY_RULE -> Triple(R.string.collide_by_rule, Color(0xFF1F9D55), Color(0xFFE3F6EA))
                        CollideVerdict.NO_REACTION -> Triple(R.string.collide_no, Color(0xFFD03A2F), Color(0xFFFDE8E6))
                        CollideVerdict.ALLOY -> Triple(R.string.collide_alloy, Color(0xFF2F6FB0), Color(0xFFE4EEF9))
                        CollideVerdict.NOT_DIRECTLY -> Triple(R.string.collide_not_directly, Color(0xFF2F6FB0), Color(0xFFE4EEF9))
                        CollideVerdict.NO_EXPERIMENT -> Triple(R.string.collide_no_experiment, Color(0xFF5B6370), Color(0xFFECEEF1))
                        CollideVerdict.UNKNOWN -> Triple(if (general) R.string.collide_general else R.string.collide_unknown, Color(0xFF5B6370), Color(0xFFECEEF1))
                    }
                Text(
                    str(label),
                    style = PicoTheme.typography.titleMedium,
                    color = ink,
                    modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(chip).padding(horizontal = 14.dp, vertical = 4.dp),
                    maxLines = 1,
                )
            }
            val scroll = rememberScrollState()
            val jump = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<Int?>(null) }
            com.example.elementspace.p7c3a91e4.ui.navigation.DebugBus.Collect { command -> if (command.cmd == "cardscroll") jump.value = command.number ?: Int.MAX_VALUE }
            androidx.compose.runtime.LaunchedEffect(jump.value) { jump.value?.let { scroll.scrollTo(it) } }
            // gate:allow button-gap the scrolling body of one result card: why, equations and compounds
            Column(modifier = Modifier.weight(1f, fill = false).verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            when (val result = outcome.result) {
                is CollideResult.Reacts -> {
                    Text(str(R.string.collide_why), style = PicoTheme.typography.titleMedium, color = PicoTheme.colorScheme.labelSecondary)
                    Text(result.why.get(language), style = PicoTheme.typography.bodyLargeMultiline, color = PicoTheme.colorScheme.labelPrimary)
                    result.reactions.take(3).forEach { reaction ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(PicoTheme.colorScheme.fillTertiary).padding(start = 20.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            // gate:allow button-gap equation and its phenomenon line belong together; the only button is the trailing one
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                EquationLine(reaction, language, big = false)
                                Text(reaction.phenomenon.get(language), style = PicoTheme.typography.bodyLarge, color = PicoTheme.colorScheme.labelSecondary, maxLines = 2)
                            }
                            Button(onClick = { onEvent(PeriodicTableEvent.CollideReactionOpened(reaction.id)) }, modifier = NoFocus.height(64.dp)) {
                                Icon(painterResource(R.drawable.ic_player_play), contentDescription = null, modifier = Modifier.size(24.dp))
                                Text(str(R.string.collide_watch), maxLines = 1)
                            }
                        }
                    }
                    // v1.12.0: when the bench has this reaction as an experiment, offer it.
                    result.reactions.firstNotNullOfOrNull { Experiments.forReaction(it.id) }?.let { experiment ->
                        Button(onClick = { onEvent(PeriodicTableEvent.LabOpened(experiment.id)) }, modifier = NoFocus.fillMaxWidth().height(64.dp)) {
                            Text(str(R.string.collide_lab, experiment.name.get(language)), maxLines = 1, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                        }
                    }
                }
                is CollideResult.NoReaction -> {
                    Text(str(R.string.collide_why), style = PicoTheme.typography.titleMedium, color = PicoTheme.colorScheme.labelSecondary)
                    Text(collideWhy(result, outcome.compounds).get(language), style = PicoTheme.typography.bodyLargeMultiline, color = PicoTheme.colorScheme.labelPrimary)
                    result.source?.let { Text(str(R.string.rx_source, it.get(language)), style = PicoTheme.typography.labelLarge, color = PicoTheme.colorScheme.labelSecondary) }
                }
                is CollideResult.ReactsByRule -> {
                    Text(str(R.string.collide_why), style = PicoTheme.typography.titleMedium, color = PicoTheme.colorScheme.labelSecondary)
                    Text(result.why.get(language), style = PicoTheme.typography.bodyLargeMultiline, color = PicoTheme.colorScheme.labelPrimary)
                    Text(str(R.string.rx_source, result.source.get(language)), style = PicoTheme.typography.labelLarge, color = PicoTheme.colorScheme.labelSecondary)
                }
                is CollideResult.NoExperiment -> Text(result.why.get(language), style = PicoTheme.typography.bodyLargeMultiline, color = PicoTheme.colorScheme.labelPrimary)
                CollideResult.NoCommonReaction -> {
                    Text(str(if (general) R.string.collide_general_line else R.string.collide_unknown_line), style = PicoTheme.typography.bodyLargeMultiline, color = PicoTheme.colorScheme.labelPrimary)
                    collideNote(outcome.a, outcome.b, result)?.let { note ->
                        Text(note.text.get(language), style = PicoTheme.typography.bodyLargeMultiline, color = PicoTheme.colorScheme.labelPrimary)
                        Text(str(R.string.rx_source, note.source.get(language)), style = PicoTheme.typography.labelLarge, color = PicoTheme.colorScheme.labelSecondary)
                    }
                }
            }
            // Neither card has an equation to open, so both offer the two elements' own reactions (v1.97.0 added the rule card).
            if (outcome.result is CollideResult.ReactsByRule || outcome.result == CollideResult.NoCommonReaction) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    listOf(outcome.a, outcome.b).forEach { element ->
                        Button(onClick = { onEvent(PeriodicTableEvent.CollideElementOpened(element.atomicNumber)) }, modifier = NoFocus.weight(1f).height(64.dp)) {
                            Text(str(R.string.collide_see, element.name(language)), maxLines = 1)
                        }
                    }
                }
            }
            com.example.elementspace.p7c3a91e4.ui.common.CompoundRows(outcome.a.symbol, outcome.b.symbol, outcome.compounds, language, onPicked = { picked.value = it }) { onEvent(PeriodicTableEvent.CollideMoleculeOpened(it)) }
            }
            com.example.elementspace.p7c3a91e4.ui.common.MoreBelow(scroll)
            Button(onClick = close, modifier = NoFocus.fillMaxWidth().padding(top = 8.dp).height(64.dp)) {
                Text(str(R.string.collide_again), maxLines = 1, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            }
        }
    }
}
