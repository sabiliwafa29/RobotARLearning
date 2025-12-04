package rosyad.robotar.learning.ui.screens

import android.view.ViewGroup
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import rosyad.robotar.learning.ui.components.*
import rosyad.robotar.learning.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    detectionStatus: DetectionStatus,
    detectedRobot: String?,
    confidence: Float,
    boundingBox: FloatArray?,
    onTutorialClick: () -> Unit,
    onInfoClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onStartARClick: () -> Unit,
    previewView: PreviewView?,
    modifier: Modifier = Modifier
) {
    var showInfoSheet by remember { mutableStateOf(false) }
    var showTutorialSheet by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DarkBackground,
        topBar = {
            FuturisticTopBar(
                title = "Robot Detection",
                onSettingsClick = onSettingsClick
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Camera Preview
            CameraPreviewSection(
                previewView = previewView,
                modifier = Modifier.fillMaxSize()
            )

            // Scanning Overlay Animation
            if (detectionStatus == DetectionStatus.SCANNING) {
                ScanningOverlay()
            }

            // Detection Highlight with bounding box
            if (detectionStatus == DetectionStatus.DETECTED && detectedRobot != null) {
                DetectionHighlight(
                    robotName = detectedRobot,
                    boundingBox = boundingBox,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // Bottom UI Panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                DarkBackground.copy(alpha = 0.8f),
                                DarkBackground
                            )
                        )
                    )
                    .padding(16.dp)
            ) {
                // Status Card
                StatusIndicator(
                    status = detectionStatus,
                    robotName = detectedRobot,
                    confidence = confidence
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Quick Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionButton(
                        icon = Icons.Default.List,
                        label = "Tutorial",
                        onClick = { showTutorialSheet = true },
                        color = CyberPurple,
                        enabled = detectedRobot != null,
                        modifier = Modifier.weight(1f)
                    )

                    QuickActionButton(
                        icon = Icons.Default.Info,
                        label = "Info",
                        onClick = { showInfoSheet = true },
                        color = CyberBlue,
                        enabled = detectedRobot != null,
                        modifier = Modifier.weight(1f)
                    )

                    QuickActionButton(
                        icon = Icons.Default.Add,
                        label = "Capture",
                        onClick = { /* TODO: Capture image */ },
                        color = CyberPink,
                        enabled = detectedRobot != null,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Detection Status Badge
            if (detectionStatus == DetectionStatus.DETECTED && detectedRobot != null) {
                DetectionBadge(
                    robotName = detectedRobot,
                    confidence = confidence,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                )
            }
        }
    }

    // Info Bottom Sheet
    if (showInfoSheet && detectedRobot != null) {
        RobotInfoBottomSheet(
            robotName = detectedRobot,
            onDismiss = { showInfoSheet = false }
        )
    }

    // Tutorial Bottom Sheet
    if (showTutorialSheet && detectedRobot != null) {
        TutorialBottomSheet(
            robotName = detectedRobot,
            onDismiss = { showTutorialSheet = false }
        )
    }
}

@Composable
fun CameraPreviewSection(
    previewView: PreviewView?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(0.dp))
            .background(DarkSurface)
    ) {
        if (previewView != null) {
            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Placeholder when camera is not ready
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Face,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = TextMuted
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Memulai kamera...",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextMuted
                )
            }
        }

        // Camera frame overlay
        CameraFrameOverlay()
    }
}

@Composable
fun CameraFrameOverlay() {
    Box(modifier = Modifier.fillMaxSize()) {
        // Corner brackets
        val cornerSize = 40.dp
        val cornerStroke = 3.dp
        val cornerColor = CyberBlue.copy(alpha = 0.7f)

        // Top-left corner
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(32.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(cornerSize)
                    .height(cornerStroke)
                    .background(cornerColor)
            )
            Box(
                modifier = Modifier
                    .width(cornerStroke)
                    .height(cornerSize)
                    .background(cornerColor)
            )
        }

        // Top-right corner
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(32.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(cornerSize)
                    .height(cornerStroke)
                    .background(cornerColor)
                    .align(Alignment.TopEnd)
            )
            Box(
                modifier = Modifier
                    .width(cornerStroke)
                    .height(cornerSize)
                    .background(cornerColor)
                    .align(Alignment.TopEnd)
            )
        }

        // Bottom-left corner
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(32.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(cornerSize)
                    .height(cornerStroke)
                    .background(cornerColor)
                    .align(Alignment.BottomStart)
            )
            Box(
                modifier = Modifier
                    .width(cornerStroke)
                    .height(cornerSize)
                    .background(cornerColor)
                    .align(Alignment.BottomStart)
            )
        }

        // Bottom-right corner
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(32.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(cornerSize)
                    .height(cornerStroke)
                    .background(cornerColor)
                    .align(Alignment.BottomEnd)
            )
            Box(
                modifier = Modifier
                    .width(cornerStroke)
                    .height(cornerSize)
                    .background(cornerColor)
                    .align(Alignment.BottomEnd)
            )
        }
    }
}

@Composable
fun ScanningOverlay() {
    val infiniteTransition = rememberInfiniteTransition(label = "scan")
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scanLine"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Scanning line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .align(Alignment.TopCenter)
                .offset(y = (scanLineY * 500).dp)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            CyberBlue,
                            CyberBlue,
                            Color.Transparent
                        )
                    )
                )
        )

        // Grid overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CyberBlue.copy(alpha = 0.05f))
        )
    }
}

@Composable
fun DetectionHighlight(
    robotName: String,
    boundingBox: FloatArray?,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "detection")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val robotColor = if (robotName.equals("apiro", ignoreCase = true)) ApiroColor else DobotColor

    Box(
        modifier = modifier
            .size(200.dp)
            .background(
                color = robotColor.copy(alpha = 0.1f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        // Animated border
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    color = Color.Transparent,
                    shape = RoundedCornerShape(12.dp)
                )
        )
        
        // Robot name label
        Text(
            text = robotName.uppercase(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = robotColor
        )
    }
}

@Composable
fun DetectionBadge(
    robotName: String,
    confidence: Float,
    modifier: Modifier = Modifier
) {
    val robotColor = if (robotName.equals("apiro", ignoreCase = true)) ApiroColor else DobotColor
    
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = robotColor.copy(alpha = 0.2f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(robotColor, shape = RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "${robotName.uppercase()} ${String.format("%.0f", confidence * 100)}%",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = robotColor
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RobotInfoBottomSheet(
    robotName: String,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val robotColor = if (robotName.equals("apiro", ignoreCase = true)) ApiroColor else DobotColor

    val description = if (robotName.equals("apiro", ignoreCase = true)) {
        "Apiro adalah robot lengan pendidikan yang dirancang untuk pembelajaran dasar robotika. Robot ini ideal untuk pemula yang ingin mempelajari konsep dasar pemrograman robot."
    } else {
        "Dobot adalah robot lengan industri ringan yang sangat presisi. Cocok untuk aplikasi pick-and-place, 3D printing, dan laser engraving."
    }

    val specs = if (robotName.equals("apiro", ignoreCase = true)) {
        listOf(
            "Jangkauan" to "250mm",
            "Payload" to "100g",
            "Servo" to "5 Motor",
            "Koneksi" to "USB/Bluetooth",
            "Daya" to "5V/2A"
        )
    } else {
        listOf(
            "Jangkauan" to "320mm",
            "Payload" to "500g",
            "Repeatability" to "±0.2mm",
            "Koneksi" to "USB/WiFi",
            "Daya" to "12V/7A"
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DarkSurface,
        dragHandle = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .background(TextMuted, RoundedCornerShape(2.dp))
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(robotColor.copy(alpha = 0.2f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🦾",
                        fontSize = 32.sp
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = robotName.uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = robotColor
                    )
                    Text(
                        text = "Robot Arm",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Description
            Text(
                text = "Deskripsi",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Specifications
            Text(
                text = "Spesifikasi",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))

            specs.forEach { (label, value) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }
                Divider(color = DarkCard)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Close button
            GlowingButton(
                text = "Tutup",
                onClick = onDismiss,
                glowColor = robotColor,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TutorialBottomSheet(
    robotName: String,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val robotColor = if (robotName.equals("apiro", ignoreCase = true)) ApiroColor else DobotColor

    val tutorials = listOf(
        TutorialStep("1", "Pengenalan", "Pelajari bagian-bagian dasar robot $robotName", Icons.Default.Star),
        TutorialStep("2", "Gerakan Dasar", "Kontrol gerakan rotasi dan translasi", Icons.Default.Refresh),
        TutorialStep("3", "Gripper", "Operasikan gripper untuk mengambil objek", Icons.Default.Create),
        TutorialStep("4", "Pemrograman", "Buat program sederhana untuk otomatisasi", Icons.Default.Settings),
        TutorialStep("5", "Proyek", "Terapkan pengetahuan dalam proyek nyata", Icons.Default.Build)
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DarkSurface,
        dragHandle = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .background(TextMuted, RoundedCornerShape(2.dp))
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            // Header
            Text(
                text = "📚 Tutorial",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "Belajar mengoperasikan ${robotName.uppercase()}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Tutorial steps
            tutorials.forEachIndexed { index, step ->
                TutorialStepCard(
                    step = step,
                    color = robotColor,
                    isLast = index == tutorials.lastIndex
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Start button
            GlowingButton(
                text = "Mulai Tutorial",
                onClick = { /* TODO: Start tutorial */ },
                glowColor = CyberGreen,
                icon = Icons.Default.PlayArrow,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Close button
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = TextSecondary
                )
            ) {
                Text("Nanti Saja")
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun TutorialStepCard(
    step: TutorialStep,
    color: Color,
    isLast: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        // Step indicator
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color.copy(alpha = 0.2f), shape = RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = step.icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(40.dp)
                        .background(DarkCard)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Content
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Step ${step.number}",
                style = MaterialTheme.typography.labelSmall,
                color = color
            )
            Text(
                text = step.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Text(
                text = step.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

data class TutorialStep(
    val number: String,
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
