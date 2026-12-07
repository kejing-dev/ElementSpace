package com.example.elementspace.p7c3a91e4.ui.molecule.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.elementspace.p7c3a91e4.R
import com.example.elementspace.p7c3a91e4.domain.model.AppLanguage
import com.example.elementspace.p7c3a91e4.domain.model.Compound
import com.example.elementspace.p7c3a91e4.domain.usecase.ChemicalFormula
import com.example.elementspace.p7c3a91e4.ui.common.CardBody
import com.example.elementspace.p7c3a91e4.ui.common.CardPage
import com.example.elementspace.p7c3a91e4.ui.common.CardSection
import com.example.elementspace.p7c3a91e4.ui.common.CardSource
import com.example.elementspace.p7c3a91e4.ui.common.CardTag
import com.example.elementspace.p7c3a91e4.ui.theme.str
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text

/** Card beside a sample model (v1.70.0): the compound, what the model shows, the line from 碰一碰 and its source. */
@Composable
fun SampleCard(compound: Compound, language: AppLanguage, modifier: Modifier = Modifier) {
    val sample = compound.sample ?: return
    CardPage(key = "sample_${sample.id}", modifier = modifier.fillMaxSize().padding(top = 32.dp)) {
        Text(compound.name.get(language), style = PicoTheme.typography.headlineMedium, color = PicoTheme.colorScheme.labelPrimary)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            (compound.shown ?: compound.formula)?.let {
                Text(ChemicalFormula.display(it), style = PicoTheme.typography.titleLarge, color = PicoTheme.colorScheme.labelSecondary, modifier = Modifier.weight(1f, fill = false))
            }
            CardTag(if (language == AppLanguage.ZH) compound.kind.zh else compound.kind.en)
        }
        CardSection(str(R.string.sample_what)) { CardBody(sample.caption.get(language)) }
        CardSection(str(R.string.sample_about)) { CardBody(compound.note.get(language)) }
        CardSource(str(R.string.rx_source, compound.source.get(language)))
    }
}
