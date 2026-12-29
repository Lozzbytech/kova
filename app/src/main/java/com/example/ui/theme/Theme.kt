package com.example.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

data class ExtendedColors(
    val success: Color,
    val successContainer: Color,
    val rating: Color,
    val hairline: Color
)

val LocalExtendedColors = staticCompositionLocalOf {
    ExtendedColors(
        success = SageSuccessLight,
        successContainer = SageContainerLight,
        rating = AmberRatingLight,
        hairline = HairlineLight
    )
}

private val LightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = Color.White,
    primaryContainer = TerracottaContainerLight,
    onPrimaryContainer = OnTerracottaContainerLight,
    secondary = ObsidianInk,
    onSecondary = BoneCanvas,
    secondaryContainer = SoftStone,
    onSecondaryContainer = ObsidianInk,
    tertiary = SageSuccessLight,
    onTertiary = Color.White,
    background = BoneCanvas,
    onBackground = ObsidianInk,
    surface = PureCard,
    onSurface = ObsidianInk,
    surfaceVariant = SoftStone,
    onSurfaceVariant = TaupeMuted,
    surfaceContainerLowest = PureCard,
    surfaceContainerLow = Color(0xFFF6F4F0),
    surfaceContainer = SoftStone,
    surfaceContainerHigh = WarmSand,
    surfaceContainerHighest = Color(0xFFDFD9CE),
    outline = HairlineLight,
    outlineVariant = Color(0xFFEBE7DF)
)

private val DarkColorScheme = darkColorScheme(
    primary = CoralTerracottaDark,
    onPrimary = Color(0xFF1F0904),
    primaryContainer = TerracottaContainerDark,
    onPrimaryContainer = OnTerracottaContainerDark,
    secondary = ChalkInk,
    onSecondary = CharcoalCanvas,
    secondaryContainer = RaisedGraphite,
    onSecondaryContainer = ChalkInk,
    tertiary = SageSuccessDark,
    onTertiary = Color(0xFF0B1F17),
    background = CharcoalCanvas,
    onBackground = ChalkInk,
    surface = EspressoSurface,
    onSurface = ChalkInk,
    surfaceVariant = RaisedGraphite,
    onSurfaceVariant = WarmAsh,
    surfaceContainerLowest = Color(0xFF0D0D0C),
    surfaceContainerLow = EspressoSurface,
    surfaceContainer = RaisedGraphite,
    surfaceContainerHigh = HighGraphite,
    surfaceContainerHighest = Color(0xFF393732),
    outline = HairlineDark,
    outlineVariant = Color(0xFF282622)
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
private fun animateColor(target: Color): Color =
    animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 260),
        label = "theme_color"
    ).value

@Composable
private fun ColorScheme.animated(): ColorScheme = copy(
    primary = animateColor(primary),
    onPrimary = animateColor(onPrimary),
    primaryContainer = animateColor(primaryContainer),
    onPrimaryContainer = animateColor(onPrimaryContainer),
    secondary = animateColor(secondary),
    onSecondary = animateColor(onSecondary),
    secondaryContainer = animateColor(secondaryContainer),
    onSecondaryContainer = animateColor(onSecondaryContainer),
    tertiary = animateColor(tertiary),
    onTertiary = animateColor(onTertiary),
    background = animateColor(background),
    onBackground = animateColor(onBackground),
    surface = animateColor(surface),
    onSurface = animateColor(onSurface),
    surfaceVariant = animateColor(surfaceVariant),
    onSurfaceVariant = animateColor(onSurfaceVariant),
    surfaceContainerLowest = animateColor(surfaceContainerLowest),
    surfaceContainerLow = animateColor(surfaceContainerLow),
    surfaceContainer = animateColor(surfaceContainer),
    surfaceContainerHigh = animateColor(surfaceContainerHigh),
    surfaceContainerHighest = animateColor(surfaceContainerHighest),
    outline = animateColor(outline),
    outlineVariant = animateColor(outlineVariant)
)

@Composable
fun KovaTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = (if (darkTheme) DarkColorScheme else LightColorScheme).animated()
    val extended = ExtendedColors(
        success = animateColor(if (darkTheme) SageSuccessDark else SageSuccessLight),
        successContainer = animateColor(if (darkTheme) SageContainerDark else SageContainerLight),
        rating = animateColor(if (darkTheme) AmberRatingDark else AmberRatingLight),
        hairline = animateColor(if (darkTheme) HairlineDark else HairlineLight)
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalExtendedColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}

object KovaThemeExtras {
    val colors: ExtendedColors
        @Composable get() = LocalExtendedColors.current
}
