package com.medusko.keyboardy.theme

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable

data class ThemePalette(
    val isDark: Boolean,
    val isOled: Boolean = false,
    val background: Int,
    val surface: Int,
    val surfaceVariant: Int,
    val border: Int,
    val accentBlue: Int,
    val accentBluePressed: Int,
    val textPrimary: Int,
    val textSecondary: Int,
    val keyboardTrayBg: Int,
    val keyBg: Int,
    val keyText: Int,
    val chipActiveBg: Int,
    val chipActiveText: Int,
    val chipInactiveBg: Int,
    val chipInactiveText: Int,
    val successGreen: Int
) {
    fun createRoundedRect(
        fillColor: Int,
        cornerRadiusPx: Float,
        strokeWidthPx: Int = 0,
        strokeColor: Int = Color.TRANSPARENT
    ): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(fillColor)
            cornerRadius = cornerRadiusPx
            if (strokeWidthPx > 0) {
                setStroke(strokeWidthPx, strokeColor)
            }
        }
    }

    fun createKeyDrawable(
        isAccent: Boolean,
        cornerRadiusPx: Float,
        strokeWidthPx: Int
    ): RippleDrawable {
        val baseColor = if (isAccent) accentBlue else keyBg
        val borderColor = if (isAccent) accentBluePressed else border
        val rippleColor = if (isDark) 0x4DFFFFFF else 0x332E6BD9
        val content = createRoundedRect(
            fillColor = baseColor,
            cornerRadiusPx = cornerRadiusPx,
            strokeWidthPx = strokeWidthPx,
            strokeColor = borderColor
        )
        return RippleDrawable(ColorStateList.valueOf(rippleColor), content, null)
    }

    companion object {
        /**
         * Medusko Dark Obsidian Palette (#101216) with crisp White text (#FFFFFF)
         * and Cobalt Blue (#2E6BD9) accents.
         */
        val DARK = ThemePalette(
            isDark = true,
            isOled = false,
            background = 0xFF101216.toInt(),
            surface = 0xFF191C23.toInt(),
            surfaceVariant = 0xFF222631.toInt(),
            border = 0xFF2E3342.toInt(),
            accentBlue = 0xFF2E6BD9.toInt(),
            accentBluePressed = 0xFF4782EE.toInt(),
            textPrimary = 0xFFFFFFFF.toInt(),
            textSecondary = 0xFFB8C2D4.toInt(),
            keyboardTrayBg = 0xFF0B0D11.toInt(),
            keyBg = 0xFF1C212C.toInt(),
            keyText = 0xFFFFFFFF.toInt(),
            chipActiveBg = 0xFF2E6BD9.toInt(),
            chipActiveText = 0xFFFFFFFF.toInt(),
            chipInactiveBg = 0xFF191C23.toInt(),
            chipInactiveText = 0xFFD8E0EE.toInt(),
            successGreen = 0xFF00C853.toInt()
        )

        /**
         * Medusko Pure Black OLED Palette (#000000) with crisp slate outlines (#384152),
         * pixel-off keyboard tray (#000000), and Cobalt Blue (#2E6BD9) accents.
         */
        val OLED = ThemePalette(
            isDark = true,
            isOled = true,
            background = 0xFF000000.toInt(),
            surface = 0xFF000000.toInt(),
            surfaceVariant = 0xFF0D1016.toInt(),
            border = 0xFF384152.toInt(),
            accentBlue = 0xFF2E6BD9.toInt(),
            accentBluePressed = 0xFF4782EE.toInt(),
            textPrimary = 0xFFFFFFFF.toInt(),
            textSecondary = 0xFFB8C2D4.toInt(),
            keyboardTrayBg = 0xFF000000.toInt(),
            keyBg = 0xFF0D1016.toInt(),
            keyText = 0xFFFFFFFF.toInt(),
            chipActiveBg = 0xFF2E6BD9.toInt(),
            chipActiveText = 0xFFFFFFFF.toInt(),
            chipInactiveBg = 0xFF000000.toInt(),
            chipInactiveText = 0xFFD8E0EE.toInt(),
            successGreen = 0xFF00C853.toInt()
        )

        /**
         * Medusko Warm Cream / Linen Light Palette (#F6F1E8) and Cobalt Blue (#2E6BD9).
         */
        val LIGHT = ThemePalette(
            isDark = false,
            isOled = false,
            background = 0xFFF6F1E8.toInt(),
            surface = 0xFFFFFDF9.toInt(),
            surfaceVariant = 0xFFECE5D9.toInt(),
            border = 0xFFDCD4C6.toInt(),
            accentBlue = 0xFF2E6BD9.toInt(),
            accentBluePressed = 0xFF1E54B7.toInt(),
            textPrimary = 0xFF1E1A16.toInt(),
            textSecondary = 0xFF6B6358.toInt(),
            keyboardTrayBg = 0xFFE6DEC8.toInt(),
            keyBg = 0xFFFFFDF9.toInt(),
            keyText = 0xFF1E1A16.toInt(),
            chipActiveBg = 0xFF2E6BD9.toInt(),
            chipActiveText = 0xFFFFFFFF.toInt(),
            chipInactiveBg = 0xFFFFFDF9.toInt(),
            chipInactiveText = 0xFF4E473E.toInt(),
            successGreen = 0xFF00A844.toInt()
        )

        fun forMode(isDarkMode: Boolean, isOled: Boolean = false): ThemePalette = when {
            isOled -> OLED
            isDarkMode -> DARK
            else -> LIGHT
        }

        fun forThemeMode(mode: ThemeMode, isSystemDark: Boolean): ThemePalette = when (mode) {
            ThemeMode.SYSTEM -> if (isSystemDark) DARK else LIGHT
            ThemeMode.DARK -> DARK
            ThemeMode.OLED -> OLED
            ThemeMode.LIGHT -> LIGHT
        }
    }
}
