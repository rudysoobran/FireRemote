package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

@Immutable
data class RemotePalette(
    val chassisStart: Color,
    val chassisEnd: Color,
    val buttonFill: Color,
    val buttonPressed: Color,
    val buttonBorder: Color,
    val dpadRingOuter: Color,
    val dpadRingInner: Color,
    val selectCore: Color,
    val voiceAccent: Color,
    val voiceGlow: Color,
    val emberAccent: Color,
    val powerAccent: Color,
    val statusConnected: Color,
    val statusConnecting: Color,
    val textMuted: Color,
)

val LocalRemotePalette = staticCompositionLocalOf {
    RemotePalette(
        chassisStart = ChassisElevated,
        chassisEnd = ChassisDark,
        buttonFill = ButtonSurface,
        buttonPressed = ButtonSurfacePressed,
        buttonBorder = ButtonBorderSubtle,
        dpadRingOuter = ChassisElevated,
        dpadRingInner = ButtonSurface,
        selectCore = ButtonSurfacePressed,
        voiceAccent = VoiceCyan,
        voiceGlow = VoiceCyanContainer,
        emberAccent = EmberOrange,
        powerAccent = PowerCoral,
        statusConnected = StatusEmerald,
        statusConnecting = StatusAmber,
        textMuted = InkMuted,
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = VoiceCyan,
    onPrimary = ObsidianNight,
    primaryContainer = VoiceCyanContainer,
    onPrimaryContainer = VoiceCyan,
    secondary = EmberOrange,
    onSecondary = ObsidianNight,
    secondaryContainer = EmberOrangeContainer,
    onSecondaryContainer = EmberOrange,
    tertiary = StatusEmerald,
    onTertiary = ObsidianNight,
    background = ObsidianNight,
    onBackground = InkPrimary,
    surface = ChassisDark,
    onSurface = InkPrimary,
    surfaceVariant = ChassisElevated,
    onSurfaceVariant = InkSecondary,
    outline = ButtonBorderSubtle,
    outlineVariant = ButtonSurface,
    error = PowerCoral,
    onError = ObsidianNight,
)

private val LightColorScheme = lightColorScheme(
    primary = VoiceCyanDeep,
    onPrimary = AluminumSurface,
    primaryContainer = Color(0xFFD6F4FF),
    onPrimaryContainer = VoiceCyanDeep,
    secondary = EmberOrangeDeep,
    onSecondary = AluminumSurface,
    secondaryContainer = Color(0xFFFFE4D6),
    onSecondaryContainer = EmberOrangeDeep,
    tertiary = Color(0xFF0A8754),
    onTertiary = AluminumSurface,
    background = AluminumLightBg,
    onBackground = InkDarkPrimary,
    surface = AluminumSurface,
    onSurface = InkDarkPrimary,
    surfaceVariant = AluminumChassis,
    onSurfaceVariant = InkDarkSecondary,
    outline = AluminumBorder,
    outlineVariant = AluminumButton,
    error = Color(0xFFD9383E),
    onError = AluminumSurface,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun EmberRemoteTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val remotePalette = if (darkTheme) {
        RemotePalette(
            chassisStart = ChassisElevated,
            chassisEnd = ChassisDark,
            buttonFill = ButtonSurface,
            buttonPressed = ButtonSurfacePressed,
            buttonBorder = ButtonBorderSubtle,
            dpadRingOuter = ChassisElevated,
            dpadRingInner = ButtonSurface,
            selectCore = ButtonSurfacePressed,
            voiceAccent = VoiceCyan,
            voiceGlow = VoiceCyanContainer,
            emberAccent = EmberOrange,
            powerAccent = PowerCoral,
            statusConnected = StatusEmerald,
            statusConnecting = StatusAmber,
            textMuted = InkMuted,
        )
    } else {
        RemotePalette(
            chassisStart = AluminumSurface,
            chassisEnd = AluminumChassis,
            buttonFill = AluminumButton,
            buttonPressed = AluminumBorder,
            buttonBorder = AluminumBorder,
            dpadRingOuter = AluminumChassis,
            dpadRingInner = AluminumButton,
            selectCore = AluminumSurface,
            voiceAccent = VoiceCyanDeep,
            voiceGlow = Color(0xFFD6F4FF),
            emberAccent = EmberOrangeDeep,
            powerAccent = Color(0xFFD9383E),
            statusConnected = Color(0xFF0A8754),
            statusConnecting = Color(0xFFC97A00),
            textMuted = InkDarkSecondary,
        )
    }

    CompositionLocalProvider(LocalRemotePalette provides remotePalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
