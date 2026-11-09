package com.astra.agent.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================================
// ASTRA Professional Fintech & Crypto-Native Design System Tokens
// Editorial Minimalism: Dark Slate/Charcoal Canvas with Restrained Lime Accent
// ============================================================================

// Core Surfaces & Canvas
val AstraBackground = Color(0xFF0D0F12)       // Root application canvas
val AstraSurfacePrimary = Color(0xFF15181D)  // Cards, app bar, bottom bar
val AstraSurfaceSecondary = Color(0xFF1B1F25)// Sub-elements, row containers
val AstraSurfaceElevated = Color(0xFF222730) // Bottom sheets, popups, modals

// Structural Dividers & Borders
val AstraBorder = Color(0xFF292E37)          // Crisp component outlines
val AstraBorderSubtle = Color(0xFF1E232B)    // Hairline separators

// High-Contrast Typography
val AstraTextPrimary = Color(0xFFF3F4F6)     // High-contrast financial figures & titles
val AstraTextSecondary = Color(0xFF9299A5)   // Tickers, labels, secondary headers
val AstraTextMuted = Color(0xFF666E7A)       // Timestamps, helper copy, captions

// Financial Signal Tokens
val AstraAccentLime = Color(0xFFA4E65E)      // Signature CTA & active indicator
val AstraPositive = Color(0xFF43C98B)        // Green: profit, gains, safe security
val AstraNegative = Color(0xFFF16D75)        // Red: losses, price dips, danger
val AstraWarning = Color(0xFFE7B45C)         // Amber: warnings, pending confirmations
val AstraChatUserBubble = Color(0xFF352D5E)  // User chat pill bubble (violet dark)
val AstraBadgePurple = Color(0xFFA78BFA)     // New badge accent purple

// Backward-Compatibility Aliases (seamless migration without breaking legacy references)
val AstraSurface = AstraBackground
val AstraSurfaceDim = AstraBackground
val AstraSurfaceBright = AstraSurfaceElevated
val AstraSurfaceContainer = AstraSurfacePrimary
val AstraSurfaceContainerHigh = AstraSurfaceSecondary
val AstraSurfaceContainerHighest = AstraSurfaceElevated
val AstraSurfaceContainerLow = AstraSurfaceSecondary
val AstraSurfaceContainerLowest = AstraBackground
val AstraSurfaceVariant = AstraSurfaceSecondary

val AstraOnSurface = AstraTextPrimary
val AstraOnSurfaceVariant = AstraTextSecondary
val AstraOutline = AstraBorder
val AstraOutlineVariant = AstraBorderSubtle

val AstraPrimary = AstraAccentLime
val AstraOnPrimary = Color(0xFF0D0F12)
val AstraPrimaryContainer = AstraSurfaceSecondary
val AstraOnPrimaryContainer = AstraAccentLime

val AstraSecondary = AstraTextSecondary
val AstraOnSecondary = AstraTextPrimary
val AstraSecondaryContainer = AstraSurfaceSecondary
val AstraOnSecondaryContainer = AstraTextPrimary

val AstraTertiary = AstraPositive
val AstraOnTertiary = Color(0xFF0D0F12)
val AstraTertiaryContainer = AstraSurfaceSecondary
val AstraOnTertiaryContainer = AstraPositive

val AstraError = AstraNegative
val AstraOnError = Color(0xFF0D0F12)
val AstraErrorContainer = AstraSurfaceSecondary
val AstraOnErrorContainer = AstraNegative

val AstraAmberWarn = AstraWarning
val AstraCyberBlue = AstraTextSecondary
val AstraElectricViolet = AstraTextSecondary
val AstraHyperMint = AstraPositive
val AstraCrimsonAlert = AstraNegative

