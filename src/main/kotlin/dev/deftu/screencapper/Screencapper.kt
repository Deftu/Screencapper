package dev.deftu.screencapper

import com.mojang.brigadier.arguments.StringArgumentType
import dev.deftu.screencapper.config.LegacyConfigMigration
import dev.deftu.screencapper.config.LegacyPreviewHud
import dev.deftu.screencapper.config.ScreencapperConfig
import dev.deftu.screencapper.gui.ScreenshotsPage
import dev.deftu.screencapper.gui.editor.EditorIcons
import dev.deftu.screencapper.screenshot.Panoramas
import dev.deftu.screencapper.screenshot.Screenshot
import dev.deftu.screencapper.screenshot.ScreenshotLibrary
import dev.deftu.screencapper.screenshot.UploadHistory
import dev.deftu.screencapper.screenshot.UploadRecord
import dev.deftu.screencapper.screenshot.capture.input.CaptureInput
import dev.deftu.screencapper.screenshot.capture.input.InputBridge
import dev.deftu.screencapper.upload.Uploaders
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.loader.api.FabricLoader
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import org.polyfrost.compose.host.controller.Controllers
import org.polyfrost.oneconfig.api.commands.v1.CommandManager
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.OneConfigUI
import org.polyfrost.oneconfig.api.ui.v1.page.OneConfigDestination
import org.polyfrost.oneconfig.api.ui.v1.page.OneConfigPages

object Screencapper : ClientModInitializer {
    const val NAME = "Screencapper"
    const val ID = "screencapper"
    val VERSION: String = FabricLoader.getInstance().getModContainer(ID).orElseThrow().metadata.version.friendlyString

    @JvmField
    val LOGGER: Logger = LogManager.getLogger(NAME)

    @OptIn(ExperimentalOneConfigUiApi::class)
    override fun onInitializeClient() {
        ScreencapperConfig.preload()
        LegacyConfigMigration.run()
        ScreencapperConfig.migrateHighResHideHud()
        LegacyPreviewHud.migrate()
        CaptureInput.install()
        OneConfigPages.registerIfAbsent(ScreenshotsPage)
        EditorIcons.register()
        registerCommands()
        Controllers.register(
            "screencapper:open_screenshots",
            "screencapper.controller.open_screenshots",
            category = CaptureInput.CONTROLLER_CATEGORY,
            radial = true,
        ).onPress { if (!InputBridge.screenOpen) ScreenshotActions.openManager() }
    }

    private fun registerCommands() {
        fun action(name: String, run: (Screenshot) -> Unit) = CommandManager.literal(name)
            .then(
                CommandManager.argument("screenshot", StringArgumentType.greedyString()).executes { ctx ->
                    val screenshot = ScreenshotLibrary.find(StringArgumentType.getString(ctx, "screenshot"))
                    if (screenshot == null) {
                        ScreenshotActions.notifyError("Screenshot not found", "It was deleted or moved out of your screenshots folder.")
                        0
                    } else {
                        run(screenshot)
                        1
                    }
                }
            )

        fun uploadAction(name: String, run: (Screenshot, UploadRecord) -> Unit) = CommandManager.literal(name)
            .then(
                CommandManager.argument("upload", StringArgumentType.word())
                    .then(
                        CommandManager.argument("screenshot", StringArgumentType.greedyString()).executes { ctx ->
                            val screenshot = ScreenshotLibrary.find(StringArgumentType.getString(ctx, "screenshot"))
                            val uploadedAt = StringArgumentType.getString(ctx, "upload").toLongOrNull()
                            val record = if (screenshot == null || uploadedAt == null) null else UploadHistory.find(screenshot, uploadedAt)
                            if (screenshot == null || record == null) {
                                screenshot?.let { ChatCards.uploadsChanged(it) }
                                ScreenshotActions.notifyError("Upload not found", "It was already deleted or removed from your history.")
                                0
                            } else {
                                run(screenshot, record)
                                1
                            }
                        }
                    )
            )

        fun panorama(name: String, run: (String) -> Unit) = CommandManager.literal(name)
            .then(
                CommandManager.argument("panorama", StringArgumentType.greedyString()).executes { ctx ->
                    run(StringArgumentType.getString(ctx, "panorama"))
                    1
                }
            )

        @OptIn(ExperimentalOneConfigUiApi::class)
        CommandManager.register(
            CommandManager.literal(ID)
                .executes {
                    OneConfigUI.open(OneConfigDestination.ModConfig(OneConfigPages.modConfig(ScreencapperConfig.id)))
                    1
                }
                .then(
                    CommandManager.literal("screenshots").executes {
                        ScreenshotActions.openManager()
                        1
                    }
                )
                .then(
                    CommandManager.literal("folder").executes {
                        ScreenshotActions.openFolder()
                        1
                    }
                        .then(
                            CommandManager.argument("screenshot", StringArgumentType.greedyString()).executes { ctx ->
                                ScreenshotActions.openFolder(ScreenshotLibrary.find(StringArgumentType.getString(ctx, "screenshot")))
                                1
                            }
                        )
                )
                .then(action("upload") { ScreenshotActions.upload(it) })
                .then(action("copy") { ScreenshotActions.copy(it) })
                .then(action("copy-link") { ScreenshotActions.copyLink(it) })
                .then(action("open") { ScreenshotActions.open(it) })
                .then(action("delete") { ScreenshotActions.delete(it) })
                .then(action("view") { ScreenshotActions.openManager(it) })
                .then(action("pick") { ChatCards.showUploaderPicker(it) })
                .then(action("confirm-delete") { ChatCards.showDeleteConfirm(it) })
                .then(action("card") { ChatCards.showActions(it) })
                .then(uploadAction("confirm-delete-upload") { screenshot, record -> ChatCards.showDeleteUploadConfirm(screenshot, record) })
                .then(
                    uploadAction("delete-upload") { screenshot, record ->
                        Uploaders.deleteRemote(screenshot, record)
                        ChatCards.showActions(screenshot)
                    }
                )
                .then(panorama("panorama-set-title") { Panoramas.setTitleBackground(it) })
                .then(panorama("panorama-reset-title") { Panoramas.resetTitleBackground(it) })
                .then(panorama("panorama-folder") { Panoramas.openFolder(it) })
                .then(
                    CommandManager.literal("upload-to").then(
                        CommandManager.argument("uploader", StringArgumentType.word())
                            .then(
                                CommandManager.argument("screenshot", StringArgumentType.greedyString()).executes { ctx ->
                                    val profile = ScreencapperConfig.profiles.firstOrNull { it.id == StringArgumentType.getString(ctx, "uploader") }
                                    val screenshot = ScreenshotLibrary.find(StringArgumentType.getString(ctx, "screenshot"))
                                    if (profile == null || screenshot == null) {
                                        ScreenshotActions.notifyError("Couldn't upload", "That screenshot or uploader no longer exists.")
                                        0
                                    } else {
                                        ScreenshotActions.upload(screenshot, profile)
                                        1
                                    }
                                }
                            )
                    )
                )
        )
        CommandManager.register(
            CommandManager.literal("screenshots").executes {
                ScreenshotActions.openManager()
                1
            }
        )
    }
}
