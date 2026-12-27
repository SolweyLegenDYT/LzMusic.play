package com.example.ui.components

import android.net.Uri
import android.widget.VideoView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppBackgroundType
import com.example.data.model.BackgroundConfig
import com.example.ui.theme.LocalLzPalette
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonLavender
import com.example.ui.theme.NeonMint
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonRainbowStops
import com.example.ui.theme.NeonSky

@Composable
fun rememberAnimatedRainbowBrush(widthPx: Float = 700f): Brush {
    val transition = rememberInfiniteTransition(label = "neon_rainbow")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = widthPx,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rainbow_shift"
    )
    return Brush.linearGradient(
        colors = NeonRainbowStops,
        start = Offset(shift - widthPx, 0f),
        end = Offset(shift + widthPx, widthPx * 0.45f)
    )
}

@Composable
fun RainbowGradientText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    maxLines: Int = 1
) {
    val brush = rememberAnimatedRainbowBrush()
    Text(
        text = text,
        style = style.copy(brush = brush),
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    borderColor: Color? = null,
    containerColor: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalLzPalette.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor ?: palette.glassSurface,
        border = BorderStroke(1.dp, borderColor ?: palette.glassBorder)
    ) {
        Box(content = content)
    }
}

val BackgroundGradientPresets: List<List<Color>> = listOf(
    listOf(Color(0xFF140B29), Color(0xFF28113E), Color(0xFF0E233A)), // Aura Violet
    listOf(Color(0xFF1F0C24), Color(0xFF3E1636), Color(0xFF142A33)), // Sunset Rose
    listOf(Color(0xFF091B26), Color(0xFF11353B), Color(0xFF21143B)), // Mint Nebula
    listOf(Color(0xFF241B0A), Color(0xFF361630), Color(0xFF121836))  // Golden Dusk
)

val BackgroundSolidPresets: List<Long> = listOf(
    0xFF090812, 0xFF140F29, 0xFF0B1C26, 0xFF220E1E, 0xFF10211B, 0xFF2A2438
)

@Composable
fun AmbientBackground(
    config: BackgroundConfig,
    darkMode: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (config.type) {
            AppBackgroundType.GALAXY -> {
                if (darkMode) {
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_galaxy_bg)
                    } else null
                    AsyncImage(
                        model = R.drawable.img_galaxy_bg,
                        contentDescription = null,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Soft subtle pastel neon aura wash
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0x440B0818),
                                        Color(0x66090814),
                                        Color(0xCC070610)
                                    )
                                )
                            )
                    )
                } else {
                    LightAuroraBackground()
                }
            }

            AppBackgroundType.GRADIENT -> {
                val colors = BackgroundGradientPresets[config.gradientIndex.coerceIn(0, BackgroundGradientPresets.lastIndex)]
                val applied = if (darkMode) colors else listOf(
                    Color(0xFFFBEAF5), Color(0xFFECE6FF), Color(0xFFE3F4FF)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(applied))
                )
            }

            AppBackgroundType.SOLID -> {
                val baseColor = if (darkMode) Color(config.solidColorHex) else Color(0xFFF4F3FB)
                Box(modifier = Modifier.fillMaxSize().background(baseColor))
            }

            AppBackgroundType.PHOTO -> {
                val uriStr = config.mediaUri
                if (!uriStr.isNullOrBlank()) {
                    AsyncImage(
                        model = Uri.parse(uriStr),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(if (darkMode) Color(0x88080710) else Color(0x88FFFFFF))
                    )
                } else {
                    LightOrDarkFallback(darkMode)
                }
            }

            AppBackgroundType.VIDEO -> {
                val uriStr = config.mediaUri
                if (!uriStr.isNullOrBlank()) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                setOnPreparedListener { mp ->
                                    mp.isLooping = true
                                    mp.setVolume(0f, 0f)
                                    start()
                                }
                                runCatching { setVideoURI(Uri.parse(uriStr)) }
                            }
                        },
                        update = { vv ->
                            if (!vv.isPlaying) {
                                runCatching { vv.start() }
                            }
                        }
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(if (darkMode) Color(0x88080710) else Color(0x88FFFFFF))
                    )
                } else {
                    LightOrDarkFallback(darkMode)
                }
            }
        }

        // Subtle ambient neon bokeh orbs (very soft, not loud)
        val orbAlpha = if (darkMode) 0.14f else 0.18f
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(NeonPink.copy(alpha = orbAlpha), Color.Transparent),
                        center = Offset(120f, 220f),
                        radius = 520f
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(NeonSky.copy(alpha = orbAlpha * 0.9f), Color.Transparent),
                        center = Offset(920f, 950f),
                        radius = 580f
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(NeonMint.copy(alpha = orbAlpha * 0.65f), Color.Transparent),
                        center = Offset(260f, 1800f),
                        radius = 540f
                    )
                )
        )
        content()
    }
}

@Composable
private fun LightAuroraBackground() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFFFDF2F8),
                        Color(0xFFF1ECFF),
                        Color(0xFFEAF7FF),
                        Color(0xFFECFFF7)
                    )
                )
            )
    )
}

@Composable
private fun LightOrDarkFallback(darkMode: Boolean) {
    val colors = if (darkMode) {
        listOf(Color(0xFF0E0B1D), Color(0xFF1A1235), Color(0xFF0B1C2D))
    } else {
        listOf(Color(0xFFFDF2F8), Color(0xFFEEE8FF), Color(0xFFE8F7FF))
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors))
            .blur(0.dp)
    )
}

fun softGlowColors(): List<Color> = listOf(NeonPink, NeonLavender, NeonSky, NeonMint, NeonGold)
