package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val DarkColorScheme =
  darkColorScheme(
    primary = SealRedDark,
    onPrimary = OnSealRedDark,
    primaryContainer = SealRedContainerDark,
    onPrimaryContainer = OnSealRedContainerDark,
    secondary = HeritageSlateDark,
    onSecondary = OnHeritageSlateDark,
    secondaryContainer = HeritageSlateContainerDark,
    onSecondaryContainer = OnHeritageSlateContainerDark,
    tertiary = SealOchreDark,
    onTertiary = OnSealOchreDark,
    tertiaryContainer = SealOchreContainerDark,
    onTertiaryContainer = OnSealOchreContainerDark,
    background = InkPaperBackgroundDark,
    onBackground = InkPaperOnBackgroundDark,
    surface = InkPaperSurfaceDark,
    onSurface = InkPaperOnBackgroundDark,
    surfaceVariant = InkPaperSurfaceVariantDark,
    onSurfaceVariant = InkPaperOnSurfaceVariantDark,
    outline = InkPaperOutlineDark,
    outlineVariant = InkPaperOutlineVariantDark,
    surfaceContainerLow = InkPaperContainerLowDark,
    surfaceContainer = InkPaperContainerDark,
    surfaceContainerHigh = InkPaperContainerHighDark,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = SealRedLight,
    onPrimary = OnSealRedLight,
    primaryContainer = SealRedContainerLight,
    onPrimaryContainer = OnSealRedContainerLight,
    secondary = HeritageSlateLight,
    onSecondary = OnHeritageSlateLight,
    secondaryContainer = HeritageSlateContainerLight,
    onSecondaryContainer = OnHeritageSlateContainerLight,
    tertiary = SealOchreLight,
    onTertiary = OnSealOchreLight,
    tertiaryContainer = SealOchreContainerLight,
    onTertiaryContainer = OnSealOchreContainerLight,
    background = RicePaperBackgroundLight,
    onBackground = RicePaperOnBackgroundLight,
    surface = RicePaperSurfaceLight,
    onSurface = RicePaperOnBackgroundLight,
    surfaceVariant = RicePaperSurfaceVariantLight,
    onSurfaceVariant = RicePaperOnSurfaceVariantLight,
    outline = RicePaperOutlineLight,
    outlineVariant = RicePaperOutlineVariantLight,
    surfaceContainerLow = RicePaperContainerLowLight,
    surfaceContainer = RicePaperContainerLight,
    surfaceContainerHigh = RicePaperContainerHighLight,
  )

val ScooterTicketShapes =
  Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
  )

/**
 * Subtle vertical pinstripe paper texture inspired by the 2012 `bg.jpg` light blue-gray striped paper.
 */
@Composable
fun Modifier.heritagePaperBackground(): Modifier {
  val baseColor = MaterialTheme.colorScheme.background
  val stripeColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.06f)
  return this.drawBehind {
    drawRect(color = baseColor)
    val spacingPx = 12.dp.toPx()
    val strokePx = 1.dp.toPx()
    var x = spacingPx / 2f
    while (x < size.width) {
      drawLine(
        color = stripeColor,
        start = Offset(x, 0f),
        end = Offset(x, size.height),
        strokeWidth = strokePx,
      )
      x += spacingPx
    }
  }
}

@Composable
fun ScooterTicketTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = ScooterTicketShapes,
    content = content,
  )
}
