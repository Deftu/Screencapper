package dev.deftu.screencapper.chat

import dev.deftu.screencapper.MainThread
import net.kyori.adventure.text.Component
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.ChatComponent
//? if >=1.21 {
import org.polyfrost.oneconfig.api.platform.v1.Platform
//?}

//? if >=26.1 {
import net.minecraft.client.multiplayer.chat.GuiMessage
//?} else {
/*import net.minecraft.client.GuiMessage
*///?}

object ChatLines {
    private const val MAX_TRACKED = 256

    private val entries = object : LinkedHashMap<String, GuiMessage>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: Map.Entry<String, GuiMessage>): Boolean = size > MAX_TRACKED
    }

    fun isTracked(key: String): Boolean = synchronized(entries) { entries.containsKey(key) }

    fun post(key: String, text: Component) {
        MainThread.run {
            val added = display(text)
            if (added != null) track(key, added) else untrack(key)
        }
    }

    fun replace(key: String, text: Component) {
        MainThread.run { replaceNow(key, text) }
    }

    fun remove(key: String) {
        MainThread.run {
            val previous = synchronized(entries) { entries.remove(key) }
            val messages = messages()
            val index = indexOf(messages, previous)
            if (messages != null && index >= 0) {
                messages.removeAt(index)
                refresh()
            }
        }
    }

    private fun replaceNow(key: String, text: Component) {
        val previous = synchronized(entries) { entries[key] }
        val messages = messages()
        if (messages == null || indexOf(messages, previous) < 0) {
            untrack(key)
            return
        }

        val fresh = display(text) ?: return
        val index = indexOf(messages, previous)
        messages.removeAt(0)
        if (index < 0) {
            untrack(key)
        } else {
            messages[index - 1] = fresh
            track(key, fresh)
        }
        refresh()
    }

    // Nothing was added when the newest line is still the same instance
    private fun display(text: Component): GuiMessage? {
        val messages = messages()
        val head = messages?.firstOrNull()
        //? if >=1.21 {
        Platform.compatibility().displayChatMessage(text)
        //?} else {
        /*val chat = chat() ?: return null
        chat.addMessage(LegacyText.convert(text))
        *///?}
        return messages?.firstOrNull()?.takeIf { it !== head }
    }

    private fun track(key: String, message: GuiMessage) {
        synchronized(entries) { entries[key] = message }
    }

    private fun untrack(key: String) {
        synchronized(entries) { entries.remove(key) }
    }

    // Two chat lines can be equal, so only the same instance is the tracked one
    private fun indexOf(messages: List<GuiMessage>?, target: GuiMessage?): Int =
        if (messages == null || target == null) -1 else messages.indexOfFirst { it === target }

    private fun messages(): MutableList<GuiMessage>? = chat()?.allMessages

    private fun refresh() {
        //? if >=1.21 {
        chat()?.refreshTrimmedMessages()
        //?} else {
        /*chat()?.rescaleChat()
        *///?}
    }

    // The game declares gui as never null, but it is until startup gets that far
    @Suppress("SENSELESS_COMPARISON")
    private fun chat(): ChatComponent? {
        val minecraft = Minecraft.getInstance()
        if (minecraft.gui == null) return null
        //? if >=26.2 {
        return minecraft.gui.hud.chat
        //?} else {
        /*return minecraft.gui.chat
        *///?}
    }
}
