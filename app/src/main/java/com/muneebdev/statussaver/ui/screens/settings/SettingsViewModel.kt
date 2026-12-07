package com.muneebdev.statussaver.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muneebdev.statussaver.domain.model.FolderConnection
import com.muneebdev.statussaver.domain.model.SortOrder
import com.muneebdev.statussaver.domain.model.SourceType
import com.muneebdev.statussaver.domain.model.ThemeMode
import com.muneebdev.statussaver.domain.model.UserSettings
import com.muneebdev.statussaver.domain.repository.FolderRepository
import com.muneebdev.statussaver.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val settings: UserSettings =
        UserSettings(),

    val connections:
    Map<SourceType, FolderConnection> =
        emptyMap(),

    val isLoaded: Boolean =
        false
) {

    fun connectionFor(
        sourceType: SourceType
    ): FolderConnection? {

        return connections[
            sourceType
        ]
    }
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository:
    SettingsRepository,

    private val folderRepository:
    FolderRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(
            SettingsUiState()
        )

    val uiState =
        _uiState.asStateFlow()

    init {

        observeSettings()
        observeFolderConnections()
    }

    private fun observeSettings() {

        viewModelScope.launch {

            settingsRepository
                .observeSettings()
                .collectLatest {
                        settings ->

                    _uiState.update {
                            current ->

                        current.copy(
                            settings =
                                settings,
                            isLoaded =
                                true
                        )
                    }
                }
        }
    }

    private fun observeFolderConnections() {

        viewModelScope.launch {

            folderRepository
                .observeAll()
                .collectLatest {
                        connections ->

                    _uiState.update {
                            current ->

                        current.copy(
                            connections =
                                connections
                                    .associateBy {
                                            connection ->

                                        connection
                                            .sourceType
                                    }
                        )
                    }
                }
        }
    }

    fun setThemeMode(
        themeMode: ThemeMode
    ) {

        updateSettings {
                current ->

            current.copy(
                themeMode =
                    themeMode
            )
        }
    }

    fun setGridSize(
        gridSize: Int
    ) {

        updateSettings {
                current ->

            current.copy(
                gridSize =
                    gridSize
                        .coerceIn(
                            2,
                            3
                        )
            )
        }
    }

    fun setSortOrder(
        sortOrder: SortOrder
    ) {

        updateSettings {
                current ->

            current.copy(
                sortOrder =
                    sortOrder
            )
        }
    }

    fun setAutoRefresh(
        enabled: Boolean
    ) {

        updateSettings {
                current ->

            current.copy(
                autoRefresh =
                    enabled
            )
        }
    }

    private fun updateSettings(
        transform:
            (UserSettings) -> UserSettings
    ) {

        viewModelScope.launch {

            val current =
                settingsRepository
                    .getSettings()

            val updated =
                transform(
                    current
                )

            settingsRepository
                .saveSettings(
                    updated
                )
        }
    }
}