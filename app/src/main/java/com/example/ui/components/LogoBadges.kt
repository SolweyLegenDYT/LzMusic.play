package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.NeonLogoStyle
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonLavender
import com.example.ui.theme.NeonMint
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonSky
import com.example.ui.theme.OutfitFontFamily

@Composable
fun LzLogoBadge(
    style: NeonLogoStyle,
    customUri: String? = null,
    size: Dp = 42.dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(size * 0.30f)
    val rimBrush = Brush.linearGradient(listOf(NeonPink, NeonLavender, NeonSky, NeonMint, NeonGold))

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Color(0xFF0E0C1C))
            .border(1.5.dp, rimBrush, shape),
        contentAlignment = Alignment.Center
    ) {
        if (style == NeonLogoStyle.CUSTOM && !customUri.isNullOrBlank()) {
            AsyncImage(
                model = Uri.parse(customUri),
                contentDescription = stringResource(R.string.cd_app_logo),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            when (style) {
                NeonLogoStyle.PRISM, NeonLogoStyle.CUSTOM -> {
                    Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.16f)) {
                        val path = Path().apply {
                            moveTo(this@Canvas.size.width * 0.5f, this@Canvas.size.height * 0.05f)
                            lineTo(this@Canvas.size.width * 0.94f, this@Canvas.size.height * 0.85f)
                            lineTo(this@Canvas.size.width * 0.06f, this@Canvas.size.height * 0.85f)
                            close()
                        }
                        drawPath(
                            path = path,
                            brush = Brush.linearGradient(listOf(NeonPink, NeonLavender, NeonSky)),
                            style = Stroke(width = 4.dp.toPx() * (size / 42.dp).coerceAtLeast(0.55f), cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = "LZ",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = (size.value * 0.30f).sp,
                        color = Color.White,
                        modifier = Modifier.padding(top = size * 0.16f)
                    )
                }

                NeonLogoStyle.WAVE -> {
                    Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.18f)) {
                        val w = this.size.width
                        val h = this.size.height
                        val barHeights = listOf(0.4f, 0.85f, 0.6f, 0.95f, 0.5f)
                        val barW = w / 7.5f
                        val gap = (w - barW * barHeights.size) / (barHeights.size - 1)
                        val colors = listOf(NeonPink, NeonLavender, NeonSky, NeonMint, NeonGold)
                        barHeights.forEachIndexed { idx, frac ->
                            val bh = h * frac
                            val x = idx * (barW + gap)
                            drawRoundRect(
                                color = colors[idx],
                                topLeft = Offset(x, (h - bh) / 2f),
                                size = Size(barW, bh),
                                cornerRadius = CornerRadius(barW, barW)
                            )
                        }
                    }
                }

                NeonLogoStyle.VINYL -> {
                    Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.14f)) {
                        val r = this.size.minDimension / 2f
                        val c = center
                        drawCircle(
                            brush = Brush.sweepGradient(listOf(NeonPink, NeonLavender, NeonSky, NeonMint, NeonGold, NeonPink)),
                            radius = r,
                            style = Stroke(width = r * 0.32f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.85f),
                            radius = r * 0.25f,
                            center = c
                        )
                    }
                }

                NeonLogoStyle.PULSE -> {
                    Box(
                        modifier = Modifier
                            .size(size * 0.70f)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(NeonPink, NeonLavender, Color.Transparent))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Lz",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = (size.value * 0.38f).sp,
                            color = Color.White
                        )
                    }
                }

                NeonLogoStyle.ORBIT -> {
                    Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.15f)) {
                        val w = this.size.width
                        val h = this.size.height
                        drawOval(
                            brush = Brush.linearGradient(listOf(NeonSky, NeonMint)),
                            topLeft = Offset(0f, h * 0.22f),
                            size = Size(w, h * 0.56f),
                            style = Stroke(width = 2.6.dp.toPx() * (size / 42.dp).coerceAtLeast(0.55f))
                        )
                        drawCircle(
                            brush = Brush.linearGradient(listOf(NeonPink, NeonGold)),
                            radius = w * 0.22f,
                            center = center
                        )
                    }
                }

                NeonLogoStyle.CROWN -> {
                    Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.18f)) {
                        val w = this.size.width
                        val h = this.size.height
                        val p = Path().apply {
                            moveTo(w * 0.5f, 0f)
                            lineTo(w * 0.63f, h * 0.37f)
                            lineTo(w, h * 0.5f)
                            lineTo(w * 0.63f, h * 0.63f)
                            lineTo(w * 0.5f, h)
                            lineTo(w * 0.37f, h * 0.63f)
                            lineTo(0f, h * 0.5f)
                            lineTo(w * 0.37f, h * 0.37f)
                            close()
                        }
                        drawPath(
                            path = p,
                            brush = Brush.linearGradient(listOf(NeonGold, NeonPink, NeonLavender))
                        )
                    }
                }
            }
        }
    }
}
