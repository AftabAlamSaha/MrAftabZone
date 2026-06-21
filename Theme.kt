package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1E3A8A), // Space blue
    secondary = Color(0xFFFF6B00), // Fire accent
    tertiary = Color(0xFF0D9488),
    background = Color(0xFFF8FAFC),
    surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A),
    onPrimary = Color.White,
    outline = Color(0xFFCBD5E1)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF9933), // Dynamic Royal Saffron (Kesari)
    secondary = Color(0xFFFFD700), // Royal Glistening Liquid Gold
    tertiary = Color(0xFF128807), // Royal Indian Emerald Green (Hara)
    background = Color(0xFF050402), // Pure ultra-deep luxury pitch black
    surface = Color(0xFF0F0C08), // Elegant dark chocolate-velvet card
    surfaceVariant = Color(0xFF18130D), // Slightly lighter chocolate card
    onBackground = Color(0xFFFBF5EE), // Soft imperial warm ivory white
    onSurface = Color(0xFFFFFFFF),
    onPrimary = Color.Black,
    outline = Color(0xFFE5A93B).copy(alpha = 0.35f) // Metallic gold-tinted active outlines
)

private val BattleRoyalColorScheme = darkColorScheme(
    primary = BattleRoyalPrimary,
    secondary = BattleRoyalSecondary,
    tertiary = BattleRoyalTertiary,
    background = BattleRoyalBackground,
    surface = BattleRoyalSurface,
    onBackground = Color.White,
    onSurface = Color.White,
    onPrimary = Color.Black,
    outline = BattleRoyalPrimary,
    surfaceVariant = Color(0xFF1D1B20)
)

private val MrWarriorArenaColorScheme = darkColorScheme(
    primary = WarriorPrimary,
    secondary = WarriorSecondary,
    tertiary = WarriorTertiary,
    background = WarriorBackground,
    surface = WarriorSurface,
    onBackground = Color(0xFFE2E8F0),
    onSurface = Color(0xFFFFFFFF),
    onPrimary = Color.Black,
    outline = WarriorPrimary,
    surfaceVariant = Color(0xFF121B2D)
)

@Composable
fun MyApplicationTheme(
    currentTheme: String = "Dark", // "Light", "Dark", "BattleRoyal", "MrWarriorArena"
    content: @Composable () -> Unit
) {
    val colorScheme = when (currentTheme) {
        "Light" -> LightColorScheme
        "Dark" -> DarkColorScheme
        "BattleRoyal" -> BattleRoyalColorScheme
        "MrWarriorArena" -> MrWarriorArenaColorScheme
        else -> DarkColorScheme // Safe fallback to Indian Royal luxury
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun RoyalText(
    text: String,
    textColor: Color,
    modifier: Modifier = Modifier,
    fontSize: androidx.compose.ui.unit.TextUnit = 14.sp,
    fontWeight: androidx.compose.ui.text.font.FontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
    letterSpacing: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified,
    textAlign: androidx.compose.ui.text.style.TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: androidx.compose.ui.text.style.TextOverflow = androidx.compose.ui.text.style.TextOverflow.Clip,
    isRoyalGlowActive: Boolean = true
) {
    if (!isRoyalGlowActive) {
        androidx.compose.material3.Text(
            text = text,
            color = textColor,
            fontSize = fontSize,
            fontWeight = fontWeight,
            letterSpacing = letterSpacing,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = overflow
        )
    } else {
        androidx.compose.foundation.layout.Box(
            modifier = modifier,
            contentAlignment = androidx.compose.ui.Alignment.CenterStart
        ) {
            val glistColor = Color(0xFFFFD700) // Shimmering Gold Border
            val offsets = listOf(
                androidx.compose.ui.geometry.Offset(-1.2f, -1.2f),
                androidx.compose.ui.geometry.Offset(1.2f, -1.2f),
                androidx.compose.ui.geometry.Offset(-1.2f, 1.2f),
                androidx.compose.ui.geometry.Offset(1.2f, 1.2f),
                androidx.compose.ui.geometry.Offset(0f, -1.5f),
                androidx.compose.ui.geometry.Offset(0f, 1.5f),
                androidx.compose.ui.geometry.Offset(-1.5f, 0f),
                androidx.compose.ui.geometry.Offset(1.5f, 0f)
            )
            
            // Render glistening gold borders cleanly
            offsets.forEach { offset ->
                androidx.compose.material3.Text(
                    text = text,
                    color = glistColor,
                    fontSize = fontSize,
                    fontWeight = fontWeight,
                    letterSpacing = letterSpacing,
                    textAlign = textAlign,
                    maxLines = maxLines,
                    overflow = overflow,
                    style = androidx.compose.ui.text.TextStyle(
                        shadow = androidx.compose.ui.graphics.Shadow(
                            color = glistColor,
                            offset = offset,
                            blurRadius = 3f
                        )
                    )
                )
            }
            
            // Core foreground colored text (Red, Green, Saffron, White, etc.)
            androidx.compose.material3.Text(
                text = text,
                color = textColor,
                fontSize = fontSize,
                fontWeight = fontWeight,
                letterSpacing = letterSpacing,
                textAlign = textAlign,
                maxLines = maxLines,
                overflow = overflow,
                style = androidx.compose.ui.text.TextStyle(
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = Color(0xFFFFD700).copy(alpha = 0.5f),
                        offset = androidx.compose.ui.geometry.Offset(0f, 0f),
                        blurRadius = 6f
                    )
                )
            )
        }
    }
}

@Composable
fun GoldenRoyalText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: androidx.compose.ui.unit.TextUnit = 14.sp,
    fontWeight: androidx.compose.ui.text.font.FontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
    letterSpacing: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified,
    textAlign: androidx.compose.ui.text.style.TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: androidx.compose.ui.text.style.TextOverflow = androidx.compose.ui.text.style.TextOverflow.Clip
) {
    RoyalText(
        text = text,
        textColor = Color(0xFFFFD700), // Sparkling Royal Gold core
        modifier = modifier,
        fontSize = fontSize,
        fontWeight = fontWeight,
        letterSpacing = letterSpacing,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = overflow
    )
}
