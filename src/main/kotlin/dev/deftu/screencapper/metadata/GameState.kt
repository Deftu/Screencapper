package dev.deftu.screencapper.metadata

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.ChatComponent
import kotlin.math.floor

//? if <1.21 {
/*import net.minecraft.core.BlockPos
*///?}

internal object GameState {
    fun worldName(): String? {
        val minecraft = Minecraft.getInstance()
        //? if >=1.21 {
        val server = minecraft.singleplayerServer ?: return null
        if (minecraft.level == null) return null
        return server.worldData.levelName
        //?} else {
        /*val server = minecraft.singleplayerServer ?: return null
        if (minecraft.level == null) return null
        return server.worldName
        *///?}
    }

    fun server(): Pair<String?, String?>? {
        val minecraft = Minecraft.getInstance()
        if (minecraft.singleplayerServer != null) return null
        val server = minecraft.currentServer ?: return null
        return server.name to server.ip
    }

    fun dimension(): String? {
        //? if >=1.21 {
        val level = Minecraft.getInstance().level ?: return null
        //? if >=1.21.11 {
        return level.dimension().identifier().toString()
        //?} else {
        /*return level.dimension().location().toString()
        *///?}
        //?} else {
        /*val world = Minecraft.getInstance().level ?: return null
        return when (world.dimension.id) {
            -1 -> "minecraft:the_nether"
            0 -> "minecraft:overworld"
            1 -> "minecraft:the_end"
            else -> world.dimension.name
        }
        *///?}
    }

    fun biome(): String? {
        val minecraft = Minecraft.getInstance()
        //? if >=1.21 {
        val player = minecraft.player ?: return null
        val level = minecraft.level ?: return null
        return level.getBiome(player.blockPosition()).registeredName
        //?} else {
        /*val player = minecraft.player ?: return null
        val world = minecraft.level ?: return null
        return world.getBiome(BlockPos(player))?.name
        *///?}
    }

    fun playerName(): String? {
        val minecraft = Minecraft.getInstance()
        return minecraft.user.name
    }

    fun coordinates(): String? {
        val player = Minecraft.getInstance().player ?: return null
        return "${floor(player.x).toInt()}, ${floor(player.y).toInt()}, ${floor(player.z).toInt()}"
    }

    fun recentChat(count: Int): List<String> {
        if (count <= 0) return emptyList()
        val messages = chat().allMessages
        val lines = ArrayList<String>(minOf(count, messages.size))
        for (entry in messages) {
            if (lines.size >= count) break
            val text = entry.content().string
            if (text.isNotBlank()) lines += text
        }
        lines.reverse()
        return lines
    }

    private fun chat(): ChatComponent {
        val gui = Minecraft.getInstance().gui
        //? if >=26.2 {
        return gui.hud.chat
        //?} else {
        /*return gui.chat
        *///?}
    }
}
