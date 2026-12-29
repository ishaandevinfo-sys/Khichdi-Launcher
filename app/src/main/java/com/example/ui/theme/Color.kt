package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Pixel Cobalt (Default Material You)
val PixelBluePrimaryLight = Color(0xFF0B57D0)
val PixelBlueOnPrimaryLight = Color(0xFFFFFFFF)
val PixelBluePrimaryContainerLight = Color(0xFFD3E3FD)
val PixelBlueOnPrimaryContainerLight = Color(0xFF041E49)
val PixelBlueSecondaryLight = Color(0xFF535F70)
val PixelBlueSecondaryContainerLight = Color(0xFFD7E3F7)
val PixelBlueTertiaryLight = Color(0xFF6B5778)
val PixelBlueSurfaceLight = Color(0xFFF8F9FA)
val PixelBlueSurfaceContainerLight = Color(0xFFEDF2FA)

val PixelBluePrimaryDark = Color(0xFFA8C7FA)
val PixelBlueOnPrimaryDark = Color(0xFF062E6F)
val PixelBluePrimaryContainerDark = Color(0xFF0842A0)
val PixelBlueOnPrimaryContainerDark = Color(0xFFD3E3FD)
val PixelBlueSecondaryDark = Color(0xFFBBC7DB)
val PixelBlueSecondaryContainerDark = Color(0xFF3B4858)
val PixelBlueTertiaryDark = Color(0xFFD6BEE4)
val PixelBlueSurfaceDark = Color(0xFF111318)
val PixelBlueSurfaceContainerDark = Color(0xFF1E222B)

// Sage Mint Seed
val SagePrimaryLight = Color(0xFF146C2E)
val SagePrimaryContainerLight = Color(0xFFC4EED0)
val SageOnPrimaryContainerLight = Color(0xFF072711)
val SagePrimaryDark = Color(0xFF81C995)
val SagePrimaryContainerDark = Color(0xFF0F5223)
val SageOnPrimaryContainerDark = Color(0xFFC4EED0)

// Lavender Iris Seed
val LavenderPrimaryLight = Color(0xFF6750A4)
val LavenderPrimaryContainerLight = Color(0xFFEADDFF)
val LavenderOnPrimaryContainerLight = Color(0xFF21005D)
val LavenderPrimaryDark = Color(0xFFD0BCFF)
val LavenderPrimaryContainerDark = Color(0xFF4F378B)
val LavenderOnPrimaryContainerDark = Color(0xFFEADDFF)

// Coral Blush Seed
val CoralPrimaryLight = Color(0xFFB3261E)
val CoralPrimaryContainerLight = Color(0xFFF9DEDC)
val CoralOnPrimaryContainerLight = Color(0xFF410E0B)
val CoralPrimaryDark = Color(0xFFF2B8B5)
val CoralPrimaryContainerDark = Color(0xFF8C1D18)
val CoralOnPrimaryContainerDark = Color(0xFFF9DEDC)

// AMOLED Monochrome Seed
val MonoPrimaryLight = Color(0xFF2B2D30)
val MonoPrimaryContainerLight = Color(0xFFE2E2E6)
val MonoOnPrimaryContainerLight = Color(0xFF111318)
val MonoPrimaryDark = Color(0xFFE2E2E6)
val MonoPrimaryContainerDark = Color(0xFF33363C)
val MonoOnPrimaryContainerDark = Color(0xFFF2F2F5)

data class SettingsBadgeColors(
    val container: Color,
    val iconTint: Color
)

object SettingsBadgePalette {
    fun wallpaper(dark: Boolean) = if (dark) {
        SettingsBadgeColors(Color(0xFF5B233D), Color(0xFFF9B6D1))
    } else {
        SettingsBadgeColors(Color(0xFFF9D8E6), Color(0xFF7B1F4B))
    }

    fun defaultHome(dark: Boolean) = if (dark) {
        SettingsBadgeColors(Color(0xFF154E31), Color(0xFF9DE8BE))
    } else {
        SettingsBadgeColors(Color(0xFFBDF4D4), Color(0xFF0A5C32))
    }

    fun desktop(dark: Boolean) = if (dark) {
        SettingsBadgeColors(Color(0xFF1C4166), Color(0xFFABD3FF))
    } else {
        SettingsBadgeColors(Color(0xFFCFE8FF), Color(0xFF0D4E8B))
    }

    fun dock(dark: Boolean) = if (dark) {
        SettingsBadgeColors(Color(0xFF4D2359), Color(0xFFE8B7F5))
    } else {
        SettingsBadgeColors(Color(0xFFF2D4FA), Color(0xFF6B1E7E))
    }

    fun appDrawer(dark: Boolean) = if (dark) {
        SettingsBadgeColors(Color(0xFF273469), Color(0xFFBAC6FF))
    } else {
        SettingsBadgeColors(Color(0xFFDCE2FF), Color(0xFF283E94))
    }

    fun hideApps(dark: Boolean) = if (dark) {
        SettingsBadgeColors(Color(0xFF244A1C), Color(0xFFB2E5A3))
    } else {
        SettingsBadgeColors(Color(0xFFD3F2C9), Color(0xFF1F5D14))
    }

    fun iconsPacks(dark: Boolean) = if (dark) {
        SettingsBadgeColors(Color(0xFF5D2919), Color(0xFFFFC1AA))
    } else {
        SettingsBadgeColors(Color(0xFFFFDFD1), Color(0xFF8A2E0F))
    }

    fun searchGlance(dark: Boolean) = if (dark) {
        SettingsBadgeColors(Color(0xFF12474E), Color(0xFF9EE4EC))
    } else {
        SettingsBadgeColors(Color(0xFFC6F0F4), Color(0xFF005560))
    }

    fun gestures(dark: Boolean) = if (dark) {
        SettingsBadgeColors(Color(0xFF4E3912), Color(0xFFFFD685))
    } else {
        SettingsBadgeColors(Color(0xFFFFE8B8), Color(0xFF6E4A00))
    }

    fun contributors(dark: Boolean) = if (dark) {
        SettingsBadgeColors(Color(0xFF392766), Color(0xFFD1BFFF))
    } else {
        SettingsBadgeColors(Color(0xFFE6DCFF), Color(0xFF4A2E8C))
    }

    fun labFeatures(dark: Boolean) = if (dark) {
        SettingsBadgeColors(Color(0xFF0E4A3E), Color(0xFF88F2D6))
    } else {
        SettingsBadgeColors(Color(0xFFC2F7E8), Color(0xFF005746))
    }

    fun backupRestore(dark: Boolean) = if (dark) {
        SettingsBadgeColors(Color(0xFF1A4352), Color(0xFF9EE0F7))
    } else {
        SettingsBadgeColors(Color(0xFFC7ECF8), Color(0xFF004F63))
    }

    fun oneUiTheme(dark: Boolean) = if (dark) {
        SettingsBadgeColors(Color(0xFF103E78), Color(0xFF7CB8FF))
    } else {
        SettingsBadgeColors(Color(0xFFD6E8FF), Color(0xFF0366D6))
    }

    fun experimentalRose(dark: Boolean) = if (dark) {
        SettingsBadgeColors(Color(0xFF5A1D38), Color(0xFFFFB0CE))
    } else {
        SettingsBadgeColors(Color(0xFFFFE0EC), Color(0xFFD81B60))
    }

    fun systemNeutral(dark: Boolean) = if (dark) {
        SettingsBadgeColors(Color(0xFF33383B), Color(0xFFC4CBCE))
    } else {
        SettingsBadgeColors(Color(0xFFDFE3E6), Color(0xFF4F5960))
    }
}
