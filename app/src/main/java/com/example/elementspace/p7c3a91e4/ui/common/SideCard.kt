package com.example.elementspace.p7c3a91e4.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.remember
import com.example.elementspace.p7c3a91e4.data.repository.BundledReactionRepository
import com.example.elementspace.p7c3a91e4.domain.model.GuideCollide
import com.example.elementspace.p7c3a91e4.domain.usecase.CollideResult
import com.example.elementspace.p7c3a91e4.domain.usecase.CollideVerdict
import com.example.elementspace.p7c3a91e4.domain.usecase.collideNote
import com.example.elementspace.p7c3a91e4.domain.usecase.collideVerdict
import com.example.elementspace.p7c3a91e4.domain.usecase.collideWhy
import com.example.elementspace.p7c3a91e4.domain.usecase.ChemicalFormula
import com.pico.spatial.ui.platform.containers.LocalSpatialNavigator
import com.example.elementspace.p7c3a91e4.ui.navigation.WindowIds
import com.example.elementspace.p7c3a91e4.ui.navigation.WindowPlacer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.elementspace.p7c3a91e4.R
import com.example.elementspace.p7c3a91e4.data.repository.InMemorySessionRepository
import com.example.elementspace.p7c3a91e4.domain.model.AppLanguage
import com.example.elementspace.p7c3a91e4.domain.model.GuideHint
import com.example.elementspace.p7c3a91e4.domain.model.GuideRequest
import com.example.elementspace.p7c3a91e4.ui.theme.AppLocale
import com.example.elementspace.p7c3a91e4.ui.theme.ElementColors
import com.example.elementspace.p7c3a91e4.ui.theme.str
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.foundation.geometry.DpOffset3D
import com.pico.spatial.ui.foundation.geometry.NormalizedPoint3D
import com.pico.spatial.ui.foundation.geometry.Rotation3D
import com.pico.spatial.ui.foundation.geometry.RotationAxis3D
import com.pico.spatial.ui.foundation.window.Augment
import com.pico.spatial.ui.foundation.window.AugmentContentAlignment
import com.pico.spatial.ui.platform.ViewPoint

/** Reading-sized card of every Volume (v1.3.0: 440 -> 560 dp wide so body text can be larger). */
val SideCardWidth = 560.dp

/**
 * The tallest the card gets; a page with more than this scrolls. A shorter page makes a shorter card
 * (v1.74.0, QA q10-1: at a fixed 920 dp a five-line page left 60–75 % of the card empty).
 */
val SideCardMaxHeight = 920.dp

/**
 * How much larger than its dp sizes the card is drawn (v1.117.0, headset: 「面板可以大一点点，看的清但是有点小」).
 * The card's density is scaled, so its width, height limit, padding and text all grow together; at 1.18 the card
 * is 661 × at most 1086 window dp.
 */
const val SIDE_CARD_SCALE = 1.18f

/**
 * Where the model ends inside its Volume, as a fraction of the Volume width. The scenes fit their
 * content to about 72 % of the half-size (x = 0.86) but the drawn atoms rarely reach it (emulator:
 * x = 0.72 for Na + Cl₂), so the card starts at x = 0.8 instead of outside the 1600 dp cube (v1.2.0 headset: "离着模型很远").
 */
private const val MODEL_EDGE_X = 0.8f
private val CardGap = 24.dp

/**
 * Turned towards a viewer standing in front of the model (v1.2.0 headset: "没有很好的对准用户"),
 * about the card's left edge so that edge stays next to the model.
 */
const val SIDE_CARD_TURN_DEGREES = -20f

private const val CARD_DELAY_FRAMES = 2

/** Which way an Augment's y offset lifts the card: -1 = a negative offset is up. */
private const val CARD_TOP_SIGN = -1f

/**
 * The info card beside a Volume's model: close to the model, turned towards the viewer and
 * following the viewer to whichever side of the Volume they walk to.
 */
@Composable
fun SideCard(left: Boolean = false, tag: String? = null, content: @Composable () -> Unit) {
    // A Volume opened left of the table (v1.18.1) carries its card on its left, or the card would cover the table's edge.
    Augment(
        anchor = NormalizedPoint3D(if (left) 1f - MODEL_EDGE_X else MODEL_EDGE_X, 0.5f, 0.5f),
        // Hung from its top edge, where the top of a full-height card is: the title and the page tabs stay
        // where they are when a short page follows a long one, and the card grows downwards.
        alignment = if (left) AugmentContentAlignment.TopRight else AugmentContentAlignment.TopLeft,
        offset = DpOffset3D(if (left) -CardGap else CardGap, SideCardMaxHeight * SIDE_CARD_SCALE * (CARD_TOP_SIGN / 2), 0.dp),
        rotation3D = Rotation3D(if (left) -SIDE_CARD_TURN_DEGREES else SIDE_CARD_TURN_DEGREES, RotationAxis3D(0f, 1f, 0f), NormalizedPoint3D(if (left) 1f else 0f, 0.5f, 0.5f)),
        followViewpoints = ViewPoint.All,
    ) {
        // The path being followed, repeated here: the table window behind a Volume is dimmed by the system
        // and its guide bar cannot be seen or pressed (v1.18.1, QA q1-1).
        val session = InMemorySessionRepository.shared
        val hint by session.guideHint.collectAsStateWithLifecycle()
        val language by session.language.collectAsStateWithLifecycle()
        val window = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(window.density * SIDE_CARD_SCALE, window.fontScale)) {
        Column(modifier = Modifier.width(SideCardWidth).heightIn(max = SideCardMaxHeight)) {
            val tableOpen by session.tableOpen.collectAsStateWithLifecycle()
            hint?.let { AppLocale(language) { GuideStrip(it, language, tableOpen, session::sendGuideRequest) } }
            Box(modifier = Modifier.fillMaxWidth().weight(1f, fill = false)) {
                // The window and its 3D scene first, the card two frames later (v1.18.6, QA round-6): opening a
                // window laid out its whole card in the same frame as everything else.
                val filled by androidx.compose.runtime.produceState(initialValue = false) {
                    repeat(CARD_DELAY_FRAMES) { androidx.compose.runtime.withFrameNanos { } }
                    value = true
                }
                // What the path's 碰一碰 step found goes here, right under the button that was pressed (v1.18.3, QA q3-1).
                // It takes the card's place rather than lying over it: the card is as tall as what it shows.
                val collide by session.guideCollide.collectAsStateWithLifecycle()
                val navigator = LocalSpatialNavigator.current
                val outcome = collide?.takeIf { hint != null }
                if (outcome == null) {
                    if (filled) content()
                } else {
                    AppLocale(language) {
                        CollideResultPanel(
                            outcome = outcome,
                            language = language,
                            onWatch = { id ->
                                session.setGuideCollide(null)
                                session.showReaction(BundledReactionRepository.shared.electronView(id)?.id ?: id)
                                runCatching { WindowPlacer.open(navigator, WindowIds.REACTION_VOLUME, WindowIds.REACTION_TAG, from = tag) }
                            },
                            onMolecule = { id ->
                                session.setGuideCollide(null)
                                session.showMolecule(id)
                                runCatching { WindowPlacer.open(navigator, WindowIds.MOLECULE_VOLUME, WindowIds.MOLECULE_TAG, from = tag) }
                            },
                            onClose = { session.setGuideCollide(null) },
                        )
                    }
                }
            }
        }
        }
    }
}

/** One step of the guided path on a Volume's card: where we are, the sentence, the button, and a way out. */
@Composable
private fun GuideStrip(hint: GuideHint, language: AppLanguage, tableOpen: Boolean, onRequest: (GuideRequest) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp).clip(RoundedCornerShape(24.dp)).background(ElementColors.OverlayCard).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            "${hint.title.get(language)} · ${if (hint.button == null) "✓" else "${hint.step + 1}/${hint.total}"}",
            style = PicoTheme.typography.titleSmall,
            color = Color(0xFF5B6370),
        )
        Text(hint.text.get(language), style = PicoTheme.typography.titleMedium, color = Color(0xFF1D2127))
        if (!tableOpen) {
            // The path is run by the table window; with it closed the buttons would do nothing.
            Text(str(R.string.guide_table_closed), style = PicoTheme.typography.bodyLarge, color = Color(0xFF5B6370))
            return@Column
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            hint.button?.let { label ->
                Button(onClick = { onRequest(GuideRequest.NEXT) }, modifier = Modifier.focusProperties { canFocus = false }.weight(1f).height(64.dp)) {
                    Icon(painterResource(R.drawable.ic_player_play), contentDescription = null, modifier = Modifier.size(24.dp))
                    Text(label.get(language), maxLines = 2)
                }
            }
            Button(onClick = { onRequest(GuideRequest.EXIT) }, modifier = Modifier.focusProperties { canFocus = false }.height(64.dp)) {
                Text(str(if (hint.button == null) R.string.guide_finish else R.string.guide_exit), maxLines = 1)
            }
        }
    }
}

/**
 * Result of a guided 碰一碰 on the card: the pair, whether they react, why, the equation, and a way on.
 * It covers the card's own content until it is closed or the next step is taken.
 */
@Composable
private fun CollideResultPanel(outcome: GuideCollide, language: AppLanguage, onWatch: (String) -> Unit, onMolecule: (String) -> Unit, onClose: () -> Unit) {
    val ink = Color(0xFF1D2127)
    val soft = Color(0xFF5B6370)
    Column(
        modifier =
            Modifier.fillMaxWidth()
                .padding(16.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(ElementColors.OverlayCard)
                // Taps on the panel must not reach the card underneath.
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        val picked = remember(outcome) { androidx.compose.runtime.mutableStateOf(emptyList<String>()) }
        val elements = remember { com.example.elementspace.p7c3a91e4.data.repository.BundledElementRepository().elements() }
        Text(
            com.example.elementspace.p7c3a91e4.domain.usecase.collideTitle(
                com.example.elementspace.p7c3a91e4.domain.usecase.collideTitleElements(listOf(outcome.a, outcome.b), picked.value, elements), language,
            ),
            style = PicoTheme.typography.titleLarge,
            color = ink,
            maxLines = 2,
        )
        // QA q18-1: a general statement of the book about one of the two is not "no common direct reaction".
        val general = collideNote(outcome.a, outcome.b, outcome.result)?.general == true
        val (label, tone, chip) =
            when (collideVerdict(outcome.result, outcome.compounds)) {
                CollideVerdict.REACTS -> Triple(R.string.collide_yes, Color(0xFF1F9D55), Color(0xFFE3F6EA))
                CollideVerdict.BY_RULE -> Triple(R.string.collide_by_rule, Color(0xFF1F9D55), Color(0xFFE3F6EA))
                CollideVerdict.NO_REACTION -> Triple(R.string.collide_no, Color(0xFFD03A2F), Color(0xFFFDE8E6))
                CollideVerdict.ALLOY -> Triple(R.string.collide_alloy, Color(0xFF2F6FB0), Color(0xFFE4EEF9))
                CollideVerdict.NOT_DIRECTLY -> Triple(R.string.collide_not_directly, Color(0xFF2F6FB0), Color(0xFFE4EEF9))
                CollideVerdict.NO_EXPERIMENT -> Triple(R.string.collide_no_experiment, soft, Color(0xFFE2E5EA))
                CollideVerdict.UNKNOWN -> Triple(if (general) R.string.collide_general else R.string.collide_unknown, soft, Color(0xFFE2E5EA))
            }
        Text(
            str(label),
            style = PicoTheme.typography.titleMedium,
            color = tone,
            modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(chip).padding(horizontal = 14.dp, vertical = 4.dp),
            maxLines = 1,
        )
        val scroll = rememberScrollState()
        Column(modifier = Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val why =
                when (val result = outcome.result) {
                    is CollideResult.Reacts -> result.why.get(language)
                    is CollideResult.NoReaction -> collideWhy(result, outcome.compounds).get(language)
                    is CollideResult.NoExperiment -> result.why.get(language)
                    is CollideResult.ReactsByRule -> result.why.get(language)
                    CollideResult.NoCommonReaction -> str(if (general) R.string.collide_general_line else R.string.collide_unknown_line)
                }
            if (outcome.result is CollideResult.Reacts || outcome.result is CollideResult.NoReaction || outcome.result is CollideResult.ReactsByRule) Text(str(R.string.collide_why), style = PicoTheme.typography.titleMedium, color = soft)
            Text(why, style = PicoTheme.typography.bodyLargeMultiline, color = ink)
            (outcome.result as? CollideResult.ReactsByRule)?.let { Text(str(R.string.rx_source, it.source.get(language)), style = PicoTheme.typography.labelLarge, color = soft) }
            (outcome.result as? CollideResult.NoReaction)?.source?.let { Text(str(R.string.rx_source, it.get(language)), style = PicoTheme.typography.labelLarge, color = soft) }
            collideNote(outcome.a, outcome.b, outcome.result)?.let { note ->
                Text(note.text.get(language), style = PicoTheme.typography.bodyLargeMultiline, color = ink)
                Text(str(R.string.rx_source, note.source.get(language)), style = PicoTheme.typography.labelLarge, color = soft)
            }
            (outcome.result as? CollideResult.Reacts)?.reactions?.firstOrNull()?.let { reaction ->
                Column(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("${ChemicalFormula.sideText(reaction.reactants)} ${if (reaction.reversible) "⇌" else "⟶"} ${ChemicalFormula.sideText(reaction.products)}", style = PicoTheme.typography.titleMedium, color = ink)
                    reaction.condition?.let { Text(it.get(language), style = PicoTheme.typography.labelLarge, color = ElementColors.ConditionInk) }
                    Text(reaction.phenomenon.get(language), style = PicoTheme.typography.bodyLarge, color = soft)
                }
            }
            CompoundRows(outcome.a.symbol, outcome.b.symbol, outcome.compounds, language, onPicked = { picked.value = it }, onMolecule = onMolecule)
        }
        MoreBelow(scroll, soft)
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            (outcome.result as? CollideResult.Reacts)?.reactions?.firstOrNull()?.let { reaction ->
                Button(onClick = { onWatch(reaction.id) }, modifier = Modifier.focusProperties { canFocus = false }.weight(1f).height(64.dp)) {
                    Icon(painterResource(R.drawable.ic_player_play), contentDescription = null, modifier = Modifier.size(24.dp))
                    Text(str(R.string.collide_watch), maxLines = 1)
                }
            }
            Button(onClick = onClose, modifier = Modifier.focusProperties { canFocus = false }.weight(1f).height(64.dp)) {
                Text(str(R.string.collide_got_it), maxLines = 1)
            }
        }
    }
}

/**
 * Radius of each model's touch sphere, in scene units (1 = the model's fitting radius, 672 dp in the
 * 1600 dp Volume). Must stay under (MODEL_EDGE_X - 0.5) * 1600 dp + CardGap = 504 dp, i.e. < 0.75,
 * or the sphere covers the left of the side card and swallows its taps.
 */
const val TOUCH_RADIUS = 0.7f
