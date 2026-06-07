package com.maxrave.simpmusic.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================================
// Spotify-style dark palette (SpotiTune reskin)
//   base        #121212   cards/elevated  #282828 / #1A1A1A
//   accent      #1ED760 (Spotify green)   secondary text  #B3B3B3
// Variable names are kept identical to upstream so the rest of the app compiles
// unchanged; only the color VALUES are swapped.
// ============================================================================

val md_theme_dark_primary = Color(0xFF1ED760) // Spotify green accent
val md_theme_dark_onPrimary = Color(0xFF000000) // black text/icon on green
val md_theme_dark_primaryContainer = Color(0xFF1DB954) // deeper green
val md_theme_dark_onPrimaryContainer = Color(0xFFFFFFFF)
val md_theme_dark_secondary = Color(0xFFB3B3B3) // Spotify secondary gray
val md_theme_dark_onSecondary = Color(0xFF000000)
val md_theme_dark_secondaryContainer = Color(0xFF282828) // card surface
val md_theme_dark_onSecondaryContainer = Color(0xFFFFFFFF)
val md_theme_dark_tertiary = Color(0xFFB3B3B3)
val md_theme_dark_onTertiary = Color(0xFF000000)
val md_theme_dark_tertiaryContainer = Color(0xFF282828)
val md_theme_dark_onTertiaryContainer = Color(0xFFFFFFFF)
val md_theme_dark_error = Color(0xFFFFB4AB)
val md_theme_dark_errorContainer = Color(0xFF93000A)
val md_theme_dark_onError = Color(0xFF690005)
val md_theme_dark_onErrorContainer = Color(0xFFFFDAD6)
val md_theme_dark_background = Color(0xFF121212) // Spotify base background
val md_theme_dark_onBackground = Color(0xFFFFFFFF)
val md_theme_dark_surface = Color(0xFF121212)
val md_theme_dark_onSurface = Color(0xFFFFFFFF)
val md_theme_dark_surfaceVariant = Color(0xFF282828) // elevated card
val md_theme_dark_onSurfaceVariant = Color(0xFFB3B3B3) // secondary text
val md_theme_dark_outline = Color(0xFF727272)
val md_theme_dark_inverseOnSurface = Color(0xFF121212)
val md_theme_dark_inverseSurface = Color(0xFFE4E2E6)
val md_theme_dark_inversePrimary = Color(0xFF1DB954)
val md_theme_dark_shadow = Color(0xFF000000)
val md_theme_dark_surfaceTint = Color(0xFF1ED760)
val md_theme_dark_outlineVariant = Color(0xFF2A2A2A)
val md_theme_dark_scrim = Color(0xFF000000)
val colorPrimaryDark = Color(0x19000000)
val back_button_color = Color(0x197E7E7E)

val checkedFilterColor = Color(0xFF1ED760) // selected filter chip -> Spotify green

val shimmerBackground = Color(0x7E383737)
val shimmerLine = Color(0xFF4D4848)

val test = Color(0x00FFFFFF)
val overlay = Color(0x32242424)
val blackMoreOverlay = Color(0x8f242424)

val seed = Color(0xFF1ED760) // green seed (was blue)

val bottomBarSeedDark = Color(0xFF1ED760) // green nav seed (was blue)

val customGray = Color(0x40ECECEC)
val customDarkGray = Color(0x40383535)

val white = Color(0xFFFFFFFF)

val transparent = Color(0x00000000)
