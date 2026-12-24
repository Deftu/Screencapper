@file:OptIn(ExperimentalOneConfigUiApi::class, ExperimentalDesignUiApi::class)

package dev.deftu.screencapper.gui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.dp
import dev.deftu.screencapper.ScreenshotActions
import dev.deftu.screencapper.config.ScreencapperConfig
import dev.deftu.screencapper.gui.wheel.WheelGraphics
import dev.deftu.screencapper.screenshot.Screenshot
import dev.deftu.screencapper.screenshot.capture.HighResCapture
import dev.deftu.screencapper.screenshot.capture.input.InputBridge
import kotlinx.coroutines.awaitCancellation
import net.minecraft.client.Minecraft
import org.polyfrost.compose.backend.asComposeImageBitmap
import org.polyfrost.compose.host.ComposeHost
import org.polyfrost.compose.host.GameInputLayer
import org.polyfrost.compose.minecraft.hud.HudInput
import org.polyfrost.compose.minecraft.hud.HudLayer
import org.polyfrost.compose.minecraft.platform.McWindow
import org.polyfrost.compose.render.PolyBitmap
import org.polyfrost.design.ui.ExperimentalDesignUiApi
import org.polyfrost.design.ui.components.ControlSize
import org.polyfrost.design.ui.components.IconButton
import org.polyfrost.design.ui.components.IconButtonStyle
import org.polyfrost.design.ui.components.MediaTile
import org.polyfrost.design.ui.theme.PolyTheme
import org.polyfrost.oneconfig.api.platform.v1.Platform
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.OneConfigPrefs
import org.polyfrost.oneconfig.api.ui.v1.OneConfigUI
import org.polyfrost.oneconfig.api.ui.v1.platform.OneConfigComposeOptions
import org.polyfrost.oneconfig.utils.v1.Multithreading
import java.awt.image.BufferedImage
import java.io.File
import kotlin.math.pow

private const val ENTER_MS = 320f
private const val FLASH_MS = 260f
private const val EXIT_MS = 300f
private const val FEEDBACK_MS = 1200L
private const val MAX_BITMAP_WIDTH = 960
private const val NO_TARGET = -1
private const val POINTER_STALE_NANOS = 250_000_000L

private enum class PreviewAction(val label: String, val icon: String, val doneLabel: String = label) {
    COPY("Copy", "copy", "Copied"),
    UPLOAD("Upload", "upload", "Link copied"),
    OPEN("Open", "external-link"),
    OPEN_FOLDER("Open folder", "folder"),
    DELETE("Delete", "trash", "Deleted"),
    CLOSE("Close", "close"),
    VIEW("View", "maximise");

    val shown: Boolean
        get() = when (this) {
            COPY -> ScreencapperConfig.previewCopy
            UPLOAD -> ScreencapperConfig.previewUpload
            OPEN -> ScreencapperConfig.previewOpen
            OPEN_FOLDER -> ScreencapperConfig.previewOpenFolder
            DELETE -> ScreencapperConfig.previewDelete
            CLOSE -> false
            VIEW -> false
        }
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
    private const val IN_HUD = 0
    private const val OVER_SCREEN = 1
    private const val HIDDEN = 2

    @Volatile
    private var active: ActivePreview? = null

    private var shown by mutableStateOf<ActivePreview?>(null)

    private var hoverTarget by mutableIntStateOf(NO_TARGET)

    private val order = PreviewOrder()

    private val host = HudLayer("screencapper:screenshot_preview", OneConfigComposeOptions) { Content() }

    // Left, top, right and bottom of the tile and each button in scene pixels, indexed by PreviewAction ordinal.
    private val bounds = FloatArray(PreviewAction.entries.size * 4)
    private var settled = false
    private var overScreenAt = 0L
    private var pressedTarget = NO_TARGET
    private var pressedPreview: ActivePreview? = null
    private var laidOut: ActivePreview? = null

    private val durationMs: Long get() = (ScreencapperConfig.previewDuration * 1000f).toLong()

    init {
        ComposeHost.addGameInput(PointerInput)
    }

    @JvmStatic
    fun render(graphics: WheelGraphics?) {
        val preview = current() ?: return
        //? if >=1.21 {
        if (placement() == IN_HUD) draw(preview, graphics, overScreen = false)
        //?} else {
        /*val placement = placement()
        if (placement != HIDDEN) draw(preview, graphics, overScreen = placement == OVER_SCREEN)
        *///?}
    }

    @JvmStatic
    fun renderOverScreen(graphics: WheelGraphics) {
        val preview = current() ?: return
        if (placement() == OVER_SCREEN) draw(preview, graphics, overScreen = true)
    }

    private fun current(): ActivePreview? {
        val preview = active
        if (preview == null || !ScreencapperConfig.previewEnabled || expired(preview)) {
            if (preview != null) synchronized(order) { if (active === preview) active = null }
            if (shown != null) shown = null
            overScreenAt = 0L
            return null
        }
        return if (HighResCapture.isCapturing) null else preview
    }

    private fun placement(): Int {
        val screen = Platform.screen().current<Any?>() ?: return IN_HUD
        return if (Minecraft.getInstance().player != null && !OneConfigUI.isOneConfigScreen(screen)) OVER_SCREEN else HIDDEN
    }

    private fun draw(preview: ActivePreview, graphics: WheelGraphics?, overScreen: Boolean) {
        if (shown !== preview) shown = preview
        overScreenAt = if (overScreen) System.nanoTime() else 0L
        val target = targetUnderPointer()
        if (hoverTarget != target) hoverTarget = target
        //? if >=1.21.11 {
        if (overScreen) graphics?.nextStratum()
        //?}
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
            fun read() = runCatching { screenshot.readImage() }.getOrNull()
            var image = read()
            var retries = 4
            while (image == null && retries-- > 0 && order.isCurrent(ticket)) {
                Thread.sleep(100)
                image = read()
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

            PreviewAction.OPEN -> ScreenshotActions.open(screenshot)

            PreviewAction.OPEN_FOLDER -> ScreenshotActions.openFolder(screenshot)

            PreviewAction.VIEW -> {
                ScreenshotActions.openManager(screenshot)
                preview.dismissedAt = System.currentTimeMillis()
            }

            PreviewAction.DELETE -> if (ScreenshotActions.delete(screenshot)) preview.dismissedAt = System.currentTimeMillis()

            PreviewAction.CLOSE -> {
                val now = System.currentTimeMillis()
                if (now < preview.exitStart(now, durationMs)) preview.dismissedAt = now
            }
        }
    }

    // PolyCompose only routes the mouse to HUD layers while chat is open, so over other screens the
    // preview tracks the pointer itself and takes clicks through a game input layer above the HUD.
    private fun takesPointer(): Boolean =
        settled && System.nanoTime() - overScreenAt < POINTER_STALE_NANOS && !HudInput.pointerAllowed

    private fun targetUnderPointer(): Int {
        if (!takesPointer()) return NO_TARGET
        val x = HudInput.pointerX * McWindow.windowWidth() / McWindow.guiWidth().coerceAtLeast(1)
        val y = HudInput.pointerY * McWindow.windowHeight() / McWindow.guiHeight().coerceAtLeast(1)
        if (contains(PreviewAction.CLOSE.ordinal, x, y)) return PreviewAction.CLOSE.ordinal
        for (index in 0 until PreviewAction.VIEW.ordinal) if (contains(index, x, y)) return index
        return if (contains(PreviewAction.VIEW.ordinal, x, y)) PreviewAction.VIEW.ordinal else NO_TARGET
    }

    private fun contains(index: Int, x: Float, y: Float): Boolean {
        val at = index * 4
        return x >= bounds[at] && y >= bounds[at + 1] && x < bounds[at + 2] && y < bounds[at + 3]
    }

    private fun record(action: PreviewAction, coordinates: LayoutCoordinates) {
        val at = action.ordinal * 4
        val position = coordinates.positionInRoot()
        bounds[at] = position.x
        bounds[at + 1] = position.y
        bounds[at + 2] = position.x + coordinates.size.width
        bounds[at + 3] = position.y + coordinates.size.height
    }

    private fun forget(action: PreviewAction) {
        val at = action.ordinal * 4
        bounds.fill(0f, at, at + 4)
    }

    private fun click(button: Int, pressed: Boolean): Boolean {
        if (!InputBridge.isLeftButton(button)) return false
        if (!pressed) {
            val target = pressedTarget
            if (target == NO_TARGET) return false
            pressedTarget = NO_TARGET
            val preview = pressedPreview
            pressedPreview = null
            if (preview != null && preview === active && target == clickTarget()) run(preview, PreviewAction.entries[target])
            return true
        }
        pressedTarget = clickTarget()
        pressedPreview = if (pressedTarget != NO_TARGET) laidOut else null
        return pressedTarget != NO_TARGET
    }

    private fun clickTarget(): Int =
        if (ScreencapperConfig.previewHoverActions && Platform.screen().current<Any?>() != null) targetUnderPointer() else NO_TARGET

    private object PointerInput : GameInputLayer {
        override val order: Int = GameInputLayer.ABOVE_HUD_LAYERS

        override fun consumeButton(button: Int, pressed: Boolean): Boolean = click(button, pressed)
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
        SideEffect { settled = sinceShown >= ENTER_MS && sinceExit <= 0f }
        DisposableEffect(Unit) {
            onDispose {
                settled = false
                if (laidOut === preview) laidOut = null
                forget(PreviewAction.VIEW)
            }
        }

        val target = hoverTarget
        val source = remember { MutableInteractionSource() }
        PointerHover(source, target != NO_TARGET)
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
                .onGloballyPositioned {
                    laidOut = preview
                    record(PreviewAction.VIEW, it)
                }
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
                    actions = { ActionButton(preview, PreviewAction.CLOSE, target == PreviewAction.CLOSE.ordinal, now) },
                    badge = {
                        if (hovered) {
                            Row(horizontalArrangement = Arrangement.spacedBy(PolyTheme.current.spacing.xs)) {
                                val actions = PreviewAction.entries
                                for (index in actions.indices.reversed()) {
                                    val action = actions[index]
                                    if (action.shown) key(action) { ActionButton(preview, action, target == index, now) }
                                }
                            }
                        }
                    },
                ) {
                    Picture(preview, name, now)
                }
            } else {
                val shape = PolyTheme.current.shapes.medium
                Box(
                    frame
                        .aspectRatio(aspect)
                        .clip(shape)
                        .border(1.dp, PolyTheme.current.borderColor, shape)
                        .hoverable(source),
                ) {
                    Picture(preview, name, now)
                }
            }
        }
    }

    @Composable
    private fun ActionButton(preview: ActivePreview, action: PreviewAction, pointed: Boolean, now: Long) {
        val source = remember { MutableInteractionSource() }
        PointerHover(source, pointed)
        val tracked = remember(action) { Modifier.onGloballyPositioned { record(action, it) } }
        DisposableEffect(action) { onDispose { forget(action) } }
        val done = preview.showsFeedback(action, now)
        IconButton(
            if (done) "tick" else action.icon,
            if (done) action.doneLabel else action.label,
            { run(preview, action) },
            modifier = tracked,
            style = IconButtonStyle.Overlay,
            size = ControlSize.Compact,
            danger = action == PreviewAction.DELETE,
            interactionSource = source,
        )
    }

    @Composable
    private fun PointerHover(source: MutableInteractionSource, hovered: Boolean) {
        LaunchedEffect(source, hovered) {
            if (!hovered) return@LaunchedEffect
            val enter = HoverInteraction.Enter()
            source.emit(enter)
            try {
                awaitCancellation()
            } finally {
                source.tryEmit(HoverInteraction.Exit(enter))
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
                    .background(PolyTheme.accent),
            )
        }
    }

    private fun easeOut(t: Float) = 1f - (1f - t).pow(3)

    private fun easeIn(t: Float) = t * t * t
}
