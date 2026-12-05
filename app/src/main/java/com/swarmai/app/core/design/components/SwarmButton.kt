package com.swarmai.app.core.design.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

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
    when (style) {
        SwarmButtonStyle.Primary -> androidx.compose.material3.Button(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier,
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
            modifier = modifier,
            shape = shape,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = size.padding, vertical = 0.dp),
        ) {
            ButtonContent(text, icon, iconSize)
        }

        SwarmButtonStyle.Ghost -> TextButton(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier,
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
