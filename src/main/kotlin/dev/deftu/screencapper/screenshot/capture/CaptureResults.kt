package dev.deftu.screencapper.screenshot.capture

import dev.deftu.screencapper.MainThread
import dev.deftu.screencapper.screenshot.ScreenshotCapture
import net.minecraft.client.Minecraft
import java.io.File

//? if >=1.21 {
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.Component
//?} else {
/*import net.minecraft.network.chat.ClickEvent
import net.minecraft.text.LiteralText
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.contents.TranslatableContents
*///?}

object CaptureResults {
    @JvmStatic
    fun deliver(file: File, error: Throwable?) {
        MainThread.run {
            val message = if (error == null) success(file) else failure(error)
            if (error == null && ScreenshotCapture.onMessage(message.string)) return@run
            show(message)
        }
    }

    //? if >=1.21 {
    @JvmStatic
    fun success(file: File): Component {
        ScreenshotCapture.completed(file)
        //? if >=1.21.11 {
        val click = ClickEvent.OpenFile(file.absoluteFile)
        //?} else {
        /*val click = ClickEvent(ClickEvent.Action.OPEN_FILE, file.absolutePath)
        *///?}
        val name = Component.literal(file.name).withStyle(ChatFormatting.UNDERLINE).withStyle { it.withClickEvent(click) }
        return Component.translatable("screenshot.success", name)
    }

    @JvmStatic
    fun failure(error: Throwable): Component = Component.translatable("screenshot.failure", error.message.toString())

    private fun show(message: Component) {
        val minecraft = Minecraft.getInstance()
        val gui = minecraft.gui ?: return
        //? if >=26.2 {
        gui.hud.chat.addClientSystemMessage(message)
        //?} else if >=26.1 {
        /*gui.chat.addClientSystemMessage(message)
        *///?} else {
        /*gui.chat.addMessage(message)
        *///?}
    }
    //?} else {
    /*@JvmStatic
    fun success(file: File): Component {
        ScreenshotCapture.completed(file)
        val name: Component = LiteralText(file.name)
        name.style.clickEvent = ClickEvent(ClickEvent.Action.OPEN_FILE, file.absolutePath)
        name.style.setUnderlined(true)
        return TranslatableContents("screenshot.success", name)
    }

    @JvmStatic
    fun failure(error: Throwable): Component = TranslatableContents("screenshot.failure", error.message.toString())

    private fun show(message: Component) {
        Minecraft.getInstance().gui?.chat?.addMessage(message)
    }
    *///?}
}
