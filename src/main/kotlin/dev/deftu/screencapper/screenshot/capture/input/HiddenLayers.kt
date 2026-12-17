package dev.deftu.screencapper.screenshot.capture.input

import dev.deftu.screencapper.screenshot.panorama.PanoramaEntities

object HiddenLayers {
    @Volatile
    private var chat = false

    @Volatile
    private var hand = false

    @Volatile
    private var players = false

    @Volatile
    private var allEntities = false

    @Volatile
    private var nametags = false

    @JvmStatic
    fun hidesChat(): Boolean = chat

    @JvmStatic
    fun hidesHand(): Boolean = hand

    /** True when other players are hidden, which [hidesAllEntities] implies. */
    @JvmStatic
    fun hidesPlayers(): Boolean = players

    @JvmStatic
    fun hidesAllEntities(): Boolean = allEntities

    @JvmStatic
    fun hidesNametags(): Boolean = nametags

    fun hide(chat: Boolean, hand: Boolean) {
        this.chat = chat
        this.hand = hand
    }

    fun hideEntities(entities: PanoramaEntities, nametags: Boolean) {
        allEntities = entities == PanoramaEntities.ALL
        players = allEntities || entities == PanoramaEntities.OTHER_PLAYERS
        this.nametags = nametags
    }

    fun clear() {
        chat = false
        hand = false
        players = false
        allEntities = false
        nametags = false
    }
}
