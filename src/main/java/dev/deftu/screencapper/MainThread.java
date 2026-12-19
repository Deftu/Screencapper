package dev.deftu.screencapper;

import net.minecraft.client.Minecraft;

public final class MainThread {
    private MainThread() {
    }

    public static boolean isCurrent() {
        return Minecraft.getInstance().isSameThread();
    }

    public static void run(Runnable action) {
        if (isCurrent()) {
            action.run();
            return;
        }

        //? if >=1.21 {
        Minecraft.getInstance().execute(action);
        //?} else {
        /*var _ = Minecraft.getInstance().executeTask(action);
        *///?}
    }
}
