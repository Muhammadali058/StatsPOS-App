package com.graphees.statspos.presentation.ui.components.images

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateLeft
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import androidx.core.graphics.createBitmap
import coil3.SingletonImageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.size.Precision
import coil3.size.Scale
import coil3.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private const val MAX_EDITOR_DIMENSION = 2400

private enum class CropRatio(val label: String, val value: Float?) {
    Free("Free", null),
    Square("Square", 1f),
    Landscape("4:3", 4f / 3f),
    Portrait("3:4", 3f / 4f),
}

/**
 * Full screen editor to crop, rotate, flip and adjust an image.
 * [onDone] receives [imageUri] itself if nothing was changed, otherwise the edited copy.
 */
@Composable
fun ImageEditorDialog(
    imageUri: Uri,
    onCancel: () -> Unit,
    onDone: (Uri) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var original by remember { mutableStateOf<Bitmap?>(null) }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) } // original + rotate/flip
    var crop by remember { mutableStateOf(FullCrop) }
    var ratio by remember { mutableStateOf(CropRatio.Free) }
    var brightness by remember { mutableFloatStateOf(0f) }
    var contrast by remember { mutableFloatStateOf(0f) }
    var isBusy by remember { mutableStateOf(false) }

    LaunchedEffect(imageUri) {
        val loaded = loadBitmap(context, imageUri)
        if (loaded == null) {
            Toast.makeText(context, "Unable to open this image", Toast.LENGTH_SHORT).show()
            onCancel()
        } else {
            original = loaded
            bitmap = loaded
        }
    }

    fun selectRatio(newRatio: CropRatio) {
        val current = bitmap ?: return
        ratio = newRatio
        crop = centeredCrop(newRatio.value, current.width, current.height)
    }

    fun transform(matrix: Matrix, newFreeCrop: Rect) {
        val current = bitmap ?: return
        if (isBusy) return
        isBusy = true
        scope.launch {
            val result = withContext(Dispatchers.Default) {
                Bitmap.createBitmap(current, 0, 0, current.width, current.height, matrix, true)
            }
            bitmap = result
            crop = if (ratio == CropRatio.Free) newFreeCrop
            else centeredCrop(ratio.value, result.width, result.height)
            isBusy = false
        }
    }

    fun save() {
        val current = bitmap ?: return
        if (isBusy) return
        val isUnchanged = current === original && crop == FullCrop &&
                brightness == 0f && contrast == 0f
        if (isUnchanged) {
            onDone(imageUri)
            return
        }
        isBusy = true
        scope.launch {
            try {
                onDone(saveEditedImage(context, current, crop, colorValues(brightness, contrast)))
            } catch (_: IOException) {
                Toast.makeText(context, "Unable to save the image", Toast.LENGTH_SHORT).show()
            } finally {
                isBusy = false
            }
        }
    }

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .safeDrawingPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val isReady = bitmap != null && !isBusy

            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onCancel) {
                    Icon(Icons.Default.Close, contentDescription = "Cancel", tint = Color.White)
                }
                Text(
                    text = "Edit Image",
                    color = Color.White,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp)
                )
                TextButton(onClick = ::save, enabled = isReady) {
                    Text(
                        text = "DONE",
                        color = if (isReady) Color.White else Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Image with crop frame
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val current = bitmap
                if (current == null) {
                    CircularProgressIndicator(color = Color.White)
                } else {
                    CropArea(
                        bitmap = current,
                        crop = crop,
                        onCropChange = { crop = it },
                        ratio = ratio.value,
                        colorFilter = ColorFilter.colorMatrix(
                            ColorMatrix(colorValues(brightness, contrast))
                        ),
                        areaSize = Size(
                            constraints.maxWidth.toFloat(),
                            constraints.maxHeight.toFloat()
                        )
                    )
                }
            }

            // Crop shapes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                CropRatio.entries.forEach { item ->
                    TextButton(onClick = { selectRatio(item) }, enabled = isReady) {
                        Text(
                            text = item.label,
                            color = if (item == ratio) Color.White else Color.Gray,
                            fontWeight = if (item == ratio) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            AdjustSlider("Brightness", brightness) { brightness = it }
            AdjustSlider("Contrast", contrast) { contrast = it }

            // Tools
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                EditorButton(Icons.AutoMirrored.Filled.RotateLeft, "Rotate left", isReady) {
                    transform(
                        Matrix().apply { postRotate(-90f) },
                        Rect(crop.top, 1f - crop.right, crop.bottom, 1f - crop.left)
                    )
                }
                EditorButton(Icons.AutoMirrored.Filled.RotateRight, "Rotate right", isReady) {
                    transform(
                        Matrix().apply { postRotate(90f) },
                        Rect(1f - crop.bottom, crop.left, 1f - crop.top, crop.right)
                    )
                }
                EditorButton(Icons.Default.Flip, "Flip", isReady) {
                    transform(
                        Matrix().apply { postScale(-1f, 1f) },
                        Rect(1f - crop.right, crop.top, 1f - crop.left, crop.bottom)
                    )
                }
                EditorButton(Icons.Default.Refresh, "Reset", isReady) {
                    bitmap = original
                    crop = FullCrop
                    ratio = CropRatio.Free
                    brightness = 0f
                    contrast = 0f
                }
            }
        }
    }
}

@Composable
private fun AdjustSlider(label: String, value: Float, onValueChange: (Float) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White, modifier = Modifier.width(88.dp))
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = -1f..1f,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color.White,
                inactiveTrackColor = Color.DarkGray
            ),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun EditorButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    IconButton(onClick = onClick, enabled = enabled) {
        Icon(icon, contentDescription = label, tint = if (enabled) Color.White else Color.Gray)
    }
}

@Composable
private fun CropArea(
    bitmap: Bitmap,
    crop: Rect,
    onCropChange: (Rect) -> Unit,
    ratio: Float?,
    colorFilter: ColorFilter,
    areaSize: Size,
) {
    val density = LocalDensity.current
    val margin = with(density) { 24.dp.toPx() }
    val touchRadius = with(density) { 32.dp.toPx() }
    val minCropSize = with(density) { 56.dp.toPx() }
    val image = remember(bitmap) { bitmap.asImageBitmap() }

    // Where the image is drawn inside the area
    val imageRect = remember(bitmap, areaSize) {
        val scale = max(
            0.01f,
            min(
                (areaSize.width - margin * 2) / bitmap.width,
                (areaSize.height - margin * 2) / bitmap.height
            )
        )
        val size = Size(bitmap.width * scale, bitmap.height * scale)
        Rect(
            Offset((areaSize.width - size.width) / 2, (areaSize.height - size.height) / 2),
            size
        )
    }

    // The gesture below outlives recompositions, so it must read the latest crop
    val latestCrop = remember { mutableStateOf(crop) }.apply { value = crop }

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(imageRect, ratio) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val start = latestCrop.value.scaledTo(imageRect.size)
                    val handle = findCropHandle(
                        start, down.position - imageRect.topLeft, touchRadius, ratio != null
                    ) ?: return@awaitEachGesture
                    down.consume()
                    drag(down.id) { change ->
                        change.consume()
                        val moved = dragCrop(
                            start, handle, change.position - down.position,
                            imageRect.size, ratio, minCropSize
                        )
                        onCropChange(
                            Rect(
                                moved.left / imageRect.width, moved.top / imageRect.height,
                                moved.right / imageRect.width, moved.bottom / imageRect.height
                            )
                        )
                    }
                }
            }
    ) {
        drawImage(
            image = image,
            dstOffset = IntOffset(imageRect.left.roundToInt(), imageRect.top.roundToInt()),
            dstSize = IntSize(imageRect.width.roundToInt(), imageRect.height.roundToInt()),
            colorFilter = colorFilter
        )

        val frame = crop.scaledTo(imageRect.size).translate(imageRect.topLeft)

        // Dim everything outside the crop frame
        clipRect(frame.left, frame.top, frame.right, frame.bottom, ClipOp.Difference) {
            drawRect(Color.Black.copy(alpha = 0.6f))
        }

        // Grid and border
        val gridColor = Color.White.copy(alpha = 0.4f)
        for (i in 1..2) {
            val x = frame.left + frame.width * i / 3
            val y = frame.top + frame.height * i / 3
            drawLine(gridColor, Offset(x, frame.top), Offset(x, frame.bottom), 1.dp.toPx())
            drawLine(gridColor, Offset(frame.left, y), Offset(frame.right, y), 1.dp.toPx())
        }
        drawRect(Color.White, frame.topLeft, frame.size, style = Stroke(2.dp.toPx()))

        // Corner handles
        listOf(frame.topLeft, frame.topRight, frame.bottomLeft, frame.bottomRight).forEach {
            drawCircle(Color.White, 8.dp.toPx(), it)
        }
    }
}

// region Crop calculations

/** Crop positions are fractions (0..1) of the image, so they don't depend on the screen size. */
internal val FullCrop = Rect(0f, 0f, 1f, 1f)

/** The part of the frame being dragged: -1/1 for the left/right (top/bottom) side, 0 for neither. */
internal data class CropHandle(val x: Int, val y: Int)

private fun Rect.scaledTo(size: Size) =
    Rect(left * size.width, top * size.height, right * size.width, bottom * size.height)

/** The largest centered crop with the given width/height [ratio]. */
internal fun centeredCrop(ratio: Float?, imageWidth: Int, imageHeight: Int): Rect {
    if (ratio == null) return FullCrop
    val imageRatio = imageWidth.toFloat() / imageHeight
    val width = min(1f, ratio / imageRatio)
    val height = min(1f, imageRatio / ratio)
    return Rect(Offset((1f - width) / 2, (1f - height) / 2), Size(width, height))
}

internal fun findCropHandle(
    crop: Rect,
    touch: Offset,
    radius: Float,
    cornersOnly: Boolean,
): CropHandle? {
    if (!crop.inflate(radius).contains(touch)) return null

    fun nearestSide(position: Float, start: Float, end: Float): Int {
        val toStart = abs(position - start)
        val toEnd = abs(position - end)
        return if (min(toStart, toEnd) > radius) 0 else if (toStart < toEnd) -1 else 1
    }

    val x = nearestSide(touch.x, crop.left, crop.right)
    val y = nearestSide(touch.y, crop.top, crop.bottom)
    // With a fixed ratio only the corners resize, anywhere else moves the frame
    return if (cornersOnly && (x == 0 || y == 0)) CropHandle(0, 0) else CropHandle(x, y)
}

/** Moves or resizes [crop] by [delta], keeping it inside [bounds]. All values are in pixels. */
internal fun dragCrop(
    crop: Rect,
    handle: CropHandle,
    delta: Offset,
    bounds: Size,
    ratio: Float?,
    minSize: Float,
): Rect {
    // Unlike coerceIn, doesn't throw if rounding makes the range slightly inverted
    fun clamp(value: Float, low: Float, high: Float) = max(low, min(value, high))

    if (handle.x == 0 && handle.y == 0) {
        val left = clamp(crop.left + delta.x, 0f, bounds.width - crop.width)
        val top = clamp(crop.top + delta.y, 0f, bounds.height - crop.height)
        return Rect(Offset(left, top), crop.size)
    }

    if (ratio == null) {
        val minWidth = min(minSize, crop.width)
        val minHeight = min(minSize, crop.height)
        return Rect(
            left = if (handle.x == -1) clamp(crop.left + delta.x, 0f, crop.right - minWidth) else crop.left,
            top = if (handle.y == -1) clamp(crop.top + delta.y, 0f, crop.bottom - minHeight) else crop.top,
            right = if (handle.x == 1) clamp(crop.right + delta.x, crop.left + minWidth, bounds.width) else crop.right,
            bottom = if (handle.y == 1) clamp(crop.bottom + delta.y, crop.top + minHeight, bounds.height) else crop.bottom,
        )
    }

    // Fixed ratio: the opposite corner stays in place
    val availableWidth = if (handle.x == -1) crop.right else bounds.width - crop.left
    val availableHeight = if (handle.y == -1) crop.bottom else bounds.height - crop.top
    val maxWidth = min(availableWidth, availableHeight * ratio)
    val minWidth = min(crop.width, max(minSize, minSize * ratio))
    val change = (delta.x * handle.x + delta.y * handle.y * ratio) / 2
    val width = clamp(crop.width + change, minWidth, maxWidth)
    val height = width / ratio
    val left = if (handle.x == -1) crop.right - width else crop.left
    val top = if (handle.y == -1) crop.bottom - height else crop.top
    return Rect(Offset(left, top), Size(width, height))
}

// endregion

// region Loading and saving

/** Color matrix for [brightness] and [contrast], each from -1 to 1 with 0 meaning no change. */
private fun colorValues(brightness: Float, contrast: Float): FloatArray {
    val scale = 1f + contrast * 0.5f
    val shift = brightness * 100f + (1f - scale) * 127.5f
    return floatArrayOf(
        scale, 0f, 0f, 0f, shift,
        0f, scale, 0f, 0f, shift,
        0f, 0f, scale, 0f, shift,
        0f, 0f, 0f, 1f, 0f,
    )
}

private suspend fun loadBitmap(context: Context, uri: Uri): Bitmap? {
    val request = ImageRequest.Builder(context)
        .data(uri)
        .size(MAX_EDITOR_DIMENSION)
        .scale(Scale.FIT)
        .precision(Precision.INEXACT) // never upscale
        .allowHardware(false)
        .memoryCachePolicy(CachePolicy.DISABLED)
        .build()
    val result = SingletonImageLoader.get(context).execute(request) as? SuccessResult
    return result?.image?.toBitmap()
}

private suspend fun saveEditedImage(
    context: Context,
    bitmap: Bitmap,
    crop: Rect,
    colors: FloatArray,
): Uri = withContext(Dispatchers.IO) {
    val left = (crop.left * bitmap.width).roundToInt().coerceIn(0, bitmap.width - 1)
    val top = (crop.top * bitmap.height).roundToInt().coerceIn(0, bitmap.height - 1)
    val right = (crop.right * bitmap.width).roundToInt().coerceIn(left + 1, bitmap.width)
    val bottom = (crop.bottom * bitmap.height).roundToInt().coerceIn(top + 1, bitmap.height)

    val output = createBitmap(right - left, bottom - top)
    val paint = Paint().apply { colorFilter = ColorMatrixColorFilter(colors) }
    Canvas(output).drawBitmap(bitmap, -left.toFloat(), -top.toFloat(), paint)

    // Keep transparency (e.g. logos), photos are saved as JPEG
    val isPng = bitmap.hasAlpha()
    val file = File(
        context.cacheDir,
        "edited_${System.currentTimeMillis()}.${if (isPng) "png" else "jpg"}"
    )
    file.outputStream().use {
        val format = if (isPng) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
        output.compress(format, 95, it)
    }
    FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
}

// endregion
