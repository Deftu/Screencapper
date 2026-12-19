package dev.deftu.screencapper.chat;

import dev.deftu.screencapper.MainThread;
import net.kyori.adventure.text.Component;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import org.polyfrost.oneconfig.api.platform.v1.Platform;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

//? if >=26.1 {
import net.minecraft.client.multiplayer.chat.GuiMessage;
//?} else {
/*import net.minecraft.client.GuiMessage;
*///?}

public final class ChatLines {
    private static final int MAX_TRACKED = 256;

    private static final Map<String, GuiMessage> entries = new LinkedHashMap<String, GuiMessage>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, GuiMessage> eldest) {
            return size() > MAX_TRACKED;
        }
    };

    private ChatLines() {
    }

    public static boolean isTracked(String key) {
        synchronized (entries) {
            return entries.containsKey(key);
        }
    }

    public static void post(String key, Component text) {
        MainThread.run(() -> {
            GuiMessage added = display(text);
            synchronized (entries) {
                if (added != null) entries.put(key, added);
                else entries.remove(key);
            }
        });
    }

    public static void replace(String key, Component text) {
        MainThread.run(() -> {
            GuiMessage previous;
            synchronized (entries) {
                previous = entries.get(key);
            }
            List<GuiMessage> messages = messages();
            if (previous == null || messages == null || indexOf(messages, previous) < 0) {
                untrack(key);
                return;
            }

            GuiMessage fresh = display(text);
            if (fresh == null) return;

            int index = indexOf(messages, previous);
            messages.remove(0);
            if (index < 0) {
                untrack(key);
            } else {
                messages.set(index - 1, fresh);
                synchronized (entries) {
                    entries.put(key, fresh);
                }
            }
            refresh();
        });
    }

    public static void remove(String key) {
        MainThread.run(() -> {
            GuiMessage previous;
            synchronized (entries) {
                previous = entries.remove(key);
            }
            List<GuiMessage> messages = messages();
            if (previous == null || messages == null) return;
            int index = indexOf(messages, previous);
            if (index < 0) return;
            messages.remove(index);
            refresh();
        });
    }

    // Nothing was added when the newest line is still the same instance
    @SuppressWarnings("ReferenceEquality")
    private static GuiMessage display(Component text) {
        List<GuiMessage> messages = messages();
        GuiMessage head = messages == null || messages.isEmpty() ? null : messages.get(0);
        //? if >=1.21 {
        Platform.compatibility().displayChatMessage(text);
        //?} else {
        /*ChatComponent chat = chat();
        if (chat == null) return null;
        chat.addMessage(LegacyText.convert(text));
        *///?}
        if (messages == null || messages.isEmpty()) return null;
        GuiMessage added = messages.get(0);
        return added == head ? null : added;
    }

    private static void untrack(String key) {
        synchronized (entries) {
            entries.remove(key);
        }
    }

    // Two chat lines can be equal, so only the same instance is the tracked one
    @SuppressWarnings("ReferenceEquality")
    private static int indexOf(List<GuiMessage> messages, GuiMessage target) {
        for (int i = 0; i < messages.size(); i++) {
            if (messages.get(i) == target) return i;
        }
        return -1;
    }

    private static List<GuiMessage> messages() {
        ChatComponent chat = chat();
        return chat == null ? null : chat.allMessages;
    }

    private static void refresh() {
        ChatComponent chat = chat();
        if (chat == null) return;
        //? if >=1.21 {
        chat.refreshTrimmedMessages();
        //?} else {
        /*chat.rescaleChat();
        *///?}
    }

    private static ChatComponent chat() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gui == null) return null;
        //? if >=26.2 {
        return minecraft.gui.hud.getChat();
        //?} else {
        /*return minecraft.gui.getChat();
        *///?}
    }
}
