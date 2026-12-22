package com.medusko.keyboardy.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemePaletteTest {

    @Test
    fun `oled palette uses pitch black background surface and keyboard tray`() {
        val oled = ThemePalette.OLED
        assertTrue(oled.isDark)
        assertTrue(oled.isOled)
        assertEquals(0xFF000000.toInt(), oled.background)
        assertEquals(0xFF000000.toInt(), oled.surface)
        assertEquals(0xFF000000.toInt(), oled.keyboardTrayBg)
        assertEquals(0xFF000000.toInt(), oled.chipInactiveBg)
        assertEquals(0xFF0D1016.toInt(), oled.surfaceVariant)
        assertEquals(0xFF0D1016.toInt(), oled.keyBg)
        assertEquals(0xFF384152.toInt(), oled.border)
    }

    @Test
    fun `forThemeMode resolves system dark oled and light palettes distinctly`() {
        assertEquals(ThemePalette.DARK, ThemePalette.forThemeMode(ThemeMode.SYSTEM, isSystemDark = true))
        assertEquals(ThemePalette.LIGHT, ThemePalette.forThemeMode(ThemeMode.SYSTEM, isSystemDark = false))
        assertEquals(ThemePalette.DARK, ThemePalette.forThemeMode(ThemeMode.DARK, isSystemDark = false))
        assertEquals(ThemePalette.OLED, ThemePalette.forThemeMode(ThemeMode.OLED, isSystemDark = false))
        assertEquals(ThemePalette.LIGHT, ThemePalette.forThemeMode(ThemeMode.LIGHT, isSystemDark = true))

        assertFalse(ThemePalette.DARK.isOled)
        assertFalse(ThemePalette.LIGHT.isOled)
        assertNotEquals(ThemePalette.DARK, ThemePalette.OLED)
    }

    @Test
    fun `theme mode quick cycle includes Dark OLED`() {
        assertEquals(ThemeMode.OLED, ThemeMode.DARK.nextCycle(isSystemCurrentlyDark = true))
        assertEquals(ThemeMode.LIGHT, ThemeMode.OLED.nextCycle(isSystemCurrentlyDark = true))
        assertEquals(ThemeMode.DARK, ThemeMode.LIGHT.nextCycle(isSystemCurrentlyDark = false))
        assertEquals(ThemeMode.OLED, ThemeMode.SYSTEM.nextCycle(isSystemCurrentlyDark = true))
        assertEquals(ThemeMode.DARK, ThemeMode.SYSTEM.nextCycle(isSystemCurrentlyDark = false))
    }
}
