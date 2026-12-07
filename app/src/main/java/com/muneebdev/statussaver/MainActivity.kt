package com.muneebdev.statussaver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.muneebdev.statussaver.ui.AppViewModel
import com.muneebdev.statussaver.ui.navigation.StatusSaverNavHost
import com.muneebdev.statussaver.ui.screens.onboarding.OnboardingScreen
import com.muneebdev.statussaver.ui.theme.StatusSaverTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val appViewModel:
            AppViewModel by viewModels()

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(
            savedInstanceState
        )

        enableEdgeToEdge()

        /*
         * No custom Compose splash here.
         *
         * Android launch screen stays visible until
         * the app is ready to draw its first screen.
         */

        lifecycleScope.launch {

            val initialSettings =
                appViewModel
                    .settings
                    .filterNotNull()
                    .first()

            setContent {

                val observedSettings =
                    appViewModel
                        .settings
                        .collectAsStateWithLifecycle()
                        .value

                val currentSettings =
                    observedSettings
                        ?: initialSettings

                StatusSaverTheme(
                    themeMode =
                        currentSettings.themeMode
                ) {

                    if (
                        currentSettings
                            .onboardingCompleted
                    ) {

                        StatusSaverNavHost()

                    } else {

                        OnboardingScreen(
                            onFinished = {

                                appViewModel
                                    .completeOnboarding()
                            }
                        )
                    }
                }
            }
        }
    }
}