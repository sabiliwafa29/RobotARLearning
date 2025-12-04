package rosyad.robotar.learning.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import rosyad.robotar.learning.ui.theme.*

/**
 * Futuristic Glowing Button with neon effect
 */
@Composable
fun GlowingButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    glowColor: Color = CyberBlue,
    enabled: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    Box(
        modifier = modifier
            .height(56.dp)
    ) {
        // Glow effect background
        Box(
            modifier = Modifier
                .matchParentSize()
                .blur(16.dp)
                .background(
                    color = glowColor.copy(alpha = if (enabled) glowAlpha else 0.1f),
                    shape = RoundedCornerShape(16.dp)
                )
        )

        // Main button
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .fillMaxSize()
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            glowColor.copy(alpha = 0.8f),
                            glowColor.copy(alpha = 0.3f)
                        )
                    ),
                    shape = RoundedCornerShape(16.dp)
                ),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = DarkCard.copy(alpha = 0.9f),
                contentColor = glowColor,
                disabledContainerColor = DarkCard.copy(alpha = 0.5f),
                disabledContentColor = TextMuted
            ),
            contentPadding = PaddingValues(horizontal = 24.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
        }
    }
}

/**
 * Cyber Card with gradient border
 */
@Composable
fun CyberCard(
    modifier: Modifier = Modifier,
    glowColor: Color = CyberBlue,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        glowColor.copy(alpha = 0.3f),
                        glowColor.copy(alpha = 0.1f)
                    )
                )
            )
            .padding(1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(19.dp))
                .background(DarkCard.copy(alpha = 0.95f))
                .padding(16.dp),
            content = content
        )
    }
}

/**
 * Holographic Status Indicator
 */
@Composable
fun StatusIndicator(
    status: DetectionStatus,
    robotName: String? = null,
    confidence: Float = 0f,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "status")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val statusColor = when (status) {
        DetectionStatus.SCANNING -> CyberBlue
        DetectionStatus.DETECTED -> CyberGreen
        DetectionStatus.ERROR -> ErrorRed
        DetectionStatus.IDLE -> TextMuted
    }

    CyberCard(
        modifier = modifier.fillMaxWidth(),
        glowColor = statusColor
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Pulsing indicator dot
            Box(
                modifier = Modifier
                    .size(12.dp * pulseScale)
                    .background(statusColor, CircleShape)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when (status) {
                        DetectionStatus.SCANNING -> "🔍 Memindai..."
                        DetectionStatus.DETECTED -> "✅ Robot Terdeteksi"
                        DetectionStatus.ERROR -> "⚠️ Error"
                        DetectionStatus.IDLE -> "📷 Arahkan kamera ke robot"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )

                if (status == DetectionStatus.DETECTED && robotName != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = robotName.uppercase(),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (robotName.equals("apiro", ignoreCase = true)) 
                                ApiroColor else DobotColor
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        ConfidenceBadge(confidence = confidence)
                    }
                }
            }
        }
    }
}

/**
 * Confidence Badge
 */
@Composable
fun ConfidenceBadge(
    confidence: Float,
    modifier: Modifier = Modifier
) {
    val color = when {
        confidence >= 0.9f -> CyberGreen
        confidence >= 0.7f -> CyberBlue
        confidence >= 0.5f -> CyberOrange
        else -> ErrorRed
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.2f)
    ) {
        Text(
            text = "${(confidence * 100).toInt()}%",
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

/**
 * Futuristic Action Button (FAB style)
 */
@Composable
fun CyberFAB(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    glowColor: Color = CyberPurple,
    size: Dp = 64.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "fab")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing)
        ),
        label = "rotation"
    )

    Box(
        modifier = modifier.size(size + 16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Rotating glow ring
        Box(
            modifier = Modifier
                .size(size + 8.dp)
                .border(
                    width = 2.dp,
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            glowColor,
                            glowColor.copy(alpha = 0.3f),
                            glowColor,
                            glowColor.copy(alpha = 0.3f),
                            glowColor
                        )
                    ),
                    shape = CircleShape
                )
        )

        // Main FAB
        FloatingActionButton(
            onClick = onClick,
            modifier = Modifier.size(size),
            shape = CircleShape,
            containerColor = DarkCard,
            contentColor = glowColor
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(size / 2)
            )
        }
    }
}

/**
 * Quick Action Button Row
 */
@Composable
fun QuickActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = CyberBlue,
    enabled: Boolean = true
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (enabled) DarkCard else DarkCard.copy(alpha = 0.5f))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    color = color.copy(alpha = if (enabled) 0.2f else 0.1f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) color else TextMuted,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (enabled) TextPrimary else TextMuted,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Top App Bar Futuristic
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FuturisticTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onSettingsClick: () -> Unit = {}
) {
    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🤖",
                    fontSize = 24.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "AR Learning System",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberBlue
                    )
                }
            }
        },
        modifier = modifier,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = DarkBackground.copy(alpha = 0.9f)
        ),
        actions = {
            IconButton(onClick = onSettingsClick) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = TextSecondary
                )
            }
        }
    )
}

/**
 * Loading Overlay with futuristic animation
 */
@Composable
fun FuturisticLoader(
    modifier: Modifier = Modifier,
    message: String = "Memuat..."
) {
    val infiniteTransition = rememberInfiniteTransition(label = "loader")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing)
        ),
        label = "rotation"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground.copy(alpha = 0.9f)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Custom loading indicator
        Box(
            modifier = Modifier.size(80.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(80.dp),
                color = CyberBlue,
                strokeWidth = 3.dp
            )
            CircularProgressIndicator(
                modifier = Modifier.size(60.dp),
                color = CyberPurple,
                strokeWidth = 2.dp
            )
            CircularProgressIndicator(
                modifier = Modifier.size(40.dp),
                color = CyberPink,
                strokeWidth = 1.dp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary
        )
    }
}

/**
 * Robot Info Card
 */
@Composable
fun RobotInfoCard(
    robotName: String,
    description: String,
    specifications: List<Pair<String, String>>,
    modifier: Modifier = Modifier,
    onLearnMoreClick: () -> Unit = {}
) {
    val robotColor = if (robotName.equals("apiro", ignoreCase = true)) ApiroColor else DobotColor

    CyberCard(
        modifier = modifier.fillMaxWidth(),
        glowColor = robotColor
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(robotColor.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🦾",
                    fontSize = 28.sp
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = robotName.uppercase(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = robotColor
                )
                Text(
                    text = "Industrial Robot Arm",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Description
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Specifications
        specifications.forEach { (label, value) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Learn More Button
        GlowingButton(
            text = "Pelajari Lebih Lanjut",
            onClick = onLearnMoreClick,
            glowColor = robotColor,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

enum class DetectionStatus {
    IDLE,
    SCANNING,
    DETECTED,
    ERROR
}
