package com.example.ui.components

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R

@Composable
fun ArtworkView(
    @DrawableRes coverRes: Int,
    tintColor: Color,
    modifier: Modifier = Modifier,
    customUri: String? = null,
    cornerRadius: Dp = 16.dp,
    contentDescription: String = stringResource(R.string.cd_album_cover),
    showNeonBorder: Boolean = false
) {
    val shape = RoundedCornerShape(cornerRadius)
    val fallbackPainter = if (LocalInspectionMode.current || !customUri.isNullOrBlank()) {
        painterResource(coverRes)
    } else null

    Box(
        modifier = modifier
            .clip(shape)
            .then(
                if (showNeonBorder) {
                    Modifier.border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(listOf(tintColor.copy(alpha = 0.85f), Color.White.copy(alpha = 0.35f))),
                        shape = shape
                    )
                } else Modifier
            )
    ) {
        AsyncImage(
            model = if (!customUri.isNullOrBlank()) Uri.parse(customUri) else coverRes,
            contentDescription = contentDescription,
            placeholder = fallbackPainter,
            error = fallbackPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Subtle color-harmonizing glaze so repeated base covers feel unique per track
        if (customUri.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                tintColor.copy(alpha = 0.14f),
                                Color.Transparent,
                                tintColor.copy(alpha = 0.22f)
                            )
                        )
                    )
            )
        }
    }
}
