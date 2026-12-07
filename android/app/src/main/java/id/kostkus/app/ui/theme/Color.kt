package id.kostkus.app.ui.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Canonical Kostkus Navy & White Palette (derived 1:1 from MASTER.md)
val InkNavy900 = Color(0xFF111524)
val InkNavy800 = Color(0xFF1E253D)
val SlateNavy700 = Color(0xFF314C72)
val MutedInk = Color(0xFF555B6E)
val SubtleInk = Color(0xFF687086)

val CanvasAlabaster = Color(0xFFF8F9FB)
val SurfacePure = Color(0xFFFFFFFF)
val SurfaceMuted = Color(0xFFF2F4F8)

val HairlineSubtle = Color(0xFFE7E9EF)
val HairlineDivider = Color(0xFFEDEFF5)
val FieldRuleIdle = Color(0xFF8B94AA)
val VacantDashStroke = Color(0xFF7E88A2)

val DisabledSurface = Color(0xFFE5E8F0)
val DisabledInk = Color(0xFF687086)

val WhiteOnNavyMuted = Color(0xFFC7CCDC)
val WhiteOnNavyRule = Color(0xFF293048)

// Restrained Semantic Status Tokens (text-only pills, >= 6.4:1 contrast, zero decorative dots)
val StatusSuccessBg = Color(0xFFEAF6EF)
val StatusSuccessFg = Color(0xFF0E6435)

val StatusWarningBg = Color(0xFFFFF4E8)
val StatusWarningFg = Color(0xFF8F3F00)

val StatusDangerBg = Color(0xFFFDECEB)
val StatusDangerFg = Color(0xFFA81910)

val StatusNeutralBg = Color(0xFFF2F4F8)
val StatusNeutralFg = Color(0xFF314C72)

val KostkusLightColorScheme = lightColorScheme(
    primary = InkNavy900,
    onPrimary = SurfacePure,
    primaryContainer = SurfaceMuted,
    onPrimaryContainer = InkNavy900,
    secondary = SlateNavy700,
    onSecondary = SurfacePure,
    secondaryContainer = SurfaceMuted,
    onSecondaryContainer = InkNavy900,
    tertiary = StatusWarningFg,
    onTertiary = SurfacePure,
    tertiaryContainer = StatusWarningBg,
    onTertiaryContainer = StatusWarningFg,
    error = StatusDangerFg,
    onError = SurfacePure,
    errorContainer = StatusDangerBg,
    onErrorContainer = StatusDangerFg,
    background = CanvasAlabaster,
    onBackground = InkNavy900,
    surface = SurfacePure,
    onSurface = InkNavy900,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = MutedInk,
    outline = FieldRuleIdle,
    outlineVariant = HairlineSubtle,
)
