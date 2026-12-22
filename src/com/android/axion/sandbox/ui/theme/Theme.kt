/*
 * Copyright (C) 2025-2026 AxionOS Project / NEXTAOSP
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.axion.sandbox.ui.theme

import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.prismengine.core.BaselineMd3eArchetype
import org.prismengine.core.LocalPrismAppearance
import org.prismengine.core.LocalPrismRecipe
import org.prismengine.core.applyPrismFonts
import org.prismengine.core.resolvePrismColorScheme
import org.prismengine.core.resolvePrismFontFamily
import org.prismengine.runtime.PackSnapshot
import org.prismengine.runtime.PrismThemePublication
import org.prismengine.runtime.archetype

val SandboxBaseShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

val SandboxBaseTypography = Typography(
    displayLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = (-0.25).sp
    ),
    displayMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 45.sp,
        lineHeight = 52.sp
    ),
    displaySmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 36.sp,
        lineHeight = 44.sp
    ),
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 36.sp
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
)

@Composable
fun SandboxTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val updates = remember(context.applicationContext) {
        PrismThemePublication.observe(context.applicationContext)
    }
    val snapshot by updates.collectAsState(initial = PackSnapshot())
    val pack = snapshot.pack
    val slice = remember(pack, context.packageName) {
        pack?.resolveForApp(context.packageName)
    }
    val resolvedArchetype = remember(snapshot, context.packageName) {
        runCatching { snapshot.archetype(context.packageName) }.getOrDefault(BaselineMd3eArchetype)
    }
    val appearance = slice?.appearance ?: resolvedArchetype.appearance
    val recipe = resolvedArchetype.recipe

    val baseColorScheme = if (darkTheme) {
        dynamicDarkColorScheme(context)
    } else {
        dynamicLightColorScheme(context)
    }

    val followHostColors = remember(context) {
        runCatching {
            Settings.Secure.getInt(context.contentResolver, "prism_follow_system_colors", 1) != 0
        }.getOrDefault(true)
    }

    val effectiveColorScheme = if (slice != null) {
        resolvePrismColorScheme(
            appearance = slice.appearance,
            dark = darkTheme,
            hostColorScheme = baseColorScheme,
            followHostColors = followHostColors,
        )
    } else {
        baseColorScheme
    }

    val effectiveTypography = if (pack != null && slice != null) {
        val bodyFont = remember(pack, slice.appearance.font) {
            resolvePrismFontFamily(slice.appearance.font, pack::resource)
        }
        val displayFont = remember(pack, slice.appearance.displayFont) {
            resolvePrismFontFamily(slice.appearance.displayFont, pack::resource)
        }
        remember(bodyFont, displayFont) {
            applyPrismFonts(SandboxBaseTypography, bodyFont, displayFont)
        }
    } else {
        SandboxBaseTypography
    }

    val corner = appearance.corner
    val effectiveShapes = remember(corner) {
        if (corner <= 2) {
            Shapes(
                extraSmall = RoundedCornerShape(0.dp),
                small = RoundedCornerShape(0.dp),
                medium = RoundedCornerShape(0.dp),
                large = RoundedCornerShape(0.dp),
                extraLarge = RoundedCornerShape(0.dp)
            )
        } else {
            Shapes(
                extraSmall = RoundedCornerShape((corner * 0.4f).dp),
                small = RoundedCornerShape((corner * 0.6f).dp),
                medium = RoundedCornerShape(corner.dp),
                large = RoundedCornerShape((corner + 4).dp),
                extraLarge = RoundedCornerShape((corner + 8).dp)
            )
        }
    }

    MaterialTheme(
        colorScheme = effectiveColorScheme,
        shapes = effectiveShapes,
        typography = effectiveTypography
    ) {
        CompositionLocalProvider(
            LocalPrismAppearance provides appearance,
            LocalPrismRecipe provides recipe,
            LocalContentColor provides effectiveColorScheme.onSurface
        ) {
            content()
        }
    }
}
