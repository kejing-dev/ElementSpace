package com.example.elementspace.p7c3a91e4.ui.table.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.elementspace.p7c3a91e4.R
import com.example.elementspace.p7c3a91e4.data.repository.BundledMoleculeRepository
import com.example.elementspace.p7c3a91e4.data.repository.Frontiers
import androidx.compose.foundation.layout.size
import androidx.compose.ui.res.painterResource
import com.pico.spatial.ui.design.Icon
import com.example.elementspace.p7c3a91e4.domain.model.AppLanguage
import com.example.elementspace.p7c3a91e4.domain.model.Element
import com.example.elementspace.p7c3a91e4.domain.model.FrontierTopic
import com.example.elementspace.p7c3a91e4.ui.table.PeriodicTableEvent
import com.example.elementspace.p7c3a91e4.ui.theme.str
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text

private val Ink = Color(0xFF1D2127)
private val Soft = Color(0xFF5B6370)

/** 前沿 (v1.21.0): the list of topics, or the one being read. Both sit on the light overlay card. */
@Composable
fun FrontierOverlay(topic: FrontierTopic?, elements: List<Element>, language: AppLanguage, onEvent: (PeriodicTableEvent) -> Unit) {
    val close = { onEvent(PeriodicTableEvent.FrontierVisible(false)) }
    Scrim(onDismiss = close) {
        if (topic == null) FrontierList(language, onEvent, close) else FrontierTopicCard(topic, elements, language, onEvent, close)
    }
}

@Composable
private fun FrontierList(language: AppLanguage, onEvent: (PeriodicTableEvent) -> Unit, close: () -> Unit) {
    Card(width = 1320.dp) {
        Text(str(R.string.frontier_title), style = PicoTheme.typography.headlineSmall, color = Ink)
        Text(str(R.string.frontier_line), style = PicoTheme.typography.bodyLarge, color = Soft)
        // gate:allow button-gap the scrolling list of one card: rows of two topic buttons
        Column(modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Frontiers.ALL.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    pair.forEach { topic ->
                        Button(onClick = { onEvent(PeriodicTableEvent.FrontierTopicSelected(topic.id)) }, modifier = NoFocus.weight(1f).height(64.dp)) {
                            // The part before the colon is the name of the topic; the card shows the whole title.
                            Text(topic.title.get(language).substringBefore("：").substringBefore(":"), maxLines = 1)
                        }
                    }
                    if (pair.size == 1) Box(modifier = Modifier.weight(1f))
                }
            }
        }
        Button(onClick = close, modifier = NoFocus.fillMaxWidth().height(64.dp)) {
            Text(str(R.string.close), maxLines = 1, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FrontierTopicCard(topic: FrontierTopic, elements: List<Element>, language: AppLanguage, onEvent: (PeriodicTableEvent) -> Unit, close: () -> Unit) {
    Card(width = 1320.dp) {
        Text(topic.title.get(language), style = PicoTheme.typography.headlineSmall, color = Ink)
        val scroll = rememberScrollState()
        // gate:allow button-gap the scrolling text of one topic; its buttons are the model and element chips below it and the two at the foot
        Column(modifier = Modifier.weight(1f, fill = false).verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(topic.tagline.get(language), style = PicoTheme.typography.titleMedium, color = Ink)
            topic.prize?.let {
                Text(
                    it.get(language),
                    style = PicoTheme.typography.labelLarge,
                    color = Color(0xFF7A5200),
                    modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Color(0xFFFCEFC7)).padding(horizontal = 12.dp, vertical = 4.dp),
                )
            }
            listOf(R.string.frontier_what to topic.what, R.string.frontier_why to topic.why, R.string.frontier_open to topic.open).forEach { (heading, text) ->
                Text(str(heading), style = PicoTheme.typography.titleMedium, color = Soft, modifier = Modifier.padding(top = 8.dp))
                Text(text.get(language), style = PicoTheme.typography.bodyLargeMultiline, color = Ink)
            }
            Text(str(R.string.frontier_papers), style = PicoTheme.typography.titleMedium, color = Soft, modifier = Modifier.padding(top = 8.dp))
            topic.papers.forEach { paper ->
                Text(
                    paper.line,
                    style = PicoTheme.typography.bodyLarge,
                    color = Ink,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White).padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
        }
        // QA q15-4: a topic with two papers showed half a line of the second one and nothing said there was more. The
        // line is there whenever the text scrolls at all (so the text does not jump at the end) and seen while more is below.
        if (scroll.maxValue in 1 until Int.MAX_VALUE) {
            Text(
                str(R.string.frontier_more_below),
                style = PicoTheme.typography.labelLarge,
                color = Soft,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().alpha(if (scroll.canScrollForward) 1f else 0f),
            )
        }
        // Outside the scrolling text (v1.78.0): the "see in 3D" buttons stay in view however long the topic is.
        Text(str(R.string.frontier_elements), style = PicoTheme.typography.titleMedium, color = Soft)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            topic.models.mapNotNull { BundledMoleculeRepository.shared.molecule(it) }.forEach { model ->
                Button(onClick = { onEvent(PeriodicTableEvent.FrontierModelOpened(model.id)) }, modifier = NoFocus.height(64.dp)) {
                    Icon(painterResource(R.drawable.ic_player_play), contentDescription = null, modifier = Modifier.size(24.dp))
                    Text(str(R.string.frontier_see_3d, model.name.get(language)), maxLines = 1)
                }
            }
            topic.forms.forEach { form ->
                Button(onClick = { onEvent(PeriodicTableEvent.FrontierFormOpened(form.atomicNumber, form.id)) }, modifier = NoFocus.height(64.dp)) {
                    Icon(painterResource(R.drawable.ic_player_play), contentDescription = null, modifier = Modifier.size(24.dp))
                    Text(str(R.string.frontier_see_3d, form.name.get(language)), maxLines = 1)
                }
            }
            topic.elements.mapNotNull { z -> elements.getOrNull(z - 1) }.forEach { element ->
                Button(onClick = { onEvent(PeriodicTableEvent.FrontierElementOpened(element.atomicNumber)) }, modifier = NoFocus.height(64.dp)) {
                    Text("${element.symbol} ${element.name(language)}", maxLines = 1)
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onClick = { onEvent(PeriodicTableEvent.FrontierTopicSelected(null)) }, modifier = NoFocus.weight(1f).height(64.dp)) {
                Text(str(R.string.frontier_back), maxLines = 1, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            }
            Button(onClick = close, modifier = NoFocus.weight(1f).height(64.dp)) {
                Text(str(R.string.close), maxLines = 1, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            }
        }
    }
}
