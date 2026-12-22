package dev.deftu.screencapper.chat

object LegacyChatSuppression {
    private var suppressed: Any? = null

    @JvmStatic
    fun suppress(message: Any?) {
        suppressed = message
    }

    // Only the exact message that was suppressed counts, not one that reads the same
    @JvmStatic
    fun consume(message: Any?): Boolean {
        if (message == null || message !== suppressed) return false
        suppressed = null
        return true
    }
}
