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

    val slideFrom: Pair<Int, Int>
        get() = when {
            column != 1 -> column - 1 to 0
            row == 2 -> 0 to 1
            else -> 0 to -1
        }

    companion object {
        const val EDGE_MARGIN = 8f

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
