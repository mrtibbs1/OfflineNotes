package com.aeronotes.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---- Palette -------------------------------------------------------------

val Navy = Color(0xFF0B2A4A)
val AeroBlue = Color(0xFF2A8BD8)
val Danger = Color(0xFFB23A3A)
val DialogGlass = Color(0xFFEAF5FD)

val TabShape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)

/** Soft cyan halo behind white text, like Windows 7 title text. */
val GlowText = TextStyle(
    shadow = Shadow(color = Color(0xCC9FE3FF), offset = Offset(0f, 0f), blurRadius = 14f)
)

@Composable
fun AeroTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = AeroBlue,
            onPrimary = Color.White,
            surface = DialogGlass,
            onSurface = Navy,
            surfaceContainerHigh = DialogGlass
        ),
        content = content
    )
}

// ---- Glass building blocks ----------------------------------------------

/** The bright reflective band across the top of every Aero surface. */
private fun Modifier.gloss(maxHeight: Float = Float.MAX_VALUE): Modifier = drawBehind {
    val h = minOf(size.height / 2f, maxHeight)
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.50f), Color.White.copy(alpha = 0.06f)),
            startY = 0f,
            endY = h
        ),
        size = Size(size.width, h)
    )
}

/** Translucent frosted glass with a white edge and top gloss. */
fun Modifier.aeroGlass(
    shape: Shape = RoundedCornerShape(14.dp),
    strong: Boolean = false
): Modifier = this
    .clip(shape)
    .background(
        Brush.verticalGradient(
            if (strong) listOf(Color.White.copy(alpha = 0.62f), Color.White.copy(alpha = 0.38f))
            else listOf(Color.White.copy(alpha = 0.30f), Color.White.copy(alpha = 0.12f))
        )
    )
    .gloss(maxHeight = 90f)
    .border(
        1.dp,
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.95f), Color.White.copy(alpha = 0.35f))),
        shape
    )

/** Deep blue sky gradient with aurora glows and light ribbons. */
@Composable
fun AeroBackground(content: @Composable BoxScope.() -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF06305F), Color(0xFF1666B3), Color(0xFF5DB8EC), Color(0xFFA9E2F7))
                )
            )
            .drawBehind {
                val w = size.width
                val h = size.height
                val c1 = Offset(w * 0.1f, h * 0.15f)
                drawCircle(
                    Brush.radialGradient(listOf(Color(0x6687E8FF), Color.Transparent), center = c1, radius = w),
                    radius = w, center = c1
                )
                val c2 = Offset(w * 0.95f, h * 0.85f)
                drawCircle(
                    Brush.radialGradient(listOf(Color(0x5566FFC4), Color.Transparent), center = c2, radius = w * 0.8f),
                    radius = w * 0.8f, center = c2
                )
                val ribbon = Brush.horizontalGradient(
                    listOf(Color.White.copy(alpha = 0.03f), Color.White.copy(alpha = 0.20f), Color.White.copy(alpha = 0.03f))
                )
                drawPath(Path().apply {
                    moveTo(0f, h * 0.50f)
                    cubicTo(w * 0.3f, h * 0.40f, w * 0.7f, h * 0.68f, w, h * 0.55f)
                    lineTo(w, h * 0.61f)
                    cubicTo(w * 0.7f, h * 0.76f, w * 0.3f, h * 0.48f, 0f, h * 0.57f)
                    close()
                }, ribbon)
                drawPath(Path().apply {
                    moveTo(0f, h * 0.62f)
                    cubicTo(w * 0.35f, h * 0.55f, w * 0.65f, h * 0.80f, w, h * 0.70f)
                    lineTo(w, h * 0.73f)
                    cubicTo(w * 0.65f, h * 0.84f, w * 0.35f, h * 0.60f, 0f, h * 0.66f)
                    close()
                }, ribbon)
            },
        content = content
    )
}

/** Glossy blue Windows 7–style button. */
@Composable
fun AeroButton(
    text: String,
    modifier: Modifier = Modifier,
    small: Boolean = false,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xFF9BDDFF), Color(0xFF3A9BE6), Color(0xFF1563B0))))
            .gloss()
            .border(1.dp, Color(0xFF0C4A86), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = if (small) 12.dp else 18.dp, vertical = if (small) 6.dp else 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = Color.White,
            fontSize = if (small) 13.sp else 16.sp,
            fontWeight = FontWeight.SemiBold,
            style = TextStyle(shadow = Shadow(Color(0x99002850), Offset(0f, 1.5f), 3f))
        )
    }
}

/** Glass orb checkbox: pale blue when open, glossy green when done. */
@Composable
fun AeroCheck(checked: Boolean) {
    Box(
        Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(
                if (checked) Brush.verticalGradient(listOf(Color(0xFFB8F5A0), Color(0xFF3FB43A), Color(0xFF1F7D22)))
                else Brush.verticalGradient(listOf(Color.White, Color(0xFFD6ECFA)))
            )
            .gloss()
            .border(1.dp, if (checked) Color(0xFF1A6B1D) else Color(0xFF7FAFD6), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (checked) Text("✓", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}
