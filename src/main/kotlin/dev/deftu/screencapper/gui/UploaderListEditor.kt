@file:OptIn(ExperimentalOneConfigUiApi::class, ExperimentalDesignUiApi::class)

package dev.deftu.screencapper.gui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.deftu.screencapper.Screencapper
import dev.deftu.screencapper.ScreenshotActions
import dev.deftu.screencapper.config.ScreencapperConfig
import dev.deftu.screencapper.upload.SxcuImporter
import dev.deftu.screencapper.upload.UploaderPresets
import dev.deftu.screencapper.upload.UploaderProfile
import dev.deftu.screencapper.upload.UploaderSecrets
import kotlinx.coroutines.delay
import org.polyfrost.design.ui.ExperimentalDesignUiApi
import org.polyfrost.design.ui.components.Badge
import org.polyfrost.design.ui.components.BadgeTone
import org.polyfrost.design.ui.components.ConfirmDialog
import org.polyfrost.design.ui.components.ControlDefaults
import org.polyfrost.design.ui.components.ControlSize
import org.polyfrost.design.ui.components.Divider
import org.polyfrost.design.ui.components.Icon
import org.polyfrost.design.ui.components.IconButton
import org.polyfrost.design.ui.components.MenuAction
import org.polyfrost.design.ui.components.MenuEntry
import org.polyfrost.design.ui.components.MenuSeparator
import org.polyfrost.design.ui.components.MoreButton
import org.polyfrost.design.ui.components.SurfaceKind
import org.polyfrost.design.ui.components.Text
import org.polyfrost.design.ui.components.TextButton
import org.polyfrost.design.ui.components.contextMenu
import org.polyfrost.design.ui.components.control
import org.polyfrost.design.ui.components.themedSurface
import org.polyfrost.design.ui.theme.PolyTheme
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.api.TinyFdApi
import org.polyfrost.oneconfig.utils.v1.Multithreading

@Composable
fun UploaderListEditor(prop: Property<*>, modifier: Modifier = Modifier) {
    var profiles by remember(prop) { mutableStateOf(ScreencapperConfig.profiles) }
    var defaultId by remember(prop) { mutableStateOf(ScreencapperConfig.defaultProfile.id) }
    var adding by remember(prop) { mutableStateOf(false) }
    var editing by remember(prop) { mutableStateOf<String?>(null) }
    var deleting by remember(prop) { mutableStateOf<UploaderProfile?>(null) }
    LaunchedEffect(prop) {
        while (true) {
            delay(1000)
            val stored = ScreencapperConfig.profiles
            if (stored != profiles) profiles = stored
            val storedDefault = ScreencapperConfig.defaultProfile.id
            if (storedDefault != defaultId) defaultId = storedDefault
        }
    }

    fun commit(next: List<UploaderProfile>) {
        profiles = next
        // This editor is only ever added to an option that holds a string
        @Suppress("UNCHECKED_CAST")
        (prop as Property<String>).set(ScreencapperConfig.encodeProfiles(next))
    }

    fun makeDefault(id: String) {
        defaultId = id
        ScreencapperConfig.defaultUploader = id
    }

    fun add(profile: UploaderProfile) {
        commit(profiles + profile)
    }

    fun delete(profile: UploaderProfile) {
        commit(profiles.filterNot { it.id == profile.id })
        if (defaultId == profile.id) makeDefault(UploaderProfile.IMGUR_ID)
    }

    val shape = PolyTheme.current.shapes.medium
    Column(
        modifier
            .fillMaxWidth()
            .themedSurface(SurfaceKind.Field, shape = shape)
            .clip(shape),
    ) {
        profiles.forEachIndexed { index, profile ->
            key(profile.id) {
                if (index > 0) RowDivider()
                UploaderRow(
                    profile = profile,
                    isDefault = profile.id == defaultId,
                    onDefault = { makeDefault(profile.id) },
                    onEdit = { editing = profile.id },
                    onDuplicate = { add(UploaderEdits.duplicate(profile)) },
                    onDelete = { deleting = profile },
                )
            }
        }
        RowDivider()
        AddUploaderRow { adding = true }
    }

    if (adding) {
        AddUploaderDialog(
            defaultId = defaultId,
            onUseBuiltIn = { id ->
                adding = false
                makeDefault(id)
            },
            onImport = {
                adding = false
                importSxcu(::add)
            },
            onAdd = { profile, edit ->
                adding = false
                add(profile)
                if (edit) editing = profile.id
            },
            onDismiss = { adding = false },
        )
    }

    editing?.let { id -> profiles.firstOrNull { it.id == id } }?.let { profile ->
        UploaderEditDialog(
            profile,
            onSave = { updated ->
                editing = null
                commit(profiles.map { if (it.id == updated.id) UploaderPresets.refreshed(updated) else it })
            },
            onDismiss = { editing = null },
        )
    }

    deleting?.let { profile ->
        ConfirmDialog(
            "Delete ${profile.name.ifBlank { "this uploader" }}?",
            "Its settings and saved keys are removed from Screencapper.",
            "Delete",
            {
                deleting = null
                delete(profile)
            },
            { deleting = null },
            danger = true,
            icon = "trash",
        )
    }
}

private fun importSxcu(add: (UploaderProfile) -> Unit) {
    Multithreading.submit {
        val path = runCatching {
            TinyFdApi.getInstance().openFileSelector("Import a ShareX uploader", null, arrayOf("*.sxcu"), "ShareX custom uploader (*.sxcu)")
        }.getOrNull() ?: return@submit
        runCatching { SxcuImporter.read(path.toFile()) }
            .onSuccess { profile ->
                Snapshot.withMutableSnapshot { add(profile) }
                ScreenshotActions.notifySuccess("Uploader imported", "Added ${profile.name}.")
            }
            .onFailure {
                Screencapper.LOGGER.error("Failed to import {}", path, it)
                ScreenshotActions.notifyError("Import failed", it.message ?: "That file couldn't be read.")
            }
    }
}

@Composable
private fun RowDivider() {
    Divider(Modifier.padding(horizontal = PolyTheme.current.spacing.m))
}

@Composable
private fun UploaderRow(
    profile: UploaderProfile,
    isDefault: Boolean,
    onDefault: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
) {
    val theme = PolyTheme.current
    val spacing = theme.spacing
    val name = profile.name.ifBlank { "Unnamed uploader" }
    val menu: List<MenuEntry> = listOfNotNull(
        MenuAction("Make default", onDefault, icon = "star", enabled = !isDefault),
        MenuAction("Edit", onEdit, icon = "text-input"),
        if (profile.isBuiltIn) null else MenuAction("Duplicate", onDuplicate, icon = "copy"),
        if (profile.isBuiltIn) null else MenuSeparator,
        if (profile.isBuiltIn) null else MenuAction("Delete", onDelete, icon = "trash", danger = true),
    )
    Row(
        Modifier
            .fillMaxWidth()
            .contextMenu { menu }
            .control(name, onEdit, focusRing = false)
            .padding(horizontal = spacing.m, vertical = spacing.s),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.m),
    ) {
        IconButton(
            if (isDefault) "star-filled" else "star",
            if (isDefault) "Default uploader" else "Make default",
            onDefault,
            size = ControlSize.Compact,
            tint = if (isDefault) theme.favoriteColor else Color.Unspecified,
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
            Text(name, Modifier, theme.textColor, PolyTheme.typography.label, 1, TextOverflow.Ellipsis)
            Text("${UploaderDisplay.kind(profile)} · ${UploaderDisplay.host(profile)}", Modifier, theme.textColorSecondary, PolyTheme.typography.small, 1, TextOverflow.Ellipsis)
        }
        if (UploaderSecrets.lockedFields(profile).isNotEmpty()) Badge("Re-enter secrets", tone = BadgeTone.Warning, icon = "alert-circle")
        TextButton("Edit", onEdit, size = ControlSize.Compact)
        MoreButton(menu, contentDescription = "More for $name")
    }
}

@Composable
private fun AddUploaderRow(onClick: () -> Unit) {
    val theme = PolyTheme.current
    val spacing = theme.spacing
    Row(
        Modifier
            .fillMaxWidth()
            .control("Add uploader", onClick, focusRing = false)
            .padding(horizontal = spacing.m, vertical = spacing.s),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.m),
    ) {
        Box(Modifier.size(ControlDefaults.metrics(ControlSize.Compact).height), contentAlignment = Alignment.Center) {
            Icon("plus", null, Modifier.size(16.dp), theme.accentTextColor)
        }
        Text("Add uploader", Modifier.weight(1f), theme.accentTextColor, PolyTheme.typography.label, 1)
    }
}
