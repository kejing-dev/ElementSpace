package com.example.elementspace.p7c3a91e4.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.example.elementspace.p7c3a91e4.R
import com.example.elementspace.p7c3a91e4.ui.navigation.DebugBus
import com.example.elementspace.p7c3a91e4.ui.theme.str
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text

/*
 * Shared reading rules for the three side cards (v1.3.0, headset: "右侧的文字很多太密了，也小"):
 * one kind of content per page, body text never below bodyLarge, section titles titleMedium,
 * 32 dp padding and 28 dp between sections.
 */

private val NoFocus = Modifier.focusProperties { canFocus = false }

/** Scrolling column of one card page. Scroll state is keyed by [key] so each page starts at the top. */
@Composable
fun CardPage(key: Any, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val scroll = androidx.compose.runtime.key(key) { rememberScrollState() }
    val jump = remember(key) { androidx.compose.runtime.mutableStateOf<Int?>(null) }
    DebugBus.Collect { command -> if (command.cmd == "cardscroll") jump.value = command.number ?: Int.MAX_VALUE }
    LaunchedEffect(jump.value) { jump.value?.let { scroll.scrollTo(it) } }
    // The sections of a page come in one per frame (QA round-6): a page laid out in one pass still held the
    // main thread 0.7–1.5 s on a slow device. Each CardSection takes a number when it is first composed and
    // shows once the count has reached it.
    val reveal = remember(key) { SectionReveal() }
    LaunchedEffect(key) {
        while (reveal.shown.intValue <= reveal.sections) {
            withFrameNanos { }
            reveal.shown.intValue++
        }
        // Every section that was there has had its turn: anything added later shows at once.
        reveal.shown.intValue = Int.MAX_VALUE
    }
    CompositionLocalProvider(LocalSectionReveal provides reveal) {
        Column(
            // 24 dp under the last line: on the shortest page (one sentence under the tabs) 32 + 32 dp of padding was 23 % of the card.
            modifier = modifier.fillMaxWidth().verticalScroll(scroll).padding(horizontal = 32.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
            content = content,
        )
    }
}

/**
 * Under a scrolling list that goes on below the fold: says so until the end is reached (v1.74.0, QA round 10:
 * the last row of a long 碰一碰 card showed as a few thin lines and nothing said there was more).
 * It keeps its line when the end is reached, so the list does not change height while it is scrolled.
 */
@Composable
fun MoreBelow(scroll: ScrollState, color: Color = PicoTheme.colorScheme.labelSecondary) {
    // maxValue is Int.MAX_VALUE until the list has been measured.
    if (scroll.maxValue == 0 || scroll.maxValue == Int.MAX_VALUE) return
    Text(
        str(R.string.scroll_more),
        style = PicoTheme.typography.bodyLarge,
        color = color,
        maxLines = 1,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().alpha(if (scroll.canScrollForward) 1f else 0f),
    )
}

/** How many sections of the page on show have been let through, and how many it has. */
private class SectionReveal {
    var sections = 0
    val shown = mutableIntStateOf(1)
}

private val LocalSectionReveal = compositionLocalOf<SectionReveal?> { null }

/**
 * A card with a fixed [header], a row of page tabs and the selected page below. The selected tab
 * is kept per [key] (element, reaction or molecule) and can be set from the debug bus (`tab <n>`).
 */
@Composable
fun PagedCard(
    key: Any,
    tabs: List<String>,
    modifier: Modifier = Modifier,
    header: @Composable ColumnScope.() -> Unit,
    page: @Composable ColumnScope.(Int) -> Unit,
) {
    var selected by rememberSaveable(key) { mutableIntStateOf(0) }
    DebugBus.Collect { command -> if (command.cmd == "tab") command.number?.let { selected = (it - 1).coerceIn(0, tabs.lastIndex) } }
    val current = selected.coerceIn(0, (tabs.size - 1).coerceAtLeast(0))
    // As tall as the header and the page on show, up to the card's limit (v1.74.0, QA q10-1).
    Column(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(start = 32.dp, end = 32.dp, top = 32.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            header()
            if (tabs.size > 1) CardTabs(tabs, current) { selected = it }
        }
        // The header in the first frame, the page in the next (v1.18.5): laying out a whole card in one pass
        // held the main thread for 0.7–1.0 s when a window opened.
        var body by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            withFrameNanos { }
            body = true
        }
        if (body) CardPage(key = key to current, modifier = Modifier.weight(1f, fill = false)) { page(current) }
    }
}

/**
 * The page tabs of a card. In one row while every label fits its share of it; otherwise in two rows (v1.99.0: the
 * atom card got a sixth tab, 前沿, and in English "Reactions 47" and "Molecules 116" lost their numbers: a label that
 * does not fit wraps, and the second line is not shown).
 */
@Composable
fun CardTabs(tabs: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Layout(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(PicoTheme.colorScheme.fillTertiary).padding(4.dp),
        content = {
            tabs.forEachIndexed { index, label ->
                val on = index == selected
                Box(
                    modifier =
                        Modifier.height(52.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(if (on) PicoTheme.colorScheme.fillPrimary.copy(alpha = 0.9f) else Color.Transparent)
                            .then(NoFocus)
                            .clickable { onSelect(index) }
                            .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label,
                        style = PicoTheme.typography.titleSmall,
                        // The selected pill is dark, so its label is white (v1.5.0 headset: dark text vanished on it).
                        color = if (on) Color.White else PicoTheme.colorScheme.labelSecondary,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        },
    ) { measurables, constraints ->
        val gap = 4.dp.roundToPx()
        val count = measurables.size
        val widest = measurables.maxOfOrNull { it.maxIntrinsicWidth(constraints.maxHeight) } ?: 0
        val perRow = if (count <= 1 || (constraints.maxWidth - gap * (count - 1)) / count >= widest) count.coerceAtLeast(1) else (count + 1) / 2
        val rows = measurables.chunked(perRow)
        val placed =
            rows.map { row ->
                val each = ((constraints.maxWidth - gap * (row.size - 1)) / row.size).coerceAtLeast(0)
                row.map { it.measure(Constraints.fixedWidth(each)) }
            }
        val tall = placed.sumOf { row -> row.maxOfOrNull { it.height } ?: 0 } + gap * (placed.size - 1).coerceAtLeast(0)
        layout(constraints.maxWidth, tall) {
            var y = 0
            placed.forEach { row ->
                var x = 0
                row.forEach { tab ->
                    tab.placeRelative(x, y)
                    x += tab.width + gap
                }
                y += (row.maxOfOrNull { it.height } ?: 0) + gap
            }
        }
    }
}

@Composable
fun CardSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    val reveal = LocalSectionReveal.current
    val turn = remember(reveal) { reveal?.let { it.sections++ } ?: 0 }
    if (reveal != null && turn >= reveal.shown.intValue) return
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = PicoTheme.typography.titleMedium, color = PicoTheme.colorScheme.labelSecondary)
        content()
    }
}

@Composable
fun CardBody(text: String, color: Color = PicoTheme.colorScheme.labelPrimary) {
    Text(text, style = PicoTheme.typography.bodyLargeMultiline, color = color)
}

@Composable
fun CardSource(text: String) {
    Text(text, style = PicoTheme.typography.bodyMedium, color = PicoTheme.colorScheme.labelTertiary)
}

@Composable
fun CardTag(text: String, color: Color = PicoTheme.colorScheme.labelSecondary, background: Color = PicoTheme.colorScheme.fillTertiary) {
    Text(
        text,
        style = PicoTheme.typography.labelLarge,
        color = color,
        maxLines = 1,
        modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(background).padding(horizontal = 12.dp, vertical = 6.dp),
    )
}
