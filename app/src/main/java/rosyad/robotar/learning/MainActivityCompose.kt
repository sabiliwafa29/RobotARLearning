package rosyad.robotar.learning

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.camera.view.PreviewView
import androidx.compose.runtime.*

import rosyad.robotar.learning.ui.components.DetectionStatus
import rosyad.robotar.learning.ui.screens.MainScreen
import rosyad.robotar.learning.ui.theme.RobotArLearningTheme
import rosyad.robotar.learning.utils.PermissionHelper

class MainActivityCompose : ComponentActivity() {
    private val TAG = "RobotDetection"

    // Detection Components
    private var cameraManager: CameraManager? = null
    private var yoloDetector: YOLODetector? = null

    // State
    private val _detectionStatus = mutableStateOf(DetectionStatus.IDLE)
    private val _detectedRobot = mutableStateOf<String?>(null)
    private val _confidence = mutableStateOf(0f)
    private val _boundingBox = mutableStateOf<FloatArray?>(null)
    private val _previewView = mutableStateOf<PreviewView?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            RobotArLearningTheme {
                val detectionStatus by _detectionStatus
                val detectedRobot by _detectedRobot
                val confidence by _confidence
                val boundingBox by _boundingBox
                val previewView by _previewView

                MainScreen(
                    detectionStatus = detectionStatus,
                    detectedRobot = detectedRobot,
                    confidence = confidence,
                    boundingBox = boundingBox,
                    previewView = previewView,
                    onTutorialClick = { showRobotInfo() },
                    onInfoClick = { showRobotInfo() },
                    onSettingsClick = { openSettings() },
                    onStartARClick = { /* AR disabled */ }
                )
            }
        }

        // Check permissions first
        if (PermissionHelper.hasAllPermissions(this)) {
            initializeApp()
        } else {
            requestPermissions()
        }
    }

    private fun initializeApp() {
        initializeComponents()
    }

    private fun initializeComponents() {
        // Create preview view
        val preview = PreviewView(this)
        _previewView.value = preview

        // Initialize Camera Manager
        cameraManager = CameraManager(this, null)
        cameraManager?.setPreviewView(preview)
        cameraManager?.setFrameListener { frame ->
            // Update status to scanning
            if (_detectionStatus.value == DetectionStatus.IDLE) {
                _detectionStatus.value = DetectionStatus.SCANNING
            }

            // Process frame for YOLO detection
            yoloDetector?.detectObjects(frame)
        }

        // Initialize YOLO Detector
        initializeYOLODetector()
        
        // Start camera
        cameraManager?.startCamera()
    }

    private fun initializeYOLODetector() {
        try {
            yoloDetector = YOLODetector(this)
            yoloDetector?.setDetectionListener(object : YOLODetector.DetectionListener {
                override fun onRobotDetected(robotType: String, confidence: Float, boundingBox: FloatArray) {
                    handleRobotDetection(robotType, confidence, boundingBox)
                }

                override fun onDetectionError(error: String) {
                    Log.e(TAG, "Detection error: $error")
                    runOnUiThread {
                        _detectionStatus.value = DetectionStatus.ERROR
                    }
                }
            })
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize YOLO detector", e)
            // Continue without YOLO - for demo purposes
            _detectionStatus.value = DetectionStatus.IDLE
        }
    }

    private fun handleRobotDetection(robotType: String, confidence: Float, boundingBox: FloatArray) {
        if (confidence < 0.5f) return  // Lower threshold for testing

        runOnUiThread {
            _detectedRobot.value = robotType
            _confidence.value = confidence
            _boundingBox.value = boundingBox
            _detectionStatus.value = DetectionStatus.DETECTED

            Log.i(TAG, "Robot detected: $robotType (confidence: ${String.format("%.2f", confidence * 100)}%)")
        }
    }

    private fun showRobotInfo() {
        val robot = _detectedRobot.value
        val conf = _confidence.value
        if (robot != null) {
            showToast("Robot: $robot\nConfidence: ${String.format("%.1f", conf * 100)}%")
        } else {
            showToast("Arahkan kamera ke robot untuk mendeteksi")
        }
    }

    private fun openSettings() {
        showToast("Settings - Coming soon")
    }

    private fun requestPermissions() {
        if (PermissionHelper.shouldShowRationaleForAny(this)) {
            // Show rationale dialog
            android.app.AlertDialog.Builder(this)
                .setTitle("Izin Diperlukan")
                .setMessage(PermissionHelper.getRationaleMessage(this))
                .setPositiveButton("Izinkan") { _, _ ->
                    PermissionHelper.requestAllPermissions(this)
                }
                .setNegativeButton("Tidak") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        } else {
            PermissionHelper.requestAllPermissions(this)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (PermissionHelper.handlePermissionResult(requestCode, permissions, grantResults)) {
            showToast("Izin diberikan")
            initializeApp()
        } else {
            showToast("Aplikasi membutuhkan izin kamera untuk berfungsi")
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onResume() {
        super.onResume()
        cameraManager?.startCamera()
    }

    override fun onPause() {
        super.onPause()
        cameraManager?.stopCamera()
    }

    override fun onDestroy() {
        super.onDestroy()
        yoloDetector?.close()
    }
}
