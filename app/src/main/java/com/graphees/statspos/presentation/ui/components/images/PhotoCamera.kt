package com.graphees.statspos.presentation.ui.components.images

import android.content.Context
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.TorchState
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.Observer
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.io.File

/**
 * Full screen camera that returns the photo as soon as it is taken, without the
 * "OK / Retry" step of the phone's camera app. Needs the camera permission.
 */
@Composable
fun PhotoCameraDialog(
    onDismiss: () -> Unit,
    onPhotoTaken: (Uri) -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .safeDrawingPadding()
        ) {
            PhotoCamera(onPhotoTaken)

            // Placed here so it is also available when the camera can't be used
            CameraButton(
                icon = Icons.Default.Close,
                label = "Close camera",
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
            )
        }
    }
}

@Composable
private fun PhotoCamera(onPhotoTaken: (Uri) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnPhotoTaken by rememberUpdatedState(onPhotoTaken)

    var cameras by remember { mutableStateOf(emptyList<CameraSelector>()) }
    var selectedCamera by remember { mutableStateOf<CameraSelector?>(null) }
    var camerasWithFlash by remember { mutableStateOf(emptyList<CameraSelector>()) }
    var cameraFailed by remember { mutableStateOf(false) }
    var isFlashOn by remember { mutableStateOf(false) }
    var isCapturing by remember { mutableStateOf(false) }

    // The controller also provides tap to focus and pinch to zoom
    val controller = remember {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(CameraController.IMAGE_CAPTURE)
        }
    }

    DisposableEffect(lifecycleOwner) {
        var disposed = false
        controller.initializationFuture.addListener({
            // The dialog may already be closed by the time the camera is ready
            if (!disposed) {
                try {
                    controller.initializationFuture.get()
                    cameras = listOf(
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    ).filter { controller.hasCamera(it) }
                    // Already initialized by the controller, so this doesn't wait
                    val provider = ProcessCameraProvider.getInstance(context).get()
                    camerasWithFlash = cameras.filter { provider.getCameraInfo(it).hasFlashUnit() }

                    val camera = cameras.first()
                    controller.cameraSelector = camera
                    controller.bindToLifecycle(lifecycleOwner)
                    selectedCamera = camera
                } catch (e: Exception) {
                    // e.g. no camera, or CameraX failed to initialize
                    Log.e("PhotoCamera", "Unable to start camera", e)
                    cameraFailed = true
                }
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            disposed = true
            controller.unbind()
        }
    }

    // Follow the camera's own state, as the light also goes off when the app is in the background
    DisposableEffect(controller) {
        val observer = Observer<Int> { isFlashOn = it == TorchState.ON }
        controller.torchState.observeForever(observer)
        onDispose { controller.torchState.removeObserver(observer) }
    }

    fun takePhoto() {
        if (isCapturing || selectedCamera == null) return
        isCapturing = true

        val file = File(context.cacheDir, "camera_${System.currentTimeMillis()}.jpg")
        controller.takePicture(
            ImageCapture.OutputFileOptions.Builder(file).build(),
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(results: ImageCapture.OutputFileResults) {
                    isCapturing = false
                    currentOnPhotoTaken(photoUri(context, file))
                }

                override fun onError(e: ImageCaptureException) {
                    Log.e("PhotoCamera", "Unable to take photo", e)
                    isCapturing = false
                    Toast.makeText(context, "Unable to take photo", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    Box(Modifier.fillMaxSize()) {
        if (cameraFailed) {
            Text(
                text = "Camera not available",
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )
            return@Box
        }

        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = {
                PreviewView(it).apply {
                    // Shows the whole photo, so nothing is captured that wasn't visible
                    scaleType = PreviewView.ScaleType.FIT_CENTER
                    this.controller = controller
                }
            }
        )

        if (selectedCamera in camerasWithFlash) {
            CameraButton(
                icon = if (isFlashOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                label = if (isFlashOn) "Turn flashlight off" else "Turn flashlight on",
                onClick = { controller.enableTorch(!isFlashOn) },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            )
        }

        ShutterButton(
            isCapturing = isCapturing,
            onClick = ::takePhoto,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
        )

        if (cameras.size > 1) {
            CameraButton(
                icon = Icons.Default.Cameraswitch,
                label = "Switch camera",
                enabled = !isCapturing,
                onClick = {
                    val next = cameras.first { it != selectedCamera }
                    controller.enableTorch(false)
                    controller.cameraSelector = next
                    selectedCamera = next
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 32.dp, bottom = 44.dp)
            )
        }
    }
}

@Composable
private fun ShutterButton(
    isCapturing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(72.dp)
            .border(4.dp, Color.White, CircleShape)
            .padding(8.dp)
            .clip(CircleShape)
            .background(if (isCapturing) Color.Gray else Color.White)
            .clickable(enabled = !isCapturing, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Take photo" },
        contentAlignment = Alignment.Center
    ) {
        if (isCapturing) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(32.dp))
        }
    }
}

@Composable
private fun CameraButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = Color.Black.copy(alpha = 0.5f),
            contentColor = Color.White
        )
    ) {
        Icon(imageVector = icon, contentDescription = label)
    }
}

private fun photoUri(context: Context, file: File): Uri =
    FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
