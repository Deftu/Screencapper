@file:OptIn(ExperimentalOneConfigUiApi::class, ExperimentalDesignUiApi::class)

package dev.deftu.screencapper.gui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.polyfrost.design.ui.ExperimentalDesignUiApi
import org.polyfrost.design.ui.components.Chip
import org.polyfrost.design.ui.theme.PolyTheme
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import kotlin.reflect.KMutableProperty0

@Composable
internal fun ActionsRow(actions: List<Pair<String, KMutableProperty0<Boolean>>>) {
    val spacing = PolyTheme.current.spacing
    FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.s), verticalArrangement = Arrangement.spacedBy(spacing.s)) {
        for ((label, property) in actions) {
            var shown by remember(property) { mutableStateOf(property.get()) }
            Chip(label, shown, {
                shown = !shown
                property.set(shown)
            }, icon = if (shown) "tick" else null)
        }
    }
}
