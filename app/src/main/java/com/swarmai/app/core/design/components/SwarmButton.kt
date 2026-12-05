package com.swarmai.app.core.design.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.swarmai.app.core.design.theme.rememberReduceMotion

enum class SwarmButtonStyle { Primary, Secondary, Ghost }

enum class SwarmButtonSize(val height: Dp, val padding: Dp, val corner: Dp) {
    Compact(38.dp, 12.dp, 10.dp),
    Medium(44.dp, 16.dp, 10.dp),
    Large(48.dp, 18.dp, 12.dp),
}

/**
 * Nút SWARM AI — đồng bộ kích thước, góc bo, không bóng.
 * Primary = nền lavender; Secondary = viền; Ghost = text.
 */
@Composable
fun SwarmButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    style: SwarmButtonStyle = SwarmButtonStyle.Primary,
    size: SwarmButtonSize = SwarmButtonSize.Medium,
) {
    val shape = RoundedCornerShape(size.corner)
    val iconSize = 16.dp
    val reduceMotion = rememberReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = when {
            !enabled -> 1f
            pressed -> 0.97f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = androidx.compose.animation.core.Spring.DampingRatioNoBouncy,
            stiffness = androidx.compose.animation.core.Spring.StiffnessMedium,
        ),
        label = "press",
    )
    val pressModifier = if (reduceMotion) modifier else modifier.graphicsLayer {
        scaleX = pressScale
        scaleY = pressScale
    }
    when (style) {
        SwarmButtonStyle.Primary -> androidx.compose.material3.Button(
            onClick = onClick,
            enabled = enabled,
            interactionSource = interaction,
            modifier = pressModifier,
            shape = shape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = size.padding, vertical = 0.dp),
        ) {
            ButtonContent(text, icon, iconSize)
        }

        SwarmButtonStyle.Secondary -> OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            interactionSource = interaction,
            modifier = pressModifier,
            shape = shape,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = size.padding, vertical = 0.dp),
        ) {
            ButtonContent(text, icon, iconSize)
        }

        SwarmButtonStyle.Ghost -> TextButton(
            onClick = onClick,
            enabled = enabled,
            interactionSource = interaction,
            modifier = pressModifier,
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = size.padding, vertical = 0.dp),
        ) {
            ButtonContent(text, icon, iconSize, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun ButtonContent(
    text: String,
    icon: ImageVector?,
    iconSize: Dp,
    color: androidx.compose.ui.graphics.Color = androidx.compose.ui.graphics.Color.Unspecified,
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(iconSize), tint = color)
            Spacer(Modifier.width(6.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge, color = color)
    }
}
