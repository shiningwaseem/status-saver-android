package com.muneebdev.statussaver.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class AppDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {

    data object Home :
        AppDestination(
            route = "home",
            label = "Home",
            icon =
                Icons.Rounded.Home
        )

    data object Saved :
        AppDestination(
            route = "saved",
            label = "Saved",
            icon =
                Icons.Rounded.PhotoLibrary
        )

    data object Favorites :
        AppDestination(
            route = "favorites",
            label = "Favorites",
            icon =
                Icons.Rounded.Favorite
        )

    data object Settings :
        AppDestination(
            route = "settings",
            label = "Settings",
            icon =
                Icons.Rounded.Settings
        )

    data object Preview :
        AppDestination(
            route =
                "preview/{mediaId}",
            label =
                "Preview",
            icon =
                Icons.Rounded.PhotoLibrary
        ) {

        const val MEDIA_ID_ARGUMENT =
            "mediaId"

        fun createRoute(
            mediaId: Long
        ): String {

            return "preview/$mediaId"
        }
    }

    companion object {

        val bottomNavigationItems =
            listOf(
                Home,
                Saved,
                Favorites,
                Settings
            )
    }
}