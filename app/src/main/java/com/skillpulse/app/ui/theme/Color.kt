package com.skillpulse.app.ui.theme

import androidx.compose.ui.graphics.Color

// SkillPulse lavender brand palette (#AD92F5 primary)
val LavenderPrimary = Color(0xFFAD92F5)
val LavenderSoft = Color(0xFFC6B2F9)
val LavenderWaveSoft = Color(0xFFDBD1FD)      // Figma color/brand/soft
val LavenderTimelineTint = Color(0xFFC6B2F9)  // Figma color/brand/tint
val LavenderSurfaceTint = Color(0xFFF3F0FD)   // Figma soft lavender tint
val LavenderDeep = Color(0xFF4C1D95)
val LavenderBorder = Color(0xFFD8D0FA)

// Light mode neutrals matching Figma Spec 3.1 + AA secondary text
val LightBackground = Color(0xFFFFFFFF)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF3F4F6)
val LightLockedSurface = Color(0xFFE9E9E9)    // Figma color/surface/locked
val LightLockedText = Color(0xFF374151)
val LightTextPrimary = Color(0xFF111827)
val LightTextSecondary = Color(0xFF5F6368)    // 5.9:1 on white (fixes #949494 3.03:1)
val LightBorder = Color(0xFFD1D5DB)           // Figma color/border
val LightHeroBackdrop = Color(0xFFE5E7EB)     // Skill Overview hero backdrop

// Dark mode palette (WCAG AA compliant)
val DarkPrimary = Color(0xFFAD92F5)
val DarkOnPrimary = Color(0xFF1B1038)
val DarkPrimaryContainer = Color(0xFF3B2878)
val DarkOnPrimaryContainer = Color(0xFFEDE9FE)
val DarkBackground = Color(0xFF11131A)
val DarkSurface = Color(0xFF1B1E2B)
val DarkSurfaceVariant = Color(0xFF262A3B)
val DarkTextPrimary = Color(0xFFF3F4F6)
val DarkTextSecondary = Color(0xFF9CA3AF)
val DarkOutline = Color(0xFF3A3F54)

// Bottom sheet scrim matching Figma 20% black overlay
val BottomSheetScrim = Color.Black.copy(alpha = 0.20f)

// Semantic status colors (always paired with icon/label)
val SuccessGreenBg = Color(0xFFDCFCE7)
val SuccessGreenText = Color(0xFF14532D)
val SuccessGreenBorder = Color(0xFF22C55E)

val ErrorRedBg = Color(0xFFFEE2E2)
val ErrorRedText = Color(0xFF991B1B)
val ErrorRedBorder = Color(0xFFDC2626)

val WarningAmberBg = Color(0xFFFEF3C7)
val WarningAmberText = Color(0xFF92400E)
