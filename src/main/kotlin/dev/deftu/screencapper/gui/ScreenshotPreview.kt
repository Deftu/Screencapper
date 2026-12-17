@file:OptIn(ExperimentalOneConfigUiApi::class)

package dev.deftu.screencapper.gui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import dev.deftu.screencapper.ScreenshotActions
import dev.deftu.screencapper.config.ScreencapperConfig
import dev.deftu.screencapper.gui.wheel.WheelGraphics
import dev.deftu.screencapper.screenshot.Screenshot
import dev.deftu.screencapper.screenshot.capture.HighResCapture
import org.polyfrost.compose.backend.asComposeImageBitmap
import org.polyfrost.compose.minecraft.hud.HudLayer
import org.polyfrost.compose.minecraft.platform.McWindow
import org.polyfrost.compose.render.PolyBitmap
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.OneConfigPrefs
import org.polyfrost.oneconfig.api.ui.v1.components.ControlSize
import org.polyfrost.oneconfig.api.ui.v1.components.IconButton
import org.polyfrost.oneconfig.api.ui.v1.components.IconButtonStyle
import org.polyfrost.oneconfig.api.ui.v1.components.MediaTile
import org.polyfrost.oneconfig.api.ui.v1.platform.OneConfigComposeOptions
import org.polyfrost.oneconfig.api.ui.v1.theme.OneConfigTheme
import org.polyfrost.oneconfig.utils.v1.Multithreading
import java.awt.image.BufferedImage
import java.io.File
import kotlin.math.pow

private const val ENTER_MS = 320f
private const val FLASH_MS = 260f
private const val EXIT_MS = 300f
private const val FEEDBACK_MS = 1200L
private const val MAX_BITMAP_WIDTH = 960

private enum class PreviewAction(val label: String, val doneLabel: String, val icon: String) {
    COPY("Copy", "Copied", "copy"),
    UPLOAD("Upload", "Link copied", "upload"),
    DELETE("Delete", "Deleted", "trash"),
    VIEW("View", "View", "external-link"),
}

private class ActivePreview(val screenshot: Screenshot, val bitmap: ImageBitmap, val shownAt: Long) {
    @Volatile var pausedFor = 0L
    @Volatile var pausedSince = -1L
    @Volatile var dismissedAt = -1L
    @Volatile var feedback: PreviewAction? = null
    @Volatile var feedbackAt = 0L

    fun visibleMs(now: Long): Long {
        val paused = pausedFor + if (pausedSince >= 0) now - pausedSince else 0L
        return now - shownAt - paused
    }

    fun exitStart(now: Long, durationMs: Long): Long =
        if (dismissedAt >= 0) dismissedAt else shownAt + durationMs + (now - shownAt - visibleMs(now))

    fun pause(paused: Boolean, now: Long) {
        if (paused && pausedSince < 0) {
            pausedSince = now
        } else if (!paused && pausedSince >= 0) {
            pausedFor += now - pausedSince
            pausedSince = -1
        }
    }

    fun showsFeedback(action: PreviewAction, now: Long): Boolean = feedback == action && now - feedbackAt < FEEDBACK_MS
}

internal object ScreenshotPreview {
    @Volatile
    private var active: ActivePreview? = null

    private var shown by mutableStateOf<ActivePreview?>(null)

    private val order = PreviewOrder()

    private val host = HudLayer("screencapper:screenshot_preview", OneConfigComposeOptions) { Content() }

    private val actions = listOf(PreviewAction.COPY, PreviewAction.UPLOAD, PreviewAction.DELETE)

    private val durationMs: Long get() = (ScreencapperConfig.previewDuration * 1000f).toLong()

    @JvmStatic
    fun render(graphics: WheelGraphics?) {
        val preview = active
        if (preview == null || !ScreencapperConfig.previewEnabled || expired(preview)) {
            if (preview != null) synchronized(order) { if (active === preview) active = null }
            if (shown != null) shown = null
            return
        }
        if (HighResCapture.isCapturing) return
        if (shown !== preview) shown = preview
        //? if >=1.21 {
        if (graphics != null) host.draw(graphics)
        //?} else {
        /*host.draw()
        *///?}
    }

    private fun expired(preview: ActivePreview): Boolean {
        val now = System.currentTimeMillis()
        return now - preview.exitStart(now, durationMs) > EXIT_MS
    }

    fun showCaptured(file: File, argb: IntArray, width: Int, height: Int) {
        if (!ScreencapperConfig.previewEnabled) return
        val screenshot = Screenshot(file)
        val ticket = order.claim(screenshot.id, System.currentTimeMillis(), fromPixels = true) ?: return
        val image = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        image.raster.setDataElements(0, 0, width, height, argb)
        val bitmap = toBitmap(image)
        order.commit(ticket) { active = ActivePreview(screenshot, bitmap, System.currentTimeMillis()) }
    }

    fun show(screenshot: Screenshot) {
        if (!ScreencapperConfig.previewEnabled) return
        val ticket = order.claim(screenshot.id, screenshot.modified, fromPixels = false) ?: return
        Multithreading.submit {
            var image: BufferedImage? = null
            for (attempt in 0 until 5) {
                image = runCatching { screenshot.readImage() }.getOrNull()
                if (image != null || !order.isCurrent(ticket)) break
                Thread.sleep(100)
            }
            val bitmap = toBitmap(image ?: return@submit)
            order.commit(ticket) { active = ActivePreview(screenshot, bitmap, System.currentTimeMillis()) }
        }
    }

    fun dismiss(screenshot: Screenshot) {
        order.forget(screenshot.id)
        val preview = active ?: return
        if (preview.screenshot.id == screenshot.id && preview.dismissedAt < 0) preview.dismissedAt = System.currentTimeMillis()
    }

    private fun toBitmap(image: BufferedImage): ImageBitmap =
        PolyBitmap.fromAwt(Thumbnails.downscale(image, MAX_BITMAP_WIDTH)).asComposeImageBitmap()

    private fun run(preview: ActivePreview, action: PreviewAction) {
        if (preview !== active || preview.dismissedAt >= 0) return
        val screenshot = preview.screenshot
        fun done() {
            preview.feedback = action
            preview.feedbackAt = System.currentTimeMillis()
        }
        when (action) {
            PreviewAction.COPY -> ScreenshotActions.copy(screenshot) { if (it) done() }
            PreviewAction.UPLOAD -> ScreenshotActions.upload(screenshot) { if (it != null) done() }
            PreviewAction.VIEW -> {
                ScreenshotActions.openManager(screenshot)
                preview.dismissedAt = System.currentTimeMillis()
            }
            PreviewAction.DELETE -> if (ScreenshotActions.delete(screenshot)) preview.dismissedAt = System.currentTimeMillis()
        }
    }

    @Composable
    private fun Content() {
        val preview = shown ?: return
        key(preview) { Preview(preview) }
    }

    @Composable
    private fun Preview(preview: ActivePreview) {
        var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
        LaunchedEffect(Unit) {
            while (true) withFrameMillis { now = System.currentTimeMillis() }
        }

        val sinceShown = (now - preview.shownAt).toFloat()
        val sinceExit = (now - preview.exitStart(now, durationMs)).toFloat()

        val source = remember { MutableInteractionSource() }
        val hovered by source.collectIsHoveredAsState()
        val paused = hovered && ScreencapperConfig.previewPauseOnHover && sinceExit <= 0f
        LaunchedEffect(paused) { preview.pause(paused, System.currentTimeMillis()) }

        val position = ScreencapperConfig.previewPosition
        val motion = !OneConfigPrefs.reducedMotion
        val enter = easeOut((sinceShown / ENTER_MS).coerceIn(0f, 1f))
        val exit = if (sinceExit > 0f) easeIn((sinceExit / EXIT_MS).coerceIn(0f, 1f)) else 0f
        val aspect = preview.bitmap.width.toFloat() / preview.bitmap.height.coerceAtLeast(1)
        val name = preview.screenshot.file.nameWithoutExtension

        BoxWithConstraints(Modifier.fillMaxSize()) {
            val guiPixel = maxWidth / McWindow.guiWidth().coerceAtLeast(1)
            val margin = guiPixel * PreviewPosition.EDGE_MARGIN
            val width = (guiPixel * ScreencapperConfig.previewWidth)
                .coerceAtMost(maxWidth - margin * 2)
                .coerceAtMost((maxHeight - margin * 2) * aspect)
            val (slideX, slideY) = position.slideFrom
            val frame = Modifier
                .align(BiasAlignment(position.column - 1f, position.row - 1f))
                .padding(margin)
                .width(width)
                .graphicsLayer {
                    if (motion) {
                        val travel = maxOf(1f - enter, exit)
                        translationX = slideX * (size.width + margin.toPx()) * travel
                        translationY = slideY * (size.height + margin.toPx()) * travel
                        if (!position.touchesEdge) alpha = enter * (1f - exit)
                    } else {
                        alpha = enter * (1f - exit)
                    }
                }

            if (ScreencapperConfig.previewHoverActions) {
                MediaTile(
                    onClick = { run(preview, PreviewAction.VIEW) },
                    label = "Open $name in Screenshots",
                    modifier = frame,
                    title = name,
                    subtitle = "Click to view",
                    aspectRatio = aspect,
                    interactionSource = source,
                    actions = {
                        for (action in actions) {
                            val done = preview.showsFeedback(action, now)
                            IconButton(
                                if (done) "tick" else action.icon,
                                if (done) action.doneLabel else action.label,
                                { run(preview, action) },
                                style = IconButtonStyle.Overlay,
                                size = ControlSize.Compact,
                                danger = action == PreviewAction.DELETE,
                            )
                        }
                    },
                ) {
                    Picture(preview, name, now)
                }
            } else {
                val shape = OneConfigTheme.current.shapes.medium
                Box(
                    frame
                        .aspectRatio(aspect)
                        .clip(shape)
                        .border(1.dp, OneConfigTheme.current.borderColor, shape)
                        .hoverable(source),
                ) {
                    Picture(preview, name, now)
                }
            }
        }
    }

    @Composable
    private fun BoxScope.Picture(preview: ActivePreview, name: String, now: Long) {
        Image(preview.bitmap, name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        val sinceShown = (now - preview.shownAt).toFloat()
        if (ScreencapperConfig.previewFlash && sinceShown < FLASH_MS) {
            Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.85f * (1f - sinceShown / FLASH_MS))))
        }
        if (ScreencapperConfig.previewCountdown && preview.dismissedAt < 0) {
            val left = 1f - (preview.visibleMs(now).toFloat() / durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(left)
                    .height(2.dp)
                    .background(OneConfigTheme.accent),
            )
        }
    }

    private fun easeOut(t: Float) = 1f - (1f - t).pow(3)

    private fun easeIn(t: Float) = t * t * t
}
