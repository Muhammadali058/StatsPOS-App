package com.graphees.statspos.presentation.ui.components.images

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.size.Precision
import coil3.size.Scale
import coil3.toBitmap
import com.graphees.statspos.R
import com.graphees.statspos.utils.HP
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.graphees.statspos.presentation.ui.components.others.ConfirmDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.engawapg.lib.zoomable.rememberZoomState
import net.engawapg.lib.zoomable.zoomable
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream

@Composable
fun ImageView(
    imageUrl: String?,
    modifier: Modifier = Modifier,
    showIfNull: Boolean = false,
    error: Painter? = painterResource(R.drawable.item),
    contentScale: ContentScale = ContentScale.Fit,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    if (showIfNull) {
        Image(
            painter = rememberAsyncImagePainter(
                model = HP.getImageUrl(imageUrl ?: ""),
                error = error,
            ),
            contentDescription = null,
            modifier = modifier,
            contentScale = contentScale,
        )
        Column(content = content)
    } else {
        imageUrl?.let {
            if (it.isNotEmpty()) {
                Image(
                    painter = rememberAsyncImagePainter(
                        model = HP.getImageUrl(imageUrl),
                    ),
                    contentDescription = null,
                    modifier = modifier,
                    contentScale = contentScale,
                )
                Column(content = content)
            }
        }
    }
}

@Composable
fun ListImageView(
    imageUrl: String?,
    modifier: Modifier = Modifier,
    showIfNull: Boolean = true,
    error: Painter? = painterResource(R.drawable.select_image),
    contentScale: ContentScale = ContentScale.Fit,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    if (showIfNull) {
        Image(
            painter = rememberAsyncImagePainter(
                model = HP.getImageUrl(imageUrl ?: ""),
                error = error,
            ),
            contentDescription = null,
            modifier = modifier,
            contentScale = contentScale,
        )
        Column(content = content)
    } else {
        imageUrl?.let {
            if (it.isNotEmpty()) {
                Image(
                    painter = rememberAsyncImagePainter(
                        model = HP.getImageUrl(imageUrl),
                    ),
                    contentDescription = null,
                    modifier = modifier,
                    contentScale = contentScale,
                )
                Column(content = content)
            }
        }
    }
}

private const val MAX_UPLOAD_BYTES = 300 * 1024
private const val MAX_UPLOAD_DIMENSION = 1600
private const val MAX_VIEWER_DIMENSION = 2400

/**
 * Reads the image and shrinks it to at most [MAX_UPLOAD_BYTES] before wrapping it for upload.
 * Images that are already small enough (or can't be decoded) are sent unchanged.
 */
suspend fun uriToMultipart(
    context: Context,
    uri: Uri,
    partName: String = "image"
): MultipartBody.Part = withContext(Dispatchers.IO) {

    val contentResolver = context.contentResolver
    val originalBytes = contentResolver.openInputStream(uri)!!.use { it.readBytes() }

    val compressedBytes =
        if (originalBytes.size > MAX_UPLOAD_BYTES) compressImage(context, originalBytes) else null

    val mimeType =
        if (compressedBytes != null) "image/jpeg" else contentResolver.getType(uri) ?: "image/*"

    MultipartBody.Part.createFormData(
        name = partName,
        filename = "upload.${mimeType.substringAfter("/")}",
        body = (compressedBytes ?: originalBytes).toRequestBody(mimeType.toMediaTypeOrNull())
    )
}

/** Returns a JPEG no larger than [MAX_UPLOAD_BYTES], or null if the image can't be decoded. */
private suspend fun compressImage(context: Context, bytes: ByteArray): ByteArray? {
    // Coil downsamples while decoding and applies the photo's EXIF rotation
    val request = ImageRequest.Builder(context)
        .data(bytes)
        .size(MAX_UPLOAD_DIMENSION)
        .scale(Scale.FIT)
        .precision(Precision.INEXACT) // never upscale
        .allowHardware(false)
        .build()
    val result = SingletonImageLoader.get(context).execute(request) as? SuccessResult ?: return null
    val decoded = result.image.toBitmap()

    // JPEG has no transparency, so draw on white to avoid a black background
    var bitmap = createBitmap(decoded.width, decoded.height)
    Canvas(bitmap).apply {
        drawColor(android.graphics.Color.WHITE)
        drawBitmap(decoded, 0f, 0f, null)
    }

    while (true) {
        for (quality in 90 downTo 50 step 10) {
            val output = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)
            if (output.size() <= MAX_UPLOAD_BYTES) return output.toByteArray()
        }
        // Still too big at the lowest acceptable quality, so reduce the resolution
        bitmap = bitmap.scale(
            (bitmap.width * 3 / 4).coerceAtLeast(1),
            (bitmap.height * 3 / 4).coerceAtLeast(1)
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadImageView(
    imageUrl: String,
    onImageUrlChange: (MultipartBody.Part) -> Unit,
    onClear: (String) -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 200.dp,
    shape: Shape = RectangleShape,
    contentScale: ContentScale = ContentScale.Fit,
) {
    var selectedImageUri by rememberSaveable { mutableStateOf<Any?>(HP.getImageUrl(imageUrl)) }
    var showSheet by remember { mutableStateOf(false) }
    var showImageViewer by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var showCamera by rememberSaveable { mutableStateOf(false) }
    var editingImageUri by rememberSaveable { mutableStateOf<Uri?>(null) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(imageUrl) {
        selectedImageUri = if (imageUrl.isBlank()) {
            null
        } else {
            HP.getImageUrl(imageUrl) + "?${System.currentTimeMillis()}"
        }
    }

    val hasImage = selectedImageUri != null

    // Gallery Launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { editingImageUri = it }
    }

    // Permission Launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showCamera = true
        } else {
            Toast.makeText(context, "Camera permission required", Toast.LENGTH_SHORT).show()
        }
    }

    fun openCamera() {
        when {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                showCamera = true
            }

            else -> {
                permissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    // Image
    AsyncImage(
        model = selectedImageUri,
        error = painterResource(R.drawable.select_image),
        contentDescription = null,
        modifier = modifier
            .size(size)
            .clip(shape)
            .clickable { showSheet = true },
        contentScale = contentScale
    )

    // Bottom Sheet
    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            tonalElevation = 0.dp,
            dragHandle = {
                BottomSheetDefaults.DragHandle(
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        ) {

            val systemUiController = rememberSystemUiController()

            SideEffect {
                systemUiController.setStatusBarColor(
                    color = Color.Transparent,
                    darkIcons = false
                )
            }

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text(
                    text = "Select Image Source",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                ListItem(
                    headlineContent = { Text("Take Photo") },
                    modifier = Modifier.clickable {
                        showSheet = false
                        openCamera()
                    },
                    colors = ListItemDefaults.colors(
                        headlineColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )

                ListItem(
                    headlineContent = { Text("Choose from Gallery") },
                    modifier = Modifier.clickable {
                        showSheet = false
                        galleryLauncher.launch("image/*")
                    },
                    colors = ListItemDefaults.colors(
                        headlineColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )

                if (hasImage) {

                    ListItem(
                        headlineContent = { Text("View Image") },
                        modifier = Modifier.clickable {
                            showSheet = false
                            showImageViewer = true
                        },
                        colors = ListItemDefaults.colors(
                            headlineColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )

                    ListItem(
                        headlineContent = {
                            Text(
                                text = "Clear Image",
                                color = MaterialTheme.colorScheme.error
                            )
                        },
                        modifier = Modifier.clickable {
                            showSheet = false
                            showClearConfirm = true
                        },
                        colors = ListItemDefaults.colors(
                            headlineColor = MaterialTheme.colorScheme.error
                        )
                    )
                }
            }
        }
    }

    // Camera (goes straight to the editor after taking the photo)
    if (showCamera) {
        PhotoCameraDialog(
            onDismiss = { showCamera = false },
            onPhotoTaken = { uri ->
                showCamera = false
                editingImageUri = uri
            }
        )
    }

    // Image Editor (opens after taking or choosing a photo, uploads on Done)
    editingImageUri?.let { uri ->
        ImageEditorDialog(
            imageUri = uri,
            onCancel = { editingImageUri = null },
            onDone = { editedUri ->
                editingImageUri = null
                selectedImageUri = editedUri
                scope.launch { onImageUrlChange(uriToMultipart(context, editedUri)) }
            }
        )
    }

    // Clear Image Confirmation
    if (showClearConfirm) {
        ConfirmDialog(
            text = "Are you sure to delete this image",
            onDismiss = { showClearConfirm = false },
            onConfirm = {
                showClearConfirm = false
                selectedImageUri = null
                onClear(imageUrl)
            }
        )
    }

    // Full Screen Image Viewer
    if (showImageViewer) {
        Dialog(
            onDismissRequest = { showImageViewer = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            val zoomState = rememberZoomState(maxScale = 5f)

            // Decode larger than the screen so the image stays sharp when zoomed in
            val viewerRequest = remember(selectedImageUri) {
                ImageRequest.Builder(context)
                    .data(selectedImageUri)
                    .size(MAX_VIEWER_DIMENSION)
                    .build()
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {

                AsyncImage(
                    model = viewerRequest,
                    contentDescription = null,
                    onSuccess = { zoomState.setContentSize(it.painter.intrinsicSize) },
                    modifier = Modifier
                        .fillMaxSize()
                        .zoomable(zoomState),
                    contentScale = ContentScale.Fit
                )

                IconButton(
                    onClick = { showImageViewer = false },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .statusBarsPadding()
                        .padding(16.dp)
                        // Keeps the arrow visible over light images when zoomed in
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }
        }
    }
}