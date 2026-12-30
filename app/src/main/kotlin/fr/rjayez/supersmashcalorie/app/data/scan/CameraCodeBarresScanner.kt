package fr.rjayez.supersmashcalorie.app.data.scan

import android.content.Context
import android.media.Image
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import fr.rjayez.supersmashcalorie.domain.ScannerCodeBarres
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

/**
 * Adaptateur caméra hors ligne : CameraX pour l'aperçu et l'analyse,
 * ML Kit avec modèle embarqué pour lire uniquement les EAN-13 et EAN-8.
 */
class CameraCodeBarresScanner(context: Context) : ScannerCodeBarres, ApercuScannerCodeBarres {
    private val appContext = context.applicationContext
    private val executor: ExecutorService = Executors.newSingleThreadExecutor()
    private val mainExecutor = ContextCompat.getMainExecutor(appContext)
    private val analyseur = CodeBarresAnalyzer()
    private val previewView: PreviewView = PreviewView(appContext)

    @Composable
    override fun Apercu() {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize(),
        )
    }

    override suspend fun scanner(): String? {
        val lifecycleOwner = withContext(Dispatchers.Main.immediate) { ScanLifecycleOwner() }
        return suspendCancellableCoroutine { continuation ->
            val providerFuture = ProcessCameraProvider.getInstance(appContext)
        val trouve = AtomicBoolean(false)
        var provider: ProcessCameraProvider? = null
        var analysis: ImageAnalysis? = null

        fun arreter(unbindProvider: Boolean) {
            analysis?.clearAnalyzer()
            if (unbindProvider) provider?.unbindAll()
            lifecycleOwner.destroy()
        }

        continuation.invokeOnCancellation {
            mainExecutor.execute {
                if (providerFuture.isDone) {
                    runCatching { providerFuture.get() }.getOrNull()?.unbindAll()
                }
                arreter(unbindProvider = false)
            }
        }

        providerFuture.addListener({
            if (continuation.isCancelled) return@addListener
            try {
                val cameraProvider = providerFuture.get()
                provider = cameraProvider
                val preview = Preview.Builder().build().apply {
                    setSurfaceProvider(previewView.surfaceProvider)
                }
                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                analysis = imageAnalysis
                imageAnalysis.setAnalyzer(executor) { imageProxy ->
                    val code = try {
                        analyseur.lire(imageProxy)
                    } catch (e: Exception) {
                        null
                    } finally {
                        imageProxy.close()
                    }
                    if (code != null && trouve.compareAndSet(false, true)) {
                        mainExecutor.execute {
                            arreter(unbindProvider = true)
                            if (continuation.isActive) continuation.resume(code)
                        }
                    }
                }
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageAnalysis,
                )
            } catch (e: Exception) {
                arreter(unbindProvider = true)
                if (continuation.isActive) continuation.resume(null)
            }
        }, mainExecutor)
        }
    }
}

internal class CodeBarresAnalyzer {
    private val scanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8)
            .build()
    )

    @OptIn(ExperimentalGetImage::class)
    fun lire(imageProxy: ImageProxy): String? {
        val mediaImage: Image = imageProxy.image ?: return null
        val input = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        return lire(input)
    }

    fun lire(input: InputImage): String? {
        val barcodes = try {
            Tasks.await(scanner.process(input))
        } catch (e: Exception) {
            return null
        }
        return barcodes.firstNotNullOfOrNull { barcode -> barcode.rawValue }
    }
}

private class ScanLifecycleOwner : LifecycleOwner {
    private val registry = LifecycleRegistry(this)
    override val lifecycle: Lifecycle get() = registry

    init {
        registry.currentState = Lifecycle.State.RESUMED
    }

    fun destroy() {
        if (registry.currentState != Lifecycle.State.DESTROYED) {
            registry.currentState = Lifecycle.State.DESTROYED
        }
    }
}
