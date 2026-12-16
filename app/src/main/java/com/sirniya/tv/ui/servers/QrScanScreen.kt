package com.sirniya.tv.ui.servers

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size as ComposeSize
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.sirniya.tv.SirNiyaApp
import com.sirniya.tv.domain.model.M3uServer
import com.sirniya.tv.domain.model.QrServerParser
import com.sirniya.tv.domain.model.ServerProfile
import com.sirniya.tv.domain.model.StalkerServer
import com.sirniya.tv.domain.model.XtreamServer
import com.sirniya.tv.domain.model.type
import com.sirniya.tv.ui.i18n.t
import com.sirniya.tv.ui.i18n.tf
import com.sirniya.tv.ui.theme.AccentOrange
import com.sirniya.tv.ui.theme.NightBlack
import com.sirniya.tv.ui.theme.Surface1
import com.sirniya.tv.ui.theme.TextSoft
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resumeWithException

/**
 * Ajout d'un serveur par code QR : scan caméra ou import d'une image.
 * Le contenu est converti en serveur Xtream / Stalker / M3U via [QrServerParser].
 */
@Composable
fun QrScanScreen(
    onBack: () -> Unit,
    onDone: () -> Unit,
    onManual: () -> Unit,
) {
    val context = LocalContext.current
    val container = (context.applicationContext as SirNiyaApp).container
    val scope = rememberCoroutineScope()

    val hasCamera = remember {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    }
    var permissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var askedOnce by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var scanError by remember { mutableStateOf<String?>(null) }
    var galleryLoading by remember { mutableStateOf(false) }
    var parsed by remember { mutableStateOf<ServerProfile?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted
        askedOnce = true
        if (!granted) cameraError = t("Accès caméra refusé. Utilisez « Choisir une image ».")
    }

    fun accept(text: String) {
        if (parsed != null) return
        QrServerParser.parse(text).fold(
            onSuccess = { parsed = it; scanError = null },
            onFailure = { scanError = it.message ?: t("Code QR illisible.") },
        )
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            galleryLoading = true
            scanError = null
            val result = withContext(Dispatchers.IO) {
                runCatching { readQrFromImage(context, uri) }
            }
            galleryLoading = false
            result.fold(
                onSuccess = { value ->
                    if (value.isNullOrBlank()) scanError = t("Aucun code QR détecté dans cette image.")
                    else accept(value)
                },
                onFailure = { scanError = tf("Image illisible : %s", it.message ?: "erreur inconnue") },
            )
        }
    }

    LaunchedEffect(Unit) {
        if (hasCamera && !permissionGranted && !askedOnce) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val cameraActive = hasCamera && permissionGranted && parsed == null

    Column(
        Modifier
            .fillMaxSize()
            .background(NightBlack)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 12.dp, end = 20.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) { Text(t("← Retour")) }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(t("Ajouter par code QR"), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(
                    t("Scannez le QR fourni par votre fournisseur IPTV"),
                    color = TextSoft,
                    fontSize = 12.sp,
                )
            }
        }

        Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 20.dp)) {
            if (cameraActive) {
                CameraQrPreview(
                    onDecoded = { accept(it) },
                    onError = { cameraError = it },
                    modifier = Modifier.fillMaxSize(),
                )
                ScanReticle()
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 18.dp)
                        .background(Color(0xAA080604), RoundedCornerShape(20.dp))
                        .padding(horizontal = 18.dp, vertical = 9.dp),
                ) {
                    Text(t("Placez le code QR dans le cadre"), color = Color.White, fontSize = 13.sp)
                }
            } else {
                Column(
                    Modifier.fillMaxSize().padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text("▣", color = AccentOrange, fontSize = 54.sp)
                    Spacer(Modifier.height(14.dp))
                    Text(
                        if (!hasCamera) t("Aucune caméra détectée sur cet appareil.")
                        else t("Autorisez la caméra pour scanner un code QR."),
                        color = Color.White,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        t("Vous pouvez aussi importer une capture d'écran ou une photo du code."),
                        color = TextSoft,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                    )
                    if (hasCamera && !permissionGranted) {
                        Spacer(Modifier.height(18.dp))
                        Button(onClick = {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        }) { Text(t("Autoriser la caméra")) }
                    }
                    Spacer(Modifier.height(22.dp))
                    OutlinedButton(
                        enabled = !galleryLoading,
                        onClick = { galleryLauncher.launch("image/*") },
                    ) {
                        if (galleryLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.width(18.dp).height(18.dp),
                                strokeWidth = 2.dp,
                                color = AccentOrange,
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(t("Analyse…"))
                        } else {
                            Text(t("Choisir une image"))
                        }
                    }
                }
            }
        }

        if (galleryLoading && cameraActive) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.width(16.dp).height(16.dp),
                    strokeWidth = 2.dp,
                    color = AccentOrange,
                )
                Spacer(Modifier.width(10.dp))
                Text(t("Analyse de l'image…"), color = TextSoft, fontSize = 12.sp)
            }
        }

        (cameraError ?: scanError)?.let { message ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .background(Color(0x33FF4D4D), RoundedCornerShape(10.dp))
                    .padding(14.dp),
            ) {
                Text(message, color = Color(0xFFFFB4B4), fontSize = 13.sp)
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                enabled = !galleryLoading,
                onClick = { galleryLauncher.launch("image/*") },
                modifier = Modifier.weight(1f),
            ) { Text(t("Choisir une image")) }
            TextButton(onClick = onManual, modifier = Modifier.weight(1f)) {
                Text(t("Saisir manuellement"))
            }
        }
    }

    parsed?.let { server ->
        AlertDialog(
            onDismissRequest = { parsed = null },
            containerColor = Surface1,
            title = { Text(t("Serveur détecté"), color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        server.type.name,
                        color = AccentOrange,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(server.name, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    server.details().forEach { line ->
                        Text(
                            line,
                            color = TextSoft,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    container.servers.upsert(server)
                    container.servers.setActive(server.id)
                    parsed = null
                    onDone()
                }) { Text(t("Ajouter")) }
            },
            dismissButton = {
                TextButton(onClick = { parsed = null }) { Text(t("Scanner à nouveau")) }
            },
        )
    }
}

// ------------------------------------------------------------------ Caméra

@Composable
private fun CameraQrPreview(
    onDecoded: (String) -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
    }
    val scanner = remember {
        BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .build()
        )
    }
    val executor = remember { Executors.newSingleThreadExecutor() }
    val busy = remember { AtomicBoolean(false) }
    var provider by remember { mutableStateOf<ProcessCameraProvider?>(null) }

    LaunchedEffect(Unit) {
        try {
            val cameraProvider = context.awaitCameraProvider()
            provider = cameraProvider

            val preview = Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
            }
            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .setTargetResolution(Size(1280, 720))
                .build()

            analysis.setAnalyzer(executor) { proxy ->
                if (!busy.compareAndSet(false, true)) {
                    proxy.close()
                    return@setAnalyzer
                }
                decodeFrame(proxy, scanner) { value ->
                    busy.set(false)
                    if (value != null) onDecoded(value)
                }
            }

            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                lifecycleOwner,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview,
                analysis,
            )
        } catch (t: Throwable) {
            onError(tf("Caméra indisponible : %s", t.message ?: t.javaClass.simpleName))
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            provider?.unbindAll()
            runCatching { scanner.close() }
            executor.shutdown()
        }
    }

    AndroidView(factory = { previewView }, modifier = modifier)
}

@OptIn(ExperimentalGetImage::class)
private fun decodeFrame(
    proxy: ImageProxy,
    scanner: BarcodeScanner,
    onResult: (String?) -> Unit,
) {
    val media = proxy.image
    if (media == null) {
        proxy.close()
        onResult(null)
        return
    }
    val input = InputImage.fromMediaImage(media, proxy.imageInfo.rotationDegrees)
    scanner.process(input)
        .addOnSuccessListener { codes ->
            onResult(codes.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue)
        }
        .addOnFailureListener {
            onResult(null)
        }
        .addOnCompleteListener {
            proxy.close()
        }
}

private suspend fun Context.awaitCameraProvider(): ProcessCameraProvider =
    suspendCancellableCoroutine { cont ->
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener(
            {
                try {
                    cont.resumeWith(Result.success(future.get()))
                } catch (t: Throwable) {
                    cont.resumeWithException(t)
                }
            },
            ContextCompat.getMainExecutor(this),
        )
    }

// ------------------------------------------------------------------ Galerie

private suspend fun readQrFromImage(context: Context, uri: Uri): String? {
    val image = InputImage.fromFilePath(context, uri)
    val scanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
    )
    return try {
        scanner.process(image).await().firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue
    } finally {
        runCatching { scanner.close() }
    }
}

private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { cont.resumeWith(Result.success(it)) }
    addOnFailureListener { cont.resumeWith(Result.failure(it)) }
}

// ------------------------------------------------------------------ Rendu

@Composable
private fun ScanReticle() {
    Canvas(Modifier.fillMaxSize()) {
        val side = size.minDimension * 0.62f
        val left = (size.width - side) / 2f
        val top = (size.height - side) / 2f
        val len = side * 0.16f
        val stroke = 5.dp.toPx()

        // Cadre discret
        drawRect(
            color = Color(0x66FFFFFF),
            topLeft = Offset(left, top),
            size = ComposeSize(side, side),
            style = Stroke(width = 1.5.dp.toPx()),
        )

        val corners = listOf(
            // (x, y, dx, dy)
            Triple(Offset(left, top), 1f, 1f),
            Triple(Offset(left + side, top), -1f, 1f),
            Triple(Offset(left, top + side), 1f, -1f),
            Triple(Offset(left + side, top + side), -1f, -1f),
        )
        for ((p, dx, dy) in corners) {
            drawLine(AccentOrange, p, Offset(p.x + dx * len, p.y), stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            drawLine(AccentOrange, p, Offset(p.x, p.y + dy * len), stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        }
    }
}

private fun ServerProfile.details(): List<String> = when (this) {
    is XtreamServer -> listOf(tf("Hôte : %s", host), tf("Utilisateur : %s", username), t("Mot de passe : ••••"))
    is StalkerServer -> listOf(tf("Portail : %s", portalUrl), tf("MAC : %s", macAddress))
    is M3uServer -> listOf(tf("Playlist : %s", url)).let { base -> epgUrl?.let { base + tf("EPG : %s", it) } ?: base }
}
