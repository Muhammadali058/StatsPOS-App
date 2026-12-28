package com.graphees.statspos

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import com.graphees.statspos.presentation.ui.components.images.CropHandle
import com.graphees.statspos.presentation.ui.components.images.FullCrop
import com.graphees.statspos.presentation.ui.components.images.centeredCrop
import com.graphees.statspos.presentation.ui.components.images.dragCrop
import com.graphees.statspos.presentation.ui.components.images.findCropHandle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ImageCropTest {

    private val bounds = Size(400f, 300f)
    private val crop = Rect(100f, 100f, 300f, 200f)

    @Test
    fun centeredCrop_usesLargestAreaWithRatio() {
        assertEquals(FullCrop, centeredCrop(null, 400, 300))
        assertEquals(Rect(0.125f, 0f, 0.875f, 1f), centeredCrop(1f, 400, 300))
        assertEquals(Rect(0f, 0.125f, 1f, 0.875f), centeredCrop(1f, 300, 400))
    }

    @Test
    fun findCropHandle_detectsCornersEdgesAndInside() {
        assertEquals(CropHandle(-1, -1), findCropHandle(crop, Offset(95f, 105f), 20f, false))
        assertEquals(CropHandle(1, 0), findCropHandle(crop, Offset(310f, 150f), 20f, false))
        assertEquals(CropHandle(0, 0), findCropHandle(crop, Offset(310f, 150f), 20f, true))
        assertEquals(CropHandle(0, 0), findCropHandle(crop, Offset(200f, 150f), 20f, false))
        assertNull(findCropHandle(crop, Offset(20f, 20f), 20f, false))
    }

    @Test
    fun dragCrop_moveStopsAtImageEdge() {
        val moved = dragCrop(crop, CropHandle(0, 0), Offset(500f, -500f), bounds, null, 50f)
        assertEquals(Rect(200f, 0f, 400f, 100f), moved)
    }

    @Test
    fun dragCrop_freeResizeKeepsMinimumSize() {
        val resized = dragCrop(crop, CropHandle(-1, -1), Offset(500f, 500f), bounds, null, 50f)
        assertEquals(Rect(250f, 150f, 300f, 200f), resized)
    }

    @Test
    fun dragCrop_randomDragsStayInsideAndKeepRatio() {
        val random = Random(1)
        for (ratio in listOf(null, 1f, 4f / 3f, 3f / 4f)) {
            val full = centeredCrop(ratio, 400, 300)
            var rect = Rect(full.left * 400, full.top * 300, full.right * 400, full.bottom * 300)
            repeat(5_000) {
                val handle = if (ratio == null) {
                    CropHandle(random.nextInt(-1, 2), random.nextInt(-1, 2))
                } else {
                    listOf(
                        CropHandle(0, 0), CropHandle(-1, -1), CropHandle(1, -1),
                        CropHandle(-1, 1), CropHandle(1, 1)
                    ).random(random)
                }
                val delta = Offset(random.nextFloat() * 600 - 300, random.nextFloat() * 600 - 300)
                rect = dragCrop(rect, handle, delta, bounds, ratio, 50f)

                assertTrue(
                    "$ratio $rect",
                    rect.left >= -0.1f && rect.top >= -0.1f &&
                            rect.right <= 400.1f && rect.bottom <= 300.1f &&
                            rect.width > 49f && rect.height > 49f
                )
                if (ratio != null) assertEquals(ratio, rect.width / rect.height, 0.01f)
            }
        }
    }
}
