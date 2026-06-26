package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*
import kotlin.math.sin

@Composable
fun AikoAvatar(
    mood: String,
    level: Int,
    isListening: Boolean = false,
    isSpeaking: Boolean = false,
    selectedOutfit: String = "none",
    selectedAura: String = "none",
    currentFormId: String = "Form 1",
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "avatar_idle")
    
    // Floating Translation Y animation
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = EaseInOutQuad),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floating"
    )

    // Inner Core scale pulse (pulses faster if excited, slower if tired)
    val pulseDuration = when (mood) {
        "excited" -> 1000
        "tired" -> 4000
        else -> 2000
    }
    val coreScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(pulseDuration, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "core_pulse"
    )

    // Orbit Ring Rotation
    val rotationOuter by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outer_spin"
    )

    val rotationInner by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(4500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "inner_spin"
    )

    // Dynamic core color matching the 15 distinct evolution forms or fallback mood
    val baseCoreColor = when (currentFormId) {
        "Form 1" -> NeonCyan
        "Form 2" -> NeonViolet
        "Form 3" -> AccentGold
        "Form 4" -> NeonCyan
        "Form 5" -> NeonViolet
        "Form 6" -> AccentGreen
        "Form 7" -> NeonCyan
        "Form 8" -> NeonViolet
        "Form 9" -> AccentGold
        "Form 10" -> AccentGreen
        "Form 11" -> AccentRed
        "Form 12" -> NeonCyan
        "Form 13" -> NeonViolet
        "Form 14" -> AccentGold
        "Form 15" -> AccentGreen
        else -> when (mood) {
            "happy" -> NeonCyan
            "proud" -> NeonViolet
            "sulky" -> Color(0xFF4169E1) // Royal Blue
            "excited" -> AccentGreen
            "tired" -> Color(0xFF708090) // Slate Grey
            "curious" -> AccentGold
            else -> NeonCyan
        }
    }

    val coreColor by animateColorAsState(
        targetValue = baseCoreColor,
        animationSpec = tween(1000),
        label = "core_color"
    )

    // Stage evolution parameters
    val ringCount = when {
        level <= 1 -> 1 // Hatchling
        level <= 2 -> 2 // Apprentice
        level <= 4 -> 3 // Specialist
        else -> 4       // Master & Legendary
    }

    Box(
        modifier = modifier
            .size(180.dp)
            .offset(y = floatOffset.dp),
        contentAlignment = Alignment.Center
    ) {
        // Core Canvas rendering orbital circles and the energy orb
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = size.width / 4f

            // 0. Draw selected custom aura glow behind everything
            if (selectedAura != "none") {
                val auraColor = when (selectedAura) {
                    "cyan" -> NeonCyan
                    "red" -> AccentRed
                    "gold" -> AccentGold
                    else -> NeonCyan
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(auraColor.copy(alpha = 0.4f), auraColor.copy(alpha = 0.15f), Color.Transparent),
                        center = center,
                        radius = baseRadius * 2.5f
                    ),
                    center = center,
                    radius = baseRadius * 2.5f
                )
            }

            // 1. Draw outer glowing pulse if speaking
            if (isSpeaking || isListening) {
                val rippleScale = if (isSpeaking) coreScale * 1.3f else coreScale * 1.15f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(coreColor.copy(alpha = 0.35f), Color.Transparent),
                        center = center,
                        radius = baseRadius * rippleScale * 1.6f
                    ),
                    center = center,
                    radius = baseRadius * rippleScale * 1.6f
                )
            }

            // 2. Draw Evolving Orbiting Gyroscope Rings based on Companion level
            for (i in 0 until ringCount) {
                val radiusFactor = 1.3f + (i * 0.25f)
                val spin = if (i % 2 == 0) rotationOuter else rotationInner
                val sweep = 180f - (i * 20f)

                rotate(degrees = spin + (i * 45f), pivot = center) {
                    drawArc(
                        color = coreColor.copy(alpha = 0.15f + (i * 0.05f)),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 2.dp.toPx())
                    )

                    // Rotating accent dashes representing the brushed metal brackets
                    drawArc(
                        color = coreColor.copy(alpha = 0.65f),
                        startAngle = 0f,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round),
                        size = Size(
                            baseRadius * radiusFactor * 2f,
                            baseRadius * radiusFactor * 1.6f
                        ),
                        topLeft = Offset(
                            center.x - baseRadius * radiusFactor,
                            center.y - baseRadius * radiusFactor * 0.8f
                        )
                    )
                }
            }

            // 3. Draw Core Glow Sphere
            val activeCoreRadius = baseRadius * coreScale
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        coreColor.copy(alpha = 0.9f),
                        coreColor.copy(alpha = 0.4f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = activeCoreRadius * 1.2f
                ),
                center = center,
                radius = activeCoreRadius * 1.2f
            )

            // Inner solid capsule
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.45f), coreColor)
                ),
                center = center,
                radius = activeCoreRadius * 0.8f
            )

            // 4. Drawing dynamic expressive eyes on canvas based on mood
            val eyeSpacing = activeCoreRadius * 0.35f
            val eyeYOffset = center.y - (activeCoreRadius * 0.1f)
            val eyeSize = 4.dp.toPx()

            when (mood) {
                "excited" -> {
                    // ^ ^ eyes
                    drawArc(
                        color = Color.White,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(center.x - eyeSpacing - eyeSize, eyeYOffset - eyeSize),
                        size = Size(eyeSize * 2, eyeSize * 2),
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color.White,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(center.x + eyeSpacing - eyeSize, eyeYOffset - eyeSize),
                        size = Size(eyeSize * 2, eyeSize * 2),
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                    // Cheerful mouth
                    drawArc(
                        color = Color.White,
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(center.x - 6.dp.toPx(), center.y + 4.dp.toPx()),
                        size = Size(12.dp.toPx(), 8.dp.toPx()),
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                "sulky" -> {
                    // / \ slanted eyes
                    drawLine(
                        color = Color.White.copy(alpha = 0.9f),
                        start = Offset(center.x - eyeSpacing - 5.dp.toPx(), eyeYOffset - 3.dp.toPx()),
                        end = Offset(center.x - eyeSpacing + 3.dp.toPx(), eyeYOffset + 2.dp.toPx()),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.9f),
                        start = Offset(center.x + eyeSpacing + 5.dp.toPx(), eyeYOffset - 3.dp.toPx()),
                        end = Offset(center.x + eyeSpacing - 3.dp.toPx(), eyeYOffset + 2.dp.toPx()),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    // Small flat line mouth
                    drawLine(
                        color = Color.White,
                        start = Offset(center.x - 4.dp.toPx(), center.y + 6.dp.toPx()),
                        end = Offset(center.x + 4.dp.toPx(), center.y + 6.dp.toPx()),
                        strokeWidth = 2.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                "tired" -> {
                    // - - closed sleepy eyes
                    drawLine(
                        color = Color.White.copy(alpha = 0.8f),
                        start = Offset(center.x - eyeSpacing - 5.dp.toPx(), eyeYOffset),
                        end = Offset(center.x - eyeSpacing + 5.dp.toPx(), eyeYOffset),
                        strokeWidth = 3.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.8f),
                        start = Offset(center.x + eyeSpacing - 5.dp.toPx(), eyeYOffset),
                        end = Offset(center.x + eyeSpacing + 5.dp.toPx(), eyeYOffset),
                        strokeWidth = 3.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    // Sleepy open dot mouth
                    drawCircle(
                        color = Color.White.copy(alpha = 0.8f),
                        center = Offset(center.x, center.y + 7.dp.toPx()),
                        radius = 2.5.dp.toPx()
                    )
                }

                "curious" -> {
                    // O ? eyes (one big, one small)
                    drawCircle(
                        color = Color.White,
                        center = Offset(center.x - eyeSpacing, eyeYOffset),
                        radius = 4.5.dp.toPx()
                    )
                    drawCircle(
                        color = Color.White,
                        center = Offset(center.x + eyeSpacing, eyeYOffset),
                        radius = 2.5.dp.toPx()
                    )
                    // Diagonal mouth
                    drawLine(
                        color = Color.White,
                        start = Offset(center.x - 3.dp.toPx(), center.y + 7.dp.toPx()),
                        end = Offset(center.x + 3.dp.toPx(), center.y + 4.dp.toPx()),
                        strokeWidth = 2.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                else -> {
                    // "happy" / "proud" standard kind eyes
                    drawCircle(
                        color = Color.White,
                        center = Offset(center.x - eyeSpacing, eyeYOffset),
                        radius = 4.dp.toPx()
                    )
                    drawCircle(
                        color = Color.White,
                        center = Offset(center.x + eyeSpacing, eyeYOffset),
                        radius = 4.dp.toPx()
                    )
                    // Sweet curved smile
                    drawArc(
                        color = Color.White,
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(center.x - 6.dp.toPx(), center.y + 2.dp.toPx()),
                        size = Size(12.dp.toPx(), 7.dp.toPx()),
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }

            // 5. Draw selected custom outfits (hats) on top of the companion head
            if (selectedOutfit != "none") {
                val hatBaseY = center.y - activeCoreRadius * 0.72f
                when (selectedOutfit) {
                    "classic_hat" -> {
                        // Top hat brim
                        drawRect(
                            color = Color(0xFF2C3E50),
                            topLeft = Offset(center.x - activeCoreRadius * 0.65f, hatBaseY),
                            size = Size(activeCoreRadius * 1.3f, 6.dp.toPx())
                        )
                        // Top hat crown
                        drawRect(
                            color = Color(0xFF2C3E50),
                            topLeft = Offset(center.x - activeCoreRadius * 0.45f, hatBaseY - activeCoreRadius * 0.65f),
                            size = Size(activeCoreRadius * 0.9f, activeCoreRadius * 0.65f)
                        )
                        // Red ribbon
                        drawRect(
                            color = AccentRed,
                            topLeft = Offset(center.x - activeCoreRadius * 0.45f, hatBaseY - 6.dp.toPx()),
                            size = Size(activeCoreRadius * 0.9f, 6.dp.toPx())
                        )
                    }
                    "wizard_hat" -> {
                        // Conical wizard hat
                        val path = androidx.compose.ui.graphics.Path().apply {
                            moveTo(center.x, hatBaseY - activeCoreRadius * 0.95f) // Tip
                            lineTo(center.x - activeCoreRadius * 0.55f, hatBaseY) // Left Base
                            lineTo(center.x + activeCoreRadius * 0.55f, hatBaseY) // Right Base
                            close()
                        }
                        drawPath(
                            path = path,
                            color = NeonViolet
                        )
                        // Golden ribbon
                        drawRect(
                            color = AccentGold,
                            topLeft = Offset(center.x - activeCoreRadius * 0.4f, hatBaseY - 6.dp.toPx()),
                            size = Size(activeCoreRadius * 0.8f, 6.dp.toPx())
                        )
                    }
                    "crown" -> {
                        // Bottom crown band
                        drawRect(
                            color = AccentGold,
                            topLeft = Offset(center.x - activeCoreRadius * 0.5f, hatBaseY - 8.dp.toPx()),
                            size = Size(activeCoreRadius * 1.0f, 8.dp.toPx())
                        )
                        // Peaks
                        val path = androidx.compose.ui.graphics.Path().apply {
                            moveTo(center.x - activeCoreRadius * 0.5f, hatBaseY - 8.dp.toPx())
                            lineTo(center.x - activeCoreRadius * 0.5f, hatBaseY - activeCoreRadius * 0.45f)
                            lineTo(center.x - activeCoreRadius * 0.25f, hatBaseY - 8.dp.toPx())
                            lineTo(center.x, hatBaseY - activeCoreRadius * 0.55f)
                            lineTo(center.x + activeCoreRadius * 0.25f, hatBaseY - 8.dp.toPx())
                            lineTo(center.x + activeCoreRadius * 0.5f, hatBaseY - activeCoreRadius * 0.45f)
                            lineTo(center.x + activeCoreRadius * 0.5f, hatBaseY - 8.dp.toPx())
                            close()
                        }
                        drawPath(
                            path = path,
                            color = AccentGold
                        )
                    }
                    "halo" -> {
                        // Floating neural halo ring
                        drawArc(
                            color = AccentGold.copy(alpha = 0.85f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(center.x - activeCoreRadius * 0.65f, hatBaseY - activeCoreRadius * 0.45f),
                            size = Size(activeCoreRadius * 1.3f, activeCoreRadius * 0.25f),
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }
                }
            }
        }
    }
}
