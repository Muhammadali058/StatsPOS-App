package com.graphees.statspos

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.graphees.statspos.presentation.ui.components.barcode.rotateToUpright
import com.graphees.statspos.presentation.ui.components.barcode.scanBoxIn
import org.junit.Assert.assertEquals
import org.junit.Test

class ScanBoxTest {

    // Visible part of a 1280x720 camera image, deliberately off-center
    private val crop = Rect(100f, 50f, 1100f, 450f)

    @Test
    fun portraitBoxIsCenteredAndFitsWidth() {
        assertRect(Rect(100f, 700f, 900f, 1233.333f), scanBoxIn(Rect(0f, 0f, 1000f, 1933.333f)))
    }

    @Test
    fun landscapeBoxFitsHeight() {
        val box = scanBoxIn(Rect(0f, 0f, 2000f, 1000f))

        assertRect(Rect(400f, 100f, 1600f, 900f), box)
    }

    @Test
    fun boxFollowsOffsetBounds() {
        val bounds = Rect(200f, 300f, 1200f, 2300f)

        assertEquals(bounds.center.x, scanBoxIn(bounds).center.x, 0.01f)
        assertEquals(bounds.center.y, scanBoxIn(bounds).center.y, 0.01f)
    }

    @Test
    fun rotatesCropForEachOrientation() {
        assertRect(crop, rotateToUpright(crop, 1280, 720, 0))
        assertRect(Rect(270f, 100f, 670f, 1100f), rotateToUpright(crop, 1280, 720, 90))
        assertRect(Rect(180f, 270f, 1180f, 670f), rotateToUpright(crop, 1280, 720, 180))
        assertRect(Rect(50f, 180f, 450f, 1180f), rotateToUpright(crop, 1280, 720, 270))
    }

    @Test
    fun screenBoxAndImageBoxCoverTheSameArea() {
        // Portrait phone: the visible image has the same shape as the 1080x2400 screen
        val visible = rotateToUpright(Rect(0f, 198f, 1280f, 774f), 1280, 972, 90)
        val scale = 1080f / visible.width
        val imageBox = scanBoxIn(visible)

        val imageBoxOnScreen = Rect(
            Offset((imageBox.left - visible.left) * scale, (imageBox.top - visible.top) * scale),
            Offset((imageBox.right - visible.left) * scale, (imageBox.bottom - visible.top) * scale)
        )

        assertRect(scanBoxIn(Rect(0f, 0f, 1080f, 2400f)), imageBoxOnScreen)
    }

    private fun assertRect(expected: Rect, actual: Rect) {
        assertEquals(expected.left, actual.left, 0.1f)
        assertEquals(expected.top, actual.top, 0.1f)
        assertEquals(expected.right, actual.right, 0.1f)
        assertEquals(expected.bottom, actual.bottom, 0.1f)
    }
}
