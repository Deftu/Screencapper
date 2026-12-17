package dev.deftu.screencapper.config

import dev.deftu.screencapper.gui.PreviewPosition
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LegacyPreviewHudTest {
    private fun enumValue(type: String, value: String) = """{"class": "org.polyfrost.oneconfig.api.hud.v1.$type", "value": "$value"}"""

    private fun hud(
        section: String = "TopLeft",
        relativeX: Float = 10f,
        relativeY: Float = 10f,
        extra: String = "",
        layout: String = """"layoutRefW": 1280.0, "layoutRefH": 720.0,""",
    ): LegacyPreviewHud = assertNotNull(LegacyPreviewHud.parse(
        """
        {
            $layout
            "section": ${enumValue("Section", section)},
            "relativeX": $relativeX,
            "relativeY": $relativeY,
            "staticW": 200.0,
            "staticH": 112.5,
            $extra
            "hudClass": "dev.deftu.screencapper.gui.ScreenshotPreviewHud"
        }
        """.trimIndent()
    ))

    @Test
    fun readsTheSettingsOfASavedPreview() {
        val saved = assertNotNull(LegacyPreviewHud.parse(
            """
            {
                "countdown": false,
                "pauseOnHover": true,
                "flash": false,
                "staticW": 328.5,
                "hidden": false,
                "hoverActions": false,
                "duration": 12.0,
                "relativeX": 10.0,
                "relativeY": 10.0,
                "layoutRefW": 1252.0,
                "layoutRefH": 709.0,
                "section": ${enumValue("Section", "TopLeft")},
                "growthAnchor": ${enumValue("HudAnchor", "Auto")},
                "customScale": 1.0
            }
            """.trimIndent()
        ))
        assertTrue(saved.shown)
        assertEquals(PreviewPosition.TOP_LEFT, saved.position)
        assertEquals(328.5f, saved.width)
        assertEquals(12f, saved.duration)
        assertEquals(false, saved.hoverActions)
        assertEquals(true, saved.pauseOnHover)
        assertEquals(false, saved.flash)
        assertEquals(false, saved.countdown)
    }

    @Test
    fun hudInTheBottomRightCornerMovesToBottomRight() {
        assertEquals(PreviewPosition.BOTTOM_RIGHT, hud(section = "BottomRight").position)
    }

    @Test
    fun hudDraggedFarRightWithinTheTopLeftSectionMovesToTopRight() {
        assertEquals(PreviewPosition.TOP_RIGHT, hud(relativeX = 1000f).position)
    }

    @Test
    fun hudGrowingFromTheMiddleOfTheLeftEdgeMovesToMiddleLeft() {
        assertEquals(PreviewPosition.MIDDLE_LEFT, hud(section = "CenterLeft", relativeX = 4f, relativeY = 0f).position)
    }

    @Test
    fun snappedRightEdgeShiftsTheBoxLeftOfItsAnchor() {
        val snapped = hud(relativeX = 1000f, extra = """"snapEdgeX": ${enumValue("HudSnapEdge", "End")},""")
        assertEquals(PreviewPosition.TOP_MIDDLE, snapped.position)
    }

    @Test
    fun hiddenHudStaysHidden() {
        assertFalse(hud(extra = """"hidden": true,""").shown)
    }

    @Test
    fun customScaleEnlargesTheWidth() {
        assertEquals(400f, hud(extra = """"customScale": 2.0,""").width)
    }

    @Test
    fun missingLayoutSizeStillFindsTheSection() {
        assertEquals(PreviewPosition.TOP_RIGHT, hud(section = "TopRight", layout = "").position)
    }

    @Test
    fun missingSettingsAreLeftUnset() {
        val saved = hud()
        assertNull(saved.duration)
        assertNull(saved.hoverActions)
    }

    @Test
    fun unreadableFileIsIgnored() {
        assertNull(LegacyPreviewHud.parse("not json"))
        assertNull(LegacyPreviewHud.parse("[]"))
    }
}
