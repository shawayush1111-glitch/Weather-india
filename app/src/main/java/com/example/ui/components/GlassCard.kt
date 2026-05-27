package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    borderWidth: Dp = 1.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)

    val glassBackground = Brush.verticalGradient(
        colors = listOf(
            Color(0x1EFFFFFF), // Frosted light white
            Color(0x0CFFFFFF)  // Very dark subtle white
        )
    )

    val glassBorder = Brush.linearGradient(
        colors = listOf(
            Color(0x48FFFFFF), // Shimmery top edge
            Color(0x10FFFFFF), // Faded middle
            Color(0x08FFFFFF)  // Soft bottom edge
        )
    )

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Surface(
        modifier = modifier
            .clip(shape)
            .background(glassBackground)
            .then(clickableModifier),
        color = Color.Transparent,
        shape = shape,
        border = BorderStroke(borderWidth, glassBorder)
    ) {
        Box(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}
