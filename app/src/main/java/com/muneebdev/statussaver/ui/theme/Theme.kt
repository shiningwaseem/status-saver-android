package com.muneebdev.statussaver.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.muneebdev.statussaver.domain.model.ThemeMode

/*
 * =========================================================
 * STATUS SAVER LIGHT COLOR SCHEME
 * =========================================================
 */

private val LightColorScheme =
    lightColorScheme(

        primary =
            BrandGreen,

        onPrimary =
            BrandDark,

        primaryContainer =
            BrandGreenContainerLight,

        onPrimaryContainer =
            BrandTextDark,


        secondary =
            BrandSecondaryLight,

        onSecondary =
            BrandWhite,

        secondaryContainer =
            Color(
                0xFFD8F3DF
            ),

        onSecondaryContainer =
            BrandTextDark,


        tertiary =
            BrandTertiaryLight,

        onTertiary =
            BrandWhite,

        tertiaryContainer =
            Color(
                0xFFCEF3EA
            ),

        onTertiaryContainer =
            BrandTextDark,


        background =
            BrandLightBackground,

        onBackground =
            BrandTextDark,


        surface =
            BrandLightSurface,

        onSurface =
            BrandTextDark,


        surfaceVariant =
            BrandLightSurfaceVariant,

        onSurfaceVariant =
            Color(
                0xFF455249
            ),


        outline =
            BrandLightOutline,

        outlineVariant =
            BrandLightOutlineVariant,


        error =
            BrandError,

        onError =
            BrandWhite,

        errorContainer =
            Color(
                0xFFFFDAD6
            ),

        onErrorContainer =
            Color(
                0xFF410002
            ),


        surfaceTint =
            BrandGreen,


        inverseSurface =
            BrandDark,

        inverseOnSurface =
            BrandTextLight,

        inversePrimary =
            BrandGreenSoft
    )


/*
 * =========================================================
 * STATUS SAVER DARK COLOR SCHEME
 * =========================================================
 *
 * Main official logo colors:
 *
 * Green:   #35C759
 * BG:      #081018
 * Surface: #111B24
 */

private val DarkColorScheme =
    darkColorScheme(

        primary =
            BrandGreen,

        onPrimary =
            BrandDark,

        primaryContainer =
            BrandGreenContainerDark,

        onPrimaryContainer =
            BrandGreenSoft,


        secondary =
            BrandSecondaryDark,

        onSecondary =
            BrandDark,

        secondaryContainer =
            Color(
                0xFF1A512B
            ),

        onSecondaryContainer =
            BrandTextLight,


        tertiary =
            BrandTertiaryDark,

        onTertiary =
            BrandDark,

        tertiaryContainer =
            Color(
                0xFF124B40
            ),

        onTertiaryContainer =
            BrandTextLight,


        background =
            BrandDark,

        onBackground =
            BrandTextLight,


        surface =
            BrandSurface,

        onSurface =
            BrandTextLight,


        surfaceVariant =
            BrandSurfaceVariant,

        onSurfaceVariant =
            BrandTextMutedDark,


        outline =
            Color(
                0xFF89978D
            ),

        outlineVariant =
            BrandOutline,


        error =
            BrandErrorDark,

        onError =
            Color(
                0xFF690005
            ),

        errorContainer =
            Color(
                0xFF93000A
            ),

        onErrorContainer =
            Color(
                0xFFFFDAD6
            ),


        surfaceTint =
            BrandGreen,


        inverseSurface =
            BrandTextLight,

        inverseOnSurface =
            BrandDark,

        inversePrimary =
            BrandGreenStrong
    )


@Composable
fun StatusSaverTheme(
    themeMode: ThemeMode =
        ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {

    /*
     * Respect existing Settings:
     *
     * System
     * Light
     * Dark
     */

    val useDarkTheme =
        when (
            themeMode
        ) {

            ThemeMode.SYSTEM ->
                isSystemInDarkTheme()

            ThemeMode.LIGHT ->
                false

            ThemeMode.DARK ->
                true
        }


    val colorScheme =
        if (
            useDarkTheme
        ) {

            DarkColorScheme

        } else {

            LightColorScheme
        }


    /*
     * Make status/navigation bar icon contrast follow
     * Status Saver theme as well.
     */

    val view =
        LocalView.current

    if (
        !view.isInEditMode
    ) {

        SideEffect {

            val activity =
                view
                    .context
                    .findActivity()

            val window =
                activity
                    ?.window

            if (
                window != null
            ) {

                WindowCompat
                    .getInsetsController(
                        window,
                        view
                    )
                    .apply {

                        isAppearanceLightStatusBars =
                            !useDarkTheme

                        isAppearanceLightNavigationBars =
                            !useDarkTheme
                    }
            }
        }
    }


    MaterialTheme(
        colorScheme =
            colorScheme,
        content =
            content
    )
}


private tailrec fun Context.findActivity():
        Activity? {

    return when (
        this
    ) {

        is Activity ->
            this

        is ContextWrapper ->
            baseContext
                .findActivity()

        else ->
            null
    }
}