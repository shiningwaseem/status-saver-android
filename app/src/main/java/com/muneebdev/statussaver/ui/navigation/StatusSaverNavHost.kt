package com.muneebdev.statussaver.ui.navigation

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.muneebdev.statussaver.domain.model.SourceType
import com.muneebdev.statussaver.ui.ads.AdsViewModel
import com.muneebdev.statussaver.ui.ads.PremiumAwareBannerAd
import com.muneebdev.statussaver.ui.components.StatusSaverBottomBar
import com.muneebdev.statussaver.ui.screens.favorites.FavoritesRoute
import com.muneebdev.statussaver.ui.screens.home.HomeMediaFilter
import com.muneebdev.statussaver.ui.screens.home.HomeRoute
import com.muneebdev.statussaver.ui.screens.info.InfoPageRoute
import com.muneebdev.statussaver.ui.screens.info.InfoPageType
import com.muneebdev.statussaver.ui.screens.onboarding.OnboardingScreen
import com.muneebdev.statussaver.ui.screens.premium.PremiumRoute
import com.muneebdev.statussaver.ui.screens.preview.MediaPreviewRoute
import com.muneebdev.statussaver.ui.screens.saved.SavedRoute
import com.muneebdev.statussaver.ui.screens.security.AppLockGate
import com.muneebdev.statussaver.ui.screens.security.AppLockViewModel
import com.muneebdev.statussaver.ui.screens.security.SecuritySettingsRoute
import com.muneebdev.statussaver.ui.screens.settings.SettingsRoute
import com.muneebdev.statussaver.ui.screens.storage.StorageManagerRoute
import com.muneebdev.statussaver.ui.screens.story.StoryViewerRoute
import com.muneebdev.statussaver.ui.screens.story.StoryViewerViewModel
import com.muneebdev.statussaver.ui.screens.vault.VaultPreviewRoute
import com.muneebdev.statussaver.ui.screens.vault.VaultPreviewViewModel
import com.muneebdev.statussaver.ui.screens.vault.VaultRoute

private const val REPLAY_TUTORIAL_ROUTE =
    "replay_tutorial"

private const val STORY_ROUTE =
    "story/{sourceType}/{filter}/{mediaId}"

private const val STORAGE_MANAGER_ROUTE =
    "storage_manager"

private const val SECURITY_ROUTE =
    "security"

private const val PRIVATE_VAULT_ROUTE =
    "private_vault"

private const val VAULT_PREVIEW_ROUTE =
    "vault_preview/{vaultItemId}"

private const val PREMIUM_ROUTE =
    "premium"

private fun createStoryRoute(
    sourceType: SourceType,
    filter: HomeMediaFilter,
    mediaId: Long
): String {

    return "story/${sourceType.name}/${filter.name}/$mediaId"
}

private fun createVaultPreviewRoute(
    vaultItemId: String
): String {

    return "vault_preview/$vaultItemId"
}

@Composable
fun StatusSaverNavHost(
    modifier: Modifier = Modifier,
    appLockViewModel:
    AppLockViewModel =
        hiltViewModel(),
    adsViewModel:
    AdsViewModel =
        hiltViewModel()
) {

    val navController =
        rememberNavController()

    val navBackStackEntry by
    navController
        .currentBackStackEntryAsState()

    val currentRoute =
        navBackStackEntry
            ?.destination
            ?.route

    val context =
        LocalContext.current

    val activity =
        remember(
            context
        ) {

            context.findNavigationActivity()
        }

    val consentState by
    adsViewModel
        .consentState
        .collectAsStateWithLifecycle()

    /*
     * PRIVATE VAULT SCREENSHOT PROTECTION
     */
    val secureZoneActive =
        currentRoute ==
                PRIVATE_VAULT_ROUTE ||
                currentRoute ==
                VAULT_PREVIEW_ROUTE

    DisposableEffect(
        activity,
        secureZoneActive
    ) {

        if (
            secureZoneActive
        ) {

            activity
                ?.window
                ?.addFlags(
                    WindowManager
                        .LayoutParams
                        .FLAG_SECURE
                )

        } else {

            activity
                ?.window
                ?.clearFlags(
                    WindowManager
                        .LayoutParams
                        .FLAG_SECURE
                )
        }

        onDispose {

            if (
                secureZoneActive
            ) {

                activity
                    ?.window
                    ?.clearFlags(
                        WindowManager
                            .LayoutParams
                            .FLAG_SECURE
                    )
            }
        }
    }

    val appLockState by
    appLockViewModel
        .state
        .collectAsStateWithLifecycle()

    val lifecycleOwner =
        LocalLifecycleOwner.current

    /*
     * APP LOCK
     *
     * Google full-screen ads and UMP
     * consent/privacy forms must not cause
     * a false app-lock event.
     */
    DisposableEffect(
        lifecycleOwner,
        appLockViewModel,
        adsViewModel
    ) {

        val observer =
            LifecycleEventObserver {
                    _,
                    event ->

                if (
                    event ==
                    Lifecycle.Event.ON_STOP &&
                    !adsViewModel
                        .shouldSuppressAppLockForAd()
                ) {

                    appLockViewModel
                        .lockIfEnabled()
                }
            }

        lifecycleOwner
            .lifecycle
            .addObserver(
                observer
            )

        onDispose {

            lifecycleOwner
                .lifecycle
                .removeObserver(
                    observer
                )
        }
    }

    if (
        appLockState.enabled &&
        appLockState.locked
    ) {

        AppLockGate()

        return
    }

    /*
     * UMP consent refresh once per
     * application process / launch.
     */
    LaunchedEffect(
        activity,
        adsViewModel
    ) {

        activity
            ?.let {

                adsViewModel
                    .gatherConsent(
                        it
                    )
            }
    }

    val showBottomBar =
        currentRoute !=
                AppDestination
                    .Preview
                    .route &&
                currentRoute !=
                InfoPageType.ROUTE &&
                currentRoute !=
                REPLAY_TUTORIAL_ROUTE &&
                currentRoute !=
                STORY_ROUTE &&
                currentRoute !=
                STORAGE_MANAGER_ROUTE &&
                currentRoute !=
                SECURITY_ROUTE &&
                currentRoute !=
                PRIVATE_VAULT_ROUTE &&
                currentRoute !=
                VAULT_PREVIEW_ROUTE &&
                currentRoute !=
                PREMIUM_ROUTE

    fun openPreview(
        mediaId: Long
    ) {

        navController.navigate(
            AppDestination
                .Preview
                .createRoute(
                    mediaId
                )
        )
    }

    Scaffold(
        modifier =
            modifier.fillMaxSize(),
        bottomBar = {

            if (
                showBottomBar
            ) {

                Column {

                    PremiumAwareBannerAd(
                        viewModel =
                            adsViewModel
                    )

                    StatusSaverBottomBar(
                        currentRoute =
                            currentRoute,
                        onDestinationSelected = {
                                destination ->

                            if (
                                destination.route ==
                                currentRoute
                            ) {

                                return@StatusSaverBottomBar
                            }

                            val navigateToDestination:
                                        () -> Unit = {

                                navController.navigate(
                                    destination.route
                                ) {

                                    popUpTo(
                                        navController
                                            .graph
                                            .findStartDestination()
                                            .id
                                    ) {

                                        saveState =
                                            true
                                    }

                                    launchSingleTop =
                                        true

                                    restoreState =
                                        true
                                }
                            }

                            val hostActivity =
                                activity

                            if (
                                hostActivity ==
                                null
                            ) {

                                navigateToDestination()

                            } else {

                                adsViewModel
                                    .showInterstitialBeforeMainNavigation(
                                        activity =
                                            hostActivity,
                                        onComplete =
                                            navigateToDestination
                                    )
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->

        NavHost(
            navController =
                navController,
            startDestination =
                AppDestination
                    .Home
                    .route,
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(
                        innerPadding
                    )
        ) {

            composable(
                route =
                    AppDestination
                        .Home
                        .route
            ) {

                HomeRoute(
                    onOpenStory = {
                            sourceType,
                            filter,
                            mediaId ->

                        navController.navigate(
                            createStoryRoute(
                                sourceType =
                                    sourceType,
                                filter =
                                    filter,
                                mediaId =
                                    mediaId
                            )
                        )
                    }
                )
            }

            composable(
                route =
                    AppDestination
                        .Saved
                        .route
            ) {

                SavedRoute(
                    onOpenPreview = {
                            mediaId ->

                        openPreview(
                            mediaId
                        )
                    }
                )
            }

            composable(
                route =
                    AppDestination
                        .Favorites
                        .route
            ) {

                FavoritesRoute(
                    onOpenPreview = {
                            mediaId ->

                        openPreview(
                            mediaId
                        )
                    }
                )
            }

            /*
             * SETTINGS
             */
            composable(
                route =
                    AppDestination
                        .Settings
                        .route
            ) {

                SettingsRoute(
                    onOpenInfo = {
                            page ->

                        navController.navigate(
                            page.createRoute()
                        )
                    },

                    onReplayTutorial = {

                        navController.navigate(
                            REPLAY_TUTORIAL_ROUTE
                        )
                    },

                    onOpenStorage = {

                        navController.navigate(
                            STORAGE_MANAGER_ROUTE
                        )
                    },

                    onOpenSecurity = {

                        navController.navigate(
                            SECURITY_ROUTE
                        )
                    },

                    onOpenPremium = {

                        navController.navigate(
                            PREMIUM_ROUTE
                        )
                    },

                    privacyOptionsRequired =
                        consentState
                            .privacyOptionsRequired,

                    onOpenPrivacyChoices = {

                        activity
                            ?.let {
                                    hostActivity ->

                                adsViewModel
                                    .showPrivacyOptions(
                                        activity =
                                            hostActivity
                                    )
                            }
                    }
                )
            }

            composable(
                route =
                    AppDestination
                        .Preview
                        .route,
                arguments =
                    listOf(
                        navArgument(
                            AppDestination
                                .Preview
                                .MEDIA_ID_ARGUMENT
                        ) {

                            type =
                                NavType.LongType
                        }
                    )
            ) {

                MediaPreviewRoute(
                    onBack = {

                        navController
                            .popBackStack()
                    }
                )
            }

            composable(
                route =
                    InfoPageType.ROUTE,
                arguments =
                    listOf(
                        navArgument(
                            InfoPageType
                                .PAGE_KEY_ARGUMENT
                        ) {

                            type =
                                NavType.StringType
                        }
                    )
            ) {
                    backStackEntry ->

                val pageKey =
                    backStackEntry
                        .arguments
                        ?.getString(
                            InfoPageType
                                .PAGE_KEY_ARGUMENT
                        )

                val pageType =
                    InfoPageType
                        .fromKey(
                            pageKey
                        )

                InfoPageRoute(
                    pageType =
                        pageType,
                    onBack = {

                        navController
                            .popBackStack()
                    }
                )
            }

            composable(
                route =
                    REPLAY_TUTORIAL_ROUTE
            ) {

                OnboardingScreen(
                    onFinished = {

                        navController
                            .popBackStack()
                    }
                )
            }

            composable(
                route =
                    STORY_ROUTE,
                arguments =
                    listOf(
                        navArgument(
                            StoryViewerViewModel
                                .STORY_SOURCE_ARGUMENT
                        ) {

                            type =
                                NavType.StringType
                        },

                        navArgument(
                            StoryViewerViewModel
                                .STORY_FILTER_ARGUMENT
                        ) {

                            type =
                                NavType.StringType
                        },

                        navArgument(
                            StoryViewerViewModel
                                .STORY_MEDIA_ID_ARGUMENT
                        ) {

                            type =
                                NavType.LongType
                        }
                    )
            ) {

                StoryViewerRoute(
                    onBack = {

                        navController
                            .popBackStack()
                    }
                )
            }

            composable(
                route =
                    STORAGE_MANAGER_ROUTE
            ) {

                StorageManagerRoute(
                    onBack = {

                        navController
                            .popBackStack()
                    },

                    onOpenPreview = {
                            mediaId ->

                        openPreview(
                            mediaId
                        )
                    }
                )
            }

            composable(
                route =
                    SECURITY_ROUTE
            ) {

                SecuritySettingsRoute(
                    onBack = {

                        navController
                            .popBackStack()
                    },

                    onOpenVault = {

                        navController.navigate(
                            PRIVATE_VAULT_ROUTE
                        )
                    }
                )
            }

            composable(
                route =
                    PRIVATE_VAULT_ROUTE
            ) {

                VaultRoute(
                    onBack = {

                        navController
                            .popBackStack()
                    },

                    onOpenItem = {
                            vaultItemId ->

                        navController.navigate(
                            createVaultPreviewRoute(
                                vaultItemId
                            )
                        )
                    }
                )
            }

            composable(
                route =
                    VAULT_PREVIEW_ROUTE,
                arguments =
                    listOf(
                        navArgument(
                            VaultPreviewViewModel
                                .VAULT_ITEM_ID_ARGUMENT
                        ) {

                            type =
                                NavType.StringType
                        }
                    )
            ) {

                VaultPreviewRoute(
                    onBack = {

                        navController
                            .popBackStack()
                    }
                )
            }

            composable(
                route =
                    PREMIUM_ROUTE
            ) {

                PremiumRoute(
                    onBack = {

                        navController
                            .popBackStack()
                    }
                )
            }
        }
    }
}

private fun Context.findNavigationActivity():
        Activity? {

    var current =
        this

    while (
        current is ContextWrapper
    ) {

        if (
            current is Activity
        ) {

            return current
        }

        current =
            current.baseContext
    }

    return null
}