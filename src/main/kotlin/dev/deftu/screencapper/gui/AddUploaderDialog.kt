@file:OptIn(ExperimentalOneConfigUiApi::class, ExperimentalDesignUiApi::class)

package dev.deftu.screencapper.gui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.deftu.screencapper.upload.UploaderPresets
import dev.deftu.screencapper.upload.UploaderProfile
import org.polyfrost.design.ui.ExperimentalDesignUiApi
import org.polyfrost.design.ui.components.Badge
import org.polyfrost.design.ui.components.BadgeTone
import org.polyfrost.design.ui.components.Card
import org.polyfrost.design.ui.components.CardBorder
import org.polyfrost.design.ui.components.ControlStyle
import org.polyfrost.design.ui.components.DialogTitle
import org.polyfrost.design.ui.components.Icon
import org.polyfrost.design.ui.components.LabeledField
import org.polyfrost.design.ui.components.ModalDialog
import org.polyfrost.design.ui.components.SectionHeader
import org.polyfrost.design.ui.components.SurfaceKind
import org.polyfrost.design.ui.components.Text
import org.polyfrost.design.ui.components.TextButton
import org.polyfrost.design.ui.components.TextField
import org.polyfrost.design.ui.components.ToggleRow
import org.polyfrost.design.ui.components.themedSurface
import org.polyfrost.design.ui.theme.PolyTheme
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi

private enum class UploaderPreset(val label: String, val icon: String, val detail: String) {
    IMGUR("Imgur", "upload", "Anonymous links, up to 20 MB."),
    CATBOX("Catbox", "layers", "Anonymous links, up to 200 MB."),
    DISCORD("Discord webhook", "bell", "Post screenshots to a channel."),
    IMMICH("Immich", "cloud", "Your own photo server."),
    SXCU("Import ShareX file", "folder", "Use a .sxcu uploader."),
    CUSTOM("Custom", "spanner", "Any host that takes a file upload."),
}

@Composable
internal fun AddUploaderDialog(
    defaultId: String,
    onUseBuiltIn: (String) -> Unit,
    onImport: () -> Unit,
    onAdd: (profile: UploaderProfile, edit: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val theme = PolyTheme.current
    var step by remember { mutableStateOf<UploaderPreset?>(null) }
    var integration by remember { mutableStateOf<IntegrationDialog?>(null) }
    var first by remember { mutableStateOf("") }
    var second by remember { mutableStateOf("") }
    var ownerLink by remember { mutableStateOf(false) }

    val problem = when (step) {
        UploaderPreset.DISCORD -> if (first.isBlank()) "" else UploaderPresets.discordProblem(first)

        UploaderPreset.IMMICH -> when {
            first.isBlank() -> ""
            else -> UploaderPresets.immichProblem(first) ?: if (second.isBlank()) "Enter an API key." else null
        }

        UploaderPreset.CUSTOM -> if (second.isBlank()) "" else null

        else -> null
    }

    fun pick(preset: UploaderPreset) {
        when (preset) {
            UploaderPreset.IMGUR -> onUseBuiltIn(UploaderProfile.IMGUR_ID)

            UploaderPreset.CATBOX -> onUseBuiltIn(UploaderProfile.CATBOX_ID)

            UploaderPreset.SXCU -> onImport()

            else -> {
                first = ""
                second = ""
                ownerLink = false
                step = preset
            }
        }
    }

    fun confirm() {
        if (problem != null) return
        when (step) {
            UploaderPreset.DISCORD -> onAdd(UploaderPresets.discord(first), false)
            UploaderPreset.IMMICH -> onAdd(UploaderPresets.immich(first, second, ownerLink), false)
            UploaderPreset.CUSTOM -> onAdd(UploaderProfile(name = first.ifBlank { "Custom uploader" }, url = second.trim()), true)
            else -> {}
        }
    }

    integration?.let { chosen ->
        chosen.content(null, { onAdd(it, false) }, { integration = null })
        return
    }

    ModalDialog(
        onDismiss,
        width = if (step == null) 880.dp else 460.dp,
        title = { DialogTitle(step?.label ?: "Add an uploader") },
        buttons = {
            if (step == null) {
                TextButton("Cancel", onDismiss)
            } else {
                TextButton("Back", { step = null })
                TextButton(if (step == UploaderPreset.CUSTOM) "Add and edit" else "Add", "plus", { confirm() }, style = ControlStyle.Primary, enabled = problem == null)
            }
        },
    ) {
        when (step) {
            null -> {
                val tiles: (List<UploaderPreset>) -> List<PickerTile> = { presets ->
                    presets.map { preset ->
                        val isDefault = presetId(preset) == defaultId
                        PickerTile(preset.label, preset.icon, preset.detail, isDefault = isDefault, builtIn = presetId(preset) != null) { pick(preset) }
                    }
                }
                PickerSection("Built in", tiles(listOf(UploaderPreset.IMGUR, UploaderPreset.CATBOX)))
                PickerSection(
                    "Services",
                    tiles(listOf(UploaderPreset.DISCORD, UploaderPreset.IMMICH)) +
                        IntegrationDialogs.all.map { entry -> PickerTile(entry.label, entry.icon, entry.detail) { integration = entry } },
                )
                PickerSection("Advanced", tiles(listOf(UploaderPreset.SXCU, UploaderPreset.CUSTOM)))
            }

            UploaderPreset.DISCORD -> {
                Hint("Copy the link from the channel's Integrations > Webhooks settings. Anyone with it can post there, so keep it private.")
                SecretTextField(first, { first = it }, Modifier.fillMaxWidth(), placeholder = "https://discord.com/api/webhooks/...", label = "Webhook link", secretRanges = urlSecretRanges)
                Hint("Once it's added, use Edit to set the message text and embed.")
            }

            UploaderPreset.IMMICH -> {
                Hint("In Immich, open Account Settings > API Keys and make a key with asset.upload and asset.delete.")
                TextField(first, { first = it }, Modifier.fillMaxWidth(), placeholder = "https://photos.example.com", label = "Server address")
                SecretTextField(second, { second = it }, Modifier.fillMaxWidth(), placeholder = "API key", label = "API key")
                ToggleRow("Copy a link to the photo", ownerLink, { ownerLink = it }, Modifier.fillMaxWidth(), description = "Only you can open it, while signed in to Immich.")
            }

            UploaderPreset.CUSTOM -> {
                LabeledField("Name", Modifier.fillMaxWidth()) {
                    TextField(first, { first = it }, Modifier.fillMaxWidth(), placeholder = "Custom uploader", label = "Name")
                }
                LabeledField("Upload URL", Modifier.fillMaxWidth()) {
                    SecretTextField(second, { second = it }, Modifier.fillMaxWidth(), placeholder = "https://example.com/upload", label = "Upload URL", secretRanges = urlSecretRanges)
                }
                Hint("Headers, form fields, the link and deletion are under Advanced in the next step.")
            }

            else -> {}
        }
        if (!problem.isNullOrEmpty()) Text(problem, Modifier, theme.error, PolyTheme.typography.small)
    }
}

private fun presetId(preset: UploaderPreset): String? = when (preset) {
    UploaderPreset.IMGUR -> UploaderProfile.IMGUR_ID
    UploaderPreset.CATBOX -> UploaderProfile.CATBOX_ID
    else -> null
}

private class PickerTile(
    val label: String,
    val icon: String,
    val detail: String,
    val isDefault: Boolean = false,
    val builtIn: Boolean = false,
    val onClick: () -> Unit,
)

private const val PICKER_COLUMNS = 3

@Composable
private fun PickerSection(title: String, tiles: List<PickerTile>) {
    val spacing = PolyTheme.current.spacing
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.s)) {
        SectionHeader(title)
        for (row in tiles.chunked(PICKER_COLUMNS)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
                for (tile in row) PickerCard(tile, Modifier.weight(1f))
                repeat(PICKER_COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun PickerCard(tile: PickerTile, modifier: Modifier = Modifier) {
    val theme = PolyTheme.current
    val spacing = theme.spacing
    Card(
        modifier.height(PICKER_TILE_HEIGHT),
        onClick = tile.onClick,
        label = tile.label,
        enabled = !tile.isDefault,
        hoverGlow = false,
        border = CardBorder.Solid,
        contentPadding = PaddingValues(horizontal = spacing.m, vertical = spacing.s),
    ) {
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.m)) {
            Box(
                Modifier
                    .size(32.dp)
                    .themedSurface(SurfaceKind.Field, shape = theme.shapes.small, glass = false),
                contentAlignment = Alignment.Center,
            ) {
                Icon(tile.icon, null, Modifier.size(16.dp), theme.textColor)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
                    Text(tile.label, Modifier.weight(1f, fill = false), theme.textColor, PolyTheme.typography.label, 1, TextOverflow.Ellipsis)
                    when {
                        tile.isDefault -> Badge("Default", tone = BadgeTone.Accent)
                        tile.builtIn -> Text("Make default", Modifier, theme.textColorSecondary, PolyTheme.typography.caption, 1)
                    }
                }
                Text(tile.detail, Modifier, theme.textColorSecondary, PolyTheme.typography.small, 2, TextOverflow.Ellipsis)
            }
        }
    }
}

private val PICKER_TILE_HEIGHT = 64.dp
