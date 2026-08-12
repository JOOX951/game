package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.SlateCardBackground
import com.example.ui.theme.SlateDarkBackground
import com.example.ui.theme.TextMutedSecondary
import com.example.ui.theme.TextWhitePrimary
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.File
import java.util.concurrent.Executors

@Composable
fun CameraViewfinder(
    onTextExtracted: (String) -> Unit,
    onManualInputRequested: () -> Unit,
    autoOcrEnhancement: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.CAMERA
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }

    var isProcessing by remember { mutableStateOf(false) }
    var torchEnabled by remember { mutableStateOf(false) }
    var imageCapture: ImageCapture? by remember { mutableStateOf(null) }
    var activeCamera: Camera? by remember { mutableStateOf(null) }

    LaunchedEffect(torchEnabled, activeCamera) {
        try {
            activeCamera?.cameraControl?.enableTorch(torchEnabled)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Gallery picker launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            isProcessing = true
            processImageUri(context, uri, autoOcrEnhancement) { text ->
                isProcessing = false
                onTextExtracted(text)
            }
        }
    }

    if (!hasCameraPermission) {
        // Permission Priming View
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.CameraAlt,
                contentDescription = null,
                tint = NeonEmerald,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Camera Permission Needed",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhitePrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "GameSense uses your phone camera exclusively to scan in-game error popups and crash messages on your monitor or TV.",
                fontSize = 14.sp,
                color = TextMutedSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { permissionLauncher.launch(android.Manifest.permission.CAMERA) },
                colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("grant_camera_perm_btn")
            ) {
                Text("Grant Camera Access", color = Color.Black, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { galleryLauncher.launch("image/*") },
                colors = ButtonDefaults.buttonColors(containerColor = SlateCardBackground),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("pick_gallery_perm_btn")
            ) {
                Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = CyberCyan)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Select Screenshot from Gallery", color = TextWhitePrimary)
            }
        }
        return
    }

    Box(modifier = modifier.fillMaxSize().background(SlateDarkBackground)) {
        // Live Camera Preview
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    val capture = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build()

                    imageCapture = capture
                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                    try {
                        cameraProvider.unbindAll()
                        val camera = cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            preview,
                            capture
                        )
                        activeCamera = camera
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }, ContextCompat.getMainExecutor(ctx))
                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        val overlayColor = NeonEmerald

        // Target Overlay Frame
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            val frameWidth = width * 0.85f
            val frameHeight = height * 0.40f

            val left = (width - frameWidth) / 2f
            val top = (height - frameHeight) / 2.5f

            // Dashed frame border
            drawRoundRect(
                color = overlayColor,
                topLeft = Offset(left, top),
                size = Size(frameWidth, frameHeight),
                cornerRadius = CornerRadius(16.dp.toPx()),
                style = Stroke(
                    width = 3.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(30f, 15f), 0f)
                )
            )
        }

        // Viewfinder Instructions Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, start = 16.dp, end = 16.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(SlateCardBackground.copy(alpha = 0.85f))
                .padding(12.dp)
                .align(Alignment.TopCenter)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "ALIGN ERROR MESSAGE IN FRAME",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeonEmerald,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Point camera at your monitor, console screen, or crash dialog box.",
                    fontSize = 12.sp,
                    color = TextMutedSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Control Toolbar at bottom
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp, start = 16.dp, end = 16.dp)
                .align(Alignment.BottomCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isProcessing) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(SlateCardBackground)
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            color = NeonEmerald,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Extracting Error Text...",
                            color = TextWhitePrimary,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Torch Button
                    IconButton(
                        onClick = { torchEnabled = !torchEnabled },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(SlateCardBackground.copy(alpha = 0.9f))
                    ) {
                        Icon(
                            imageVector = if (torchEnabled) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                            contentDescription = "Flashlight",
                            tint = if (torchEnabled) CyberCyan else TextWhitePrimary
                        )
                    }

                    // Main Capture Trigger Button
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(NeonEmerald)
                            .border(4.dp, Color.White, CircleShape)
                            .clip(CircleShape)
                            .testTag("camera_capture_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = {
                                val capture = imageCapture ?: return@IconButton
                                isProcessing = true
                                capturePhotoAndExtractText(context, capture, autoOcrEnhancement) { extractedText ->
                                    isProcessing = false
                                    onTextExtracted(extractedText)
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CameraAlt,
                                contentDescription = "Capture Error Photo",
                                tint = Color.Black,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    // Gallery Screenshot Picker
                    IconButton(
                        onClick = { galleryLauncher.launch("image/*") },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(SlateCardBackground.copy(alpha = 0.9f))
                            .testTag("camera_gallery_picker_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PhotoLibrary,
                            contentDescription = "Upload Screenshot",
                            tint = CyberCyan
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Manual Text Fallback Option
                Text(
                    text = "Can't snap photo? Type error manually",
                    fontSize = 12.sp,
                    color = NeonEmerald,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SlateCardBackground.copy(alpha = 0.8f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("manual_text_input_link")
                )
            }
        }
    }
}

private fun capturePhotoAndExtractText(
    context: Context,
    imageCapture: ImageCapture,
    autoOcrEnhancement: Boolean,
    onResult: (String) -> Unit
) {
    val photoFile = File(context.cacheMemoryDir(), "scan_${System.currentTimeMillis()}.jpg")
    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

    imageCapture.takePicture(
        outputOptions,
        Executors.newSingleThreadExecutor(),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                val bitmap = BitmapFactory.decodeFile(photoFile.absolutePath)
                if (bitmap != null) {
                    processBitmapWithGuideCrop(bitmap, autoOcrEnhancement, onResult)
                } else {
                    onResult("")
                }
            }

            override fun onError(exc: ImageCaptureException) {
                exc.printStackTrace()
                onResult("")
            }
        }
    )
}

private fun processImageUri(context: Context, uri: Uri, autoOcrEnhancement: Boolean, onResult: (String) -> Unit) {
    try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        if (bitmap != null) {
            processBitmapWithGuideCrop(bitmap, autoOcrEnhancement, onResult)
        } else {
            onResult("")
        }
    } catch (e: Exception) {
        e.printStackTrace()
        onResult("")
    }
}

private fun processBitmapWithGuideCrop(
    fullBitmap: Bitmap,
    autoOcrEnhancement: Boolean,
    onResult: (String) -> Unit
) {
    val cropped = cropToGuideFrame(fullBitmap)
    val processed = if (autoOcrEnhancement) enhanceForOcr(cropped) else cropped

    runMlKitTextRecognizer(processed) { result ->
        if (result.isNotBlank()) {
            onResult(result)
        } else {
            // Fallback to full bitmap if cropped region returned empty text
            val fallbackFull = if (autoOcrEnhancement) enhanceForOcr(fullBitmap) else fullBitmap
            runMlKitTextRecognizer(fallbackFull, onResult)
        }
    }
}

private fun cropToGuideFrame(bitmap: Bitmap): Bitmap {
    val width = bitmap.width
    val height = bitmap.height
    val cropW = (width * 0.85f).toInt().coerceIn(1, width)
    val cropH = (height * 0.40f).toInt().coerceIn(1, height)
    val cropX = ((width - cropW) / 2).coerceIn(0, width - cropW)
    val cropY = ((height - cropH) / 2.5f).toInt().coerceIn(0, height - cropH)
    return try {
        Bitmap.createBitmap(bitmap, cropX, cropY, cropW, cropH)
    } catch (e: Exception) {
        bitmap
    }
}

private fun enhanceForOcr(bitmap: Bitmap): Bitmap {
    return try {
        val width = bitmap.width
        val height = bitmap.height
        val enhanced = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(enhanced)
        val paint = android.graphics.Paint()

        val colorMatrix = android.graphics.ColorMatrix()
        colorMatrix.setSaturation(0f) // convert to grayscale

        val contrast = 1.5f
        val translate = (-0.5f * contrast + 0.5f) * 255f
        val contrastMatrix = android.graphics.ColorMatrix(floatArrayOf(
            contrast, 0f, 0f, 0f, translate,
            0f, contrast, 0f, 0f, translate,
            0f, 0f, contrast, 0f, translate,
            0f, 0f, 0f, 1f, 0f
        ))
        colorMatrix.postConcat(contrastMatrix)
        paint.colorFilter = android.graphics.ColorMatrixColorFilter(colorMatrix)
        canvas.drawBitmap(bitmap, 0f, 0f, paint)
        enhanced
    } catch (e: Exception) {
        bitmap
    }
}

private fun runMlKitTextRecognizer(bitmap: Bitmap, onResult: (String) -> Unit) {
    val image = InputImage.fromBitmap(bitmap, 0)
    val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    recognizer.process(image)
        .addOnSuccessListener { visionText ->
            onResult(visionText.text)
        }
        .addOnFailureListener { e ->
            e.printStackTrace()
            onResult("")
        }
}

private fun Context.cacheMemoryDir(): File {
    val dir = File(cacheDir, "scans")
    if (!dir.exists()) dir.mkdirs()
    return dir
}
