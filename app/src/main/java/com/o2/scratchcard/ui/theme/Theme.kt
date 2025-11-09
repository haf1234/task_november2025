package com.o2.scratchcard.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
	primary = O2BluePrimary,
	onPrimary = O2OnPrimary,
	primaryContainer = O2BluePrimaryContainer,
	onPrimaryContainer = O2OnPrimaryContainer,
	secondary = O2CyanSecondary,
	onSecondary = O2OnSecondary,
	secondaryContainer = O2CyanSecondaryContainer,
	onSecondaryContainer = O2OnSecondaryContainer,
	tertiary = O2TealTertiary,
	onTertiary = O2OnTertiary,
	tertiaryContainer = O2TealTertiaryContainer,
	onTertiaryContainer = O2OnTertiaryContainer,
	background = O2BackgroundLight,
	onBackground = O2OnBackgroundLight,
	surface = O2SurfaceLight,
	onSurface = O2OnSurfaceLight,
	surfaceVariant = O2SurfaceVariantLight,
	onSurfaceVariant = O2OnSurfaceVariantLight,
	outline = O2OutlineLight,
	error = Color(0xFFBA1A1A),
	onError = Color.White,
	errorContainer = Color(0xFFFFDAD6),
	onErrorContainer = Color(0xFF410002)
)

private val DarkColors = darkColorScheme(
	primary = O2PrimaryDark,
	onPrimary = O2OnPrimaryDark,
	primaryContainer = O2PrimaryContainerDark,
	onPrimaryContainer = O2OnPrimaryContainerDark,
	secondary = O2SecondaryDark,
	onSecondary = O2OnSecondaryDark,
	secondaryContainer = O2SecondaryContainerDark,
	onSecondaryContainer = O2OnSecondaryContainerDark,
	tertiary = O2TertiaryDark,
	onTertiary = O2OnTertiaryDark,
	tertiaryContainer = O2TertiaryContainerDark,
	onTertiaryContainer = O2OnTertiaryContainerDark,
	background = O2BackgroundDark,
	onBackground = O2OnBackgroundDark,
	surface = O2SurfaceDark,
	onSurface = O2OnSurfaceDark,
	surfaceVariant = O2SurfaceVariantDark,
	onSurfaceVariant = O2OnSurfaceVariantDark,
	outline = O2OutlineDark,
	error = Color(0xFFFFB4AB),
	onError = Color(0xFF690005),
	errorContainer = Color(0xFF93000A),
	onErrorContainer = Color(0xFFFFB4AB)
)

@Composable
fun ScratchCardTheme(
	darkTheme: Boolean = false,
	content: @Composable () -> Unit
) {
	MaterialTheme(
		colorScheme = if (darkTheme) DarkColors else LightColors,
		typography = ScratchTypography,
		shapes = MaterialTheme.shapes,
		content = content
	)
}


