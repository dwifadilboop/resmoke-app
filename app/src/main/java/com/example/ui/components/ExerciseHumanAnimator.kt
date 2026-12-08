package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Karakter manusia beranimasi penuh yang gerakannya spesifik untuk tiap misi olahraga RESMOKE.
 * Waktu animasi dikendalikan penuh oleh parameter [animTimeSeconds] sehingga langsung berhenti
 * di posenya saat pengguna menekan tombol Jeda.
 */
@Composable
fun ExerciseHumanAnimator(
    missionId: String,
    animTimeSeconds: Float,
    isCelebrating: Boolean,
    isPaused: Boolean,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val skinColor = Color(0xFFF3C6A5)
    val hairColor = Color(0xFF1F2937)
    val shirtColor = primaryColor
    val shortsColor = Color(0xFF0F3D4C)
    val matColor = secondaryColor.copy(alpha = 0.22f)

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val unit = minOf(w, h)
        val cx = w / 2f
        val groundY = h * 0.84f

        // Lantai / matras lembut
        drawRoundRect(
            color = matColor,
            topLeft = Offset(cx - unit * 0.38f, groundY - unit * 0.025f),
            size = Size(unit * 0.76f, unit * 0.055f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(unit * 0.03f, unit * 0.03f)
        )

        val alpha = if (isPaused) 0.78f else 1f

        if (isCelebrating) {
            drawCelebrationPerson(
                t = animTimeSeconds,
                cx = cx,
                groundY = groundY,
                u = unit,
                skin = skinColor,
                hair = hairColor,
                shirt = shirtColor,
                shorts = shortsColor,
                accent = tertiaryColor,
                primary = primaryColor
            )
            return@Canvas
        }

        when (missionId) {
            "light_stretch" -> drawChestShoulderStretch(
                t = animTimeSeconds, cx = cx, groundY = groundY, u = unit,
                skin = skinColor.copy(alpha = alpha),
                hair = hairColor.copy(alpha = alpha),
                shirt = shirtColor.copy(alpha = alpha),
                shorts = shortsColor.copy(alpha = alpha),
                accent = secondaryColor.copy(alpha = alpha)
            )
            "light_walk" -> drawSideRunOrWalk(
                t = animTimeSeconds, cx = cx, groundY = groundY, u = unit,
                speed = 3.2f, strideAngle = 0.55f, kneeLift = 0.25f, lean = 0.04f, bounceAmp = 0.018f,
                isSprint = false,
                skin = skinColor.copy(alpha = alpha),
                hair = hairColor.copy(alpha = alpha),
                shirt = shirtColor.copy(alpha = alpha),
                shorts = shortsColor.copy(alpha = alpha),
                accent = secondaryColor.copy(alpha = alpha)
            )
            "light_diaphragm" -> drawDiaphragmBreathing(
                t = animTimeSeconds, cx = cx, groundY = groundY, u = unit,
                skin = skinColor.copy(alpha = alpha),
                hair = hairColor.copy(alpha = alpha),
                shirt = shirtColor.copy(alpha = alpha),
                shorts = shortsColor.copy(alpha = alpha),
                accent = primaryColor.copy(alpha = alpha)
            )
            "mod_jog" -> drawSideRunOrWalk(
                t = animTimeSeconds, cx = cx, groundY = groundY, u = unit,
                speed = 5.4f, strideAngle = 0.85f, kneeLift = 0.55f, lean = 0.12f, bounceAmp = 0.040f,
                isSprint = false,
                skin = skinColor.copy(alpha = alpha),
                hair = hairColor.copy(alpha = alpha),
                shirt = shirtColor.copy(alpha = alpha),
                shorts = shortsColor.copy(alpha = alpha),
                accent = secondaryColor.copy(alpha = alpha)
            )
            "mod_push_squat" -> {
                val cycle = (animTimeSeconds % 6.0f)
                if (cycle < 3.0f) {
                    drawSquatRep(
                        t = cycle, cx = cx, groundY = groundY, u = unit,
                        skin = skinColor.copy(alpha = alpha),
                        hair = hairColor.copy(alpha = alpha),
                        shirt = shirtColor.copy(alpha = alpha),
                        shorts = shortsColor.copy(alpha = alpha)
                    )
                } else {
                    drawPushUpRep(
                        t = cycle - 3.0f, cx = cx, groundY = groundY, u = unit,
                        skin = skinColor.copy(alpha = alpha),
                        hair = hairColor.copy(alpha = alpha),
                        shirt = shirtColor.copy(alpha = alpha),
                        shorts = shortsColor.copy(alpha = alpha)
                    )
                }
            }
            "mod_jump_jacks" -> drawJumpingJacks(
                t = animTimeSeconds, cx = cx, groundY = groundY, u = unit,
                skin = skinColor.copy(alpha = alpha),
                hair = hairColor.copy(alpha = alpha),
                shirt = shirtColor.copy(alpha = alpha),
                shorts = shortsColor.copy(alpha = alpha),
                accent = tertiaryColor.copy(alpha = alpha)
            )
            "int_hiit" -> {
                val cycle = (animTimeSeconds % 6.0f)
                if (cycle < 3.0f) {
                    drawHighKnees(
                        t = cycle, cx = cx, groundY = groundY, u = unit,
                        skin = skinColor.copy(alpha = alpha),
                        hair = hairColor.copy(alpha = alpha),
                        shirt = shirtColor.copy(alpha = alpha),
                        shorts = shortsColor.copy(alpha = alpha),
                        accent = tertiaryColor.copy(alpha = alpha)
                    )
                } else {
                    drawSquatRep(
                        t = (cycle - 3.0f) * 1.4f, cx = cx, groundY = groundY, u = unit,
                        skin = skinColor.copy(alpha = alpha),
                        hair = hairColor.copy(alpha = alpha),
                        shirt = shirtColor.copy(alpha = alpha),
                        shorts = shortsColor.copy(alpha = alpha),
                        jumpAtTop = true
                    )
                }
            }
            "int_sprint" -> drawSideRunOrWalk(
                t = animTimeSeconds, cx = cx, groundY = groundY, u = unit,
                speed = 8.2f, strideAngle = 1.15f, kneeLift = 0.85f, lean = 0.22f, bounceAmp = 0.055f,
                isSprint = true,
                skin = skinColor.copy(alpha = alpha),
                hair = hairColor.copy(alpha = alpha),
                shirt = shirtColor.copy(alpha = alpha),
                shorts = shortsColor.copy(alpha = alpha),
                accent = tertiaryColor.copy(alpha = alpha)
            )
            "int_core_endurance" -> {
                val cycle = (animTimeSeconds % 7.0f)
                if (cycle < 3.8f) {
                    drawForearmPlank(
                        t = cycle, cx = cx, groundY = groundY, u = unit,
                        skin = skinColor.copy(alpha = alpha),
                        hair = hairColor.copy(alpha = alpha),
                        shirt = shirtColor.copy(alpha = alpha),
                        shorts = shortsColor.copy(alpha = alpha),
                        accent = primaryColor.copy(alpha = alpha)
                    )
                } else {
                    drawBicycleCrunch(
                        t = cycle - 3.8f, cx = cx, groundY = groundY, u = unit,
                        skin = skinColor.copy(alpha = alpha),
                        hair = hairColor.copy(alpha = alpha),
                        shirt = shirtColor.copy(alpha = alpha),
                        shorts = shortsColor.copy(alpha = alpha)
                    )
                }
            }
            else -> drawChestShoulderStretch(
                t = animTimeSeconds, cx = cx, groundY = groundY, u = unit,
                skin = skinColor.copy(alpha = alpha),
                hair = hairColor.copy(alpha = alpha),
                shirt = shirtColor.copy(alpha = alpha),
                shorts = shortsColor.copy(alpha = alpha),
                accent = secondaryColor.copy(alpha = alpha)
            )
        }
    }
}

private fun DrawScope.drawHead(
    center: Offset,
    radius: Float,
    skin: Color,
    hair: Color,
    smiling: Boolean = true
) {
    // Rambut atas
    drawArc(
        color = hair,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(center.x - radius * 1.04f, center.y - radius * 1.08f),
        size = Size(radius * 2.08f, radius * 1.45f)
    )
    // Wajah
    drawCircle(color = skin, radius = radius, center = center)
    // Rambut poni samping
    drawArc(
        color = hair,
        startAngle = 190f,
        sweepAngle = 160f,
        useCenter = true,
        topLeft = Offset(center.x - radius, center.y - radius * 1.05f),
        size = Size(radius * 2f, radius * 0.85f)
    )
    // Mata
    val eyeY = center.y - radius * 0.05f
    drawCircle(color = hair, radius = radius * 0.10f, center = Offset(center.x - radius * 0.30f, eyeY))
    drawCircle(color = hair, radius = radius * 0.10f, center = Offset(center.x + radius * 0.30f, eyeY))
    if (smiling) {
        drawArc(
            color = hair,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(center.x - radius * 0.32f, center.y + radius * 0.05f),
            size = Size(radius * 0.64f, radius * 0.42f),
            style = Stroke(width = radius * 0.11f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawLimb(
    start: Offset,
    joint: Offset,
    end: Offset,
    upperColor: Color,
    lowerColor: Color,
    thickness: Float,
    drawShoe: Boolean = false
) {
    drawLine(color = upperColor, start = start, end = joint, strokeWidth = thickness, cap = StrokeCap.Round)
    drawLine(color = lowerColor, start = joint, end = end, strokeWidth = thickness * 0.88f, cap = StrokeCap.Round)
    if (drawShoe) {
        drawCircle(color = Color(0xFF0D9488), radius = thickness * 0.62f, center = end)
    }
}

/** 1. Peregangan Dada & Bahu: rentangkan lengan lebar buka dada + putar bahu */
private fun DrawScope.drawChestShoulderStretch(
    t: Float,
    cx: Float,
    groundY: Float,
    u: Float,
    skin: Color,
    hair: Color,
    shirt: Color,
    shorts: Color,
    accent: Color
) {
    val openFactor = (sin(t * 1.8f) + 1f) / 2f // 0..1
    val shoulderRoll = cos(t * 3.6f) * u * 0.015f

    val footSpread = u * 0.09f
    val hipY = groundY - u * 0.32f
    val shoulderY = hipY - u * 0.22f + shoulderRoll

    // Kaki berdiri mantap
    drawLimb(Offset(cx - footSpread * 0.65f, hipY), Offset(cx - footSpread * 0.8f, groundY - u * 0.16f), Offset(cx - footSpread, groundY), shorts, skin, u * 0.055f, true)
    drawLimb(Offset(cx + footSpread * 0.65f, hipY), Offset(cx + footSpread * 0.8f, groundY - u * 0.16f), Offset(cx + footSpread, groundY), shorts, skin, u * 0.055f, true)

    // Badan tegap
    drawRoundRect(
        color = shirt,
        topLeft = Offset(cx - u * 0.085f, shoulderY - u * 0.02f),
        size = Size(u * 0.17f, u * 0.25f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(u * 0.06f, u * 0.06f)
    )

    // Gelombang bukaan dada saat lengan merentang lebar
    if (openFactor > 0.45f) {
        drawCircle(
            color = accent.copy(alpha = (openFactor - 0.45f) * 0.45f),
            radius = u * (0.14f + openFactor * 0.08f),
            center = Offset(cx, shoulderY + u * 0.06f),
            style = Stroke(width = u * 0.012f)
        )
    }

    // Kepala
    drawHead(Offset(cx, shoulderY - u * 0.095f), u * 0.072f, skin, hair)

    // Lengan mengayun ke depan lalu membuka lebar membuka dada
    val spreadX = u * (0.13f + openFactor * 0.22f)
    val liftY = shoulderY + u * (0.11f - openFactor * 0.14f)
    val elbowX = cx - spreadX * 0.55f
    val elbowRX = cx + spreadX * 0.55f
    drawLimb(Offset(cx - u * 0.075f, shoulderY + u * 0.02f), Offset(elbowX, liftY + u * 0.03f), Offset(cx - spreadX, liftY), shirt, skin, u * 0.044f)
    drawLimb(Offset(cx + u * 0.075f, shoulderY + u * 0.02f), Offset(elbowRX, liftY + u * 0.03f), Offset(cx + spreadX, liftY), shirt, skin, u * 0.044f)
}

/** 2, 4, 8. Jalan Santai / Joging Stabil / Sprint Cepat (tampak samping dinamis) */
private fun DrawScope.drawSideRunOrWalk(
    t: Float,
    cx: Float,
    groundY: Float,
    u: Float,
    speed: Float,
    strideAngle: Float,
    kneeLift: Float,
    lean: Float,
    bounceAmp: Float,
    isSprint: Boolean,
    skin: Color,
    hair: Color,
    shirt: Color,
    shorts: Color,
    accent: Color
) {
    val phase = t * speed
    val bounce = abs(sin(phase)) * u * bounceAmp
    val hip = Offset(cx, groundY - u * 0.30f - bounce)
    val torsoLen = u * 0.22f
    val shoulder = Offset(hip.x + sin(lean) * torsoLen, hip.y - cos(lean) * torsoLen)
    val head = Offset(shoulder.x + sin(lean) * u * 0.04f, shoulder.y - u * 0.095f)

    // Garis kecepatan untuk lari sprint
    if (isSprint) {
        val offset = ((t * 220f) % (u * 0.18f))
        listOf(-0.18f, -0.04f, 0.10f).forEach { dy ->
            drawLine(
                color = accent.copy(alpha = 0.55f),
                start = Offset(cx - u * 0.36f - offset * 0.3f, hip.y + u * dy),
                end = Offset(cx - u * 0.22f - offset * 0.3f, hip.y + u * dy),
                strokeWidth = u * 0.012f,
                cap = StrokeCap.Round
            )
        }
    }

    val thighLen = u * 0.155f
    val shinLen = u * 0.15f

    fun legOffsets(p: Float): Pair<Offset, Offset> {
        val a = sin(p) * strideAngle
        val knee = Offset(hip.x + sin(a) * thighLen, hip.y + cos(a) * thighLen)
        val bend = (sin(p) * kneeLift).coerceAtLeast(0.12f)
        val shinA = a - bend * 1.15f
        val foot = Offset(knee.x + sin(shinA) * shinLen, (knee.y + cos(shinA) * shinLen).coerceAtMost(groundY))
        return knee to foot
    }

    val (backKnee, backFoot) = legOffsets(phase + PI.toFloat())
    val (frontKnee, frontFoot) = legOffsets(phase)

    // Lengan belakang
    val armBackAngle = -sin(phase + PI.toFloat()) * strideAngle * 0.9f
    val elbowBack = Offset(shoulder.x + sin(armBackAngle) * u * 0.12f, shoulder.y + cos(armBackAngle) * u * 0.12f)
    val handBack = Offset(elbowBack.x + sin(armBackAngle + 0.85f) * u * 0.11f, elbowBack.y + cos(armBackAngle + 0.85f) * u * 0.11f)
    drawLimb(shoulder, elbowBack, handBack, shirt.copy(alpha = 0.78f), skin.copy(alpha = 0.82f), u * 0.042f)

    // Kaki belakang
    drawLimb(hip, backKnee, backFoot, shorts.copy(alpha = 0.80f), skin.copy(alpha = 0.82f), u * 0.055f, true)

    // Badan tampak samping
    drawLine(color = shirt, start = shoulder, end = hip, strokeWidth = u * 0.12f, cap = StrokeCap.Round)

    // Kepala
    drawHead(head, u * 0.070f, skin, hair)

    // Kaki depan
    drawLimb(hip, frontKnee, frontFoot, shorts, skin, u * 0.055f, true)

    // Lengan depan
    val armFrontAngle = -sin(phase) * strideAngle * 0.9f
    val elbowFront = Offset(shoulder.x + sin(armFrontAngle) * u * 0.12f, shoulder.y + cos(armFrontAngle) * u * 0.12f)
    val handFront = Offset(elbowFront.x + sin(armFrontAngle + 0.95f) * u * 0.11f, elbowFront.y + cos(armFrontAngle + 0.95f) * u * 0.11f)
    drawLimb(shoulder, elbowFront, handFront, shirt, skin, u * 0.042f)
}

/** 3. Latihan Napas Diafragma: satu tangan di dada, satu di perut yang mengembang-mengempis */
private fun DrawScope.drawDiaphragmBreathing(
    t: Float,
    cx: Float,
    groundY: Float,
    u: Float,
    skin: Color,
    hair: Color,
    shirt: Color,
    shorts: Color,
    accent: Color
) {
    // Siklus napas 5 detik lembut
    val inhale = (sin(t * 1.4f - PI.toFloat() / 2f) + 1f) / 2f
    val chestExpand = u * (0.085f + inhale * 0.025f)
    val shoulderRise = inhale * u * 0.022f

    val hipY = groundY - u * 0.24f
    val shoulderY = hipY - u * 0.23f - shoulderRise

    // Duduk bersila nyaman di matras
    drawLimb(Offset(cx - u * 0.06f, hipY + u * 0.04f), Offset(cx - u * 0.22f, groundY - u * 0.06f), Offset(cx - u * 0.06f, groundY - u * 0.02f), shorts, skin, u * 0.052f)
    drawLimb(Offset(cx + u * 0.06f, hipY + u * 0.04f), Offset(cx + u * 0.22f, groundY - u * 0.06f), Offset(cx + u * 0.06f, groundY - u * 0.02f), shorts, skin, u * 0.052f)

    // Lingkaran napas lembut
    drawCircle(
        color = accent.copy(alpha = 0.15f + inhale * 0.18f),
        radius = u * (0.18f + inhale * 0.10f),
        center = Offset(cx, hipY - u * 0.11f)
    )

    // Badan mengembang saat tarik napas
    drawRoundRect(
        color = shirt,
        topLeft = Offset(cx - chestExpand, shoulderY - u * 0.02f),
        size = Size(chestExpand * 2f, u * 0.26f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(u * 0.07f, u * 0.07f)
    )

    // Kepala tenang
    drawHead(Offset(cx, shoulderY - u * 0.095f), u * 0.072f, skin, hair)

    // Tangan kiri di dada, tangan kanan di perut/diafragma
    drawLimb(
        Offset(cx - chestExpand * 0.9f, shoulderY + u * 0.02f),
        Offset(cx - u * 0.17f, shoulderY + u * 0.12f),
        Offset(cx - u * 0.02f, shoulderY + u * 0.09f),
        shirt, skin, u * 0.042f
    )
    drawLimb(
        Offset(cx + chestExpand * 0.9f, shoulderY + u * 0.02f),
        Offset(cx + u * 0.17f, hipY - u * 0.05f),
        Offset(cx + u * 0.02f, hipY - u * 0.06f - inhale * u * 0.015f),
        shirt, skin, u * 0.042f
    )
}

/** 5 & 7b. Squat (dan variasi Squat Jump) */
private fun DrawScope.drawSquatRep(
    t: Float,
    cx: Float,
    groundY: Float,
    u: Float,
    skin: Color,
    hair: Color,
    shirt: Color,
    shorts: Color,
    jumpAtTop: Boolean = false
) {
    val raw = (sin(t * 2.4f - PI.toFloat() / 2f) + 1f) / 2f // 0..1 turun squat
    val jumpOffset = if (jumpAtTop && raw < 0.20f) (0.20f - raw) * u * 0.45f else 0f

    val footX = u * 0.12f
    val drop = raw * u * 0.15f
    val hipY = groundY - u * 0.30f + drop - jumpOffset
    val shoulderY = hipY - u * 0.21f + raw * u * 0.03f
    val kneeSpread = u * (0.12f + raw * 0.09f)
    val kneeY = groundY - u * 0.16f + raw * u * 0.04f - jumpOffset

    // Kaki menekuk squat
    drawLimb(Offset(cx - u * 0.06f, hipY), Offset(cx - kneeSpread, kneeY), Offset(cx - footX, groundY - jumpOffset), shorts, skin, u * 0.055f, true)
    drawLimb(Offset(cx + u * 0.06f, hipY), Offset(cx + kneeSpread, kneeY), Offset(cx + footX, groundY - jumpOffset), shorts, skin, u * 0.055f, true)

    // Badan
    drawRoundRect(
        color = shirt,
        topLeft = Offset(cx - u * 0.085f, shoulderY),
        size = Size(u * 0.17f, hipY - shoulderY + u * 0.03f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(u * 0.06f, u * 0.06f)
    )
    drawHead(Offset(cx, shoulderY - u * 0.088f), u * 0.070f, skin, hair)

    // Lengan lurus ke depan/atas jaga keseimbangan
    val armLift = raw * u * 0.09f
    drawLimb(Offset(cx - u * 0.075f, shoulderY + u * 0.03f), Offset(cx - u * 0.15f, shoulderY + u * 0.06f - armLift), Offset(cx - u * 0.20f, shoulderY + u * 0.03f - armLift), shirt, skin, u * 0.042f)
    drawLimb(Offset(cx + u * 0.075f, shoulderY + u * 0.03f), Offset(cx + u * 0.15f, shoulderY + u * 0.06f - armLift), Offset(cx + u * 0.20f, shoulderY + u * 0.03f - armLift), shirt, skin, u * 0.042f)
}

/** 5b. Push-Up tampak samping jelas */
private fun DrawScope.drawPushUpRep(
    t: Float,
    cx: Float,
    groundY: Float,
    u: Float,
    skin: Color,
    hair: Color,
    shirt: Color,
    shorts: Color
) {
    val dip = (sin(t * 2.5f - PI.toFloat() / 2f) + 1f) / 2f // 0..1 turun
    val bodyLift = u * (0.14f - dip * 0.08f)

    val footPos = Offset(cx - u * 0.27f, groundY - u * 0.02f)
    val handPos = Offset(cx + u * 0.18f, groundY - u * 0.02f)
    val shoulderPos = Offset(cx + u * 0.16f, groundY - bodyLift)
    val hipPos = Offset(cx - u * 0.04f, groundY - bodyLift * 0.68f)

    // Kaki lurus
    drawLine(color = shorts, start = hipPos, end = footPos, strokeWidth = u * 0.058f, cap = StrokeCap.Round)
    // Badan lurus
    drawLine(color = shirt, start = shoulderPos, end = hipPos, strokeWidth = u * 0.095f, cap = StrokeCap.Round)
    // Lengan menekuk saat push-up turun
    val elbowPos = Offset(shoulderPos.x - u * 0.05f - dip * u * 0.06f, (shoulderPos.y + handPos.y) / 2f)
    drawLimb(shoulderPos, elbowPos, handPos, shirt, skin, u * 0.044f)
    // Kepala
    drawHead(Offset(shoulderPos.x + u * 0.085f, shoulderPos.y - u * 0.035f), u * 0.062f, skin, hair)
}

/** 6. Kardio Jumping Jacks */
private fun DrawScope.drawJumpingJacks(
    t: Float,
    cx: Float,
    groundY: Float,
    u: Float,
    skin: Color,
    hair: Color,
    shirt: Color,
    shorts: Color,
    accent: Color
) {
    val open = (sin(t * 5.2f) + 1f) / 2f
    val jumpY = sin(t * 5.2f).coerceAtLeast(0f) * u * 0.055f

    val hipY = groundY - u * 0.31f - jumpY
    val shoulderY = hipY - u * 0.22f
    val footSpread = u * (0.04f + open * 0.16f)

    drawLimb(Offset(cx - u * 0.05f, hipY), Offset(cx - footSpread * 0.7f, groundY - u * 0.15f - jumpY), Offset(cx - footSpread, groundY - jumpY), shorts, skin, u * 0.052f, true)
    drawLimb(Offset(cx + u * 0.05f, hipY), Offset(cx + footSpread * 0.7f, groundY - u * 0.15f - jumpY), Offset(cx + footSpread, groundY - jumpY), shorts, skin, u * 0.052f, true)

    drawRoundRect(
        color = shirt,
        topLeft = Offset(cx - u * 0.08f, shoulderY),
        size = Size(u * 0.16f, u * 0.23f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(u * 0.06f, u * 0.06f)
    )
    drawHead(Offset(cx, shoulderY - u * 0.09f), u * 0.070f, skin, hair)

    // Lengan mengayun ke atas membentuk bintang
    val armAngle = -0.3f + open * 2.55f // bawah ke atas
    val armLen = u * 0.12f
    val lElbow = Offset(cx - u * 0.08f - sin(armAngle) * armLen, shoulderY + u * 0.02f + cos(armAngle) * armLen)
    val lHand = Offset(lElbow.x - sin(armAngle * 0.85f) * armLen * 0.85f, lElbow.y + cos(armAngle * 0.85f) * armLen * 0.85f)
    val rElbow = Offset(cx + u * 0.08f + sin(armAngle) * armLen, shoulderY + u * 0.02f + cos(armAngle) * armLen)
    val rHand = Offset(rElbow.x + sin(armAngle * 0.85f) * armLen * 0.85f, rElbow.y + cos(armAngle * 0.85f) * armLen * 0.85f)

    drawLimb(Offset(cx - u * 0.08f, shoulderY + u * 0.02f), lElbow, lHand, shirt, skin, u * 0.042f)
    drawLimb(Offset(cx + u * 0.08f, shoulderY + u * 0.02f), rElbow, rHand, shirt, skin, u * 0.042f)

    if (open > 0.88f) {
        drawCircle(color = accent.copy(alpha = 0.7f), radius = u * 0.025f, center = Offset(cx, shoulderY - u * 0.23f))
    }
}

/** 7a. HIIT High Knees (angkat lutut tinggi bergantian cepat) */
private fun DrawScope.drawHighKnees(
    t: Float,
    cx: Float,
    groundY: Float,
    u: Float,
    skin: Color,
    hair: Color,
    shirt: Color,
    shorts: Color,
    accent: Color
) {
    val step = sin(t * 7.5f)
    val bounce = abs(step) * u * 0.04f
    val hipY = groundY - u * 0.31f - bounce
    val shoulderY = hipY - u * 0.22f

    val leftHigh = step.coerceAtLeast(0f)
    val rightHigh = (-step).coerceAtLeast(0f)

    val lKnee = Offset(cx - u * 0.09f, hipY + u * (0.14f - leftHigh * 0.14f))
    val lFoot = Offset(cx - u * 0.09f, (lKnee.y + u * 0.15f).coerceAtMost(groundY))
    val rKnee = Offset(cx + u * 0.09f, hipY + u * (0.14f - rightHigh * 0.14f))
    val rFoot = Offset(cx + u * 0.09f, (rKnee.y + u * 0.15f).coerceAtMost(groundY))

    drawLimb(Offset(cx - u * 0.055f, hipY), lKnee, lFoot, shorts, skin, u * 0.052f, true)
    drawLimb(Offset(cx + u * 0.055f, hipY), rKnee, rFoot, shorts, skin, u * 0.052f, true)

    drawRoundRect(
        color = shirt,
        topLeft = Offset(cx - u * 0.082f, shoulderY),
        size = Size(u * 0.164f, u * 0.23f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(u * 0.06f, u * 0.06f)
    )
    drawHead(Offset(cx, shoulderY - u * 0.09f), u * 0.070f, skin, hair)

    // Lengan memompa berlawanan
    drawLimb(
        Offset(cx - u * 0.08f, shoulderY + u * 0.03f),
        Offset(cx - u * 0.14f, shoulderY + u * 0.11f),
        Offset(cx - u * 0.11f, shoulderY + u * (0.04f + leftHigh * 0.08f)),
        shirt, skin, u * 0.042f
    )
    drawLimb(
        Offset(cx + u * 0.08f, shoulderY + u * 0.03f),
        Offset(cx + u * 0.14f, shoulderY + u * 0.11f),
        Offset(cx + u * 0.11f, shoulderY + u * (0.04f + rightHigh * 0.08f)),
        shirt, skin, u * 0.042f
    )
    drawCircle(color = accent.copy(alpha = 0.6f), radius = u * 0.016f, center = Offset(cx + u * 0.20f, shoulderY - u * 0.04f))
}

/** 9a. Forearm Plank dengan garis keseimbangan inti */
private fun DrawScope.drawForearmPlank(
    t: Float,
    cx: Float,
    groundY: Float,
    u: Float,
    skin: Color,
    hair: Color,
    shirt: Color,
    shorts: Color,
    accent: Color
) {
    val breathe = sin(t * 2.5f) * u * 0.008f
    val shoulder = Offset(cx + u * 0.14f, groundY - u * 0.13f + breathe)
    val hip = Offset(cx - u * 0.05f, groundY - u * 0.11f + breathe)
    val foot = Offset(cx - u * 0.28f, groundY - u * 0.02f)
    val elbow = Offset(cx + u * 0.14f, groundY - u * 0.025f)
    val hand = Offset(cx + u * 0.24f, groundY - u * 0.025f)

    // Kaki lurus menumpu ujung jari kaki
    drawLine(color = shorts, start = hip, end = foot, strokeWidth = u * 0.056f, cap = StrokeCap.Round)
    // Badan horizontal lurus
    drawLine(color = shirt, start = shoulder, end = hip, strokeWidth = u * 0.095f, cap = StrokeCap.Round)
    // Lengan bawah menumpu di matras
    drawLimb(shoulder, elbow, hand, shirt, skin, u * 0.045f)
    // Kepala menatap matras ke depan
    drawHead(Offset(shoulder.x + u * 0.09f, shoulder.y - u * 0.025f), u * 0.060f, skin, hair, smiling = false)

    // Indikator core stabil
    drawCircle(
        color = accent.copy(alpha = 0.28f),
        radius = u * (0.045f + abs(sin(t * 2.5f)) * 0.015f),
        center = hip
    )
}

/** 9b. Bicycle Crunch */
private fun DrawScope.drawBicycleCrunch(
    t: Float,
    cx: Float,
    groundY: Float,
    u: Float,
    skin: Color,
    hair: Color,
    shirt: Color,
    shorts: Color
) {
    val pedal = sin(t * 4.5f)
    val hip = Offset(cx - u * 0.02f, groundY - u * 0.05f)
    val shoulder = Offset(cx - u * 0.17f, groundY - u * 0.14f - abs(pedal) * u * 0.02f)

    // Punggung bawah di matras, bahu sedikit terangkat
    drawLine(color = shirt, start = hip, end = shoulder, strokeWidth = u * 0.09f, cap = StrokeCap.Round)
    drawHead(Offset(shoulder.x - u * 0.055f, shoulder.y - u * 0.065f), u * 0.060f, skin, hair)

    // Kedua kaki mengayuh sepeda di udara
    val lPull = (pedal + 1f) / 2f
    val rPull = 1f - lPull
    val lKnee = Offset(cx + u * (0.14f - lPull * 0.14f), groundY - u * (0.12f + lPull * 0.07f))
    val lFoot = Offset(lKnee.x + u * 0.12f, groundY - u * (0.08f + lPull * 0.05f))
    val rKnee = Offset(cx + u * (0.14f - rPull * 0.14f), groundY - u * (0.12f + rPull * 0.07f))
    val rFoot = Offset(rKnee.x + u * 0.12f, groundY - u * (0.08f + rPull * 0.05f))

    drawLimb(hip, rKnee, rFoot, shorts.copy(alpha = 0.8f), skin.copy(alpha = 0.8f), u * 0.05f)
    drawLimb(hip, lKnee, lFoot, shorts, skin, u * 0.05f)

    // Siku mengarah ke lutut bergantian
    drawLimb(
        shoulder,
        Offset(shoulder.x + u * 0.09f, shoulder.y - u * 0.04f),
        Offset(shoulder.x + u * 0.02f, shoulder.y - u * 0.07f),
        shirt, skin, u * 0.04f
    )
}

/** Animasi Orang Merayakan (lompat gembira + tangan ke atas + konfeti) saat timer habis */
private fun DrawScope.drawCelebrationPerson(
    t: Float,
    cx: Float,
    groundY: Float,
    u: Float,
    skin: Color,
    hair: Color,
    shirt: Color,
    shorts: Color,
    accent: Color,
    primary: Color
) {
    val jump = abs(sin(t * 4.2f)) * u * 0.095f
    val sway = sin(t * 4.2f) * u * 0.02f

    val hipY = groundY - u * 0.32f - jump
    val shoulderY = hipY - u * 0.22f

    // Konfeti warna-warni beterbangan
    val confettiColors = listOf(primary, accent, Color(0xFFF43F5E), Color(0xFF38BDF8))
    for (i in 0 until 8) {
        val angle = (i * 0.785f) + t * 1.3f
        val dist = u * (0.28f + 0.06f * sin(t * 3f + i))
        val px = cx + cos(angle) * dist
        val py = (hipY - u * 0.15f) + sin(angle) * dist * 0.75f
        drawCircle(color = confettiColors[i % confettiColors.size], radius = u * 0.018f, center = Offset(px, py))
    }

    // Kaki melompat gembira
    drawLimb(Offset(cx - u * 0.055f, hipY), Offset(cx - u * 0.10f, groundY - u * 0.16f - jump), Offset(cx - u * 0.12f, groundY - jump), shorts, skin, u * 0.054f, true)
    drawLimb(Offset(cx + u * 0.055f, hipY), Offset(cx + u * 0.10f, groundY - u * 0.16f - jump), Offset(cx + u * 0.12f, groundY - jump), shorts, skin, u * 0.054f, true)

    // Badan
    drawRoundRect(
        color = shirt,
        topLeft = Offset(cx + sway - u * 0.085f, shoulderY),
        size = Size(u * 0.17f, u * 0.24f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(u * 0.06f, u * 0.06f)
    )
    drawHead(Offset(cx + sway, shoulderY - u * 0.095f), u * 0.074f, skin, hair)

    // Kedua tangan terangkat tinggi merayakan!
    val wave = sin(t * 6.5f) * u * 0.035f
    drawLimb(
        Offset(cx + sway - u * 0.075f, shoulderY + u * 0.02f),
        Offset(cx + sway - u * 0.16f, shoulderY - u * 0.08f),
        Offset(cx + sway - u * 0.20f, shoulderY - u * 0.21f + wave),
        shirt, skin, u * 0.044f
    )
    drawLimb(
        Offset(cx + sway + u * 0.075f, shoulderY + u * 0.02f),
        Offset(cx + sway + u * 0.16f, shoulderY - u * 0.08f),
        Offset(cx + sway + u * 0.20f, shoulderY - u * 0.21f - wave),
        shirt, skin, u * 0.044f
    )
}
