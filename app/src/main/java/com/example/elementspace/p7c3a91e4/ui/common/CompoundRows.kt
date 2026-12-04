package com.example.elementspace.p7c3a91e4.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.elementspace.p7c3a91e4.R
import com.example.elementspace.p7c3a91e4.domain.model.AppLanguage
import com.example.elementspace.p7c3a91e4.domain.model.Compound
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
 * one line about it and its source; [看分子] when the molecule library has its 3D model. Drawn on the
 * light overlay card, so the colours are fixed.
 */
@Composable
fun CompoundRows(compounds: List<Compound>, language: AppLanguage, onMolecule: (String) -> Unit) {
    if (compounds.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(str(R.string.collide_compounds), style = PicoTheme.typography.titleMedium, color = Soft)
        Text(str(R.string.collide_compounds_note), style = PicoTheme.typography.bodyLarge, color = Soft)
        compounds.forEach { compound ->
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White).padding(start = 20.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // gate:allow button-gap formula, kind, note and source of one row; the only button is the trailing one
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            listOfNotNull(compound.formula?.let(ChemicalFormula::display), compound.name.get(language)).joinToString("  "),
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
                listOf(compound.moleculeId to R.string.collide_see_molecule, compound.crystalId to R.string.collide_see_crystal).forEach { (id, label) ->
                    if (id != null) {
                        Button(onClick = { onMolecule(id) }, modifier = Modifier.focusProperties { canFocus = false }.height(64.dp)) {
                            Icon(painterResource(R.drawable.ic_player_play), contentDescription = null, modifier = Modifier.size(24.dp))
                            Text(str(label), maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
