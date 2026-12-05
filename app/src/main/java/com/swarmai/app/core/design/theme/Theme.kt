package com.swarmai.app.core.design.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val DarkOnPrimary = Color(0xFF1E162E)
private val LightOnPrimary = Color(0xFFFFFFFF)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimary.copy(alpha = 0.16f),
    onPrimaryContainer = DarkPrimary,
    secondary = DarkPrimary,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineSubtle,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceVariant,
    surfaceContainerHigh = DarkSurfaceElevated,
    surfaceContainerHighest = DarkSurfaceElevated,
    error = ErrorColor,
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimary.copy(alpha = 0.12f),
    onPrimaryContainer = LightPrimary,
    secondary = LightPrimary,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineSubtle,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightBackground,
    surfaceContainer = LightSurfaceVariant,
    surfaceContainerHigh = LightSurfaceElevated,
    surfaceContainerHighest = LightSurfaceElevated,
    error = ErrorColor,
)

/** Bề mặt "nổi" theo theme hiện tại. */
val MaterialTheme.elevatedSurface: Color
    @Composable get() = LocalSurfaceTone.current.elevated

/** Màu viền bề mặt theo theme hiện tại. */
val MaterialTheme.surfaceBorder: Color
    @Composable get() = LocalSurfaceTone.current.border

/** Hệ bề mặt (nền / nổi / viền) của theme đang dùng. */
@Immutable
data class SurfaceTone(
    val container: Color,
    val elevated: Color,
    val border: Color,
)

internal val DarkTone = SurfaceTone(
    container = DarkSurface,
    elevated = DarkSurfaceElevated,
    border = DarkOutline,
)

internal val LightTone = SurfaceTone(
    container = LightSurface,
    elevated = LightSurfaceElevated,
    border = LightOutline,
)

val LocalSurfaceTone = staticCompositionLocalOf { LightTone }

/** Theme gốc SWARM AI. Sáng/tối theo [darkTheme]; mặc định bám hệ thống. */
@Composable
fun SwarmTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val tone = if (darkTheme) DarkTone else LightTone
    CompositionLocalProvider(LocalSurfaceTone provides tone) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SwarmTypography,
            shapes = SwarmShapes,
            content = content,
        )
    }
}
