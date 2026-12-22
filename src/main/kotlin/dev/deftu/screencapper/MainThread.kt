package dev.deftu.screencapper

import net.minecraft.client.Minecraft

object MainThread {
    fun isCurrent(): Boolean = Minecraft.getInstance().isSameThread

    fun run(action: Runnable) {
        if (isCurrent()) {
            action.run()
            return
        }

        //? if >=1.21 {
        Minecraft.getInstance().execute(action)
        //?} else {
        /*Minecraft.getInstance().submit(action)
        *///?}
    }
}
