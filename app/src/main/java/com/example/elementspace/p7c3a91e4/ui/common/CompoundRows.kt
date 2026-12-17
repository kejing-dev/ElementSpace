package com.example.elementspace.p7c3a91e4.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.elementspace.p7c3a91e4.R
import com.example.elementspace.p7c3a91e4.data.repository.BundledElementRepository
import com.example.elementspace.p7c3a91e4.data.repository.Compounds
import com.example.elementspace.p7c3a91e4.ui.navigation.DebugBus
import com.example.elementspace.p7c3a91e4.domain.model.AppLanguage
import com.example.elementspace.p7c3a91e4.domain.model.Compound
import com.example.elementspace.p7c3a91e4.domain.model.CompoundKind
import com.example.elementspace.p7c3a91e4.domain.usecase.ChemicalFormula
import com.example.elementspace.p7c3a91e4.ui.theme.str
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text

private val Ink = Color(0xFF1D2127)
private val Soft = Color(0xFF5B6370)

/**
 * What the two picked elements make together (v1.19.0): one row per compound or alloy, with its kind,
 * one line about it and its source; [看分子] / [看晶胞] when the library has its 3D model, [看实物] when it has
 * a sample model instead (v1.70.0). Under them
 * (v1.23.0) the elements that can be added as a third, each opening the compounds of the three: acids,
 * bases, salts, everyday organic compounds. Drawn on the light overlay card, so the colours are fixed.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompoundRows(a: String, b: String, compounds: List<Compound>, language: AppLanguage, onPicked: (List<String>) -> Unit = {}, onMolecule: (String) -> Unit) {
    val thirds = remember(a, b) {
        val order = BundledElementRepository().elements().associate { it.symbol to it }
        Compounds.withThird(a, b).mapNotNull { (symbol, list) -> order[symbol]?.let { it to list } }.sortedBy { it.first.atomicNumber }
    }
    if (compounds.isEmpty() && thirds.isEmpty()) return
    var third by remember(a, b) { mutableStateOf<String?>(null) }
    // QA screenshots: "third O" picks the third element, "third none" clears it.
    DebugBus.Collect { command -> if (command.cmd == "third") third = command.arg?.takeIf { arg -> thirds.any { it.first.symbol == arg } } }
    // A fourth element (v1.105.0), offered once a third is picked: acid salts and hydrates. Picking another third clears it.
    var fourth by remember(a, b) { mutableStateOf<String?>(null) }
    val fourths = remember(a, b, third) {
        val order = BundledElementRepository().elements().associate { it.symbol to it }
        third?.let { c -> Compounds.withFourth(a, b, c).mapNotNull { (symbol, list) -> order[symbol]?.let { it to list } }.sortedBy { it.first.atomicNumber } }.orEmpty()
    }
    // QA screenshots: "fourth C" picks the fourth element (after "third …"), "fourth none" clears it.
    DebugBus.Collect { command -> if (command.cmd == "fourth") fourth = command.arg?.takeIf { it != "none" } }
    // QA #33 (q33-2): the card's title lists the third and fourth too.
    androidx.compose.runtime.LaunchedEffect(third, fourth) { onPicked(listOfNotNull(third, fourth)) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (compounds.isNotEmpty()) {
            Text(str(R.string.collide_compounds), style = PicoTheme.typography.titleMedium, color = Soft)
            Text(str(R.string.collide_compounds_note), style = PicoTheme.typography.bodyLarge, color = Soft)
            compounds.forEach { CompoundRow(it, language, onMolecule) }
        }
        if (thirds.isNotEmpty()) {
            Text(str(R.string.collide_third), style = PicoTheme.typography.titleMedium, color = Soft, modifier = Modifier.padding(top = 8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                thirds.forEach { (element, _) ->
                    // A plain Button: the design system's unchecked ToggleButton is nearly invisible on this light card.
                    Button(
                        onClick = {
                            third = if (third == element.symbol) null else element.symbol
                            fourth = null
                        },
                        modifier = Modifier.focusProperties { canFocus = false }.height(64.dp),
                    ) { Text((if (third == element.symbol) "✓ " else "+ ") + "${element.symbol} ${element.name(language)}", maxLines = 1) }
                }
            }
            thirds.firstOrNull { it.first.symbol == third }?.second?.forEach { CompoundRow(it, language, onMolecule) }
            if (fourths.isNotEmpty()) {
                Text(str(R.string.collide_fourth), style = PicoTheme.typography.titleMedium, color = Soft, modifier = Modifier.padding(top = 8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    fourths.forEach { (element, _) ->
                        Button(
                            onClick = { fourth = if (fourth == element.symbol) null else element.symbol },
                            modifier = Modifier.focusProperties { canFocus = false }.height(64.dp),
                        ) { Text((if (fourth == element.symbol) "✓ " else "+ ") + "${element.symbol} ${element.name(language)}", maxLines = 1) }
                    }
                }
                fourths.firstOrNull { it.first.symbol == fourth }?.second?.forEach { CompoundRow(it, language, onMolecule) }
            }
        }
    }
}

@Composable
private fun CompoundRow(compound: Compound, language: AppLanguage, onMolecule: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White).padding(start = 20.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // gate:allow button-gap formula, kind, note and source of one row; the buttons are the trailing ones
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    listOfNotNull((compound.shown ?: compound.formula)?.let(ChemicalFormula::display), compound.name.get(language)).joinToString("  "),
                    style = PicoTheme.typography.titleMedium,
                    color = Ink,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Text(
                    if (language == AppLanguage.ZH) compound.kind.zh else compound.kind.en,
                    style = PicoTheme.typography.labelLarge,
                    color = Soft,
                    maxLines = 1,
                    modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Color(0xFFE2E5EA)).padding(horizontal = 10.dp, vertical = 2.dp),
                )
            }
            Text(compound.note.get(language), style = PicoTheme.typography.bodyLarge, color = Ink)
            Text(str(R.string.rx_source, compound.source.get(language)), style = PicoTheme.typography.labelLarge, color = Soft)
        }
        // The molecule and, for a solid met as a crystal, its unit cell: both open in the molecule Volume.
        listOf(compound.moleculeId to (if (compound.kind == CompoundKind.ION || compound.kind == CompoundKind.COMPLEX) R.string.collide_see_ion else R.string.collide_see_molecule), compound.crystalId to R.string.collide_see_crystal).forEach { (id, label) ->
            if (id != null) {
                Button(onClick = { onMolecule(id) }, modifier = Modifier.focusProperties { canFocus = false }.height(64.dp)) {
                    Icon(painterResource(R.drawable.ic_player_play), contentDescription = null, modifier = Modifier.size(24.dp))
                    Text(str(label), maxLines = 1)
                }
            }
        }
        // No molecule or unit cell in the library: a model of the substance, or of the thing it is best known in (v1.70.0).
        compound.sample?.let { sample ->
            Button(onClick = { onMolecule(sample.viewId) }, modifier = Modifier.focusProperties { canFocus = false }.height(64.dp)) {
                Icon(painterResource(R.drawable.ic_player_play), contentDescription = null, modifier = Modifier.size(24.dp))
                Text(str(R.string.collide_see_sample), maxLines = 1)
            }
        }
    }
}
