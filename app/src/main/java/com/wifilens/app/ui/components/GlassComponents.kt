package com.wifilens.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wifilens.app.ui.theme.LocalGlassColors

/**
 * Ambient layered backdrop creating subtle Liquid Glass depth in both light and dark themes.
 */
@Composable
fun LiquidGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val g = LocalGlassColors.current
    val glowPrimary = if (g.isDark) Color(0x280A84FF) else Color(0x180A84FF)
    val glowSecondary = if (g.isDark) Color(0x1A5AC8FA) else Color(0x145AC8FA)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(g.backgroundTop, g.backgroundBottom)
                )
            )
            .background(
                Brush.radialGradient(
                    colors = listOf(glowPrimary, Color.Transparent),
                    center = Offset(180f, 140f),
                    radius = 780f
                )
            )
            .background(
                Brush.radialGradient(
                    colors = listOf(glowSecondary, Color.Transparent),
                    center = Offset(920f, 1100f),
                    radius = 720f
                )
            )
    ) {
        content()
    }
}

/**
 * Signature translucent Liquid Glass card with specular top highlight and razor border.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    elevated: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val g = LocalGlassColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val bg = if (elevated) g.cardSurfaceElevated else g.cardSurface
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            g.specularHighlight,
            g.cardBorder,
            g.cardBorder.copy(alpha = g.cardBorder.alpha * 0.5f)
        )
    )

    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Column(
        modifier = modifier
            .shadow(
                elevation = if (g.isDark) 6.dp else 8.dp,
                shape = shape,
                ambientColor = if (g.isDark) Color(0x66000000) else Color(0x1A0F172A),
                spotColor = if (g.isDark) Color(0x66000000) else Color(0x1A0F172A)
            )
            .clip(shape)
            .background(bg)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .then(clickMod)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun GlassChip(
    label: String,
    selected: Boolean = false,
    accentColor: Color? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val g = LocalGlassColors.current
    val activeColor = accentColor ?: g.accent
    val bg = if (selected) activeColor.copy(alpha = if (g.isDark) 0.24f else 0.14f) else g.cardSurface
    val borderColor = if (selected) activeColor.copy(alpha = 0.65f) else g.cardBorder
    val textColor = if (selected) activeColor else g.textSecondary
    val shape = RoundedCornerShape(999.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(1.dp, borderColor, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 13.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val g = LocalGlassColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = g.textPrimary
        )
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = g.accent,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun KeyValueRow(
    label: String,
    value: String,
    valueColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val g = LocalGlassColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = g.textSecondary
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = valueColor ?: g.textPrimary
        )
    }
}

@Composable
fun GlassDivider(modifier: Modifier = Modifier) {
    val g = LocalGlassColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(0.75.dp)
            .background(g.divider)
    )
}
