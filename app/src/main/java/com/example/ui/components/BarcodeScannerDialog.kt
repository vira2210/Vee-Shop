package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.model.BarcodeScannerMode
import com.example.model.Product
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Gold400
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.Navy50
import com.example.ui.theme.Navy600
import com.example.ui.theme.Navy900
import com.example.ui.theme.Rose500
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate900
import com.example.util.formatRupiah
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode

@Composable
fun BarcodeScannerDialog(
    mode: BarcodeScannerMode,
    onBarcodeScanned: (String) -> Boolean,
    onOpenSimulator: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionRequestedOnce by remember { mutableStateOf(false) }
    var useFrontCamera by remember { mutableStateOf(false) }
    var isTorchOn by remember { mutableStateOf(false) }
    var manualCode by remember { mutableStateOf("") }
    var isProcessing by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        permissionRequestedOnce = true
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun playBeep() {
        runCatching {
            ToneGenerator(AudioManager.STREAM_MUSIC, 80).startTone(ToneGenerator.TONE_PROP_BEEP, 140)
        }
    }

    fun handleDetectedCode(raw: String) {
        val code = raw.trim()
        if (code.isEmpty() || isProcessing) return
        isProcessing = true
        playBeep()
        val shouldClose = onBarcodeScanned(code)
        if (shouldClose) {
            onDismiss()
        } else {
            isProcessing = false
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .clip(RoundedCornerShape(24.dp))
        ) {
            Column {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Navy600)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Gold400, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = Navy900,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (mode == BarcodeScannerMode.PRODUCT_ROW) "Scan Barcode Barang" else "Scan Barcode Kasir",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = if (mode == BarcodeScannerMode.PRODUCT_ROW) {
                                    "Arahkan kamera ke barcode kemasan produk"
                                } else {
                                    "Otomatis masuk ke keranjang saat terbaca"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = Gold400
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = Color.White
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Camera Viewfinder
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Slate900)
                            .border(2.dp, Navy600.copy(alpha = 0.3f), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (hasCameraPermission && cameraError == null) {
                            val cameraController = remember {
                                LifecycleCameraController(context).apply {
                                    setEnabledUseCases(CameraController.IMAGE_ANALYSIS)
                                }
                            }
                            val barcodeScanner = remember {
                                val options = BarcodeScannerOptions.Builder()
                                    .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
                                    .build()
                                BarcodeScanning.getClient(options)
                            }

                            LaunchedEffect(useFrontCamera) {
                                runCatching {
                                    cameraController.cameraSelector = if (useFrontCamera) {
                                        CameraSelector.DEFAULT_FRONT_CAMERA
                                    } else {
                                        CameraSelector.DEFAULT_BACK_CAMERA
                                    }
                                }.onFailure {
                                    cameraError = "Kamera tidak dapat dimulai pada perangkat ini."
                                }
                            }

                            LaunchedEffect(isTorchOn) {
                                runCatching {
                                    cameraController.enableTorch(isTorchOn)
                                }
                            }

                            DisposableEffect(lifecycleOwner) {
                                runCatching {
                                    cameraController.bindToLifecycle(lifecycleOwner)
                                    val mainExecutor = ContextCompat.getMainExecutor(context)
                                    cameraController.setImageAnalysisAnalyzer(
                                        mainExecutor,
                                        MlKitAnalyzer(
                                            listOf(barcodeScanner),
                                            CameraController.COORDINATE_SYSTEM_VIEW_REFERENCED,
                                            mainExecutor
                                        ) { result ->
                                            val list = result?.getValue(barcodeScanner)
                                            val firstVal = list?.firstOrNull()?.rawValue
                                            if (!firstVal.isNullOrBlank()) {
                                                handleDetectedCode(firstVal)
                                            }
                                        }
                                    )
                                }.onFailure {
                                    cameraError = "Kamera tidak tersedia atau sedang digunakan aplikasi lain."
                                }
                                onDispose {
                                    runCatching {
                                        cameraController.clearImageAnalysisAnalyzer()
                                        cameraController.unbind()
                                        barcodeScanner.close()
                                    }
                                }
                            }

                            AndroidView(
                                factory = { ctx ->
                                    PreviewView(ctx).apply {
                                        controller = cameraController
                                        scaleType = PreviewView.ScaleType.FILL_CENTER
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )

                            // Laser target overlay
                            val transition = rememberInfiniteTransition(label = "laser")
                            val laserFraction by transition.animateFloat(
                                initialValue = 0.15f,
                                targetValue = 0.85f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(1600),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "laserPos"
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.75f)
                                    .height(130.dp)
                                    .border(2.dp, Gold400, RoundedCornerShape(14.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp)
                                        .padding(top = (126 * laserFraction).dp)
                                        .height(2.5.dp)
                                        .background(Rose500)
                                )
                            }
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(20.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = null,
                                    tint = Gold400,
                                    modifier = Modifier.size(40.dp)
                                )
                                Text(
                                    text = cameraError ?: if (permissionRequestedOnce) {
                                        "Izin kamera diperlukan untuk memindai barcode secara langsung."
                                    } else {
                                        "Mempersiapkan kamera..."
                                    },
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = TextAlign.Center
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (!hasCameraPermission) {
                                        Button(
                                            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                                            colors = ButtonDefaults.buttonColors(containerColor = Emerald500),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Izinkan Kamera", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                    if (onOpenSimulator != null) {
                                        Button(
                                            onClick = {
                                                onDismiss()
                                                onOpenSimulator()
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Gold400,
                                                contentColor = Navy900
                                            ),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Simulasi Barcode", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Camera Controls Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { useFrontCamera = !useFrontCamera },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Cameraswitch, contentDescription = stringResource(R.string.cd_switch_camera), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (useFrontCamera) "Kamera Depan" else "Kamera Belakang", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { isTorchOn = !isTorchOn },
                            shape = RoundedCornerShape(12.dp),
                            colors = if (isTorchOn) ButtonDefaults.outlinedButtonColors(containerColor = Gold400.copy(alpha = 0.2f)) else ButtonDefaults.outlinedButtonColors()
                        ) {
                            Icon(
                                imageVector = if (isTorchOn) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff,
                                contentDescription = stringResource(R.string.cd_flashlight),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Flash", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    // Manual Barcode Entry
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = manualCode,
                            onValueChange = { manualCode = it },
                            placeholder = { Text("Atau ketik kode barcode manual...", style = MaterialTheme.typography.bodySmall) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = {
                                if (manualCode.isNotBlank()) handleDetectedCode(manualCode)
                            }),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("manual_barcode_input")
                        )
                        Button(
                            onClick = { if (manualCode.isNotBlank()) handleDetectedCode(manualCode) },
                            colors = ButtonDefaults.buttonColors(containerColor = Navy600),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("manual_barcode_ok_button")
                        ) {
                            Text("OK", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BarcodeSimulatorDialog(
    products: List<Product>,
    onSimulateScan: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val entries = remember(products) {
        buildList {
            products.forEach { prod ->
                prod.barcodes.forEach { b ->
                    if (b.code.isNotBlank()) {
                        add(Triple(prod, b.variant.trim(), b.code.trim()))
                    }
                }
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = Navy600)
                        Spacer(Modifier.width(8.dp))
                        Text("Simulasi Scan Barcode", style = MaterialTheme.typography.titleMedium, color = Navy600)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close))
                    }
                }
                Text(
                    text = "Ketuk salah satu barcode produk di bawah untuk mensimulasikan scan:",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate500
                )
                Spacer(Modifier.height(12.dp))
                if (entries.isEmpty()) {
                    Text(
                        text = "Belum ada kode barcode yang terdaftar pada produk.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.heightIn(max = 320.dp)
                    ) {
                        items(entries) { (prod, variant, code) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Slate100)
                                    .border(1.dp, Slate200, RoundedCornerShape(14.dp))
                                    .clickable {
                                        onSimulateScan(code)
                                        onDismiss()
                                    }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (variant.isNotBlank()) "${prod.name} ($variant)" else prod.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Slate900
                                    )
                                    Text(
                                        text = code,
                                        fontFamily = MonoFontFamily,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate500
                                    )
                                }
                                Surface(
                                    color = Navy600,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = formatRupiah(prod.sellPrice),
                                        color = Gold400,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
