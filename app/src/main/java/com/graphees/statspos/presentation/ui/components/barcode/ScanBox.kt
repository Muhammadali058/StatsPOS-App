package com.graphees.statspos.presentation.ui.components.barcode

import androidx.compose.ui.geometry.Rect
import kotlin.math.min

private const val SCAN_BOX_FRACTION = 0.8f
private const val SCAN_BOX_ASPECT_RATIO = 1.5f

/**
 * The centered area of [bounds] in which barcodes are accepted.
 * Used both to draw the box on screen and to filter the detected barcodes.
 */
fun scanBoxIn(bounds: Rect): Rect {
    val width = min(bounds.width, bounds.height * SCAN_BOX_ASPECT_RATIO) * SCAN_BOX_FRACTION
    val height = width / SCAN_BOX_ASPECT_RATIO
    val center = bounds.center

    return Rect(
        left = center.x - width / 2,
        top = center.y - height / 2,
        right = center.x + width / 2,
        bottom = center.y + height / 2
    )
}

/**
 * Converts [rect] from camera sensor orientation to upright orientation, which is what ML Kit
 * uses for barcode positions. [imageWidth] and [imageHeight] are the sizes before rotation.
 */
fun rotateToUpright(
    rect: Rect,
    imageWidth: Int,
    imageHeight: Int,
    rotationDegrees: Int
): Rect = when (rotationDegrees) {
    90 -> Rect(imageHeight - rect.bottom, rect.left, imageHeight - rect.top, rect.right)
    180 -> Rect(
        imageWidth - rect.right,
        imageHeight - rect.bottom,
        imageWidth - rect.left,
        imageHeight - rect.top
    )
    270 -> Rect(rect.top, imageWidth - rect.right, rect.bottom, imageWidth - rect.left)
    else -> rect
}
