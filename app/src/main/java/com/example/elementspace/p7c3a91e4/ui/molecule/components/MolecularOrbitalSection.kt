package com.example.elementspace.p7c3a91e4.ui.molecule.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.elementspace.p7c3a91e4.R
import com.example.elementspace.p7c3a91e4.domain.model.AppLanguage
import com.example.elementspace.p7c3a91e4.domain.usecase.MolecularOrbitals
import com.example.elementspace.p7c3a91e4.domain.usecase.SplitLevels
import com.example.elementspace.p7c3a91e4.ui.common.CardBody
import com.example.elementspace.p7c3a91e4.ui.common.CardSection
import com.example.elementspace.p7c3a91e4.ui.common.CardSource
import com.example.elementspace.p7c3a91e4.ui.theme.str
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text

/**
 * Molecular orbital diagram of H₂, N₂, O₂ or F₂ (v1.115.0): the levels highest first, each a row of boxes with its
 * electrons as arrows, drawn like the crystal field levels; then bond order, unpaired electrons and para- or diamagnetic.
 */
@Composable
fun MolecularOrbitalSection(d: MolecularOrbitals.Diagram, language: AppLanguage) {
    val filled = MolecularOrbitals.fill(d)
    CardSection(str(R.string.mol_mo)) {
        CardBody(str(R.string.mol_mo_intro))
        if (d.valenceOnly) Text(str(R.string.mol_mo_valence), style = PicoTheme.typography.bodyMedium, color = PicoTheme.colorScheme.labelSecondary)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
            d.levels.indices.reversed().forEach { i ->
                val o = d.levels[i]
                OrbitalRow(SplitLevels.Level(if (o.antibonding) o.name + "*" else o.name, o.sub, o.boxes, filled[i]), 64.dp, largeSub = true)
            }
        }
        Text(str(R.string.mol_field_scale), style = PicoTheme.typography.bodyMedium, color = PicoTheme.colorScheme.labelSecondary)
        val order = MolecularOrbitals.bondOrder(d).let { if (it % 1f == 0f) it.toInt().toString() else it.toString() }
        val unpaired = MolecularOrbitals.unpaired(d)
        val magnetic = str(if (unpaired > 0) R.string.mol_paramagnetic else R.string.mol_diamagnetic)
        Text(
            listOf(str(R.string.mol_bond_order, order), str(R.string.mol_unpaired, unpaired), magnetic).joinToString(" · "),
            style = PicoTheme.typography.titleMedium, color = PicoTheme.colorScheme.labelPrimary,
        )
        CardBody(d.note.get(language))
        CardSource(str(R.string.rx_source, str(R.string.mol_mo_source)))
    }
}
