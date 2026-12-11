package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.game.GameThemeId

@Immutable
data class ArrowEscapePalette(
    val id: GameThemeId,
    val isDark: Boolean,
    val canvasBgStart: Color,
    val canvasBgEnd: Color,
    val canvasDotColor: Color,
    val canvasGrainColor: Color,
    val auraGlowPrimary: Color,
    val auraGlowSecondary: Color,
    val hudSurface: Color,
    val hudSurfaceElevated: Color,
    val hudBorder: Color,
    val onSurface: Color,
    val onSurfaceMuted: Color,
    val primaryAccent: Color,
    val onPrimaryAccent: Color,
    val secondaryAccent: Color,
    val lifeActive: Color,
    val lifeEmpty: Color,
    val coinGold: Color,
    val blockedCrimson: Color,
    val hintElectricBlue: Color,
    val arrowColors: List<Color>,
    val arrowShadow: Color,
    val comboGlow: Color,
    val pillChillBg: Color,
    val pillChillText: Color,
    val pillFlowBg: Color,
    val pillFlowText: Color,
    val pillLockedBg: Color,
    val pillLockedText: Color,
    val pillUnhingedBg: Color,
    val pillUnhingedText: Color
)

object GamePalettes {

    val WarmPaper = ArrowEscapePalette(
        id = GameThemeId.WARM_PAPER,
        isDark = false,
        canvasBgStart = Color(0xFFF6EFE2),
        canvasBgEnd = Color(0xFFEDE2CE),
        canvasDotColor = Color(0x225C4033),
        canvasGrainColor = Color(0x115C4033),
        auraGlowPrimary = Color(0x24F59E0B),
        auraGlowSecondary = Color(0x2238BDF8),
        hudSurface = Color(0xEBFFFBF2),
        hudSurfaceElevated = Color(0xFFFFFDF8),
        hudBorder = Color(0x285C4033),
        onSurface = Color(0xFF2D1E17),
        onSurfaceMuted = Color(0xFF7A6355),
        primaryAccent = Color(0xFF5C4033),
        onPrimaryAccent = Color(0xFFFFFBF2),
        secondaryAccent = Color(0xFF38BDF8),
        lifeActive = Color(0xFFE11D48),
        lifeEmpty = Color(0x2B5C4033),
        coinGold = Color(0xFFD97706),
        blockedCrimson = Color(0xFFEF3B44),
        hintElectricBlue = Color(0xFF1D9BF0),
        arrowColors = listOf(
            Color(0xFF634836),
            Color(0xFF634836),
            Color(0xFF634836),
            Color(0xFF634836)
        ),
        arrowShadow = Color(0x00000000),
        comboGlow = Color(0xFF0EA5E9),
        pillChillBg = Color(0xFFDCFCE7),
        pillChillText = Color(0xFF166534),
        pillFlowBg = Color(0xFFFEF3C7),
        pillFlowText = Color(0xFF92400E),
        pillLockedBg = Color(0xFFFCE7F3),
        pillLockedText = Color(0xFF9D174D),
        pillUnhingedBg = Color(0xFFEDE9FE),
        pillUnhingedText = Color(0xFF5B21B6)
    )

    val MidnightOled = ArrowEscapePalette(
        id = GameThemeId.MIDNIGHT_OLED,
        isDark = true,
        canvasBgStart = Color(0xFF09090B),
        canvasBgEnd = Color(0xFF0F1016),
        canvasDotColor = Color(0x22A3E635),
        canvasGrainColor = Color(0x0DFFFFFF),
        auraGlowPrimary = Color(0x22A3E635),
        auraGlowSecondary = Color(0x2222D3EE),
        hudSurface = Color(0xCC141419),
        hudSurfaceElevated = Color(0xE61C1C24),
        hudBorder = Color(0x33A3E635),
        onSurface = Color(0xFFFAFAFA),
        onSurfaceMuted = Color(0xFFA1A1AA),
        primaryAccent = Color(0xFFA3E635),
        onPrimaryAccent = Color(0xFF09090B),
        secondaryAccent = Color(0xFF22D3EE),
        lifeActive = Color(0xFFFF3B5C),
        lifeEmpty = Color(0xFF27272A),
        coinGold = Color(0xFFFACC15),
        blockedCrimson = Color(0xFFFF3B5C),
        hintElectricBlue = Color(0xFF38BDF8),
        arrowColors = listOf(
            Color(0xFFA3E635),
            Color(0xFF22D3EE),
            Color(0xFF84CC16),
            Color(0xFF38BDF8)
        ),
        arrowShadow = Color(0x33A3E635),
        comboGlow = Color(0xFFA3E635),
        pillChillBg = Color(0x26A3E635),
        pillChillText = Color(0xFFBEF264),
        pillFlowBg = Color(0x26FB923C),
        pillFlowText = Color(0xFFFDBA74),
        pillLockedBg = Color(0x26F43F5E),
        pillLockedText = Color(0xFFFDA4AF),
        pillUnhingedBg = Color(0x2622D3EE),
        pillUnhingedText = Color(0xFF67E8F9)
    )

    val Y2kAura = ArrowEscapePalette(
        id = GameThemeId.Y2K_AURA,
        isDark = false,
        canvasBgStart = Color(0xFFFDF4FF),
        canvasBgEnd = Color(0xFFFAE8FF),
        canvasDotColor = Color(0x247C3AED),
        canvasGrainColor = Color(0x14EC4899),
        auraGlowPrimary = Color(0x36C084FC),
        auraGlowSecondary = Color(0x36F472B6),
        hudSurface = Color(0xDDFFFFFF),
        hudSurfaceElevated = Color(0xF5FFF7FF),
        hudBorder = Color(0x337C3AED),
        onSurface = Color(0xFF2E1065),
        onSurfaceMuted = Color(0xFF7E529F),
        primaryAccent = Color(0xFF7C3AED),
        onPrimaryAccent = Color(0xFFFFFFFF),
        secondaryAccent = Color(0xFFEC4899),
        lifeActive = Color(0xFFEC4899),
        lifeEmpty = Color(0x2B7C3AED),
        coinGold = Color(0xFFEAB308),
        blockedCrimson = Color(0xFFFF3B5C),
        hintElectricBlue = Color(0xFF2563EB),
        arrowColors = listOf(
            Color(0xFF7C3AED),
            Color(0xFF9333EA),
            Color(0xFF6D28D9),
            Color(0xFFC026D3)
        ),
        arrowShadow = Color(0x267C3AED),
        comboGlow = Color(0xFFEC4899),
        pillChillBg = Color(0xFFE0F2FE),
        pillChillText = Color(0xFF0369A1),
        pillFlowBg = Color(0xFFFCE7F3),
        pillFlowText = Color(0xFFBE185D),
        pillLockedBg = Color(0xFFEDE9FE),
        pillLockedText = Color(0xFF6D28D9),
        pillUnhingedBg = Color(0xFFFAE8FF),
        pillUnhingedText = Color(0xFFA21CAF)
    )

    val MatchaZen = ArrowEscapePalette(
        id = GameThemeId.MATCHA_ZEN,
        isDark = false,
        canvasBgStart = Color(0xFFEEF4EB),
        canvasBgEnd = Color(0xFFE1ECDC),
        canvasDotColor = Color(0x242F5233),
        canvasGrainColor = Color(0x122F5233),
        auraGlowPrimary = Color(0x2884CC16),
        auraGlowSecondary = Color(0x2214B8A6),
        hudSurface = Color(0xECF7FBF5),
        hudSurfaceElevated = Color(0xFFFFFFFF),
        hudBorder = Color(0x282F5233),
        onSurface = Color(0xFF1B3320),
        onSurfaceMuted = Color(0xFF56735B),
        primaryAccent = Color(0xFF2F5233),
        onPrimaryAccent = Color(0xFFF7FBF5),
        secondaryAccent = Color(0xFF14B8A6),
        lifeActive = Color(0xFFE11D48),
        lifeEmpty = Color(0x2D2F5233),
        coinGold = Color(0xFFD97706),
        blockedCrimson = Color(0xFFFF3B5C),
        hintElectricBlue = Color(0xFF2563EB),
        arrowColors = listOf(
            Color(0xFF2F5233),
            Color(0xFF3E6B43),
            Color(0xFF234027),
            Color(0xFF4F7D54)
        ),
        arrowShadow = Color(0x1E1B3320),
        comboGlow = Color(0xFF10B981),
        pillChillBg = Color(0xFFDCFCE7),
        pillChillText = Color(0xFF166534),
        pillFlowBg = Color(0xFFFEF3C7),
        pillFlowText = Color(0xFF92400E),
        pillLockedBg = Color(0xFFFEE2E2),
        pillLockedText = Color(0xFF991B1B),
        pillUnhingedBg = Color(0xFFCCFBF1),
        pillUnhingedText = Color(0xFF115E59)
    )

    val CyberSunset = ArrowEscapePalette(
        id = GameThemeId.CYBER_SUNSET,
        isDark = true,
        canvasBgStart = Color(0xFF140B1F),
        canvasBgEnd = Color(0xFF211033),
        canvasDotColor = Color(0x24FB7185),
        canvasGrainColor = Color(0x10FBBF24),
        auraGlowPrimary = Color(0x2CFB7185),
        auraGlowSecondary = Color(0x26FBBF24),
        hudSurface = Color(0xD41D112C),
        hudSurfaceElevated = Color(0xE82A1840),
        hudBorder = Color(0x36FB7185),
        onSurface = Color(0xFFFFF1F2),
        onSurfaceMuted = Color(0xFFC4B5FD),
        primaryAccent = Color(0xFFFB7185),
        onPrimaryAccent = Color(0xFF140B1F),
        secondaryAccent = Color(0xFFFBBF24),
        lifeActive = Color(0xFFFB7185),
        lifeEmpty = Color(0xFF3B2454),
        coinGold = Color(0xFFFBBF24),
        blockedCrimson = Color(0xFFFF3B5C),
        hintElectricBlue = Color(0xFF38BDF8),
        arrowColors = listOf(
            Color(0xFFFB7185),
            Color(0xFFFBBF24),
            Color(0xFFF43F5E),
            Color(0xFFFB923C)
        ),
        arrowShadow = Color(0x33FB7185),
        comboGlow = Color(0xFFFBBF24),
        pillChillBg = Color(0x2634D399),
        pillChillText = Color(0xFF6EE7B7),
        pillFlowBg = Color(0x26FBBF24),
        pillFlowText = Color(0xFFFDE68A),
        pillLockedBg = Color(0x26FB7185),
        pillLockedText = Color(0xFFFDA4AF),
        pillUnhingedBg = Color(0x26C084FC),
        pillUnhingedText = Color(0xFFE9D5FF)
    )

    fun forTheme(id: GameThemeId): ArrowEscapePalette = when (id) {
        GameThemeId.WARM_PAPER -> WarmPaper
        GameThemeId.MIDNIGHT_OLED -> MidnightOled
        GameThemeId.Y2K_AURA -> Y2kAura
        GameThemeId.MATCHA_ZEN -> MatchaZen
        GameThemeId.CYBER_SUNSET -> CyberSunset
    }
}
