package com.example.elementspace.p7c3a91e4.ui.molecule.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.example.elementspace.p7c3a91e4.R
import com.example.elementspace.p7c3a91e4.domain.model.AppLanguage
import com.example.elementspace.p7c3a91e4.domain.model.CrystalField
import com.example.elementspace.p7c3a91e4.domain.model.FieldShape
import com.example.elementspace.p7c3a91e4.domain.usecase.SplitLevels
import com.example.elementspace.p7c3a91e4.ui.common.CardBody
import com.example.elementspace.p7c3a91e4.ui.common.CardSection
import com.example.elementspace.p7c3a91e4.ui.common.CardSource
import com.example.elementspace.p7c3a91e4.ui.theme.str
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text

private const val SUPERSCRIPTS = "⁰¹²³⁴⁵⁶⁷⁸⁹"

/**
 * Crystal field splitting of an octahedral complex (v1.105.0): the two eg orbitals over the three t2g orbitals, each a
 * box with its electrons as arrows, then "d⁶ · low spin · 0 unpaired" and what the textbook says about this complex.
 * Since v1.109.0 also the spectrochemical series with this complex's ligand underlined, and why complexes are coloured.
 * Since v1.112.0 also tetrahedral (t2 over e) and square planar complexes (four levels, drawn empty).
 */
@Composable
fun CrystalFieldSection(field: CrystalField, language: AppLanguage) {
    val levels = SplitLevels.levels(field)
    val labelWidth = if (field.shape == FieldShape.SQUARE_PLANAR) 150.dp else 64.dp
    CardSection(str(R.string.mol_field)) {
        val intro =
            when (field.shape) {
                FieldShape.OCTAHEDRAL -> R.string.mol_field_intro
                FieldShape.TETRAHEDRAL -> R.string.mol_field_intro_tet
                FieldShape.SQUARE_PLANAR -> R.string.mol_field_intro_square
            }
        CardBody(str(intro))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
            levels.forEachIndexed { i, level ->
                if (i == 1 && field.shape != FieldShape.SQUARE_PLANAR) {
                    val gap = if (field.shape == FieldShape.OCTAHEDRAL) "↕ Δoct" else "↕ Δtet"
                    Text(gap, style = PicoTheme.typography.bodyMedium, color = PicoTheme.colorScheme.labelSecondary, modifier = Modifier.padding(start = labelWidth + 24.dp))
                }
                OrbitalRow(level, labelWidth)
            }
        }
        Text(str(R.string.mol_field_scale), style = PicoTheme.typography.bodyMedium, color = PicoTheme.colorScheme.labelSecondary)
        val spin =
            when (field.lowSpin) {
                true -> str(R.string.mol_low_spin)
                false -> str(R.string.mol_high_spin)
                null -> null
            }
        val count = "d" + field.dElectrons.toString().map { SUPERSCRIPTS[it - '0'] }.joinToString("")
        val unpaired = SplitLevels.unpaired(field)?.let { str(R.string.mol_unpaired, it) }
        Text(listOfNotNull(count, spin, unpaired).joinToString(" · "), style = PicoTheme.typography.titleMedium, color = PicoTheme.colorScheme.labelPrimary)
        CardBody(field.note.get(language))
        Text(str(R.string.mol_series), style = PicoTheme.typography.bodyMedium, color = PicoTheme.colorScheme.labelSecondary)
        Text(
            buildAnnotatedString {
                CrystalField.SPECTROCHEMICAL.forEachIndexed { i, ligand ->
                    if (i > 0) append(" < ")
                    if (ligand == field.ligand) {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline)) { append(ligand) }
                    } else {
                        append(ligand)
                    }
                }
            },
            style = PicoTheme.typography.titleMedium, color = PicoTheme.colorScheme.labelPrimary,
        )
        CardBody(str(R.string.mol_series_note))
        CardSource(str(R.string.rx_source, field.source.get(language)))
        CardSource(str(R.string.rx_source, str(R.string.mol_series_en_source)))
    }
    // QA #29 (q29-1): this section speaks of Δoct and t2g → eg, so it belongs to octahedral cards only.
    if (field.shape == FieldShape.OCTAHEDRAL) {
        CardSection(str(R.string.mol_colour)) {
            CardBody(str(R.string.mol_colour_intro))
            field.colour?.let { CardBody(it.get(language)) }
            CardBody(str(R.string.mol_colour_example))
            CardSource(str(R.string.rx_source, field.source.get(language)))
        }
    }
}

@Composable
internal fun OrbitalRow(level: SplitLevels.Level, labelWidth: Dp, largeSub: Boolean = false) {
    // QA #29 (q29-3): the square planar labels carry x²−y² and z² in the subscript, so they are drawn larger.
    val wide = level.name == "d"
    // QA #32 (q32-2): one description for the whole row, box by box (see SplitLevels.describe).
    val words = listOf(str(R.string.mol_box_empty), str(R.string.mol_box_one), str(R.string.mol_box_two))
    // QA #33 (q33-1): "2 orbitals", not "orbitals: 2" after the level's own colon.
    val orbitals = if (level.boxes == 1) str(R.string.mol_box_count_one) else str(R.string.mol_box_count, level.boxes)
    val description = SplitLevels.describe(level, { words[it.coerceIn(0, 2)] }, { orbitals }, str(R.string.mol_box_separator), str(R.string.mol_box_colon))
    Row(
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.clearAndSetSemantics { contentDescription = description },
    ) {
        Text(
            buildAnnotatedString {
                append(level.name)
                // QA #32 (q32-1): molecular-orbital subscripts (1s, 2s, 2p) at 0.85 em too.
                withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = if (wide || largeSub) 0.85.em else 0.7.em)) { append(level.sub) }
            },
            style = if (wide) PicoTheme.typography.titleLarge else PicoTheme.typography.titleMedium,
            color = PicoTheme.colorScheme.labelPrimary, modifier = Modifier.width(labelWidth),
        )
        (level.electrons ?: List(level.boxes) { 0 }).forEach { n ->
            Box(Modifier.size(width = 80.dp, height = 56.dp).clip(RoundedCornerShape(12.dp)).background(PicoTheme.colorScheme.fillTertiary), contentAlignment = Alignment.Center) {
                Text(if (n == 0) "" else if (n == 1) "↑" else "↑↓", style = PicoTheme.typography.titleMedium, color = PicoTheme.colorScheme.labelPrimary)
            }
        }
    }
}
