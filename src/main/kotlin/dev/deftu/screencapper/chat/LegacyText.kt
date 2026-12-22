package dev.deftu.screencapper.chat

//? if <1.21 {
/*import net.kyori.adventure.text.Component
import net.kyori.adventure.text.TextComponent
import net.kyori.adventure.text.TranslatableComponent
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import net.minecraft.ChatFormatting
import net.minecraft.client.resources.language.I18n
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.HoverEvent
import net.minecraft.network.chat.Style
import net.minecraft.text.LiteralText
import java.util.Locale
import net.kyori.adventure.text.event.ClickEvent as AdventureClickEvent
import net.kyori.adventure.text.event.HoverEvent as AdventureHoverEvent
import net.kyori.adventure.text.format.Style as AdventureStyle
import net.minecraft.network.chat.Component as MinecraftComponent

object LegacyText {
    fun convert(component: Component): MinecraftComponent {
        val text = LiteralText(content(component))
        text.setStyle(style(component.style()))
        for (child in component.children()) text.append(convert(child))
        return text
    }

    private fun content(component: Component): String = when (component) {
        is TextComponent -> component.content()
        is TranslatableComponent -> {
            val key = component.key()
            val translated = I18n.get(key)
            if (translated != key) translated else component.fallback() ?: key
        }
        else -> ""
    }

    private fun style(source: AdventureStyle): Style {
        val style = Style()
        source.color()?.let { style.setColor(ChatFormatting.valueOf(NamedTextColor.nearestTo(it).toString().uppercase(Locale.ROOT))) }

        decoration(source, TextDecoration.BOLD) { style.setBold(it) }
        decoration(source, TextDecoration.ITALIC) { style.setItalic(it) }
        decoration(source, TextDecoration.UNDERLINED) { style.setUnderlined(it) }
        decoration(source, TextDecoration.STRIKETHROUGH) { style.setStrikethrough(it) }
        decoration(source, TextDecoration.OBFUSCATED) { style.setObfuscated(it) }

        source.clickEvent()?.let { click ->
            val action = clickAction(click.action())
            val payload = click.payload()
            if (action != null && payload is AdventureClickEvent.Payload.Text) style.setClickEvent(ClickEvent(action, payload.value()))
        }

        val hover = source.hoverEvent()
        if (hover != null && hover.action() == AdventureHoverEvent.Action.SHOW_TEXT) {
            style.setHoverEvent(HoverEvent(HoverEvent.Action.SHOW_TEXT, convert(hover.value() as Component)))
        }
        return style
    }

    private fun clickAction(action: AdventureClickEvent.Action): ClickEvent.Action? = when (action) {
        AdventureClickEvent.Action.OPEN_URL -> ClickEvent.Action.OPEN_URL
        AdventureClickEvent.Action.OPEN_FILE -> ClickEvent.Action.OPEN_FILE
        AdventureClickEvent.Action.RUN_COMMAND -> ClickEvent.Action.RUN_COMMAND
        AdventureClickEvent.Action.SUGGEST_COMMAND -> ClickEvent.Action.SUGGEST_COMMAND
        else -> null
    }

    private fun decoration(source: AdventureStyle, decoration: TextDecoration, apply: (Boolean) -> Unit) {
        val state = source.decoration(decoration)
        if (state != TextDecoration.State.NOT_SET) apply(state == TextDecoration.State.TRUE)
    }
}
*///?}
