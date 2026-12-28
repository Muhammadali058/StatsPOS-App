package com.graphees.statspos.presentation.ui.components.barcode

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.util.Log
import android.util.Size
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.TorchState
import androidx.camera.core.UseCaseGroup
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.doOnLayout
import androidx.lifecycle.Observer
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.graphees.statspos.presentation.ui.components.others.AppButton
import java.util.concurrent.Executors

@Composable
fun BarcodeScannerDialog(
    onDismiss: () -> Unit,
    onScanned: (String) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(Modifier.fillMaxSize()) {
            BarcodeScanRoute(
                onScanned = onScanned
            )
            // Placed here so it is also available when the camera can't be used
            CloseButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(16.dp)
            )
        }
    }
}

@Composable
private fun BarcodeScanRoute(
    onScanned: (String) -> Unit
) {
    val context = LocalContext.current
    val activity = LocalActivity.current

    var permissionGranted by remember { mutableStateOf(hasCameraPermission(context)) }
    var needsSettings by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted
        // Android no longer shows the permission popup, so only the settings can help
        needsSettings = !granted && activity != null &&
                !ActivityCompat.shouldShowRequestPermissionRationale(
                    activity,
                    Manifest.permission.CAMERA
                )
    }

    // The permission may have been allowed in the settings
    LifecycleResumeEffect(Unit) {
        permissionGranted = hasCameraPermission(context)
        onPauseOrDispose { }
    }

    LaunchedEffect(Unit) {
        if (!permissionGranted) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (permissionGranted) {
        BarcodeScannerScreen(onResult = onScanned)
    } else {
        CameraPermissionScreen(
            needsSettings = needsSettings,
            onAllowClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
            onSettingsClick = { openAppSettings(context) }
        )
    }
}

private fun hasCameraPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED

private fun openAppSettings(context: Context) {
    context.startActivity(
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        )
    )
}

@Composable
private fun CameraPermissionScreen(
    needsSettings: Boolean,
    onAllowClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Surface(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Camera permission required",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = if (needsSettings) {
                    "To scan barcodes, open settings, tap Permissions and allow the camera."
                } else {
                    "The camera is used to scan product barcodes."
                },
                textAlign = TextAlign.Center
            )
            if (needsSettings) {
                AppButton(text = "Open settings", onClick = onSettingsClick)
            } else {
                AppButton(text = "Allow camera", onClick = onAllowClick)
            }
        }
    }
}

@Composable
private fun BarcodeScannerScreen(
    onResult: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var cameraFailed by remember { mutableStateOf(false) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    val currentOnResult by rememberUpdatedState(onResult)
    val previewView = remember { PreviewView(context) }

    DisposableEffect(lifecycleOwner) {
        val analysisExecutor = Executors.newSingleThreadExecutor()
        val analyzer = BarcodeAnalyzer { barcode ->
            playScanFeedback(context)
            currentOnResult(barcode) // closes scanner
        }

        val preview = Preview.Builder().build().apply {
            setSurfaceProvider(previewView.surfaceProvider)
        }

        val resolutionSelector = ResolutionSelector.Builder()
            .setAspectRatioStrategy(AspectRatioStrategy.RATIO_16_9_FALLBACK_AUTO_STRATEGY)
            .setResolutionStrategy(
                ResolutionStrategy(
                    Size(1280, 720),
                    ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                )
            )
            .build()

        val imageAnalysis = ImageAnalysis.Builder()
            .setResolutionSelector(resolutionSelector)
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .apply {
                setAnalyzer(analysisExecutor, analyzer)
            }

        var disposed = false
        var cameraProvider: ProcessCameraProvider? = null

        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            // The view port is only known once the preview has a size
            previewView.doOnLayout {
                // The dialog may already be closed by the time the camera is ready
                if (!disposed) {
                    try {
                        val provider = cameraProviderFuture.get()
                        cameraProvider = provider

                        // Makes the analyzed image match what is visible in the preview
                        val useCases = UseCaseGroup.Builder()
                            .addUseCase(preview)
                            .addUseCase(imageAnalysis)
                            .apply { previewView.viewPort?.let { setViewPort(it) } }
                            .build()

                        provider.unbindAll()
                        camera = provider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            useCases
                        )
                    } catch (e: Exception) {
                        // e.g. no back camera, or CameraX failed to initialize
                        Log.e("BarcodeScanner", "Unable to start camera", e)
                        cameraFailed = true
                    }
                }
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            disposed = true
            camera = null
            imageAnalysis.clearAnalyzer()
            cameraProvider?.unbind(preview, imageAnalysis)
            analyzer.close()
            analysisExecutor.shutdown()
        }
    }

    if (cameraFailed) {
        Surface(Modifier.fillMaxSize()) {
            Box(contentAlignment = Alignment.Center) {
                Text("Camera not available")
            }
        }
    } else {
        Box(Modifier.fillMaxSize()) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { previewView }
            )
            ScanBoxOverlay()
            camera?.takeIf { it.cameraInfo.hasFlashUnit() }?.let {
                FlashlightButton(
                    camera = it,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(16.dp)
                )
            }
            Text(
                text = "Place the barcode inside the box",
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 32.dp)
            )
        }
    }
}

@Composable
private fun CloseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = Color.Black.copy(alpha = 0.5f),
            contentColor = Color.White
        )
    ) {
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close scanner"
        )
    }
}

@Composable
private fun FlashlightButton(
    camera: Camera,
    modifier: Modifier = Modifier
) {
    var isOn by remember { mutableStateOf(false) }

    // Follow the camera's own state, as the light also goes off when the app is in the background
    DisposableEffect(camera) {
        val torchState = camera.cameraInfo.torchState
        val observer = Observer<Int> { isOn = it == TorchState.ON }
        torchState.observeForever(observer)
        onDispose { torchState.removeObserver(observer) }
    }

    IconButton(
        onClick = { camera.cameraControl.enableTorch(!isOn) },
        modifier = modifier,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = if (isOn) Color.White else Color.Black.copy(alpha = 0.5f),
            contentColor = if (isOn) Color.Black else Color.White
        )
    ) {
        Icon(
            imageVector = if (isOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
            contentDescription = if (isOn) "Turn flashlight off" else "Turn flashlight on"
        )
    }
}

@Composable
private fun ScanBoxOverlay() {
    Canvas(Modifier.fillMaxSize()) {
        val box = RoundRect(scanBoxIn(size.toRect()), CornerRadius(12.dp.toPx()))
        val boxPath = Path().apply { addRoundRect(box) }

        clipPath(boxPath, clipOp = ClipOp.Difference) {
            drawRect(Color.Black.copy(alpha = 0.5f))
        }
        drawPath(boxPath, Color.White, style = Stroke(width = 3.dp.toPx()))
    }
}
