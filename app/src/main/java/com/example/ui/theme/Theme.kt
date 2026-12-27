package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.AppLang
import com.example.data.PersonalityMode

private val YouLearnLightColors = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = LightSurface,
    primaryContainer = PrimaryBlueSoft,
    onPrimaryContainer = PrimaryBlue,
    secondary = SkyBlue,
    onSecondary = LightSurface,
    tertiary = NabghaGold,
    onTertiary = DarkBackground,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    outlineVariant = LightBorder.copy(alpha = 0.6f),
    error = RoseError,
    onError = LightSurface
)

private val YouLearnDarkColors = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = DarkTextPrimary,
    primaryContainer = DarkSurfaceElevated,
    onPrimaryContainer = SkyBlueLight,
    secondary = SkyBlueLight,
    onSecondary = DarkBackground,
    tertiary = AmberGold,
    onTertiary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = DarkBorder.copy(alpha = 0.7f),
    error = RoseError,
    onError = DarkTextPrimary
)

val YouLearnShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun YouLearnTheme(
    darkTheme: Boolean = false,
    lang: AppLang = AppLang.AR,
    personalityMode: PersonalityMode = PersonalityMode.EDUCATIONAL,
    content: @Composable () -> Unit
) {
    val baseScheme = if (darkTheme) YouLearnDarkColors else YouLearnLightColors
    val adjustedScheme = when (personalityMode) {
        PersonalityMode.CALM -> baseScheme.copy(
            primary = CalmPrimary,
            secondary = CalmSecondary
        )
        PersonalityMode.SOCIAL -> baseScheme.copy(
            primary = if (darkTheme) ElectricBlue else PrimaryBlue
        )
        PersonalityMode.EDUCATIONAL -> baseScheme
    }

    val direction = if (lang == AppLang.AR) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        MaterialTheme(
            colorScheme = adjustedScheme,
            typography = youLearnTypography(isEnglish = lang == AppLang.EN),
            shapes = YouLearnShapes,
            content = content
        )
    }
}
