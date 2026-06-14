package com.example.a216675_wan_project2.screens

import android.Manifest
import android.util.Log
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.a216675_wan_project2.data.*
import com.example.a216675_wan_project2.navigation.Routes
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

private fun getCalories(nutriments: Nutriments?): Int {
    if (nutriments == null) return 0
    nutriments.energy_kcal_100g?.let { if (it > 0) return it.toInt() }
    nutriments.energyKcal100g?.let { if (it > 0) return it.toInt() }
    nutriments.energy_100g?.let { if (it > 0) return (it / 4.184f).toInt() }
    return 0
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun BarcodeScanScreen(navController: NavController, vm: VitalTrackViewModel) {

    val cameraPermission = rememberPermissionState(Manifest.permission.CAMERA)
    val scanState = vm.scanState
    var scannedBarcode by remember { mutableStateOf("") }
    var showResultDialog by remember { mutableStateOf(false) }
    var scanningEnabled by remember { mutableStateOf(true) }

    LaunchedEffect(scanState) {
        if (scanState is ScanState.Success || scanState is ScanState.NotFound || scanState is ScanState.Error) {
            showResultDialog = true
            scanningEnabled = false
        }
    }

    LaunchedEffect(Unit) {
        if (!cameraPermission.status.isGranted) {
            cameraPermission.launchPermissionRequest()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {

        if (cameraPermission.status.isGranted) {
            CameraPreview(
                scanningEnabled = scanningEnabled,
                onBarcodeDetected = { barcode ->
                    if (scanningEnabled && barcode.isNotEmpty()) {
                        scannedBarcode = barcode
                        scanningEnabled = false
                        vm.lookupBarcode(barcode)
                    }
                }
            )
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null,
                    tint = Color.White, modifier = Modifier.size(64.dp))
                Spacer(Modifier.height(16.dp))
                Text("Camera permission is required to scan barcodes.",
                    color = Color.White, textAlign = TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { cameraPermission.launchPermissionRequest() }) {
                    Text("Grant Permission")
                }
            }
        }

        // ── Top bar overlay ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.5f))
                .padding(top = 48.dp, bottom = 16.dp, start = 16.dp, end = 16.dp)
                .align(Alignment.TopCenter)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp).clickable {
                        vm.resetScanState()
                        navController.popBackStack()
                    })
                Spacer(Modifier.width(16.dp))
                Text("Scan Food",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        // ── Scan frame overlay ──
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .border(3.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
            )
            Spacer(Modifier.height(24.dp))
            Text(
                if (scanState is ScanState.Loading) "Looking up product..."
                else "Point camera at a food barcode",
                color = Color.White,
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )
            if (scanState is ScanState.Loading) {
                Spacer(Modifier.height(12.dp))
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }


             Spacer(Modifier.height(24.dp))
             Button(
                 onClick = {
                     scanningEnabled = false
                     scannedBarcode = "9556191061401"
                     vm.lookupBarcode("9556191061401")
                 },
                 colors = ButtonDefaults.buttonColors(
                     containerColor = Color.White.copy(alpha = 0.25f)
                 ),
                 shape = RoundedCornerShape(50)
             ) {
                 Text("🧪 Test Scan (Campbels)", color = Color.White)
             }

        }

    } // ── END Box ──

    // ── Result Dialog ──
    if (showResultDialog) {
        when (val state = scanState) {
            is ScanState.Success -> {
                val product = state.product.product
                val name = product?.product_name ?: "Unknown Product"
                val brand = product?.brands ?: ""
                val calories = getCalories(product?.nutriments)
                val protein = product?.nutriments?.proteins_100g ?: 0f
                val carbs = product?.nutriments?.carbohydrates_100g ?: 0f
                val fat = product?.nutriments?.fat_100g ?: 0f

                AlertDialog(
                    onDismissRequest = {
                        showResultDialog = false
                        scanningEnabled = true
                        vm.resetScanState()
                    },
                    containerColor = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(20.dp),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Product Found!",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface)
                                if (brand.isNotEmpty()) {
                                    Text(brand,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    },
                    text = {
                        Column {
                            Text(name,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(16.dp))
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("Per 100g",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceAround
                                    ) {
                                        NutrientChip("Calories", "$calories kcal")
                                        NutrientChip("Protein", "${String.format("%.1f", protein)}g")
                                        NutrientChip("Carbs", "${String.format("%.1f", carbs)}g")
                                        NutrientChip("Fat", "${String.format("%.1f", fat)}g")
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text("Barcode: $scannedBarcode",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                vm.saveFoodToLog(
                                    FoodLogEntity(
                                        name = name,
                                        brand = brand,
                                        calories = calories,
                                        protein = protein,
                                        carbs = carbs,
                                        fat = fat,
                                        barcode = scannedBarcode
                                    )
                                )
                                showResultDialog = false
                                vm.resetScanState()
                                navController.navigate(Routes.FOOD_LOG)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(50)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary)
                            Spacer(Modifier.width(6.dp))
                            Text("Add to Food Log",
                                color = MaterialTheme.colorScheme.onPrimary)
                        }
                    },
                    dismissButton = {
                        Column {
                            OutlinedButton(
                                onClick = {
                                    vm.shareToFirestore(
                                        name = name,
                                        brand = brand,
                                        calories = calories,
                                        protein = protein,
                                        carbs = carbs,
                                        fat = fat,
                                        barcode = scannedBarcode
                                    )
                                    showResultDialog = false
                                    vm.resetScanState()
                                    navController.navigate(Routes.COMMUNITY)
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null,
                                    modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share to Community")
                            }
                            Spacer(Modifier.height(8.dp))
                            TextButton(
                                onClick = {
                                    showResultDialog = false
                                    scanningEnabled = true
                                    vm.resetScanState()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Scan Again")
                            }
                        }
                    }
                ) // ── END AlertDialog Success ──
            }

            is ScanState.NotFound -> {
                AlertDialog(
                    onDismissRequest = {
                        showResultDialog = false
                        scanningEnabled = true
                        vm.resetScanState()
                    },
                    containerColor = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(20.dp),
                    title = { Text("Product Not Found") },
                    text = {
                        Text("This barcode ($scannedBarcode) was not found in the Open Food Facts database. Try another food product.")
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            showResultDialog = false
                            scanningEnabled = true
                            vm.resetScanState()
                        }) { Text("Try Again") }
                    }
                )
            }

            is ScanState.Error -> {
                AlertDialog(
                    onDismissRequest = {
                        showResultDialog = false
                        scanningEnabled = true
                        vm.resetScanState()
                    },
                    containerColor = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(20.dp),
                    title = { Text("Error") },
                    text = {
                        Text("Could not fetch product data. Check your internet connection.\n\n${state.message}")
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            showResultDialog = false
                            scanningEnabled = true
                            vm.resetScanState()
                        }) { Text("OK") }
                    }
                )
            }

            else -> {}
        }
    }
}

@Composable
private fun NutrientChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold)
        Text(label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}

@androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
@Composable
fun CameraPreview(
    scanningEnabled: Boolean,
    onBarcodeDetected: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    var hasDetected by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { cameraExecutor.shutdown() }
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val barcodeScanner = BarcodeScanning.getClient()
                val imageAnalyzer = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { analysis ->
                        analysis.setAnalyzer(cameraExecutor) { imageProxy ->
                            if (!scanningEnabled || hasDetected) {
                                imageProxy.close()
                                return@setAnalyzer
                            }
                            val mediaImage = imageProxy.image
                            if (mediaImage != null) {
                                val image = InputImage.fromMediaImage(
                                    mediaImage,
                                    imageProxy.imageInfo.rotationDegrees
                                )
                                barcodeScanner.process(image)
                                    .addOnSuccessListener { barcodes ->
                                        val barcode = barcodes.firstOrNull {
                                            it.format != Barcode.FORMAT_QR_CODE &&
                                                    it.rawValue != null
                                        }
                                        if (barcode != null && !hasDetected) {
                                            hasDetected = true
                                            onBarcodeDetected(barcode.rawValue!!)
                                        }
                                    }
                                    .addOnFailureListener {
                                        Log.e("Barcode", "Scan failed: ${it.message}")
                                    }
                                    .addOnCompleteListener {
                                        imageProxy.close()
                                    }
                            } else {
                                imageProxy.close()
                            }
                        }
                    }
                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageAnalyzer
                    )
                } catch (e: Exception) {
                    Log.e("CameraX", "Binding failed: ${e.message}")
                }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        },
        update = { _ ->
            if (!scanningEnabled) hasDetected = false
        }
    )
}