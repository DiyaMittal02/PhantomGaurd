package com.phantomguard

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import java.io.File

class EvidenceCameraActivity : ComponentActivity() {
    private lateinit var previewView: PreviewView
    private var imageCapture: ImageCapture? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildCameraUi()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else {
            requestPermissions(arrayOf(Manifest.permission.CAMERA), REQUEST_CAMERA)
        }
    }

    private fun buildCameraUi() {
        previewView = PreviewView(this).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
        val root = FrameLayout(this)
        root.addView(previewView, FrameLayout.LayoutParams(-1, -1))

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(20, 16, 20, 24)
            setBackgroundColor(0xCC101116.toInt())
        }
        val notice = TextView(this).apply {
            text = "FRONT CAMERA ACTIVE\nThe preview is visible. Captures are stored only on this device."
            textSize = 13f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(8, 8, 8, 12)
        }
        controls.addView(notice, LinearLayout.LayoutParams(-1, -2))

        val captureButton = Button(this).apply {
            text = "Capture evidence photo"
            setOnClickListener { capturePhoto() }
        }
        controls.addView(captureButton, LinearLayout.LayoutParams(-1, -2))

        val closeButton = Button(this).apply {
            text = "Close camera"
            setOnClickListener { finish() }
        }
        controls.addView(closeButton, LinearLayout.LayoutParams(-1, -2))

        val controlParams = FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM)
        root.addView(controls, controlParams)
        setContentView(root)
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val captureUseCase = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()
                imageCapture = captureUseCase
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this,
                    CameraSelector.DEFAULT_FRONT_CAMERA,
                    preview,
                    captureUseCase
                )
            } catch (error: Exception) {
                Toast.makeText(this, "Could not start the front camera: ${error.localizedMessage}", Toast.LENGTH_LONG).show()
                finish()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun capturePhoto() {
        val capture = imageCapture ?: run {
            Toast.makeText(this, "Camera is not ready yet.", Toast.LENGTH_SHORT).show()
            return
        }
        val pictures = getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: filesDir
        val evidenceDir = File(pictures, "PhantomGuard").apply { mkdirs() }
        val photoFile = File(evidenceDir, "evidence_${System.currentTimeMillis()}.jpg")
        val options = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        capture.takePicture(
            options,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    IncidentStore.addPhoto(this@EvidenceCameraActivity, photoFile.absolutePath)
                    Toast.makeText(this@EvidenceCameraActivity, "Evidence photo saved on this phone.", Toast.LENGTH_LONG).show()
                }

                override fun onError(exception: ImageCaptureException) {
                    Toast.makeText(this@EvidenceCameraActivity, "Photo failed: ${exception.message}", Toast.LENGTH_LONG).show()
                }
            }
        )
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CAMERA && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else if (requestCode == REQUEST_CAMERA) {
            Toast.makeText(this, "Camera permission is required for evidence capture.", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    companion object {
        private const val REQUEST_CAMERA = 501
    }
}
