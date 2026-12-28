package eu.kanade.presentation.kodi

import androidx.compose.ui.graphics.Color

// KMK -->
/**
 * One neutral colour ramp for all Elena (Kodi style) screens.
 * Surfaces stay neutral, the accent is used rarely (selection and focus only).
 */
object KodiTheme {
    val Bg = Color(0xFF0B0D14)
    val Card = Color(0xFF11141C)
    val Raised = Color(0xFF1A1E28)
    val Panel = Color(0xF011141C)
    val PanelSoft = Color(0xE611141C)

    val Hairline = Color(0x14EEF0F5)
    val Edge = Color(0x33EEF0F5)

    val Text1 = Color(0xFFEEF0F5)
    val Text2 = Color(0xFFA3A9B8)
    val Text3 = Color(0xFF7A8296)
    val Disabled = Color(0xFF4A5062)

    val Accent = Color(0xFF6CA9D9)
    val Focus = Accent
}
// KMK <--
