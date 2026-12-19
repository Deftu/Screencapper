package dev.deftu.screencapper.chat;

//? if <1.21 {
/*import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.event.ClickEvent.Payload.Text;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.network.chat.Style;

import java.util.Locale;
import java.util.function.Consumer;

public final class LegacyText {
    private LegacyText() {
    }

    public static net.minecraft.network.chat.Component convert(Component component) {
        net.minecraft.network.chat.Component text = new LiteralText(content(component));
        text.setStyle(style(component));
        for (Component child : component.children()) text.append(convert(child));
        return text;
    }

    private static String content(Component component) {
        if (component instanceof TextComponent text) return text.content();
        if (component instanceof TranslatableComponent translatable) {
            String translated = I18n.translate(translatable.key());
            if (!translated.equals(translatable.key())) return translated;
            return translatable.fallback() != null ? translatable.fallback() : translatable.key();
        }
        return "";
    }

    private static Style style(Component component) {
        net.kyori.adventure.text.format.Style source = component.style();
        Style style = new Style();

        TextColor color = source.color();
        if (color != null) style.setColor(ChatFormatting.valueOf(NamedTextColor.nearestTo(color).toString().toUpperCase(Locale.ROOT)));

        decoration(source, TextDecoration.BOLD, style::setBold);
        decoration(source, TextDecoration.ITALIC, style::setItalic);
        decoration(source, TextDecoration.UNDERLINED, style::setUnderlined);
        decoration(source, TextDecoration.STRIKETHROUGH, style::setStrikethrough);
        decoration(source, TextDecoration.OBFUSCATED, style::setObfuscated);

        net.kyori.adventure.text.event.ClickEvent click = source.clickEvent();
        if (click != null) {
            ClickEvent.Action action = clickAction(click.action());
            if (action != null && click.payload() instanceof Text payload) style.setClickEvent(new ClickEvent(action, payload.value()));
        }

        net.kyori.adventure.text.event.HoverEvent<?> hover = source.hoverEvent();
        if (hover != null && hover.action() == net.kyori.adventure.text.event.HoverEvent.Action.SHOW_TEXT) {
            style.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, convert((Component) hover.value())));
        }
        return style;
    }

    private static ClickEvent.Action clickAction(net.kyori.adventure.text.event.ClickEvent.Action action) {
        return switch (action) {
            case OPEN_URL -> ClickEvent.Action.OPEN_URL;
            case OPEN_FILE -> ClickEvent.Action.OPEN_FILE;
            case RUN_COMMAND -> ClickEvent.Action.RUN_COMMAND;
            case SUGGEST_COMMAND -> ClickEvent.Action.SUGGEST_COMMAND;
            default -> null;
        };
    }

    private static void decoration(net.kyori.adventure.text.format.Style source, TextDecoration decoration, Consumer<Boolean> apply) {
        TextDecoration.State state = source.decoration(decoration);
        if (state != TextDecoration.State.NOT_SET) apply.accept(state == TextDecoration.State.TRUE);
    }
}
*///?} else {
public final class LegacyText {
    private LegacyText() {
    }
}
//?}
