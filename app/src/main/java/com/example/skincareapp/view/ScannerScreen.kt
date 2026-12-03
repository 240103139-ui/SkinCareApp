package com.example.skincareapp.view

import android.graphics.Bitmap
import android.net.Uri
import android.widget.ImageView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.camera.core.CameraSelector
import android.content.Context
import java.io.File
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.skincareapp.R

private val Green = Color(0xFF238367)
private val Cream = Color(0xFFFAFAF5)
private val LightGreen = Color(0xFFDCEBDD)

@Composable
fun ScannerScreen(
    onBack: () -> Unit,
    onProductChosen: (Int) -> Unit
) {
    var scanMode by remember { mutableStateOf("Ingredient list") }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var imageCapture by remember {
        mutableStateOf<ImageCapture?>(null)
    }

    var takingPhoto by remember {
        mutableStateOf(false)
    }
    var manualText by remember { mutableStateOf("") }
    var showManualInput by remember { mutableStateOf(false) }
    var ingredients by remember { mutableStateOf<List<String>>(emptyList()) }
    var showProductPicker by remember { mutableStateOf(false) }

    val context = LocalContext.current
    var lensFacing by remember {
        mutableIntStateOf(CameraSelector.LENS_FACING_BACK)
    }
    var showCamera by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraError = null
            showCamera = true
        } else {
            cameraError = "Camera permission denied"
        }
    }
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            photoUri = uri
            showCamera = false
            showProductPicker = true
        }
    }

    Scaffold(
        containerColor = Cream,
        topBar = {
            Surface(color = Color(0xFFF0F0EA)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .height(60.dp)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Green)
                    }
                    Text("Scan label", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
        ) {
            Text("Know what's inside.", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                "Capture a cosmetic label or enter its ingredients manually.",
                color = Color.Gray,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
            Spacer(Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth().height(310.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = LightGreen)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        showCamera -> {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row {
                                    TextButton(
                                        onClick = {
                                            showCamera = false
                                            imageCapture = null
                                        }
                                    ) {
                                        Text("Cancel")
                                    }

                                    TextButton(
                                        onClick = {
                                            imageCapture = null

                                            lensFacing =
                                                if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                                                    CameraSelector.LENS_FACING_FRONT
                                                } else {
                                                    CameraSelector.LENS_FACING_BACK
                                                }
                                        }
                                    ) {
                                        Text("Switch camera")
                                    }
                                }
                                CameraXPreview(
                                    lensFacing = lensFacing,
                                    onReady = { imageCapture = it },
                                    onError = { cameraError = it },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                )

                                Spacer(Modifier.height(10.dp))

                                Button(
                                    enabled = imageCapture != null && !takingPhoto,
                                    onClick = {
                                        val capture = imageCapture

                                        if (capture != null) {
                                            takingPhoto = true

                                            captureImage(
                                                context = context,
                                                capture = capture,
                                                onSaved = { uri ->
                                                    photoUri = uri
                                                    showCamera = false
                                                    imageCapture = null
                                                    takingPhoto = false
                                                },
                                                onError = { error ->
                                                    cameraError = error
                                                    takingPhoto = false
                                                }
                                            )
                                        }
                                    }
                                ) {
                                    Text(
                                        if (takingPhoto) "Capturing..."
                                        else "Take photo"
                                    )
                                }
                            }
                        }
                        photoUri != null -> AndroidView(
                            factory = { context ->
                                ImageView(context).apply {
                                    scaleType = ImageView.ScaleType.FIT_CENTER
                                }
                            },
                            update = { imageView -> imageView.setImageURI(photoUri) },
                            modifier = Modifier.fillMaxSize()
                        )
                        else -> Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(R.drawable.arencia),
                                contentDescription = "Example Arencia cosmetic product",
                                modifier = Modifier.fillMaxWidth().height(230.dp),
                                contentScale = ContentScale.Fit
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Sample cosmetic product",
                                fontSize = 13.sp,
                                color = Green,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            OutlinedButton(
                onClick = {
                    showCamera = false
                    imageCapture = null
                    photoUri = null
                    showProductPicker = true
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Try sample cosmetic", color = Green)
            }
            Text(
                "Demo mode: product identification is not automatic yet.",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(Modifier.height(18.dp))
            Spacer(Modifier.height(18.dp))

            cameraError?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )

                Spacer(Modifier.height(8.dp))
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (!showCamera && photoUri != null) {
                    TextButton(
                        onClick = {
                            imageCapture = null
                            photoUri = null
                            showCamera = true
                        }
                    ) {
                        Text("Retake photo")
                    }
                }
                listOf("Ingredient list", "Barcode").forEach { mode ->
                    FilterChip(
                        selected = scanMode == mode,
                        onClick = { scanMode = mode },
                        label = { Text(mode) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Green,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
            if (scanMode == "Barcode") {
                Text(
                    "Barcode recognition is not available yet.",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(20.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = { galleryLauncher.launch("image/*") },
                    modifier = Modifier.weight(1f).height(60.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Upload")
                }
                Button(
                    onClick = {
                        cameraError = null
                        imageCapture = null

                        if (
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                        ) {
                            showCamera = true
                        } else {
                            permissionLauncher.launch(
                                Manifest.permission.CAMERA
                            )
                        }
                    },
                    modifier = Modifier.weight(1f).height(60.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Green),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Camera")
                }
            }

            Spacer(Modifier.height(20.dp))
            TextButton(
                onClick = { showManualInput = !showManualInput },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Enter ingredients manually",
                    color = Green,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (showManualInput) {
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = manualText,
                    onValueChange = {
                        manualText = it
                        ingredients = emptyList()
                    },
                    label = { Text("Ingredients") },
                    placeholder = { Text("Water, Glycerin, Linalool") },
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        ingredients = manualText
                            .split(",", "\n")
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                    },
                    enabled = manualText.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Green)
                ) {
                    Text("Review ingredients")
                }
            }
            if (ingredients.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Green)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "${ingredients.size} ingredients entered",
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(12.dp))
                ingredients.forEach { ingredient ->
                    Text(
                        "• $ingredient",
                        modifier = Modifier.padding(vertical = 4.dp),
                        fontSize = 14.sp
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showProductPicker) {
        AlertDialog(
            onDismissRequest = { showProductPicker = false },
            title = { Text("Choose a demo product") },
            text = {
                Column {
                    Text(
                        "Photo recognition is not implemented yet. Choose a product to see its demo scan results.",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                    Spacer(Modifier.height(12.dp))
                    listOf(
                        1 to "Camomile Cleansing Oil",
                        2 to "Arencia Vitamin C Booster",
                        3 to "UNOVE Deep Damage Repair",
                        4 to "AESTURA ATOBARRIER365"
                    ).forEach { (id, name) ->
                        TextButton(
                            onClick = {
                                showProductPicker = false
                                onProductChosen(id)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(name, color = Green)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showProductPicker = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun CameraXPreview(
    lensFacing: Int,
    onReady: (ImageCapture) -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val previewView = remember(context) {
        PreviewView(context)
    }

    DisposableEffect(lifecycleOwner, lensFacing) {
        val future = ProcessCameraProvider.getInstance(context)
        var active = true

        future.addListener({
            if (active) {
                try {
                    val provider = future.get()

                    val preview = Preview.Builder()
                        .build()

                    preview.setSurfaceProvider(
                        previewView.surfaceProvider
                    )

                    val capture = ImageCapture.Builder()
                        .build()

                    provider.unbindAll()

                    val selector = CameraSelector.Builder()
                        .requireLensFacing(lensFacing)
                        .build()

                    provider.bindToLifecycle(
                        lifecycleOwner,
                        selector,
                        preview,
                        capture
                    )

                    onReady(capture)
                } catch (e: Exception) {
                    onError(e.message ?: "Camera unavailable")
                }
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            active = false

            if (future.isDone) {
                runCatching {
                    future.get().unbindAll()
                }
            }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}
private fun captureImage(
    context: Context,
    capture: ImageCapture,
    onSaved: (Uri) -> Unit,
    onError: (String) -> Unit
) {
    val file = File(
        context.cacheDir,
        "skin_${System.currentTimeMillis()}.jpg"
    )

    val options = ImageCapture.OutputFileOptions
        .Builder(file)
        .build()

    capture.takePicture(
        options,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {

            override fun onImageSaved(
                outputFileResults: ImageCapture.OutputFileResults
            ) {
                onSaved(Uri.fromFile(file))
            }

            override fun onError(
                exception: ImageCaptureException
            ) {
                file.delete()

                onError(
                    exception.message ?: "Photo capture failed"
                )
            }
        }
    )
}