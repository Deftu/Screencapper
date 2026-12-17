package dev.deftu.screencapper.gui

import kotlin.test.Test
import kotlin.test.assertEquals

class PreviewPositionTest {
    private fun nearest(left: Float, top: Float, width: Float = 200f, height: Float = 112.5f) =
        PreviewPosition.nearest(left, top, width, height, screenWidth = 1280f, screenHeight = 720f)

    @Test
    fun boxInTheTopLeftCornerStaysTopLeft() {
        assertEquals(PreviewPosition.TOP_LEFT, nearest(10f, 10f))
    }

    @Test
    fun boxHuggingTheRightEdgeHalfwayDownIsMiddleRight() {
        assertEquals(PreviewPosition.MIDDLE_RIGHT, nearest(1070f, 300f))
    }

    @Test
    fun centredBoxIsMiddle() {
        assertEquals(PreviewPosition.MIDDLE, nearest(540f, 304f))
    }

    @Test
    fun boxNearTheBottomEdgeButLeftOfCentreIsBottomMiddle() {
        assertEquals(PreviewPosition.BOTTOM_MIDDLE, nearest(480f, 600f))
    }

    @Test
    fun boxPastAQuarterOfTheWayAcrossIsCloserToTheMiddleThanTheCorner() {
        assertEquals(PreviewPosition.TOP_LEFT, nearest(200f, 10f))
        assertEquals(PreviewPosition.TOP_MIDDLE, nearest(360f, 10f))
    }

    @Test
    fun distanceIsMeasuredToWhereTheBoxWouldSitNotToTheScreenEdge() {
        assertEquals(PreviewPosition.TOP_LEFT, nearest(240f, 10f))
    }

    @Test
    fun previewsOnTheLeftOrRightSlideInFromThatSide() {
        assertEquals(-1 to 0, PreviewPosition.TOP_LEFT.slideFrom)
        assertEquals(-1 to 0, PreviewPosition.MIDDLE_LEFT.slideFrom)
        assertEquals(1 to 0, PreviewPosition.BOTTOM_RIGHT.slideFrom)
        assertEquals(1 to 0, PreviewPosition.MIDDLE_RIGHT.slideFrom)
    }

    @Test
    fun previewOnTheBottomEdgeRisesFromTheBottom() {
        assertEquals(0 to 1, PreviewPosition.BOTTOM_MIDDLE.slideFrom)
    }

    @Test
    fun otherPreviewsDropInFromTheTop() {
        assertEquals(0 to -1, PreviewPosition.TOP_MIDDLE.slideFrom)
        assertEquals(0 to -1, PreviewPosition.MIDDLE.slideFrom)
    }

    @Test
    fun onlyTheCentreIsAwayFromEveryEdge() {
        assertEquals(listOf(PreviewPosition.MIDDLE), PreviewPosition.entries.filter { !it.touchesEdge })
    }

    @Test
    fun everyPositionHasAColumnAndRowOfItsOwn() {
        val cells = PreviewPosition.entries.map { it.column to it.row }
        assertEquals(9, cells.toSet().size)
    }
}
