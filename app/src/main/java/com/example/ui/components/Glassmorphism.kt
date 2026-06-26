package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun NeonGlowBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ambient_glow")
    
    // Animate coordinates for slow-drifting neon particles in background
    val offset1X by infiniteTransition.animateFloat(
        initialValue = -100f,
        targetValue = 200f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cyan_x"
    )
    val offset1Y by infiniteTransition.animateFloat(
        initialValue = -50f,
        targetValue = 300f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cyan_y"
    )

    val offset2X by infiniteTransition.animateFloat(
        initialValue = 400f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "violet_x"
    )
    val offset2Y by infiniteTransition.animateFloat(
        initialValue = 200f,
        targetValue = -100f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "violet_y"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ImmersiveBackground)
    ) {
        // Floating Cyan Ambient light sphere
        Box(
            modifier = Modifier
                .offset(x = offset1X.dp, y = offset1Y.dp)
                .size(350.dp)
                .blur(120.dp)
                .background(NeonCyan.copy(alpha = 0.14f), RoundedCornerShape(200.dp))
        )

        // Floating Violet Ambient light sphere
        Box(
            modifier = Modifier
                .offset(x = offset2X.dp, y = offset2Y.dp)
                .size(400.dp)
                .blur(140.dp)
                .background(NeonViolet.copy(alpha = 0.14f), RoundedCornerShape(200.dp))
        )

        content()
    }
}

@Composable
fun TitaniumGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    borderWidth: Dp = 1.dp,
    glowColor: Color = Color.Transparent,
    content: @Composable ColumnScope.() -> Unit
) {
    val brush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.12f),
            Color.White.copy(alpha = 0.02f)
        )
    )

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.22f),
            Color.White.copy(alpha = 0.04f),
            glowColor.copy(alpha = 0.25f),
            Color.White.copy(alpha = 0.06f)
        )
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(brush)
            .border(borderWidth, borderBrush, RoundedCornerShape(cornerRadius))
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            content()
        }
    }
}

@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = true,
    isEnabled: Boolean = true
) {
    val buttonBg = if (isPrimary) {
        Brush.horizontalGradient(colors = listOf(NeonCyan.copy(alpha = 0.25f), NeonViolet.copy(alpha = 0.25f)))
    } else {
        Brush.horizontalGradient(colors = listOf(GlassBg, GlassBg))
    }

    val buttonBorder = Brush.linearGradient(
        colors = if (isPrimary) {
            listOf(NeonCyan.copy(alpha = 0.45f), NeonViolet.copy(alpha = 0.45f))
        } else {
            listOf(Color.White.copy(alpha = 0.15f), Color.White.copy(alpha = 0.05f))
        }
    )

    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(if (isEnabled) buttonBg else Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.05f), Color.White.copy(alpha = 0.05f))))
            .border(1.dp, buttonBorder, shape)
            .clickable(enabled = isEnabled) { onClick() }
            .padding(vertical = 12.dp, horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isEnabled) TextPrimary else TextSecondary,
            fontSize = 15.sp,
            style = androidx.compose.material3.MaterialTheme.typography.labelLarge
        )
    }
}
