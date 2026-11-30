package com.example.elementspace.p7c3a91e4.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
val SideCardHeight = 920.dp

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

/**
 * The info card beside a Volume's model: close to the model, turned towards the viewer and
 * following the viewer to whichever side of the Volume they walk to.
 */
@Composable
fun SideCard(left: Boolean = false, content: @Composable () -> Unit) {
    // A Volume opened left of the table (v1.18.1) carries its card on its left, or the card would cover the table's edge.
    Augment(
        anchor = NormalizedPoint3D(if (left) 1f - MODEL_EDGE_X else MODEL_EDGE_X, 0.5f, 0.5f),
        alignment = if (left) AugmentContentAlignment.CenterRight else AugmentContentAlignment.CenterLeft,
        offset = DpOffset3D(if (left) -CardGap else CardGap, 0.dp, 0.dp),
        rotation3D = Rotation3D(if (left) -SIDE_CARD_TURN_DEGREES else SIDE_CARD_TURN_DEGREES, RotationAxis3D(0f, 1f, 0f), NormalizedPoint3D(if (left) 1f else 0f, 0.5f, 0.5f)),
        followViewpoints = ViewPoint.All,
    ) {
        // The path being followed, repeated here: the table window behind a Volume is dimmed by the system
        // and its guide bar cannot be seen or pressed (v1.18.1, QA q1-1).
        val session = InMemorySessionRepository.shared
        val hint by session.guideHint.collectAsStateWithLifecycle()
        val language by session.language.collectAsStateWithLifecycle()
        Column(modifier = Modifier.size(SideCardWidth, SideCardHeight)) {
            val tableOpen by session.tableOpen.collectAsStateWithLifecycle()
            hint?.let { AppLocale(language) { GuideStrip(it, language, tableOpen, session::sendGuideRequest) } }
            Box(modifier = Modifier.fillMaxWidth().weight(1f)) { content() }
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
 * Radius of each model's touch sphere, in scene units (1 = the model's fitting radius, 672 dp in the
 * 1600 dp Volume). Must stay under (MODEL_EDGE_X - 0.5) * 1600 dp + CardGap = 504 dp, i.e. < 0.75,
 * or the sphere covers the left of the side card and swallows its taps.
 */
const val TOUCH_RADIUS = 0.7f
