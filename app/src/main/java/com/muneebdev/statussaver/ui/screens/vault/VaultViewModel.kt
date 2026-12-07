package com.muneebdev.statussaver.ui.screens.vault

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muneebdev.statussaver.domain.model.StatusMedia
import com.muneebdev.statussaver.domain.repository.StatusRepository
import com.muneebdev.statussaver.security.AddToVaultResult
import com.muneebdev.statussaver.security.AppLockManager
import com.muneebdev.statussaver.security.VaultItem
import com.muneebdev.statussaver.security.VaultRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VaultUiState(
    val appLockConfigured: Boolean =
        false,
    val appLockEnabled: Boolean =
        false,
    val vaultItems: List<VaultItem> =
        emptyList(),
    val savedMedia: List<StatusMedia> =
        emptyList(),
    val selectedVaultIds: Set<String> =
        emptySet(),
    val selectedSavedIds: Set<Long> =
        emptySet(),
    val isAdding: Boolean =
        false,
    val isDeleting: Boolean =
        false
) {

    val selectionMode: Boolean
        get() =
            selectedVaultIds
                .isNotEmpty()

    val totalVaultBytes: Long
        get() =
            vaultItems
                .sumOf {
                        item ->

                    item.sizeBytes
                }

    val selectedVaultBytes: Long
        get() =
            vaultItems
                .filter {
                        item ->

                    item.id in
                            selectedVaultIds
                }
                .sumOf {
                        item ->

                    item.sizeBytes
                }

    val selectedSavedMedia:
            List<StatusMedia>
        get() =
            savedMedia.filter {
                    media ->

                media.id in
                        selectedSavedIds
            }
}

@HiltViewModel
class VaultViewModel @Inject constructor(
    private val vaultRepository:
    VaultRepository,
    private val statusRepository:
    StatusRepository,
    private val appLockManager:
    AppLockManager
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(
            VaultUiState()
        )

    val uiState =
        _uiState.asStateFlow()

    private val _messages =
        MutableSharedFlow<String>(
            extraBufferCapacity =
                2
        )

    val messages:
            Flow<String> =
        _messages.asSharedFlow()

    init {

        observeAppLock()
        observeVaultItems()
        observeSavedMedia()
    }

    private fun observeAppLock() {

        viewModelScope.launch {

            appLockManager
                .state
                .collectLatest {
                        state ->

                    _uiState.update {
                            current ->

                        current.copy(
                            appLockConfigured =
                                state.configured,
                            appLockEnabled =
                                state.enabled
                        )
                    }
                }
        }
    }

    private fun observeVaultItems() {

        viewModelScope.launch {

            vaultRepository
                .items
                .collectLatest {
                        items ->

                    val validIds =
                        items
                            .map {
                                    item ->

                                item.id
                            }
                            .toSet()

                    _uiState.update {
                            current ->

                        current.copy(
                            vaultItems =
                                items,
                            selectedVaultIds =
                                current
                                    .selectedVaultIds
                                    .intersect(
                                        validIds
                                    )
                        )
                    }
                }
        }
    }

    private fun observeSavedMedia() {

        viewModelScope.launch {

            statusRepository
                .observeSaved()
                .collectLatest {
                        media ->

                    val validIds =
                        media
                            .map {
                                    item ->

                                item.id
                            }
                            .toSet()

                    _uiState.update {
                            current ->

                        current.copy(
                            savedMedia =
                                media,
                            selectedSavedIds =
                                current
                                    .selectedSavedIds
                                    .intersect(
                                        validIds
                                    )
                        )
                    }
                }
        }
    }

    fun toggleSavedSelection(
        mediaId: Long
    ) {

        _uiState.update {
                current ->

            val next =
                if (
                    mediaId in
                    current.selectedSavedIds
                ) {

                    current
                        .selectedSavedIds -
                            mediaId

                } else {

                    current
                        .selectedSavedIds +
                            mediaId
                }

            current.copy(
                selectedSavedIds =
                    next
            )
        }
    }

    fun clearSavedSelection() {

        _uiState.update {
                current ->

            current.copy(
                selectedSavedIds =
                    emptySet()
            )
        }
    }

    fun selectAllSaved() {

        _uiState.update {
                current ->

            current.copy(
                selectedSavedIds =
                    current
                        .savedMedia
                        .map {
                                media ->

                            media.id
                        }
                        .toSet()
            )
        }
    }

    fun addSelectedToVault() {

        val selected =
            _uiState
                .value
                .selectedSavedMedia

        if (
            selected.isEmpty()
        ) {

            _messages.tryEmit(
                "Select at least one saved item."
            )

            return
        }

        if (
            !_uiState
                .value
                .appLockEnabled
        ) {

            _messages.tryEmit(
                "Enable App Lock before using Private Vault."
            )

            return
        }

        viewModelScope.launch {

            _uiState.update {
                    current ->

                current.copy(
                    isAdding =
                        true
                )
            }

            var addedCount =
                0

            var duplicateCount =
                0

            var failedCount =
                0

            try {

                selected.forEach {
                        media ->

                    when (
                        vaultRepository
                            .addMedia(
                                media
                            )
                    ) {

                        is AddToVaultResult.Success -> {

                            addedCount++
                        }

                        AddToVaultResult.AlreadyExists -> {

                            duplicateCount++
                        }

                        is AddToVaultResult.Failure -> {

                            failedCount++
                        }
                    }
                }

                clearSavedSelection()

                val message =
                    buildString {

                        append(
                            "$addedCount item(s) added to Private Vault."
                        )

                        if (
                            duplicateCount >
                            0
                        ) {

                            append(
                                " $duplicateCount already in Vault."
                            )
                        }

                        if (
                            failedCount >
                            0
                        ) {

                            append(
                                " $failedCount failed."
                            )
                        }
                    }

                _messages.emit(
                    message
                )

            } finally {

                _uiState.update {
                        current ->

                    current.copy(
                        isAdding =
                            false
                    )
                }
            }
        }
    }

    fun startVaultSelection(
        itemId: String
    ) {

        _uiState.update {
                current ->

            current.copy(
                selectedVaultIds =
                    current
                        .selectedVaultIds +
                            itemId
            )
        }
    }

    fun toggleVaultSelection(
        itemId: String
    ) {

        _uiState.update {
                current ->

            val next =
                if (
                    itemId in
                    current.selectedVaultIds
                ) {

                    current
                        .selectedVaultIds -
                            itemId

                } else {

                    current
                        .selectedVaultIds +
                            itemId
                }

            current.copy(
                selectedVaultIds =
                    next
            )
        }
    }

    fun selectAllVault() {

        _uiState.update {
                current ->

            current.copy(
                selectedVaultIds =
                    current
                        .vaultItems
                        .map {
                                item ->

                            item.id
                        }
                        .toSet()
            )
        }
    }

    fun clearVaultSelection() {

        _uiState.update {
                current ->

            current.copy(
                selectedVaultIds =
                    emptySet()
            )
        }
    }

    fun deleteSelectedVaultItems() {

        val selectedIds =
            _uiState
                .value
                .selectedVaultIds

        val selected =
            _uiState
                .value
                .vaultItems
                .filter {
                        item ->

                    item.id in
                            selectedIds
                }

        if (
            selected.isEmpty()
        ) {

            return
        }

        viewModelScope.launch {

            _uiState.update {
                    current ->

                current.copy(
                    isDeleting =
                        true
                )
            }

            try {

                val result =
                    vaultRepository
                        .deleteItems(
                            selected
                        )

                clearVaultSelection()

                _messages.emit(
                    buildString {

                        append(
                            "${result.deletedCount} Vault item(s) deleted."
                        )

                        if (
                            result.failedCount >
                            0
                        ) {

                            append(
                                " ${result.failedCount} could not be deleted."
                            )
                        }
                    }
                )

            } finally {

                _uiState.update {
                        current ->

                    current.copy(
                        isDeleting =
                            false
                    )
                }
            }
        }
    }
}