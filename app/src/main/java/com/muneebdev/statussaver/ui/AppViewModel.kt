package com.muneebdev.statussaver.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muneebdev.statussaver.domain.model.UserSettings
import com.muneebdev.statussaver.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _settings =
        MutableStateFlow<UserSettings?>(
            null
        )

    val settings =
        _settings.asStateFlow()

    init {

        viewModelScope.launch {

            settingsRepository
                .observeSettings()
                .collectLatest { settings ->

                    _settings.value =
                        settings
                }
        }
    }

    fun completeOnboarding() {

        viewModelScope.launch {

            val current =
                settingsRepository
                    .getSettings()

            settingsRepository
                .saveSettings(
                    current.copy(
                        onboardingCompleted =
                            true
                    )
                )
        }
    }
}