package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.SeedContent
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class MascotSlideMode {
    HOME,
    MISSIONS,
    EDUCATION,
    AI_COACH,
    COMMUNITY,
    BREATHING
}

/**
 * Karakter animasi konstan "Napi" di aplikasi RESMOKE yang terus bergerak 60fps,
 * menyesuaikan gaya gerak per halaman (termasuk mengembang-mengempis saat latihan napas),
 * serta bisa dikustomisasi warna dan aksesorisnya oleh pengguna.
 */
@Composable
fun NapiMascot(
    mode: MascotSlideMode,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    colorId: String = "mint",
    accessoryId: String = "none",
    isCelebrating: Boolean = false,
    isAiThinking: Boolean = false,
    breathProgress: Float = 0.5f
) {
    val palette = SeedContent.mascotColors.firstOrNull { it.id == colorId }
        ?: SeedContent.mascotColors.first()
    val bodyTopColor = Color(palette.topHex)
    val bodyBottomColor = Color(palette.bottomHex)
    val armColor = Color(palette.armHex)

    val infiniteTransition = rememberInfiniteTransition(label = "napi_constant_motion")

    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "napi_phase"
    )

    val blinkCycle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "napi_blink"
    )

    val celebrationScale by animateFloatAsState(
        targetValue = if (isCelebrating) 1.16f else 1.0f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 350f),
        label = "napi_celebration"
    )

    val breathScale by animateFloatAsState(
        targetValue = if (mode == MascotSlideMode.BREATHING) 0.85f + breathProgress * 0.35f else 1.0f,
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "napi_breath"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f

        val bobOffsetY: Float
        val swayAngle: Float
        val squashX: Float
        val squashY: Float

        when (mode) {
            MascotSlideMode.HOME -> {
                bobOffsetY = sin(phase) * (h * 0.055f)
                swayAngle = sin(phase * 0.5f) * 3.5f
                squashX = 1f + sin(phase) * 0.025f
                squashY = 1f - sin(phase) * 0.025f
            }
            MascotSlideMode.MISSIONS -> {
                val jump = kotlin.math.abs(sin(phase * 1.8f))
                bobOffsetY = -jump * (h * 0.11f) + (h * 0.03f)
                swayAngle = sin(phase * 1.8f) * 7f
                squashX = 1f + (1f - jump) * 0.06f
                squashY = 1f - (1f - jump) * 0.05f
            }
            MascotSlideMode.EDUCATION -> {
                bobOffsetY = sin(phase * 0.8f) * (h * 0.035f)
                swayAngle = sin(phase) * 5.5f
                squashX = 1f
                squashY = 1f
            }
            MascotSlideMode.AI_COACH -> {
                val speed = if (isAiThinking) 2.2f else 1f
                bobOffsetY = sin(phase * speed) * (h * 0.05f)
                swayAngle = cos(phase * speed) * 4.5f
                squashX = 1f + cos(phase * speed) * 0.03f
                squashY = 1f + sin(phase * speed) * 0.03f
            }
            MascotSlideMode.COMMUNITY -> {
                bobOffsetY = sin(phase * 1.4f) * (h * 0.05f)
                swayAngle = sin(phase) * 8f
                squashX = 1f
                squashY = 1f
            }
            MascotSlideMode.BREATHING -> {
                bobOffsetY = sin(phase * 0.6f) * (h * 0.025f)
                swayAngle = 0f
                squashX = breathScale
                squashY = breathScale
            }
        }

        val scale = celebrationScale
        val bodyRadius = (w * 0.31f) * scale * squashX
        val bodyHeightRadius = (h * 0.29f) * scale * squashY
        val bodyCenter = Offset(cx, cy + bobOffsetY)

        // Aura halo mengikuti warna Napi
        val auraBase = if (mode == MascotSlideMode.AI_COACH && isAiThinking) {
            Color(0xFF38BDF8).copy(alpha = 0.28f)
        } else {
            bodyTopColor.copy(alpha = if (mode == MascotSlideMode.BREATHING) 0.26f else 0.18f)
        }
        drawCircle(
            color = auraBase,
            radius = bodyRadius * (1.35f + 0.08f * sin(phase)),
            center = bodyCenter
        )

        // Bayangan lembut
        val shadowAlpha = (0.16f - (bobOffsetY / h) * 0.3f).coerceIn(0.05f, 0.2f)
        drawOval(
            color = Color(0xFF0F2928).copy(alpha = shadowAlpha),
            topLeft = Offset(cx - bodyRadius * 0.65f, h * 0.87f),
            size = Size(bodyRadius * 1.3f, h * 0.08f)
        )

        rotate(degrees = swayAngle, pivot = bodyCenter) {
            // Tunas daun segar di atas kepala (muncul kalau tidak pakai topi/mahkota yang menutupi)
            if (accessoryId != "cap" && accessoryId != "crown") {
                val leafBase = Offset(bodyCenter.x, bodyCenter.y - bodyHeightRadius * 0.92f)
                val leafPath = Path().apply {
                    moveTo(leafBase.x, leafBase.y)
                    quadraticTo(
                        leafBase.x + w * 0.14f,
                        leafBase.y - h * 0.16f,
                        leafBase.x + w * 0.02f,
                        leafBase.y - h * 0.19f
                    )
                    quadraticTo(
                        leafBase.x - w * 0.08f,
                        leafBase.y - h * 0.10f,
                        leafBase.x,
                        leafBase.y
                    )
                }
                drawPath(leafPath, color = Color(0xFF10B981))
            }

            // Badan awan utama
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(bodyTopColor, bodyBottomColor),
                    startY = bodyCenter.y - bodyHeightRadius,
                    endY = bodyCenter.y + bodyHeightRadius
                ),
                topLeft = Offset(bodyCenter.x - bodyRadius, bodyCenter.y - bodyHeightRadius),
                size = Size(bodyRadius * 2f, bodyHeightRadius * 2f)
            )

            // Pipi/sisi awan kiri & kanan
            val puffColor = bodyTopColor.copy(alpha = 0.92f)
            drawCircle(
                color = puffColor,
                radius = bodyRadius * 0.42f,
                center = Offset(bodyCenter.x - bodyRadius * 0.78f, bodyCenter.y + bodyHeightRadius * 0.15f)
            )
            drawCircle(
                color = puffColor,
                radius = bodyRadius * 0.42f,
                center = Offset(bodyCenter.x + bodyRadius * 0.78f, bodyCenter.y + bodyHeightRadius * 0.15f)
            )

            // Gerak tangan/efek khusus per slide
            when (mode) {
                MascotSlideMode.HOME -> {
                    val waveY = sin(phase * 2f) * h * 0.08f
                    drawLine(
                        color = armColor,
                        start = Offset(bodyCenter.x + bodyRadius * 0.88f, bodyCenter.y),
                        end = Offset(bodyCenter.x + bodyRadius * 1.24f, bodyCenter.y - h * 0.10f + waveY),
                        strokeWidth = w * 0.065f,
                        cap = StrokeCap.Round
                    )
                }
                MascotSlideMode.MISSIONS -> {
                    val lift = kotlin.math.abs(sin(phase * 1.8f)) * h * 0.10f
                    drawLine(
                        color = armColor,
                        start = Offset(bodyCenter.x - bodyRadius * 0.9f, bodyCenter.y),
                        end = Offset(bodyCenter.x - bodyRadius * 1.22f, bodyCenter.y - h * 0.08f - lift),
                        strokeWidth = w * 0.06f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = armColor,
                        start = Offset(bodyCenter.x + bodyRadius * 0.9f, bodyCenter.y),
                        end = Offset(bodyCenter.x + bodyRadius * 1.22f, bodyCenter.y - h * 0.08f - lift),
                        strokeWidth = w * 0.06f,
                        cap = StrokeCap.Round
                    )
                }
                MascotSlideMode.EDUCATION -> {
                    // Anggukan belajar + percikan ide kecil
                    drawCircle(
                        color = Color(0xFF38BDF8).copy(alpha = 0.75f),
                        radius = w * 0.032f,
                        center = Offset(bodyCenter.x + bodyRadius * 1.05f, bodyCenter.y - bodyHeightRadius * 0.65f + sin(phase) * h * 0.04f)
                    )
                }
                MascotSlideMode.AI_COACH -> {
                    val orbX = bodyCenter.x + cos(phase * 2f) * bodyRadius * 1.28f
                    val orbY = bodyCenter.y - bodyHeightRadius * 0.45f + sin(phase * 2f) * h * 0.06f
                    drawCircle(
                        color = Color(0xFF38BDF8),
                        radius = w * 0.048f,
                        center = Offset(orbX, orbY)
                    )
                    drawCircle(
                        color = Color(0xFFFBBF24),
                        radius = w * 0.034f,
                        center = Offset(
                            bodyCenter.x - cos(phase * 2f) * bodyRadius * 1.2f,
                            bodyCenter.y - bodyHeightRadius * 0.55f
                        )
                    )
                }
                MascotSlideMode.COMMUNITY -> {
                    val floatHeartY = bodyCenter.y - bodyHeightRadius * 0.85f - ((phase / (2f * PI.toFloat())) * h * 0.14f)
                    drawCircle(
                        color = Color(0xFFF43F5E).copy(alpha = 0.85f),
                        radius = w * 0.045f,
                        center = Offset(bodyCenter.x + bodyRadius * 0.95f, floatHeartY)
                    )
                }
                MascotSlideMode.BREATHING -> {
                    // Lingkaran napas lembut saat tarik-tahan-embus
                    drawCircle(
                        color = Color.White.copy(alpha = 0.25f + breathProgress * 0.18f),
                        radius = bodyRadius * (0.48f + breathProgress * 0.15f),
                        center = bodyCenter
                    )
                }
            }

            // Mata
            val isBlinking = blinkCycle > 0.93f
            val eyeY = bodyCenter.y - bodyHeightRadius * 0.12f
            val eyeOffsetX = bodyRadius * 0.34f
            if (isBlinking || mode == MascotSlideMode.BREATHING) {
                drawLine(
                    color = Color(0xFF064E3B),
                    start = Offset(bodyCenter.x - eyeOffsetX - w * 0.045f, eyeY),
                    end = Offset(bodyCenter.x - eyeOffsetX + w * 0.045f, eyeY),
                    strokeWidth = w * 0.038f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color(0xFF064E3B),
                    start = Offset(bodyCenter.x + eyeOffsetX - w * 0.045f, eyeY),
                    end = Offset(bodyCenter.x + eyeOffsetX + w * 0.045f, eyeY),
                    strokeWidth = w * 0.038f,
                    cap = StrokeCap.Round
                )
            } else {
                drawCircle(
                    color = Color(0xFF064E3B),
                    radius = w * 0.042f,
                    center = Offset(bodyCenter.x - eyeOffsetX, eyeY)
                )
                drawCircle(
                    color = Color(0xFF064E3B),
                    radius = w * 0.042f,
                    center = Offset(bodyCenter.x + eyeOffsetX, eyeY)
                )
                drawCircle(
                    color = Color.White,
                    radius = w * 0.015f,
                    center = Offset(bodyCenter.x - eyeOffsetX - w * 0.012f, eyeY - w * 0.012f)
                )
                drawCircle(
                    color = Color.White,
                    radius = w * 0.015f,
                    center = Offset(bodyCenter.x + eyeOffsetX - w * 0.012f, eyeY - w * 0.012f)
                )
            }

            // Pipi merona
            drawOval(
                color = Color(0xFFFDA4AF).copy(alpha = 0.55f),
                topLeft = Offset(bodyCenter.x - eyeOffsetX - w * 0.08f, eyeY + h * 0.06f),
                size = Size(w * 0.10f, h * 0.055f)
            )
            drawOval(
                color = Color(0xFFFDA4AF).copy(alpha = 0.55f),
                topLeft = Offset(bodyCenter.x + eyeOffsetX - w * 0.02f, eyeY + h * 0.06f),
                size = Size(w * 0.10f, h * 0.055f)
            )

            // Senyum ramah
            val smilePath = Path().apply {
                val smileY = bodyCenter.y + bodyHeightRadius * 0.18f
                moveTo(bodyCenter.x - w * 0.075f, smileY)
                quadraticTo(
                    bodyCenter.x,
                    smileY + h * (if (isCelebrating) 0.11f else 0.075f),
                    bodyCenter.x + w * 0.075f,
                    smileY
                )
            }
            drawPath(
                path = smilePath,
                color = Color(0xFF064E3B),
                style = Stroke(width = w * 0.036f, cap = StrokeCap.Round)
            )

            // Aksesoris pilihan pengguna (ditambah mode default jika masih polos di mode olahraga/belajar)
            val effectiveAccessory = when {
                accessoryId != "none" -> accessoryId
                mode == MascotSlideMode.MISSIONS -> "headband"
                mode == MascotSlideMode.EDUCATION -> "glasses"
                else -> "none"
            }

            when (effectiveAccessory) {
                "glasses" -> {
                    val frameColor = Color(0xFF0F172A)
                    drawCircle(
                        color = frameColor,
                        radius = bodyRadius * 0.22f,
                        center = Offset(bodyCenter.x - eyeOffsetX, eyeY),
                        style = Stroke(width = w * 0.032f)
                    )
                    drawCircle(
                        color = frameColor,
                        radius = bodyRadius * 0.22f,
                        center = Offset(bodyCenter.x + eyeOffsetX, eyeY),
                        style = Stroke(width = w * 0.032f)
                    )
                    drawLine(
                        color = frameColor,
                        start = Offset(bodyCenter.x - eyeOffsetX * 0.35f, eyeY),
                        end = Offset(bodyCenter.x + eyeOffsetX * 0.35f, eyeY),
                        strokeWidth = w * 0.032f
                    )
                }
                "headband" -> {
                    drawRoundRect(
                        color = Color(0xFFF59E0B),
                        topLeft = Offset(bodyCenter.x - bodyRadius * 0.86f, bodyCenter.y - bodyHeightRadius * 0.58f),
                        size = Size(bodyRadius * 1.72f, h * 0.078f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                }
                "cap" -> {
                    // Topi baseball keren menghadap miring
                    val capTopY = bodyCenter.y - bodyHeightRadius * 1.05f
                    drawArc(
                        color = Color(0xFF0284C7),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(bodyCenter.x - bodyRadius * 0.72f, capTopY),
                        size = Size(bodyRadius * 1.44f, bodyHeightRadius * 0.85f)
                    )
                    drawRoundRect(
                        color = Color(0xFF0369A1),
                        topLeft = Offset(bodyCenter.x - bodyRadius * 0.15f, bodyCenter.y - bodyHeightRadius * 0.70f),
                        size = Size(bodyRadius * 1.15f, h * 0.065f),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                }
                "headphones" -> {
                    val hpColor = Color(0xFF1E293B)
                    drawArc(
                        color = hpColor,
                        startAngle = 185f,
                        sweepAngle = 170f,
                        useCenter = false,
                        topLeft = Offset(bodyCenter.x - bodyRadius * 1.04f, bodyCenter.y - bodyHeightRadius * 1.05f),
                        size = Size(bodyRadius * 2.08f, bodyHeightRadius * 1.85f),
                        style = Stroke(width = w * 0.045f, cap = StrokeCap.Round)
                    )
                    drawRoundRect(
                        color = Color(0xFF38BDF8),
                        topLeft = Offset(bodyCenter.x - bodyRadius * 1.15f, bodyCenter.y - bodyHeightRadius * 0.28f),
                        size = Size(w * 0.095f, h * 0.16f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawRoundRect(
                        color = Color(0xFF38BDF8),
                        topLeft = Offset(bodyCenter.x + bodyRadius * 1.15f - w * 0.095f, bodyCenter.y - bodyHeightRadius * 0.28f),
                        size = Size(w * 0.095f, h * 0.16f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                }
                "crown" -> {
                    val crownBaseY = bodyCenter.y - bodyHeightRadius * 0.82f
                    val crownPath = Path().apply {
                        moveTo(bodyCenter.x - bodyRadius * 0.48f, crownBaseY)
                        lineTo(bodyCenter.x - bodyRadius * 0.54f, crownBaseY - h * 0.14f)
                        lineTo(bodyCenter.x - bodyRadius * 0.20f, crownBaseY - h * 0.06f)
                        lineTo(bodyCenter.x, crownBaseY - h * 0.18f)
                        lineTo(bodyCenter.x + bodyRadius * 0.20f, crownBaseY - h * 0.06f)
                        lineTo(bodyCenter.x + bodyRadius * 0.54f, crownBaseY - h * 0.14f)
                        lineTo(bodyCenter.x + bodyRadius * 0.48f, crownBaseY)
                        close()
                    }
                    drawPath(crownPath, color = Color(0xFFFBBF24))
                    drawPath(crownPath, color = Color(0xFFB45309), style = Stroke(width = w * 0.018f))
                }
            }
        }
    }
}
