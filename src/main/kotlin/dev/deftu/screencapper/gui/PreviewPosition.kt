package dev.deftu.screencapper.gui

import kotlin.math.abs

enum class PreviewPosition(val label: String, val column: Int, val row: Int) {
    TOP_LEFT("Top left", 0, 0),
    TOP_MIDDLE("Top middle", 1, 0),
    TOP_RIGHT("Top right", 2, 0),
    MIDDLE_LEFT("Middle left", 0, 1),
    MIDDLE("Middle", 1, 1),
    MIDDLE_RIGHT("Middle right", 2, 1),
    BOTTOM_LEFT("Bottom left", 0, 2),
    BOTTOM_MIDDLE("Bottom middle", 1, 2),
    BOTTOM_RIGHT("Bottom right", 2, 2);

    val touchesEdge: Boolean get() = column != 1 || row != 1

    /** Gap under the preview in GUI pixels: bottom previews clear the chat box, and the hotbar and status bars when they reach over them */
    fun bottomInset(width: Float, screenWidth: Float): Float {
        if (row != 2) return EDGE_MARGIN
        val left = when (column) {
            0 -> EDGE_MARGIN
            1 -> (screenWidth - width) / 2f
            else -> screenWidth - EDGE_MARGIN - width
        }
        val center = screenWidth / 2f
        val overHotbar = left < center + HOTBAR_HALF_WIDTH && left + width > center - HOTBAR_HALF_WIDTH
        return if (overHotbar) HOTBAR_CLEARANCE else CHAT_CLEARANCE
    }

    val slideFrom: Pair<Int, Int>
        get() = when {
            column != 1 -> column - 1 to 0
            row == 2 -> 0 to 1
            else -> 0 to -1
        }

    companion object {
        const val EDGE_MARGIN = 8f
        private const val CHAT_CLEARANCE = 16f
        // hotbar half-width plus the offhand slot or attack indicator on either side
        private const val HOTBAR_HALF_WIDTH = 120f
        private const val HOTBAR_CLEARANCE = 58f

        fun nearest(left: Float, top: Float, width: Float, height: Float, screenWidth: Float, screenHeight: Float): PreviewPosition {
            val column = nearestSlot(left + width / 2f, width, screenWidth)
            val row = nearestSlot(top + height / 2f, height, screenHeight)
            return entries.first { it.column == column && it.row == row }
        }

        private fun nearestSlot(center: Float, size: Float, screen: Float): Int {
            val slots = floatArrayOf(EDGE_MARGIN + size / 2f, screen / 2f, screen - EDGE_MARGIN - size / 2f)
            return slots.indices.minBy { abs(slots[it] - center) }
        }
    }
}
