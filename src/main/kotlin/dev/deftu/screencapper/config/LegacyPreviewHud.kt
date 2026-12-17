package dev.deftu.screencapper.config

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import dev.deftu.screencapper.Screencapper
import dev.deftu.screencapper.gui.PreviewPosition
import org.polyfrost.oneconfig.api.config.v1.ConfigManager
import java.io.File

internal data class LegacyPreviewHud(
    val shown: Boolean,
    val position: PreviewPosition,
    val width: Float,
    val duration: Float?,
    val hoverActions: Boolean?,
    val pauseOnHover: Boolean?,
    val flash: Boolean?,
    val countdown: Boolean?,
) {
    companion object {
        private const val FILE = "huds/screenshot_preview.json"
        private const val FALLBACK_WIDTH = 640f
        private const val FALLBACK_HEIGHT = 360f
        private const val ASPECT = 9f / 16f

        fun migrate() {
            if (ScreencapperConfig.previewMigrated) return
            val file = runCatching { ConfigManager.active().folder.resolve(FILE).toFile() }.getOrNull()
            if (file != null && file.isFile) {
                runCatching { parse(file.readText())?.let(::apply) }
                    .onFailure { Screencapper.LOGGER.error("Failed to move the screenshot preview HUD's settings", it) }
                retire(file)
            }
            ScreencapperConfig.previewMigrated = true
            ScreencapperConfig.save()
        }

        private fun apply(saved: LegacyPreviewHud) {
            ScreencapperConfig.previewEnabled = saved.shown
            ScreencapperConfig.previewPosition = saved.position
            ScreencapperConfig.previewWidth = saved.width.coerceIn(ScreencapperConfig.PREVIEW_MIN_WIDTH, ScreencapperConfig.PREVIEW_MAX_WIDTH)
            saved.duration?.let { ScreencapperConfig.previewDuration = it }
            saved.hoverActions?.let { ScreencapperConfig.previewHoverActions = it }
            saved.pauseOnHover?.let { ScreencapperConfig.previewPauseOnHover = it }
            saved.flash?.let { ScreencapperConfig.previewFlash = it }
            saved.countdown?.let { ScreencapperConfig.previewCountdown = it }
        }

        private fun retire(file: File) {
            if (!file.renameTo(File(file.parentFile, "${file.name}.migrated"))) {
                Screencapper.LOGGER.warn("Couldn't rename {} after moving its settings", file)
            }
        }

        fun parse(json: String): LegacyPreviewHud? {
            val root = runCatching { JsonParser.parseString(json) }.getOrNull()?.takeIf { it.isJsonObject }?.asJsonObject ?: return null

            val scale = root.float("customScale")?.takeIf { it > 0f } ?: 1f
            val width = (root.float("staticW") ?: return null) * scale
            val height = root.float("staticH")?.let { it * scale } ?: (width * ASPECT)
            val screenWidth = root.float("layoutRefW")?.takeIf { it > 0f } ?: FALLBACK_WIDTH
            val screenHeight = root.float("layoutRefH")?.takeIf { it > 0f } ?: FALLBACK_HEIGHT

            val section = root.enumName("section") ?: "TopLeft"
            val column = when {
                section.endsWith("Left") -> 0
                section.endsWith("Right") -> 2
                else -> 1
            }
            val row = when {
                section.startsWith("Top") -> 0
                section.startsWith("Bottom") -> 2
                else -> 1
            }

            val growth = root.enumName("growthAnchor") ?: "Auto"
            val fractionX = edgeFraction(root.enumName("snapEdgeX")) ?: anchorFractionX(growth) ?: column / 2f
            val fractionY = edgeFraction(root.enumName("snapEdgeY")) ?: anchorFractionY(growth) ?: row / 2f

            val left = sectionPosition(column, Math.round(root.float("relativeX") ?: 0f).toFloat(), screenWidth) - fractionX * width
            val top = sectionPosition(row, Math.round(root.float("relativeY") ?: 0f).toFloat(), screenHeight) - fractionY * height

            return LegacyPreviewHud(
                shown = root.bool("hidden") != true,
                position = PreviewPosition.nearest(left, top, width, height, screenWidth, screenHeight),
                width = width,
                duration = root.float("duration"),
                hoverActions = root.bool("hoverActions"),
                pauseOnHover = root.bool("pauseOnHover"),
                flash = root.bool("flash"),
                countdown = root.bool("countdown"),
            )
        }

        private fun sectionPosition(slot: Int, offset: Float, screen: Float): Float = when (slot) {
            0 -> offset
            1 -> screen / 2f + offset
            else -> screen - offset
        }

        private fun edgeFraction(edge: String?): Float? = when (edge) {
            "Start" -> 0f
            "Center" -> 0.5f
            "End" -> 1f
            else -> null
        }

        private fun anchorFractionX(anchor: String): Float? = when (anchor) {
            "TopLeft", "Left", "BottomLeft" -> 0f
            "Top", "Center", "Bottom" -> 0.5f
            "TopRight", "Right", "BottomRight" -> 1f
            else -> null
        }

        private fun anchorFractionY(anchor: String): Float? = when (anchor) {
            "TopLeft", "Top", "TopRight" -> 0f
            "Left", "Center", "Right" -> 0.5f
            "BottomLeft", "Bottom", "BottomRight" -> 1f
            else -> null
        }

        private fun JsonObject.primitive(key: String): JsonElement? = get(key)?.takeIf { it.isJsonPrimitive }

        private fun JsonObject.float(key: String): Float? = primitive(key)?.let { runCatching { it.asFloat }.getOrNull() }

        private fun JsonObject.bool(key: String): Boolean? = primitive(key)?.takeIf { it.asJsonPrimitive.isBoolean }?.asBoolean

        private fun JsonObject.enumName(key: String): String? {
            val value = get(key) ?: return null
            return when {
                value.isJsonPrimitive -> value.asString
                value.isJsonObject -> value.asJsonObject.primitive("value")?.asString
                else -> null
            }
        }
    }
}
